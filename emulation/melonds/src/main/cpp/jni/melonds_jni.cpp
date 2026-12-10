/**
 * melonDS JNI Wrapper for Mochi Emulator
 * Provides Java/Kotlin interface to melonDS Nintendo DS core
 */

#include <jni.h>
#include <android/log.h>
#include <android/asset_manager.h>
#include <android/asset_manager_jni.h>
#include <string>
#include <vector>
#include <memory>
#include <mutex>
#include <cstdint>
#include <cstdio>
#include <cstring>

// melonDS core includes - C headers in extern "C", C++ headers outside
// Note: NDS.h has conflicting ScheduleEvent declarations, so we forward declare needed symbols
// Note: Savestate.h includes SPU.h which has C++ templates, so SPU.h must be outside extern "C"
extern "C" {
#include "Savestate.h"
#include "types.h"
}
#include "SPU.h"
#include "GPU.h"

// Forward declare NDS namespace variables (avoid NDS.h ScheduleEvent conflict)
namespace NDS {
    extern u32 KeyInput;
    extern u16 VCount;
    extern u32* Framebuffer[2][2];
    extern int FrontBuffer;
    extern int Renderer;
    extern GPU::RenderSettings RenderSettings;
}

#define LOG_TAG "MelonDSJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

// Input mapping for DS buttons
enum DSButtons {
    BTN_A = 0x0001,
    BTN_B = 0x0002,
    BTN_SELECT = 0x0004,
    BTN_START = 0x0008,
    BTN_RIGHT = 0x0010,
    BTN_LEFT = 0x0020,
    BTN_UP = 0x0040,
    BTN_DOWN = 0x0080,
    BTN_R = 0x0100,
    BTN_L = 0x0200,
    BTN_X = 0x0400,
    BTN_Y = 0x0800,
    BTN_DEBUG = 0x1000,
};

// Screen layout options
enum ScreenLayout {
    LAYOUT_AUTO = 0,
    LAYOUT_VERTICAL = 1,
    LAYOUT_HORIZONTAL = 2,
    LAYOUT_SIDE_BY_SIDE = 3,
    LAYOUT_TOP_LARGE = 4,
    LAYOUT_BOTTOM_LARGE = 5,
    LAYOUT_SINGLE_TOP = 6,
    LAYOUT_SINGLE_BOTTOM = 7,
};

// Savestate wrapper for memory operations
class MemorySavestate : public Savestate {
public:
    MemorySavestate(std::vector<uint8_t>& data, bool save)
        : Savestate("", save), m_data(data), m_pos(0), m_save(save) {
        Error = false;
    }

    ~MemorySavestate() override = default;

    // Override file operations
    bool read(void* buffer, size_t size) {
        if (m_pos + size > m_data.size()) {
            Error = true;
            return false;
        }
        memcpy(buffer, m_data.data() + m_pos, size);
        m_pos += size;
        return true;
    }

    bool write(const void* buffer, size_t size) {
        if (m_pos + size > m_data.size()) {
            m_data.resize(m_pos + size);
        }
        memcpy(m_data.data() + m_pos, buffer, size);
        m_pos += size;
        return true;
    }

    bool seek(int64_t offset, int whence) {
        int64_t newPos = 0;
        switch (whence) {
            case SEEK_SET: newPos = offset; break;
            case SEEK_CUR: newPos = m_pos + offset; break;
            case SEEK_END: newPos = m_data.size() + offset; break;
        }
        if (newPos < 0) newPos = 0;
        if (newPos > (int64_t)m_data.size()) newPos = m_data.size();
        m_pos = (size_t)newPos;
        return true;
    }

    int64_t tell() { return m_pos; }
    int64_t size() { return m_data.size(); }

private:
    std::vector<uint8_t>& m_data;
    size_t m_pos;
    bool m_save;
};

