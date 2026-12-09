/*
 * libretro_stubs.c - Stub implementations for libretro functions not available on Android
 * This provides minimal implementations for functions that libretro.cpp expects
 * but are only available when running under a libretro frontend.
 */

#include <stddef.h>
#include <retro_inline.h>
#include <libretro.h>

// Stub for filestream_vfs_init - not needed on Android since we don't use libretro VFS
// The actual implementation is in libretro-common/streams/file_stream.c which requires config.h
void filestream_vfs_init(const struct retro_vfs_interface_info* vfs_info)
{
    (void)vfs_info;
    // No-op on Android - we use Android's AssetManager for file access
}

// Additional stubs that might be needed
#ifdef __LIBRETRO__
// These are provided by the libretro frontend, but we stub them for Android build
retro_video_refresh_t video_cb = NULL;
retro_input_poll_t input_poll_cb = NULL;
retro_input_state_t input_state_cb = NULL;
retro_audio_sample_batch_t audio_batch_cb = NULL;
retro_environment_t environ_cb = NULL;
#endif
