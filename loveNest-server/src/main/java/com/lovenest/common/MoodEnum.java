package com.lovenest.common;

public enum MoodEnum {
    HAPPY("happy", "#FF6B6B"),
    TOUCHED("touched", "#FFB347"),
    MISS("miss", "#74B9FF"),
    LOVE("love", "#FF6B9D"),
    SWEET("sweet", "#FDCB6E"),
    NORMAL("normal", "#A29BFE");

    private final String code;
    private final String color;

    MoodEnum(String code, String color) {
        this.code = code;
        this.color = color;
    }

    public String getCode() { return code; }
    public String getColor() { return color; }

    public static String getColorByCode(String code) {
        for (MoodEnum mood : values()) {
            if (mood.code.equals(code)) return mood.color;
        }
        return NORMAL.color;
    }
}
