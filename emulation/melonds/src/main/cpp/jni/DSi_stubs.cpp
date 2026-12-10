/*
 * Minimal DSi and ARMJIT stub implementations for melonDS Android build
 * Provides empty implementations for functions referenced by core files
 * Header files for excluded DSi peripherals are still available via include path,
 * but their .cpp implementations are excluded from build. We provide stub implementations here.
 */

#include "DSi.h"
#include "DSi_Camera.h"
#include "DSi_NDMA.h"
#include "DSi_NAND.h"
#include "ARMJIT.h"
#include "ARMJIT_Memory.h"
#include "ARM.h"
#include "types.h"
#include <android/log.h>
#include <cstdio>

#define LOG_TAG "MelonDS_Stubs"
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

// Forward declare Savestate for DSi_SDHost and DSi_NDMA method signatures
class Savestate;

// DSi_I2C namespace (from DSi_I2C.h) - all functions are in header, no .cpp to exclude
namespace DSi_I2C {
extern u8 Cnt = 0;
bool Init() { LOGW("DSi_I2C::Init stub"); return true; }
void DeInit() { LOGW("DSi_I2C::DeInit stub"); }
void Reset() { LOGW("DSi_I2C::Reset stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_I2C::DoSavestate stub"); }
void WriteCnt(u8 val) { (void)val; LOGW("DSi_I2C::WriteCnt stub"); }
u8 ReadData() { LOGW("DSi_I2C::ReadData stub"); return 0; }
void WriteData(u8 val) { (void)val; LOGW("DSi_I2C::WriteData stub"); }
}

// DSi_CamModule namespace (from DSi_Camera.h) - Camera class defined in header
namespace DSi_CamModule {
extern Camera* Camera0 = nullptr;
extern Camera* Camera1 = nullptr;

bool Init() { LOGW("DSi_CamModule::Init stub"); return true; }
void DeInit() { LOGW("DSi_CamModule::DeInit stub"); }
void Reset() { LOGW("DSi_CamModule::Reset stub"); }
void Stop() { LOGW("DSi_CamModule::Stop stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_CamModule::DoSavestate stub"); }
void IRQ(u32 param) { (void)param; LOGW("DSi_CamModule::IRQ stub"); }
void TransferScanline(u32 line) { (void)line; LOGW("DSi_CamModule::TransferScanline stub"); }
u8 Read8(u32 addr) { (void)addr; LOGW("DSi_CamModule::Read8 stub"); return 0; }
u16 Read16(u32 addr) { (void)addr; LOGW("DSi_CamModule::Read16 stub"); return 0; }
u32 Read32(u32 addr) { (void)addr; LOGW("DSi_CamModule::Read32 stub"); return 0; }
void Write8(u32 addr, u8 val) { (void)addr; (void)val; LOGW("DSi_CamModule::Write8 stub"); }
void Write16(u32 addr, u16 val) { (void)addr; (void)val; LOGW("DSi_CamModule::Write16 stub"); }
void Write32(u32 addr, u32 val) { (void)addr; (void)val; LOGW("DSi_CamModule::Write32 stub"); }

// Camera class methods (class defined in DSi_Camera.h)
Camera::Camera(u32 num) : Num(num) { LOGW("DSi_CamModule::Camera constructor stub"); }
Camera::~Camera() { LOGW("DSi_CamModule::Camera destructor stub"); }
void Camera::DoSavestate(Savestate* file) { (void)file; LOGW("DSi_CamModule::Camera::DoSavestate stub"); }
void Camera::Reset() { LOGW("DSi_CamModule::Camera::Reset stub"); }
void Camera::Stop() { LOGW("DSi_CamModule::Camera::Stop stub"); }
bool Camera::IsActivated() { LOGW("DSi_CamModule::Camera::IsActivated stub"); return false; }
void Camera::StartTransfer() { LOGW("DSi_CamModule::Camera::StartTransfer stub"); }
bool Camera::TransferDone() { LOGW("DSi_CamModule::Camera::TransferDone stub"); return false; }
int Camera::TransferScanline(u32* buffer, int maxlen) { (void)buffer; (void)maxlen; LOGW("DSi_CamModule::Camera::TransferScanline stub"); return 0; }
void Camera::I2C_Start() { LOGW("DSi_CamModule::Camera::I2C_Start stub"); }
u8 Camera::I2C_Read(bool last) { (void)last; LOGW("DSi_CamModule::Camera::I2C_Read stub"); return 0; }
void Camera::I2C_Write(u8 val, bool last) { (void)val; (void)last; LOGW("DSi_CamModule::Camera::I2C_Write stub"); }
void Camera::InputFrame(u32* data, int width, int height, bool rgb) { (void)data; (void)width; (void)height; (void)rgb; LOGW("DSi_CamModule::Camera::InputFrame stub"); }
} // namespace DSi_CamModule

