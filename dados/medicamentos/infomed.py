"""ROADMAP M4.2: catálogo a partir do Infomed (INFARMED), para a leitura da caixa e a pesquisa.

    python infomed.py buscar              # vai buscar as fichas (demora; pode parar e continuar)
    python infomed.py preparar            # cria infomed/medicamentos_infomed.json
    python enviar.py ID-DO-PROJETO --ficheiro infomed/medicamentos_infomed.json

Só usa a biblioteca do Python. Os dados ficam em infomed/, fora do Git (ver o README.md).
"""
import argparse
import html
import http.cookiejar
import json
import re
import sys
import time
import urllib.parse
import urllib.request
from datetime import date
from pathlib import Path

from pesquisa import campos_de_pesquisa

PASTA = Path(__file__).parent / "infomed"
SITE = "https://extranet.infarmed.pt"
PESQUISA = SITE + "/INFOMED-fo/pesquisa-avancada.xhtml"
DETALHE = SITE + "/INFOMED-fo/detalhes-medicamento.xhtml"
FONTE = "Infomed (INFARMED)"
CITACAO = "Infomed – base de dados de medicamentos do Infarmed, consultada em extranet.infarmed.pt/INFOMED-fo/index.xhtml"
AJAX = {"Faces-Request": "partial/ajax"}
TABELA = "mainForm:dt-medicamentos"

# campos do formulário da pesquisa avançada; vão todos vazios menos os dois estados
CAMPOS = ("dci_input ff_focus ff_input dosagem_input medicamento_input taim_input num-processo vias-admin_focus "
          "vias-admin_input grupo-produto_focus grupo-produto_input generico_focus generico_input numero-registro "
          "cnpem chnm margem-terap_focus margem-terap_input monit-adicional_focus monit-adicional_input "
          "exist-docs-mmr_focus exist-docs-mmr_input estado-aim_focus estado-aim_input estado-aim-de_input "
          "estado-aim-a_input estado-comercializacao_focus estado-comercializacao_input classif-dispensa_focus "
          "classif-dispensa_input classif-farmacoterapeutica_focus classif-farmacoterapeutica_input "
          "classif-atc_focus classif-atc_input").split()
AIM_EM_VIGOR = "REF_EST_AIM:001"
COMERCIALIZADO = "REF_EST_COMERC:001"


class Sessao:
    """Pedidos HTTP com cookies (o Infomed guarda a pesquisa na sessão)."""

    def __init__(self):
        jar = http.cookiejar.CookieJar()
        self.abrir = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar)).open
        self.cabecalhos = {"User-Agent": "Mozilla/5.0 (trabalho academico ULS+)"}

    def get(self, url):
        pedido = urllib.request.Request(url, headers=self.cabecalhos)
        return self.abrir(pedido, timeout=120).read().decode("utf-8", "replace")

    def post(self, url, dados, cabecalhos=AJAX):
        corpo = urllib.parse.urlencode(dados).encode()
        pedido = urllib.request.Request(url, data=corpo, headers={**self.cabecalhos, **cabecalhos})
        return self.abrir(pedido, timeout=120).read().decode("utf-8", "replace")


def view_state(pagina):
    m = (re.search(r'name="javax.faces.ViewState"[^>]*value="([^"]+)"', pagina)
         or re.search(r"javax.faces.ViewState[^>]*><!\[CDATA\[([^\]]+)", pagina))
    return m.group(1) if m else None


def limpar(pedaco):
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", pedaco))).strip()


def linhas_de_texto(pagina):
    pagina = re.sub(r"(?s)<script.*?</script>", "", pagina)
    pagina = re.sub(r"<br\s*/?>|</(div|p|tr|li|label|td|span)>", "\n", pagina)
    texto = html.unescape(re.sub("<[^>]+>", "", pagina))
    return [linha.strip() for linha in texto.split("\n") if linha.strip()]


