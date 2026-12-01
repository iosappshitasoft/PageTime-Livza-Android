package com.cashgate.chobi.Zego.pkbattle.fragments

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import com.cashgate.chobi.Zego.game.QuickStartGameViewModel
import com.cashgate.chobi.Zego.game.SystemUtils
import com.cashgate.chobi.databinding.FragmentGameBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlin.apply
import kotlin.let


class GameBottomSheetFragment : BottomSheetDialogFragment() {
    private var _binding: FragmentGameBottomSheetBinding? = null
    private val gameViewModel = QuickStartGameViewModel() // Create the ViewModel
    private val binding get() = _binding
    private var appRoomId: String? = null
    private var mgId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            appRoomId = it.getString(ARG_PARAM1)
            mgId = it.getLong(ARG_PARAM2)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val bottomSheet =
                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isDraggable = true

                // ❌ Disable swipe down to dismiss
                behavior.isDraggable = false

                // ❌ Disable outside touch close
                dialog.setCanceledOnTouchOutside(true)

                // ❌ Disable back button close (optional)
                dialog.setCancelable(true)

                // Calculate height = screen height - 100dp
                val displayMetrics = resources.displayMetrics
                val screenHeight = displayMetrics.heightPixels
                val topSpace = (100 * displayMetrics.density).toInt() // convert dp → px

                it.layoutParams.height = screenHeight - topSpace
                it.requestLayout()
            }

        }
        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        gameViewModel.destroyMG()
        Log.d("GameListBottomSheet", "BottomSheet dismissed (outside touch or manual dismiss)")
    }

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        gameViewModel.destroyMG()
        dismiss()
        Log.d("GameListBottomSheet", "BottomSheet dismissed (outside touch or manual dismiss)")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): ConstraintLayout? {
        _binding = FragmentGameBottomSheetBinding.inflate(inflater, container, false)
        return binding?.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.progressLay?.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            binding?.progressLay?.visibility = View.GONE
        }, 1000)

        gameViewModel.gameViewLiveData.observe(viewLifecycleOwner) { view ->
            if (view == null) {
                _binding?.gameContainer?.removeAllViews()
            } else {
                _binding?.gameContainer?.addView(
                    view,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )
            }
        }

        gameViewModel.gameExitLiveData.observe(viewLifecycleOwner){string ->
            if(string.equals("exit")){
                dismiss()
            }
        }

        binding?.endButton?.setOnClickListener {
            gameViewModel.destroyMG()
            dismiss()
        }


        // 语言代码
        // Language code
        gameViewModel.languageCode = SystemUtils.getLanguageCode(requireContext())

        gameViewModel.switchGame(requireActivity(), appRoomId, mgId)
        //gameViewModel.AddBot(appRoomId,mgId.toString(),"3")

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        gameViewModel.destroyMG()
    }

    companion object {
        private const val ARG_PARAM1 = "appRoomId"
        private const val ARG_PARAM2 = "mgId"

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            GameBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