// DSi_AES namespace (from DSi_AES.h) - all functions in header
namespace DSi_AES {
extern u32 Cnt = 0;
bool Init() { LOGW("DSi_AES::Init stub"); return true; }
void DeInit() { LOGW("DSi_AES::DeInit stub"); }
void Reset() { LOGW("DSi_AES::Reset stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_AES::DoSavestate stub"); }
u32 ReadCnt() { LOGW("DSi_AES::ReadCnt stub"); return 0; }
void WriteCnt(u32 val) { (void)val; LOGW("DSi_AES::WriteCnt stub"); }
void WriteBlkCnt(u32 val) { (void)val; LOGW("DSi_AES::WriteBlkCnt stub"); }
u32 ReadOutputFIFO() { LOGW("DSi_AES::ReadOutputFIFO stub"); return 0; }
void WriteInputFIFO(u32 val) { (void)val; LOGW("DSi_AES::WriteInputFIFO stub"); }
void CheckInputDMA() { LOGW("DSi_AES::CheckInputDMA stub"); }
void CheckOutputDMA() { LOGW("DSi_AES::CheckOutputDMA stub"); }
void Update() { LOGW("DSi_AES::Update stub"); }
void WriteIV(u32 offset, u32 val, u32 mask) { (void)offset; (void)val; (void)mask; LOGW("DSi_AES::WriteIV stub"); }
void WriteMAC(u32 offset, u32 val, u32 mask) { (void)offset; (void)val; (void)mask; LOGW("DSi_AES::WriteMAC stub"); }
void WriteKeyNormal(u32 slot, u32 offset, u32 val, u32 mask) { (void)slot; (void)offset; (void)val; (void)mask; LOGW("DSi_AES::WriteKeyNormal stub"); }
void WriteKeyX(u32 slot, u32 offset, u32 val, u32 mask) { (void)slot; (void)offset; (void)val; (void)mask; LOGW("DSi_AES::WriteKeyX stub"); }
void WriteKeyY(u32 slot, u32 offset, u32 val, u32 mask) { (void)slot; (void)offset; (void)val; (void)mask; LOGW("DSi_AES::WriteKeyY stub"); }
void Swap16(u8* dst, u8* src) { (void)dst; (void)src; LOGW("DSi_AES::Swap16 stub"); }
void DeriveNormalKey(u8* keyX, u8* keyY, u8* normalkey) { (void)keyX; (void)keyY; (void)normalkey; LOGW("DSi_AES::DeriveNormalKey stub"); }
}

