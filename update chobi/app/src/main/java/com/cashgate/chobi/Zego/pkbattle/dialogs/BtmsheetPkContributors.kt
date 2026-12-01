package com.cashgate.chobi.Zego.pkbattle.dialogs

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Model.LeaderBoardUser
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardAdapter
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.Constants.OneXOne
import com.cashgate.chobi.addon.livestream.external.utils.Constants.TwoXTwo
import com.cashgate.chobi.databinding.BtmsheetPkContributorsBinding
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.Util
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.makeramen.roundedimageview.RoundedImageView
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAParser.ParseCompletion
import com.opensource.svgaplayer.SVGAVideoEntity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.ref.WeakReference
import java.net.MalformedURLException
import java.net.URL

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
 * Created by Karthik Muru on 13/03/25.
 * cashgate-chobi-android project.
 */
/*class BtmsheetPkContributors(
    val battleID: String,
    val mainStreamName: String,
    val streamName: String,
    val is2on2Pk: Boolean,
    val from: String,
    val oncoHostClicked: onCoHostClicked
): BottomSheetDialogFragment() {
    private lateinit var bind: BtmsheetPkContributorsBinding

    val api: ApiInterface by lazy { ApiClient.getClient().create(ApiInterface::class.java) }
    var leaderBoardsResult: MutableList<LeaderBoardUser.Result> =ArrayList()
    var leaderBoardAdapter: LeaderBoardAdapter? = null

    private var contextRef: WeakReference<Context>? = null
    var currentState = "teamA"
     companion object{
         private const val TAG = "BtmsheetPkContributors"

         lateinit var dialog: BtmsheetPkContributors

         fun newInstance(context: Context,
                         fm:FragmentManager,
                         battleID:String,
                         mainStreamName:String,
                         streamName:String,
                         is2on2Pk:Boolean,
                         from:String,oncoHostClicked:onCoHostClicked):BottomSheetDialogFragment{

                 dialog = BtmsheetPkContributors(battleID,mainStreamName,streamName, is2on2Pk,from,oncoHostClicked)
             if (!fm.isStateSaved && !dialog.isVisible) {
                 dialog.show(fm, TAG)
             }
             return dialog
         }
     }


    private fun getSafeContext(): Context? {
        return contextRef?.get()
    }


    override fun onDetach() {
        super.onDetach()
        contextRef?.clear()
        contextRef = null
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        contextRef = WeakReference(context)

    }

    override fun onDestroyView() {
        super.onDestroyView()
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
        bind = BtmsheetPkContributorsBinding.inflate(inflater,container,false)
        return bind.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        setVisibilities(0)
        getContributorsList()
        initClickListeners()

    }*/


class BtmsheetPkContributors : BottomSheetDialogFragment() {

    private lateinit var bind: BtmsheetPkContributorsBinding

    private lateinit var battleID: String
    private lateinit var mainStreamName: String
    private lateinit var streamName: String
    private var is2on2Pk: Boolean = false
    private lateinit var from: String
    private var oncoHostClicked: onCoHostClicked? = null

    var currentState = "teamA"
    private var contextRef: WeakReference<Context>? = null

    private val api: ApiInterface by lazy { ApiClient.getClient().create(ApiInterface::class.java) }
    private var leaderBoardsResult: MutableList<LeaderBoardUser.Result> = ArrayList()
    private var leaderBoardAdapter: LeaderBoardAdapter? = null

    companion object {
        private const val TAG = "BtmsheetPkContributors"

        fun newInstance(
            battleID: String,
            mainStreamName: String,
            streamName: String,
            is2on2Pk: Boolean,
            from: String,
            oncoHostClicked: onCoHostClicked
        ): BtmsheetPkContributors {
            val fragment = BtmsheetPkContributors()
            fragment.arguments = Bundle().apply {
                putString("battleID", battleID)
                putString("mainStreamName", mainStreamName)
                putString("streamName", streamName)
                putBoolean("is2on2Pk", is2on2Pk)
                putString("from", from)
            }
            fragment.oncoHostClicked = oncoHostClicked
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            battleID = it.getString("battleID", "")
            mainStreamName = it.getString("mainStreamName", "")
            streamName = it.getString("streamName", "")
            is2on2Pk = it.getBoolean("is2on2Pk", false)
            from = it.getString("from", "")
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        contextRef = WeakReference(context)
    }

    override fun onDetach() {
        super.onDetach()
        contextRef?.clear()
        contextRef = null
        oncoHostClicked = null
    }

    private fun getSafeContext(): Context? = contextRef?.get()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        bind = BtmsheetPkContributorsBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        setVisibilities(0)
        getContributorsList()
        initClickListeners()
    }

