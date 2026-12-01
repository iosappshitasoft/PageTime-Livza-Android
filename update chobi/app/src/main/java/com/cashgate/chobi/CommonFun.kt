package com.cashgate.chobi

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import com.cashgate.chobi.Zego.pkbattle.internal.utils.ZegoUtil
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.chobi.profile.LoginBottomSheet
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.AppWebSocket
import com.cashgate.chobi.model.ColorData
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.google.android.gms.tasks.Task
import com.google.android.material.button.MaterialButton
import com.google.firebase.dynamiclinks.DynamicLink.AndroidParameters
import com.google.firebase.dynamiclinks.DynamicLink.IosParameters
import com.google.firebase.dynamiclinks.DynamicLink.SocialMetaTagParameters
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.ShortDynamicLink
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 06/01/25.
 * cashgate-chobi-android project.
 */
object CommonFun {
    private const val TAG = "CommonFun"

    fun getColorList(): List<ColorData> = listOf(
        ColorData(0, "Classic", "#FFD700", "#FFD700", "#B8860B"),
        ColorData(1, "Rose", "#E6B8A2", "#E6B8A2", "#C2886A"),
        ColorData(2, "Royal", "#D1B2E0", "#D1B2E0", "#A87DC2"),
        ColorData(3, "Emerald", "#D5E8A6", "#D5E8A6", "#8FCB81"),
        ColorData(4, "Sky", "#CFE8FF", "#CFE8FF", "#6FB1FC"),
        ColorData(5, "Ruby", "#F2B8A0", "#F2B8A0", "#E06666"),
        ColorData(6, "Gold", "#D29F2C", "#D29F2C", "#EBD355")
    )

    /**
     * Returns gradient colors [start, end] for text_color.
     * When text_color is null/empty: returns default gradient (#D29F2C, #EBD355).
     * When text_color has value "0"-"5": returns matching color from colorList.
     */
    fun getTextColorGradient(textColor: String?): IntArray {

        Log.e("getTextColorGradient", "getTextColorGradient: $textColor")

        val defaultColors = intArrayOf(Color.WHITE, Color.WHITE)

        if (textColor.isNullOrEmpty()) return defaultColors

        val textColorId = textColor.trim().toIntOrNull() ?: return defaultColors

        val matched = getColorList().find { it.id == textColorId } ?: return defaultColors

        Log.e("getTextColorGradient", "Gradient: ${matched.gradientStart} ${matched.gradientEnd}")

        return try {
            intArrayOf(
                Color.parseColor(matched.gradientStart),
                Color.parseColor(matched.gradientEnd)
            )
        } catch (e: Exception) {
            defaultColors
        }
    }

    fun getColorList(context: Context): List<ColorData> = listOf(
        ColorData(0, context.getString(R.string.classic), "#FFD700", "#FFD700", "#B8860B"),
        ColorData(1, context.getString(R.string.rose), "#E6B8A2", "#E6B8A2", "#C2886A"),
        ColorData(2, context.getString(R.string.royal), "#D1B2E0", "#D1B2E0", "#A87DC2"),
        ColorData(3, context.getString(R.string.emerald), "#D5E8A6", "#D5E8A6", "#8FCB81"),
        ColorData(4, context.getString(R.string.sky), "#CFE8FF", "#CFE8FF", "#6FB1FC"),
        ColorData(5, context.getString(R.string.ruby), "#F2B8A0", "#F2B8A0", "#E06666"),
        ColorData(5, context.getString(R.string.ruby), "#F2B8A0", "#F2B8A0", "#E06666"),
        ColorData(6, context.getString(R.string.gold), "#D29F2C", "#D29F2C", "#EBD355")
    )
    fun showProfileLikeDialog(
        context: Context,
        username: String,
        from: String,
        likes:String,
    ) {
        val customDialog = Dialog(context)
        customDialog.setContentView(R.layout.like_received_pop_dialog)

        // Set dialog dimensions
        customDialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        customDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val likesCount: TextView = customDialog.findViewById(R.id.likesCount)
        val contentTV: TextView = customDialog.findViewById(R.id.contentTV)
        val btnOk: MaterialButton = customDialog.findViewById(R.id.btnOk)

        likesCount.text = context.getString(R.string.s_total_likes,likes)
        contentTV.text = context.getString(R.string.s_received_a_total_of_s_likes_from_all_videos,
           username,likes
        )

        btnOk.setOnClickListener { customDialog.dismiss() }

        customDialog.show()
    }

