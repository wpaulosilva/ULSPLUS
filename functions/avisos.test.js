// ROADMAP M8.2: testes do aviso ao cuidador no Firestore local (projeto demo-ulsplus, dados inventados):
//   npx firebase-tools emulators:exec --project demo-ulsplus --config firebase/demo.json --only firestore "node --test functions/avisos.test.js"
const test = require("node:test");
const assert = require("node:assert/strict");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, Timestamp } = require("firebase-admin/firestore");
const { avisarCuidadores, textoAviso } = require("./avisos");

if (!process.env.FIRESTORE_EMULATOR_HOST?.startsWith("127.0.0.1:")) throw new Error("Só no emulador local.");
initializeApp({ projectId: "demo-ulsplus" });
const db = getFirestore();
const agora = Date.parse("2027-01-02T09:31:00Z");

async function conta({ minutos = 31, estado = "naoConfirmada", prazo = 30, nome = "Ana Teste", cuidadores = { a: "ativo" } } = {}) {
  const uid = "aviso-" + Math.random().toString(36).slice(2);
  const u = db.collection("users").doc(uid);
  await u.set({ nome, prazoConfirmacao: prazo });
  await u.collection("tomas").doc("t1").set({ idMedicacao: "m", estado, dataHora: Timestamp.fromMillis(agora - minutos * 60_000) });
  for (const [id, e] of Object.entries(cuidadores)) {
    await u.collection("cuidadores").doc(id).set({ id, nome: "Cuidador " + id, telefone: "900 000 00" + id.charCodeAt(0) % 10, ...(e && { estado: e }) });
  }
  const saiu = [];
  const pedir = (enviar = async m => saiu.push(m)) => avisarCuidadores({ db, uid, tomaId: "t1", enviar, agora });
  return { u, saiu, pedir };
}

test("a mensagem só tem o nome e a hora de Lisboa", () => {
  assert.equal(textoAviso("Ana Teste", new Date("2027-01-02T09:00:00Z")), "Ana Teste ainda não confirmou a toma das 09:00.");
  assert.equal(textoAviso("Ana Teste", new Date("2027-07-02T08:00:00Z")), "Ana Teste ainda não confirmou a toma das 09:00.");
});

test("só recebe quem está ativo", async () => {
  const c = await conta({ cuidadores: { a: "ativo", b: "parou", c: "porContactar", d: null } });
  assert.deepEqual(await c.pedir(), { enviados: 1 });
  assert.equal(c.saiu.length, 1);
});

test("repetido ou ao mesmo tempo: sai uma vez", async () => {
  const c = await conta({ cuidadores: { a: "ativo", b: "ativo" } });
  await Promise.all([c.pedir(), c.pedir()]);
  await c.pedir();
  assert.equal(c.saiu.length, 2);
});

test("tomada, dentro do prazo ou com mais de 24 horas: não sai", async () => {
  for (const caso of [{ estado: "tomada" }, { estado: "agendada" }, { minutos: 45, prazo: 60 }, { minutos: 25 * 60 }]) {
    const c = await conta(caso);
    assert.deepEqual(await c.pedir(), { enviados: 0 });
    assert.equal(c.saiu.length, 0);
  }
});

test("se um envio falha, a repetição só vai para quem falta", async () => {
  const c = await conta({ cuidadores: { a: "ativo", b: "ativo" } });
  const saiu = [];
  await assert.rejects(c.pedir(async m => { if (saiu.length) throw new Error("x"); saiu.push(m.telefone); }), { codigo: "unavailable" });
  assert.deepEqual(await c.pedir(async m => saiu.push(m.telefone)), { enviados: 1 });
  assert.equal(new Set(saiu).size, 2);
});

test("cuidador apagado não recebe; sem nome do utente não sai", async () => {
  const c = await conta();
  await c.u.collection("cuidadores").doc("a").delete();
  assert.deepEqual(await c.pedir(), { enviados: 0 });
  const semNome = await conta({ nome: "" });
  await assert.rejects(semNome.pedir(), { codigo: "failed-precondition" });
});
