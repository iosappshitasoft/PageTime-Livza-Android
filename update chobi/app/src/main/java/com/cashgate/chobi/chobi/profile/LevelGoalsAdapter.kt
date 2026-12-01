package com.cashgate.chobi.chobi.profile

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.databinding.ContentLevelsRvBinding
import com.cashgate.chobi.utils.Util
import com.google.gson.Gson

class LevelGoalsAdapter(
    val context: Context,
    val my_level: Int,
    val goals: List<Level>
) :
    RecyclerView.Adapter<LevelGoalsAdapter.LevelsViewHolder>() {
    lateinit var bind: ContentLevelsRvBinding
    companion object{
        private const val TAG = "LevelGoalsAdapter"
    }
    class LevelsViewHolder(val bind : ContentLevelsRvBinding) : RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LevelsViewHolder {
        bind = ContentLevelsRvBinding.inflate(LayoutInflater.from(context), parent, false)
        return LevelsViewHolder(bind)
    }

    override fun getItemCount(): Int = goals.size


    override fun onBindViewHolder(holder: LevelsViewHolder, position: Int) {
        Log.e(TAG, "onBindViewHolder: :::::"+Gson().toJson(goals) )
        val goal = goals[position]
        holder.bind.title.setText(goal.title+"")
        holder.bind.levelTV.setText("Lv.${goal.level}")
        holder.bind.myLevel.setText(Util.formatNumberToAbbreviation(goal.goal.toLong())+"")

        if (my_level>=goal.level){
            holder.bind.isGoalOpend.visibility = View.GONE
            holder.bind.myLevel.visibility = View.VISIBLE
            holder.bind.myLevelDiamond.visibility = View.VISIBLE
        }else{
            holder.bind.isGoalOpend.visibility = View.VISIBLE

        if (goal.level >= 40) {
            if (my_level+1 == goal.level){
                holder.bind.myLevel.visibility = View.VISIBLE
                holder.bind.myLevelDiamond.visibility = View.VISIBLE
                holder.bind.isGoalLock.visibility = View.GONE
            }else{
                holder.bind.myLevel.visibility = View.GONE
                holder.bind.myLevelDiamond.visibility = View.GONE
                holder.bind.isGoalLock.visibility = View.VISIBLE
            }
        }

            }
    }
}