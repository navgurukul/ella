package com.whispercppdemo.whisper

import android.content.res.AssetManager

/**
 * JNI bridge matching the prebuilt libwhisper.so exported symbols.
 * The .so was built for package com.whispercppdemo.whisper.WhisperLib.
 */
object WhisperLib {
    @JvmStatic external fun initContext(modelPath: String): Long
    @JvmStatic external fun initContextFromAsset(assetManager: AssetManager, assetPath: String): Long
    @JvmStatic external fun freeContext(contextPtr: Long)
    @JvmStatic external fun fullTranscribe(contextPtr: Long, numThreads: Int, audioData: FloatArray)
    @JvmStatic external fun getTextSegmentCount(contextPtr: Long): Int
    @JvmStatic external fun getTextSegment(contextPtr: Long, index: Int): String
}
