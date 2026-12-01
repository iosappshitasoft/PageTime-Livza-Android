package com.cashgate.chobi.Zego

import android.view.ScaleGestureDetector
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.express.ZEGOVideoView
import com.cashgate.chobi.model.GetSet

class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
    var scaleFactor = 1.0f
    private val MIN_SCALE_FACTOR = 1.0f
    private val MAX_SCALE_FACTOR = 5.0f
    private val SCALE_FACTOR_CHANGE = 0.1f

    override fun onScale(detector: ScaleGestureDetector): Boolean {
        var newScaleFactor: Float = scaleFactor * detector.scaleFactor
        newScaleFactor = Math.max(
            MIN_SCALE_FACTOR,
            Math.min(newScaleFactor, MAX_SCALE_FACTOR)
        )

        if (ZEGOLiveStreamingManager.getInstance()
                .isHost(GetSet.getUserId()) || ZEGOLiveStreamingManager.getInstance().isCoHost(
                GetSet.getUserId()
            )
        ) {
            scaleFactor = newScaleFactor
            ZEGOSDKManager.getInstance().expressService.setCameraZoom(newScaleFactor)
            return true
        }
        return false
    }
}

