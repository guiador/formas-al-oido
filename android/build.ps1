param([string]$AndroidSdk='', [string]$Jdk='', [string]$Ndk='', [string]$Cmake='', [switch]$CreateTestKey)
$ErrorActionPreference='Stop'
$keystore=Join-Path $PSScriptRoot 'private/formas-pruebas.jks'
if(-not(Test-Path -LiteralPath $keystore) -and -not $CreateTestKey){throw 'Falta private/formas-pruebas.jks. Recupera la clave existente para una actualización. Sólo para una identidad de pruebas nueva, indica -CreateTestKey.'}
& (Join-Path (Split-Path -Parent $PSScriptRoot) 'tools/Prepare-OpenAL.ps1') -Android -Ndk $Ndk -Cmake $Cmake
& (Join-Path (Split-Path -Parent $PSScriptRoot) 'tools/Prepare-Vision.ps1')
$workspace=Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path (Split-Path -Parent $workspace) 'tools/Build-Helpers.ps1')
$AndroidSdk=Resolve-ProjectAndroidSdk $AndroidSdk
$Jdk=Resolve-ProjectJdk $Jdk
$core=Join-Path (Split-Path -Parent $workspace) 'core'
$tools=Join-Path $AndroidSdk 'build-tools\35.0.0'
$androidJar=Join-Path $AndroidSdk 'platforms\android-36\android.jar'
foreach($required in @("$Jdk\bin\javac.exe","$tools\aapt2.exe",$androidJar)){if(-not(Test-Path -LiteralPath $required)){throw "No se encuentra: $required"}}
function Run([string]$exe,[string[]]$arguments){& $exe @arguments;if($LASTEXITCODE -ne 0){throw "Falló $exe, código $LASTEXITCODE"}}
$output=Join-Path $workspace 'build'
$classes=Join-Path $output 'classes'
$dex=Join-Path $output 'dex'
New-Item -ItemType Directory -Force -Path $output,$classes,$dex,(Join-Path $workspace 'private') | Out-Null
Reset-GeneratedDirectory $classes $output
Reset-GeneratedDirectory $dex $output
$sources=@(Get-ChildItem -LiteralPath (Join-Path $workspace 'src'),(Join-Path $core 'src'),(Join-Path $core '../audio/src') -Recurse -Filter '*.java' | ForEach-Object FullName)
Run "$Jdk\bin\javac.exe" (@('--release','8','-encoding','UTF-8','-classpath',($androidJar+';'+(Join-Path $core '../tools/ai-cache/android/classes.jar')+';'+(Join-Path $core '../tools/audio-cache/jna-android.jar')),'-d',$classes)+$sources)
Run "$Jdk\bin\jar.exe" @('--create','--file',"$output\classes.jar",'-C',$classes,'.')
Run "$Jdk\bin\java.exe" @('-cp',"$tools\lib\d8.jar",'com.android.tools.r8.D8','--lib',$androidJar,'--min-api','26','--output',$dex,"$output\classes.jar",(Join-Path $core "../tools/ai-cache/android/classes.jar"),(Join-Path $core "../tools/audio-cache/jna-android.jar"))
Run "$tools\aapt2.exe" @('link','-I',$androidJar,'--manifest',"$workspace\AndroidManifest.xml",'-A',"$core/assets",'-o',"$output\unsigned.apk")
Run "$Jdk\bin\jar.exe" @('--update','--file',"$output\unsigned.apk",'-C',$dex,'classes.dex','-C',(Join-Path $core '../tools/ai-cache/android'),'lib','-C',(Join-Path $core '../tools/audio-cache/android'),'lib')
# Windows aapt2 may store nested asset names with backslashes, and jar/PS5.1 may deflate resources.arsc.
$normalized=Join-Path $output 'normalized.apk'
if(Test-Path -LiteralPath $normalized){Remove-Item -LiteralPath $normalized}
$toolsOut=Join-Path $output 'tools'
New-Item -ItemType Directory -Force -Path $toolsOut | Out-Null
Run "$Jdk\bin\javac.exe" @('--release','8','-encoding','UTF-8','-d',$toolsOut,"$workspace\tools\NormalizeApk.java")
Run "$Jdk\bin\java.exe" @('-cp',$toolsOut,'NormalizeApk',"$output\unsigned.apk",$normalized)
Move-Item -LiteralPath $normalized -Destination "$output/unsigned.apk" -Force
Run "$tools\zipalign.exe" @('-f','4',"$output\unsigned.apk","$output\aligned.apk")
$keystore=Join-Path $workspace 'private\formas-pruebas.jks'
if(-not(Test-Path -LiteralPath $keystore)){Run "$Jdk\bin\keytool.exe" @('-genkeypair','-keystore',$keystore,'-storepass','android','-keypass','android','-alias','formas-pruebas','-keyalg','RSA','-keysize','3072','-validity','10000','-dname','CN=Formas al oido Prototype, O=Local development, C=PE')}
$final=Join-Path (Split-Path -Parent $workspace) 'Formas al oído/Android'
New-Item -ItemType Directory -Force -Path $final | Out-Null
$apk=Join-Path $final 'Formas-al-oido-0.13.0.apk'
Run "$Jdk\bin\java.exe" @('-jar',"$tools\lib\apksigner.jar",'sign','--v4-signing-enabled','false','--ks',$keystore,'--ks-key-alias','formas-pruebas','--ks-pass','pass:android','--key-pass','pass:android','--out',$apk,"$output\aligned.apk")
Run "$Jdk\bin\java.exe" @('-jar',"$tools\lib\apksigner.jar",'verify','--verbose',$apk)
Run "$tools\zipalign.exe" @('-c','4',$apk)
# aapt on Windows cannot decode accented absolute paths; a relative filename avoids that limitation.
Push-Location -LiteralPath $final
try{Run "$tools\aapt.exe" @('dump','badging',(Split-Path -Leaf $apk))}finally{Pop-Location}
Get-FileHash -Algorithm SHA256 -LiteralPath $apk | Format-List
Write-Output "APK: $apk"
