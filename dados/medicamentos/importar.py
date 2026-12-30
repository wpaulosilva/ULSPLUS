"""ROADMAP M4.2: gera medicamentos.json a partir de dados públicos da EMA (instruções no README.md).

Uma apresentação só entra se os números da dosagem e da embalagem forem iguais na versão
portuguesa e na inglesa da EMA. Tudo o que não passa fica escrito em relatorio.md.
"""
import csv
import json
import re
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

PASTA = Path(__file__).parent
CACHE = PASTA / "cache"
EMA = "https://www.ema.europa.eu/en/documents/report/"
MEDICAMENTOS_EMA = EMA + "medicines-output-medicines_json-report_en.json"
DOCUMENTOS_EMA = EMA + "documents-output-epar_documents_json-report_en.json"
FONTE_EMA = "Agência Europeia de Medicamentos (EMA)"
PAUSA = 6  # segundos entre pedidos: a EMA recusa muitos pedidos seguidos (erro 429)

NUMERO_UE = re.compile(r"EU/\d/\d{2}/\d{3,4}/\d{3}[A-Z]?")


class Problema(Exception):
    """Dados em que não se pode confiar: ficam de fora e vão para o relatório."""


# ---------- descarregar ----------

def descarregar(url, tentativas=4):
    ficheiro = CACHE / url.rsplit("/", 1)[1]
    if ficheiro.exists():
        return ficheiro
    CACHE.mkdir(exist_ok=True)
    for tentativa in range(1, tentativas + 1):
        time.sleep(PAUSA)
        try:
            with urllib.request.urlopen(url, timeout=120) as resposta:
                dados = resposta.read()
            temporario = ficheiro.with_suffix(".tmp")
            temporario.write_bytes(dados)
            temporario.replace(ficheiro)
            return ficheiro
        except urllib.error.HTTPError as erro:
            if erro.code != 429 or tentativa == tentativas:
                raise Problema(f"a EMA respondeu {erro.code} a {url}") from erro
            time.sleep(30 * tentativa)
        except (urllib.error.URLError, TimeoutError) as erro:
            if tentativa == tentativas:
                raise Problema(f"sem resposta de {url}") from erro


# ---------- tabela das apresentações ----------

def normalizar(texto):
    return re.sub(r"\s+", " ", texto).strip()


def numeros(texto):
    return re.findall(r"\d+(?:\.\d+)?", texto.replace(",", "."))


COLUNAS = {
    "dosagem": r"Dosag|Strength",
    "forma": r"Forma|Pharmaceutical",
    "embalagem": r"Dimensão|Tamanho|Pack(age)? ?size",
    "conteudo": r"Conteúdo|Content",
}


def ler_cabecalho(palavras):
    """Junta as linhas do cabeçalho. Devolve {x da coluna: nome}, com None nas que não interessam."""
    titulos = {}
    for y, x, t in sorted((y, x, t) for x, y, t in palavras):
        coluna = next((c for c in titulos if abs(c - x) <= 6), x)
        titulos[coluna] = normalizar(titulos.get(coluna, "") + " " + t)
    return {x: next((c for c, padrao in COLUNAS.items() if re.match(padrao, titulo)), None)
            for x, titulo in titulos.items()}


