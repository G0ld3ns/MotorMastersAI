package com.motormasters.MotorMastersAI.utils;

public class PriceUtils {

    public static int roundToNearest10(int price) {
        return (int) (Math.round(price / 10.0) * 10);
    }

    public static int nonNegative(Integer value) {
        if (value == null) {
            return 0;
        }
        return Math.max(0, value);
    }
}
