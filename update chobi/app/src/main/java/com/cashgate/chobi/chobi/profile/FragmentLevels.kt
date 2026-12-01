package com.cashgate.chobi.chobi.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.addon.livestream.StreamListActivity
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.LevelsFragmentBinding
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.Constants
import com.permissionx.guolindev.PermissionX
import com.permissionx.guolindev.callback.ExplainReasonCallback
import com.permissionx.guolindev.callback.ForwardToSettingsCallback
import com.permissionx.guolindev.callback.RequestCallback
import com.permissionx.guolindev.request.ExplainScope
import com.permissionx.guolindev.request.ForwardScope
import java.util.Arrays
/*

class FragmentLevels(val position: Int, val levels: LevelsModel) : Fragment() {

    companion object{
        private const val TAG = "FragmentLevels"
    }


    lateinit var bind:LevelsFragmentBinding
    var level:MutableList<Level> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind= LevelsFragmentBinding.inflate(inflater, container, false)
        level = levels.levels
        val tier = position

        bind.levelsRV.layoutManager = LinearLayoutManager(context,RecyclerView.VERTICAL,false)
        bind.levelsRV.adapter = context?.let { LevelGoalsAdapter(it,levels.level,getGoals(tier)) }

        when(position){
            0-> setRomanIV(resources.getDrawable(R.drawable.roman1),resources.getDrawable(R.drawable.level1))
            1-> setRomanIV(resources.getDrawable(R.drawable.roman2),resources.getDrawable(R.drawable.level2))
            2-> setRomanIV(resources.getDrawable(R.drawable.roman3),resources.getDrawable(R.drawable.level3))
            3-> setRomanIV(resources.getDrawable(R.drawable.roman4),resources.getDrawable(R.drawable.level4))
            4-> setRomanIV(resources.getDrawable(R.drawable.roman5),resources.getDrawable(R.drawable.level5))
            5-> setRomanIV(resources.getDrawable(R.drawable.roman6),resources.getDrawable(R.drawable.level6))
        }


        if (calculateTier(levels.level)>tier){
            bind.lavelCV.levelupTV.setText(getString(R.string.goal_achieved))
        }


        return bind.root
    }
*/
class FragmentLevels : Fragment() {

    companion object {
        private const val ARG_POSITION = "position"
        private const val ARG_LEVELS = "levels"

        fun newInstance(position: Int, levels: LevelsModel): FragmentLevels {
            val fragment = FragmentLevels()
            val args = Bundle()
            args.putInt(ARG_POSITION, position)
            args.putParcelable(ARG_LEVELS, levels)  // <-- putParcelable here
            fragment.arguments = args
            return fragment
        }

    }

    private var position: Int = 0
    private lateinit var levels: LevelsModel
    lateinit var bind: LevelsFragmentBinding
    var level: MutableList<Level> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            position = it.getInt(ARG_POSITION)
            levels = it.getParcelable(ARG_LEVELS)!!
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = LevelsFragmentBinding.inflate(inflater, container, false)
        level = levels.levels
        val tier = position


        bind.levelsRV.layoutManager = LinearLayoutManager(context,RecyclerView.VERTICAL,false)
        bind.levelsRV.adapter = context?.let { LevelGoalsAdapter(it,levels.level,getGoals(tier)) }

        when(position){
            0-> setRomanIV(resources.getDrawable(R.drawable.roman1),resources.getDrawable(R.drawable.level1))
            1-> setRomanIV(resources.getDrawable(R.drawable.roman2),resources.getDrawable(R.drawable.level2))
            2-> setRomanIV(resources.getDrawable(R.drawable.roman3),resources.getDrawable(R.drawable.level3))
            3-> setRomanIV(resources.getDrawable(R.drawable.roman4),resources.getDrawable(R.drawable.level4))
            4-> setRomanIV(resources.getDrawable(R.drawable.roman5),resources.getDrawable(R.drawable.level5))
            5-> setRomanIV(resources.getDrawable(R.drawable.roman6),resources.getDrawable(R.drawable.level6))
        }


