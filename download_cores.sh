#!/bin/bash
# Script to download and prepare emulation core sources for Android build

set -e

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
EMULATION_DIR="$PROJECT_ROOT/emulation"

echo "Downloading emulation core sources..."

# Gambatte (GB/GBC) - libretro fork
echo "=== Downloading Gambatte ==="
GAMBATTE_DIR="$EMULATION_DIR/gambatte/src/main/cpp/gambatte"
if [ ! -d "$GAMBATTE_DIR" ]; then
    mkdir -p "$GAMBATTE_DIR"
    cd "$GAMBATTE_DIR"
    git clone --depth 1 --branch master https://github.com/libretro/gambatte.git .
    # Remove unnecessary files
    rm -rf .git qt tests *.md *.txt *.cmake *.in 2>/dev/null || true
    echo "Gambatte downloaded successfully"
else
    echo "Gambatte already exists, skipping"
fi

# mGBA (GBA)
echo "=== Downloading mGBA ==="
MGBA_DIR="$EMULATION_DIR/mgba/src/main/cpp/mgba"
if [ ! -d "$MGBA_DIR" ]; then
    mkdir -p "$MGBA_DIR"
    cd "$MGBA_DIR"
    git clone --depth 1 --branch 0.10.3 https://github.com/mgba-emu/mgba.git .
    # Remove unnecessary files
    rm -rf .git tests *.md *.txt *.cmake *.in cmake/Find*.cmake 2>/dev/null || true
    # Remove platform-specific directories we don't need
    rm -rf src/platform src/portable 2>/dev/null || true
    echo "mGBA downloaded successfully"
else
    echo "mGBA already exists, skipping"
fi

# melonDS (NDS)
echo "=== Downloading melonDS ==="
MELONDS_DIR="$EMULATION_DIR/melonds/src/main/cpp/melonds"
if [ ! -d "$MELONDS_DIR" ]; then
    mkdir -p "$MELONDS_DIR"
    cd "$MELONDS_DIR"
    git clone --depth 1 --branch 0.9.5 https://github.com/melonDS-emu/melonDS.git .
    # Remove unnecessary files
    rm -rf .git tests *.md *.txt *.cmake *.in 2>/dev/null || true
    # Remove platform-specific directories we don't need
    rm -rf src/platform src/frontend 2>/dev/null || true
    echo "melonDS downloaded successfully"
else
    echo "melonDS already exists, skipping"
fi

echo "=== All cores downloaded ==="
echo "Next step: Update CMakeLists.txt to build actual sources"
echo "Then implement JNI wrappers to call real core functions"