// DSi_DSP namespace (from DSi_DSP.h) - all functions in header
namespace DSi_DSP {
extern u16 SNDExCnt = 0;
extern u16 DSP_PDATA = 0;
extern u16 DSP_PADR = 0;
extern u16 DSP_PCFG = 0;
extern u16 DSP_PSTS = 0;
extern u16 DSP_PSEM = 0;
extern u16 DSP_PMASK = 0;
extern u16 DSP_PCLEAR = 0;
extern u16 DSP_SEM = 0;
extern u16 DSP_CMD[3] = {0, 0, 0};
extern u16 DSP_REP[3] = {0, 0, 0};

bool Init() { LOGW("DSi_DSP::Init stub"); return true; }
void DeInit() { LOGW("DSi_DSP::DeInit stub"); }
void Reset() { LOGW("DSi_DSP::Reset stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_DSP::DoSavestate stub"); }
void DSPCatchUpU32(u32 _) { (void)_; LOGW("DSi_DSP::DSPCatchUpU32 stub"); }
bool IsRstReleased() { LOGW("DSi_DSP::IsRstReleased stub"); return false; }
void SetRstLine(bool release) { (void)release; LOGW("DSi_DSP::SetRstLine stub"); }
u8 Read8(u32 addr) { (void)addr; LOGW("DSi_DSP::Read8 stub"); return 0; }
void Write8(u32 addr, u8 val) { (void)addr; (void)val; LOGW("DSi_DSP::Write8 stub"); }
u16 Read16(u32 addr) { (void)addr; LOGW("DSi_DSP::Read16 stub"); return 0; }
void Write16(u32 addr, u16 val) { (void)addr; (void)val; LOGW("DSi_DSP::Write16 stub"); }
u32 Read32(u32 addr) { (void)addr; LOGW("DSi_DSP::Read32 stub"); return 0; }
void Write32(u32 addr, u32 val) { (void)addr; (void)val; LOGW("DSi_DSP::Write32 stub"); }
void WriteSNDExCnt(u16 val) { (void)val; LOGW("DSi_DSP::WriteSNDExCnt stub"); }
void Run(u32 cycles) { (void)cycles; LOGW("DSi_DSP::Run stub"); }
}

// DSi_SPI_TSC namespace (from DSi_SPI_TSC.h) - all functions in header
namespace DSi_SPI_TSC {
extern u32 DataPos = 0;
bool Init() { LOGW("DSi_SPI_TSC::Init stub"); return true; }
void DeInit() { LOGW("DSi_SPI_TSC::DeInit stub"); }
void Reset() { LOGW("DSi_SPI_TSC::Reset stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_SPI_TSC::DoSavestate stub"); }
void SetMode(u8 mode) { (void)mode; LOGW("DSi_SPI_TSC::SetMode stub"); }
void SetTouchCoords(u16 x, u16 y) { (void)x; (void)y; LOGW("DSi_SPI_TSC::SetTouchCoords stub"); }
void MicInputFrame(s16* data, int samples) { (void)data; (void)samples; LOGW("DSi_SPI_TSC::MicInputFrame stub"); }
u8 Read() { LOGW("DSi_SPI_TSC::Read stub"); return 0; }
void Write(u8 val, u32 hold) { (void)val; (void)hold; LOGW("DSi_SPI_TSC::Write stub"); }
}

// DSi_NAND namespace (from DSi_NAND.h) - all functions in namespace, .cpp excluded from build
namespace DSi_NAND {
bool Init(u8* es_keyY) { (void)es_keyY; LOGW("DSi_NAND::Init stub"); return false; }
void DeInit() { LOGW("DSi_NAND::DeInit stub"); }
FILE* GetFile() { LOGW("DSi_NAND::GetFile stub"); return nullptr; }
void GetIDs(u8* emmc_cid, u64& consoleid) { (void)emmc_cid; (void)consoleid; LOGW("DSi_NAND::GetIDs stub"); }
void ReadHardwareInfo(u8* dataS, u8* dataN) { (void)dataS; (void)dataN; LOGW("DSi_NAND::ReadHardwareInfo stub"); }
void ReadUserData(u8* data) { (void)data; LOGW("DSi_NAND::ReadUserData stub"); }
void PatchUserData() { LOGW("DSi_NAND::PatchUserData stub"); }
}

