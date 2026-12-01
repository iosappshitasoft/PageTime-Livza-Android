package com.cashgate.chobi.chobi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.CameraFragmentNew
import com.cashgate.chobi.Zego.Screenshare.ScreenSharingActivity
import com.cashgate.chobi.Zego.Screenshare.ScreenSharingStartFragment
import com.cashgate.chobi.Zego.StartLiveFragment
import com.cashgate.chobi.Zego.liveaudioroom.AudioRoomFragment
import com.cashgate.chobi.chobi.audioimage.ImageAndAudioMixerActivity
import com.cashgate.chobi.chobi.textpost.TextPostActivity

class CameraLiveChooserActivity :BaseActivity() {

    private lateinit var tabCamera: TextView
    private lateinit var tabLive: TextView
    private lateinit var imgCamera: ImageView
    private lateinit var imgLive: ImageView
    private lateinit var tabAudio: TextView
    private lateinit var imgAudio: ImageView

    private lateinit var tabImage: TextView
    private lateinit var imgImage: ImageView
    private lateinit var tabText: TextView
    private lateinit var imgText: ImageView

    private lateinit var tabscreenshare: TextView
    private lateinit var imgscreenshare: ImageView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera_live_chooser)

        tabCamera = findViewById(R.id.tabCamera)
        tabLive = findViewById(R.id.tabLive)
        imgCamera = findViewById(R.id.imgCamera)
        imgLive = findViewById(R.id.imgLive)
        tabAudio = findViewById(R.id.tabAudio)
        imgAudio = findViewById(R.id.imgAudio)
        tabImage = findViewById(R.id.tabImage)
        imgImage = findViewById(R.id.imgImage)
        tabText = findViewById(R.id.tabText)
        imgText = findViewById(R.id.imgText)
        tabscreenshare = findViewById(R.id.tabscreenshare)
        imgscreenshare = findViewById(R.id.imgscreenshare)

        loadFragment(CameraFragmentNew())
        updateTabUI(0)

        tabCamera.setOnClickListener {
            loadFragment(CameraFragmentNew())
            updateTabUI(0)
            imgCamera.visibility =  View.VISIBLE
            imgLive.visibility = View.INVISIBLE
            imgAudio.visibility = View.INVISIBLE
            imgImage.visibility = View.INVISIBLE
            imgscreenshare.visibility = View.INVISIBLE
        }

        tabImage.setOnClickListener {
            updateTabUI(0)
            imgCamera.visibility =  View.INVISIBLE
            imgLive.visibility = View.INVISIBLE
            imgAudio.visibility = View.INVISIBLE
            imgscreenshare.visibility = View.INVISIBLE
            imgImage.visibility = View.VISIBLE
            val intent = Intent(this, ImageAndAudioMixerActivity::class.java)
            startActivity(intent)
        }

        tabAudio.setOnClickListener {
            loadFragment(AudioRoomFragment())
            updateTabUI(2)
            imgAudio.visibility =  View.VISIBLE
            imgLive.visibility = View.INVISIBLE
            imgCamera.visibility =  View.INVISIBLE
            imgImage.visibility =  View.INVISIBLE
            imgText.visibility = View.INVISIBLE
            imgscreenshare.visibility = View.INVISIBLE
        }

        tabLive.setOnClickListener {
            loadFragment(StartLiveFragment())
            updateTabUI(1)
            imgCamera.visibility =  View.INVISIBLE
            imgLive.visibility = View.VISIBLE
            imgAudio.visibility = View.INVISIBLE
            imgImage.visibility = View.INVISIBLE
            imgText.visibility = View.INVISIBLE
            imgscreenshare.visibility = View.INVISIBLE
        }

        tabText.setOnClickListener {
            updateTabUI(4)
            imgCamera.visibility =  View.INVISIBLE
            imgLive.visibility = View.INVISIBLE
            imgAudio.visibility = View.INVISIBLE
            imgImage.visibility =  View.INVISIBLE
            imgscreenshare.visibility =  View.INVISIBLE
            imgText.visibility = View.VISIBLE
            val intent = Intent(this, TextPostActivity::class.java)
            startActivity(intent)
        }

        tabscreenshare.setOnClickListener {
            loadFragment(ScreenSharingStartFragment())
            updateTabUI(5)
            imgCamera.visibility =  View.INVISIBLE
            imgLive.visibility = View.INVISIBLE
            imgAudio.visibility = View.INVISIBLE
            imgImage.visibility =  View.INVISIBLE
            imgText.visibility = View.INVISIBLE
            imgText.visibility = View.INVISIBLE
            imgscreenshare.visibility = View.VISIBLE
           /* val intent = Intent(this, ScreenSharingActivity::class.java)
            startActivity(intent)
            finish()*/
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
       // TODO("Not yet implemented")
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContainer, fragment)
            .commit()
    }

    private fun updateTabUI(selected: Int) {
        tabCamera.setTextColor(if (selected == 0) Color.WHITE else Color.GRAY)
        tabLive.setTextColor(if (selected == 1) Color.WHITE else Color.GRAY)
        tabAudio.setTextColor(if (selected == 2) Color.WHITE else Color.GRAY)
        tabImage.setTextColor(if (selected == 3) Color.WHITE else Color.GRAY)
        tabText.setTextColor(if (selected == 4) Color.WHITE else Color.GRAY)
        tabscreenshare.setTextColor(if (selected == 5) Color.WHITE else Color.GRAY)
    }
}
