package com.cashgate.chobi.Zego

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Screenshare.LiveScreenShareActivity.Companion.inviteApiLink
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.utils.api.ApiClient

import com.cashgate.chobi.databinding.ActivityEndLiveSummaryBinding
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EndLiveSummaryActivity : BaseActivity() {

    private lateinit var binding: ActivityEndLiveSummaryBinding
    private lateinit var apiInterface: ApiInterface

    private var streamname : String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEndLiveSummaryBinding.inflate(layoutInflater)
        apiInterface = ApiClient.getClient(this).create(ApiInterface::class.java)
        streamname = getIntent().getStringExtra("stream_name")!!
        setContentView(binding.root)
        binding.progressLay.visibility = View.VISIBLE
        streamsummaryApi() //Api call
        initclick()
    }

    fun initclick(){
        binding.backBtn.setOnClickListener {
            val intent = Intent(this@EndLiveSummaryActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.bannerCard.setOnClickListener {
            val appPackageName = "com.cashgate.bidnbuy"
            try {
                // Open in Play Store app
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackageName"))
                intent.setPackage("com.android.vending")
                startActivity(intent)
            } catch (e: Exception) {
                // Fallback to browser
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName&hl=en_IN"))
                startActivity(intent)
            }
        }

    }

    private fun streamsummaryApi() {
        val map = HashMap<String, String>()
        map["user_id"] = GetSet.getUserId()
        map["stream_name"] = streamname

        val call: Call<Map<String, Any>> = apiInterface.streamsummaryApi(map)
        call.enqueue(object : Callback<Map<String, Any>> {
            override fun onResponse(call: Call<Map<String, Any>>, response: Response<Map<String, Any>>) {
                binding.progressLay.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {

                    val res = response.body()!!

                    val duration = res["duration_time"] as? String
                    val viewers = res["viewers_count"] as? Double
                    val likes = res["blast_likes_count"] as? Double
                    val gems = res["total_gems"] as? Double

                    val single = res["total_single_duration_hms"] as? String
                    val pk = res["total_pk_duration_hms"] as? String
                    val multi = res["total_multi_duration_hms"] as? String

                    // Apply formatting rules
                    binding.tvDuration.text = "Duration : ${formatTime(duration)}"
                    binding.tvViewers.text = formatNumber(viewers)
                    binding.tvLikes.text = formatNumber(likes)
                    binding.tvGems.text = formatNumber(gems)

                    binding.tvSingleDuration.text = formatTime(single)
                    binding.tvPkDuration.text = formatTime(pk)
                    binding.tvMultiDuration.text = formatTime(multi)
                }
            }

            override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                binding.progressLay.visibility = View.GONE
                Log.e("TAG", "onFailure: $t")
            }
        })
    }

    private fun formatNumber(value: Double?): String {
        return if (value == null || value == 0.0) "-" else value.toInt().toString()
    }

    private fun formatTime(value: String?): String {
        return if (value.isNullOrEmpty() ||
            value == "00:00" ||
            value == "00.00" ||
            value == "0"
        ) "-" else value
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this@EndLiveSummaryActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }
}