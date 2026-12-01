package com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect;

import android.graphics.drawable.Drawable;

import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.bean.BeautyAbility;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.bean.BeautyType;


public class BeautyItem {

    public String name;
    public Drawable drawable;
    public BeautyAbility beautyAbility;

    public BeautyItem(String name, Drawable drawable, BeautyType beautyType) {
        this.name = name;
        this.drawable = drawable;
        this.beautyAbility = ZEGOSDKManager.getInstance().effectsService.getBeautyAbility(beautyType);
    }
}
