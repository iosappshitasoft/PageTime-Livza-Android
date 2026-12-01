package com.cashgate.chobi.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ItemListingResponse(
    @SerializedName("status")
    var status: String? = null,

    @SerializedName("message")
    var message: String? = null,

    @SerializedName("frames")
    var frames: List<Frame>? = null,

    @SerializedName("entrance_effects")
    var entranceEffects: List<EntranceEffect>? = null,

    @SerializedName("premium_color")
    var premiumColor: List<PremiumColor>? = null,

    @SerializedName("verified_badges")
    var verifiedBadges: List<VerifyBadge>? = null,

    @SerializedName("entrance_effect_path")
    var entranceEffectPath: String? = null,

    @SerializedName("frame_path")
    var framePath: String? = null,

    @SerializedName("verified_path")
    var verifiedPath: String? = null


) : Serializable {

    class Frame : Serializable {
        @SerializedName("_id")
        var id: String? = null

        @SerializedName("frame_title")
        var frameTitle: String? = null

        @SerializedName("frameprice")
        var framePrice: Double = 0.0

        @SerializedName("one_week_price")
        var oneWeekPrice: Double = 0.0

        @SerializedName("one_month_price")
        var oneMonthPrice: Double = 0.0

        @SerializedName("frame_icon")
        var frameIcon: String? = null

        @SerializedName("frame_icon_svg")
        var frameIconSvg: String? = null

        @SerializedName("coins")
        var coins: Int = 0

        @SerializedName("one_month_coins")
        var oneMonthCoins: Int = 0

        @SerializedName("one_week_coins")
        var oneWeekCoins: Int = 0

        @SerializedName("selected")
        var isSelected: Boolean = false
        @SerializedName("duration")
        var purchasedDuration: String? = null
        var fullImageUrl: String = ""
    }

    class EntranceEffect : Serializable {
        @SerializedName("_id")
        var id: String? = null

        @SerializedName("entrance_effect_title")
        var entranceEffectTitle: String? = null

        @SerializedName("price")
        var price: Double = 0.0

        @SerializedName("entrance_effect_icon")
        var entranceEffectIcon: String? = null

        @SerializedName("entrance_effect_video")
        var entranceEffectVideo: String? = null

        @SerializedName("one_month_price")
        var oneMonthPrice: Double = 0.0

        @SerializedName("one_week_price")
        var oneWeekPrice: Double = 0.0

        @SerializedName("coins")
        var coins: Int = 0

        @SerializedName("one_month_coins")
        var oneMonthCoins: Int = 0

        @SerializedName("one_week_coins")
        var oneWeekCoins: Int = 0

        @SerializedName("selected")
        var isSelected: Boolean = false
        @SerializedName("duration")
        var purchasedDuration: String? = null
        var fullVideoUrl: String = ""
        var fullImageUrl: String = ""
    }

    class PremiumColor : Serializable {
        @SerializedName("_id")
        var id: String? = null

        @SerializedName("colour_title")
        var colourTitle: String? = null

        @SerializedName("colour_code")
        var colourCode: List<String>? = null

        @SerializedName("price")
        var price: Double = 0.0

        @SerializedName("one_week_price")
        var oneWeekPrice: Double = 0.0

        @SerializedName("one_month_price")
        var oneMonthPrice: Double = 0.0

        @SerializedName("coins")
        var coins: Int = 0

        @SerializedName("one_week_coins")
        var oneWeekCoins: Int = 0

        @SerializedName("one_month_coins")
        var oneMonthCoins: Int = 0

        @SerializedName("selected")
        var isSelected: Boolean = false
        @SerializedName("duration")
        var purchasedDuration: String? = null
    }

    class VerifyBadge : Serializable {
        @SerializedName("_id")
        var id: String? = null

        @SerializedName("verifytick_title")
        var verifytickTitle: String? = null

        @SerializedName("price")
        var price: Double = 0.0

        @SerializedName("one_week_price")
        var oneWeekPrice: Double = 0.0

        @SerializedName("one_month_price")
        var oneMonthPrice: Double = 0.0

        @SerializedName("verifytick_icon")
        var verifytickIcon: String? = null

        @SerializedName("coins")
        var coins: Int = 0

        @SerializedName("one_week_coins")
        var oneWeekCoins: Int = 0

        @SerializedName("one_month_coins")
        var oneMonthCoins: Int = 0

        @SerializedName("selected")
        var isSelected: Boolean = false
        @SerializedName("duration")
        var purchasedDuration: String? = null
        var fullImageUrl: String = ""
    }

    data class PurchaseItemRequest(
        @SerializedName("item_id") var itemId: String?,
        @SerializedName("user_id") var userId: String?,
        @SerializedName("coins") var coins: Int,
        @SerializedName("type") var type: String?,
        @SerializedName("duration") var duration: String?,
        @SerializedName("color_index") var colorIndex: Int?
    ) : Serializable

    data class PurchaseItemResponse(
        @SerializedName("status") var status: String?,
        @SerializedName("message") var message: String?
    ) : Serializable

    data class SelectItemRequest(
        @SerializedName("item_id") var itemId: String?,
        @SerializedName("user_id") var userId: String?,
        @SerializedName("type") var type: String?,
        @SerializedName("color_index") var colorIndex: Int? = null
    ) : Serializable

    data class SelectItemResponse(
        @SerializedName("status") var status: String?,
        @SerializedName("message") var message: String?
    ) : Serializable
}
