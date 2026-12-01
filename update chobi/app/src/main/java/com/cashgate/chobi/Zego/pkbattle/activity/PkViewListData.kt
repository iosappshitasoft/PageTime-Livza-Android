package com.cashgate.chobi.Zego.pkbattle.activity

import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKService
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKUser
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails

data class PkViewListData(
    val ZegoUserData: PKUser,
    val pusherData: StreamDetails
)
