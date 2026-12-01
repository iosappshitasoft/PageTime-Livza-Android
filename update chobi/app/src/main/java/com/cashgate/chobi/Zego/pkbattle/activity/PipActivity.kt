package com.cashgate.chobi.Zego.pkbattle.activity

import android.R
import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.util.Rational
import android.view.View
import android.view.WindowInsets
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity

abstract class PipActivity : AppCompatActivity() {
    private var shouldAutoEnterPiP = false

    /** Enter Picture-in-Picture mode  */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun enterPipMode(container: View?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val aspectRatio: Rational?
            if (container != null && container.getWidth() > 0 && container.getHeight() > 0) {
                aspectRatio = Rational(container.getWidth(), container.getHeight())
            } else {
                aspectRatio = Rational(15, 21)
            }

            val builder = PictureInPictureParams.Builder().setAspectRatio(aspectRatio)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setExpandedAspectRatio(aspectRatio)
            }

            enterPictureInPictureMode(builder.build())
        } else {
            enterPictureInPictureMode()
        }
    }

    /** Automatically enter PiP when user presses Home/Recents  */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    public override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        shouldAutoEnterPiP = true
        enterPipMode(null) // Enter PiP immediately
    }

    /** Detect coming back from recent apps / background  */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onStart() {
        super.onStart()
        if (shouldAutoEnterPiP && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            enterPipMode(null)
        }
        shouldAutoEnterPiP = false
    }

    /** Handle PiP state changes  */
    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        val rootView = findViewById<View?>(R.id.content)
        if (rootView != null) {
            rootView.requestLayout()
        }
        handleSystemUI(isInPictureInPictureMode)

        // Notify fragments implementing PiPListener
        val fragments = getSupportFragmentManager().getFragments()
        for (fragment in fragments) {
            if (fragment is PiPListener) {
                (fragment as PiPListener).onPiPModeChanged(isInPictureInPictureMode)
            }
        }
    }

    /** Hide or show system UI depending on PiP state  */
    private fun handleSystemUI(isInPiP: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (getWindow().getInsetsController() != null) {
                val types = WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars()
                if (isInPiP) {
                    getWindow().getInsetsController()!!.hide(types)
                } else {
                    getWindow().getInsetsController()!!.show(types)
                }
            }
        } else {
            val rootView = findViewById<View?>(R.id.content)
            if (rootView != null) {
                if (isInPiP) {
                    rootView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
                } else {
                    rootView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE)
                }
            }
        }
    }
}
