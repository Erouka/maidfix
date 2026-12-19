# Build script for MaidFix (车万女仆：酒狐修复)
#
# Compiles the mod against the jars of an installed NeoForge 1.21.1 instance and
# packages it. No Gradle / no network required. Requires JDK 21 (javac + jar).
#
# Example:
#   powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1 `
#       -Jdk "C:\Program Files\Java\jdk-21.0.12" `
#       -LibrariesDir "D:\PCI\.minecraft\libraries" `
#       -ModsDir "D:\PCI\.minecraft\versions\1.21.1-NeoForge_21.1.267\mods"

param(
    [string]$Jdk = 'C:\Program Files\Java\jdk-21.0.12',
    [string]$LibrariesDir = 'D:\PCI\.minecraft\libraries',
    [string]$ModsDir = 'D:\PCI\.minecraft\versions\1.21.1-NeoForge_21.1.267\mods',
    [string]$OutFile = ''
)

$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$javac = Join-Path $Jdk 'bin\javac.exe'
$jarTool = Join-Path $Jdk 'bin\jar.exe'
foreach ($tool in @($javac, $jarTool)) {
    if (-not (Test-Path -LiteralPath $tool)) { throw "Not found: $tool (use -Jdk to point to a JDK 21)" }
}

function Find-Jar([string]$dir, [string]$pattern, [string]$label) {
    $hit = Get-ChildItem -LiteralPath $dir -Recurse -Filter $pattern -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($null -eq $hit) { throw "Cannot find $label ($pattern) under $dir" }
    return $hit.FullName
}

$jars = @(
    (Find-Jar $LibrariesDir 'neoforge-*-client.jar' 'NeoForge client jar'),
    (Find-Jar $LibrariesDir 'client-1.21.1-*-srg.jar' 'Minecraft client jar'),
    (Find-Jar $LibrariesDir 'neoforge-*-universal.jar' 'NeoForge universal jar'),
    (Find-Jar $LibrariesDir 'loader-4.*.jar' 'FancyModLoader jar'),
    (Find-Jar $LibrariesDir 'bus-8.*.jar' 'NeoForge event bus jar'),
    (Find-Jar $LibrariesDir 'mixin-0.8.5.jar' 'Mixin jar'),
    (Find-Jar $LibrariesDir 'asm-9.*.jar' 'ASM jar'),
    (Find-Jar $LibrariesDir 'asm-tree-9.*.jar' 'ASM tree jar'),
    (Find-Jar $LibrariesDir 'mergetool-2.0.0-api.jar' 'NeoForge Dist API jar'),
    (Find-Jar $LibrariesDir 'datafixerupper-*.jar' 'DataFixerUpper'),
    (Find-Jar $LibrariesDir 'fastutil-*.jar' 'fastutil'),
    (Find-Jar $ModsDir '*touhoulittlemaid*.jar' 'Touhou Little Maid jar'),
    (Find-Jar $ModsDir 'geckolib*.jar' 'GeckoLib jar'),
    (Find-Jar $ModsDir 'curios*.jar' 'Curios jar')
)
$cp = $jars -join ';'

$classes = Join-Path $repo 'build\classes'
if (Test-Path -LiteralPath $classes) { Remove-Item -LiteralPath $classes -Recurse -Force }
New-Item -ItemType Directory -Force -Path $classes | Out-Null

$srcRoot = Join-Path $repo 'src\main\java'
$srcs = Get-ChildItem -LiteralPath $srcRoot -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
if (-not $srcs) { throw "No java sources under $srcRoot" }

Write-Host '[1/3] javac...'
& $javac --release 17 -proc:none -encoding UTF-8 -cp $cp -d $classes @srcs
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

$resRoot = Join-Path $repo 'src\main\resources'
Copy-Item -Path (Join-Path $resRoot '*') -Destination $classes -Recurse -Force

if ([string]::IsNullOrWhiteSpace($OutFile)) {
    $OutFile = Join-Path $repo 'dist\maidfix-1.0.0.jar'
}
$outDir = Split-Path -Parent $OutFile
if (-not (Test-Path -LiteralPath $outDir)) { New-Item -ItemType Directory -Force -Path $outDir | Out-Null }
if (Test-Path -LiteralPath $OutFile) { Remove-Item -LiteralPath $OutFile -Force }

Write-Host '[2/3] jar...'
Push-Location $classes
try {
    & $jarTool --create --file $OutFile .
    if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
} finally {
    Pop-Location
}
Write-Host "[3/3] built: $OutFile ($((Get-Item -LiteralPath $OutFile).Length) bytes)"