// Wrapper class
class MelonDSCore {
public:
    MelonDSCore() :
        running_(false),
        paused_(false),
        fastForward_(false),
        fastForwardSpeed_(1.0f),
        rewind_(false),
        screenLayout_(LAYOUT_AUTO),
        swapScreens_(false),
        gapSize_(0),
        initialized_(false) {}

    ~MelonDSCore() {
        cleanup();
    }

    bool initialize(JNIEnv* env, jobject assetManager) {
        assetManager_ = AAssetManager_fromJava(env, assetManager);

        // Initialize melonDS
        if (!NDS::Init()) {
            LOGE("Failed to initialize melonDS");
            return false;
        }

        // Initialize GPU
        if (!GPU::Init()) {
            LOGE("Failed to initialize GPU");
            return false;
        }

        // Set up software renderer
        NDS::Renderer = 0; // Software renderer
        GPU::RenderSettings settings;
        settings.Soft_Threaded = false;
        GPU::SetRenderSettings(NDS::Renderer, settings);

        // Initialize SPU
        SPU::Init();

        // Allocate framebuffers (256x192 each screen)
        topFramebuffer_.resize(256 * 192);
        bottomFramebuffer_.resize(256 * 192);

        // Point melonDS framebuffers to our buffers
        NDS::Framebuffer[0][0] = topFramebuffer_.data();
        NDS::Framebuffer[0][1] = topFramebuffer_.data();
        NDS::Framebuffer[1][0] = bottomFramebuffer_.data();
        NDS::Framebuffer[1][1] = bottomFramebuffer_.data();
        NDS::FrontBuffer = 0;

        initialized_ = true;
        LOGI("melonDS initialized successfully");
        return true;
    }

    bool loadGame(const std::string& path) {
        if (!initialized_) return false;

        // Read ROM file using Android AssetManager
        AAsset* asset = AAssetManager_open(assetManager_, path.c_str(), AASSET_MODE_BUFFER);
        if (!asset) {
            LOGE("Failed to open ROM: %s", path.c_str());
            return false;
        }

        off_t size = AAsset_getLength(asset);
        const void* buffer = AAsset_getBuffer(asset);

        // Load cartridge
        bool result = NDS::LoadCart(static_cast<const u8*>(buffer), static_cast<u32>(size), nullptr, 0);

        AAsset_close(asset);

        if (result) {
            NDS::Reset();
            NDS::Start();
            LOGI("Game loaded successfully: %s", path.c_str());
        } else {
            LOGE("Failed to load game: %s", path.c_str());
        }

        return result;
    }

    bool loadGameFromMemory(const uint8_t* data, size_t size) {
        if (!initialized_) return false;

        bool result = NDS::LoadCart(data, static_cast<u32>(size), nullptr, 0);

        if (result) {
            NDS::Reset();
            NDS::Start();
            LOGI("Game loaded from memory successfully");
        } else {
            LOGE("Failed to load game from memory");
        }

        return result;
    }

    void start() {
        running_ = true;
        paused_ = false;
    }

    void pause() {
        paused_ = true;
    }

    void resume() {
        paused_ = false;
    }

    void stop() {
        running_ = false;
        paused_ = false;
    }

    bool saveState(int slot, std::vector<uint8_t>& outData) {
        if (!initialized_ || !NDS::CartInserted()) return false;

        outData.resize(1024 * 1024); // 1MB initial buffer
        MemorySavestate state(outData, true);

        // Serialize state
        bool result = NDS::DoSavestate(&state);

        if (result) {
            outData.resize(state.tell());
            LOGI("Save state saved, size: %zu", outData.size());
        } else {
            LOGE("Failed to save state");
        }

        return result;
    }

    bool loadState(int slot, const std::vector<uint8_t>& data) {
        if (!initialized_) return false;

        std::vector<uint8_t> mutableData = data;
        MemorySavestate state(mutableData, false);

        bool result = NDS::DoSavestate(&state);

        if (result) {
            LOGI("Save state loaded successfully");
        } else {
            LOGE("Failed to load state");
        }

        return result;
    }

