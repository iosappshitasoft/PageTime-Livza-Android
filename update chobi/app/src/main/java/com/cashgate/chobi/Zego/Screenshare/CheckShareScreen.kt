package com.cashgate.chobi.Zego.Screenshare

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.cashgate.chobi.databinding.ActivityCheckShareScreenBinding
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.callback.IZegoEventHandler
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.constants.ZegoScreenCaptureExceptionType
import im.zego.zegoexpress.constants.ZegoViewMode
import im.zego.zegoexpress.entity.ZegoCanvas
import im.zego.zegoexpress.entity.ZegoEngineProfile
import im.zego.zegoexpress.entity.ZegoPlayerConfig
import im.zego.zegoexpress.entity.ZegoUser

class CheckShareScreen : AppCompatActivity() {

    private lateinit var binding: ActivityCheckShareScreenBinding

    // Zego
    private var appID: Long = 0
    private lateinit var userID: String
    private lateinit var appSign: String

    private var roomID: String = "0033"
    private var playStreamID: String = "0033"   // ✅ MUST MATCH
    private var micStreamID: String = "0033_call" // must match host mic stream rule

    private lateinit var engine: ZegoExpressEngine
    private lateinit var playCanvas: ZegoCanvas

    private var isPlay = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCheckShareScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestPermission()
        getAppIDAndUserIDAndAppSign()
        initEngineAndUser()
        setupCanvas()
        setEngineEventHandler()
        startPreviewDirectly()   // ✅ AUTO START
    }

    // ✅ Permission
    private fun requestPermission() {
        val permissions = arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, permissions[0]) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, permissions[1]) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(permissions, 101)
            }
        }
    }

    // ✅ Get credentials
    private fun getAppIDAndUserIDAndAppSign() {
        appID = KeyCenter.getInstance().appID
        userID = UserIDHelper.getInstance().userID
        appSign = KeyCenter.getInstance().appSign
    }

    // ✅ Init engine
    private fun initEngineAndUser() {
        val profile = ZegoEngineProfile().apply {
            appID = this@CheckShareScreen.appID
            appSign = this@CheckShareScreen.appSign
            scenario = ZegoScenario.BROADCAST
            application = application
        }

        engine = ZegoExpressEngine.createEngine(profile, null)
    }

    // ✅ Setup canvas
    private fun setupCanvas() {
        playCanvas = ZegoCanvas(binding.textureView).apply {
            viewMode = ZegoViewMode.ASPECT_FILL
            backgroundColor = Color.BLACK
        }
    }

    // ✅ EXACT SAME FLOW AS Playing BUTTON
    private fun startPreviewDirectly() {

        val user = ZegoUser(userID)

        // 1. Login room
        engine.loginRoom(roomID, user)

        // 2. Start playing immediately (IMPORTANT)
        val config = ZegoPlayerConfig()

        // Route audio to speaker to avoid silent playback on some devices.
        engine.setAudioRouteToSpeaker(true)

        engine.startPlayingStream(
            playStreamID,
            playCanvas,
            config
        )

        // 3. Enable audio/video for screen share stream
        engine.mutePlayStreamVideo(playStreamID, false)
        engine.mutePlayStreamAudio(playStreamID, false)
        AppLogger.getInstance().callApi("Audio On")

        // 4. Play host microphone stream (audio-only)
        micStreamID = playStreamID + "_call"
        engine.startPlayingStream(micStreamID)
        engine.mutePlayStreamAudio(micStreamID, false)

        isPlay = true

        Log.d("ZEGO", "Preview started → room=$roomID stream=$playStreamID")
    }

    fun setEngineEventHandler() {
        engine.setEventHandler(object : IZegoEventHandler() {

            override fun onScreenCaptureExceptionOccurred(exceptionType: ZegoScreenCaptureExceptionType) {
                super.onScreenCaptureExceptionOccurred(exceptionType)
                AppLogger.getInstance().receiveCallback(
                    "screen capture exception occurred: %s",
                    exceptionType
                )
            }

            override fun onScreenCaptureStart() {
                super.onScreenCaptureStart()
                AppLogger.getInstance().receiveCallback("screen capture start")
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()

        if (isPlay) {
            engine.stopPlayingStream(playStreamID)
            engine.stopPlayingStream(micStreamID)
        }

        engine.logoutRoom(roomID)
        ZegoExpressEngine.destroyEngine(null)
    }
}