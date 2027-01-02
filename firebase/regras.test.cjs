// ROADMAP M7.2 / M7.3: testes das regras dos pontos, trocas e parceiros.
// Corre só no emulador local (projeto demo-ulsplus), sem dados reais:
//   npx firebase-tools emulators:exec --project demo-ulsplus --config firebase/demo.json --only firestore "node firebase/regras.test.cjs"
const assert = require("node:assert/strict");

const projeto = "demo-ulsplus";
const base = "http://127.0.0.1:8080/v1/projects/" + projeto + "/databases/(default)/documents";

// token sem assinatura, aceite apenas pelo emulador
function token(uid) {
    const b64 = (o) => Buffer.from(JSON.stringify(o)).toString("base64url");
    const agora = Math.floor(Date.now() / 1000);
    return b64({alg: "none", typ: "JWT"}) + "." + b64({
        iss: "https://securetoken.google.com/" + projeto, aud: projeto, iat: agora, exp: agora + 3600,
        auth_time: agora, sub: uid, user_id: uid, firebase: {sign_in_provider: "password", identities: {}}
    }) + ".";
}

function valor(v) {
    if (v === "__agora__") return null;
    if (typeof v === "number") return {integerValue: String(v)};
    if (typeof v === "boolean") return {booleanValue: v};
    if (typeof v === "string") return {stringValue: v};
    if (v instanceof Date) return {timestampValue: v.toISOString()};
    if (Array.isArray(v)) return {arrayValue: {values: v.map(valor)}};
    return {mapValue: {fields: Object.fromEntries(Object.entries(v).map(([k, x]) => [k, valor(x)]).filter(([, x]) => x))}};
}

// escreve com um commit, para poder usar a hora do servidor (como o FieldValue da app)
async function escrever(uid, caminho, campos, {agora = [], incrementos = {}, mascara = null} = {}) {
    const nome = "projects/" + projeto + "/databases/(default)/documents/" + caminho;
    const write = {update: {name: nome, fields: valor(campos).mapValue.fields}};
    if (mascara) write.updateMask = {fieldPaths: mascara};
    const transforms = [
        ...agora.map((f) => ({fieldPath: f, setToServerValue: "REQUEST_TIME"})),
        ...Object.entries(incrementos).map(([f, n]) => ({fieldPath: f, increment: {integerValue: String(n)}}))
    ];
    if (transforms.length) write.updateTransforms = transforms;
    const headers = {"Content-Type": "application/json", Authorization: "Bearer " + (uid ? token(uid) : "owner")};
    const r = await fetch(base + ":commit", {method: "POST", headers, body: JSON.stringify({writes: [write]})});
    return r.ok;
}

async function ler(uid, caminho) {
    const r = await fetch(base + "/" + caminho, {headers: {Authorization: "Bearer " + token(uid)}});
    return r.ok;
}

const consentimento = new Date("2026-12-31T10:00:00Z");
async function novaConta(uid) {
    assert.ok(await escrever(uid, "users/" + uid,
        {id: uid, nome: "Teste", prazoConfirmacao: 30, pontosAcumulados: 0, consentimentoEm: consentimento}));
}

const ganhar = (uid, atividade, pontos) => escrever(uid, "users/" + uid, {},
    {mascara: ["atividades.`" + atividade + "`"], agora: ["atividades.`" + atividade + "`"], incrementos: {pontosAcumulados: pontos}});

const trocar = (uid, id, parceiro, pontos) => escrever(uid, "users/" + uid,
    {trocas: {[id]: {parceiro, pontos}}},
    {mascara: ["trocas.`" + id + "`"], agora: ["trocas.`" + id + "`.em"], incrementos: {pontosGastos: pontos}});

