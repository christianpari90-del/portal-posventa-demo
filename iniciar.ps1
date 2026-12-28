# Abre las cuatro partes de la demostración, cada una en su ventana. Para detenerlas, cierra las ventanas.
# Requisitos: JDK 21 o superior y Node.js. La primera vez descarga dependencias y tarda unos minutos.
$raiz = $PSScriptRoot
$jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -ErrorAction SilentlyContinue |
  Where-Object { $_.Name -match '^jdk-(\d+)' -and [int]$Matches[1] -ge 21 } | Sort-Object Name | Select-Object -Last 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName }

Set-Location $raiz
& .\mvnw.cmd -B -q package -DskipTests
if ($LASTEXITCODE) { Write-Error 'No compiló el backend.'; exit 1 }
if (-not (Test-Path "$raiz\portal\node_modules")) { npm --prefix portal ci }

$java = if ($env:JAVA_HOME) { "$env:JAVA_HOME\bin\java.exe" } else { 'java' }
Start-Process $java -ArgumentList '-jar', 'servicios-simulados\target\servicios-simulados-1.0.0.jar' -WorkingDirectory $raiz
Start-Process $java -ArgumentList '-jar', 'bff\target\bff-1.0.0.jar' -WorkingDirectory $raiz
Start-Process cmd -ArgumentList '/k', 'npm run start:visitas' -WorkingDirectory "$raiz\portal"
Start-Process cmd -ArgumentList '/k', 'npm run start:shell' -WorkingDirectory "$raiz\portal"
Write-Host 'Abre http://localhost:4200 en unos 20 segundos.'
