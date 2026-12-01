package com.cashgate.chobi

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.LinearLayout.VERTICAL
import android.widget.TextView
import com.cashgate.chobi.Zego.GoldenTextview

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2024 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 26/12/24.
 * cashgate-chobi-android project.
 */class LabeledCountTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val numberTextView: GoldenTextview
    private val labelTextView: GoldenTextview

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER

        // Inflate layout
        LayoutInflater.from(context).inflate(R.layout.labeled_count_textview, this, true)

        // Find views
        numberTextView = findViewById(R.id.tvNumber)
        labelTextView = findViewById(R.id.tvLabel)

        // Load attributes
        context.theme.obtainStyledAttributes(attrs, R.styleable.LabeledCountTextView, 0, 0).apply {
            try {
                val numberText = getString(R.styleable.LabeledCountTextView_numberText) ?: ""
                val labelText = getString(R.styleable.LabeledCountTextView_labelText) ?: ""
                val numberTextColor = getColor(R.styleable.LabeledCountTextView_numberTextColor, Color.WHITE)
                val labelTextColor = getColor(R.styleable.LabeledCountTextView_labelTextColor, Color.LTGRAY)

                numberTextView.textSize = 24F
                labelTextView.textSize = 14F

                // Apply attributes
                setNumber(numberText)
                setLabel(labelText)
                numberTextView.setTextColor(numberTextColor)
                labelTextView.setTextColor(labelTextColor)
            } finally {
                recycle()
            }
        }
    }
    fun setShader(textShader: Shader) {
        numberTextView.paint.shader = textShader
        labelTextView.paint.shader = textShader
    }

    fun getPaint(): Paint {
        return numberTextView.paint
    }

    fun getText(): CharSequence {
        return numberTextView.text
    }

    fun getTextSize(): Float {
        return numberTextView.textSize
    }

    fun setNumber(text: String) {
        numberTextView.text = text
    }

    fun setLabel(text: String) {
        labelTextView.text = text
    }
    fun isGoldenText(text: String, label: String, level: Int, isBold: Boolean) {
        isGoldenText(text, label, level, isBold, null)
    }

    /**
     * When textColorFromProfile is not null, use that solid color only (ignore level 60/40 gradient).
     */
    fun isGoldenText(text: String, label: String, level: Int, isBold: Boolean, textColorFromProfile: Int?) {
        numberTextView.setGradientText(text, level, isBold, textColorFromProfile)
        labelTextView.setGradientText(label, level, false, textColorFromProfile)
    }

    fun getNumberTextValue():String = numberTextView.text.toString()

    fun setNumberTextColor(color: Int) {
        numberTextView.setTextColor(color)
    }

    fun setLabelTextColor(color: Int) {
        labelTextView.setTextColor(color)
    }
}