def ler_ficha(pagina):
    """Página de detalhes de um medicamento -> dados do medicamento e das suas embalagens."""
    ficha = {}
    m = re.search(r'id="detalheMedNomeMed"[^>]*>([^<]*)<', pagina)
    ficha["nome"] = html.unescape(m.group(1)).strip() if m else None
    linhas = linhas_de_texto(pagina)
    for rotulo, campo in (("Substância Ativa/DCI:", "dci"), ("Forma Farmacêutica:", "forma"), ("Dosagem:", "dosagem"),
                          ("Titular de AIM:", "titular"), ("Genérico:", "generico"),
                          ("Via(s) de Administração:", "via"), ("Classificação Quanto à Dispensa:", "dispensa"),
                          ("Classificação ATC:", "atc"), ("Classificação Farmacoterapêutica:", "grupo")):
        if rotulo in linhas and linhas.index(rotulo) + 1 < len(linhas):
            ficha[campo] = linhas[linhas.index(rotulo) + 1]
    # as embalagens estão no carrossel «carousel-big», uma por painel
    inicio = pagina.find('id="carousel-big"')
    carrossel = pagina[inicio:pagina.find("</form>", inicio)] if inicio >= 0 else ""
    embalagens = []
    for bloco in re.split(r'class="ui-panelgrid ui-widget ui-panelgrid-blank embalagem-main-panel"', carrossel)[1:]:
        cabecalho = re.search(r'card-header[^"]*"[^>]*>(.*?)</div></div>', bloco, re.S)
        partes = [limpar(x) for x in re.findall(r"<span[^>]*>(.*?)</span>", cabecalho.group(1), re.S)] if cabecalho else []
        embalagem = {"embalagem": " ".join(p for p in partes[:-1] if p), "estado": partes[-1] if partes else ""}
        for rotulo, campo in (("mero de Registo:", "registo"), ("CNPEM:", "cnpem"), ("CHNM:", "chnm"),
                              ("Comparticipa", "comparticipacao")):
            m = re.search(re.escape(rotulo) + r"[^<]*</label></div><div[^>]*>(.*?)</div>", bloco, re.S)
            if m:
                embalagem[campo] = limpar(m.group(1))
        embalagens.append(embalagem)
    ficha["apresentacoes"] = embalagens
    return ficha


