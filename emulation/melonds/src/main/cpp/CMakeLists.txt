cmake_minimum_required(VERSION 3.22.1)

project(melonds_core LANGUAGES C CXX)

# melonDS core configuration
set(MELONDS_VERSION "0.9.5")
set(MELONDS_SO_VERSION "1")

# Build type
if(NOT CMAKE_BUILD_TYPE)
    set(CMAKE_BUILD_TYPE Release)
endif()

# C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# C standard
set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)

# Compiler flags
set(COMMON_FLAGS "-Wall -Wextra -Wno-unused-parameter -Wno-missing-field-initializers -Wno-sign-compare -Wno-deprecated-declarations")
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} ${COMMON_FLAGS}")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} ${COMMON_FLAGS} -frtti -fexceptions")

# Release optimizations
if(CMAKE_BUILD_TYPE STREQUAL "Release")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -DNDEBUG -ffast-math")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -DNDEBUG -ffast-math")
elseif(CMAKE_BUILD_TYPE STREQUAL "Debug")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O0 -g -DDEBUG")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O0 -g -DDEBUG")
endif()

# Architecture-specific optimizations
if(CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv8-a+crc+crypto -mtune=cortex-a53")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv8-a+crc+crypto -mtune=cortex-a53")
    add_compile_definitions(ARM64=1)
elseif(CMAKE_ANDROID_ARCH_ABI STREQUAL "armeabi-v7a")
    # For Android NDK r21+ with clang, -mfloat-abi=hard and -mfpu=neon are not supported
    # The target thumbv7-none-linux-android* uses hard-float ABI by default with NEON
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv7-a -mtune=cortex-a9")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv7-a -mtune=cortex-a9")
    add_compile_definitions(ARM32=1)
endif()

# Android-specific flags
if(ANDROID)
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -DANDROID -D__ANDROID__ -DMELONDS_ANDROID -DANDROID_BUILD -DJIT_ENABLED=0")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DANDROID -D__ANDROID__ -DMELONDS_ANDROID -DANDROID_BUILD -DJIT_ENABLED=0")

    # Link against Android libraries
    find_library(android-lib android)
    find_library(log-lib log)
    find_library(EGL-lib EGL)
    find_library(GLESv2-lib GLESv2)
    find_library(OpenSLES-lib OpenSLES)
    find_library(OpenSL-lib OpenSL)
endif()

# melonDS requires these libraries
find_library(zlib-lib z)
# libpng is not available in Android NDK by default, make it optional
find_library(png-lib png)
if(NOT png-lib)
    message(WARNING "libpng not found, disabling PNG support in melonDS")
    add_compile_definitions(MELONDS_NO_PNG)
endif()

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/../include
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/fatfs
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/sha1
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/tiny-AES-c
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/xxhash
)

# Debug: Check if source directory exists
message(STATUS "CMAKE_CURRENT_SOURCE_DIR = ${CMAKE_CURRENT_SOURCE_DIR}")
message(STATUS "Looking for sources in: ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/")

