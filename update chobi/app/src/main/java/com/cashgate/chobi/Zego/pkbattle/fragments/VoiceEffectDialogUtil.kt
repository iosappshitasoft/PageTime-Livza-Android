package com.cashgate.chobi.Zego.pkbattle.fragments

import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.Adapter.VoiceEffectAdapter
import com.cashgate.chobi.Zego.pkbattle.VoiceEffectItem


import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.constants.ZegoVoiceChangerPreset

object VoiceEffectDialogUtil {

    /**
     * Session-only (in-memory) voice preset state.
     *
     * Requirements:
     * - If user selects an effect and starts live, ending + starting live again should keep the previous effect.
     * - If user selects NONE, switch back to natural voice.
     * - No SharedPreferences; does not persist across app restarts.
     */
    @Volatile
    private var pendingPreset: ZegoVoiceChangerPreset? = null

    @Volatile
    private var lastSelectedPreset: ZegoVoiceChangerPreset = ZegoVoiceChangerPreset.NONE

    @JvmStatic
    fun consumePendingPreset(): ZegoVoiceChangerPreset {
        // If user selected something right before entering the host screen, use that once.
        // Otherwise, keep using the last selected preset for this app session.
        val preset = pendingPreset ?: lastSelectedPreset
        pendingPreset = null
        return preset
    }

    @JvmStatic
    fun showVoiceEffectBottomSheet(context: Context) {
        showVoiceEffectBottomSheet(context, null)
    }

    @JvmStatic
    fun showVoiceEffectBottomSheet(
        context: Context,
        onSelected: ((ZegoVoiceChangerPreset) -> Unit)?
    ) {
        val dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.voice_effect_bottom_sheet, null)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerVoiceEffects)

        dialog.setOnShowListener { d ->
            val bottomSheetDialog = d as BottomSheetDialog
            val bottomSheet =
                bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.setBackgroundColor(Color.TRANSPARENT)
        }

        val voiceEffectList = listOf(
            VoiceEffectItem(
                context.getString(R.string.voice_effect_none),
                ZegoVoiceChangerPreset.NONE,
                R.drawable.none
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_men_to_child),
                ZegoVoiceChangerPreset.MEN_TO_CHILD,
                R.drawable.mentochild
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_men_to_women),
                ZegoVoiceChangerPreset.MEN_TO_WOMEN,
                R.drawable.mentowomen
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_women_to_child),
                ZegoVoiceChangerPreset.WOMEN_TO_CHILD,
                R.drawable.womentochild
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_women_to_men),
                ZegoVoiceChangerPreset.WOMEN_TO_MEN,
                R.drawable.womentomen
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_foreigner),
                ZegoVoiceChangerPreset.FOREIGNER,
                R.drawable.foreigner
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_optimus_prime),
                ZegoVoiceChangerPreset.OPTIMUS_PRIME,
                R.drawable.optimusprime
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_android),
                ZegoVoiceChangerPreset.ANDROID,
                R.drawable.android
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_minions),
                ZegoVoiceChangerPreset.MINIONS,
                R.drawable.group_57
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_sunshine),
                ZegoVoiceChangerPreset.SUNSHINE,
                R.drawable.sunshine
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_ethereal),
                ZegoVoiceChangerPreset.ETHEREAL,
                R.drawable.ethereal
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_magnetic_male),
                ZegoVoiceChangerPreset.MALE_MAGNETIC,
                R.drawable.malemagnetic
            ),
            VoiceEffectItem(
                context.getString(R.string.voice_effect_fresh_female),
                ZegoVoiceChangerPreset.FEMALE_FRESH,
                R.drawable.femalefresh
            )
        )

        val adapter = VoiceEffectAdapter(voiceEffectList) { item ->
            // Remember selection for this app session (no persistence).
            lastSelectedPreset = item.preset
            // Make it available for the next host session launch if needed.
            pendingPreset = item.preset
            ZegoExpressEngine.getEngine().setVoiceChangerPreset(item.preset)
            onSelected?.invoke(item.preset)
            dialog.dismiss()
        }

        recyclerView.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = adapter

        dialog.setContentView(view)
        dialog.show()
    }
}
