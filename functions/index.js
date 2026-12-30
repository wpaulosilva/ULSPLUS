const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { consultarInfomed, pesquisarPorNome } = require("./infomed");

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