// DSi_SDHost class methods (class defined in DSi_SD.h, .cpp excluded from build)
DSi_SDHost::DSi_SDHost(u32 num) : Num(num) { LOGW("DSi_SDHost constructor stub"); }
DSi_SDHost::~DSi_SDHost() { LOGW("DSi_SDHost destructor stub"); }
void DSi_SDHost::CloseHandles() { LOGW("DSi_SDHost::CloseHandles stub"); }
void DSi_SDHost::Reset() { LOGW("DSi_SDHost::Reset stub"); }
void DSi_SDHost::DoSavestate(Savestate* file) { (void)file; LOGW("DSi_SDHost::DoSavestate stub"); }
void DSi_SDHost::FinishRX(u32 param) { (void)param; LOGW("DSi_SDHost::FinishRX stub"); }
void DSi_SDHost::FinishTX(u32 param) { (void)param; LOGW("DSi_SDHost::FinishTX stub"); }
void DSi_SDHost::SendResponse(u32 val, bool last) { (void)val; (void)last; LOGW("DSi_SDHost::SendResponse stub"); }
u32 DSi_SDHost::DataRX(u8* data, u32 len) { (void)data; (void)len; LOGW("DSi_SDHost::DataRX stub"); return 0; }
u32 DSi_SDHost::DataTX(u8* data, u32 len) { (void)data; (void)len; LOGW("DSi_SDHost::DataTX stub"); return 0; }
u32 DSi_SDHost::GetTransferrableLen(u32 len) { (void)len; LOGW("DSi_SDHost::GetTransferrableLen stub"); return 0; }
void DSi_SDHost::CheckRX() { LOGW("DSi_SDHost::CheckRX stub"); }
void DSi_SDHost::CheckTX() { LOGW("DSi_SDHost::CheckTX stub"); }
void DSi_SDHost::SetCardIRQ() { LOGW("DSi_SDHost::SetCardIRQ stub"); }
u16 DSi_SDHost::Read(u32 addr) { (void)addr; LOGW("DSi_SDHost::Read stub"); return 0; }
void DSi_SDHost::Write(u32 addr, u16 val) { (void)addr; (void)val; LOGW("DSi_SDHost::Write stub"); }
u16 DSi_SDHost::ReadFIFO16() { LOGW("DSi_SDHost::ReadFIFO16 stub"); return 0; }
void DSi_SDHost::WriteFIFO16(u16 val) { (void)val; LOGW("DSi_SDHost::WriteFIFO16 stub"); }
u32 DSi_SDHost::ReadFIFO32() { LOGW("DSi_SDHost::ReadFIFO32 stub"); return 0; }
void DSi_SDHost::WriteFIFO32(u32 val) { (void)val; LOGW("DSi_SDHost::WriteFIFO32 stub"); }
void DSi_SDHost::UpdateFIFO32() { LOGW("DSi_SDHost::UpdateFIFO32 stub"); }
void DSi_SDHost::CheckSwapFIFO() { LOGW("DSi_SDHost::CheckSwapFIFO stub"); }

// DSi_NDMA class methods (class defined in DSi_NDMA.h, .cpp excluded from build)
// Note: IsInMode, IsRunning, StartIfNeeded, StopIfNeeded, StallIfRunning are defined inline in DSi_NDMA.h
DSi_NDMA::DSi_NDMA(u32 cpu, u32 num) : CPU(cpu), Num(num) { LOGW("DSi_NDMA constructor stub"); }
DSi_NDMA::~DSi_NDMA() { LOGW("DSi_NDMA destructor stub"); }
void DSi_NDMA::Reset() { LOGW("DSi_NDMA::Reset stub"); }
void DSi_NDMA::DoSavestate(Savestate* file) { (void)file; LOGW("DSi_NDMA::DoSavestate stub"); }
void DSi_NDMA::WriteCnt(u32 val) { (void)val; LOGW("DSi_NDMA::WriteCnt stub"); }
void DSi_NDMA::Start() { LOGW("DSi_NDMA::Start stub"); }
void DSi_NDMA::Run() { LOGW("DSi_NDMA::Run stub"); }
void DSi_NDMA::Run9() { LOGW("DSi_NDMA::Run9 stub"); }
void DSi_NDMA::Run7() { LOGW("DSi_NDMA::Run7 stub"); }

