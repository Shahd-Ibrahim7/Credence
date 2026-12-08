package com.credence.utils;

public final class ConsoleUtils {
    private ConsoleUtils() {}

    public static void header(String title) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + title);
        System.out.println("==================================================");
    }
}