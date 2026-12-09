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
struct retro_vfs_file_handle;

typedef struct retro_vfs_file_handle* (*retro_vfs_open_t)(const char* path, unsigned mode, unsigned hints);
typedef int64_t (*retro_vfs_read_t)(struct retro_vfs_file_handle* stream, void* s, uint64_t len);
typedef int64_t (*retro_vfs_write_t)(struct retro_vfs_file_handle* stream, const void* s, uint64_t len);
typedef int (*retro_vfs_close_t)(struct retro_vfs_file_handle* stream);
typedef int64_t (*retro_vfs_size_t)(struct retro_vfs_file_handle* stream);
typedef int64_t (*retro_vfs_tell_t)(struct retro_vfs_file_handle* stream);
typedef int (*retro_vfs_seek_t)(struct retro_vfs_file_handle* stream, int64_t offset, int seek_position);
typedef int (*retro_vfs_flush_t)(struct retro_vfs_file_handle* stream);
typedef int (*retro_vfs_remove_t)(const char* path);
typedef int (*retro_vfs_rename_t)(const char* old_path, const char* new_path);
typedef bool (*retro_vfs_eof_t)(struct retro_vfs_file_handle* stream);
typedef const char* (*retro_vfs_get_path_t)(struct retro_vfs_file_handle* stream);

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

// Additional stubs that might be needed
#ifdef __LIBRETRO__
// These are provided by the libretro frontend, but we stub them for Android build
retro_video_refresh_t video_cb = NULL;
retro_input_poll_t input_poll_cb = NULL;
retro_input_state_t input_state_cb = NULL;
retro_audio_sample_batch_t audio_batch_cb = NULL;
retro_environment_t environ_cb = NULL;
#endif
