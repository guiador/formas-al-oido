$ErrorActionPreference='Stop'
$root=$PSScriptRoot
. (Join-Path (Split-Path -Parent $root) 'tools/Build-Helpers.ps1')
$out=Join-Path $root 'tests/out/storage'
Reset-GeneratedDirectory $out (Join-Path $root 'tests')
$csc=Join-Path $env:WINDIR 'Microsoft.NET/Framework64/v4.0.30319/csc.exe'
$response=Join-Path $out 'checks.rsp'
@('/nologo','/reference:System.Web.Extensions.dll',('/out:"'+(Join-Path $out 'checks.exe')+'"'),('"'+(Join-Path $root 'src/LocalStorage.cs')+'"'),('"'+(Join-Path $root 'tests/storage-checks.cs')+'"')) | Set-Content -LiteralPath $response -Encoding UTF8
& $csc "@$response"
if($LASTEXITCODE -ne 0){throw 'Compilación de pruebas de persistencia fallida'}
& "$out/checks.exe" $out
if($LASTEXITCODE -ne 0){throw 'Pruebas de persistencia Windows fallidas'}
