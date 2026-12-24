cmake_minimum_required(VERSION 3.22.1)

project("kubetv_mojo_engine" LANGUAGES C CXX)

# Enable ccache when available (speeds up GitHub Actions NDK builds)
find_program(CCACHE_PROGRAM ccache NO_CACHE)
if(CCACHE_PROGRAM)
    set(CMAKE_C_COMPILER_LAUNCHER "${CCACHE_PROGRAM}")
    set(CMAKE_CXX_COMPILER_LAUNCHER "${CCACHE_PROGRAM}")
    message(STATUS "KubeTV Engine: using ccache at ${CCACHE_PROGRAM}")
endif()

# Point directly to upstream MojoLauncher JNI tree so mojort, mojoawt, mojoexec,
# GLFW, and SDL3 keep identical runtime paths and linker flags without duplication.
set(MOJO_JNI_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../../vendor/mojo/app_mojo/src/main/jni")

if(EXISTS "${MOJO_JNI_DIR}/CMakeLists.txt")
    message(STATUS "KubeTV Engine: attaching MojoLauncher native build from ${MOJO_JNI_DIR}")
    add_subdirectory("${MOJO_JNI_DIR}" "${CMAKE_CURRENT_BINARY_DIR}/mojo_native")
else()
    message(WARNING
        "vendor/mojo is not initialized. Run:\n"
        "  git submodule add -b v3_openjdk https://github.com/MojoLauncher/MojoLauncher vendor/mojo\n"
        "  git submodule update --init --recursive\n"
        "Proceeding without native targets."
    )
endif()
