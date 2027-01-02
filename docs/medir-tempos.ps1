# ROADMAP M10.1 (RNF03): mede a abertura da app e da lista de medicação num Android ligado por USB.
# Antes: instalar a app, entrar com uma conta de teste com pelo menos um medicamento e deixar o ecrã ligado.
# Uso:   .\docs\medir-tempos.ps1            (10 vezes)
#        .\docs\medir-tempos.ps1 -Vezes 5 -Aparelho emulator-5554
param([int]$Vezes = 10, [string]$Aparelho = "", [string]$Pacote = "upca.example.healthsolutions.ulsplus")

$adb = "adb"
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { $adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" }
$alvo = @(); if ($Aparelho) { $alvo = @("-s", $Aparelho) }
function Invoke-Adb { & $adb @alvo @args }

$atividade = "$Pacote/upca.example.healthsolutions.ulsplus.MainActivity"
$modelo = "$(Invoke-Adb shell getprop ro.product.model)".Trim()
if (-not $modelo) { Write-Host "Nenhum Android ligado. Veja 'adb devices'."; exit 1 }
$versao = "$(Invoke-Adb shell getprop ro.build.version.release)".Trim()

$janela = @(); $inicio = @(); $lista = @(); $g = $null
for ($i = 1; $i -le $Vezes; $i++) {
    # fecha sem «Forçar paragem», que apagava os lembretes
    Invoke-Adb shell input keyevent 3 | Out-Null
    Start-Sleep -Milliseconds 1500
    Invoke-Adb shell am kill $Pacote | Out-Null
    Start-Sleep -Milliseconds 500
    if ("$(Invoke-Adb shell pidof $Pacote)".Trim()) { Write-Host "A app não fechou; esta vez não conta."; continue }
    Invoke-Adb logcat -c | Out-Null
    # começa do zero: sem isto o Android podia reabrir no último ecrã em vez do Início
    $r = (Invoke-Adb shell am start -W --activity-clear-task -n $atividade) -join " "
    if ($r -match "TotalTime: (\d+)") { $janela += [int]$Matches[1] }

    # o Android escreve «Fully drawn» quando o Início tem a próxima toma
    $ms = $null
    for ($t = 0; $t -lt 20 -and $null -eq $ms; $t++) {
        Start-Sleep -Milliseconds 300
        $log = (Invoke-Adb logcat -d) -match "Fully drawn $Pacote" | Select-Object -Last 1
        if ($log -match "\+(?:(\d+)s)?(\d+)ms") { $ms = 1000 * [int]("0" + $Matches[1]) + [int]$Matches[2] }
    }
    if ($null -eq $ms) { Write-Host "O Início não ficou pronto. A conta tem sessão iniciada?"; continue }
    $inicio += $ms

    # carrega no separador Medicação
    if (-not $g) {
    Invoke-Adb shell uiautomator dump /sdcard/ulsplus.xml | Out-Null
    $xml = (Invoke-Adb shell cat /sdcard/ulsplus.xml) -join ""
    Invoke-Adb shell rm /sdcard/ulsplus.xml | Out-Null
    $nos = [regex]::Matches($xml, 'text="Medica[^" ]{2,6}o"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"')
    if ($nos.Count -eq 0) { Write-Host "Não encontrei o separador Medicação."; continue }
    $g = $nos[$nos.Count - 1].Groups
    }
    Invoke-Adb shell input tap ([int](([int]$g[1].Value + [int]$g[3].Value) / 2)) ([int](([int]$g[2].Value + [int]$g[4].Value) / 2)) | Out-Null
    $ms = $null
    for ($t = 0; $t -lt 20 -and $null -eq $ms; $t++) {
        Start-Sleep -Milliseconds 300
        $log = (Invoke-Adb logcat -d -s desempenho) -match "lista de medicacao" | Select-Object -Last 1
        if ($log -match "lista de medicacao: (\d+) ms") { $ms = [int]$Matches[1] }
    }
    if ($null -eq $ms) { Write-Host "A lista não apareceu. A conta tem medicamentos?" } else { $lista += $ms }
    Write-Host "$i de $Vezes"
}

function Get-Linha($nome, $valores, $limite) {
    if ($valores.Count -eq 0) { return "| $nome | sem medições | | $limite | |" }
    $o = @($valores | Sort-Object)
    $mediana = $o[[int][math]::Floor($o.Count / 2)]
    $certo = if ($o[-1] -lt $limite) { "Sim" } else { "Não" }
    "| $nome ($($o.Count) vezes) | $mediana | $($o[-1]) | $limite | $certo |"
}
Write-Output ""
Write-Output "**$modelo, Android $versao, $(Get-Date -Format 'dd/MM/yyyy')**"
Write-Output ""
Write-Output "| Medida | Mediana (ms) | Pior (ms) | Limite (ms) | Cumpre |"
Write-Output "| --- | --- | --- | --- | --- |"
Write-Output (Get-Linha "Primeiro ecrã visível" $janela 3000)
Write-Output (Get-Linha "Início com a próxima toma" $inicio 3000)
Write-Output (Get-Linha "Lista de medicação" $lista 2000)
