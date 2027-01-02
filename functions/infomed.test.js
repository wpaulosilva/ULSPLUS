// ROADMAP M10.2: leitura da página do Infomed com HTML inventado. Não contacta o site.
//   node --test functions/infomed.test.js
const test = require("node:test");
const assert = require("node:assert/strict");
const { consultarInfomed, pesquisarPorNome } = require("./infomed");

const pagina = `<html><body><form id="mainForm" action="/INFOMED-fo/pesquisa-avancada.xhtml?x=1&amp;y=2">
  <input type="hidden" name="mainForm" value="mainForm">
  <input name="mainForm:numero-registro" value=""><input name="mainForm:medicamento_input" value="">
  <select name="mainForm:ff_input"><option value="">Todas</option><option value="12">Cápsula</option></select>
  <input type="hidden" name="javax.faces.ViewState" value="estado:1">
  <button class="btnDoSearch" onclick='PrimeFaces.ab({s:"b",p:"mainForm",u:"mainForm:dt-medicamentos"});return false;'>Pesquisar</button>
</form></body></html>`;

const linha = (nome, substancia) => `<tr><td>1</td><td><a id="mainForm:dt:0:linkNome">${nome}</a></td>
  <td class="dciStyle">${substancia}</td><td>Cápsula</td><td>500 mg</td><td>Laboratório &amp; Teste</td></tr>`;

function simular(linhas) {
  const pedidos = [];
  globalThis.fetch = async (url, opcoes = {}) => {
    pedidos.push({ url: String(url), opcoes });
    const texto = opcoes.method !== "POST" ? pagina :
      `<?xml version="1.0"?><partial-response><changes><update id="mainForm:dt-medicamentos"><![CDATA[<table>
        <tbody id="mainForm:dt-medicamentos_data">${linhas}</tbody></table>]]></update></changes></partial-response>`;
    return { ok: true, url: String(url), headers: new Headers({ "set-cookie": "s=1; Path=/" }), text: async () => texto };
  };
  return pedidos;
}

test("número: lê a ficha e envia o formulário certo", async () => {
  const pedidos = simular(linha("Medicamento Ação", "Substância A + Substância B"));
  const ficha = await consultarInfomed("1234567");
  assert.equal(ficha.codigo, "1234567");
  assert.equal(ficha.nome, "Medicamento Ação");
  assert.deepEqual(ficha.substanciasAtivas, ["Substância A", "Substância B"]);
  assert.equal(ficha.forma, "Cápsula");
  assert.equal(ficha.dosagem, "500 mg");
  assert.equal(ficha.laboratorio, "Laboratório & Teste");
  const { url, opcoes } = pedidos[1];
  assert.equal(url, "https://extranet.infarmed.pt/INFOMED-fo/pesquisa-avancada.xhtml?x=1&y=2");
  assert.equal(opcoes.headers.Cookie, "s=1");
  assert.equal(opcoes.body.get("mainForm:numero-registro"), "1234567");
  assert.equal(opcoes.body.get("javax.faces.ViewState"), "estado:1");
});

test("nome: devolve várias fichas e escolhe a forma", async () => {
  const pedidos = simular(linha("Teste A", "X") + linha("Teste B", "Y"));
  const fichas = await pesquisarPorNome("teste", "cápsula");
  assert.deepEqual(fichas.map(f => f.nome), ["Teste A", "Teste B"]);
  assert.equal(pedidos[1].opcoes.body.get("mainForm:ff_input"), "12");
});

test("sem resultados devolve vazio", async () => {
  simular('<tr class="ui-datatable-empty-message"><td>Sem registos</td></tr>');
  assert.equal(await consultarInfomed("1234567"), null);
});

test("número inválido ou ficha incompleta dá erro", async () => {
  await assert.rejects(consultarInfomed("12"), TypeError);
  simular("<tr><td>1</td></tr>");
  await assert.rejects(consultarInfomed("1234567"));
});
