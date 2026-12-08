package com.credence.tests;

import com.credence.database.DatabaseConnection;
import com.credence.database.DatabaseInitializer;
import com.credence.models.TransactionType;
import com.credence.services.AccountService;
import com.credence.services.BankState;
import com.credence.services.PersistenceService;
import com.credence.services.TellerService;
import com.credence.services.TransactionService;
import java.sql.Connection;
import java.sql.Statement;

public class PersistenceTest {

    public static void main(String[] args) throws Exception {
        clearTables();

        System.out.println("=== run 1 ===");
        PersistenceService p1 = new PersistenceService();
        BankState s1 = p1.load();
        if (s1 == null) {
            System.out.println("load failed: " + p1.getLoadError());
            return;
        }
        s1.setPersistence(p1);
        AccountService acc1 = new AccountService(s1);
        TellerService teller1 = new TellerService(s1);
        TransactionService tx1 = new TransactionService(s1);

        acc1.openAccount("Shahd");   // 5001
        acc1.openAccount("Sara");    // 5002
        acc1.openAccount("Omar");    // 5003
        teller1.joinLine(5001, TransactionType.DEPOSIT, 500);
        teller1.joinLine(5001, TransactionType.DEPOSIT, 200);
        teller1.joinLine(5002, TransactionType.WITHDRAW, 100);
        teller1.serveNext();   // #1001
        teller1.serveNext();   // #1002
        tx1.undoLast();        // بيلغي #1002
        teller1.joinLine(5003, TransactionType.DEPOSIT, 30);
        int temp = acc1.openAccount("Temp").getAccountNo();   // 5004
        System.out.println("close temp: " + acc1.closeAccount(temp));
        dump(s1);

        System.out.println("=== run 2 (after restart) ===");
        PersistenceService p2 = new PersistenceService();
        BankState s2 = p2.load();
        s2.setPersistence(p2);
        dump(s2);
        AccountService acc2 = new AccountService(s2);
        TellerService teller2 = new TellerService(s2);
        TransactionService tx2 = new TransactionService(s2);

        System.out.println("new account: " + acc2.openAccount("Nada").getAccountNo());
        System.out.println("undo: " + tx2.undoLast().transaction());
        show("serve", teller2.serveNext());
        show("serve", teller2.serveNext());

        System.out.println("=== run 3 (after restart) ===");
        BankState s3 = new PersistenceService().load();
        dump(s3);
    }

    private static void show(String label, TellerService.ServeResult r) {
        String s = label + ": " + r.status();
        if (r.transaction() != null) s += " #" + r.transaction().getTransactionNo();
        System.out.println(s);
    }

    private static void dump(BankState s) {
        System.out.println("-- accounts");
        s.getAccounts().display();
        System.out.println("-- queue");
        s.getTellerLine().display();
        System.out.println("-- undo stack");
        s.getUndoStack().display();
        System.out.println("-- log");
        s.getLog().display();
    }

    private static void clearTables() throws Exception {
        DatabaseInitializer.createTables();
        try (Connection c = DatabaseConnection.open(); Statement st = c.createStatement()) {
            String[] tables = {"undo_stack", "teller_queue", "transactions", "accounts", "bank_state"};
            for (String t : tables) {
                st.executeUpdate("DELETE FROM " + t);
            }
        }
    }
}