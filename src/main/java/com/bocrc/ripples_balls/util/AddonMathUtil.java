package com.bocrc.ripples_balls.util;

public class AddonMathUtil {
    public static double approximatelyCompare(double a, double b, double approximation) {
        if (a != b) {
            if (Math.abs(a - b) > approximation) {
                return b - a;
            }
        }
        return 0.0;
    }
}
