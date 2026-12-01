# Shared build helpers; dot-source from platform scripts.
function Get-SupportToolsRoot {
 $repo=Split-Path -Parent $PSScriptRoot
 $codex=Split-Path -Parent (Split-Path -Parent $repo)
 return (Join-Path $codex 'Soporte/Herramientas')
}
function Resolve-ProjectJdk([string]$Requested='') {
 $candidates=@()
 if($Requested){$candidates+= $Requested}
 else {
  if($env:JAVA_HOME){$candidates+= $env:JAVA_HOME}
  $javac=Get-Command javac -ErrorAction SilentlyContinue
  if($javac){$candidates+=Split-Path -Parent (Split-Path -Parent $javac.Source)}
  $candidates+=Join-Path $env:USERPROFILE '.codex/build-tools/evvdroid/jdk21/jdk-21.0.12.1+1'
  $support=Get-SupportToolsRoot
  $candidates+=Join-Path $support 'Android-EVVDroid/jdk21/jdk-21.0.12.1+1'
  $candidates+=Join-Path $support 'Android/jdk'
 }
 foreach($candidate in $candidates){if($candidate -and ((Test-Path -LiteralPath (Join-Path $candidate 'bin/javac.exe')) -or (Test-Path -LiteralPath (Join-Path $candidate 'bin/javac')))){return [IO.Path]::GetFullPath($candidate)}}
 throw 'No se encuentra un JDK. Indica -Jdk o configura JAVA_HOME con JDK 21 o posterior.'
}
function Resolve-JavaTool([string]$Jdk,[string]$Name) {
 $exe=Join-Path $Jdk "bin/$Name.exe"
 if(Test-Path -LiteralPath $exe){return $exe}
 return (Join-Path $Jdk "bin/$Name")
}
function Resolve-ProjectAndroidSdk([string]$Requested='') {
 $candidates=@()
 if($Requested){$candidates+=$Requested}
 else {
  if($env:ANDROID_HOME){$candidates+=$env:ANDROID_HOME}
  if($env:ANDROID_SDK_ROOT){$candidates+=$env:ANDROID_SDK_ROOT}
  $candidates+=Join-Path $env:USERPROFILE '.codex/build-tools/evvdroid/sdk'
  $support=Get-SupportToolsRoot
  $candidates+=Join-Path $support 'Android-EVVDroid/sdk'
 }
 foreach($candidate in $candidates){if($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'platforms/android-36/android.jar'))){return [IO.Path]::GetFullPath($candidate)}}
 foreach($candidate in $candidates){if($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'platforms'))){return [IO.Path]::GetFullPath($candidate)}}
 throw 'No se encuentra Android SDK. Indica -AndroidSdk o configura ANDROID_HOME.'
}
function Resolve-ProjectNdk([string]$Requested='') {
 $candidates=@()
 if($Requested){$candidates+=$Requested}
 else {
  if($env:ANDROID_NDK_HOME){$candidates+=$env:ANDROID_NDK_HOME}
  $repo=Split-Path -Parent $PSScriptRoot
  $candidates+=Join-Path (Split-Path -Parent $repo) 'wicked quest/.toolchain/android-sdk/ndk/28.2.13676358'
  $support=Get-SupportToolsRoot
  $candidates+=Join-Path $support 'Entornos/wicked quest/.toolchain/android-sdk/ndk/28.2.13676358'
  $sdkNdkDir=Join-Path $support 'Android-EVVDroid/sdk/ndk'
  if(Test-Path -LiteralPath $sdkNdkDir){foreach($dir in (Get-ChildItem -LiteralPath $sdkNdkDir -Directory | Sort-Object Name -Descending)){$candidates+=$dir.FullName}}
 }
 foreach($candidate in $candidates){if($candidate -and (Test-Path -LiteralPath (Join-Path $candidate 'build/cmake/android.toolchain.cmake'))){return [IO.Path]::GetFullPath($candidate)}}
 return ''
}
function Resolve-ProjectCmake([string]$Requested='') {
 $candidates=@()
 if($Requested){$candidates+=$Requested}
 else {
  $repo=Split-Path -Parent $PSScriptRoot
  $candidates+=Join-Path (Split-Path -Parent $repo) 'wicked quest/.toolchain/android-sdk/cmake/3.22.1/bin/cmake.exe'
  $support=Get-SupportToolsRoot
  $candidates+=Join-Path $support 'Entornos/wicked quest/.toolchain/android-sdk/cmake/3.22.1/bin/cmake.exe'
  $cmakeCmd=Get-Command cmake.exe -ErrorAction SilentlyContinue
  if($cmakeCmd){$candidates+=$cmakeCmd.Source}
 }
 foreach($candidate in $candidates){if($candidate -and (Test-Path -LiteralPath $candidate)){return [IO.Path]::GetFullPath($candidate)}}
 return ''
}
function Invoke-WithBuildMutex([string]$Name,[scriptblock]$Action) {
 $mutex=[System.Threading.Mutex]::new($false,"Local\FormasAlOido_$Name")
 $acquired=$false
 try {
  try{$acquired=$mutex.WaitOne(300000)}catch [System.Threading.AbandonedMutexException]{$acquired=$true}
  if(-not $acquired){throw "Tiempo de espera agotado para el bloqueo de compilación: $Name"}
  & $Action
 }finally{
  if($acquired){try{$mutex.ReleaseMutex()}catch{}}
  $mutex.Dispose()
 }
}
function Copy-FileIfChanged([string]$Source,[string]$Destination) {
 $destFile=$Destination
 if(Test-Path -LiteralPath $Destination -PathType Container){$destFile=Join-Path $Destination (Split-Path -Leaf $Source)}
 if(Test-Path -LiteralPath $destFile -PathType Leaf){
  $srcInfo=Get-Item -LiteralPath $Source
  $dstInfo=Get-Item -LiteralPath $destFile
  if($srcInfo.Length -eq $dstInfo.Length){
   $h1=(Get-FileHash -LiteralPath $Source -Algorithm SHA256).Hash
   $h2=(Get-FileHash -LiteralPath $destFile -Algorithm SHA256).Hash
   if($h1 -eq $h2){return}
  }
 }
 New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destFile) | Out-Null
 Copy-Item -LiteralPath $Source -Destination $destFile -Force
}
function Assert-GeneratedPath([string]$Path,[string]$AllowedRoot) {
 $target=[IO.Path]::GetFullPath($Path).TrimEnd([IO.Path]::DirectorySeparatorChar,[IO.Path]::AltDirectorySeparatorChar)
 $boundary=[IO.Path]::GetFullPath($AllowedRoot).TrimEnd([IO.Path]::DirectorySeparatorChar,[IO.Path]::AltDirectorySeparatorChar)+[IO.Path]::DirectorySeparatorChar
 if(-not $target.StartsWith($boundary,[StringComparison]::OrdinalIgnoreCase)){throw "Ruta generada fuera del directorio permitido: $target"}
 # Check ancestors before inspecting the target: a normal directory can be reached through a junction.
 $ancestor=Split-Path -Parent $target
 while($ancestor.Length -ge $boundary.TrimEnd([IO.Path]::DirectorySeparatorChar).Length){
  if(Test-Path -LiteralPath $ancestor){
   if(((Get-Item -LiteralPath $ancestor -Force).Attributes -band [IO.FileAttributes]::ReparsePoint) -ne 0){throw "Hay un enlace en la ruta generada: $ancestor"}
  }
  $ancestor=Split-Path -Parent $ancestor
 }
 if(Test-Path -LiteralPath $target){
  $pending=New-Object 'System.Collections.Generic.Stack[string]'
  $pending.Push($target)
  while($pending.Count -gt 0){
   $item=Get-Item -LiteralPath $pending.Pop() -Force
   if(($item.Attributes -band [IO.FileAttributes]::ReparsePoint) -ne 0){throw "No se elimina un enlace: $($item.FullName)"}
   if($item.Name -eq '.git'){throw "Hay un repositorio dentro de la ruta generada: $($item.FullName)"}
   # Enumerate one level only. Never descend into an unchecked directory link.
   if($item.PSIsContainer){foreach($child in Get-ChildItem -LiteralPath $item.FullName -Force){$pending.Push($child.FullName)}}
  }
 }
}
function Remove-GeneratedPath([string]$Path,[string]$AllowedRoot) {
 Assert-GeneratedPath $Path $AllowedRoot
 if(Test-Path -LiteralPath $Path){Remove-Item -LiteralPath ([IO.Path]::GetFullPath($Path)) -Recurse -Force}
}
function Reset-GeneratedDirectory([string]$Path,[string]$AllowedRoot) {
 Remove-GeneratedPath -Path $Path -AllowedRoot $AllowedRoot
 New-Item -ItemType Directory -Force -Path $Path | Out-Null
}
function Test-JavaRuntime([string]$Path,[string]$Version,[string]$Architecture) {
 $release=Join-Path $Path 'release'
 if(-not(Test-Path -LiteralPath $release) -or -not(Test-Path -LiteralPath (Join-Path $Path 'bin/java.exe'))){return $false}
 $content=Get-Content -LiteralPath $release -Raw
 return $content.Contains('SEMANTIC_VERSION="'+$Version+'"') -and $content.Contains('OS_ARCH="'+$Architecture+'"')
}
