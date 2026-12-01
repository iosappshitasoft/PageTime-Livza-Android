#include <jni.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_getApiSha256KeyDev(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF("sha256/saSyFImS3RXDeuUAPyxqNYTnVqd66Ga4/DfFjBjHwkA=");
}
extern "C" JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_getApiSha256KeyLive(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF("sha256/kwkxZS/wJKlcSaUTM2gOcUkvmGrM4DVxOeO9rGA+/74=");
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_getApiKey(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF("your_secure_api_key_here");
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_pusherDevKey(JNIEnv *env, jobject thiz){
    return env->NewStringUTF("86be4e7244832be71661");
}
extern "C"
JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_pusherLiveKey(JNIEnv *env, jobject thiz){
    return env->NewStringUTF("367ee9c0762d11e3a076");
}

extern  "C"
JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_zegoAppId(JNIEnv *env, jobject thiz){
    const char* key = "";
    long value = 993788054;  // Your long value

    // Format the string to include the long value
    char result[9]; // Adjust size if needed
    snprintf(result, sizeof(result), "%s%ld", key, value);

    return env->NewStringUTF(result);
//    return env->NewStringUTF("993788054");
}
extern  "C"
JNIEXPORT jstring JNICALL
Java_com_cashgate_chobi_Security_SecurityUtils_zegoAppSign(JNIEnv *env, jobject thiz){
    return env->NewStringUTF("009da4628a9dda6218d3be6ac3e6b919643a0e7fa05e450cdb5fabe3032bdc93");
}