class Infomed:
    """Pesquisa avançada com os medicamentos autorizados e comercializados, aberta um de cada vez."""

    def __init__(self):
        self.sessao = Sessao()
        estado = view_state(self.sessao.get(PESQUISA))
        self.base = {"mainForm": "mainForm", **{"mainForm:" + c: "" for c in CAMPOS},
                     "mainForm:estado-aim_input": AIM_EM_VIGOR,
                     "mainForm:estado-comercializacao_input": COMERCIALIZADO,
                     TABELA + "_rppDD": "10"}
        resposta = self.sessao.post(PESQUISA, {
            **self.base, "javax.faces.ViewState": estado, "javax.faces.partial.ajax": "true",
            "javax.faces.source": "mainForm:btnDoSearch",
            "javax.faces.partial.execute": "mainForm:pnlCriterios mainForm:btnDoSearch",
            "javax.faces.partial.render": TABELA, "mainForm:btnDoSearch": "mainForm:btnDoSearch"})
        self.estado = view_state(resposta) or estado

    def pedido(self, extra):
        return self.sessao.post(PESQUISA, {**self.base, "javax.faces.ViewState": self.estado,
                                           "javax.faces.partial.ajax": "true", **extra})

    def ficha(self, n):
        """Ficha da linha n da tabela de resultados (começa em 0)."""
        pagina = self.pedido({"javax.faces.source": TABELA, "javax.faces.partial.execute": TABELA,
                              "javax.faces.partial.render": TABELA, TABELA: TABELA,
                              TABELA + "_pagination": "true", TABELA + "_first": str(n // 10 * 10),
                              TABELA + "_rows": "10", TABELA + "_encodeFeature": "true"})
        m = re.search(r'data-ri="%d"[^>]*><td[^>]*>(\d+)</td>' % n, pagina)
        if not m:
            raise LookupError(f"a tabela não tem a linha {n}")
        med_id = m.group(1)
        link = f"{TABELA}:{n}:linkNome"
        resposta = self.pedido({"javax.faces.source": link, "javax.faces.partial.execute": link, link: link})
        m = re.search(r'<redirect url="([^"]+)"', resposta)
        ficha = ler_ficha(self.sessao.get(SITE + html.unescape(m.group(1)) if m else DETALHE))
        ficha["medId"] = med_id
        ficha["indice"] = n
        return ficha


def ligar():
    """Abre a pesquisa; se faltar a internet, espera e tenta outra vez."""
    espera = 15
    while True:
        try:
            return Infomed()
        except OSError as e:
            print(f"Sem ligação ({e}). Tento daqui a {espera} s.", flush=True)
            time.sleep(espera)
            espera = min(espera * 2, 300)


def buscar(primeiro, ultimo, saida, pausa=0.7):
    """Guarda uma ficha por linha em saida. Se já existir, continua onde parou."""
    feitas = set()
    if saida.exists():
        feitas = {json.loads(linha)["indice"] for linha in saida.read_text(encoding="utf-8").splitlines() if linha}
    infomed = ligar()
    erros = 0
    with saida.open("a", encoding="utf-8") as ficheiro:
        for n in range(primeiro, ultimo):
            if n in feitas:
                continue
            for tentativa in range(4):
                try:
                    ficha = infomed.ficha(n)
                    if not ficha.get("dci"):
                        raise ValueError("ficha vazia")
                    break
                except LookupError:
                    print(f"Fim da tabela na linha {n}.")
                    return
                except (OSError, ValueError) as e:
                    print("erro", n, e, flush=True)
                    time.sleep(10 * (tentativa + 1))
                    infomed = ligar()
            else:
                erros += 1
                continue
            ficheiro.write(json.dumps(ficha, ensure_ascii=False) + "\n")
            ficheiro.flush()
            if n % 50 == 0:
                print(n, ficha.get("nome"), flush=True)
            time.sleep(pausa)
    print(f"Fim de {primeiro} a {ultimo}: {erros} fichas falharam (volte a correr para tentar outra vez).")


def valor(texto):
    texto = (texto or "").strip()
    return None if texto in ("", "N/A", "-") else texto


def a_venda(estado):
    """Comercializada, ou só temporariamente indisponível (o utente pode ter a caixa em casa)."""
    estado = (estado or "").strip()
    return estado == "Comercializado" or estado.startswith("Temporariamente indispon")


def para_catalogo(ficha, consultado_em):
    """Uma ficha do Infomed -> um documento por embalagem comercializada (formato de MODELO_MEDICAMENTO.md)."""
    substancias = [s for s in re.split(r"\s+\+\s+", valor(ficha.get("dci")) or "") if s]
    documentos = []
    for embalagem in ficha.get("apresentacoes", []):
        registo = (embalagem.get("registo") or "").strip()
        if not a_venda(embalagem.get("estado")) or not re.fullmatch(r"\d{7}", registo):
            continue
        documento = {
            "codigo": registo,
            "gtins": [],
            "apresentacaoPt": True,
            "verificado": False,
            "nome": valor(ficha.get("nome")),
            "substanciasAtivas": substancias,
            "forma": valor(ficha.get("forma")),
            "dosagem": valor(ficha.get("dosagem")),
            "apresentacao": valor(embalagem.get("embalagem")),
            "laboratorio": valor(ficha.get("titular")),
            "fonte": FONTE,
            "fonteUrl": PESQUISA,
            "atualizadoEm": consultado_em,
        }
        documento = {c: v for c, v in documento.items() if v is not None}
        documento.update(campos_de_pesquisa(documento))
        documentos.append(documento)
    return documentos


def preparar(entradas, saida, consultado_em):
    fichas = {}
    for entrada in entradas:
        for linha in entrada.read_text(encoding="utf-8").splitlines():
            if linha:
                ficha = json.loads(linha)
                fichas[ficha["indice"]] = ficha
    catalogo = {}
    for indice in sorted(fichas):
        for documento in para_catalogo(fichas[indice], consultado_em):
            if documento.get("nome"):
                catalogo.setdefault(documento["codigo"], documento)
    saida.write_text(json.dumps({
        "fonte": CITACAO,
        "condicoes": "https://extranet.infarmed.pt/INFOMED-fo/index.xhtml (termos de utilização; ver ROADMAP M4.0)",
        "dadosDe": consultado_em,
        "medicamentos": list(catalogo.values()),
    }, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"{len(fichas)} medicamentos, {len(catalogo)} embalagens comercializadas -> {saida}")


def main():
    parser = argparse.ArgumentParser(description="Catálogo de medicamentos a partir do Infomed")
    sub = parser.add_subparsers(dest="comando", required=True)
    b = sub.add_parser("buscar", help="vai buscar as fichas ao Infomed")
    b.add_argument("--de", type=int, default=0, help="primeira linha da tabela")
    b.add_argument("--ate", type=int, default=10000, help="última linha (exclusive)")
    b.add_argument("--saida", type=Path, default=PASTA / "fichas.jsonl")
    p = sub.add_parser("preparar", help="cria o catálogo a partir das fichas")
    p.add_argument("--data", default=date.today().isoformat(), help="dia da consulta (AAAA-MM-DD)")
    args = parser.parse_args()
    PASTA.mkdir(exist_ok=True)
    if args.comando == "buscar":
        buscar(args.de, args.ate, args.saida)
    else:
        preparar(sorted(PASTA.glob("fichas*.jsonl")), PASTA / "medicamentos_infomed.json", args.data)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