    override fun onStart() {
        super.onStart()
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)
    }


    private fun initViews(){
        getSafeContext()?.let{ctx->
            bind.recyclerView.apply {
                layoutManager = LinearLayoutManager(ctx)
                adapter = LeaderBoardAdapter(
                    ctx,
                    leaderBoardsResult,
                    oncoHostClicked,
                    "viewer1",
                    if (is2on2Pk) TwoXTwo else OneXOne
                ).also { leaderBoardAdapter = it }
                setHasFixedSize(true)
            }
        }

    }

    private fun getContributorsList() {
        bind.progressBar.isIndeterminate = true
            api.getPkContributors(battleID,
                GetSet.getUserId(),
                streamName,
                mainStreamName).enqueue(object: Callback<LeaderBoardUser>{
            override fun onResponse(
                call: Call<LeaderBoardUser>,
                response: Response<LeaderBoardUser>
            ) {

                bind.progressBar.isIndeterminate = false
                if(response.isSuccessful){
                    response.body()?.takeIf { it.status == "true" }?.result?.let { leaderBoardList ->

                        Log.e(TAG, "onResponse: :::::::::leader:::: ${Gson().toJson(leaderBoardList)}")
                        leaderBoardsResult=(leaderBoardList)

                        if (leaderBoardsResult.isNotEmpty()) {

                            val state = if(from == "selfHost" && is2on2Pk) "teamA"
                            else if(from == "selfHost" && !is2on2Pk) "host1"
                            else if(from == "otherHost" && is2on2Pk) "teamB"
                            else if(from == "otherHost" && !is2on2Pk) "host3"
                            else "teamA"

                            changeBtnState(
                                state
                            )
                            when(leaderBoardsResult.size){
                                4->{
                                    val hostNames = arrayOf(
                                        bind.hostName1,
                                        bind.hostName2,
                                        bind.hostName3,
                                        bind.hostName4
                                    )
                                    val hostImgs = arrayOf(
                                        bind.hostImg1,
                                        bind.hostImg2,
                                        bind.hostImg3,
                                        bind.hostImg4
                                    )
                                    val giftEarningsTV = arrayOf(
                                        bind.host1Gift,
                                        bind.host2Gift,
                                        bind.host3Gift,
                                        bind.host4Gift,
                                    )

                                    val animationSvg = arrayOf(
                                        bind.svgaHost1,
                                        bind.svgaHost2,
                                        bind.svgaHost3,
                                        bind.svgaHost4,
                                    )

                                    setHostViews(leaderBoardsResult,hostNames,hostImgs,giftEarningsTV,animationSvg)

                                }3->{
                                val hostNames = arrayOf(
                                    bind.hostName1,
                                    bind.hostName3,
                                    bind.hostName4,
                                )
                                val hostImgs = arrayOf(
                                    bind.hostImg1,
                                    bind.hostImg3,
                                    bind.hostImg4,
                                )
                                val giftEarningsTV = arrayOf(
                                    bind.host1Gift,
                                    bind.host3Gift,
                                    bind.host4Gift,
                                )
                                val animationSvg = arrayOf(
                                    bind.svgaHost1,
                                    bind.svgaHost3,
                                    bind.svgaHost4,
                                )


                                setHostViews(
                                    leaderBoardsResult,
                                    hostNames,
                                    hostImgs,
                                    giftEarningsTV,
                                    animationSvg
                                )

                            }2->{
                                val hostNames = arrayOf(
                                    bind.hostName1,
                                    bind.hostName3,
                                )
                                val hostImgs = arrayOf(
                                    bind.hostImg1,
                                    bind.hostImg3
                                )
                                val giftEarningsTV = arrayOf(
                                    bind.host1Gift,
                                    bind.host3Gift,
                                )

                                val animationSvg = arrayOf(
                                    bind.svgaHost1,
                                    bind.svgaHost3
                                )

                                setHostViews(
                                    leaderBoardsResult,
                                    hostNames,
                                    hostImgs,
                                    giftEarningsTV,
                                    animationSvg
                                )

                            }else->{
                                val hostNames = arrayOf(
                                    bind.hostName1,

                                )
                                val hostImgs = arrayOf(
                                    bind.hostImg1,

                                )
                                val giftEarningsTV = arrayOf(
                                    bind.host1Gift,
                                )

                                val animationSvg = arrayOf(
                                    bind.svgaHost1
                                )

                                setHostViews(
                                    leaderBoardsResult,
                                    hostNames,
                                    hostImgs,
                                    giftEarningsTV,
                                    animationSvg
                                )

                            }
                            }
                            setVisibilities(leaderBoardsResult.size)
                        }
                    } ?: Toast.makeText(getSafeContext(), getString(R.string.no_contributors_found_yet), Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LeaderBoardUser>, t: Throwable) {
                Log.e(TAG, "onFailure: ::::::",t )

                bind.progressBar.isIndeterminate = false
            }

        })
    }

    private fun setHostViews(
        leaderBoardsResult: List<LeaderBoardUser.Result>,
        hostNames: Array<TextView>,
        hostImgs: Array<RoundedImageView>,
        giftEarningsTV: Array<TextView>,
        animationSvg: Array<SVGAImageView>
    ) {
        getSafeContext()?.let {ctx->
            leaderBoardsResult.forEachIndexed { index, result ->
                hostNames[index].text = result.user_name
                giftEarningsTV[index].text = Util.formatNumberToAbbreviation((result.total_contribution.takeIf { it!=null } ?: 0).toLong())
                Glide.with(ctx)
                    .load(AdminData.mediaURL+result.user_image)
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(hostImgs[index])

                playGiftAnimation(result.is_crown_url,animationSvg[index])
            }
        }

    }

    /*  private fun getSortedLeaderBoardList(
          leaderBoardsResult: List<LeaderBoardUser.Result>?,
          isMergeResult: Boolean
      ): List<LeaderBoardUser.Result> {
       *//*   if(currentState == "teamA"){

        }*//*
    }*/
    fun getTeamContributors(hosts: List<LeaderBoardUser.Result>, selectedTeam: String): List<LeaderBoardUser.Result> {
        return when (hosts.size) {
            4 -> {
                if (selectedTeam == "teamA") {
                    hosts[0].contibutorsList + hosts[1].contibutorsList
                } else  if (selectedTeam == "host1") {
                    hosts[0].contibutorsList
                } else  if (selectedTeam == "host2") {
                    hosts[1].contibutorsList
                } else  if (selectedTeam == "teamB") {
                    hosts[2].contibutorsList + hosts[3].contibutorsList
                } else  if (selectedTeam == "host3") {
                    hosts[2].contibutorsList
                } else {
                    hosts[3].contibutorsList
                }
            }3->{
                if (selectedTeam == "teamA") {
                    hosts[0].contibutorsList
                } else  if (selectedTeam == "host1") {
                    hosts[0].contibutorsList
                }  else  if (selectedTeam == "teamB") {
                    hosts[1].contibutorsList + hosts[2].contibutorsList
                }else  if (selectedTeam == "host3") {
                    hosts[1].contibutorsList
                } else  if (selectedTeam == "host4") {
                    hosts[2].contibutorsList
                } else {
                    emptyList()
                }
            }
            2 -> {
                if (selectedTeam == "host1") {
                    hosts[0].contibutorsList
                } else {
                    hosts[1].contibutorsList
                }
            }
            else -> emptyList()
        }
    }

    private fun initClickListeners() {
        bind.apply {
            teamATxt.setOnClickListener {
                changeBtnState("teamA")
            }
            teamBTxt.setOnClickListener {
                changeBtnState("teamB")
            }
            host1Lay.setOnClickListener {
                changeBtnState("host1")
            }
            host2Lay.setOnClickListener {
                changeBtnState("host2")
            }
            host3Lay.setOnClickListener {
                changeBtnState("host3")
            }
            host4Lay.setOnClickListener {
                changeBtnState("host4")
            }
            BtnRefresh.setOnClickListener {
                refresh()
            }
        }
    }

    private fun setVisibilities(size: Int) {
        bind.apply {
            when (size) {
                4 -> {
                    teamATxt.visibility = View.VISIBLE
                    teamBTxt.visibility = View.VISIBLE
                    host1Lay.visibility = View.VISIBLE
                    host2Lay.visibility = View.VISIBLE
                    host3Lay.visibility = View.VISIBLE
                    host4Lay.visibility = View.VISIBLE
                }

                3 -> {
                    teamATxt.visibility = View.VISIBLE
                    teamBTxt.visibility = View.VISIBLE
                    host1Lay.visibility = View.VISIBLE
                    host2Lay.visibility = View.GONE
                    host3Lay.visibility = View.VISIBLE
                    host4Lay.visibility = View.VISIBLE
                }

                2 -> {
                    teamATxt.visibility = View.GONE
                    teamBTxt.visibility = View.GONE
                    host1Lay.visibility = View.VISIBLE
                    host2Lay.visibility = View.GONE
                    host3Lay.visibility = View.VISIBLE
                    host4Lay.visibility = View.GONE
                }

                else -> {
                    teamATxt.visibility = View.GONE
                    teamBTxt.visibility = View.GONE
                    host1Lay.visibility = View.GONE
                    host2Lay.visibility = View.GONE
                    host3Lay.visibility = View.GONE
                    host4Lay.visibility = View.GONE
                }
            }
        }
    }

    private fun changeBtnState(change:String){
        currentState = change
        bind.apply {
            changeBg(change)
            updateList()
            when (change) {
                "teamA" -> {
                    teamATxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamBTxt.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(0)
                    host2Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)
                } "teamB" -> {
                    teamBTxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamATxt.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(0)
                    host2Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)
                } "host1" -> {
                    teamATxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamBTxt.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    host2Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)
                }"host2" -> {
                    teamATxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamBTxt.setBackgroundResource(0)
                    host2Lay.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    host1Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)

                }"host3" -> {
                    teamBTxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamATxt.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    host2Lay.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)

                }"host4" -> {
                    teamBTxt.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    teamATxt.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(R.drawable.pk_team_selection_bg)
                    host2Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(0)


                }else->{
                    teamBTxt.setBackgroundResource(0)
                    teamATxt.setBackgroundResource(0)
                    host4Lay.setBackgroundResource(0)
                    host2Lay.setBackgroundResource(0)
                    host3Lay.setBackgroundResource(0)
                    host1Lay.setBackgroundResource(0)
                }
            }
        }
    }


    private fun playGiftAnimation(
        isCrownUrl: String?,
        svgaImageView: SVGAImageView
    ) {
        svgaImageView.setVisibility(View.VISIBLE)
        val parser = SVGAParser(requireContext())
        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : ParseCompletion {
                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView.setImageDrawable(drawable)
                        svgaImageView.startAnimation()
                    }

                    override fun onError() {
                        svgaImageView.setVisibility(View.INVISIBLE)
                    }
                },
                null // ✅ REQUIRED third argument
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView.setVisibility(View.INVISIBLE)
        }
    }

    private fun updateList() {
        val list = getTeamContributors(leaderBoardsResult,currentState)
        leaderBoardAdapter?.updateList(list)
        bind.nullLay.visibility = if(list.isNullOrEmpty()) View.VISIBLE else View.GONE
        bind.recyclerView.visibility = if(list.isNullOrEmpty()) View.GONE else View.VISIBLE
    }

    private fun changeBg(change: String) {
        bind.bg.scaleX = if (change == "teamA" || change == "host1" || change == "host2") 1f else -1f
    }

    private fun refresh(){
        getContributorsList()
    }
}