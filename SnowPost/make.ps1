$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
node routes.mjs | Set-Content build-routes.txt
if($LASTEXITCODE -ne 0){throw 'Route checks failed'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar=[IO.Compression.ZipFile]::OpenRead("$env:APPDATA\net.millida.launcher\minecraft\versions\1.21.1\1.21.1.jar")
try{
 foreach($m in (Get-ChildItem build/pack/assets/minecraft/models/block/*.json)){
  $model=Get-Content $m -Raw | ConvertFrom-Json
  $state=$jar.GetEntry('assets/minecraft/blockstates/'+$m.Name)
  if(!$state -or !([IO.StreamReader]::new($state.Open())).ReadToEnd().Contains('minecraft:block/'+$m.BaseName)){throw $m.Name}
  foreach($t in $model.textures.psobject.Properties.Value){
   if(!$jar.GetEntry('assets/minecraft/textures/'+$t.Substring(10)+'.png')){throw "Missing $t"}
  }
 }
}finally{$jar.Dispose()}
$stage=Join-Path "$PWD/build" ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $stage|Out-Null
[IO.Compression.ZipFile]::CreateFromDirectory("$PWD\build\pack","$stage\resources.zip",[IO.Compression.CompressionLevel]::Optimal,$false,[Text.Encoding]::UTF8)
Copy-Item "$stage\resources.zip" build/saves/SnowPost/resources.zip -Force
[IO.Compression.ZipFile]::CreateFromDirectory("$PWD\build\saves","$stage\SnowPost.zip",[IO.Compression.CompressionLevel]::Optimal,$false,[Text.Encoding]::UTF8)
[IO.Compression.ZipFile]::ExtractToDirectory("$stage\SnowPost.zip","$stage\check")
Copy-Item "$stage\SnowPost.zip" SnowPost.zip -Force
Copy-Item "$stage\resources.zip" SnowPost-pack.zip -Force
$env:WINTER_SAVE="$stage\check"
node forge.mjs
if($LASTEXITCODE -ne 0){throw 'Forge checks failed'}
