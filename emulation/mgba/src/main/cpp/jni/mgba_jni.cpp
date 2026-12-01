/**
 * mGBA JNI Wrapper for Mochi Emulator
 * Provides Java/Kotlin interface to mGBA Game Boy Advance core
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

// mGBA core includes
extern "C" {
#include <mgba/core/core.h>
#include <mgba/core/interface.h>
#include <mgba/core/cheats.h>
#include <mgba/core/config.h>
#include <mgba/core/serialize.h>
#include <mgba/util/vfile.h>
#include <mgba/gba/gba.h>
}

#define LOG_TAG "MgbaJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

// Input mapping for GBA buttons (matches mGBA's mCoreKey enum)
enum GBAButtons {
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
};

// VFile wrapper for Android assets
struct AndroidVFile {
    struct VFile d;
    AAssetManager* assetManager;
    AAsset* asset;
    std::string path;
    bool isMemory;
    const uint8_t* memoryData;
    size_t memorySize;
    size_t memoryPos;
};

static size_t androidVFileRead(struct VFile* vf, void* buffer, size_t size) {
    AndroidVFile* avf = (AndroidVFile*)vf;
    if (avf->isMemory) {
        size_t remaining = avf->memorySize - avf->memoryPos;
        size_t toRead = size < remaining ? size : remaining;
        if (toRead > 0) {
            memcpy(buffer, avf->memoryData + avf->memoryPos, toRead);
            avf->memoryPos += toRead;
        }
        return toRead;
    } else if (avf->asset) {
        return AAsset_read(avf->asset, buffer, size);
    }
    return 0;
}

static size_t androidVFileWrite(struct VFile* vf, const void* buffer, size_t size) {
    return 0; // Read-only
}

static int64_t androidVFileSeek(struct VFile* vf, int64_t offset, int whence) {
    AndroidVFile* avf = (AndroidVFile*)vf;
    if (avf->isMemory) {
        int64_t newPos = 0;
        switch (whence) {
            case SEEK_SET: newPos = offset; break;
            case SEEK_CUR: newPos = avf->memoryPos + offset; break;
            case SEEK_END: newPos = avf->memorySize + offset; break;
        }
        if (newPos < 0) newPos = 0;
        if (newPos > (int64_t)avf->memorySize) newPos = avf->memorySize;
        avf->memoryPos = (size_t)newPos;
        return newPos;
    } else if (avf->asset) {
        return AAsset_seek64(avf->asset, offset, whence);
    }
    return -1;
}

static int64_t androidVFileTell(struct VFile* vf) {
    AndroidVFile* avf = (AndroidVFile*)vf;
    if (avf->isMemory) {
        return avf->memoryPos;
    } else if (avf->asset) {
        return AAsset_seek64(avf->asset, 0, SEEK_CUR);
    }
    return -1;
}

static int64_t androidVFileSize(struct VFile* vf) {
    AndroidVFile* avf = (AndroidVFile*)vf;
    if (avf->isMemory) {
        return avf->memorySize;
    } else if (avf->asset) {
        return AAsset_getLength64(avf->asset);
    }
    return -1;
}

static void androidVFileClose(struct VFile* vf) {
    AndroidVFile* avf = (AndroidVFile*)vf;
    if (avf->asset) {
        AAsset_close(avf->asset);
        avf->asset = nullptr;
    }
    delete avf;
}

static struct VFile* androidVFileOpen(AAssetManager* assetManager, const char* path) {
    AndroidVFile* avf = new AndroidVFile();
    memset(avf, 0, sizeof(AndroidVFile));
    avf->assetManager = assetManager;
    avf->path = path;
    avf->isMemory = false;

    avf->asset = AAssetManager_open(assetManager, path, AASSET_MODE_BUFFER);
    if (!avf->asset) {
        delete avf;
        return nullptr;
    }

    avf->d.read = androidVFileRead;
    avf->d.write = androidVFileWrite;
    avf->d.seek = androidVFileSeek;
    avf->d.tell = androidVFileTell;
    avf->d.size = androidVFileSize;
    avf->d.close = androidVFileClose;

    return (struct VFile*)avf;
}

static struct VFile* androidVFileOpenMemory(const uint8_t* data, size_t size) {
    AndroidVFile* avf = new AndroidVFile();
    memset(avf, 0, sizeof(AndroidVFile));
    avf->isMemory = true;
    avf->memoryData = data;
    avf->memorySize = size;
    avf->memoryPos = 0;

    avf->d.read = androidVFileRead;
    avf->d.write = androidVFileWrite;
    avf->d.seek = androidVFileSeek;
    avf->d.tell = androidVFileTell;
    avf->d.size = androidVFileSize;
    avf->d.close = androidVFileClose;

    return (struct VFile*)avf;
}

// Wrapper class
class MgbaCore {
public:
    MgbaCore() : core_(nullptr), running_(false), paused_(false), fastForward_(false), fastForwardSpeed_(1.0f) {}

    ~MgbaCore() {
        cleanup();
    }

    bool initialize(JNIEnv* env, jobject assetManager) {
        assetManager_ = AAssetManager_fromJava(env, assetManager);
        core_ = mCoreCreate(mPLATFORM_GBA);
        if (!core_) return false;

        mCoreInitConfig(core_, "android");
        mCoreLoadConfig(core_);

        // Set up video buffer (240x160 for GBA)
        videoBuffer_.resize(240 * 160);
        core_->setVideoBuffer(core_, videoBuffer_.data(), 240);

        return true;
    }

    bool loadGame(const std::string& path) {
        if (!core_) return false;

        struct VFile* vf = androidVFileOpen(assetManager_, path.c_str());
        if (!vf) return false;

        bool result = mCoreLoadFile(core_, path.c_str());
        vf->close(vf);

        return result;
    }

    bool loadGameFromMemory(const uint8_t* data, size_t size) {
        if (!core_) return false;

        struct VFile* vf = androidVFileOpenMemory(data, size);
        if (!vf) return false;

        bool result = mCorePreloadVF(core_, vf);
        vf->close(vf);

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
        if (!core_) return false;
        // mGBA handles save states internally
        return mCoreSaveState(core_, slot, 0);
    }

    bool loadState(int slot, const std::vector<uint8_t>& data) {
        if (!core_) return false;
        return mCoreLoadState(core_, slot, 0);
    }

    bool saveRam(std::vector<uint8_t>& outData) {
        if (!core_) return false;

        void* sram = nullptr;
        size_t size = core_->savedataClone(core_, &sram);
        if (sram && size > 0) {
            outData.assign(static_cast<uint8_t*>(sram), static_cast<uint8_t*>(sram) + size);
            free(sram);
            return true;
        }
        return false;
    }

    bool loadRam(const std::vector<uint8_t>& data) {
        if (!core_) return false;
        return core_->savedataRestore(core_, data.data(), data.size(), true);
    }

    void setInput(int player, uint32_t buttons) {
        if (!core_ || player != 0) return;

        uint32_t gbaButtons = 0;
        if (buttons & (1 << 0)) gbaButtons |= BTN_A;       // A
        if (buttons & (1 << 1)) gbaButtons |= BTN_B;       // B
        if (buttons & (1 << 2)) gbaButtons |= BTN_SELECT;  // Select
        if (buttons & (1 << 3)) gbaButtons |= BTN_START;   // Start
        if (buttons & (1 << 4)) gbaButtons |= BTN_RIGHT;   // Right
        if (buttons & (1 << 5)) gbaButtons |= BTN_LEFT;    // Left
        if (buttons & (1 << 6)) gbaButtons |= BTN_UP;      // Up
        if (buttons & (1 << 7)) gbaButtons |= BTN_DOWN;    // Down
        if (buttons & (1 << 8)) gbaButtons |= BTN_R;       // R
        if (buttons & (1 << 9)) gbaButtons |= BTN_L;       // L

        core_->setKeys(core_, gbaButtons);
    }

    void setCoreOption(const std::string& key, const std::string& value) {
        if (!core_) return;
        core_->reloadConfigOption(core_, key.c_str(), &core_->config);
    }

    std::string getCoreOption(const std::string& key) {
        // Would need to query config
        return "";
    }

    void reset() {
        if (core_) core_->reset(core_);
    }

    void hardReset() {
        if (core_) core_->reset(core_);
    }

    void takeScreenshot(std::vector<uint8_t>& outData) {
        if (!core_) return;
        mCoreTakeScreenshot(core_);
    }

    void setFastForward(bool enabled, float speed) {
        fastForward_ = enabled;
        fastForwardSpeed_ = speed;
    }

    void setRewind(bool enabled) {
        // mGBA supports rewind
        if (core_) {
            // Enable/disable rewind in config
        }
    }

    void rewindStep() {
        // Step back using mGBA's rewind feature
    }

    void getFrame(uint8_t* buffer, int width, int height) {
        if (!core_ || !buffer) return;

        // Get pixels from mGBA
        const void* pixels = nullptr;
        size_t stride = 0;
        core_->getPixels(core_, &pixels, &stride);

        if (pixels) {
            // Convert from mGBA format (XBGR8) to RGBA8888
            const uint32_t* src = static_cast<const uint32_t*>(pixels);
            uint8_t* dst = buffer;
            int srcWidth = 240;
            int srcHeight = 160;

            for (int y = 0; y < height && y < srcHeight; ++y) {
                for (int x = 0; x < width && x < srcWidth; ++x) {
                    uint32_t pixel = src[y * (stride / 4) + x];
                    // mGBA uses XBGR8, convert to RGBA8888
                    int idx = (y * width + x) * 4;
                    dst[idx] = (pixel >> 16) & 0xFF;     // R
                    dst[idx + 1] = (pixel >> 8) & 0xFF;  // G
                    dst[idx + 2] = pixel & 0xFF;         // B
                    dst[idx + 3] = 0xFF;                 // A
                }
            }
        }
    }

    void setCheats(const std::vector<std::pair<std::string, std::string>>& cheats) {
        if (!core_) return;

        struct mCheatDevice* cheatDevice = core_->cheatDevice(core_);
        if (!cheatDevice) return;

        struct mCheatSet* set = cheatDevice->createSet(cheatDevice, "Mochi Cheats");
        if (!set) return;

        for (const auto& cheat : cheats) {
            if (cheat.second.empty()) {
                mCheatAddLine(set, cheat.first.c_str(), CHEAT_ACTION_REPLAY);
            }
        }

        mCheatAddSet(cheatDevice, set);
        mCheatRefresh(cheatDevice, set);
    }

    void setMotionData(float x, float y, float z) {
        // GBA supports gyroscope via mPERIPH_ROTATION
    }

    void setRumble(bool enabled) {
        // GBA supports rumble via mPERIPH_RUMBLE
    }

    bool isRunning() const { return running_; }
    bool isPaused() const { return paused_; }
    bool isGameLoaded() const { return core_ && core_->romSize(core_) > 0; }

    void cleanup() {
        if (core_) {
            core_->unloadROM(core_);
            core_->deinit(core_);
            free(core_);
            core_ = nullptr;
        }
        running_ = false;
        paused_ = false;
    }

    // Run one frame
    void runFrame() {
        if (core_ && running_ && !paused_) {
            core_->runFrame(core_);
        }
    }

    // Get current FPS
    int getFPS() const {
        if (!core_) return 0;
        return 60; // GBA runs at 60 FPS
    }

private:
    struct mCore* core_;
    AAssetManager* assetManager_ = nullptr;
    std::vector<uint32_t> videoBuffer_;
    bool running_;
    bool paused_;
    bool fastForward_;
    float fastForwardSpeed_;
    std::mutex mutex_;
};

// Global core instance
static std::unique_ptr<MgbaCore> g_core;
static std::mutex g_core_mutex;

static MgbaCore* getCore() {
    std::lock_guard<std::mutex> lock(g_core_mutex);
    if (!g_core) {
        g_core = std::make_unique<MgbaCore>();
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
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeInitialize(
    JNIEnv* env, jobject thiz, jobject assetManager) {

    MgbaCore* core = getCore();
    return core->initialize(env, assetManager) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeLoadGame(
    JNIEnv* env, jobject thiz, jstring path) {

    MgbaCore* core = getCore();
    const char* pathStr = env->GetStringUTFChars(path, nullptr);
    bool result = core->loadGame(pathStr);
    env->ReleaseStringUTFChars(path, pathStr);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeLoadGameFromBytes(
    JNIEnv* env, jobject thiz, jbyteArray data, jstring fileName) {

    MgbaCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    bool result = core->loadGameFromMemory(reinterpret_cast<const uint8_t*>(bytes), size);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeStart(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->start();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativePause(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->pause();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeResume(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->resume();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeStop(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->stop();
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSaveState(
    JNIEnv* env, jobject thiz, jint slot) {

    MgbaCore* core = getCore();
    std::vector<uint8_t> data;
    if (core->saveState(slot, data)) {
        jbyteArray result = env->NewByteArray(data.size());
        env->SetByteArrayRegion(result, 0, data.size(), reinterpret_cast<jbyte*>(data.data()));
        return result;
    }
    return nullptr;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeLoadState(
    JNIEnv* env, jobject thiz, jint slot, jbyteArray data) {

    MgbaCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    std::vector<uint8_t> stateData(bytes, bytes + size);
    bool result = core->loadState(slot, stateData);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSaveRam(
    JNIEnv* env, jobject thiz) {

    MgbaCore* core = getCore();
    std::vector<uint8_t> data;
    if (core->saveRam(data)) {
        jbyteArray result = env->NewByteArray(data.size());
        env->SetByteArrayRegion(result, 0, data.size(), reinterpret_cast<jbyte*>(data.data()));
        return result;
    }
    return nullptr;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeLoadRam(
    JNIEnv* env, jobject thiz, jbyteArray data) {

    MgbaCore* core = getCore();
    jsize size = env->GetArrayLength(data);
    jbyte* bytes = env->GetByteArrayElements(data, nullptr);

    std::vector<uint8_t> ramData(bytes, bytes + size);
    bool result = core->loadRam(ramData);

    env->ReleaseByteArrayElements(data, bytes, JNI_ABORT);
    return result ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetInput(
    JNIEnv* env, jobject thiz, jint player, jint buttons) {

    MgbaCore* core = getCore();
    core->setInput(player, static_cast<uint32_t>(buttons));
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetCoreOption(
    JNIEnv* env, jobject thiz, jstring key, jstring value) {

    MgbaCore* core = getCore();
    const char* keyStr = env->GetStringUTFChars(key, nullptr);
    const char* valueStr = env->GetStringUTFChars(value, nullptr);

    core->setCoreOption(keyStr, valueStr);

    env->ReleaseStringUTFChars(key, keyStr);
    env->ReleaseStringUTFChars(value, valueStr);
}

JNIEXPORT jstring JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeGetCoreOption(
    JNIEnv* env, jobject thiz, jstring key) {

    MgbaCore* core = getCore();
    const char* keyStr = env->GetStringUTFChars(key, nullptr);
    std::string value = core->getCoreOption(keyStr);
    env->ReleaseStringUTFChars(key, keyStr);

    return env->NewStringUTF(value.c_str());
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeReset(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->reset();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeHardReset(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->hardReset();
}

JNIEXPORT jbyteArray JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeTakeScreenshot(
    JNIEnv* env, jobject thiz) {

    MgbaCore* core = getCore();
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
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetFastForward(
    JNIEnv* env, jobject thiz, jboolean enabled, jfloat speed) {

    MgbaCore* core = getCore();
    core->setFastForward(enabled == JNI_TRUE, speed);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetRewind(
    JNIEnv* env, jobject thiz, jboolean enabled) {

    MgbaCore* core = getCore();
    core->setRewind(enabled == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeRewindStep(
    JNIEnv* env, jobject thiz) {

    MgbaCore* core = getCore();
    core->rewindStep();
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeGetFrame(
    JNIEnv* env, jobject thiz, jobject buffer, jint width, jint height) {

    MgbaCore* core = getCore();
    uint8_t* pixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
    if (pixels) {
        core->getFrame(pixels, width, height);
    }
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetCheats(
    JNIEnv* env, jobject thiz, jobjectArray codes, jobjectArray descriptions, jbooleanArray enabled) {

    MgbaCore* core = getCore();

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
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetMotionData(
    JNIEnv* env, jobject thiz, jfloat x, jfloat y, jfloat z) {

    MgbaCore* core = getCore();
    core->setMotionData(x, y, z);
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeSetRumble(
    JNIEnv* env, jobject thiz, jboolean enabled) {

    MgbaCore* core = getCore();
    core->setRumble(enabled == JNI_TRUE);
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeIsRunning(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    return core->isRunning() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jboolean JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeIsGameLoaded(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    return core->isGameLoaded() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_mochi_emulator_emulation_mgba_MgbaCore_nativeRelease(
    JNIEnv* env, jobject thiz) {
    MgbaCore* core = getCore();
    core->cleanup();
    releaseCore();
}

} // extern "C"