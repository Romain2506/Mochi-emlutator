cmake_minimum_required(VERSION 3.22.1)

project(gambatte_core LANGUAGES C CXX)

# Gambatte core configuration
set(GAMBATTE_VERSION "0.5.0")
set(GAMBATTE_SO_VERSION "1")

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
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -DNDEBUG")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -DNDEBUG")
elseif(CMAKE_BUILD_TYPE STREQUAL "Debug")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O0 -g -DDEBUG")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O0 -g -DDEBUG")
endif()

# Architecture-specific optimizations
if(CMAKE_ANDROID_ARCH_ABI STREQUAL "arm64-v8a")
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv8-a -mtune=cortex-a53")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv8-a -mtune=cortex-a53")
elseif(CMAKE_ANDROID_ARCH_ABI STREQUAL "armeabi-v7a")
    # For Android NDK r21+ with clang, -mfloat-abi=hard and -mfpu=neon are not supported
    # The target thumbv7-none-linux-android* uses hard-float ABI by default with NEON
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv7-a -mtune=cortex-a9")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv7-a -mtune=cortex-a9")
endif()

# Android-specific flags
if(ANDROID)
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -DANDROID -D__ANDROID__ -DGAMBATTE_ANDROID -D__LIBRETRO__ -DVIDEO_RGB565")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DANDROID -D__ANDROID__ -DGAMBATTE_ANDROID -D__LIBRETRO__ -DVIDEO_RGB565")

    # Link against Android libraries
    find_library(android-lib android)
    find_library(log-lib log)
    find_library(EGL-lib EGL)
    find_library(GLESv2-lib GLESv2)
endif()

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/../include
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/include
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/include
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/common
)

# Gambatte source files - from libgambatte
# Explicitly list subdirectories to ensure recursive glob works reliably
message(STATUS "CMAKE_CURRENT_SOURCE_DIR = ${CMAKE_CURRENT_SOURCE_DIR}")
message(STATUS "Looking for sources in: ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/")

# Check if directory exists
if(EXISTS ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src)
    message(STATUS "Directory exists: ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src")
    file(GLOB CHILDREN ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/*)
    message(STATUS "Directory contents: ${CHILDREN}")
else()
    message(WARNING "Directory does NOT exist: ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src")
endif()

file(GLOB GAMBATTE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/mem/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/mem/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/sound/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/sound/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/video/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/video/*.c
    # libretro directory (sibling of src/, not under it) - needed when __LIBRETRO__ is defined
    # Include files that provide core symbols used by libretro.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/libretro.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/gambatte_log.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/blipper.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/cc_resampler.c
    # libretro-common files needed by libretro.cpp and file_path.c (without config.h dependency)
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/file/file_path.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/compat/compat_strl.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/string/stdstring.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/time/rtime.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/encodings/encoding_utf.c
    # Stubs for libretro functions not available on Android
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/libretro_stubs.c
)

list(LENGTH GAMBATTE_SOURCES explicit_count)
message(STATUS "Explicit GLOB found ${explicit_count} files: ${GAMBATTE_SOURCES}")

# Also try recursive glob as fallback (CMake 3.22+)
file(GLOB GAMBATTE_SOURCES_RECURSIVE
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/**/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/**/*.c
    # Explicitly include only needed libretro files
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/libretro.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/gambatte_log.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/blipper.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro/cc_resampler.c
    # libretro-common
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/file/file_path.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/compat/compat_strl.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/string/stdstring.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/time/rtime.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/libretro-common/encodings/encoding_utf.c
    # Stubs
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/libretro_stubs.c
)
list(LENGTH GAMBATTE_SOURCES_RECURSIVE recursive_count)
message(STATUS "Recursive GLOB found ${recursive_count} files: ${GAMBATTE_SOURCES_RECURSIVE}")
list(APPEND GAMBATTE_SOURCES ${GAMBATTE_SOURCES_RECURSIVE})

# Remove duplicates
list(REMOVE_DUPLICATES GAMBATTE_SOURCES)

# Filter out test files and platform-specific files we don't need
# Use filename-only patterns to avoid matching directory paths like /src/main/cpp/
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*/test/.*")
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*/main\.cpp$")
# Note: libretro files are now INCLUDED (not excluded) because when __LIBRETRO__ is defined,
# core code calls functions like gambatte_log, cartridge_set_rumble, LCD methods defined there
# Exclude Qt-specific files
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*Qt.*")
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*qrc.*")

# Verify sources were found
if(NOT GAMBATTE_SOURCES)
    message(FATAL_ERROR "No Gambatte source files found! Check that emulation/gambatte/src/main/cpp/gambatte/libgambatte/src/ exists and contains source files. Run ./download_cores.sh to fetch sources.")
endif()

list(LENGTH GAMBATTE_SOURCES final_count)
message(STATUS "Found ${final_count} Gambatte source files after filtering")

# Create static library
add_library(gambatte_static STATIC ${GAMBATTE_SOURCES})

# Target properties
set_target_properties(gambatte_static PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
    POSITION_INDEPENDENT_CODE ON
    COMPILE_DEFINITIONS "GAMBATTE_CORE;HAVE_CONFIG_H;_GNU_SOURCE"
)

# Include directories for the static library
target_include_directories(gambatte_static PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/include
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src
)

# JNI wrapper library
add_library(gambatte_jni SHARED
    ${CMAKE_CURRENT_SOURCE_DIR}/jni/gambatte_jni.cpp
)

target_link_libraries(gambatte_jni
    gambatte_static
    ${android-lib}
    ${log-lib}
)

# Target properties for JNI library
set_target_properties(gambatte_jni PROPERTIES
    OUTPUT_NAME "gambatte-jni"
    VERSION ${GAMBATTE_SO_VERSION}
    SOVERSION ${GAMBATTE_SO_VERSION}
    ANDROID_SO_UNDEFINED OFF
)

# Install targets
install(TARGETS gambatte_static gambatte_jni
    ARCHIVE DESTINATION lib
    LIBRARY DESTINATION lib
    RUNTIME DESTINATION bin
)

# Include JNI headers
target_include_directories(gambatte_jni PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}/jni
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/include
    ${ANDROID_NDK}/sysroot/usr/include
    ${ANDROID_NDK}/sysroot/usr/include/jni
)