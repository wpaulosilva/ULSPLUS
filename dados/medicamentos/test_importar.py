"""Testes do importador, com dados inventados e sem internet: python -m unittest"""
import json
import re
import unittest
from datetime import datetime, timezone
from pathlib import Path

import importar as imp
from enviar import para_firestore

CABECALHO = [(10, 10, "Número (UE)"), (100, 10, "Nome"), (150, 10, "Dosagem"), (200, 10, "Forma farmacêutica"), (300, 10, "Dimensão da embalagem")]


def linha(y, numero, dosagem, forma, embalagem):
    return [(10, y, f"EU/1/00/000/{numero}"), (100, y, "Medicamento A"), (150, y, dosagem), (200, y, forma), (300, y, embalagem)]


RESUMO = """EMA/123456/2020
Medicamento A (substância x / substância y)
Um resumo sobre Medicamento A e porque está autorizado na UE
O que é Medicamento A e para que é utilizado?
Texto inventado que diz para que serve este medicamento
de demonstração.
Como se utiliza Medicamento A?
Texto inventado que diz como se toma este medicamento.
Página 1/2
Como funciona Medicamento A?
Outro texto.
Quais são os riscos associados a Medicamento A?
Texto inventado que diz os cuidados a ter com o medicamento.
Outras informações sobre Medicamento A
Este resumo foi atualizado pela última vez em 09-2014.
"""
MEDICAMENTO = {
    "name_of_medicine": "Medicamento A", "international_non_proprietary_name_common_name": "substance x / substance y",
    "active_substance": "", "marketing_authorisation_developer_applicant_holder": "Laboratório", "medicine_url": "https://exemplo.pt",
}
COLUNAS_CSV = "codigo gtin numero_ue nome substancias forma dosagem apresentacao laboratorio fonte verificado_por verificado_em".split()


def caixa(**campos):
    return {**dict.fromkeys(COLUNAS_CSV, ""), "codigo": "0000001", "verificado_por": "equipa", "verificado_em": "2026-12-30", **campos}


class TabelaTest(unittest.TestCase):

    def test_celulas_em_duas_linhas_ficam_na_apresentacao_certa(self):
        pagina = CABECALHO + linha(30, "001", "2,5 mg", "Comprimido revestido", "60 x 1 comprimido") \
            + [(200, 40, "por película"), (300, 40, "(dose unitária)")] + linha(50, "002", "5 mg", "Cápsula", "14 cápsulas")
        linhas = imp.ler_linhas([pagina])
        self.assertEqual({"dosagem": "2,5 mg", "forma": "Comprimido revestido por película",
                          "embalagem": "60 x 1 comprimido (dose unitária)"}, linhas["EU/1/00/000/001"])
        self.assertEqual("5 mg", linhas["EU/1/00/000/002"]["dosagem"])

    def test_celulas_fora_da_altura_do_numero_nao_entram(self):
        pagina = CABECALHO + [(x, y + 5 if x > 10 else y, s) for x, y, s in linha(30, "001", "5 mg", "Cápsula", "14 cápsulas")]
        with self.assertRaises(imp.Problema):
            imp.ler_linhas([pagina])

    def test_dosagem_ou_embalagem_diferente_fica_de_fora(self):
        en = {n: {"dosagem": "2.5 mg", "forma": "Tablet", "embalagem": "10 tablets"} for n in "abc"}
        pt = {"a": {"dosagem": "2,5 mg", "forma": "Comprimido", "embalagem": "10 comprimidos"},
              "b": {"dosagem": "5 mg", "forma": "Comprimido", "embalagem": "10 comprimidos"},
              "c": {"dosagem": "2,5 mg", "forma": "Comprimido", "embalagem": "20 comprimidos"}}
        boas, recusadas = imp.conferir(pt, en)
        self.assertEqual(["a"], list(boas))
        self.assertEqual({"b", "c"}, set(recusadas))

    def test_dosagem_cortada_fica_de_fora(self):
        for dosagem in ("5 mg/dos eamento", "5mg+10 mg+15m g", "mg"):
            l = {"dosagem": dosagem, "forma": "Comprimido", "embalagem": "10"}
            self.assertEqual({}, imp.conferir({"a": l}, {"a": l})[0])
        for dosagem in ("2,5 mg", "24 mg/26 mg", "50 mg / 850 mg", "20 mg/ml", "70 mg/2800 IU"):
            l = {"dosagem": dosagem, "forma": "Comprimido", "embalagem": "10"}
            self.assertEqual(["a"], list(imp.conferir({"a": l}, {"a": l})[0]))

    def test_forma_com_duas_traducoes_fica_de_fora(self):
        en = {n: {"dosagem": "5 mg", "forma": "Tablet", "embalagem": "10"} for n in "ab"}
        pt = {"a": {"dosagem": "5 mg", "forma": "Comprimido", "embalagem": "10"},
              "b": {"dosagem": "5 mg", "forma": "Cápsula", "embalagem": "10"}}
        self.assertEqual({}, imp.conferir(pt, en)[0])


