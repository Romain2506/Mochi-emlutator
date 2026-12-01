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
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -march=armv7-a -mfloat-abi=hard -mfpu=neon -mtune=cortex-a9")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -march=armv7-a -mfloat-abi=hard -mfpu=neon -mtune=cortex-a9")
endif()

# Android-specific flags
if(ANDROID)
    set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -DANDROID -D__ANDROID__ -DGAMBATTE_ANDROID")
    set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -DANDROID -D__ANDROID__ -DGAMBATTE_ANDROID")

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
)

# Gambatte source files - from libgambatte
file(GLOB GAMBATTE_SOURCES
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/*.c
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/**/*.cpp
    ${CMAKE_CURRENT_SOURCE_DIR}/gambatte/libgambatte/src/**/*.c
)

# Filter out test files and platform-specific files we don't need
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*test.*")
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*main.*")
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*libretro.*")
# Exclude Qt-specific files
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*Qt.*")
list(FILTER GAMBATTE_SOURCES EXCLUDE REGEX ".*qrc.*")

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