package com.cashgate.chobi.Zego.pkbattle.activity;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

public class GunView extends LinearLayout {
    private View HostAbar;
    private View HostBbar;

    public GunView(Context context) {
        super(context);
        init();
    }

    public GunView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GunView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
       /* inflate(getContext(), R.layout.battle_life_bar, this);
        healthBar = findViewById(R.id.healthBar);
        damageBar = findViewById(R.id.damageBar);*/
    }

   /* public void setHealth(int health) {
        int maxHealth = 100; // Set your maximum health value
        int healthBarWidth = health * healthBar.getWidth() / maxHealth;
        healthBar.getLayoutParams().width = healthBarWidth;
        healthBar.requestLayout();
    }

    public void setDamage(int damage) {
        int maxHealth = 100; // Set your maximum health value
        int damageBarWidth = damage * damageBar.getWidth() / maxHealth;
        damageBar.getLayoutParams().width = damageBarWidth;
        damageBar.requestLayout();
    }*/
}

