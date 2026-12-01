/**
 * System Information Utilities for Mochi Emulator
 */

#include <jni.h>
#include <android/log.h>
#include <android/api-level.h>
#include <sys/system_properties.h>
#include <cpu-features.h>
#include <string>
#include <sstream>

#define LOG_TAG "MochiSystemInfo"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace mochi {
namespace system {

struct SystemInfo {
    int sdkVersion = 0;
    std::string deviceModel;
    std::string deviceBrand;
    std::string deviceManufacturer;
    std::string deviceHardware;
    std::string cpuAbi;
    std::string cpuAbi2;
    int cpuCount = 0;
    uint64_t cpuFeatures = 0;
    long totalMemory = 0;
    long availableMemory = 0;
    long totalStorage = 0;
    long freeStorage = 0;
    std::string gpuRenderer;
    std::string gpuVendor;
    std::string glVersion;
    std::string glExtensions;
    bool isEmulator = false;
    bool isRooted = false;
};

// Get system property
std::string getSystemProperty(const char* key, const char* defaultValue = "") {
    char value[PROP_VALUE_MAX];
    int len = __system_property_get(key, value);
    if (len > 0) {
        return std::string(value, len);
    }
    return defaultValue;
}

// Get CPU ABI
std::string getCpuAbi() {
    return getSystemProperty("ro.product.cpu.abi", "unknown");
}

std::string getCpuAbi2() {
    return getSystemProperty("ro.product.cpu.abi2", "");
}

// Get CPU features
uint64_t getCpuFeatures() {
    uint64_t features = 0;

    // Check for NEON
    if (android_getCpuFamily() == ANDROID_CPU_FAMILY_ARM) {
        uint64_t cpuFeatures = android_getCpuFeatures();
        if (cpuFeatures & ANDROID_CPU_ARM_FEATURE_NEON) {
            features |= 1 << 0; // NEON
        }
        if (cpuFeatures & ANDROID_CPU_ARM_FEATURE_VFPv3) {
            features |= 1 << 1; // VFPv3
        }
        if (cpuFeatures & ANDROID_CPU_ARM_FEATURE_VFPv3_D32) {
            features |= 1 << 2; // VFPv3-D32
        }
        if (android_getCpuFamily() == ANDROID_CPU_FAMILY_ARM64) {
            features |= 1 << 3; // ARM64
        }
    } else if (android_getCpuFamily() == ANDROID_CPU_FAMILY_X86) {
        features |= 1 << 4; // x86
        uint64_t cpuFeatures = android_getCpuFeatures();
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_SSSE3) {
            features |= 1 << 5; // SSSE3
        }
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_POPCNT) {
            features |= 1 << 6; // POPCNT
        }
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_MOVBE) {
            features |= 1 << 7; // MOVBE
        }
    } else if (android_getCpuFamily() == ANDROID_CPU_FAMILY_X86_64) {
        features |= 1 << 8; // x86_64
        uint64_t cpuFeatures = android_getCpuFeatures();
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_SSSE3) {
            features |= 1 << 5; // SSSE3
        }
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_POPCNT) {
            features |= 1 << 6; // POPCNT
        }
        if (cpuFeatures & ANDROID_CPU_X86_FEATURE_MOVBE) {
            features |= 1 << 7; // MOVBE
        }
    }

    return features;
}

// Get CPU count
int getCpuCount() {
    return android_getCpuCount();
}

// Get memory info
void getMemoryInfo(long& totalMem, long& availMem) {
    struct sysinfo info;
    if (sysinfo(&info) == 0) {
        totalMem = info.totalram * info.mem_unit;
        availMem = info.freeram * info.mem_unit;
    } else {
        totalMem = 0;
        availMem = 0;
    }
}

// Get storage info
void getStorageInfo(const char* path, long& totalSpace, long& freeSpace) {
    struct statfs stat;
    if (statfs(path, &stat) == 0) {
        totalSpace = static_cast<long>(stat.f_blocks) * stat.f_bsize;
        freeSpace = static_cast<long>(stat.f_bavail) * stat.f_bsize;
    } else {
        totalSpace = 0;
        freeSpace = 0;
    }
}

