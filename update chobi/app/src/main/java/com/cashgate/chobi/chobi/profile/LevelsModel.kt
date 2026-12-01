package com.cashgate.chobi.chobi.profile


import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

data class LevelsModel(
    @SerializedName("status")
    val status: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("my_coins")
    val myCoins: Long,

    @SerializedName("level")
    val level: Int,

    @SerializedName("level_goal")
    val levelGoal: Long,

    @SerializedName("level_limit")
    val levelLimit: Long,

    @SerializedName("levels")
    val levels: MutableList<Level> = ArrayList()
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readLong(),
        parcel.readInt(),
        parcel.readLong(),
        parcel.readLong(),
        mutableListOf<Level>().apply {
            parcel.readList(this as List<*>, Level::class.java.classLoader)
        }
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(status)
        parcel.writeString(title)
        parcel.writeLong(myCoins)
        parcel.writeInt(level)
        parcel.writeLong(levelGoal)
        parcel.writeLong(levelLimit)
        parcel.writeList(levels)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<LevelsModel> {
        override fun createFromParcel(parcel: Parcel): LevelsModel {
            return LevelsModel(parcel)
        }

        override fun newArray(size: Int): Array<LevelsModel?> {
            return arrayOfNulls(size)
        }
    }
}

data class Level(
    @SerializedName("level")
    val level: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("goal")
    val goal: Long,

    @SerializedName("limit")
    val limit: Long
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readLong(),
        parcel.readLong()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(level)
        parcel.writeString(title)
        parcel.writeLong(goal)
        parcel.writeLong(limit)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Level> {
        override fun createFromParcel(parcel: Parcel): Level {
            return Level(parcel)
        }

        override fun newArray(size: Int): Array<Level?> {
            return arrayOfNulls(size)
        }
    }
}
