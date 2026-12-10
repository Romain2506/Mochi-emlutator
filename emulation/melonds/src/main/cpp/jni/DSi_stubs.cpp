/*
 * Minimal DSi and ARMJIT stub implementations for melonDS Android build
 * Provides empty implementations for functions referenced by core files
 * Header files for excluded DSi peripherals are not available, so we define them here
 */

#include "DSi.h"
#include "ARMJIT.h"
#include "ARMJIT_Memory.h"
#include "types.h"
#include <android/log.h>

#define LOG_TAG "MelonDS_Stubs"
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

// Define DSi peripheral classes that are excluded from build
// These need to match the class definitions in the original headers
namespace DSi {

class I2C {
public:
    static void Init();
    static void DeInit();
    static void Reset();
    static u8 Read(u32 addr);
    static void Write(u32 addr, u8 val);
};

class CamModule {
public:
    static void Init();
    static void DeInit();
    static void Reset();
    static void CaptureFrame(int num, u32* frame, int width, int height, bool yuv);
};

class AES {
public:
    static void Init();
    static void DeInit();
    static void Reset();
    static void Encrypt(u8* out, const u8* in);
    static void Decrypt(u8* out, const u8* in);
};

class DSP {
public:
    static void Init();
    static void DeInit();
    static void Reset();
    static void Run(u32 cycles);
};

class NDMA {
public:
    u32 base;
    u32 id;
    NDMA(u32 base, u32 id);
    ~NDMA();
    void Reset();
    void Start(u32 src, u32 dst, u32 len, u32 cnt);
    bool IsActive();
};

class SDHost {
public:
    u32 slot;
    SDHost(u32 slot);
    ~SDHost();
    void Reset();
    u8 Read(u32 addr);
    void Write(u32 addr, u8 val);
};

class SPI_TSC {
public:
    static void Init();
    static void DeInit();
    static void Reset();
    static void DoSavestate(Savestate* state);
    static u32 DataPos;
    static u8 Read();
    static void Write(u8 cmd, u32 data);
};

} // namespace DSi

// DSi core memory functions (from DSi.cpp - kept in build)
namespace DSi {

// I2C stubs
void I2C::Init() { LOGW("DSi::I2C::Init stub"); }
void I2C::DeInit() { LOGW("DSi::I2C::DeInit stub"); }
void I2C::Reset() { LOGW("DSi::I2C::Reset stub"); }
u8 I2C::Read(u32 addr) { (void)addr; LOGW("DSi::I2C::Read stub"); return 0; }
void I2C::Write(u32 addr, u8 val) { (void)addr; (void)val; LOGW("DSi::I2C::Write stub"); }

// CamModule stubs
void CamModule::Init() { LOGW("DSi::CamModule::Init stub"); }
void CamModule::DeInit() { LOGW("DSi::CamModule::DeInit stub"); }
void CamModule::Reset() { LOGW("DSi::CamModule::Reset stub"); }
void CamModule::CaptureFrame(int num, u32* frame, int width, int height, bool yuv) {
    (void)num; (void)frame; (void)width; (void)height; (void)yuv;
    LOGW("DSi::CamModule::CaptureFrame stub");
}

// AES stubs
void AES::Init() { LOGW("DSi::AES::Init stub"); }
void AES::DeInit() { LOGW("DSi::AES::DeInit stub"); }
void AES::Reset() { LOGW("DSi::AES::Reset stub"); }
void AES::Encrypt(u8* out, const u8* in) { (void)out; (void)in; LOGW("DSi::AES::Encrypt stub"); }
void AES::Decrypt(u8* out, const u8* in) { (void)out; (void)in; LOGW("DSi::AES::Decrypt stub"); }

// DSP stubs
void DSP::Init() { LOGW("DSi::DSP::Init stub"); }
void DSP::DeInit() { LOGW("DSi::DSP::DeInit stub"); }
void DSP::Reset() { LOGW("DSi::DSP::Reset stub"); }
void DSP::Run(u32 cycles) { (void)cycles; LOGW("DSi::DSP::Run stub"); }

// NDMA stubs
NDMA::NDMA(u32 base, u32 id) : base(base), id(id) { LOGW("DSi::NDMA constructor stub"); }
NDMA::~NDMA() { LOGW("DSi::NDMA destructor stub"); }
void NDMA::Reset() { LOGW("DSi::NDMA::Reset stub"); }
void NDMA::Start(u32 src, u32 dst, u32 len, u32 cnt) { (void)src; (void)dst; (void)len; (void)cnt; LOGW("DSi::NDMA::Start stub"); }
bool NDMA::IsActive() { return false; }

// SDHost stubs
SDHost::SDHost(u32 slot) : slot(slot) { LOGW("DSi::SDHost constructor stub"); }
SDHost::~SDHost() { LOGW("DSi::SDHost destructor stub"); }
void SDHost::Reset() { LOGW("DSi::SDHost::Reset stub"); }
u8 SDHost::Read(u32 addr) { (void)addr; LOGW("DSi::SDHost::Read stub"); return 0; }
void SDHost::Write(u32 addr, u8 val) { (void)addr; (void)val; LOGW("DSi::SDHost::Write stub"); }

// SPI_TSC stubs
void SPI_TSC::Init() { LOGW("DSi::SPI_TSC::Init stub"); }
void SPI_TSC::DeInit() { LOGW("DSi::SPI_TSC::DeInit stub"); }
void SPI_TSC::Reset() { LOGW("DSi::SPI_TSC::Reset stub"); }
void SPI_TSC::DoSavestate(Savestate* state) { (void)state; LOGW("DSi::SPI_TSC::DoSavestate stub"); }
u32 SPI_TSC::DataPos = 0;
u8 SPI_TSC::Read() { LOGW("DSi::SPI_TSC::Read stub"); return 0; }
void SPI_TSC::Write(u8 cmd, u32 data) { (void)cmd; (void)data; LOGW("DSi::SPI_TSC::Write stub"); }

} // namespace DSi

// ARMJIT stubs (for JIT_ENABLED=0 builds where these are still referenced)
namespace ARMJIT {

void CheckAndInvalidateWVRAM(int param) { (void)param; LOGW("ARMJIT::CheckAndInvalidateWVRAM stub"); }

template<u32 num, int region>
void CheckAndInvalidate(u32 addr) {
    (void)addr;
    LOGW("ARMJIT::CheckAndInvalidate<%u,%d> stub", num, region);
}

// Explicit template instantiations for the ones referenced
template void CheckAndInvalidate<0u, 1>(u32 addr);

} // namespace ARMJIT

namespace ARMJIT_Memory {

void RemapDTCM(u32 oldBase, u32 newBase) {
    (void)oldBase; (void)newBase;
    LOGW("ARMJIT_Memory::RemapDTCM stub");
}

} // namespace ARMJIT_Memory