// Check if device is emulator
bool isEmulator() {
    std::string model = getSystemProperty("ro.product.model", "");
    std::string brand = getSystemProperty("ro.product.brand", "");
    std::string hardware = getSystemProperty("ro.hardware", "");
    std::string fingerprint = getSystemProperty("ro.build.fingerprint", "");

    // Common emulator indicators
    return model.find("sdk") != std::string::npos ||
           model.find("emulator") != std::string::npos ||
           brand.find("generic") != std::string::npos ||
           hardware.find("goldfish") != std::string::npos ||
           fingerprint.find("generic") != std::string::npos;
}

// Check if device is rooted (basic check)
bool isRooted() {
    // Check for su binary
    const char* paths[] = {
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/su",
        "/system/bin/.ext/su",
        "/system/usr/we-need-root/su"
    };

    for (const char* path : paths) {
        if (access(path, F_OK) == 0) {
            return true;
        }
    }

    // Check for common root apps
    const char* packages[] = {
        "com.noshufou.android.su",
        "com.noshufou.android.su.elite",
        "eu.chainfire.supersu",
        "com.koushikdutta.superuser",
        "com.thirdparty.superuser",
        "com.yellowes.su",
        "com.koushikdutta.rommanager",
        "com.koushikdutta.rommanager.license"
    };

    // This would need PackageManager to check properly
    // For now, just return false
    return false;
}

// Get OpenGL info (requires EGL context)
void getGlInfo(std::string& renderer, std::string& vendor, std::string& version, std::string& extensions) {
    // This would need to be called from a thread with EGL context
    // For now, return empty strings
    renderer = "";
    vendor = "";
    version = "";
    extensions = "";
}

// Get complete system info
SystemInfo getSystemInfo() {
    SystemInfo info;

    info.sdkVersion = __ANDROID_API__;
    info.deviceModel = getSystemProperty("ro.product.model", "Unknown");
    info.deviceBrand = getSystemProperty("ro.product.brand", "Unknown");
    info.deviceManufacturer = getSystemProperty("ro.product.manufacturer", "Unknown");
    info.deviceHardware = getSystemProperty("ro.hardware", "Unknown");
    info.cpuAbi = getCpuAbi();
    info.cpuAbi2 = getCpuAbi2();
    info.cpuCount = getCpuCount();
    info.cpuFeatures = getCpuFeatures();

    getMemoryInfo(info.totalMemory, info.availableMemory);
    getStorageInfo("/data", info.totalStorage, info.freeStorage);

    info.isEmulator = isEmulator();
    info.isRooted = isRooted();

    getGlInfo(info.gpuRenderer, info.gpuVendor, info.glVersion, info.glExtensions);

    return info;
}

// Format system info as string
std::string formatSystemInfo(const SystemInfo& info) {
    std::ostringstream oss;

    oss << "=== Mochi Emulator System Info ===\n";
    oss << "SDK Version: " << info.sdkVersion << "\n";
    oss << "Device: " << info.deviceBrand << " " << info.deviceModel << "\n";
    oss << "Manufacturer: " << info.deviceManufacturer << "\n";
    oss << "Hardware: " << info.deviceHardware << "\n";
    oss << "CPU ABI: " << info.cpuAbi;
    if (!info.cpuAbi2.empty()) {
        oss << ", " << info.cpuAbi2;
    }
    oss << "\n";
    oss << "CPU Cores: " << info.cpuCount << "\n";
    oss << "CPU Features: 0x" << std::hex << info.cpuFeatures << std::dec << "\n";
    oss << "Total Memory: " << (info.totalMemory / (1024 * 1024)) << " MB\n";
    oss << "Available Memory: " << (info.availableMemory / (1024 * 1024)) << " MB\n";
    oss << "Total Storage: " << (info.totalStorage / (1024 * 1024)) << " MB\n";
    oss << "Free Storage: " << (info.freeStorage / (1024 * 1024)) << " MB\n";
    oss << "Is Emulator: " << (info.isEmulator ? "Yes" : "No") << "\n";
    oss << "Is Rooted: " << (info.isRooted ? "Yes" : "No") << "\n";
    if (!info.gpuRenderer.empty()) {
        oss << "GPU Renderer: " << info.gpuRenderer << "\n";
        oss << "GPU Vendor: " << info.gpuVendor << "\n";
        oss << "GL Version: " << info.glVersion << "\n";
    }
    oss << "=====================================\n";

    return oss.str();
}

} // namespace system
} // namespace mochi