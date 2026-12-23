param(
    [string]$RiderPath = ""
)

$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot
$pluginName = "rider-agy-terminal"
$pluginVersion = "1.0.0"

function Find-RiderInstallation {
    param([string]$ExplicitPath)

    if (-not [string]::IsNullOrWhiteSpace($ExplicitPath)) {
        if (-not (Test-Path (Join-Path $ExplicitPath "jbr\bin\javac.exe"))) {
            throw "javac.exe not found under specified RiderPath: $ExplicitPath"
        }
        return $ExplicitPath
    }

    $candidates = @()
    $searchRoots = @(
        "$env:ProgramFiles\JetBrains",
        "$env:LOCALAPPDATA\Programs",
        "$env:LOCALAPPDATA\JetBrains\Toolbox\apps\Rider"
    )

    foreach ($root in $searchRoots) {
        if (Test-Path $root) {
            Get-ChildItem -Path $root -Directory -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -like "*Rider*" } |
                ForEach-Object {
                    $javac = Join-Path $_.FullName "jbr\bin\javac.exe"
                    $lib = Join-Path $_.FullName "lib"
                    if ((Test-Path $javac) -and (Test-Path $lib)) {
                        $candidates += $_.FullName
                    }
                }
        }
    }

    if ($candidates.Count -eq 0) {
        throw "JetBrains Rider installation with bundled JBR (javac.exe) was not found. Pass -RiderPath explicitly."
    }

    return ($candidates | Sort-Object -Descending | Select-Object -First 1)
}

function New-ZipFromDirectory {
    param(
        [string]$SourceDir,
        [string]$DestinationFile,
        [string]$EntryPrefix = ""
    )

    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem

    if (Test-Path $DestinationFile) {
        Remove-Item -Force $DestinationFile
    }

    $parent = Split-Path -Parent $DestinationFile
    if (-not (Test-Path $parent)) {
        New-Item -ItemType Directory -Force -Path $parent | Out-Null
    }

    $sourceFull = (Resolve-Path $SourceDir).Path.TrimEnd('\')
    $zip = [System.IO.Compression.ZipFile]::Open($DestinationFile, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        $files = Get-ChildItem -Path $sourceFull -Recurse -File
        foreach ($file in $files) {
            $relative = $file.FullName.Substring($sourceFull.Length + 1) -replace '\\', '/'
            $entryName = if ([string]::IsNullOrEmpty($EntryPrefix)) { $relative } else { "$EntryPrefix/$relative" }
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
                $zip,
                $file.FullName,
                $entryName,
                [System.IO.Compression.CompressionLevel]::Optimal
            ) | Out-Null
        }
    }
    finally {
        $zip.Dispose()
    }
}

$riderDir = Find-RiderInstallation -ExplicitPath $RiderPath
$javacExe = Join-Path $riderDir "jbr\bin\javac.exe"
$riderLib = Join-Path $riderDir "lib"

Write-Host "Using Rider SDK: $riderDir"

$buildDir = Join-Path $projectRoot "build"
$classesDir = Join-Path $buildDir "classes"
$stageDir = Join-Path $buildDir "stage"
$pluginLibDir = Join-Path $stageDir "$pluginName\lib"
$jarPath = Join-Path $pluginLibDir "$pluginName-$pluginVersion.jar"
$zipPath = Join-Path $buildDir "$pluginName.zip"

if (Test-Path $buildDir) {
    Remove-Item -Recurse -Force $buildDir
}
New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
New-Item -ItemType Directory -Force -Path $pluginLibDir | Out-Null

$javaSources = Get-ChildItem -Path (Join-Path $projectRoot "src\main\java") -Recurse -Filter "*.java" |
    Select-Object -ExpandProperty FullName

if ($javaSources.Count -eq 0) {
    throw "No Java source files found."
}

$javacArgs = @(
    "--release", "21",
    "-encoding", "UTF-8",
    "-Xlint:all",
    "-cp", "$riderLib\*",
    "-d", $classesDir
) + $javaSources

Write-Host "Compiling $($javaSources.Count) Java files..."
& $javacExe @javacArgs
if ($LASTEXITCODE -ne 0) {
    throw "javac failed with exit code $LASTEXITCODE"
}

$resourcesDir = Join-Path $projectRoot "src\main\resources"
if (Test-Path $resourcesDir) {
    Copy-Item -Path (Join-Path $resourcesDir "*") -Destination $classesDir -Recurse -Force
}

$manifestDir = Join-Path $classesDir "META-INF"
if (-not (Test-Path $manifestDir)) {
    New-Item -ItemType Directory -Force -Path $manifestDir | Out-Null
}
$manifestContent = @(
    "Manifest-Version: 1.0",
    "Implementation-Title: Agy PowerShell Terminal",
    "Implementation-Version: $pluginVersion",
    ""
) -join "`r`n"
[System.IO.File]::WriteAllText((Join-Path $manifestDir "MANIFEST.MF"), $manifestContent, [System.Text.Encoding]::ASCII)

Write-Host "Packaging JAR: $jarPath"
New-ZipFromDirectory -SourceDir $classesDir -DestinationFile $jarPath

Write-Host "Packaging Plugin ZIP: $zipPath"
New-ZipFromDirectory -SourceDir $stageDir -DestinationFile $zipPath

Write-Host ""
Write-Host "Build succeeded: $zipPath"
