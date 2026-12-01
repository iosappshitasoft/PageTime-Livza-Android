package com.cashgate.chobi.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.TargetApi
import android.content.Context
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import com.cashgate.chobi.R
import com.cashgate.chobi.helper.LocaleManager


class CustomGameView : LinearLayout {

    private lateinit var imageView: ImageView
    private lateinit var icon: ImageView
    private var listener: (() -> Unit)? = null
    private var prevX = 0f
    private var prevY = 0f
    private var isMove = false
    private var displayMetrics = resources.displayMetrics

    @JvmOverloads
    constructor(context: Context?, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init()
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        init()
    }

    private fun init() {
        inflate(context, R.layout.custom_game_view, this)

        imageView = findViewById<View>(R.id.game_image) as ImageView
        icon = findViewById<View>(R.id.icon_image) as ImageView

        imageView.visibility = GONE
        icon.visibility = VISIBLE

        imageView.alpha = 0f
        icon.alpha = 0f

        imageView.background =
            resources.getDrawable(R.drawable.rounded_square_black_alpha, context.theme)
        icon.background =
            resources.getDrawable(R.drawable.rounded_square_black_alpha, context.theme)
        icon.setImageResource(R.drawable.custom_animation_arrow_to_close)

        //Animate views with a nice fadeIn effect before drawing
        viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                viewTreeObserver.removeOnPreDrawListener(this)
                ViewCompat.animate(imageView).alpha(1f)
                    .setDuration(1000)
                ViewCompat.animate(icon).alpha(1f).setStartDelay(120)
                    .setDuration(1000)
                return false
            }
        })

        imageView.setOnClickListener {
            listener?.invoke()
        }
        icon.setOnClickListener {
            ToggleView()
            requestFocus()
        }
    }

    private fun ToggleView() = if (imageView.visibility == GONE) {
        imageView.animate()
            .translationX(0f)
            .alpha(1.0f)
            .setDuration(100)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    imageView.visibility = VISIBLE
                }
            })
        icon.setImageResource(R.drawable.custom_animation_arrow_to_close)
        val arrowToCloseAnim = icon.drawable as AnimatedVectorDrawable
        arrowToCloseAnim.start()
    } else {
        imageView.animate()
            .translationX(-(imageView.width.toFloat()))
            .alpha(0.0f)
            .setDuration(100)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    super.onAnimationEnd(animation)
                    imageView.visibility = GONE
                }
            })
        icon.setImageResource(R.drawable.custom_animation_close_to_arrow)
        val closeToArrowAnim = icon.drawable as AnimatedVectorDrawable
        closeToArrowAnim.start()
    }

    fun setCallBack(listener: () -> Unit) {
        this.listener = listener
    }

    override fun onInterceptTouchEvent(event: MotionEvent?): Boolean {
        super.onInterceptTouchEvent(event)
        when (event?.getAction()) {
            MotionEvent.ACTION_DOWN -> {
                prevX = event.getX()
                prevY = event.getY()
            }

            MotionEvent.ACTION_MOVE -> {
                val xMove = event.getX()
                val yMove = event.getY()

                if (event.rawY.toInt() - 100 > 0 &&
                    event.rawY.toInt() + 100 < displayMetrics.heightPixels
                ) {
                    val distX: Float = xMove - prevX
                    val distY: Float = yMove - prevY

                    this.setX(this.getX() + distX)
                    this.setY(this.getY() + distY)
                }

                if (prevY != yMove) {
                    isMove = true
                }
            }

            MotionEvent.ACTION_UP -> {
                if (LocaleManager.isRTL()) {
                    val newX: Float = (displayMetrics.widthPixels - this.width - 10).toFloat()
                    this.setX(newX)
                } else {
                    this.setX(0f)
                }

                if (isMove) {
                    isMove = false
                    return true
                }
            }
        }
        return false
    }
}