# Run from a clean build/forge-* working directory, before Forge and before publishing.
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
function Test-ArchiveContent([string]$Path,[string]$Folder,[string[]]$Allowed,[bool]$Jar) {
    $root = (Resolve-Path -LiteralPath $Folder).Path
    $expected = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::OrdinalIgnoreCase)
    foreach ($f in Get-ChildItem -LiteralPath $root -File -Recurse -Force) {
        $key = [IO.Path]::GetRelativePath($root,$f.FullName).Replace('\','/')
        if ($Allowed -notcontains $f.Extension) { throw "Unexpected file $key" }
        $expected.Add($key,(Get-FileHash -LiteralPath $f.FullName).Hash)
    }
    $zip = [IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $Path).Path)
    try {
        $manifest = $false
        foreach ($e in $zip.Entries) {
            $name = $e.FullName
            if ($name -match '(^/|\\|:|(^|/)\.\.?(/|$))') { throw "Unsafe path $name" }
            if (!$e.Name -and $e.Length -eq 0) { continue }
            if ($Jar -and $name -ceq 'META-INF/MANIFEST.MF' -and !$manifest) {
                $sr = [IO.StreamReader]::new($e.Open())
                try { $lines = $sr.ReadToEnd() -split '\r?\n' } finally { $sr.Dispose() }
                foreach ($line in $lines) {
                    if ($line -cnotmatch '^(Manifest-Version: 1\.0|Created-By: .+|Automatic-Module-Name: farm_masks|MixinConfigs: farm_masks\.mixins\.json)?$') {
                        throw 'Unexpected manifest attribute'
                    }
                }
                $manifest = $true
                continue
            }
            if (!$expected.ContainsKey($name)) { throw "Unexpected or duplicate entry $name" }
            $s = $e.Open()
            try { $hash = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($s)) } finally { $s.Dispose() }
            if ($expected[$name] -ne $hash) { throw "Changed entry $name" }
            $null = $expected.Remove($name)
        }
        if ($expected.Count -or ($Jar -and !$manifest)) { throw "Incomplete archive $Path" }
        Write-Output "Verified entries $Path ($($zip.Entries.Count))"
    } finally { $zip.Dispose() }
}
$mod = 'release/mods/farm-masks-forge-1.21.1-0.7.0.jar'
$archive = 'Farm-0.7.0-r1.zip'
Test-ArchiveContent $mod 'classes' @('.class','.json','.png','.mcmeta','.toml') $true
Test-ArchiveContent $archive 'release' @('.txt','.md','.html','.jar','.dat','.mca','.mcfunction','.json','.mcmeta') $false
if (@(Get-ChildItem -LiteralPath 'release' -Recurse -File -Filter '*.jar').Count -ne 1) { throw 'Expected one mod' }
$platform = Join-Path $env:ProgramData 'Microsoft\Windows Defender\Platform'
$mp = Get-ChildItem -LiteralPath $platform -Directory | Where-Object Name -Match '^\d+\.' |
    Sort-Object { [version]($_.Name.Split('-')[0]) } -Descending |
    ForEach-Object { Join-Path $_.FullName 'MpCmdRun.exe' } |
    Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
if (!$mp) { throw 'Defender command-line scanner missing' }
foreach ($item in $mod,'release',$archive) {
    $file = (Resolve-Path -LiteralPath $item).Path
    & $mp -Scan -ScanType 3 -File $file -DisableRemediation
    if ($LASTEXITCODE -ne 0) { throw "Defender blocked verification for $item ($LASTEXITCODE)" }
}
Write-Output "SHA256 $((Get-FileHash -LiteralPath $archive).Hash)"
