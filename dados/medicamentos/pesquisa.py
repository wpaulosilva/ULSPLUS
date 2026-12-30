"""ROADMAP M4.3: texto que a app usa para pesquisar no Firestore.

Tem de dar o mesmo que textoParaPesquisar() em PesquisaMedicamentos.kt
(os mesmos exemplos estão no PesquisaMedicamentosTest.kt e no test_infomed.py).
"""
import re
import unicodedata


def sem_acentos(texto):
    texto = unicodedata.normalize("NFD", texto.lower())
    return "".join(c for c in texto if not unicodedata.category(c).startswith("M"))


def palavras_para_pesquisar(texto):
    texto = sem_acentos(texto).replace("-", "")
    texto = re.sub(r"(\d)\.(\d)", r"\1,\2", texto)
    texto = re.sub(r"(\d)([a-z])", r"\1 \2", texto)
    return [p for p in re.split(r"[\s/;()+]+|,(?!\d)", texto) if p.strip()]


def texto_para_pesquisar(texto):
    return " ".join(palavras_para_pesquisar(texto or ""))


def campos_de_pesquisa(ficha):
    """nomePesquisa («benuron 500 mg comprimido») e substanciaPesquisa («paracetamol»)."""
    nome = " ".join(x for x in (ficha.get("nome"), ficha.get("dosagem"), ficha.get("forma")) if x)
    return {
        "nomePesquisa": texto_para_pesquisar(nome),
        "substanciaPesquisa": texto_para_pesquisar(" + ".join(ficha.get("substanciasAtivas") or [])),
    }
