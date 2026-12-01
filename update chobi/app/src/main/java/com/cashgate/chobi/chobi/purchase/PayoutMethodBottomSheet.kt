package com.cashgate.chobi.chobi.purchase

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.graphics.Color
import android.view.WindowManager
import android.widget.FrameLayout
import com.cashgate.chobi.R
import com.cashgate.chobi.databinding.LayoutBottomSheetPayoutMethodBinding
import com.cashgate.chobi.chobi.purchase.AddPayoutMethodActivity.PayoutType
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PayoutMethodBottomSheet : BottomSheetDialogFragment() {

    interface PayoutBottomSheetListener {
        fun onPayoutSubmitted(
            type: PayoutType,
            paypalId: String?,
            binance: String?,
            accountName: String?,
            ibanNumber: String?,
            bankName: String?,
            bankAddress: String?
        )

        fun onPayPalRequested(setEmail: (String) -> Unit)
    }

    private var listener: PayoutBottomSheetListener? = null
    private var _binding: LayoutBottomSheetPayoutMethodBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomHashTagDialogNew)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LayoutBottomSheetPayoutMethodBinding.inflate(inflater, container, false)
        return binding.root as View
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        val type = PayoutType.valueOf(args.getString(ARG_TYPE) ?: PayoutType.PAYPAL.name)
        val paypal = args.getString(ARG_PAYPAL)
        val binance = args.getString(ARG_BINANCE)
        val account = args.getString(ARG_ACCOUNT)
        val iban = args.getString(ARG_IBAN)
        val bankName = args.getString(ARG_BANK)
        val bankAddress = args.getString(ARG_BANK_ADDR)

        when (type) {
            PayoutType.PAYPAL -> {
                binding.tvTitle.text = getString(R.string.pay_pal)
                binding.inputTwoGroup.visibility = View.GONE
                binding.inputThreeGroup.visibility = View.GONE
                binding.inputFourGroup.visibility = View.GONE
                binding.tvInputOneLabel.text = getString(R.string.update_paypal_id)
                binding.edtInputOne.hint = getString(R.string.add_paypal)
                binding.edtInputOne.setText(paypal ?: "")

                binding.edtInputOne.apply {
                    isFocusable = false
                    isFocusableInTouchMode = false
                    isCursorVisible = false
                    keyListener = null   // 🔥 this fully disables typing
                }

                binding.edtInputOne.setOnClickListener {
                    listener?.onPayPalRequested { email ->
                        binding.edtInputOne.setText(email)
                    }
                }
            }
            PayoutType.BINANCE -> {
                binding.tvTitle.text = getString(R.string.binance)
                binding.inputTwoGroup.visibility = View.GONE
                binding.inputThreeGroup.visibility = View.GONE
                binding.inputFourGroup.visibility = View.GONE
                binding.tvInputOneLabel.text = getString(R.string.binance_address)
                binding.edtInputOne.hint = getString(R.string.enter_your_binance_address)
                binding.edtInputOne.setText(binance ?: "")
            }
            PayoutType.BANK -> {
                binding.tvTitle.text = getString(R.string.payoneer_bank)
                binding.inputTwoGroup.visibility = View.VISIBLE
                binding.inputThreeGroup.visibility = View.VISIBLE
                binding.inputFourGroup.visibility = View.VISIBLE

                binding.tvInputOneLabel.text = getString(R.string.account_no)
                binding.edtInputOne.hint = getString(R.string.enter_your_account_name)
                binding.edtInputOne.setText(account ?: "")

                binding.tvInputTwoLabel.text = getString(R.string.iban_number)
                binding.edtInputTwo.hint = getString(R.string.enter_your_iban_number)
                binding.edtInputTwo.setText(iban ?: "")

                binding.tvInputThreeLabel.text = getString(R.string.bank_name)
                binding.edtInputThree.hint = getString(R.string.enter_your_bank_name)
                binding.edtInputThree.setText(bankName ?: "")

                binding.tvInputFourLabel.text = getString(R.string.bank_address)
                binding.edtInputFour.hint = getString(R.string.enter_your_bank_address)
                binding.edtInputFour.setText(bankAddress ?: "")
            }
        }

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener {
            listener?.onPayoutSubmitted(
                type,
                binding.edtInputOne.text?.toString(),
                if (type == PayoutType.BINANCE) binding.edtInputOne.text?.toString() else binance,
                if (type == PayoutType.BANK) binding.edtInputOne.text?.toString() else account,
                binding.edtInputTwo.text?.toString(),
                binding.edtInputThree.text?.toString(),
                binding.edtInputFour.text?.toString()
            )
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setListener(listener: PayoutBottomSheetListener) {
        this.listener = listener
    }

    companion object {
        private const val ARG_TYPE = "arg_type"
        private const val ARG_PAYPAL = "arg_paypal"
        private const val ARG_BINANCE = "arg_binance"
        private const val ARG_ACCOUNT = "arg_account"
        private const val ARG_IBAN = "arg_iban"
        private const val ARG_BANK = "arg_bank"
        private const val ARG_BANK_ADDR = "arg_bank_addr"

        fun newInstance(
            type: PayoutType,
            paypal: String?,
            binance: String?,
            account: String?,
            iban: String?,
            bank: String?,
            bankAddr: String?
        ): PayoutMethodBottomSheet {
            return PayoutMethodBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, type.name)
                    putString(ARG_PAYPAL, paypal)
                    putString(ARG_BINANCE, binance)
                    putString(ARG_ACCOUNT, account)
                    putString(ARG_IBAN, iban)
                    putString(ARG_BANK, bank)
                    putString(ARG_BANK_ADDR, bankAddr)
                }
            }
        }
    }
}
