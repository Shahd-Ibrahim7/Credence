package com.credence.models;

public class TellerRequest {
    private final int accountNo;
    private final TransactionType type;
    private final long amount;

    public TellerRequest(int accountNo, TransactionType type, long amount) {
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
    }

    public int getAccountNo()        { return accountNo; }
    public TransactionType getType() { return type; }
    public long getAmount()          { return amount; }

    @Override
    public String toString() {
        return "Account " + accountNo + " | " + type + " | " + amount;
    }
}