# Check if directory exists
if(EXISTS ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src)
    message(STATUS "Directory exists: ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src")
    file(GLOB CHILDREN ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/*)
    message(STATUS "Directory contents: ${CHILDREN}")
else()
    message(WARNING "Directory does NOT exist: ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src")
endif()

# melonDS source files - explicit subdirectory patterns (more reliable than GLOB_RECURSE)
file(GLOB MELONDS_SRC_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/*.c
)

# Android platform implementation (in jni directory - tracked by git)
set(MELONDS_ANDROID_PLATFORM_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/Platform_android.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/DSi_stubs.cpp
)

file(GLOB MELONDS_FATFS_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/fatfs/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/fatfs/*.c
)

file(GLOB MELONDS_SHA1_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/sha1/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/sha1/*.c
)

file(GLOB MELONDS_TINY_AES_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/tiny-AES-c/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/tiny-AES-c/*.c
)

file(GLOB MELONDS_XXHASH_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/xxhash/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/xxhash/*.c
)

# Combine all sources (explicit subdirectories only - no recursive glob to avoid re-adding excluded files)
# Exclude teakra entirely (DSi audio DSP - not needed for basic NDS emulation)
# Exclude ARMJIT sources by not including them in root glob (handled by filter)
set(MELONDS_ALL_SOURCES
    ${MELONDS_SRC_SOURCES}
    ${MELONDS_FATFS_SOURCES}
    ${MELONDS_SHA1_SOURCES}
    ${MELONDS_TINY_AES_SOURCES}
    ${MELONDS_XXHASH_SOURCES}
    ${MELONDS_ANDROID_PLATFORM_SOURCES}
)

list(LENGTH MELONDS_ALL_SOURCES total_count)
message(STATUS "Found ${total_count} melonDS source files before filtering")

# Filter out test files and platform-specific files
# Use path-based patterns to match both relative and absolute paths
# CI uses absolute paths like /home/runner/work/Mochi-emlutator/Mochi-emlutator/emulation/melonds/src/main/cpp/melonds/src/Platform.cpp
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/test/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/main\.(c|cpp)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/platform/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/SDL.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/Qt.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/gl.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/vulkan.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/d3d.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/OpenGL.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/GPU3D_OpenGL.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/GPU_OpenGL.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/OpenGLSupport.*")
# Exclude ARMJIT directories and files (JIT not supported on Android)
# Match both relative paths (melonds/src/ARMJIT.cpp) and absolute paths
# Use filename-only patterns to ensure matching regardless of path depth
# Also match files in ARMJIT/ subdirectory
# Match ARMJIT anywhere in path (for absolute CI paths)
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "ARMJIT_A64/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "ARMJIT_x64/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "ARMJIT/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT_.*\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT_Compiler\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT_Memory\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT_RegisterCache\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/ARMJIT_Internal\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "ARMJIT\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "ARMJIT_.*\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "PlatformOGL\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "frontend/glad/.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "glad.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "video/ogl.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "renderer/ogl.*")
# Exclude dolphin directory (x86-specific JIT code)
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "dolphin/.*")
# Exclude x86-specific files
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "x64.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "x86.*")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "JIT_x86.*")
# Exclude platform networking code (LAN, MP - not available on Android)
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "Wifi\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "WifiAP\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "DSi_NWifi\.(cpp|c|h)$")
# Exclude platform file I/O and threading code - match both root and subdirectories
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "Platform\.(cpp|c|h)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "Platform/.*")
# Exclude teakra directory - it's a separate audio DSP library not needed for basic emulation
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX "teakra/.*")
# Exclude DSi-specific files that depend on teakra/ARMJIT (not needed for basic NDS emulation)
# Keep DSi.cpp as it provides core memory functions used by SPU, DMA, SPI, NDSCart, ARM, AREngine
# Use path-based patterns to match both relative and absolute paths in CI
# Only exclude .cpp files - headers needed for stub implementations
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_DSP\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_SD\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_NAND\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_I2C\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_AES\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_NDMA\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_SPI_TSC\.(cpp|c)$")
list(FILTER MELONDS_ALL_SOURCES EXCLUDE REGEX ".*/DSi_Camera\.(cpp|c)$")

# Remove duplicates
list(REMOVE_DUPLICATES MELONDS_ALL_SOURCES)

list(LENGTH MELONDS_ALL_SOURCES final_count)
message(STATUS "Found ${final_count} melonDS source files after filtering")

# Verify sources were found
if(NOT MELONDS_ALL_SOURCES)
    message(FATAL_ERROR "No melonDS source files found! Check that emulation/melonds/src/main/cpp/melonds/src/ exists and contains source files. Run ./download_cores.sh to fetch sources.")
endif()

# Create static library
add_library(melonds_static STATIC ${MELONDS_ALL_SOURCES})

# Target properties
set_target_properties(melonds_static PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
    C_STANDARD 11
    C_STANDARD_REQUIRED ON
    POSITION_INDEPENDENT_CODE ON
    COMPILE_DEFINITIONS "MELONDS_CORE;HAVE_CONFIG_H;_GNU_SOURCE;NOMINMAX;ANDROID_BUILD;JIT_ENABLED=0;MELONDS_VERSION=\"${MELONDS_VERSION}\""
)

# Include directories for the static library
target_include_directories(melonds_static PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src
)

# Link libraries
target_link_libraries(melonds_static
    ${zlib-lib}
)
if(png-lib)
    target_link_libraries(melonds_static ${png-lib})
endif()

# JNI wrapper library
add_library(melonds_jni SHARED
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/melonds_jni.cpp
)

target_link_libraries(melonds_jni
    melonds_static
    ${android-lib}
    ${log-lib}
    ${EGL-lib}
    ${GLESv2-lib}
    ${OpenSLES-lib}
)

# Target properties for JNI library
set_target_properties(melonds_jni PROPERTIES
    OUTPUT_NAME "melonds-jni"
    VERSION ${MELONDS_SO_VERSION}
    SOVERSION ${MELONDS_SO_VERSION}
    ANDROID_SO_UNDEFINED OFF
)

# Install targets
install(TARGETS melonds_static melonds_jni
    ARCHIVE DESTINATION lib
    LIBRARY DESTINATION lib
    RUNTIME DESTINATION bin
)

# Include JNI headers
target_include_directories(melonds_jni PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}/jni
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src
    ${ANDROID_NDK}/sysroot/usr/include
    ${ANDROID_NDK}/sysroot/usr/include/jni
)