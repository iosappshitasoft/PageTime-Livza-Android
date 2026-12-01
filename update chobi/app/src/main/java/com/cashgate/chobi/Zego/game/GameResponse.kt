package com.cashgate.chobi.Zego.game

data class GameResponse(
    val code: Int,
    val msg: String,
    val data: List<GameItem>
)

data class GameItem(
    val game_id: Int,
    val name: String,
    val preview_url: String,
    val game_version: String,
    val download_url: String,
    val spin: List<Int>,
    val player: List<Int>,
    val game_mode: List<Int>,
    val game_orientation: Int,
    val design_width: Int,
    val design_height: Int,
    val safe_height: Int,
    val venue_level: List<Int>,
    val sort: Int
)
