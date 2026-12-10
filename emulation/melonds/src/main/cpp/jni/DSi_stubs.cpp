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

// Forward declare Savestate for DSi_SDHost and DSi_NDMA
class Savestate;

// DSi_I2C namespace (from DSi_I2C.h)
namespace DSi_I2C {
extern u8 Cnt;
bool Init() { LOGW("DSi_I2C::Init stub"); return true; }
void DeInit() { LOGW("DSi_I2C::DeInit stub"); }
void Reset() { LOGW("DSi_I2C::Reset stub"); }
void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_I2C::DoSavestate stub"); }
void WriteCnt(u8 val) { (void)val; LOGW("DSi_I2C::WriteCnt stub"); }
u8 ReadData() { LOGW("DSi_I2C::ReadData stub"); return 0; }
void WriteData(u8 val) { (void)val; LOGW("DSi_I2C::WriteData stub"); }
}

// DSi_CamModule namespace (from DSi_Camera.h)
namespace DSi_CamModule {
class Camera; // Forward declare
Camera* Camera0 = nullptr;
Camera* Camera1 = nullptr;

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

// Camera class stub
class Camera {
public:
    Camera(u32 num) : Num(num) { LOGW("DSi_CamModule::Camera constructor stub"); }
    ~Camera() { LOGW("DSi_CamModule::Camera destructor stub"); }
    void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_CamModule::Camera::DoSavestate stub"); }
    void Reset() { LOGW("DSi_CamModule::Camera::Reset stub"); }
    void Stop() { LOGW("DSi_CamModule::Camera::Stop stub"); }
    bool IsActivated() { LOGW("DSi_CamModule::Camera::IsActivated stub"); return false; }
    void StartTransfer() { LOGW("DSi_CamModule::Camera::StartTransfer stub"); }
    bool TransferDone() { LOGW("DSi_CamModule::Camera::TransferDone stub"); return false; }
    int TransferScanline(u32* buffer, int maxlen) { (void)buffer; (void)maxlen; LOGW("DSi_CamModule::Camera::TransferScanline stub"); return 0; }
    void I2C_Start() { LOGW("DSi_CamModule::Camera::I2C_Start stub"); }
    u8 I2C_Read(bool last) { (void)last; LOGW("DSi_CamModule::Camera::I2C_Read stub"); return 0; }
    void I2C_Write(u8 val, bool last) { (void)val; (void)last; LOGW("DSi_CamModule::Camera::I2C_Write stub"); }
    void InputFrame(u32* data, int width, int height, bool rgb) { (void)data; (void)width; (void)height; (void)rgb; LOGW("DSi_CamModule::Camera::InputFrame stub"); }
    u32 Num;
private:
    u32 DataPos = 0;
    u32 RegAddr = 0;
    u16 RegData = 0;
    u16 PLLDiv = 0;
    u16 PLLPDiv = 0;
    u16 PLLCnt = 0;
    u16 ClocksCnt = 0;
    u16 StandbyCnt = 0;
    u16 MiscCnt = 0;
    u16 MCUAddr = 0;
    u8 MCURegs[0x8000] = {};
    u8 MCU_Read(u16 addr) { (void)addr; LOGW("DSi_CamModule::Camera::MCU_Read stub"); return 0; }
    void MCU_Write(u16 addr, u8 val) { (void)addr; (void)val; LOGW("DSi_CamModule::Camera::MCU_Write stub"); }
    u16 FrameWidth = 0;
    u16 FrameHeight = 0;
    u16 FrameReadMode = 0;
    u16 FrameFormat = 0;
    int TransferY = 0;
    u32 FrameBuffer[640*480/2] = {};
};
}

