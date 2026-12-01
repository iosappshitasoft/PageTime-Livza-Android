package com.cashgate.chobi.chobi

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.viewpager2.widget.ViewPager2
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.adapters.ViewPagerAdapter
import com.cashgate.chobi.chobi.fragments.storyboard.StoryBoardOneFragment
import com.cashgate.chobi.chobi.fragments.storyboard.StoryBoardThreeFragment
import com.cashgate.chobi.chobi.fragments.storyboard.StoryBoardTwoFragment
import com.cashgate.chobi.databinding.ActivityStoryBoardBinding
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.withDelay
import timber.log.Timber

class StoryBoardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStoryBoardBinding
    private lateinit var viewPagerAdapter: ViewPagerAdapter
    private var pageCount = 0
    private var isLastPage = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CommonFun.changesStatusBarColor(this,true)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_story_board)
        setUpViewPager()

        binding.continueBtn.setOnClickListener {
            binding.postViewPager.setCurrentItem(pageCount + 1, true)
            if (pageCount == 3){
                SharedPref.putString("storyBoard","true")
                //            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                val intent = Intent(
                    applicationContext,
                    MainActivity::class.java
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(intent)
                finish()
            }
        }
    }

    private fun setUpViewPager() {
        viewPagerAdapter = ViewPagerAdapter(supportFragmentManager, lifecycle)
        binding.postViewPager.let {
            it.orientation = ViewPager2.ORIENTATION_HORIZONTAL
            it.isUserInputEnabled = true
            it.offscreenPageLimit = 2
            viewPagerAdapter.addFragment(StoryBoardOneFragment())
            viewPagerAdapter.addFragment(StoryBoardTwoFragment())
            viewPagerAdapter.addFragment(StoryBoardThreeFragment())
            it.adapter = viewPagerAdapter

        }

        binding.btnTwo.unselectDot()
        binding.btnThree.unselectDot()
        binding.btnOne.setDot()

        binding.postViewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                // This method is called when the ViewPager is scrolled
                Timber.d("ViewPagerPageScrolledPosition $position")
            }

            override fun onPageSelected(position: Int) {
                // This method is called when a new page is selected (i.e., swiped)
                // You can perform actions here when the user swipes to a new page
                // For example, you can update UI elements or perform other tasks
                Timber.d("ViewPagerPageScrolledPositionSelected $position")
                isLastPage = position == binding.postViewPager.adapter?.itemCount?.minus(1)



                if (position < pageCount) {
                    reversePage(position)
                } else {
                    nextPage(position)
                }

            }

            override fun onPageScrollStateChanged(state: Int) {
                // This method is called when the scroll state changes
            }
        })
    }

    private fun nextPage(pageCount: Int) {
        this.pageCount = pageCount
        when (pageCount) {

            0 -> {
                binding.btnTwo.unselectDot()
                binding.btnThree.unselectDot()
                binding.btnOne.setDot()
                binding.continueBtn.text = getString(R.string.next)
            }

            1 -> {
                binding.btnTwo.setDot()
                binding.btnThree.unselectDot()
                binding.btnOne.unselectDot()
                binding.continueBtn.text = getString(R.string.next)
            }

            2 -> {
                binding.btnTwo.unselectDot()
                binding.btnThree.setDot()
                binding.btnOne.unselectDot()
                binding.continueBtn.text = "Get Started"
                withDelay(500){
                    this.pageCount = 3
                }
            }
        }
    }

    private fun reversePage(pageCount: Int) {
        this.pageCount = pageCount
        when (pageCount) {
            0 -> {

                binding.btnThree.unselectDot()
                binding.btnTwo.unselectDot()
                binding.btnOne.setDot()
                binding.continueBtn.text = getString(R.string.next)
            }

            1 -> {
                binding.btnThree.unselectDot()
                binding.btnOne.unselectDot()
                binding.btnTwo.setDot()

                binding.continueBtn.text = getString(R.string.next)
            }
        }
    }


    private fun TextView.setDot() {
        setBackgroundResource(R.drawable.rounded_active_dot)
        selectIndicator()
    }

    private fun TextView.unselectDot() {
        setBackgroundResource(R.drawable.rounded_non_active_dot)
        unselectIndicator()
    }


    private fun TextView.selectIndicator() {
        val newWidthInPixels = 100
        val newHeightInPixels = 20
        val layoutParams = layoutParams
        layoutParams.width = newWidthInPixels
        layoutParams.height = newHeightInPixels
        this.layoutParams = layoutParams
    }

    private fun TextView.unselectIndicator() {
        val newWidthInPixels = 50
        val newHeightInPixels = 25
        val layoutParams = layoutParams
        layoutParams.width = newWidthInPixels
        layoutParams.height = newHeightInPixels
        this.layoutParams = layoutParams
    }
}