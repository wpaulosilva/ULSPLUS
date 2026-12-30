"""ROADMAP M4.2: envia medicamentos.json para o Firestore (medicamentos/{codigo}).

Sem --confirmar só mostra o que ia fazer. Não apaga nada.
"""
import argparse
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path

from pesquisa import campos_de_pesquisa

PASTA = Path(__file__).parent


def para_firestore(ficha):
    documento = {c: v for c, v in ficha.items() if c != "codigo"}  # o código é o id do documento
    documento["atualizadoEm"] = datetime.strptime(ficha["atualizadoEm"], "%Y-%m-%d").replace(tzinfo=timezone.utc)
    return documento


def com_pesquisa(ficha):
    """ROADMAP M4.3: a app pesquisa pelo início do nome ou da substância (as fichas da EMA não os têm)."""
    documento = para_firestore(ficha)
    for campo, texto in campos_de_pesquisa(ficha).items():
        documento.setdefault(campo, texto)
    return documento


def main():
    parser = argparse.ArgumentParser(description="Envia o catálogo de medicamentos para o Firestore")
    parser.add_argument("projeto", help="id do projeto Firebase")
    parser.add_argument("--confirmar", action="store_true", help="envia mesmo")
    parser.add_argument("--ficheiro", type=Path, default=PASTA / "medicamentos.json",
                        help="catálogo a enviar (por omissão o da EMA; o do Infomed está em infomed/)")
    args = parser.parse_args()

    if "GOOGLE_APPLICATION_CREDENTIALS" not in os.environ:
        sys.exit("Falta a chave da conta de serviço em GOOGLE_APPLICATION_CREDENTIALS (ver o README.md).")

    import firebase_admin
    from firebase_admin import firestore

    fichas = json.loads(args.ficheiro.read_text(encoding="utf-8"))["medicamentos"]
    firebase_admin.initialize_app(options={"projectId": args.projeto})
    catalogo = firestore.client().collection("medicamentos")
    existentes = {d.id for d in catalogo.list_documents()}
    codigos = {f["codigo"] for f in fichas}
    print(f"Projeto {args.projeto}: {len(codigos - existentes)} novas, {len(codigos & existentes)} a substituir.")
    if existentes - codigos and args.ficheiro.name == "medicamentos.json":
        print("No Firestore mas não no ficheiro (não são apagadas):", ", ".join(sorted(existentes - codigos)))
    if not args.confirmar:
        print("Nada foi enviado. Para enviar, junte --confirmar.")
        return
    for i in range(0, len(fichas), 100):
        lote = firestore.client().batch()
        for ficha in fichas[i:i + 100]:
            lote.set(catalogo.document(ficha["codigo"]), com_pesquisa(ficha))
        lote.commit()
    print(f"{len(fichas)} fichas enviadas.")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