def ler_linhas(paginas):
    """paginas: lista de listas de (x, y, texto). Devolve {numero_ue: {coluna: texto}}."""
    resultado = {}
    colunas = {}
    for palavras in paginas:
        chaves = sorted((y, x, t) for x, y, t in palavras if NUMERO_UE.match(t.strip()))
        if not chaves:
            continue
        topo = chaves[0][0]
        cabecalho = ler_cabecalho([p for p in palavras if p[1] < topo - 2])
        if {"dosagem", "forma", "embalagem"} <= set(cabecalho.values()):
            colunas = cabecalho  # as páginas seguintes podem não repetir o cabeçalho
        if not colunas:
            raise Problema("cabeçalho da tabela não reconhecido")
        for i, (y, _, numero) in enumerate(chaves):
            fim = chaves[i + 1][0] if i + 1 < len(chaves) else float("inf")
            celulas, alinhadas = {}, set()
            for x, yy, t in sorted(palavras, key=lambda p: (round(p[1]), p[0])):
                if not y - 2 <= yy < fim - 2:
                    continue
                antes = [c for c in colunas if c <= x + 4]
                coluna = colunas[max(antes)] if antes else None
                if coluna:
                    if abs(yy - y) <= 3:
                        alinhadas.add(coluna)
                    celulas[coluna] = celulas.get(coluna, "") + " " + t
            chave = NUMERO_UE.match(numero.strip())[0]
            # se as células não começam à altura do número, não se sabe a que linha pertencem
            if not {"dosagem", "forma", "embalagem"} <= alinhadas:
                raise Problema(f"tabela desalinhada em {chave}")
            if chave in resultado:
                raise Problema(f"{chave} aparece duas vezes")
            resultado[chave] = {c: normalizar(t) for c, t in celulas.items()}
    if not resultado:
        raise Problema("nenhum número europeu encontrado na tabela")
    return resultado


UNIDADE = r"(?:mg|g|mcg|microgramas|ml|IU|UI)"
DOSAGEM = re.compile(rf"\d+(?:[.,]\d+)? ?{UNIDADE}(?: ?/ ?(?:\d+(?:[.,]\d+)? ?)?{UNIDADE})*")


def conferir(pt, en):
    """Junta as duas línguas. Devolve (linhas boas, {numero_ue: motivo})."""
    boas, recusadas = {}, {}
    formas = {}
    for numero, linha in pt.items():
        outra = en.get(numero)
        if outra is None:
            recusadas[numero] = "não está na versão inglesa"
        elif not all(linha.get(c) and outra.get(c) for c in ("dosagem", "forma", "embalagem")):
            recusadas[numero] = "falta a dosagem, a forma ou a embalagem"
        elif not DOSAGEM.fullmatch(linha["dosagem"]) or linha["embalagem"].count("(") != linha["embalagem"].count(")"):
            recusadas[numero] = f"texto cortado: «{linha['dosagem']}» / «{linha['embalagem']}»"
        elif numeros(linha["dosagem"]) != numeros(outra["dosagem"]):
            recusadas[numero] = f"dosagem diferente: «{linha['dosagem']}» / «{outra['dosagem']}»"
        elif numeros(linha["embalagem"]) != numeros(outra["embalagem"]):
            recusadas[numero] = f"embalagem diferente: «{linha['embalagem']}» / «{outra['embalagem']}»"
        else:
            boas[numero] = linha
            formas.setdefault(outra["forma"].lower(), set()).add(linha["forma"].lower())
    # a mesma forma em inglês tem de ter sempre a mesma tradução
    for numero in list(boas):
        traducoes = formas[en[numero]["forma"].lower()]
        if len(traducoes) > 1:
            recusadas[numero] = "forma com traduções diferentes: " + ", ".join(sorted(traducoes))
            del boas[numero]
    for numero in en.keys() - pt.keys():
        recusadas[numero] = "não está na versão portuguesa"
    return boas, recusadas


# ---------- resumo para o público ----------

LIXO = re.compile(
    r"^(?:.{0,60}EMA/\d+/\d{4}.*|EMEA/H/C/.*|Página \d+/\d+|Page \d+/\d+|\d+/\d+|An agency of the European Union.*"
    r"|© ?European Medicines Agency.*|.*(?:Churchill Place|Westferry Circus|Domenico Scarlatti|Telephone \+|Facsimile \+|Tel\. ?\(|Fax ?\(|https?://www\.eme?a\.).*"
    r"|.*(?:Send a question|E-mail:? \S+@|www\.ema\.europa\.eu/contact|ema\.europa\.eu/how-to-find).*)$")
INICIO_TITULO = re.compile(r"^(?:O que|Como|Para que|Qual|Quais|Porque|Porquê|Por que|Que |De que|Outras informações)")
MESES = "janeiro fevereiro março abril maio junho julho agosto setembro outubro novembro dezembro".split()