    bool saveRam(std::vector<uint8_t>& outData) {
        // Save NDS save data (FLASH/EEPROM/FRAM)
        // This would need implementation based on cartridge type
        return true;
    }

    bool loadRam(const std::vector<uint8_t>& data) {
        // Load NDS save data
        return true;
    }

    void setInput(int player, uint32_t buttons) {
        if (!initialized_) return;

        uint32_t dsButtons = 0;
        if (buttons & (1 << 0)) dsButtons |= BTN_A;        // A
        if (buttons & (1 << 1)) dsButtons |= BTN_B;        // B
        if (buttons & (1 << 2)) dsButtons |= BTN_SELECT;   // Select
        if (buttons & (1 << 3)) dsButtons |= BTN_START;    // Start
        if (buttons & (1 << 4)) dsButtons |= BTN_RIGHT;    // Right
        if (buttons & (1 << 5)) dsButtons |= BTN_LEFT;     // Left
        if (buttons & (1 << 6)) dsButtons |= BTN_UP;       // Up
        if (buttons & (1 << 7)) dsButtons |= BTN_DOWN;     // Down
        if (buttons & (1 << 8)) dsButtons |= BTN_R;        // R
        if (buttons & (1 << 9)) dsButtons |= BTN_L;        // L
        if (buttons & (1 << 10)) dsButtons |= BTN_X;       // X
        if (buttons & (1 << 11)) dsButtons |= BTN_Y;       // Y

        NDS::KeyInput = dsButtons;
    }

    void setCoreOption(const std::string& key, const std::string& value) {
        if (!initialized_) return;

        if (key == "screen_layout") {
            screenLayout_ = std::stoi(value);
            applyScreenLayout();
        } else if (key == "swap_screens") {
            swapScreens_ = value == "true";
        } else if (key == "gap_size") {
            gapSize_ = std::stoi(value);
        } else if (key == "renderer") {
            NDS::Renderer = std::stoi(value);
            GPU::RenderSettings settings;
            settings.Soft_Threaded = false;
            GPU::SetRenderSettings(NDS::Renderer, settings);
        } else if (key == "jit_enabled") {
            // JIT not supported on Android in this build
        }
    }

    std::string getCoreOption(const std::string& key) {
        if (key == "screen_layout") return std::to_string(screenLayout_);
        if (key == "swap_screens") return swapScreens_ ? "true" : "false";
        if (key == "gap_size") return std::to_string(gapSize_);
        if (key == "renderer") return std::to_string(NDS::Renderer);
        return "";
    }

    void reset() {
        if (initialized_) NDS::Reset();
    }

    void hardReset() {
        if (initialized_) {
            NDS::Stop();
            NDS::Reset();
            NDS::Start();
        }
    }

    void takeScreenshot(std::vector<uint8_t>& outData) {
        // Capture both screens
        outData.resize((256 * 192 * 2) * 4); // RGBA8888
        // Would need to copy framebuffer data
    }

    void setFastForward(bool enabled, float speed) {
        fastForward_ = enabled;
        fastForwardSpeed_ = speed;
    }

    void setRewind(bool enabled) {
        rewind_ = enabled;
    }

    void rewindStep() {
        // Step back using save state history
    }

