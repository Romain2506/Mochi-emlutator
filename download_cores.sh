#!/bin/bash
# Script to download and prepare emulation core sources for Android build

set -e

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
EMULATION_DIR="$PROJECT_ROOT/emulation"

echo "Downloading emulation core sources..."

# Function to clone with retry
clone_with_retry() {
    local url=$1
    local branch=$2
    local target_dir=$3
    local max_attempts=3
    local attempt=1

    while [ $attempt -le $max_attempts ]; do
        echo "Attempt $attempt/$max_attempts: Cloning $url (branch: $branch)"
        if git clone --depth 1 --branch "$branch" "$url" "$target_dir" 2>&1; then
            return 0
        fi
        echo "Clone failed, retrying in 5 seconds..."
        sleep 5
        attempt=$((attempt + 1))
    done
    echo "Failed to clone after $max_attempts attempts"
    return 1
}

# Gambatte (GB/GBC) - libretro fork
echo "=== Downloading Gambatte ==="
GAMBATTE_DIR="$EMULATION_DIR/gambatte/src/main/cpp/gambatte"
if [ ! -d "$GAMBATTE_DIR/.git" ]; then
    rm -rf "$GAMBATTE_DIR"
    mkdir -p "$GAMBATTE_DIR"
    clone_with_retry "https://github.com/libretro/gambatte.git" "master" "$GAMBATTE_DIR"
    # Remove unnecessary files
    cd "$GAMBATTE_DIR"
    rm -rf .git qt tests *.md *.txt *.cmake *.in 2>/dev/null || true
    echo "Gambatte downloaded successfully"
else
    echo "Gambatte already exists, skipping"
fi

# mGBA (GBA)
echo "=== Downloading mGBA ==="
MGBA_DIR="$EMULATION_DIR/mgba/src/main/cpp/mgba"
if [ ! -d "$MGBA_DIR/.git" ]; then
    rm -rf "$MGBA_DIR"
    mkdir -p "$MGBA_DIR"
    clone_with_retry "https://github.com/mgba-emu/mgba.git" "0.10.3" "$MGBA_DIR"
    # Remove unnecessary files
    cd "$MGBA_DIR"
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
if [ ! -d "$MELONDS_DIR/.git" ]; then
    rm -rf "$MELONDS_DIR"
    mkdir -p "$MELONDS_DIR"
    clone_with_retry "https://github.com/melonDS-emu/melonDS.git" "0.9.5" "$MELONDS_DIR"
    # Remove unnecessary files
    cd "$MELONDS_DIR"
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