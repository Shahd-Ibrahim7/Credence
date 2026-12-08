package com.credence.constants;

public final class BankConstants {
    private BankConstants() {}

    public static final int TELLER_LINE_CAPACITY = 3;
    public static final int UNDO_STACK_CAPACITY = 20;
    public static final int TRANSACTION_LOG_CAPACITY = 100;
    public static final int FIRST_ACCOUNT_NO = 5001;
    public static final int FIRST_TRANSACTION_NO = 1001;
    public static final long MAX_AMOUNT = 1_000_000_000L;
}

