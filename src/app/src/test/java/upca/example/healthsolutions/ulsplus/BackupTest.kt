package upca.example.healthsolutions.ulsplus

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// ROADMAP M10.2: a cópia local do Firestore (dados de saúde) e a sessão não vão para a cópia de segurança
class BackupTest {

    private fun regras(nome : String) = File("src/main/res/xml/$nome").readText()

    private fun excluiTudo(xml : String) =
        listOf("database", "sharedpref", "file").all { xml.contains("<exclude domain=\"$it\" path=\".\" />") }

    @Test
    fun androidNovo_nuvemETelemovelNovo() {
        val xml = regras("data_extraction_rules.xml")
        val nuvem = xml.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        val transferir = xml.substringAfter("<device-transfer>").substringBefore("</device-transfer>")
        assertTrue("cloud-backup", excluiTudo(nuvem))
        assertTrue("device-transfer", excluiTudo(transferir))
    }

    @Test
    fun androidAntigo() {
        assertTrue(excluiTudo(regras("backup_rules.xml")))
    }
}
