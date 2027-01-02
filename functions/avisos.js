// ROADMAP M8.2 (RF19, RNF04): aviso ao cuidador quando uma toma não é confirmada no prazo.
// Recebe a base de dados e a função de envio, para se testar sem WhatsApp.
const HORAS_MAX_AVISO = 24;

class ErroAviso extends Error {
  constructor(codigo, mensagem) {
    super(mensagem);
    this.codigo = codigo;
  }
}

// só o nome do utente e a hora: nunca o nome do medicamento
function textoAviso(nome, dataHora) {
  const hora = new Intl.DateTimeFormat("pt-PT", {
    hour: "2-digit", minute: "2-digit", hour12: false, timeZone: "Europe/Lisbon",
  }).format(dataHora);
  return `${nome} ainda não confirmou a toma das ${hora}.`;
}

// o servidor volta a ver o estado e o prazo: não confia só no pedido do telemóvel
function podeAvisar(toma, prazoMinutos, agora) {
  const quando = toma?.dataHora?.toMillis?.();
  if (toma?.estado !== "naoConfirmada" || !quando) return false;
  const passou = agora - quando;
  return passou >= prazoMinutos * 60_000 && passou < HORAS_MAX_AVISO * 3_600_000;
}

async function avisarCuidadores({ db, uid, tomaId, enviar, agora = Date.now() }) {
  const utenteRef = db.collection("users").doc(uid);
  const tomaRef = utenteRef.collection("tomas").doc(tomaId);
  const [utente, cuidadores] = await Promise.all([
    utenteRef.get(),
    utenteRef.collection("cuidadores").where("estado", "==", "ativo").get(),
  ]);
  const nome = utente.get("nome")?.trim();
  if (!nome) throw new ErroAviso("failed-precondition", "Falta o nome do utente.");
  const prazo = utente.get("prazoConfirmacao") ?? 30;

  let enviados = 0;
  let falhas = 0;
  for (const cuidador of cuidadores.docs) {
    const campo = `avisados.${cuidador.id}`;
    // marca antes de enviar: dois pedidos ao mesmo tempo só enviam uma vez
    const toma = await db.runTransaction(async t => {
      const [doc, atual] = await Promise.all([t.get(tomaRef), t.get(cuidador.ref)]);
      const dados = doc.data();
      if (atual.get("estado") !== "ativo" || !podeAvisar(dados, prazo, agora) || dados.avisados?.[cuidador.id]) return null;
      t.update(tomaRef, { [campo]: new Date(agora) });
      return { dados, telefone: atual.get("telefone") };
    });
    if (!toma) continue;
    try {
      await enviar({ telefone: toma.telefone, texto: textoAviso(nome, toma.dados.dataHora.toDate()) });
      enviados++;
    } catch {
      // não saiu: tira a marca, para o telemóvel voltar a pedir
      const { FieldValue } = require("firebase-admin/firestore");
      await tomaRef.update({ [campo]: FieldValue.delete() });
      falhas++;
    }
  }
  if (falhas > 0) throw new ErroAviso("unavailable", "Não foi possível enviar todos os avisos.");
  return { enviados };
}

module.exports = { avisarCuidadores, podeAvisar, textoAviso, ErroAviso };