    void getFrame(uint8_t* topBuffer, uint8_t* bottomBuffer, int width, int height) {
        if (!initialized_ || !topBuffer || !bottomBuffer) return;

        // Run frame if not paused
        if (running_ && !paused_) {
            NDS::RunFrame();
        }

        // Copy framebuffers to output (convert from melonDS format to RGBA8888)
        // melonDS uses 15-bit color (XRGB555) or 18-bit color
        // Framebuffer is u32* with XRGB8888 or XRGB1555 format

        int srcWidth = 256;
        int srcHeight = 192;
        int dstWidth = width > 0 ? width : srcWidth;
        int dstHeight = height > 0 ? height : srcHeight;

        // Top screen
        u32* topSrc = NDS::Framebuffer[0][NDS::FrontBuffer];
        if (topSrc) {
            for (int y = 0; y < dstHeight && y < srcHeight; ++y) {
                for (int x = 0; x < dstWidth && x < srcWidth; ++x) {
                    u32 pixel = topSrc[y * srcWidth + x];
                    int idx = (y * dstWidth + x) * 4;
                    // melonDS uses XRGB8888 (0xXXRRGGBB) or similar
                    topBuffer[idx] = (pixel >> 16) & 0xFF;     // R
                    topBuffer[idx + 1] = (pixel >> 8) & 0xFF;  // G
                    topBuffer[idx + 2] = pixel & 0xFF;         // B
                    topBuffer[idx + 3] = 0xFF;                 // A
                }
            }
        }

        // Bottom screen
        u32* bottomSrc = NDS::Framebuffer[1][NDS::FrontBuffer];
        if (bottomSrc) {
            for (int y = 0; y < dstHeight && y < srcHeight; ++y) {
                for (int x = 0; x < dstWidth && x < srcWidth; ++x) {
                    u32 pixel = bottomSrc[y * srcWidth + x];
                    int idx = (y * dstWidth + x) * 4;
                    bottomBuffer[idx] = (pixel >> 16) & 0xFF;     // R
                    bottomBuffer[idx + 1] = (pixel >> 8) & 0xFF;  // G
                    bottomBuffer[idx + 2] = pixel & 0xFF;         // B
                    bottomBuffer[idx + 3] = 0xFF;                 // A
                }
            }
        }
    }

    void setScreenLayout(int layout) {
        screenLayout_ = layout;
        applyScreenLayout();
    }

    void swapScreens(bool swap) {
        swapScreens_ = swap;
    }

    void setGapSize(int gap) {
        gapSize_ = gap;
    }

    void setMicrophoneInput(bool enabled, const std::vector<uint8_t>& data) {
        // DS microphone input
        if (enabled && !data.empty()) {
            // Convert to s16 and pass to melonDS
            const int samples = data.size() / 2;
            if (samples > 0) {
                NDS::MicInputFrame(reinterpret_cast<s16*>(const_cast<uint8_t*>(data.data())), samples);
            }
        }
    }

    void setMotionData(float x, float y, float z) {
        // DS gyroscope/accelerometer - not commonly used
    }

    void setCheats(const std::vector<std::pair<std::string, std::string>>& cheats) {
        // Action Replay cheats for DS
        // Would need to implement AR code parsing
    }

    void setWiFiEnabled(bool enabled) {
        // WiFi emulation
    }

    bool isRunning() const { return running_; }
    bool isPaused() const { return paused_; }
    bool isGameLoaded() const { return initialized_ && NDS::CartInserted(); }

    void cleanup() {
        if (initialized_) {
            NDS::Stop();
            SPU::DeInit();
            GPU::DeInit();
            NDS::DeInit();
            initialized_ = false;
        }
        running_ = false;
        paused_ = false;
    }

    int getFPS() const { return 60; }

private:
    void applyScreenLayout() {
        // Apply screen layout settings to renderer
        GPU::RenderSettings settings;
        settings.Soft_Threaded = false;
        GPU::SetRenderSettings(NDS::Renderer, settings);
    }

    AAssetManager* assetManager_ = nullptr;
    std::vector<u32> topFramebuffer_;
    std::vector<u32> bottomFramebuffer_;
    bool running_;
    bool paused_;
    bool fastForward_;
    float fastForwardSpeed_;
    bool rewind_;
    int screenLayout_;
    bool swapScreens_;
    int gapSize_;
    bool initialized_;
    std::mutex mutex_;
};

