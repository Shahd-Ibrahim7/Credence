package com.credence.models;

public class Account {
    private final int accountNo;
    private final String holderName;
    private long balance;

    public Account(int accountNo, String holderName) {
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.balance = 0;               // الرصيد يبدأ بصفر
    }

    public int getAccountNo()      { return accountNo; }
    public String getHolderName()  { return holderName; }
    public long getBalance()       { return balance; }

    public void deposit(long amount) {
        balance += amount;
    }

    // يرجّع false لو الرصيد مش كفاية (الرصيد ما يبقاش سالب أبدًا)
    public boolean withdraw(long amount) {
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }

    // للـ Persistence لما نرجّع الحساب من MySQL
    public void setBalance(long balance) { this.balance = balance; }
}