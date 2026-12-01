param([string]$Jdk='',[switch]$SkipPackages)
$ErrorActionPreference='Stop'
$root=Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'Build-Helpers.ps1')

Write-Output '==> 1/5 Herramientas'
& (Join-Path $PSScriptRoot 'test.ps1')

Write-Output '==> 2/5 Núcleo Java'
& (Join-Path $root 'core/test.ps1') -Jdk $Jdk

Write-Output '==> 3/5 Prototipo web'
$nodeCmd=Get-Command node -ErrorAction SilentlyContinue
if(-not $nodeCmd){
 $supportNode=Join-Path (Get-SupportToolsRoot) 'node'
 if(Test-Path -LiteralPath (Join-Path $supportNode 'node.exe')){$env:PATH="$supportNode;$env:PATH"}
}
& node (Join-Path $root 'web/test.cjs')
if($LASTEXITCODE -ne 0){throw 'Fallaron las pruebas web'}

$winX64=Join-Path $root 'windows/build/Formas-al-oido-Windows-x64/Formas-al-oido.exe'
if(Test-Path -LiteralPath $winX64){
 Write-Output '==> 4/5 Windows (almacenamiento, motor y formulario)'
 & (Join-Path $root 'windows/test.ps1')
}else{
 Write-Output '==> 4/5 Windows omitido (ejecuta windows/build.ps1 para construirlo)'
}

$sums=Join-Path $root 'Formas al oído/SHA256SUMS.txt'
if(-not $SkipPackages -and (Test-Path -LiteralPath $sums)){
 Write-Output '==> 5/5 Verificación de paquetes de entrega'
 & (Join-Path $PSScriptRoot 'Verify-Packages.ps1')
}else{
 Write-Output '==> 5/5 Verificación de paquetes omitida'
}
Write-Output 'PASS: verificación completa finalizada.'
