cmake_minimum_required(VERSION 3.22.1)

project(mgba_core LANGUAGES C CXX)

# mGBA core configuration
set(MGBA_VERSION "0.10.3")
set(MGBA_SO_VERSION "1")

# Version info for version.c generation
set(PROJECT_NAME "mgba")
set(BINARY_NAME "mgba")
set(VERSION_STRING ${MGBA_VERSION})
set(GIT_COMMIT "unknown")
set(GIT_COMMIT_SHORT "unknown")
set(GIT_BRANCH "unknown")
set(GIT_REV 0)

# Generate version.c from version.c.in
# Don't use @ONLY - template uses ${VAR} syntax which needs standard substitution
configure_file(
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/core/version.c.in
    ${CMAKE_CURRENT_BINARY_DIR}/version.c
)

# Add generated version.c to sources
set(MGBA_VERSION_C ${CMAKE_CURRENT_BINARY_DIR}/version.c)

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
set(COMMON_FLAGS "-Wall -Wextra -Wno-unused-parameter -Wno-missing-field-initializers -Wno-sign-compare")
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
elseif(CMAKE_ANDROID_ARCH_ABI STREQUAL "armeabi-v7a")
    # For Android NDK r21+ with clang, -mfloat-abi=hard and -mfpu=neon are not supported
    # The target thumbv7-none-linux-android* uses hard-float ABI by default with NEON
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv7-a -mtune=cortex-a9")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv7-a -mtune=cortex-a9")
endif()

# Android-specific flags
if(ANDROID)
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -DANDROID -D__ANDROID__ -DMGBA_ANDROID")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DANDROID -D__ANDROID__ -DMGBA_ANDROID")

    # Link against Android libraries
    find_library(android-lib android)
    find_library(log-lib log)
    find_library(EGL-lib EGL)
    find_library(GLESv2-lib GLESv2)
    find_library(OpenSLES-lib OpenSLES)
endif()

# mGBA requires these libraries
find_library(zlib-lib z)
# libpng is not available in Android NDK by default, make it optional
find_library(png-lib png)
if(NOT png-lib)
    message(WARNING "libpng not found, disabling PNG support in mGBA")
    set(MGBA_NO_PNG 1)
    add_compile_definitions(MGBA_NO_PNG)
endif()

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/../include
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/include
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/core
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gba
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gb
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/arm
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/feature
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/debugger
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/script
)

# Debug: Check if source directory exists
message(STATUS "CMAKE_CURRENT_SOURCE_DIR = ${CMAKE_CURRENT_SOURCE_DIR}")
message(STATUS "Looking for sources in: ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/")

# Check if directory exists
if(EXISTS ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src)
    message(STATUS "Directory exists: ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src")
    file(GLOB CHILDREN ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/*)
    message(STATUS "Directory contents: ${CHILDREN}")
else()
    message(WARNING "Directory does NOT exist: ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src")
endif()

# mGBA source files - explicit subdirectory patterns (more reliable than GLOB_RECURSE)
file(GLOB MGBA_CORE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/core/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/core/*.cpp
)

file(GLOB MGBA_GBA_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gba/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gba/*.cpp
)

file(GLOB MGBA_GB_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gb/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gb/*.cpp
)

file(GLOB MGBA_UTIL_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/*.cpp
)

file(GLOB MGBA_UTIL_VFS_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/vfs/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/vfs/*.cpp
)

file(GLOB MGBA_UTIL_GUI_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/gui/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util/gui/*.cpp
)

file(GLOB MGBA_ARM_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/arm/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/arm/*.cpp
)

file(GLOB MGBA_FEATURE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/feature/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/feature/*.cpp
)

file(GLOB MGBA_THIRD_PARTY_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party/*.cpp
)

file(GLOB MGBA_THIRD_PARTY_INIH_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party/inih/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party/inih/*.cpp
)

file(GLOB MGBA_SCRIPT_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/script/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/script/*.cpp
)

file(GLOB MGBA_SM83_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/sm83/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/sm83/*.cpp
)

# Also try recursive glob as fallback for any missed subdirectories
file(GLOB MGBA_RECURSIVE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/**/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/**/*.cpp
)