// ARMJIT stubs (for JIT_ENABLED=0 builds where these are still referenced)
namespace ARMJIT {
void Init() { LOGW("ARMJIT::Init stub"); }
void DeInit() { LOGW("ARMJIT::DeInit stub"); }
void Reset() { LOGW("ARMJIT::Reset stub"); }
void CheckAndInvalidateWVRAM(int param) { (void)param; LOGW("ARMJIT::CheckAndInvalidateWVRAM stub"); }
void CheckAndInvalidateITCM() { LOGW("ARMJIT::CheckAndInvalidateITCM stub"); }
void InvalidateByAddr(u32 addr) { (void)addr; LOGW("ARMJIT::InvalidateByAddr stub"); }
void SetupExecutableRegion(u32 num, u32 blockAddr, u64*& entry, u32& start, u32& size) {
    (void)num; (void)blockAddr; (void)entry; (void)start; (void)size;
    LOGW("ARMJIT::SetupExecutableRegion stub");
}
JitBlockEntry LookUpBlock(u32 num, u64* entries, u32 offset, u32 addr) {
    (void)num; (void)entries; (void)offset; (void)addr;
    LOGW("ARMJIT::LookUpBlock stub");
    return nullptr;
}
bool JitEnableWrite() { LOGW("ARMJIT::JitEnableWrite stub"); return false; }
bool JitEnableExecute() { LOGW("ARMJIT::JitEnableExecute stub"); return false; }
void CompileBlock(ARM* cpu) { (void)cpu; LOGW("ARMJIT::CompileBlock stub"); }
void ResetBlockCache() { LOGW("ARMJIT::ResetBlockCache stub"); }

template<u32 num, int region>
void CheckAndInvalidate(u32 addr) {
    (void)addr;
    LOGW("ARMJIT::CheckAndInvalidate<%u,%d> stub", num, region);
}

// Explicit template instantiations for the ones referenced by DSi.cpp and NDS.cpp
template void CheckAndInvalidate<0u, 1>(u32 addr);
template void CheckAndInvalidate<1u, 4>(u32 addr);
template void CheckAndInvalidate<0u, 15>(u32 addr);
template void CheckAndInvalidate<0u, 16>(u32 addr);
template void CheckAndInvalidate<0u, 17>(u32 addr);
template void CheckAndInvalidate<1u, 15>(u32 addr);
template void CheckAndInvalidate<1u, 16>(u32 addr);
template void CheckAndInvalidate<1u, 17>(u32 addr);
template void CheckAndInvalidate<0u, 7>(u32 addr);
} // namespace ARMJIT

// ARM_Dispatch is an extern "C" function, not in ARMJIT namespace
extern "C" void ARM_Dispatch(ARM* cpu, ARMJIT::JitBlockEntry entry) {
    (void)cpu; (void)entry;
    LOGW("ARM_Dispatch stub");
}

namespace ARMJIT_Memory {
void Init() { LOGW("ARMJIT_Memory::Init stub"); }
void DeInit() { LOGW("ARMJIT_Memory::DeInit stub"); }
void Reset() { LOGW("ARMJIT_Memory::Reset stub"); }
void RemapDTCM(u32 oldBase, u32 newBase) {
    (void)oldBase; (void)newBase;
    LOGW("ARMJIT_Memory::RemapDTCM stub");
}
void RemapSWRAM() { LOGW("ARMJIT_Memory::RemapSWRAM stub"); }
void RemapNWRAM(int num) { (void)num; LOGW("ARMJIT_Memory::RemapNWRAM stub"); }
int ClassifyAddress9(u32 addr) { (void)addr; LOGW("ARMJIT_Memory::ClassifyAddress9 stub"); return 0; }
int ClassifyAddress7(u32 addr) { (void)addr; LOGW("ARMJIT_Memory::ClassifyAddress7 stub"); return 0; }
bool GetMirrorLocation(int region, u32 num, u32 addr, u32& memoryOffset, u32& mirrorStart, u32& mirrorSize) {
    (void)region; (void)num; (void)addr; (void)memoryOffset; (void)mirrorStart; (void)mirrorSize;
    LOGW("ARMJIT_Memory::GetMirrorLocation stub");
    return false;
}
u32 LocaliseAddress(int region, u32 num, u32 addr) { (void)region; (void)num; (void)addr; LOGW("ARMJIT_Memory::LocaliseAddress stub"); return 0; }
bool IsFastmemCompatible(int region) { (void)region; LOGW("ARMJIT_Memory::IsFastmemCompatible stub"); return false; }
void SetCodeProtection(int region, u32 offset, bool protect) { (void)region; (void)offset; (void)protect; LOGW("ARMJIT_Memory::SetCodeProtection stub"); }
void* GetFuncForAddr(ARM* cpu, u32 addr, bool store, int size) {
    (void)cpu; (void)addr; (void)store; (void)size;
    LOGW("ARMJIT_Memory::GetFuncForAddr stub");
    return nullptr;
}
} // namespace ARMJIT_Memory