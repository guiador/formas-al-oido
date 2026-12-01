param([string]$Jdk='')
$ErrorActionPreference='Stop'
$workspace=Split-Path -Parent $MyInvocation.MyCommand.Path
. (Join-Path (Split-Path -Parent $workspace) 'tools/Build-Helpers.ps1')
$Jdk=Resolve-ProjectJdk $Jdk
$javac=Resolve-JavaTool $Jdk 'javac'
$java=Resolve-JavaTool $Jdk 'java'
$out=Join-Path $workspace 'tests/out'
Reset-GeneratedDirectory $out (Join-Path $workspace 'tests')
$sources=@(Get-ChildItem -LiteralPath "$workspace/src","$workspace/tests" -Recurse -Filter '*.java' | ForEach-Object FullName)
& $javac --release 8 -encoding UTF-8 -d $out @sources
if($LASTEXITCODE -ne 0){throw 'Compilación de pruebas del núcleo fallida'}
& $java -cp $out CoreChecks "$workspace/assets/kemar.bin"
if($LASTEXITCODE -ne 0){throw 'Pruebas de geometría/audio fallidas'}
& $java -cp $out ImageChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de extracción de imágenes fallidas'}
& $java -cp $out TraceChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de trazado y lectura fallidas'}
& $java -cp $out OrientationChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de orientación, pausa y autoría fallidas'}
& $java -cp $out VisionChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de regiones y proveedores de IA fallidas'}
& $java -cp $out SceneMapChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de nodos y contacto unificado fallidas'}
& $java -cp $out VoiceChecks "$workspace/assets/voice/genny-es.bin" "$out/genny-matematicas.wav"
if($LASTEXITCODE -ne 0){throw 'Pruebas de voz local Genny fallidas'}
& $java -cp $out MathChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas matemáticas fallidas'}
& $java -cp $out TeachingChecks --verify "$workspace/assets/teaching"
if($LASTEXITCODE -ne 0){throw 'Pruebas de lecciones y anotaciones fallidas'}
& $java -cp $out MathExplorationChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de exploración matemática fallidas'}
& $java -cp $out StorageChecks "$out/storage"
if($LASTEXITCODE -ne 0){throw 'Pruebas de persistencia y recuperación fallidas'}
& $java -cp $out GuideChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de guía acompañada fallidas'}
& $java -cp $out DraftChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de borrador matemático fallidas'}
& $java -cp $out TrigChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas del taller de trigonometría fallidas'}
& $java -cp $out GistChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de primer vistazo fallidas'}
& $java -cp $out SpatialSceneChecks
if($LASTEXITCODE -ne 0){throw 'Pruebas de SpatialScene fallidas'}
& $java -cp $out CatalogChecks "$workspace/assets/gallery"
if($LASTEXITCODE -ne 0){throw 'Pruebas del catálogo de observación fallidas'}
