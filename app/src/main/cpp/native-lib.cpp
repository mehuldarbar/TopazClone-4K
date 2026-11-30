#include <jni.h>
#include <string>
#include "net.h"
#include "gpu.h"

extern "C" JNIEXPORT jstring JNICALL
Java_com_mehul_topazclone_MainActivity_initVulkanGpu(JNIEnv* env, jobject thiz) {
    ncnn::create_gpu_instance();
    int gpu_count = ncnn::get_gpu_count();
    if (gpu_count > 0) {
        const char* gpu_name = ncnn::get_gpu_info(0).device_name();
        return env->NewStringUTF(gpu_name);
    }
    return env->NewStringUTF("CPU Fallback (No Vulkan GPU)");
}
