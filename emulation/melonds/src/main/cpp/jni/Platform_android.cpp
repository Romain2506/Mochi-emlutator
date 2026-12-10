/*
 * Minimal Android Platform implementation for melonDS
 * Provides stub implementations for Platform functions used by the core
 */

#include "Platform.h"
#include "types.h"
#include <android/log.h>
#include <string>
#include <mutex>
#include <thread>
#include <condition_variable>
#include <chrono>
#include <functional>

#define LOG_TAG "MelonDS_Platform"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

namespace Platform {

void Init(int argc, char** argv) {
    (void)argc; (void)argv;
    LOGI("Platform::Init called");
}

void DeInit() {
    LOGI("Platform::DeInit called");
}

void StopEmu() {
    LOGI("Platform::StopEmu called");
}

int InstanceID() {
    return 0;
}

std::string InstanceFileSuffix() {
    return "";
}

int GetConfigInt(ConfigEntry entry) {
    (void)entry;
    return 0;
}

bool GetConfigBool(ConfigEntry entry) {
    (void)entry;
    return false;
}

std::string GetConfigString(ConfigEntry entry) {
    (void)entry;
    return "";
}

bool GetConfigArray(ConfigEntry entry, void* data) {
    (void)entry; (void)data;
    return false;
}

FILE* OpenFile(std::string path, std::string mode, bool mustexist) {
    (void)mustexist;
    LOGW("Platform::OpenFile called: %s, mode: %s", path.c_str(), mode.c_str());
    return fopen(path.c_str(), mode.c_str());
}

FILE* OpenLocalFile(std::string path, std::string mode) {
    LOGW("Platform::OpenLocalFile called: %s, mode: %s", path.c_str(), mode.c_str());
    return fopen(path.c_str(), mode.c_str());
}

FILE* OpenDataFile(std::string path) {
    LOGW("Platform::OpenDataFile called: %s", path.c_str());
    return fopen(path.c_str(), "rb");
}

struct Thread {
    std::function<void()> func;
    std::thread* thread = nullptr;
};

Thread* Thread_Create(std::function<void()> func) {
    Thread* t = new Thread();
    t->func = func;
    t->thread = new std::thread(func);
    return t;
}

void Thread_Free(Thread* thread) {
    if (thread->thread && thread->thread->joinable()) {
        thread->thread->join();
    }
    delete thread->thread;
    delete thread;
}

void Thread_Wait(Thread* thread) {
    if (thread->thread && thread->thread->joinable()) {
        thread->thread->join();
    }
}

struct Semaphore {
    std::mutex mutex;
    std::condition_variable cv;
    int count = 0;
};

Semaphore* Semaphore_Create() {
    return new Semaphore();
}

void Semaphore_Free(Semaphore* sema) {
    delete sema;
}

void Semaphore_Reset(Semaphore* sema) {
    std::lock_guard<std::mutex> lock(sema->mutex);
    sema->count = 0;
}

void Semaphore_Wait(Semaphore* sema) {
    std::unique_lock<std::mutex> lock(sema->mutex);
    sema->cv.wait(lock, [sema] { return sema->count > 0; });
    sema->count--;
}

void Semaphore_Post(Semaphore* sema, int count) {
    std::lock_guard<std::mutex> lock(sema->mutex);
    sema->count += count;
    sema->cv.notify_all();
}

struct Mutex {
    std::mutex mutex;
};

Mutex* Mutex_Create() {
    return new Mutex();
}

void Mutex_Free(Mutex* mutex) {
    delete mutex;
}

void Mutex_Lock(Mutex* mutex) {
    mutex->mutex.lock();
}

void Mutex_Unlock(Mutex* mutex) {
    mutex->mutex.unlock();
}

bool Mutex_TryLock(Mutex* mutex) {
    return mutex->mutex.try_lock();
}

void Sleep(u64 usecs) {
    std::this_thread::sleep_for(std::chrono::microseconds(usecs));
}

void WriteNDSSave(const u8* savedata, u32 savelen, u32 writeoffset, u32 writelen) {
    (void)savedata; (void)savelen; (void)writeoffset; (void)writelen;
    LOGW("Platform::WriteNDSSave called (stub)");
}

void WriteGBASave(const u8* savedata, u32 savelen, u32 writeoffset, u32 writelen) {
    (void)savedata; (void)savelen; (void)writeoffset; (void)writelen;
    LOGW("Platform::WriteGBASave called (stub)");
}

// Local multiplayer stubs
bool MP_Init() { return false; }
void MP_DeInit() {}
void MP_Begin() {}
void MP_End() {}
int MP_SendPacket(u8* data, int len, u64 timestamp) { (void)data; (void)len; (void)timestamp; return 0; }
int MP_RecvPacket(u8* data, u64* timestamp) { (void)data; (void)timestamp; return 0; }
int MP_SendCmd(u8* data, int len, u64 timestamp) { (void)data; (void)len; (void)timestamp; return 0; }
int MP_SendReply(u8* data, int len, u64 timestamp, u16 aid) { (void)data; (void)len; (void)timestamp; (void)aid; return 0; }
int MP_SendAck(u8* data, int len, u64 timestamp) { (void)data; (void)len; (void)timestamp; return 0; }
int MP_RecvHostPacket(u8* data, u64* timestamp) { (void)data; (void)timestamp; return 0; }
u16 MP_RecvReplies(u8* data, u64 timestamp, u16 aidmask) { (void)data; (void)timestamp; (void)aidmask; return 0; }

// LAN stubs
bool LAN_Init() { return false; }
void LAN_DeInit() {}
int LAN_SendPacket(u8* data, int len) { (void)data; (void)len; return 0; }
int LAN_RecvPacket(u8* data) { (void)data; return 0; }

// Camera stubs
void Camera_Start(int num) { (void)num; }
void Camera_Stop(int num) { (void)num; }
void Camera_CaptureFrame(int num, u32* frame, int width, int height, bool yuv) {
    (void)num; (void)frame; (void)width; (void)height; (void)yuv;
}

} // namespace Platform