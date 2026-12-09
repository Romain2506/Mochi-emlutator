/*
 * libretro_stubs.c - Stub implementations for libretro functions not available on Android
 * This provides minimal implementations for functions that libretro.cpp expects
 * but are only available when running under a libretro frontend.
 */

#include <stddef.h>
#include <string.h>
#include <retro_inline.h>
#include <libretro.h>
#include <file/file_path.h>

// Stub for filestream_vfs_init - not needed on Android since we don't use libretro VFS
void filestream_vfs_init(const struct retro_vfs_interface_info* vfs_info)
{
    (void)vfs_info;
    // No-op on Android - we use Android's AssetManager for file access
}

// Stubs for libretro-common file path functions - simplified implementations
// These are used by libretro.cpp for path manipulation but we provide minimal versions
size_t fill_pathname_join(char *out_path, const char *dir, const char *path, size_t size)
{
    if (!out_path || !dir || !path || size == 0)
        return 0;

    size_t dir_len = strlen(dir);
    size_t path_len = strlen(path);

    if (dir_len + 1 + path_len + 1 > size)
        return dir_len + 1 + path_len;

    memcpy(out_path, dir, dir_len);
    out_path[dir_len] = '/';
    memcpy(out_path + dir_len + 1, path, path_len + 1);
    return dir_len + 1 + path_len;
}

size_t fill_pathname_join_special_ext(char *out_path, const char *dir, const char *path, const char *ext, size_t size)
{
    (void)ext;
    return fill_pathname_join(out_path, dir, path, size);
}

size_t fill_pathname_join_concat_noext(char *out_path, const char *dir, const char *path, const char *ext, size_t size)
{
    (void)ext;
    return fill_pathname_join(out_path, dir, path, size);
}

size_t fill_pathname_join_concat(char *out_path, const char *dir, const char *path, const char *ext, size_t size)
{
    (void)ext;
    return fill_pathname_join(out_path, dir, path, size);
}

void fill_pathname_join_noext(char *out_path, const char *dir, const char *path, size_t size)
{
    (void)fill_pathname_join(out_path, dir, path, size);
}

size_t fill_pathname_join_delim(char *out_path, const char *dir, const char *path, char delim, size_t size)
{
    if (!out_path || !dir || !path || size == 0)
        return 0;

    size_t dir_len = strlen(dir);
    size_t path_len = strlen(path);

    if (dir_len + 1 + path_len + 1 > size)
        return dir_len + 1 + path_len;

    memcpy(out_path, dir, dir_len);
    out_path[dir_len] = delim;
    memcpy(out_path + dir_len + 1, path, path_len + 1);
    return dir_len + 1 + path_len;
}

size_t fill_pathname_join_delim_concat(char *out_path, const char *dir, const char *path, const char *ext, char delim, size_t size)
{
    (void)ext;
    return fill_pathname_join_delim(out_path, dir, path, delim, size);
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