// Global core instance
static std::unique_ptr<MelonDSCore> g_core;
static std::mutex g_core_mutex;

static MelonDSCore* getCore() {
    std::lock_guard<std::mutex> lock(g_core_mutex);
    if (!g_core) {
        g_core = std::make_unique<MelonDSCore>();
    }
    return g_core.get();
}

static void releaseCore() {
    std::lock_guard<std::mutex> lock(g_core_mutex);
    g_core.reset();
}

// JNI Functions
extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeInitialize(
    JNIEnv* env, jobject thiz, jobject assetManager) {

    MelonDSCore* core = getCore();
    return core->initialize(env, assetManager) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeLoadGame(
    JNIEnv* env, jobject thiz, jstring path) {

    MelonDSCore* core = getCore();
    const char* pathStr = env->GetStringUTFChars(path, nullptr);
    bool result = core->loadGame(pathStr);
    env->ReleaseStringUTFChars(path, pathStr);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeLoadGameFromBytes(
    JNIEnv* env, jobject thiz, jbyteArray data, jstring fileName) {

    MelonDSCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    bool result = core->loadGameFromMemory(reinterpret_cast<const uint8_t*>(bytes), size);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeStart(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->start();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativePause(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->pause();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeResume(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->resume();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeStop(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->stop();
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSaveState(
    JNIEnv* env, jobject thiz, jint slot) {

    MelonDSCore* core = getCore();
    std::vector<uint8_t> data;
    if (core->saveState(slot, data)) {
        jbyteArray result = env->NewByteArray(data.size());
        env->SetByteArrayRegion(result, 0, data.size(), reinterpret_cast<jbyte*>(data.data()));
        return result;
    }
    return nullptr;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeLoadState(
    JNIEnv* env, jobject thiz, jint slot, jbyteArray data) {

    MelonDSCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    std::vector<uint8_t> stateData(bytes, bytes + size);
    bool result = core->loadState(slot, stateData);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSaveRam(
    JNIEnv* env, jobject thiz) {

    MelonDSCore* core = getCore();
    std::vector<uint8_t> data;
    if (core->saveRam(data)) {
        jbyteArray result = env->NewByteArray(data.size());
        env->SetByteArrayRegion(result, 0, data.size(), reinterpret_cast<jbyte*>(data.data()));
        return result;
    }
    return nullptr;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeLoadRam(
    JNIEnv* env, jobject thiz, jbyteArray data) {

    MelonDSCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    std::vector<uint8_t> ramData(bytes, bytes + size);
    bool result = core->loadRam(ramData);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetInput(
    JNIEnv* env, jobject thiz, jint player, jint buttons) {

    MelonDSCore* core = getCore();
    core->setInput(player, static_cast<uint32_t>(buttons));
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetCoreOption(
    JNIEnv* env, jobject thiz, jstring key, jstring value) {

    MelonDSCore* core = getCore();
    const char* keyStr = env->GetStringUTFChars(key, nullptr);
    const char* valueStr = env->GetStringUTFChars(value, nullptr);

    core->setCoreOption(keyStr, valueStr);

    env->ReleaseStringUTFChars(key, keyStr);
    env->ReleaseStringUTFChars(value, valueStr);
}

JNIEXPORT jstring JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeGetCoreOption(
    JNIEnv* env, jobject thiz, jstring key) {

    MelonDSCore* core = getCore();
    const char* keyStr = env->GetStringUTFChars(key, nullptr);
    std::string value = core->getCoreOption(keyStr);
    env->ReleaseStringUTFChars(key, keyStr);

    return env->NewStringUTF(value.c_str());
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeReset(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->reset();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeHardReset(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->hardReset();
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeTakeScreenshot(
    JNIEnv* env, jobject thiz) {

    MelonDSCore* core = getCore();
    std::vector<uint8_t> data;
    core->takeScreenshot(data);

    if (!data.empty()) {
        jbyteArray result = env->NewByteArray(data.size());
        env->SetByteArrayRegion(result, 0, data.size(), reinterpret_cast<jbyte*>(data.data()));
        return result;
    }
    return nullptr;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetFastForward(
    JNIEnv* env, jobject thiz, jboolean enabled, jfloat speed) {

    MelonDSCore* core = getCore();
    core->setFastForward(enabled == JNI_TRUE, speed);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetRewind(
    JNIEnv* env, jobject thiz, jboolean enabled) {

    MelonDSCore* core = getCore();
    core->setRewind(enabled == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeRewindStep(
    JNIEnv* env, jobject thiz) {

    MelonDSCore* core = getCore();
    core->rewindStep();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeGetFrames(
    JNIEnv* env, jobject thiz, jobject topBuffer, jobject bottomBuffer, jint width, jint height) {

    MelonDSCore* core = getCore();
    uint8_t* topPixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(topBuffer));
    uint8_t* bottomPixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(bottomBuffer));

    if (topPixels && bottomPixels) {
        core->getFrame(topPixels, bottomPixels, width, height);
    }
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetScreenLayout(
    JNIEnv* env, jobject thiz, jint layout) {

    MelonDSCore* core = getCore();
    core->setScreenLayout(layout);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSwapScreens(
    JNIEnv* env, jobject thiz, jboolean swap) {

    MelonDSCore* core = getCore();
    core->swapScreens(swap == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetGapSize(
    JNIEnv* env, jobject thiz, jint gap) {

    MelonDSCore* core = getCore();
    core->setGapSize(gap);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetMicrophoneInput(
    JNIEnv* env, jobject thiz, jboolean enabled, jbyteArray data) {

    MelonDSCore* core = getCore();

    std::vector<uint8_t> micData;
    if (data) {
        jsize size = env->GetArrayLength(data);
        jbyte* bytes = env->GetByteArrayElements(data, nullptr);
        micData.assign(bytes, bytes + size);
        env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    }

    core->setMicrophoneInput(enabled == JNI_TRUE, micData);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetMotionData(
    JNIEnv* env, jobject thiz, jfloat x, jfloat y, jfloat z) {

    MelonDSCore* core = getCore();
    core->setMotionData(x, y, z);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetCheats(
    JNIEnv* env, jobject thiz, jobjectArray codes, jobjectArray descriptions, jbooleanArray enabled) {

    MelonDSCore* core = getCore();

    jsize count = env->GetArrayLength(codes);
    std::vector<std::pair<std::string, std::string>> cheats;

    for (jsize i = 0; i < count; i++) {
        jstring codeStr = static_cast<jstring>(env->GetObjectArrayElement(codes, i));
        jstring descStr = static_cast<jstring>(env->GetObjectArrayElement(descriptions, i));
        jboolean en = env->GetBooleanArrayElements(enabled, nullptr)[i];

        const char* code = env->GetStringUTFChars(codeStr, nullptr);
        const char* desc = env->GetStringUTFChars(descStr, nullptr);

        if (en) {
            cheats.emplace_back(code, desc);
        }

        env->ReleaseStringUTFChars(codeStr, code);
        env->ReleaseStringUTFChars(descStr, desc);
        env->DeleteLocalRef(codeStr);
        env->DeleteLocalRef(descStr);
    }

    core->setCheats(cheats);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeSetWiFiEnabled(
    JNIEnv* env, jobject thiz, jboolean enabled) {

    MelonDSCore* core = getCore();
    core->setWiFiEnabled(enabled == JNI_TRUE);
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeIsRunning(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    return core->isRunning() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeIsGameLoaded(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    return core->isGameLoaded() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_melonds_MelonDSCore_nativeRelease(
    JNIEnv* env, jobject thiz) {
    MelonDSCore* core = getCore();
    core->cleanup();
    releaseCore();
}

} // extern "C"