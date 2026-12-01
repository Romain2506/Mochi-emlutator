#!/usr/bin/env pwsh
# Script to download and prepare emulation core sources for Android build

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Definition
$EmulationDir = Join-Path $ProjectRoot "emulation"

Write-Host "Downloading emulation core sources..." -ForegroundColor Green

# Gambatte (GB/GBC) - libretro fork
Write-Host "=== Downloading Gambatte ===" -ForegroundColor Cyan
$GambatteDir = Join-Path $EmulationDir "gambatte/src/main/cpp/gambatte"
if (-not (Test-Path $GambatteDir)) {
    New-Item -ItemType Directory -Path $GambatteDir -Force | Out-Null
    Set-Location $GambatteDir
    git clone --depth 1 --branch master https://github.com/libretro/gambatte.git .
    # Remove unnecessary files
    Remove-Item -Recurse -Force .git, qt, tests, *.md, *.txt, *.cmake, *.in -ErrorAction SilentlyContinue
    Write-Host "Gambatte downloaded successfully" -ForegroundColor Green
} else {
    Write-Host "Gambatte already exists, skipping" -ForegroundColor Yellow
}

# mGBA (GBA)
Write-Host "=== Downloading mGBA ===" -ForegroundColor Cyan
$MgbaDir = Join-Path $EmulationDir "mgba/src/main/cpp/mgba"
if (-not (Test-Path $MgbaDir)) {
    New-Item -ItemType Directory -Path $MgbaDir -Force | Out-Null
    Set-Location $MgbaDir
    git clone --depth 1 --branch 0.10.3 https://github.com/mgba-emu/mgba.git .
    # Remove unnecessary files
    Remove-Item -Recurse -Force .git, tests, *.md, *.txt, *.cmake, *.in -ErrorAction SilentlyContinue
    Remove-Item -Recurse -Force cmake/Find*.cmake -ErrorAction SilentlyContinue
    # Remove platform-specific directories we don't need
    Remove-Item -Recurse -Force src/platform, src/portable -ErrorAction SilentlyContinue
    Write-Host "mGBA downloaded successfully" -ForegroundColor Green
} else {
    Write-Host "mGBA already exists, skipping" -ForegroundColor Yellow
}

# melonDS (NDS)
Write-Host "=== Downloading melonDS ===" -ForegroundColor Cyan
$MelonDSDir = Join-Path $EmulationDir "melonds/src/main/cpp/melonds"
if (-not (Test-Path $MelonDSDir)) {
    New-Item -ItemType Directory -Path $MelonDSDir -Force | Out-Null
    Set-Location $MelonDSDir
    git clone --depth 1 --branch 0.9.5 https://github.com/melonDS-emu/melonDS.git .
    # Remove unnecessary files
    Remove-Item -Recurse -Force .git, tests, *.md, *.txt, *.cmake, *.in -ErrorAction SilentlyContinue
    # Remove platform-specific directories we don't need
    Remove-Item -Recurse -Force src/platform, src/frontend -ErrorAction SilentlyContinue
    Write-Host "melonDS downloaded successfully" -ForegroundColor Green
} else {
    Write-Host "melonDS already exists, skipping" -ForegroundColor Yellow
}

Write-Host "=== All cores downloaded ===" -ForegroundColor Green
Write-Host "Next step: Update CMakeLists.txt to build actual sources" -ForegroundColor Cyan
Write-Host "Then implement JNI wrappers to call real core functions" -ForegroundColor Cyan