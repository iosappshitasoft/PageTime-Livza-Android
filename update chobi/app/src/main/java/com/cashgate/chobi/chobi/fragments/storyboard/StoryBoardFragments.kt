package com.cashgate.chobi.chobi.fragments.storyboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.BaseFragmentKotlin
import com.cashgate.chobi.databinding.FragmentStoryBoardOneBinding
import com.cashgate.chobi.utils.hide
import com.cashgate.chobi.utils.loadDrawable

class StoryBoardOneFragment : BaseFragmentKotlin<FragmentStoryBoardOneBinding>() {


    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentStoryBoardOneBinding.inflate(inflater, container, false)


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ivTitleImage.loadDrawable(R.drawable.ic_story_view_one)
        binding.tvTitle.text = "Watch & follow \ninteresting videos"
    }
}

class StoryBoardTwoFragment : BaseFragmentKotlin<FragmentStoryBoardOneBinding>() {


    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentStoryBoardOneBinding.inflate(inflater, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ivTitleImage.loadDrawable(R.drawable.ic_story_view_two)
        binding.tvTitle.text = "Follow your friends\n and make a circle"
    }
}

class StoryBoardThreeFragment : BaseFragmentKotlin<FragmentStoryBoardOneBinding>() {


    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = FragmentStoryBoardOneBinding.inflate(inflater, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ivTitleImage.loadDrawable(R.drawable.ic_story_view_three)
        binding.tvTitle.text = "Fun with your friends\n and family"
    }
}

