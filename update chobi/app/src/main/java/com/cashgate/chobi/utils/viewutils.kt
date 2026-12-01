package com.cashgate.chobi.utils

import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions


@BindingAdapter(value = ["setDrawableImage"])
fun ImageView.loadDrawable(drawableRes: Int) {

    this.post {

        val myOptions = RequestOptions().override(this.width, this.height)

        Glide.with(this.context.applicationContext).load(drawableRes).timeout(60000)
            .placeholder(drawableRes).error(drawableRes).diskCacheStrategy(DiskCacheStrategy.NONE)
            .skipMemoryCache(false).apply(myOptions).into(this)

    }

}

@BindingAdapter(value = ["setDrawableImage"])
fun ImageView.loadDrawable(drawableRes: Drawable) {

    this.post {

        val myOptions = RequestOptions().override(this.width, this.height)

        Glide.with(this.context.applicationContext).load(drawableRes).timeout(60000)
            .placeholder(drawableRes).error(drawableRes).diskCacheStrategy(DiskCacheStrategy.NONE)
            .skipMemoryCache(false).apply(myOptions).into(this)

    }

}

fun View.hide() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.show() {
    visibility = View.VISIBLE
}

fun withDelay(delay: Long, block: () -> Unit) {
    Handler(Looper.getMainLooper()).postDelayed(Runnable(block), delay)
}