    fun changesStatusBarColor(activity: Activity, bool: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val window: Window = activity.window
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            var tint = R.color.colorBlack
            if (bool) {
                tint = R.color.surface_color
            }
            window.statusBarColor =
                ContextCompat.getColor(activity, tint) // Set status bar color to 181A20
            // Remove the SYSTEM_UI_FLAG_LIGHT_STATUS_BAR flag to use light icons
            var flags = window.decorView.systemUiVisibility
            flags =
                flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() // Clear the flag for light status bar icons
            window.decorView.systemUiVisibility = flags
        }
    }
    fun setFullScreenActivity(activity: Activity) {

        val window = activity.window
        // Hide the status bar.
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        //
        window.statusBarColor = ContextCompat.getColor(activity, android.R.color.transparent)

    }

    fun showLoginBottomsheet(context:Context,fm:FragmentManager,
                             from:String,onLogin:()->Unit){
        LoginBottomSheet.getInstance(
            context,
            fm,
            from,
            onLoginCompleted = {
                onLogin()
                Log.e("TAG", "showLoginBottomsheet: :::::$from  ${GetSet.isLogged()}" )

            }
        )

        //sep1 newly added
        /*val sheet = LoginBottomSheet.getInstance(
            context,
            fm,
            from,
            onLoginCompleted = {
                onLogin()
                Log.e("TAG", "showLoginBottomsheet: :::::$from  ${GetSet.isLogged()}" )
            }
        )
        sheet.show(fm, "LoginBottomSheet")*/
    }
    fun getRelativeTime(context: Context,dateString: String): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd"/*'T'HH:mm:ss.SSS'Z'"*/, Locale.getDefault())
        dateFormat.timeZone = TimeZone.getTimeZone("UTC")

        val givenDate: Date = dateFormat.parse(dateString) ?: return "Invalid date"
        val currentDate = Calendar.getInstance()

        val givenCalendar = Calendar.getInstance().apply { time = givenDate }
        val todayCalendar = Calendar.getInstance()

        val diffInMillis = todayCalendar.timeInMillis - givenCalendar.timeInMillis
        val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)

        return when {
            diffInDays == 0L -> context.getString(R.string.today)
            diffInDays == 1L -> context.getString(R.string.yesterday)
            diffInDays in 2..6 -> context.getString(R.string.this_week)
            todayCalendar.get(Calendar.MONTH) == givenCalendar.get(Calendar.MONTH) &&
                    todayCalendar.get(Calendar.YEAR) == givenCalendar.get(Calendar.YEAR) -> context.getString(
                R.string.this_month
            )
            todayCalendar.get(Calendar.MONTH) - 1 == givenCalendar.get(Calendar.MONTH) &&
                    todayCalendar.get(Calendar.YEAR) == givenCalendar.get(Calendar.YEAR) -> context.getString(
                R.string.last_month
            )
            else -> {
                val monthsDiff =
                    (todayCalendar.get(Calendar.YEAR) - givenCalendar.get(Calendar.YEAR)) * 12 +
                            (todayCalendar.get(Calendar.MONTH) - givenCalendar.get(Calendar.MONTH))
                context.getString(R.string.months_ago, monthsDiff.toString())
            }
        }
    }

    fun getShareLink(context: Context, shareLinkFor: String, shareContent: String): Task<ShortDynamicLink> {
        val encodedContent = URLEncoder.encode(shareContent, "UTF-8")

        // Ensure APP_SHARE_URL includes scheme
        val baseShare = Constants.APP_SHARE_URL.let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val deepLink = "$baseShare?$shareLinkFor=$encodedContent"

        // Get domain prefix from resources. Best practice: store full prefix including https:// in strings.xml
        var domainPrefix = context.getString(R.string.dynamic_link_filter) // recommended value: "https://xyz.page.link"
        if (!domainPrefix.startsWith("http://") && !domainPrefix.startsWith("https://")) {
            domainPrefix = "https://$domainPrefix"
        }
        // remove trailing slash if any
        if (domainPrefix.endsWith("/")) domainPrefix = domainPrefix.removeSuffix("/")

        Log.d("DynamicLinkDebug", "domainPrefix='$domainPrefix'")
        Log.d("DynamicLinkDebug", "deepLink='$deepLink'")

        val builder = FirebaseDynamicLinks.getInstance().createDynamicLink()
            .setLink(Uri.parse(deepLink))
            .setDomainUriPrefix(domainPrefix)
            .setAndroidParameters(
                AndroidParameters.Builder(BuildConfig.APPLICATION_ID)
                    .build()
            )

        // Optional: add iOS params only if you have valid bundle/app store id
        val iosBundle = context.getString(R.string.ios_bundle_id)
        if (iosBundle.isNotBlank()) {
            builder.setIosParameters(
                IosParameters.Builder(iosBundle)
                    .setAppStoreId(context.getString(R.string.ios_app_store_id))
                    .setCustomScheme(iosBundle) // optional - ensure this is correct for your iOS app
                    .build()
            )
        }

        // Optional social meta — keep or remove while debugging
        builder.setSocialMetaTagParameters(
            SocialMetaTagParameters.Builder()
                .setTitle("CHOBI")
                .setDescription("This link works whether the app is installed or not!")
                .setImageUrl(Uri.parse("https://firebasestorage.googleapis.com/.../Untitled%202.png?..."))
                .build()
        )

        val shortLinkTask = builder.buildShortDynamicLink()

        // Helpful logging for debugging the failure cause
        shortLinkTask
            .addOnSuccessListener { shortDynamicLink ->
                Log.d("DynamicLinkDebug", "Short link created: ${shortDynamicLink.shortLink}")
            }
            .addOnFailureListener { e ->
                Log.e("DynamicLinkDebug", "Failed to create short link", e)
                if (e is com.google.android.gms.common.api.ApiException) {
                    Log.e("DynamicLinkDebug", "ApiException code=${e.statusCode} message=${e.message}")
                } else {
                    Log.e("DynamicLinkDebug", "Exception: ${e?.message}")
                }
            }

        return shortLinkTask
    }

    fun HandleUnauthAccess(context: Activity) {
        GetSet.reset()
        SharedPref.clearAll()
        DBHelper.getInstance(context).clearDB()
        AppWebSocket.getInstance(context).disconnect()
        val logout = Intent(
            context,
            MainActivity::class.java
        )
        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(logout)
        context.finish()
    }

    fun copyP12FileToStorage(context: Context) {
        val p12File = File(context.filesDir.path.plus("/certificate/"), "client.p12")
        Log.e(TAG, "copyP12FileToStorage: :::::::"+p12File.absolutePath )
        if (!p12File.exists()) {
            context.assets.open("client.p12").use { input ->
                FileOutputStream(p12File).use { output ->
                    input.copyTo(output)
                }
            }
        }
    }

    fun copyAssetToStorage(context: Context, assetFileName: String, outputDir: File) {
        ZegoUtil.copyFileFromAssets(
            context,
            assetFileName,
            outputDir.absolutePath
        )
        /*val outFile = File(outputDir, assetFileName)
        Log.e("TAG", "copyAssetToStorage: :::::${outFile.absolutePath}")

        if (outFile.exists()) {
            return true // File already exists
        }

        return try {
            context.assets.open(assetFileName).use { inputStream ->
                FileOutputStream(outFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true // File copied successfully
        } catch (e: IOException) {
            e.printStackTrace()
            false // File copy failed
        }
    */
    }

    fun validateAndFormatUrl(url: String): String {
        val trimmedUrl = url.trim()

        return if (android.util.Patterns.WEB_URL.matcher(trimmedUrl).matches()) {
            if (!trimmedUrl.startsWith("https://", true)) {
                "https://$trimmedUrl".replace("http://", "https://")
            } else {
                trimmedUrl
            }
        } else {
            "" // Return empty or handle invalid URL case
        }
    }

    fun TextView.enableGoldGradient(){
        val width = paint.measureText(text.toString())
        val textShader = LinearGradient(
            0f,0f,
            width,
            textSize,
            intArrayOf(
                -0x2d60d4,
                -0x142cab
            ),null,
            Shader.TileMode.REPEAT
        )
        paint.setShader(textShader)
    }

    fun showToast(context: Context ,   message: String?) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }


}
