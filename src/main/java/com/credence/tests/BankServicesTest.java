package com.credence.tests;

import com.credence.models.Account;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;
import com.credence.services.AccountService;
import com.credence.services.BankState;
import com.credence.services.DashboardService;
import com.credence.services.TellerService;
import com.credence.services.TransactionService;

public class BankServicesTest {

    public static void main(String[] args) {
        basicScenario();
        System.out.println("-----");
        undoFullScenario();
    }

    private static void basicScenario() {
        BankState state = new BankState();
        AccountService accounts = new AccountService(state);
        TellerService teller = new TellerService(state);
        TransactionService transactions = new TransactionService(state);
        DashboardService dashboard = new DashboardService(state);

        Account a = accounts.openAccount("Shahd");
        Account b = accounts.openAccount("Sara");
        System.out.println("opened: " + a.getAccountNo() + ", " + b.getAccountNo());

        System.out.println("join 5001: " + teller.joinLine(5001, TransactionType.DEPOSIT, 500));
        System.out.println("join 5002: " + teller.joinLine(5002, TransactionType.WITHDRAW, 100));
        System.out.println("join 5009: " + teller.joinLine(5009, TransactionType.DEPOSIT, 10));
        System.out.println("join amount 0: " + teller.joinLine(5001, TransactionType.DEPOSIT, 0));
        System.out.println("join 5001 again: " + teller.joinLine(5001, TransactionType.DEPOSIT, 50));
        System.out.println("join when full: " + teller.joinLine(5002, TransactionType.DEPOSIT, 5));

        System.out.println("close 5001: " + accounts.closeAccount(5001));
        System.out.println("close 5009: " + accounts.closeAccount(5009));

        showServe("serve 1", teller.serveNext());
        showServe("serve 2", teller.serveNext());
        showServe("serve 3", teller.serveNext());
        showServe("serve 4", teller.serveNext());

        DashboardService.DashboardStats d = dashboard.getStats();
        System.out.println("dashboard: accounts=" + d.accounts() + " money=" + d.totalMoney()
                + " waiting=" + d.customersWaiting() + " undo=" + d.undoSize()
                + " transactions=" + d.totalTransactions() + " reversed=" + d.reversedTransactions());

        showUndo(transactions.undoLast());
        System.out.println("close 5001: " + accounts.closeAccount(5001));
        System.out.println("close 5002: " + accounts.closeAccount(5002));
        System.out.println("reopened: " + accounts.openAccount("Omar").getAccountNo());

        showUndo(transactions.undoLast());
        showUndo(transactions.undoLast());
        System.out.println("close 5001: " + accounts.closeAccount(5001));

        TransactionService.SearchResult found = transactions.findByTransactionNo(1002);
        System.out.println("search 1002: " + (found.transaction() != null ? "found" : "not found")
                + ", comparisons=" + found.comparisons());
        TransactionService.SearchResult missing = transactions.findByTransactionNo(1500);
        System.out.println("search 1500: " + (missing.transaction() != null ? "found" : "not found")
                + ", comparisons=" + missing.comparisons());
        System.out.println("account 5001 has " + transactions.findByAccountNo(5001).length + " transactions");
    }

    private static void undoFullScenario() {
        BankState state = new BankState();
        AccountService accounts = new AccountService(state);
        TellerService teller = new TellerService(state);
        TransactionService transactions = new TransactionService(state);

        accounts.openAccount("Test");   // 5001
        for (int i = 0; i < 20; i++) {
            teller.joinLine(5001, TransactionType.DEPOSIT, 1);
            teller.serveNext();
        }
        System.out.println("undo size = " + state.getUndoStack().count());

        teller.joinLine(5001, TransactionType.DEPOSIT, 1);
        showServe("serve", teller.serveNext());
        System.out.println("still waiting = " + state.getTellerLine().count());

        showUndo(transactions.undoLast());
        showServe("serve", teller.serveNext());
        System.out.println("still waiting = " + state.getTellerLine().count());
    }

    private static void showServe(String label, TellerService.ServeResult r) {
        String s = label + ": " + r.status();
        if (r.request() != null)     s += " | " + r.request() + " | balance=" + r.newBalance();
        if (r.transaction() != null) s += " | txn=#" + r.transaction().getTransactionNo();
        System.out.println(s);
    }

    private static void showUndo(TransactionService.UndoResult r) {
        if (r == null) {
            System.out.println("undo: Nothing to undo");
            return;
        }
        Transaction t = r.transaction();
        System.out.println("undo: " + t + " | balance=" + r.newBalance());
    }
}