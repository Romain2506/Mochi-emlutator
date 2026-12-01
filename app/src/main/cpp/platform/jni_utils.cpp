/**
 * JNI Utility Functions for Mochi Emulator
 */

#include <jni.h>
#include <android/log.h>
#include <string>
#include <vector>

#define LOG_TAG "MochiJNIUtils"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace mochi {
namespace jni {

// Convert jstring to std::string
std::string jstringToString(JNIEnv* env, jstring jstr) {
    if (!jstr) return "";
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    std::string result(chars);
    env->ReleaseStringUTFChars(jstr, chars);
    return result;
}

// Convert std::string to jstring
jstring stringToJstring(JNIEnv* env, const std::string& str) {
    return env->NewStringUTF(str.c_str());
}

// Convert jbyteArray to std::vector<uint8_t>
std::vector<uint8_t> jbyteArrayToVector(JNIEnv* env, jbyteArray array) {
    if (!array) return {};
    jsize size = env->GetArrayLength(array);
    jbyte* bytes = env->GetByteArrayElements(array, nullptr);
    std::vector<uint8_t> result(bytes, bytes + size);
    env->ReleaseByteArrayElements(array, bytes, JNI_ABORT);
    return result;
}

// Convert std::vector<uint8_t> to jbyteArray
jbyteArray vectorToJbyteArray(JNIEnv* env, const std::vector<uint8_t>& vec) {
    if (vec.empty()) return nullptr;
    jbyteArray result = env->NewByteArray(vec.size());
    env->SetByteArrayRegion(result, 0, vec.size(), reinterpret_cast<const jbyte*>(vec.data()));
    return result;
}

// Convert jobjectArray of strings to std::vector<std::string>
std::vector<std::string> jobjectArrayToStringVector(JNIEnv* env, jobjectArray array) {
    std::vector<std::string> result;
    if (!array) return result;

    jsize length = env->GetArrayLength(array);
    result.reserve(length);

    for (jsize i = 0; i < length; i++) {
        jstring str = static_cast<jstring>(env->GetObjectArrayElement(array, i));
        if (str) {
            result.push_back(jstringToString(env, str));
            env->DeleteLocalRef(str);
        } else {
            result.emplace_back();
        }
    }
    return result;
}

// Convert std::vector<std::string> to jobjectArray
jobjectArray stringVectorToJobjectArray(JNIEnv* env, const std::vector<std::string>& vec) {
    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray result = env->NewObjectArray(vec.size(), stringClass, nullptr);

    for (size_t i = 0; i < vec.size(); i++) {
        jstring str = env->NewStringUTF(vec[i].c_str());
        env->SetObjectArrayElement(result, i, str);
        env->DeleteLocalRef(str);
    }

    env->DeleteLocalRef(stringClass);
    return result;
}

// Get direct buffer address
void* getDirectBufferAddress(JNIEnv* env, jobject buffer) {
    if (!buffer) return nullptr;
    return env->GetDirectBufferAddress(buffer);
}

// Get direct buffer capacity
jlong getDirectBufferCapacity(JNIEnv* env, jobject buffer) {
    if (!buffer) return 0;
    return env->GetDirectBufferCapacity(buffer);
}

// Throw Java exception
void throwJavaException(JNIEnv* env, const char* className, const char* message) {
    jclass clazz = env->FindClass(className);
    if (clazz) {
        env->ThrowNew(clazz, message);
        env->DeleteLocalRef(clazz);
    }
}

// Throw RuntimeException
void throwRuntimeException(JNIEnv* env, const char* message) {
    throwJavaException(env, "java/lang/RuntimeException", message);
}

// Throw IllegalArgumentException
void throwIllegalArgumentException(JNIEnv* env, const char* message) {
    throwJavaException(env, "java/lang/IllegalArgumentException", message);
}

// Throw IllegalStateException
void throwIllegalStateException(JNIEnv* env, const char* message) {
    throwJavaException(env, "java/lang/IllegalStateException", message);
}

// Throw IOException
void throwIOException(JNIEnv* env, const char* message) {
    throwJavaException(env, "java/io/IOException", message);
}

// Check and clear exception
bool checkAndClearException(JNIEnv* env) {
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return true;
    }
    return false;
}

// Get field ID with caching
static jfieldID getFieldIDCached(JNIEnv* env, jclass clazz, const char* name, const char* sig) {
    static std::mutex mutex;
    static std::unordered_map<std::string, jfieldID> cache;

    std::string key = std::string(name) + sig;

    std::lock_guard<std::mutex> lock(mutex);
    auto it = cache.find(key);
    if (it != cache.end()) {
        return it->second;
    }

    jfieldID fieldId = env->GetFieldID(clazz, name, sig);
    if (fieldId) {
        cache[key] = fieldId;
    }
    return fieldId;
}

// Get method ID with caching
static jmethodID getMethodIDCached(JNIEnv* env, jclass clazz, const char* name, const char* sig) {
    static std::mutex mutex;
    static std::unordered_map<std::string, jmethodID> cache;

    std::string key = std::string(name) + sig;

    std::lock_guard<std::mutex> lock(mutex);
    auto it = cache.find(key);
    if (it != cache.end()) {
        return it->second;
    }

    jmethodID methodId = env->GetMethodID(clazz, name, sig);
    if (methodId) {
        cache[key] = methodId;
    }
    return methodId;
}

// Get static field ID with caching
static jfieldID getStaticFieldIDCached(JNIEnv* env, jclass clazz, const char* name, const char* sig) {
    static std::mutex mutex;
    static std::unordered_map<std::string, jfieldID> cache;

    std::string key = std::string(name) + sig;

    std::lock_guard<std::mutex> lock(mutex);
    auto it = cache.find(key);
    if (it != cache.end()) {
        return it->second;
    }

    jfieldID fieldId = env->GetStaticFieldID(clazz, name, sig);
    if (fieldId) {
        cache[key] = fieldId;
    }
    return fieldId;
}

// Get static method ID with caching
static jmethodID getStaticMethodIDCached(JNIEnv* env, jclass clazz, const char* name, const char* sig) {
    static std::mutex mutex;
    static std::unordered_map<std::string, jmethodID> cache;

    std::string key = std::string(name) + sig;

    std::lock_guard<std::mutex> lock(mutex);
    auto it = cache.find(key);
    if (it != cache.end()) {
        return it->second;
    }

    jmethodID methodId = env->GetStaticMethodID(clazz, name, sig);
    if (methodId) {
        cache[key] = methodId;
    }
    return methodId;
}

} // namespace jni
} // namespace mochi