def ler_resumo(texto, nome):
    """Separa o resumo da EMA nas suas perguntas. Devolve {titulo: texto}."""
    linhas = [l.strip() for l in texto.replace("\uf0b7", "•").split("\n") if l.strip() and not LIXO.match(l.strip())]
    linhas = [l for l in linhas if l != nome]  # o nome sozinho é o cabeçalho da página
    seccoes, titulo, i = {}, None, 0
    while i < len(linhas):
        # um título pode ocupar duas linhas
        junto = next((n for n in (1, 2) if INICIO_TITULO.match(linhas[i])
                      and " ".join(linhas[i:i + n]).endswith("?") and len(" ".join(linhas[i:i + n])) < 150), None)
        if junto:
            titulo = " ".join(linhas[i:i + junto])
            seccoes[titulo] = []
            i += junto
        elif re.match(r"^Outras informações", linhas[i]):
            titulo = "Outras informações"
            seccoes[titulo] = []
            i += 1
        else:
            if titulo:
                seccoes[titulo].append(linhas[i])
            i += 1
    return {t: normalizar(" ".join(l)) for t, l in seccoes.items()}


def escolher(seccoes, *padroes):
    for padrao in padroes:
        for titulo, texto in seccoes.items():
            if re.search(padrao, titulo, re.I) and len(texto) > 40:
                return texto
    raise Problema(f"o resumo não tem a parte «{padroes[0]}»")


def data_do_resumo(texto):
    """«atualizado pela última vez em 09-2014» -> 2014-09-01 (ou None)."""
    texto = normalizar(texto)
    m = re.search(r"última vez em:? (?:\d{1,2}[-/. ])?(\d{1,2})[-/.](\d{4})", texto)
    if m and 1 <= int(m[1]) <= 12:
        return f"{m[2]}-{int(m[1]):02d}-01"
    m = re.search(r"última vez em:? (?:\d{1,2} )?(?:de )?([a-zç]+)(?: de)? (\d{4})", texto, re.I)
    if m and m[1].lower() in MESES:
        return f"{m[2]}-{MESES.index(m[1].lower()) + 1:02d}-01"
    return None


def substancias(texto, nome, quantas):
    """Tira as substâncias do título: «Eliquis (apixabano)» ou, nos mais antigos, na linha a seguir ao nome."""
    titulo = re.split(r"\n(?:Um resumo sobre|Este é um resumo|Este documento|O que é)", texto)[0]
    m = re.search(re.escape(nome) + r"[ ®\d]*\s*\(([^)]{3,120})\)", titulo, re.I) \
        or re.search(r"^" + re.escape(nome) + r"[ ®\d]*\n([^\n]{3,120})$", titulo, re.I | re.M)
    if not m:
        raise Problema("substância ativa não encontrada no título do resumo")
    lista = [normalizar(s) for s in re.split(r"\s*/\s*|\s+e\s+|\s*,\s*|\s*\+\s*", m[1]) if s.strip()]
    if len(lista) != quantas:
        raise Problema(f"substâncias em português ({m[1]}) não batem certo com a EMA ({quantas})")
    return [s[0].upper() + s[1:] for s in lista]


# ---------- juntar tudo ----------

def codigo_ue(numero):
    return numero.replace("/", "-")  # o id de um documento do Firestore não pode ter «/»


def ficha_ema(medicamento, linhas, resumo, datas):
    nome = medicamento["name_of_medicine"]
    seccoes = ler_resumo(resumo, nome)
    dci = medicamento["international_non_proprietary_name_common_name"] or medicamento["active_substance"]
    comum = {
        "nome": nome,
        "substanciasAtivas": substancias(resumo, nome, len(re.split(r"\s*[/;,]\s*", dci.strip()))),
        "indicacoes": escolher(seccoes, r"para que é utilizad", r"para que é que"),
        "comoTomar": escolher(seccoes, r"^Como se utiliza", r"^Como (?:é|deve ser) (?:utilizad|usad|tomad)", r"^Como .*(?:utiliza|usa|toma)"),
        "precaucoes": escolher(seccoes, r"risco"),
        "laboratorio": normalizar(medicamento["marketing_authorisation_developer_applicant_holder"]),
        "fonte": FONTE_EMA,
        "fonteUrl": medicamento["medicine_url"],
        # a data mais antiga dos documentos usados, para nunca parecer mais recente do que é
        "atualizadoEm": min(d for d in [*datas, data_do_resumo(resumo)] if d),
    }
    fichas = []
    for numero, linha in linhas.items():
        apresentacao = linha["embalagem"]
        if linha.get("conteudo") and linha["conteudo"] != linha["dosagem"]:
            apresentacao = f"{linha['conteudo']}, {apresentacao}"
        fichas.append({
            "codigo": codigo_ue(numero), "numeroUe": numero, "gtins": [], "apresentacaoPt": False, "verificado": False,
            "dosagem": linha["dosagem"], "forma": linha["forma"], "apresentacao": apresentacao, **comum,
        })
    return [{c: v for c, v in f.items() if v not in ("", None)} for f in fichas]