        if (calculateTier(levels.level)>tier){
            bind.lavelCV.levelupTV.setText(getString(R.string.goal_achieved))
        }



        return bind.root
    }


    fun calculateTier(level: Int): Int {
        return when (level) {
            in 1..9 -> 1
            in 10..19 -> 2
            in 20..29 -> 3
            in 30..39 -> 4
            in 40..49 -> 5
            in 50..60 -> 6
            else -> 6
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        bind.watchLive.setOnClickListener {
            App.preventMultipleClick(it)
//                    Toast.makeText(mActivity, "hello "+mActivity.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();
            //                    Toast.makeText(mActivity, "hello "+mActivity.getClass().getSimpleName(), Toast.LENGTH_SHORT).show();
            val permissions =
                Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            requestPermissionIfNeeded(permissions,
                RequestCallback { allGranted, grantedList, deniedList ->
                    if (allGranted) {
                        val liveStreaming = Intent(
                            requireActivity(),
                            StreamListActivity::class.java
                        )
                        liveStreaming.putExtra(Constants.TAG_USER_ID, GetSet.getUserId())
                        liveStreaming.putExtra(Constants.TAG_USER_NAME, GetSet.getName())
                        liveStreaming.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
                        liveStreaming.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken())
                        liveStreaming.putExtra(
                            Constants.TAG_STREAM_BASE_URL,
                            GetSet.getStreamBaseUrl()
                        )
                            requireActivity().startActivity(liveStreaming)
                    }
                })
        }
    }

    fun setRomanIV(roman: Drawable,diamonx: Drawable){
        context?.applicationContext?.let {
            Glide.with(it)
                .load(roman)
                .into(bind.lavelCV.romanLevel)

             Glide.with(it)
                .load(diamonx)
                .into(bind.lavelCV.levelDiamond)



        }
    }
    fun getGoals(level: Int): List<Level> {

        val level1 = levels.levels.filter { it.level in 0..9 }
        val level2 = levels.levels.filter { it.level in 10..19 }
        val level3 = levels.levels.filter { it.level in 20..29 }
        val level4 = levels.levels.filter { it.level in 30..39 }
        val level5 = levels.levels.filter { it.level in 40..49 }
        val level6 = levels.levels.filter { it.level in 50..60 }

        return when (level) {
            0->level1
            1->level2
            2->level3
            3->level4
            4->level5
            else -> level6
        }
    }

    private fun requestPermissionIfNeeded(
        permissions: List<String>,
        requestCallback: RequestCallback
    ) {

        var allGranted = true
        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(
                    requireActivity(),
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                allGranted = false
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, ArrayList())
            return
        }
        PermissionX.init(requireActivity()).permissions(permissions).onExplainRequestReason(
            ExplainReasonCallback { scope: ExplainScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = requireActivity().getString(R.string.permission_explain_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = requireActivity().getString(R.string.permission_explain_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = requireActivity().getString(R.string.permission_explain_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = requireActivity().getString(R.string.permission_explain_mic)
                        }
                    } else {
                        message = requireActivity().getString(R.string.permission_explain_camera_mic)
                    }
                }
                scope.showRequestReasonDialog(deniedList as List<String>, message, requireActivity().getString(R.string.ok))
            })
            .onForwardToSettings(ForwardToSettingsCallback { scope: ForwardScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = requireActivity().getString(R.string.settings_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = requireActivity().getString(R.string.settings_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = requireActivity().getString(R.string.settings_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = requireActivity().getString(R.string.settings_mic)
                        }
                    } else {
                        message = requireActivity().getString(R.string.settings_camera_mic)
                    }
                }
                scope.showForwardToSettingsDialog(
                    deniedList as List<String>, message, requireActivity().getString(R.string.settings),
                    requireActivity().getString(R.string.cancel)
                )
            }).request(RequestCallback { allGranted, grantedList, deniedList ->
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList)
                }
            })
    }


}