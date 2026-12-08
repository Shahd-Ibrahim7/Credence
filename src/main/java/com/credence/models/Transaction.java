package com.credence.models;

public class Transaction {
    private final int transactionNo;
    private final int accountNo;
    private final TransactionType type;
    private final long amount;
    private TransactionStatus status;

    public Transaction(int transactionNo, int accountNo, TransactionType type, long amount) {
        this.transactionNo = transactionNo;
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
        this.status = TransactionStatus.COMPLETED;
    }

    public int getTransactionNo()       { return transactionNo; }
    public int getAccountNo()           { return accountNo; }
    public TransactionType getType()    { return type; }
    public long getAmount()             { return amount; }
    public TransactionStatus getStatus(){ return status; }

    public void markReversed()                    { status = TransactionStatus.REVERSED; }
    public void setStatus(TransactionStatus s)    { status = s; }  // للـ Persistence

    @Override
    public String toString() {
        return String.format("#%d | Acc %d | %-8s | %d | %s",
                transactionNo, accountNo, type, amount, status);
    }
}