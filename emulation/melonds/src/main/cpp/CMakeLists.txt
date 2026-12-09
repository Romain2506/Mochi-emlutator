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
find_library(png-lib png)

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/../include
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/ARMJIT_A64
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/ARMJIT_x64
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/dolphin
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/fatfs
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/sha1
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/teakra
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/tiny-AES-c
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/xxhash
)

# melonDS source files
file(GLOB MELONDS_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/**/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src/**/*.c
)

# Filter out test files and platform-specific files
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*test.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*main.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*platform/.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*SDL.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*Qt.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*gl.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*vulkan.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*d3d.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*OpenGL.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*GPU3D_OpenGL.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*GPU_OpenGL.*")
list(FILTER MELONDS_SOURCES EXCLUDE REGEX ".*ARMJIT.*")

# Create static library
add_library(melonds_static STATIC ${MELONDS_SOURCES})

# Target properties
set_target_properties(melonds_static PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
    C_STANDARD 11
    C_STANDARD_REQUIRED ON
    POSITION_INDEPENDENT_CODE ON
    COMPILE_DEFINITIONS "MELONDS_CORE;HAVE_CONFIG_H;_GNU_SOURCE;NOMINMAX;ANDROID_BUILD;JIT_ENABLED=0;OGLRENDERER_ENABLED=0"
)

# Include directories for the static library
target_include_directories(melonds_static PUBLIC
    ${CMAKE_CURRENT_SOURCE_DIR}/melonds/src
)

# Link libraries
target_link_libraries(melonds_static
    ${zlib-lib}
    ${png-lib}
)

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