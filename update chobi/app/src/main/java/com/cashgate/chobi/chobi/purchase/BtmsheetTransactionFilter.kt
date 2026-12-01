package com.cashgate.chobi.chobi.purchase

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.cashgate.chobi.R
import com.cashgate.chobi.databinding.BottomSheetAllTypesHistoryBinding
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
 * Created by Karthik Muru on 30/01/25.
 * cashgate-chobi-android project.
 */class BtmsheetTransactionFilter(@get:JvmName("getAdapterContext")val context:Context,
                                   val onItemClicked:(String)->Unit)
    :BottomSheetDialogFragment() {
        lateinit var bind: BottomSheetAllTypesHistoryBinding
        companion object{
            private const val TAG = "BtmsheetTransactionFilt"
            lateinit var dialog:BtmsheetTransactionFilter

            fun getInstance(
                context: Context,
                fm:FragmentManager,
                onItemClicked: (String) -> Unit
            ):BtmsheetTransactionFilter{
                dialog = BtmsheetTransactionFilter(context,onItemClicked)
                if(dialog.isVisible.not()){
                    dialog.show(fm,TAG)
                }
                return dialog
            }

        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BottomSheetAllTypesHistoryBinding.inflate(inflater)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bind.btnAllTypes.setOnClickListener {
            onItemClicked("all")
            dismiss()
        }
        bind.btnPurchaseOfCoins.setOnClickListener {
            onItemClicked("purchase")
            dismiss()
        }
        bind.btnExchangeOfCoins.setOnClickListener {
            onItemClicked("all")
            dismiss()
        }
        bind.btnWithdrawal.setOnClickListener {
            onItemClicked("gifttomoney")
            dismiss()
        }
        bind.btnGifttocoin.setOnClickListener {
            onItemClicked("coinexchange")
            dismiss()
        }

        bind.imgClose.setOnClickListener {
            dismiss()
        }
    }
}