package com.credence.utils;

import com.credence.constants.BankConstants;
import java.util.regex.Pattern;

public final class Validator {
    private Validator() {}

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 30;

    // حروف (أي لغة) + مسافات ونقطة وشرطة وفاصلة عليا. لازم يبدأ بحرف
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} .'-]*$");

    public static boolean isValidName(String name) {
        if (name == null) return false;
        String n = name.trim();
        return n.length() >= MIN_NAME_LENGTH
                && n.length() <= MAX_NAME_LENGTH
                && NAME.matcher(n).matches();
    }

    // أرقام فقط (لحد 10 خانات). مرجّع -1 لو المدخل مش رقم صحيح
    public static long parseWholeNumber(String text) {
        if (text == null || !text.matches("\\d{1,10}")) return -1;
        return Long.parseLong(text);
    }

    public static boolean isValidAmount(long amount) {
        return amount >= 1 && amount <= BankConstants.MAX_AMOUNT;
    }
}