package com.cashgate.chobi.chobi.profile

import android.util.Log
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class LevelPagerAdapter(fa: FragmentActivity,
                      val levels: LevelsModel) : FragmentStateAdapter(fa) {

    companion object{
        private const val TAG = "LevelPagerAdapter"
    }
    override fun getItemCount(): Int = 6

    override fun createFragment(position: Int): Fragment {
        Log.e(TAG, "createFragment: ::::::"+position )
        return when (position) {
          /*  0 -> FragmentLevels(position,levels)
            1 -> FragmentLevels(position, levels)
            2 -> FragmentLevels(position, levels)
            3 -> FragmentLevels(position, levels)
            4 -> FragmentLevels(position, levels)
            5 -> FragmentLevels(position, levels)
            else -> FragmentLevels(position, levels)*/
            0 -> FragmentLevels.newInstance(position,levels)
            1 -> FragmentLevels.newInstance(position, levels)
            2 -> FragmentLevels.newInstance(position, levels)
            3 -> FragmentLevels.newInstance(position, levels)
            4 -> FragmentLevels.newInstance(position, levels)
            5 -> FragmentLevels.newInstance(position, levels)
            else -> FragmentLevels.newInstance(position, levels)
        }
    }

    // Keep item ids stable based on position to help state restoration
    override fun getItemId(position: Int): Long = position.toLong()
    override fun containsItem(itemId: Long): Boolean = itemId in 0L..5L
    fun getGoals(level: Int): List<Level> {

        val level1 = levels.levels.filter { it.level in 0..9 }
        val level2 = levels.levels.filter { it.level in 10..19 }
        val level3 = levels.levels.filter { it.level in 20..29 }
        val level4 = levels.levels.filter { it.level in 30..39 }
        val level5 = levels.levels.filter { it.level in 40..49 }
        val level6 = levels.levels.filter { it.level in 50..59 }

        return when (level) {
            in 1..10 -> level1
            in 11..20 -> level2
            in 21..30 -> level3
            in 31..40 -> level4
            in 41..50 -> level5
            in 51..60 -> level6
            else -> level6
        }
    }


}