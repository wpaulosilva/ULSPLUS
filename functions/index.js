const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { avisarCuidadores, ErroAviso } = require("./avisos");
const { consultarInfomed, pesquisarPorNome } = require("./infomed");

initializeApp();

exports.consultarMedicamento = onCall({
  region: "europe-west1",
  timeoutSeconds: 20,
  maxInstances: 2,
  concurrency: 4,
}, async request => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Inicie sessão.");
  const { numero, nome, forma } = request.data ?? {};
  const porNumero = typeof numero === "string" && /^[0-9]{7}$/.test(numero);
  const porNome = numero === undefined && typeof nome === "string" &&
    nome.trim().length >= 3 && nome.length <= 100 && /\p{L}/u.test(nome) && !/[\r\n]/.test(nome);
  if (!porNumero && !porNome) throw new HttpsError("invalid-argument", "Indique o NN ou o nome do medicamento.");
  if (forma !== undefined && (typeof forma !== "string" || forma.length > 80)) {
    throw new HttpsError("invalid-argument", "Forma farmacêutica inválida.");
  }
  try {
    if (porNumero) return await consultarInfomed(numero);
    return await pesquisarPorNome(nome.trim(), forma?.trim());
  } catch {
    throw new HttpsError("unavailable", "Não foi possível consultar o Infomed.");
  }
});

// ROADMAP M8.2: ainda não há WhatsApp Business. No emulador o envio é simulado (só conta, não sai nada);
// publicada, a função recusa o pedido e não marca ninguém como avisado.
const envioSimulado = async () => console.log("[SIMULADO] aviso ao cuidador: nenhuma mensagem enviada");

exports.avisarCuidadores = onCall({
  region: "europe-west1",
  timeoutSeconds: 30,
  maxInstances: 2,
}, async request => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Inicie sessão.");
  const { toma } = request.data ?? {};
  if (typeof toma !== "string" || !/^[A-Za-z0-9_-]{1,128}$/.test(toma)) {
    throw new HttpsError("invalid-argument", "Toma inválida.");
  }
  if (process.env.FUNCTIONS_EMULATOR !== "true") {
    throw new HttpsError("failed-precondition", "O aviso por WhatsApp ainda não está disponível.");
  }
  try {
    return await avisarCuidadores({ db: getFirestore(), uid: request.auth.uid, tomaId: toma, enviar: envioSimulado });
  } catch (e) {
    if (e instanceof ErroAviso) throw new HttpsError(e.codigo, e.message);
    throw new HttpsError("unavailable", "Não foi possível tratar o aviso.");
  }
});
