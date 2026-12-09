/*
 * libretro_stubs.c - Stub implementations for libretro functions not available on Android
 * This provides minimal implementations for functions that libretro.cpp expects
 * but are only available when running under a libretro frontend.
 */

#include <stddef.h>
#include <stdbool.h>
#include <string.h>
#include <retro_inline.h>
#include <libretro.h>

// Stub for filestream_vfs_init - not needed on Android since we don't use libretro VFS
// The actual implementation is in libretro-common/streams/file_stream.c which requires config.h
void filestream_vfs_init(const struct retro_vfs_interface_info* vfs_info)
{
    (void)vfs_info;
    // No-op on Android - we use Android's AssetManager for file access
}

// path_is_valid - simple implementation that checks if path is not empty
bool path_is_valid(const char* path)
{
    return path != NULL && path[0] != '\0';
}

// filestream stubs - return error since we don't use libretro VFS on Android
// These are called by libretro.cpp for loading custom palettes

// Minimal RFILE structure for filestream functions
struct RFILE
{
    struct retro_vfs_file_handle* hfile;
    bool error_flag;
    bool eof_flag;
};

// Stub for filestream_open - returns NULL (error) since we don't use libretro VFS
struct RFILE* filestream_open(const char* path, unsigned mode, unsigned hints)
{
    (void)path;
    (void)mode;
    (void)hints;
    return NULL;
}

// Stub for filestream_read - returns 0 (error) since stream is NULL
ssize_t filestream_read(struct RFILE* stream, void* buffer, size_t len)
{
    (void)stream;
    (void)buffer;
    (void)len;
    return 0;
}

// Stub for filestream_eof - returns true (EOF) since stream is NULL
bool filestream_eof(struct RFILE* stream)
{
    (void)stream;
    return true;
}

// Stub for filestream_getline - returns NULL (error) since stream is NULL
char* filestream_getline(struct RFILE* stream)
{
    (void)stream;
    return NULL;
}

// Stub for filestream_close - no-op
int filestream_close(struct RFILE* stream)
{
    (void)stream;
    return 0;
}

// Stub for filestream_write - returns 0 (error) since stream is NULL
ssize_t filestream_write(struct RFILE* stream, const void* buffer, size_t len)
{
    (void)stream;
    (void)buffer;
    (void)len;
    return 0;
}

// Stub for filestream_flush - no-op
int filestream_flush(struct RFILE* stream)
{
    (void)stream;
    return 0;
}

// Stub for filestream_seek - returns -1 (error)
int filestream_seek(struct RFILE* stream, int64_t offset, int whence)
{
    (void)stream;
    (void)offset;
    (void)whence;
    return -1;
}

// Stub for filestream_tell - returns -1
int64_t filestream_tell(struct RFILE* stream)
{
    (void)stream;
    return -1;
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
