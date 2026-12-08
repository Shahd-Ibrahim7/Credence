package com.credence.tests;

import com.credence.datastructures.TransactionLog;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;

public class TransactionLogTest {
    public static void main(String[] args) {
        TransactionLog log = new TransactionLog(7);

        log.add(new Transaction(1001, 5001, TransactionType.DEPOSIT, 100));
        log.add(new Transaction(1002, 5002, TransactionType.WITHDRAW, 50));
        log.add(new Transaction(1003, 5001, TransactionType.DEPOSIT, 200));
        log.add(new Transaction(1004, 5003, TransactionType.DEPOSIT, 10));
        log.add(new Transaction(1005, 5001, TransactionType.WITHDRAW, 30));
        log.add(new Transaction(1006, 5002, TransactionType.DEPOSIT, 70));
        log.add(new Transaction(1007, 5003, TransactionType.WITHDRAW, 5));
        System.out.println("add 1008: " + log.add(new Transaction(1008, 5001, TransactionType.DEPOSIT, 1)));   // false (ممتلئ)
        log.display();

        Transaction t = log.findByTransactionNo(1003);
        t.markReversed();   // زي ما الـ Undo هيعمل
        System.out.println("found: " + t + " | comparisons = " + log.getLastComparisons());

        System.out.println("search 1005: " + log.findByTransactionNo(1005) + " | comparisons = " + log.getLastComparisons());
        System.out.println("search 1001: " + log.findByTransactionNo(1001) + " | comparisons = " + log.getLastComparisons());
        System.out.println("search 1004: " + log.findByTransactionNo(1004) + " | comparisons = " + log.getLastComparisons());
        System.out.println("search 1099: " + log.findByTransactionNo(1099) + " | comparisons = " + log.getLastComparisons());

        Transaction[] byAcc = log.findByAccountNo(5001);
        System.out.println("account 5001 has " + byAcc.length + " transactions:");
        for (int i = 0; i < byAcc.length; i++) System.out.println("  " + byAcc[i]);
        System.out.println("account 9999 has " + log.findByAccountNo(9999).length + " transactions");

        System.out.println("count = " + log.count() + " | reversed = " + log.countReversed());
    }
}