// DSi_AES namespace (from DSi_AES.h)
namespace DSi_AES {
extern u32 Cnt;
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

// DSi_DSP namespace (from DSi_DSP.h)
namespace DSi_DSP {
extern u16 SNDExCnt;
extern u16 DSP_PDATA;
extern u16 DSP_PADR;
extern u16 DSP_PCFG;
extern u16 DSP_PSTS;
extern u16 DSP_PSEM;
extern u16 DSP_PMASK;
extern u16 DSP_PCLEAR;
extern u16 DSP_SEM;
extern u16 DSP_CMD[3];
extern u16 DSP_REP[3];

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

// DSi_SPI_TSC namespace (from DSi_SPI_TSC.h)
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

// DSi_SDHost class (from DSi_SD.h)
class DSi_SDHost {
public:
    DSi_SDHost(u32 num) : Num(num) { LOGW("DSi_SDHost constructor stub"); }
    ~DSi_SDHost() { LOGW("DSi_SDHost destructor stub"); }
    void CloseHandles() { LOGW("DSi_SDHost::CloseHandles stub"); }
    void Reset() { LOGW("DSi_SDHost::Reset stub"); }
    void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_SDHost::DoSavestate stub"); }
    static void FinishRX(u32 param) { (void)param; LOGW("DSi_SDHost::FinishRX stub"); }
    static void FinishTX(u32 param) { (void)param; LOGW("DSi_SDHost::FinishTX stub"); }
    void SendResponse(u32 val, bool last) { (void)val; (void)last; LOGW("DSi_SDHost::SendResponse stub"); }
    u32 DataRX(u8* data, u32 len) { (void)data; (void)len; LOGW("DSi_SDHost::DataRX stub"); return 0; }
    u32 DataTX(u8* data, u32 len) { (void)data; (void)len; LOGW("DSi_SDHost::DataTX stub"); return 0; }
    u32 GetTransferrableLen(u32 len) { (void)len; LOGW("DSi_SDHost::GetTransferrableLen stub"); return 0; }
    void CheckRX() { LOGW("DSi_SDHost::CheckRX stub"); }
    void CheckTX() { LOGW("DSi_SDHost::CheckTX stub"); }
    void SetCardIRQ() { LOGW("DSi_SDHost::SetCardIRQ stub"); }
    u16 Read(u32 addr) { (void)addr; LOGW("DSi_SDHost::Read stub"); return 0; }
    void Write(u32 addr, u16 val) { (void)addr; (void)val; LOGW("DSi_SDHost::Write stub"); }
    u16 ReadFIFO16() { LOGW("DSi_SDHost::ReadFIFO16 stub"); return 0; }
    void WriteFIFO16(u16 val) { (void)val; LOGW("DSi_SDHost::WriteFIFO16 stub"); }
    u32 ReadFIFO32() { LOGW("DSi_SDHost::ReadFIFO32 stub"); return 0; }
    void WriteFIFO32(u32 val) { (void)val; LOGW("DSi_SDHost::WriteFIFO32 stub"); }
    void UpdateFIFO32() { LOGW("DSi_SDHost::UpdateFIFO32 stub"); }
    void CheckSwapFIFO() { LOGW("DSi_SDHost::CheckSwapFIFO stub"); }
private:
    u32 Num;
    u16 PortSelect = 0;
    u16 SoftReset = 0;
    u16 SDClock = 0;
    u16 SDOption = 0;
    u32 IRQStatus = 0;
    u32 IRQMask = 0;
    u16 CardIRQStatus = 0;
    u16 CardIRQMask = 0;
    u16 CardIRQCtl = 0;
    u16 DataCtl = 0;
    u16 Data32IRQ = 0;
    u32 DataMode = 0;
    u16 BlockCount16 = 0, BlockCount32 = 0, BlockCountInternal = 0;
    u16 BlockLen16 = 0, BlockLen32 = 0;
    u16 StopAction = 0;
    u16 Command = 0;
    u32 Param = 0;
    u16 ResponseBuffer[8] = {};
    void* Ports[2] = {nullptr, nullptr};
    u32 CurFIFO = 0;
};

// DSi_NDMA class (from DSi_NDMA.h)
class DSi_NDMA {
public:
    DSi_NDMA(u32 cpu, u32 num) : CPU(cpu), Num(num) { LOGW("DSi_NDMA constructor stub"); }
    ~DSi_NDMA() { LOGW("DSi_NDMA destructor stub"); }
    void Reset() { LOGW("DSi_NDMA::Reset stub"); }
    void DoSavestate(Savestate* file) { (void)file; LOGW("DSi_NDMA::DoSavestate stub"); }
    void WriteCnt(u32 val) { (void)val; LOGW("DSi_NDMA::WriteCnt stub"); }
    void Start() { LOGW("DSi_NDMA::Start stub"); }
    void Run() { LOGW("DSi_NDMA::Run stub"); }
    void Run9() { LOGW("DSi_NDMA::Run9 stub"); }
    void Run7() { LOGW("DSi_NDMA::Run7 stub"); }
    bool IsInMode(u32 mode) { (void)mode; LOGW("DSi_NDMA::IsInMode stub"); return false; }
    bool IsRunning() { LOGW("DSi_NDMA::IsRunning stub"); return false; }
    void StartIfNeeded(u32 mode) { (void)mode; LOGW("DSi_NDMA::StartIfNeeded stub"); }
    void StopIfNeeded(u32 mode) { (void)mode; LOGW("DSi_NDMA::StopIfNeeded stub"); }
    void StallIfRunning() { LOGW("DSi_NDMA::StallIfRunning stub"); }
    u32 SrcAddr = 0;
    u32 DstAddr = 0;
    u32 TotalLength = 0;
    u32 BlockLength = 0;
    u32 SubblockTimer = 0;
    u32 FillData = 0;
    u32 Cnt = 0;
private:
    u32 CPU, Num;
    u32 StartMode = 0;
    u32 CurSrcAddr = 0;
    u32 CurDstAddr = 0;
    u32 SubblockLength = 0;
    u32 RemCount = 0;
    u32 IterCount = 0;
    u32 TotalRemCount = 0;
    u32 SrcAddrInc = 0;
    u32 DstAddrInc = 0;
    u32 Running = 0;
    bool InProgress = false;
    bool Executing = false;
    bool Stall = false;
    bool IsGXFIFODMA = false;
};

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