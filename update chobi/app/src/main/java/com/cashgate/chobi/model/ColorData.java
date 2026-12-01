package com.cashgate.chobi.model;

public class ColorData {
    public int id;
    public String title;
    public String colorHex;
    public String gradientStart;
    public String gradientEnd;

    public ColorData(int id, String title, String colorHex, String gradientStart, String gradientEnd) {
        this.id = id;
        this.title = title;
        this.colorHex = colorHex;
        this.gradientStart = gradientStart;
        this.gradientEnd = gradientEnd;
    }
}