# Combine all sources
set(MGBA_ALL_SOURCES
    ${MGBA_CORE_SOURCES}
    ${MGBA_GBA_SOURCES}
    ${MGBA_GB_SOURCES}
    ${MGBA_UTIL_SOURCES}
    ${MGBA_UTIL_VFS_SOURCES}
    ${MGBA_UTIL_GUI_SOURCES}
    ${MGBA_ARM_SOURCES}
    ${MGBA_FEATURE_SOURCES}
    ${MGBA_THIRD_PARTY_SOURCES}
    ${MGBA_THIRD_PARTY_INIH_SOURCES}
    ${MGBA_SCRIPT_SOURCES}
    ${MGBA_SM83_SOURCES}
    ${MGBA_RECURSIVE_SOURCES}
    ${MGBA_VERSION_C}
)

list(LENGTH MGBA_ALL_SOURCES total_count)
message(STATUS "Found ${total_count} mGBA source files before filtering")

# Filter out test files and platform-specific files we don't need
# Use path-based patterns to avoid matching on the full absolute path (which contains /main/cpp/)
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/test/.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/main\.(c|cpp)$")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/platform/.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/SDL.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/Qt.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/gl.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/vulkan.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/cli.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/debugger/.*")
# Exclude ELF-related files that need libelf (not available on Android NDK)
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/elf-.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*elf-read.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/elf_read.*")
# Keep formatting.c - it has ftostr_u and strtof_u needed by configuration.c
# Exclude GLSL shader files
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/shader.*")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/opengl.*")

# Exclude platform-specific vfs files that need sys/iosupport.h (not available on Android)
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/vfs-devlist\.")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/vfs-file\.")
list(FILTER MGBA_ALL_SOURCES EXCLUDE REGEX ".*/vfs-zip\.")

# Remove duplicates
list(REMOVE_DUPLICATES MGBA_ALL_SOURCES)

list(LENGTH MGBA_ALL_SOURCES final_count)
message(STATUS "Found ${final_count} mGBA source files after filtering")

# Verify sources were found
if(NOT MGBA_ALL_SOURCES)
    message(FATAL_ERROR "No mGBA source files found! Check that emulation/mgba/src/main/cpp/mgba/src/ exists and contains source files. Run ./download_cores.sh to fetch sources.")
endif()

# Create static library
add_library(mgba_static STATIC ${MGBA_ALL_SOURCES})

# Target properties
set_target_properties(mgba_static PROPERTIES
    C_STANDARD 11
    C_STANDARD_REQUIRED ON
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
    POSITION_INDEPENDENT_CODE ON
    COMPILE_DEFINITIONS "MGBA_CORE;MGBA_INTERNAL;HAVE_CONFIG_H;_GNU_SOURCE;COLOR_16_BIT=0;USE_DEBUGGERS=0;USE_GLFW=0;USE_QT=0;USE_SDL=0;USE_OPENGL=0;HAVE_STRTOF_L=1;HAVE_LOCALE=1"
)

# Include directories for the static library
target_include_directories(mgba_static PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/include
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/core
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gba
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/gb
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/util
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/src/third-party
)

# Link libraries
target_link_libraries(mgba_static
    ${zlib-lib}
)
if(png-lib)
    target_link_libraries(mgba_static ${png-lib})
endif()

# JNI wrapper library
add_library(mgba_jni SHARED
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/mgba_jni.cpp
)

target_link_libraries(mgba_jni
    mgba_static
    ${android-lib}
    ${log-lib}
    ${EGL-lib}
    ${GLESv2-lib}
    ${OpenSLES-lib}
)

# Target properties for JNI library
set_target_properties(mgba_jni PROPERTIES
    OUTPUT_NAME "mgba-jni"
    VERSION ${MGBA_SO_VERSION}
    SOVERSION ${MGBA_SO_VERSION}
    ANDROID_SO_UNDEFINED OFF
)

# Install targets
install(TARGETS mgba_static mgba_jni
    ARCHIVE DESTINATION lib
    LIBRARY DESTINATION lib
    RUNTIME DESTINATION bin
)

# Include JNI headers
target_include_directories(mgba_jni PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}/jni
    ${CMAKE_CURRENT_SOURCE_DIR}/mgba/include
    ${ANDROID_NDK}/sysroot/usr/include
    ${ANDROID_NDK}/sysroot/usr/include/jni
)