// Executado pelo Firebase CLI, exclusivamente no projeto local demo-ulsplus.
const fs = require("node:fs");
const path = require("node:path");
const { execFileSync } = require("node:child_process");

const project = "demo-ulsplus";
const firestore = "http://127.0.0.1:8080/v1/projects/" + project + "/databases/(default)/documents";
const auth = "http://127.0.0.1:9099/identitytoolkit.googleapis.com/v1/accounts:";
const email = "demo@example.test";
const password = "Teste1234";

async function post(url, data, token = "owner") {
    const response = await fetch(url, {
        method: "POST",
        headers: {"Content-Type": "application/json", ...(token && {Authorization: "Bearer " + token})},
        body: JSON.stringify(data)
    });
    if (!response.ok) throw new Error("Falha no emulador local (" + response.status + ") em " + url.split("?")[0]);
    return response.json();
}

function field(value) {
    if (value === null) return {nullValue: null};
    if (Array.isArray(value)) return {arrayValue: {values: value.map(field)}};
    if (typeof value === "boolean") return {booleanValue: value};
    if (typeof value === "string") return {stringValue: value};
    throw new Error("Tipo inesperado no catálogo");
}

// igual ao dados/medicamentos/pesquisa.py: sem estes campos «Escolher da lista» não encontra nada
function textoParaPesquisar(texto) {
    return (texto || "").toLowerCase().normalize("NFD").replace(/\p{M}/gu, "").replace(/-/g, "")
        .replace(/(\d)\.(\d)/g, "$1,$2").replace(/(\d)([a-z])/g, "$1 $2")
        .split(/[\s/;()+]+|,(?!\d)/).filter(p => p.trim()).join(" ");
}

function camposDePesquisa(ficha) {
    return {
        nomePesquisa: textoParaPesquisar([ficha.nome, ficha.dosagem, ficha.forma].filter(Boolean).join(" ")),
        substanciaPesquisa: textoParaPesquisar((ficha.substanciasAtivas || []).join(" + "))
    };
}

async function main() {
    if (process.env.FIRESTORE_EMULATOR_HOST !== "127.0.0.1:8080" ||
        process.env.FIREBASE_AUTH_EMULATOR_HOST !== "127.0.0.1:9099") {
        throw new Error("Inicie os emuladores locais com a configuração firebase/demo.json.");
    }
    const file = path.join(__dirname, "../dados/medicamentos/medicamentos.json");
    const {medicamentos} = JSON.parse(fs.readFileSync(file, "utf8"));
    const writes = medicamentos.map(({codigo, atualizadoEm, ...data}) => {
        const fields = Object.fromEntries(Object.entries({...data, ...camposDePesquisa(data)}).map(([k, v]) => [k, field(v)]));
        fields.atualizadoEm = {timestampValue: atualizadoEm + "T00:00:00Z"};
        return {update: {name: "projects/" + project + "/databases/(default)/documents/medicamentos/" + codigo, fields}};
    });
    for (let i = 0; i < writes.length; i += 100) {
        await post(firestore + ":commit", {writes: writes.slice(i, i + 100)});
    }
    const credentials = {email, password, returnSecureToken: true};
    const login = await fetch(auth + "signInWithPassword?key=demo", {
        method: "POST", headers: {"Content-Type": "application/json"}, body: JSON.stringify(credentials)
    });
    if (!login.ok) {
        const code = (await login.json()).error?.message;
        if (!["EMAIL_NOT_FOUND", "INVALID_LOGIN_CREDENTIALS"].includes(code)) {
            throw new Error("Falha na conta local: " + code);
        }
        const user = await post(auth + "signUp?key=demo", credentials, null);
        const fields = {
            id: field(user.localId), nome: field("Maria"), prazoConfirmacao: {integerValue: "30"},
            pontosAcumulados: {integerValue: "0"}, consentimentoEm: {timestampValue: new Date().toISOString()}
        };
        await post(firestore + "/users?documentId=" + user.localId, {fields}, user.idToken);
    }
    await post(auth + "signInWithPassword?key=demo", credentials, null);
    console.log("Conta local pronta. " + writes.length + " fichas carregadas.");
    console.log("Entrar com " + email + " e a palavra-passe " + password);
    if (process.env.ULS_DEMO_TEST === "1") return;
    if (process.env.ULS_ADB) {
        const adb = (...args) => execFileSync(process.env.ULS_ADB, args, {stdio: "inherit"});
        adb("reverse", "tcp:9099", "tcp:9099");
        adb("reverse", "tcp:8080", "tcp:8080");
        adb("install", "-r", path.resolve("ULSPLUS-demo.apk"));
        adb("shell", "am", "start", "-n", "upca.example.healthsolutions.ulsplus.demo/upca.example.healthsolutions.ulsplus.MainActivity");
    }
    console.log("Mantenha esta janela aberta. Ctrl+C termina a sessão local.");
    setInterval(() => {}, 60_000);
}

main().catch(error => {
    console.error(error.message);
    process.exitCode = 1;
});
