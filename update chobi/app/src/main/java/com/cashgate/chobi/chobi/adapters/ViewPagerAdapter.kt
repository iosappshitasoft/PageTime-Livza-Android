package com.cashgate.chobi.chobi.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(supportFragmentManager: FragmentManager, lifecycle: Lifecycle): FragmentStateAdapter(supportFragmentManager,lifecycle) {
    private val mFragmentList = ArrayList<Fragment>()

    fun addFragment(fragment: Fragment){
        mFragmentList.add(fragment)
    }

    fun getFragment(index:Int): Fragment? {
        if (mFragmentList.isNotEmpty()){
            return mFragmentList[index]
        }
        return null
    }
    override fun getItemCount(): Int {
        return mFragmentList.size
    }

    override fun createFragment(position: Int): Fragment {
        return mFragmentList[position]
    }

}