def gtin_valido(gtin):
    if not re.fullmatch(r"\d{14}", gtin):
        return False
    soma = sum(int(d) * (3 if i % 2 == 0 else 1) for i, d in enumerate(gtin[:13]))
    return (10 - soma % 10) % 10 == int(gtin[13])


def juntar_portuguesas(fichas, linhas_csv):
    """Junta as caixas portuguesas confirmadas à mão (correspondencias_pt.csv)."""
    por_codigo = {f["codigo"]: f for f in fichas}
    portuguesas, ligadas = {}, {}
    for n, linha in enumerate(linhas_csv, start=2):
        l = {c: (v or "").strip() for c, v in linha.items() if c}
        if not any(l.values()):
            continue
        onde = f"correspondencias_pt.csv, linha {n}"
        if not re.fullmatch(r"\d{7}", l["codigo"]):
            raise Problema(f"{onde}: o número de registo tem 7 algarismos")
        gtin = l["gtin"].zfill(14) if l["gtin"] else ""
        if gtin and not gtin_valido(gtin):
            raise Problema(f"{onde}: GTIN errado, confirme na caixa")
        if not l["verificado_por"] or not re.fullmatch(r"\d{4}-\d{2}-\d{2}", l["verificado_em"]):
            raise Problema(f"{onde}: falta quem confirmou ou a data (AAAA-MM-DD)")
        if l["numero_ue"]:
            base = por_codigo.get(codigo_ue(l["numero_ue"]))
            if base is None:
                raise Problema(f"{onde}: {l['numero_ue']} não está nos dados da EMA")
            if ligadas.setdefault(base["codigo"], l["codigo"]) != l["codigo"]:
                raise Problema(f"{onde}: {l['numero_ue']} já está ligado a outro número de registo")
            ficha = {**base, "codigo": l["codigo"], "gtins": [], "apresentacaoPt": True}
        else:
            em_falta = [c for c in ("nome", "substancias", "forma", "dosagem", "fonte") if not l[c]]
            if em_falta:
                raise Problema(f"{onde}: falta {', '.join(em_falta)}")
            ficha = {
                "codigo": l["codigo"], "gtins": [], "apresentacaoPt": True, "verificado": False,
                "nome": l["nome"], "substanciasAtivas": [s.strip() for s in l["substancias"].split(";") if s.strip()],
                "forma": l["forma"], "dosagem": l["dosagem"], "fonte": l["fonte"], "atualizadoEm": l["verificado_em"],
            }
            for c in ("apresentacao", "laboratorio"):
                if l[c]:
                    ficha[c] = l[c]
        ficha = portuguesas.setdefault(l["codigo"], ficha)
        if gtin and gtin not in ficha["gtins"]:
            ficha["gtins"].append(gtin)
    todos = [g for f in portuguesas.values() for g in f["gtins"]]
    if len(todos) != len(set(todos)):
        raise Problema("correspondencias_pt.csv: o mesmo GTIN está em dois medicamentos")
    # a caixa portuguesa fica no lugar da ficha europeia que lhe corresponde
    return [f for f in fichas if f["codigo"] not in ligadas] + list(portuguesas.values())


RODAPE = re.compile(r"^(?:Página |Page )?\d+(?:\s*/\s*\d+)?$")  # número da página


