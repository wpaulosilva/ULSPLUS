const cheerio = require("cheerio");

const pesquisa = "https://extranet.infarmed.pt/INFOMED-fo/pesquisa-avancada.xhtml";
const botao = "mainForm:btnDoSearch";
const tabela = "mainForm:dt-medicamentos";

async function consultarInfomed(numero) {
  if (typeof numero !== "string" || !/^[0-9]{7}$/.test(numero)) {
    throw new TypeError("Número de registo inválido");
  }
  const fichas = await pesquisar({ numero });
  if (fichas.length > 1) throw new Error("Resultado ambíguo");
  return fichas[0] ?? null;
}

async function pesquisarPorNome(nome, forma) {
  return pesquisar({ nome, forma });
}

async function pesquisar({ numero, nome, forma }) {
  const signal = AbortSignal.timeout(12000);
  const pagina = await fetch(pesquisa, { signal, redirect: "error" });
  if (!pagina.ok) throw new Error("Infomed indisponível");
  const $ = cheerio.load(await pagina.text());
  const form = $("form#mainForm");
  const campo = numero ? "mainForm:numero-registro" : "mainForm:medicamento_input";
  const input = form.find(`input[name="${campo}"]`);
  const acao = form.find("button.btnDoSearch").attr("onclick");
  const processar = acao?.match(/\bp:"([^"]+)"/)?.[1];
  const atualizar = acao?.match(/\bu:"([^"]+)"/)?.[1];
  const estado = form.find('input[name="javax.faces.ViewState"]').val();
  if (!input.length || !estado || !processar || !atualizar) {
    throw new Error("Formulário do Infomed indisponível");
  }
  const destino = new URL(form.attr("action"), pagina.url);
  if (destino.origin !== new URL(pesquisa).origin || !destino.pathname.startsWith("/INFOMED-fo/pesquisa-avancada.xhtml")) {
    throw new Error("Destino inválido");
  }
  const body = new URLSearchParams(form.serialize());
  const parametros = {
    "javax.faces.partial.ajax": "true",
    "javax.faces.source": botao,
    "javax.faces.partial.execute": processar,
    "javax.faces.partial.render": atualizar,
    [botao]: botao,
    mainForm: "mainForm",
    "javax.faces.ViewState": estado,
    [campo]: numero ?? nome,
  };
  for (const [nome, valor] of Object.entries(parametros)) body.set(nome, valor);
  if (forma) {
    const opcoes = form.find('select[name="mainForm:ff_input"] option');
    const opcao = opcoes.filter((_, el) => $(el).text().trim().toLowerCase() === forma.toLowerCase());
    if (opcao.length === 1) body.set("mainForm:ff_input", opcao.val());
  }
  const cookie = pagina.headers.getSetCookie().map(c => c.split(";")[0]).join("; ");
  const resposta = await fetch(destino, {
    method: "POST",
    redirect: "error",
    signal,
    headers: {
      "Faces-Request": "partial/ajax",
      "X-Requested-With": "XMLHttpRequest",
      Referer: pesquisa,
      Cookie: cookie,
    },
    body,
  });
  if (!resposta.ok) throw new Error("Erro na consulta do Infomed");
  const xml = cheerio.load(await resposta.text(), { xml: true });
  const resultado = xml(`update[id="${tabela}"]`).text();
  if (!resultado) throw new Error("Resposta do Infomed incompleta");
  const dados = cheerio.load(resultado);
  const linhas = dados('tbody[id="mainForm:dt-medicamentos_data"] > tr');
  if (linhas.length === 1 && linhas.hasClass("ui-datatable-empty-message")) return [];
  if (!linhas.length) throw new Error("Tabela do Infomed indisponível");
  return linhas.toArray().map(linha => lerFicha(dados(linha), numero));
}

function lerFicha(linha, numero) {
  const colunas = linha.children("td");
  const texto = i => colunas.eq(i).text().trim().replace(/\s+/g, " ");
  const nome = colunas.eq(1).find('a[id$=":linkNome"]').text().trim();
  if (colunas.length < 6 || !nome || !colunas.eq(2).hasClass("dciStyle")) {
    throw new Error("Ficha incompleta");
  }
  return {
    // O MED ID da tabela é um identificador interno, distinto do NN da embalagem.
    ...(numero ? { codigo: numero } : {}),
    nome,
    substanciasAtivas: texto(2).split(/\s*[+;]\s*/).filter(Boolean),
    forma: texto(3),
    dosagem: texto(4),
    laboratorio: texto(5),
    fonte: "Infomed (INFARMED)",
    fonteUrl: pesquisa,
  };
}

module.exports = { consultarInfomed, pesquisarPorNome };
