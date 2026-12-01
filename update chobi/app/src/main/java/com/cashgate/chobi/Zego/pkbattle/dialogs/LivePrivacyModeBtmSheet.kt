package com.cashgate.chobi.Zego.pkbattle.dialogs

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.cashgate.chobi.R
import com.cashgate.chobi.databinding.BtmsheetLiveModeBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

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
 * Created by Karthik Muru on 23/01/25.
 * cashgate-chobi-android project.
 */class LivePrivacyModeBtmSheet(@get:JvmName("getAdapterContext")val context:Context,
     val onBtnClicked:(String)->Unit): BottomSheetDialogFragment() {

         lateinit var bind:BtmsheetLiveModeBinding
    private var type: String? = null  // store type here



    companion object{
             private const val TAG = "LivePrivacyModeBtmSheet"
             lateinit var dialog : LivePrivacyModeBtmSheet
            private const val ARG_TYPE = "arg_type"

             fun getInstance(
                 context: Context,
                 fm:FragmentManager,
                 type: String,
                 onBtnClicked: (String) -> Unit
             ):LivePrivacyModeBtmSheet{
                 dialog = LivePrivacyModeBtmSheet(context, onBtnClicked).apply {
                     arguments = Bundle().apply {
                         putString(ARG_TYPE, type)  // save type in arguments
                     }
                 }
                 if (!dialog.isVisible) {
                     dialog.show(fm, TAG)
                 }
                 return dialog
             }
         }

    override fun onStart() {
        super.onStart()
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmsheetLiveModeBinding.inflate(inflater,container,false)
        type = arguments?.getString(ARG_TYPE)  // retrieve type
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind.apply {
            publicLay.setOnClickListener {
                onBtnClicked(
                    "public"
                )
                dismiss()
            }

            if(type == "Audio"){
                privateLay.visibility = View.GONE
            }else{
                privateLay.visibility = View.VISIBLE
            }
            privateLay.setOnClickListener {
                onBtnClicked(
                    "private"
                )
                dismiss()
            }
        }
    }

}