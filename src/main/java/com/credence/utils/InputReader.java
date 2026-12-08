package com.credence.utils;

import com.credence.constants.BankConstants;
import java.util.Scanner;

public class InputReader {
    private final Scanner scanner = new Scanner(System.in);

    public String readLine(String prompt) {
        System.out.print(prompt);
        // لو الـ input اتقفل (Ctrl+Z) نخرج بهدوء بدل ما يحصل كراش
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    // اختيار من Menu: مرجّع الرقم، أو -1 لو المدخل مش رقم. الـ Menu هو اللي يقرر لو الرقم في النطاق
    public int readChoice(String prompt) {
        long v = Validator.parseWholeNumber(readLine(prompt));
        return (v < 0 || v > 999) ? -1 : (int) v;
    }

    public void pause() {
        readLine("Press Enter to continue...");
    }

    // رقم حساب أو رقم معاملة: بيكرر السؤال لحد ما يتدخل رقم صحيح
    public int readNumber(String prompt, String what) {
        while (true) {
            long v = Validator.parseWholeNumber(readLine(prompt));
            if (v >= 0 && v <= 999_999_999L) return (int) v;
            System.out.println("Invalid input. Please enter a valid " + what + " (digits only).");
        }
    }

    public long readAmount(String prompt) {
        while (true) {
            long v = Validator.parseWholeNumber(readLine(prompt));
            if (Validator.isValidAmount(v)) return v;
            System.out.println("Invalid amount. Enter a positive whole number (max "
                    + BankConstants.MAX_AMOUNT + ").");
        }
    }

    public String readName(String prompt) {
        while (true) {
            String name = readLine(prompt);
            if (Validator.isValidName(name)) return name;
            System.out.println("Invalid name. Use letters only (2 to 30 characters).");
        }
    }

    // 1 = كمّل، 0 = وقّف
    public boolean askContinue(String prompt) {
        while (true) {
            int c = readChoice(prompt);
            if (c == 1) return true;
            if (c == 0) return false;
            System.out.println("Invalid choice");
        }
    }
}