class ResumoTest(unittest.TestCase):

    def test_ficha_completa(self):
        linhas = {"EU/1/00/000/001": {"dosagem": "5 mg", "forma": "Comprimido", "embalagem": "10 comprimidos"}}
        ficha = imp.ficha_ema(MEDICAMENTO, linhas, RESUMO, ["2018-01-01", "2020-01-01"])[0]
        self.assertEqual("EU-1-00-000-001", ficha["codigo"])
        self.assertEqual(["Substância x", "Substância y"], ficha["substanciasAtivas"])
        self.assertEqual("Texto inventado que diz para que serve este medicamento de demonstração.", ficha["indicacoes"])
        self.assertEqual("Texto inventado que diz como se toma este medicamento.", ficha["comoTomar"])
        self.assertEqual("Texto inventado que diz os cuidados a ter com o medicamento.", ficha["precaucoes"])
        self.assertEqual("2014-09-01", ficha["atualizadoEm"])
        self.assertFalse(ficha["verificado"] or ficha["apresentacaoPt"])

    def test_numero_de_substancias_tem_de_bater_certo(self):
        with self.assertRaises(imp.Problema):
            imp.substancias("Medicamento A (substância x)", "Medicamento A", 2)

    def test_resumo_incompleto_nao_entra(self):
        with self.assertRaises(imp.Problema):
            imp.ficha_ema(MEDICAMENTO, {"x": {}}, "Medicamento A (x / y)", ["2020-01-01"])


class CaixasPortuguesasTest(unittest.TestCase):

    ema = [{"codigo": "EU-1-00-000-001", "numeroUe": "EU/1/00/000/001", "gtins": [], "apresentacaoPt": False, "nome": "Medicamento A"}]

    def test_caixa_ligada_a_ema_fica_no_lugar_da_ficha_europeia(self):
        fichas = imp.juntar_portuguesas(self.ema, [caixa(numero_ue="EU/1/00/000/001", gtin="0000000000017"[-13:])])
        self.assertEqual(1, len(fichas))
        self.assertEqual(("0000001", ["00000000000017"], True, "Medicamento A"),
                         (fichas[0]["codigo"], fichas[0]["gtins"], fichas[0]["apresentacaoPt"], fichas[0]["nome"]))
        self.assertEqual([], self.ema[0]["gtins"])

    def test_caixa_so_portuguesa(self):
        f = imp.juntar_portuguesas([], [caixa(nome="B", substancias="X; Y", forma="Xarope", dosagem="1 mg/ml", fonte="Caixa")])[0]
        self.assertEqual((["X", "Y"], "2026-12-30", False), (f["substanciasAtivas"], f["atualizadoEm"], f["verificado"]))
        self.assertNotIn("verificado_por", f)

    def test_erros_no_ficheiro_param_a_importacao(self):
        boa = dict(nome="B", substancias="X", forma="Xarope", dosagem="1 mg", fonte="Caixa")
        erradas = [caixa(**boa, gtin="00000000000018"), caixa(**{**boa, "codigo": "12"}), caixa(**{**boa, "verificado_por": ""}),
                   caixa(**{**boa, "dosagem": ""}), caixa(numero_ue="EU/1/00/000/999")]
        for errada in erradas:
            with self.assertRaises(imp.Problema):
                imp.juntar_portuguesas(self.ema, [errada])

    def test_mesmo_gtin_em_dois_medicamentos(self):
        boa = dict(nome="B", substancias="X", forma="Xarope", dosagem="1 mg", fonte="Caixa", gtin="00000000000017")
        with self.assertRaises(imp.Problema):
            imp.juntar_portuguesas([], [caixa(**boa), caixa(**{**boa, "codigo": "0000002"})])


class FicheiroGeradoTest(unittest.TestCase):
    """O medicamentos.json que vai para o Firestore."""

    fichas = json.loads((Path(__file__).parent / "medicamentos.json").read_text(encoding="utf-8"))["medicamentos"]

    def test_campos_obrigatorios(self):
        self.assertTrue(self.fichas)
        for f in self.fichas:
            for campo in ("nome", "substanciasAtivas", "forma", "dosagem", "fonte", "atualizadoEm"):
                self.assertTrue(f.get(campo), f"{f['codigo']}: {campo}")
            self.assertNotIn("/", f["codigo"])
            self.assertFalse(f["verificado"], "só um profissional pode marcar como verificado")
            self.assertEqual(f["codigo"].startswith("EU-"), not f["apresentacaoPt"])

    def test_campos_existem_no_modelo_da_app(self):
        modelo = Path(__file__).parents[2] / "src/app/src/main/java/upca/example/healthsolutions/ulsplus/models/Medicamento.kt"
        campos = set(re.findall(r"var (\w+) :", modelo.read_text(encoding="utf-8")))
        self.assertEqual(set(), {c for f in self.fichas for c in f} - campos)

    def test_codigos_sem_repeticoes(self):
        self.assertEqual(len(self.fichas), len({f["codigo"] for f in self.fichas}))

    def test_data_vira_timestamp(self):
        d = para_firestore({"codigo": "1", "nome": "A", "atualizadoEm": "2026-12-30"})
        self.assertEqual({"nome": "A", "atualizadoEm": datetime(2026, 12, 30, tzinfo=timezone.utc)}, d)


if __name__ == "__main__":
    unittest.main()