def abrir_pdf(ficheiro):
    import pdfplumber
    with pdfplumber.open(ficheiro) as pdf:
        paginas = [[(w["x0"], w["top"], w["text"]) for w in p.extract_words(keep_blank_chars=True)
                    if w["text"].strip() and not (w["top"] > p.height * 0.85 and RODAPE.match(w["text"].strip()))]
                   for p in pdf.pages]
        return paginas, "\n".join(p.extract_text() or "" for p in pdf.pages)


def importar_ema(nome, medicamentos, documentos):
    medicamento = medicamentos.get(nome)
    if medicamento is None:
        raise Problema("não está autorizado na EMA com este nome")
    docs = {d["type"]: d for d in documentos if d["ema_product_number"] == medicamento["ema_product_number"]}
    tabela, resumo = docs.get("all-authorised-presentations"), docs.get("overview")
    if not tabela or not resumo or not all("pt" in (d.get("translations") or {}) for d in (tabela, resumo)):
        raise Problema("a EMA não tem os documentos em português")
    pt = ler_linhas(abrir_pdf(descarregar(tabela["translations"]["pt"]))[0])
    en = ler_linhas(abrir_pdf(descarregar(tabela["document_url"]))[0])
    linhas, recusadas = conferir(pt, en)
    texto = abrir_pdf(descarregar(resumo["translations"]["pt"]))[1]
    datas = [d["last_updated_date"][:10] for d in (tabela, resumo)]
    return ficha_ema(medicamento, linhas, texto, datas), recusadas


def main():
    try:
        dados = json.loads(descarregar(MEDICAMENTOS_EMA).read_text(encoding="utf-8"))
        documentos = json.loads(descarregar(DOCUMENTOS_EMA).read_text(encoding="utf-8"))["data"]
    except Problema as problema:
        sys.exit(f"Não foi possível começar: {problema}")
    medicamentos = {m["name_of_medicine"]: m for m in dados["data"]
                    if m["category"] == "Human" and m["medicine_status"] == "Authorised"}
    nomes = [l.strip() for l in (PASTA / "lista_ema.txt").read_text(encoding="utf-8").splitlines()
             if l.strip() and not l.startswith("#")]
    fichas, relatorio = [], []
    for nome in nomes:
        try:
            novas, recusadas = importar_ema(nome, medicamentos, documentos)
            fichas += novas
            relatorio.append(f"- **{nome}**: {len(novas)} apresentações" + (f", {len(recusadas)} de fora" if recusadas else ""))
            relatorio += [f"  - {n}: {motivo}" for n, motivo in sorted(recusadas.items())]
        except Problema as problema:
            relatorio.append(f"- **{nome}**: não entrou, {problema}")
        print(relatorio[-1] if not relatorio[-1].startswith("  ") else f"- {nome}: com linhas de fora", flush=True)
    with open(PASTA / "correspondencias_pt.csv", encoding="utf-8-sig", newline="") as f:
        try:
            fichas = juntar_portuguesas(fichas, csv.DictReader(f, delimiter=";"))
        except Problema as problema:
            sys.exit(str(problema))
    data = dados["meta"]["timestamp"][:10]
    saida = {"fonte": FONTE_EMA, "condicoes": "https://www.ema.europa.eu/en/about-us/about-website/legal-notice",
             "dadosDe": data, "medicamentos": sorted(fichas, key=lambda f: f["codigo"])}
    (PASTA / "medicamentos.json").write_text(json.dumps(saida, ensure_ascii=False, indent=1) + "\n", encoding="utf-8", newline="\n")
    pt = sum(f["apresentacaoPt"] for f in fichas)
    topo = (f"# Relatório da importação\n\nGerado por `importar.py` com os dados da EMA de {data}. "
            f"{len(fichas)} fichas: {len(fichas) - pt} da EMA e {pt} caixas portuguesas confirmadas.\n\n")
    (PASTA / "relatorio.md").write_text(topo + "\n".join(relatorio) + "\n", encoding="utf-8", newline="\n")
    print(f"{len(fichas)} fichas em medicamentos.json")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
