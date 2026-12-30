const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { consultarInfomed } = require("./infomed");

exports.consultarMedicamento = onCall({
  region: "europe-west1",
  timeoutSeconds: 20,
  maxInstances: 2,
  concurrency: 4,
}, async request => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Inicie sessão.");
  const numero = request.data?.numero;
  if (typeof numero !== "string" || !/^[0-9]{7}$/.test(numero)) {
    throw new HttpsError("invalid-argument", "Indique os sete algarismos do número de registo.");
  }
  try {
    return await consultarInfomed(numero);
  } catch {
    throw new HttpsError("unavailable", "Não foi possível consultar o Infomed.");
  }
});
