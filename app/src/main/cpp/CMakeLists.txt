cmake_minimum_required(VERSION 3.22.1)
project("topazclone")

set(ncnn_DIR ${CMAKE_SOURCE_DIR}/ncnn/arm64-v8a/lib/cmake/ncnn)
find_package(ncnn REQUIRED)
find_library(vulkan-lib vulkan)

include_directories(${CMAKE_SOURCE_DIR}/ncnn/arm64-v8a/include/ncnn)

add_library(topazclone SHARED native-lib.cpp)

target_link_libraries(
    topazclone
    ncnn
    ${vulkan-lib}
    android
    log
)
