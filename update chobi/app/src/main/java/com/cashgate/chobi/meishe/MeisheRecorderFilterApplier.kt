package com.cashgate.chobi.meishe

import android.content.Context
import android.util.Log
import com.daasuu.gpuv.egl.filter.GlFilter
import com.cashgate.chobi.chobi.Video.FilterType
import java.util.concurrent.Executors

object MeisheRecorderFilterApplier {
    private const val TAG = "MeisheRecorderFilter"

    private val exec = Executors.newSingleThreadExecutor { r ->
        Thread(r, "MeisheRecorderFilter").apply { priority = Thread.NORM_PRIORITY - 1 }
    }

    interface Callback {
        fun onReady(filter: GlFilter)
    }

    fun applyAsync(context: Context, filterValue: String?, callback: Callback) {
        val appCtx = context.applicationContext
        exec.execute {
            val out: GlFilter = try {
                // CameraFragmentNew is a GPUCameraRecorder pipeline. Apply filters that are meant for
                // this recorder (FilterType.gpuVideoView) so the preview/record surface matches.
                val pos = parseRecorderFilterPos(filterValue)
                FilterType.gpuVideoView(pos, appCtx)
            } catch (t: Throwable) {
                Log.w(TAG, "applyAsync failed: ${t.message}")
                GlFilter()
            }
            callback.onReady(out)
        }
    }

    private fun parseRecorderFilterPos(value: String?): Int {
        if (value.isNullOrBlank()) return 0
        // Accept both the new "rec:<pos>" format and any unknown value as "Normal".
        if (value.startsWith("rec:", ignoreCase = true)) {
            return value.removePrefix("rec:").trim().toIntOrNull() ?: 0
        }
        return 0
    }
}

