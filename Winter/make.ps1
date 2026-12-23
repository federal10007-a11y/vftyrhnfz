param([string]$BaseZip='build/release-082.zip')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if((Get-FileHash $BaseZip).Hash -ne '9E8E276B6A684AADCEDDDBF044051373676DA922D6BB0A8E68993B15293CD0F3'){throw 'Expected original Farm.zip from 3115514'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$stage=Join-Path "$PWD/build" ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $stage|Out-Null
[IO.Compression.ZipFile]::ExtractToDirectory((Resolve-Path $BaseZip).Path,"$stage/base")
$world='build/game/saves/Farm-Winter-0.9.0'
New-Item -ItemType Directory -Force $world,build/game/resourcepacks |Out-Null
$old="$stage/base/saves/Farm-0.8.2-Alpine"
Copy-Item "$old/*" $world -Force -Recurse
Copy-Item "$stage/base/mods" build/game/ -Recurse -Force
[IO.Compression.ZipFile]::ExtractToDirectory("$old/resources.zip","$stage/pack")
New-Item -ItemType Directory -Force build/pack |Out-Null
Copy-Item "$stage/pack/*" build/pack/ -Recurse -Force
node release.mjs
if($LASTEXITCODE -ne 0){throw 'Map build failed'}
node guide.mjs
if($LASTEXITCODE -ne 0){throw 'Map failed'}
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
[IO.Compression.ZipFile]::CreateFromDirectory("$PWD/build/pack","$stage/resources.zip",[IO.Compression.CompressionLevel]::Optimal,$false,[Text.Encoding]::UTF8)
Copy-Item "$stage/resources.zip" "$world/resources.zip" -Force
Copy-Item "$stage/resources.zip" build/game/resourcepacks/Farm-Winter.zip -Force
if(Test-Path docs){Copy-Item docs/* build/game/ -Force}
[IO.Compression.ZipFile]::CreateFromDirectory("$PWD/build/game","$stage/Farm-Winter.zip",[IO.Compression.CompressionLevel]::Optimal,$false,[Text.Encoding]::UTF8)
[IO.Compression.ZipFile]::ExtractToDirectory("$stage/Farm-Winter.zip","$stage/check")
$env:WINTER_CHECK="$stage/check"
node forge.mjs
if($LASTEXITCODE -ne 0){throw 'Forge failed'}
Copy-Item "$stage/Farm-Winter.zip" Farm-Winter-0.9.0.zip -Force
Get-FileHash Farm-Winter-0.9.0.zip |ForEach-Object Hash

