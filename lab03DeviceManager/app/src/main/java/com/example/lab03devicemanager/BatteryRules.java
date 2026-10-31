package com.example.lab03devicemanager;

public class BatteryRules {
    public static String category(int battery) {
        if (battery < 0 || battery > 100) {
            return "Invalid";
        }
        if (battery <= 24) {
            return "Low";
        }
        if (battery <= 79) {
            return "Normal";
        }
        return "High";
    }
}
