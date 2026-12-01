
package com.cashgate.chobi

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.RequiresApi
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.makeramen.roundedimageview.RoundedImageView
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import java.net.URL

@RequiresApi(Build.VERSION_CODES.M)
class FramedImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) :  FrameLayout(context, attrs, defStyleAttr) {

    private  val TAG = "FramedImageView"

    private lateinit var profileImageView: RoundedImageView
    private lateinit var frameImageView: SVGAImageView
    private lateinit var frameGifImageView: ImageView
    private lateinit var liveFrameImageView: ImageView
    private var profileImageSize: Int = 0
    private var frameImageSize: Int = 0
    private var liveFrameImageSize: Int = 0
    private var profileImagePadding: Int = 0
    private var liveFrameVisibility: Int = 0
    var profileImage : Drawable


    init {
        initView(context)
        // Load attributes
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.FramedImageView)
        profileImageSize = typedArray.getDimensionPixelSize(R.styleable.FramedImageView_profileImageSize, dpToPx(35))
        frameImageSize = typedArray.getDimensionPixelSize(R.styleable.FramedImageView_frameImageSize, dpToPx(45))
        liveFrameImageSize = typedArray.getDimensionPixelSize(R.styleable.FramedImageView_liveFrameImageSize, dpToPx(40))
        profileImagePadding = typedArray.getDimensionPixelSize(R.styleable.FramedImageView_profileImagePadding, dpToPx(2))
        liveFrameVisibility = typedArray.getDimensionPixelSize(R.styleable.FramedImageView_liveFrameVisibility, View.GONE)
        profileImage = typedArray.getDrawable(R.styleable.FramedImageView_profileImage)!!


        // Initialize profile image view
        profileImageView = RoundedImageView(context)
        val profileLayoutParams = LayoutParams(profileImageSize, profileImageSize)
        profileLayoutParams.gravity = android.view.Gravity.CENTER
        profileImageView.layoutParams = profileLayoutParams
        profileImageView.setImageDrawable(profileImage)
        profileImageView.setPadding(profileImagePadding,profileImagePadding,profileImagePadding,profileImagePadding)
        addView(profileImageView)

        // Initialize frame image view
        frameImageView = SVGAImageView(context)
        val frameLayoutParams = LayoutParams(frameImageSize, frameImageSize)
        frameLayoutParams.gravity = android.view.Gravity.CENTER
        frameImageView.layoutParams = frameLayoutParams
        addView(frameImageView)
        // Initialize frame image view
        frameGifImageView = ImageView(context)
        val frameLayoutParams1 = LayoutParams(frameImageSize, frameImageSize)
        frameLayoutParams1.gravity = android.view.Gravity.CENTER
        frameGifImageView.layoutParams = frameLayoutParams1
        addView(frameGifImageView)
        // Initialize frame image view
        liveFrameImageView = ImageView(context)
        val liveFrameLayoutParams = LayoutParams(liveFrameImageSize, liveFrameImageSize)
        liveFrameLayoutParams.gravity = android.view.Gravity.CENTER
        liveFrameImageView.layoutParams = liveFrameLayoutParams
        addView(liveFrameImageView)

        loadAttributes(context, attrs)
        typedArray.recycle()
    }

    private fun initView(context: Context) {
      /*  // Inflate the layout containing the two ImageViews
        inflate(context, R.layout.profile_image_lay, this)

        // Find and initialize the ImageViews
        profileImageView = findViewById(R.id.img_commenter)
        frameImageView = findViewById(R.id.crown_img)*/

    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun loadAttributes(context: Context, attrs: AttributeSet?) {

        profileImageView.isOval = true
        profileImageView.borderColor = context.getColor(R.color.white)
        profileImageView.borderWidth= 1f
        profileImageView.scaleType = ImageView.ScaleType.CENTER_CROP
        frameImageView.scaleType = ImageView.ScaleType.CENTER_CROP
        frameGifImageView.scaleType = ImageView.ScaleType.CENTER_CROP
        // Load custom attributes if needed
        // For simplicity, this example does not include custom attributes

        // Set visibility based on the attribute value
        visibility = when (liveFrameVisibility) {
            1 -> View.INVISIBLE
            2 -> View.GONE
            else -> View.VISIBLE
        }


    }
    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    fun setProfileImageFromUrl(url: String) {
        Log.e(TAG, "setProfileImageFromUrl: ::::::$url")
        try {
            // Clear any previously loaded image
            Glide.with(context).clear(profileImageView)

            // Reset the placeholder or set a transparent drawable
            profileImageView.setImageDrawable(null)

            if (url.isNullOrEmpty()) {
                setProfileDrawable(R.drawable.app_logo_white)
            } else {
                Glide.with(context)
                    .load(url)
                    .skipMemoryCache(true) // Avoid caching in memory
                    .diskCacheStrategy(DiskCacheStrategy.NONE) // Avoid caching on disk
                    .placeholder(R.drawable.app_logo_white)
                    .error(R.drawable.app_logo_white)
                    .into(profileImageView)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading profile image: ${e.localizedMessage}")
        }
    }


    fun setProfileDrawable(drawable: Int) {
        try {
            Glide.with(context).clear(profileImageView)

            Glide.with(context)
                .load(drawable)
                .placeholder(R.drawable.app_logo_white)
                .error(R.drawable.app_logo_white)
                .into(profileImageView)
        }catch (e:Exception){

        }
    }

    fun isLiveFrameVisible(visible: Boolean){
        liveFrameImageView.visibility = if(visible){
            liveFrameImageView.setImageResource(R.drawable.live_frame)
            View.VISIBLE
        }else View.GONE
    }
    fun isFrameVisible(visible: Boolean){
        frameImageView.visibility = if(visible) View.VISIBLE else View.INVISIBLE
    }

    fun setSVGAFrameImage(drawableResId: String) {
        try {

            val parser = SVGAParser(context)
            parser.decodeFromURL(URL(drawableResId),object: SVGAParser.ParseCompletion{
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    val drawable = SVGADrawable(videoItem)
                    frameImageView.setImageDrawable(drawable)
                    frameImageView.startAnimation()
                }

                override fun onError() {

                }

            })
        }catch (e:Exception){

        }
    }

    fun setFrameImage(drawableResId: String,isGif:Boolean = false) {
        try {
            if (drawableResId.endsWith(".svga")) {
                setSVGAFrameImage(drawableResId)
            }else if (drawableResId.endsWith(".gif")){
                Glide.with(context)
                    .asGif()
                    .load(drawableResId)
                    .centerCrop()
                    .into(frameImageView)
            } else {
                Glide.with(context)
                    .load(drawableResId)
                    .centerCrop()
                    .into(frameImageView)
            }
        }catch (e:Exception){

        }
    }

    fun setFrameResourceId(res: Int) {
//        frameGifImageView.scaleType = ImageView.ScaleType.CENTER_CROP
        frameGifImageView.setImageResource(res)
    }
}