async function main() {
    if (process.env.FIRESTORE_EMULATOR_HOST !== "127.0.0.1:8080") throw new Error("Só no emulador local.");
    const resultados = [];
    async function caso(nome, f) {
        try { await f(); resultados.push("ok  " + nome); }
        catch (e) { resultados.push("FALHOU " + nome + ": " + e.message); process.exitCode = 1; }
    }

    // parceiros inventados, só para o teste (a ULS cria os verdadeiros na consola)
    assert.ok(await escrever(null, "parceiros/teste-a", {nome: "Parceiro de teste A", descricao: "10% de desconto", pontos: 30, ativo: true}));
    assert.ok(await escrever(null, "parceiros/teste-inativo", {nome: "Parceiro inativo", descricao: "x", pontos: 10, ativo: false}));

    // quiz e administrador inventados, só para o teste
    const quiz = {titulo: "Quiz de teste", ativo: true, perguntas: [
        {pergunta: "P1", respostas: ["a", "b"], certa: 0, explicacao: "x"},
        {pergunta: "P2", respostas: ["a", "b"], certa: 1, explicacao: "x"}]};
    assert.ok(await escrever(null, "quizzes/teste", quiz));
    assert.ok(await escrever(null, "admins/uls", {nome: "Administrador de teste"}));

    await caso("criar conta como antes (0 pontos)", () => novaConta("ana"));
    await caso("resposta certa dá 5 pontos", async () => assert.ok(await ganhar("ana", "quiz_teste_0", 5)));
    await caso("a mesma pergunta não conta duas vezes", async () => assert.equal(await ganhar("ana", "quiz_teste_0", 5), false));
    await caso("pergunta que não existe no quiz não dá pontos", async () => {
        assert.equal(await ganhar("ana", "quiz_teste_9", 5), false);
        assert.equal(await ganhar("ana", "quiz_naoexiste_0", 5), false);
    });
    await caso("não pode dar mais pontos do que vale", async () => {
        assert.equal(await ganhar("ana", "quiz_teste_1", 50), false);
        assert.equal(await ganhar("ana", "jogo-memoria", 500), false);
    });
    await caso("atividade que não existe não dá pontos", async () => assert.equal(await ganhar("ana", "tomar-medicacao", 20), false));
    await caso("não pode mudar os pontos à mão", async () =>
        assert.equal(await escrever("ana", "users/ana", {pontosAcumulados: 999}, {mascara: ["pontosAcumulados"]}), false));
    await caso("não pode ganhar pontos na conta de outra pessoa", async () => {
        await novaConta("rui");
        assert.equal(await escrever("ana", "users/rui", {}, {mascara: ["atividades.`jogo-memoria`"], agora: ["atividades.`jogo-memoria`"], incrementos: {pontosAcumulados: 10}}), false);
    });
    await caso("mudar o nome continua a funcionar", async () =>
        assert.ok(await escrever("ana", "users/ana", {nome: "Ana", prazoConfirmacao: 60}, {mascara: ["nome", "prazoConfirmacao"]})));
    // ana tem 5 pontos; o parceiro pede 30
    await caso("trocar sem pontos suficientes é recusado", async () => assert.equal(await trocar("ana", "t1", "teste-a", 30), false));
    await caso("trocar com pontos suficientes", async () => {
        assert.ok(await ganhar("ana", "checklist-casa-segura", 20));
        assert.ok(await ganhar("ana", "quiz_teste_1", 5));
        assert.ok(await trocar("ana", "t1", "teste-a", 30));
    });
    await caso("não pode gastar menos do que o parceiro pede", async () => {
        assert.ok(await ganhar("ana", "jogo-memoria", 10));
        assert.equal(await trocar("ana", "t2", "teste-a", 1), false);
    });
    await caso("parceiro inativo ou inexistente é recusado", async () => {
        assert.equal(await trocar("ana", "t3", "teste-inativo", 10), false);
        assert.equal(await trocar("ana", "t4", "nao-existe", 0), false);
    });
    // 40 ganhos e 30 gastos: sobram 10, não chega para outra troca de 30
    await caso("o saldo não fica negativo", async () => assert.equal(await trocar("ana", "t5", "teste-a", 30), false));
    await caso("a troca feita não se pode apagar nem mudar", async () =>
        assert.equal(await escrever("ana", "users/ana", {trocas: {t1: {parceiro: "teste-a", pontos: 0}}}, {mascara: ["trocas"]}), false));
    await caso("cuidadores: só o servidor muda o estado", async () => {
        const c = "users/ana/cuidadores/1";
        const dados = {id: "1", nome: "Cuidador de teste", telefone: "900 000 000", estado: "porContactar"};
        assert.equal(await escrever("ana", c, {...dados, estado: "ativo"}), false);
        assert.ok(await escrever("ana", c, dados));
        assert.equal(await escrever("ana", c, {estado: "ativo"}, {mascara: ["estado"]}), false);
        assert.ok(await escrever(null, c, {estado: "parou"}, {mascara: ["estado"]}));
        assert.ok(await escrever("ana", c, {nome: "Outro nome"}, {mascara: ["nome"]}));
        assert.equal(await escrever("ana", c, dados), false);
        assert.equal(await escrever("ana", c, {telefone: "900 000 001"}, {mascara: ["telefone"]}), false);
        assert.ok(await escrever("ana", c, {...dados, telefone: "900 000 001"}));
        assert.equal(await escrever("rui", c, dados), false);
        assert.equal(await ler("rui", c), false);
        // contacto antigo, sem estado
        assert.ok(await escrever("ana", "users/ana/cuidadores/2", {id: "2", nome: "Antigo", telefone: "900 000 002"}));
        assert.ok(await escrever("ana", "users/ana/cuidadores/2", {nome: "Antigo B"}, {mascara: ["nome"]}));
    });
    // ROADMAP M10.2: uma segunda conta e quem não tem sessão não chegam aos dados de ninguém
    await caso("outra conta ou sem sessão: não lê, não muda e não lista", async () => {
        for (const sub of ["medicacoes", "tomas", "perguntas", "cuidadores", "checklist"]) {
            const caminho = "users/ana/" + sub + "/privado";
            assert.ok(await escrever(null, caminho, {nome: "x", telefone: "900 000 000"}));
            assert.ok(await ler("ana", caminho));
            assert.equal(await ler("rui", caminho), false);
            assert.equal(await ler("rui", "users/ana/" + sub), false);
            assert.equal(await escrever("rui", caminho, {nome: "y", telefone: "900 000 000"}), false);
            assert.equal((await fetch(base + "/" + caminho)).ok, false);
            const apagar = (uid) => fetch(base + "/" + caminho, {method: "DELETE", headers: {Authorization: "Bearer " + token(uid)}});
            assert.equal((await apagar("rui")).ok, false);
            assert.ok((await apagar("ana")).ok);
        }
        assert.equal(await ler("rui", "users/ana"), false);
        assert.equal(await ler("rui", "users"), false);
        assert.equal(await ler("ana", "users/ana/outra/x"), false);
    });
    await caso("utente: lê parceiros e quizzes mas não escreve", async () => {
        assert.ok(await ler("ana", "parceiros/teste-a"));
        assert.ok(await ler("ana", "quizzes/teste"));
        assert.equal(await escrever("ana", "parceiros/meu", {nome: "x", descricao: "x", pontos: 10, ativo: true}), false);
        assert.equal(await escrever("ana", "quizzes/meu", quiz), false);
        assert.equal(await escrever("ana", "admins/ana", {nome: "x"}), false);
    });
    await caso("administrador da ULS escreve parceiros e quizzes", async () => {
        assert.ok(await escrever("uls", "parceiros/novo", {nome: "Parceiro novo", descricao: "x", pontos: 15, ativo: true}));
        assert.ok(await escrever("uls", "quizzes/novo", quiz));
        assert.ok(await escrever("uls", "quizzes/com-fonte", {...quiz, fonte: "ULSBE"}));
        assert.equal(await escrever("uls", "quizzes/fonte-errada", {...quiz, fonte: 3}), false);
        assert.ok(await ler("uls", "admins/uls"));
        assert.equal(await ler("ana", "admins/uls"), false);
    });
    await caso("administrador não grava dados errados", async () => {
        assert.equal(await escrever("uls", "parceiros/mau", {nome: "x", pontos: -5, ativo: true}), false);
        assert.equal(await escrever("uls", "quizzes/Mau_Id", quiz), false);
        assert.equal(await escrever("uls", "quizzes/vazio", {titulo: "x", ativo: true, perguntas: []}), false);
    });

    console.log(resultados.join("\n"));
    console.log(resultados.filter((r) => r.startsWith("ok")).length + " de " + resultados.length + " casos passaram");
}

main().catch((e) => { console.error(e); process.exit(1); });
