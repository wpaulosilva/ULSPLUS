"""Testes do importador do Infomed, com uma página inventada e sem internet: python -m unittest"""
import unittest

import infomed
from enviar import com_pesquisa
from pesquisa import texto_para_pesquisar

# uma página de detalhes reduzida ao que o importador lê (dados inventados)
PAGINA = """<div><span id="detalheMedNomeMed">Medicamento A</span></div>
<div><label>Substância Ativa/DCI:</label></div><div>Substância X + Substância Y</div>
<div><label>Forma Farmacêutica:</label></div><div>Comprimido revestido por película</div>
<div><label>Dosagem:</label></div><div>500 mg + 10 mg</div>
<div><label>Titular de AIM:</label></div><div>Laboratório Z, S.A.</div>
<form><div id="carousel-big">
<div class="ui-panelgrid ui-widget ui-panelgrid-blank embalagem-main-panel"><div class="card-header x"><span>Blister</span><span>20 unidade(s)</span><span>Comercializado</span></div></div>
<div><label>Número de Registo:</label></div><div>1234567</div><div><label>CNPEM:</label></div><div>50000001</div>
<div class="ui-panelgrid ui-widget ui-panelgrid-blank embalagem-main-panel"><div class="card-header x"><span>Blister</span><span>60 unidade(s)</span><span>Não Comercializado</span></div></div>
<div><label>Número de Registo:</label></div><div>7654321</div>
</div></form>"""


class TestInfomed(unittest.TestCase):

    def test_le_a_ficha_e_as_embalagens(self):
        ficha = infomed.ler_ficha(PAGINA)
        self.assertEqual(ficha["nome"], "Medicamento A")
        self.assertEqual(ficha["dci"], "Substância X + Substância Y")
        self.assertEqual(ficha["titular"], "Laboratório Z, S.A.")
        self.assertEqual([e["registo"] for e in ficha["apresentacoes"]], ["1234567", "7654321"])
        self.assertEqual(ficha["apresentacoes"][0]["embalagem"], "Blister 20 unidade(s)")
        self.assertEqual(ficha["apresentacoes"][1]["estado"], "Não Comercializado")

    def test_so_entram_as_caixas_comercializadas(self):
        documentos = infomed.para_catalogo(infomed.ler_ficha(PAGINA), "2026-12-30")
        self.assertEqual(len(documentos), 1)
        d = documentos[0]
        self.assertEqual(d["codigo"], "1234567")
        self.assertTrue(d["apresentacaoPt"])
        self.assertFalse(d["verificado"])
        self.assertEqual(d["substanciasAtivas"], ["Substância X", "Substância Y"])
        self.assertEqual(d["apresentacao"], "Blister 20 unidade(s)")
        self.assertEqual(d["fonte"], infomed.FONTE)
        self.assertEqual(d["nomePesquisa"], "medicamento a 500 mg 10 mg comprimido revestido por pelicula")
        self.assertEqual(d["substanciaPesquisa"], "substancia x substancia y")
        self.assertNotIn("indicacoes", d)  # o Infomed não tem estes textos: não se inventam

    def test_temporariamente_indisponivel_tambem_entra(self):
        self.assertTrue(infomed.a_venda("Temporariamente indisponível até 07/05/2027"))
        self.assertTrue(infomed.a_venda("Comercializado"))
        self.assertFalse(infomed.a_venda("Não Comercializado"))

    def test_numero_de_registo_invalido_fica_de_fora(self):
        ficha = {"nome": "B", "dci": "X", "apresentacoes": [{"registo": "12345", "estado": "Comercializado"}]}
        self.assertEqual(infomed.para_catalogo(ficha, "2026-12-30"), [])

    def test_valores_em_falta_nao_se_preenchem(self):
        ficha = {"nome": "B", "dci": "X", "dosagem": "N/A",
                 "apresentacoes": [{"registo": "1111111", "estado": "Comercializado"}]}
        self.assertNotIn("dosagem", infomed.para_catalogo(ficha, "2026-12-30")[0])

    # os mesmos exemplos estão em PesquisaMedicamentosTest.kt: a app pesquisa com o mesmo texto
    def test_texto_igual_ao_da_app(self):
        self.assertEqual(texto_para_pesquisar("Ben-u-ron 500mg"), "benuron 500 mg")
        self.assertEqual(texto_para_pesquisar("Ácido  Acetilsalicílico 2.5 mg"), "acido acetilsalicilico 2,5 mg")
        self.assertEqual(texto_para_pesquisar("Amoxicilina + Ácido clavulânico"), "amoxicilina acido clavulanico")
        self.assertEqual(texto_para_pesquisar("Comprimido revestido por película"), "comprimido revestido por pelicula")

    def test_enviar_junta_os_campos_de_pesquisa_as_fichas_da_ema(self):
        ficha = {"codigo": "EU-1", "nome": "Ebixa", "dosagem": "10 mg", "forma": "Comprimidos",
                 "substanciasAtivas": ["Cloridrato de memantina"], "atualizadoEm": "2011-10-01"}
        documento = com_pesquisa(ficha)
        self.assertEqual(documento["nomePesquisa"], "ebixa 10 mg comprimidos")
        self.assertEqual(documento["substanciaPesquisa"], "cloridrato de memantina")
        self.assertNotIn("codigo", documento)


if __name__ == "__main__":
    unittest.main()
