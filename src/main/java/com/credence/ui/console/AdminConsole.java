package com.credence.ui.console;

import com.credence.constants.BankConstants;
import com.credence.models.Account;
import com.credence.models.Transaction;
import com.credence.services.AccountService;
import com.credence.services.DashboardService;
import com.credence.services.TellerService;
import com.credence.services.TransactionService;
import com.credence.utils.ConsoleUtils;
import com.credence.utils.InputReader;

public class AdminConsole {
    private final AccountService accounts;
    private final TellerService teller;
    private final TransactionService transactions;
    private final DashboardService dashboard;
    private final InputReader reader;

    public AdminConsole(AccountService accounts, TellerService teller,
                        TransactionService transactions, DashboardService dashboard,
                        InputReader reader) {
        this.accounts = accounts;
        this.teller = teller;
        this.transactions = transactions;
        this.dashboard = dashboard;
        this.reader = reader;
    }

    // Screen 2
    public void run() {
        while (true) {
            ConsoleUtils.header("Admin Menu");
            System.out.println("1. Open account");
            System.out.println("2. Close account");
            System.out.println("3. View accounts");
            System.out.println("4. Serve next customer");
            System.out.println("5. Undo last transaction");
            System.out.println("6. Dashboard");
            System.out.println("7. Back");
            int choice = reader.readChoice("Enter your choice: ");
            switch (choice) {
                case 1 -> openAccount();
                case 2 -> closeAccount();
                case 3 -> viewAccounts();
                case 4 -> serveNext();
                case 5 -> undoLast();
                case 6 -> showDashboard();
                case 7 -> { return; }
                default -> {
                    System.out.println("Invalid choice");
                    reader.pause();
                }
            }
        }
    }

    // Screen 3
    private void openAccount() {
        do {
            ConsoleUtils.header("Open Account");
            String name = reader.readName("Enter holder name: ");
            Account account = accounts.openAccount(name);
            System.out.println("Account opened successfully. Account number: " + account.getAccountNo());
        } while (reader.askContinue("Enter 1 to open another account, 0 to stop: "));
    }

    // Screen 4
    private void closeAccount() {
        do {
            ConsoleUtils.header("Close Account");
            int no = reader.readNumber("Enter account number: ", "account number");
            AccountService.CloseResult result = accounts.closeAccount(no);
            String message = switch (result) {
                case SUCCESS -> "Account " + no + " closed successfully.";
                case NOT_FOUND -> "Account not found";
                case BALANCE_NOT_ZERO -> "Balance is not zero";
                case CUSTOMER_IN_LINE -> "Customer is waiting in the line";
                case HAS_UNDOABLE_TRANSACTION -> "Account has a transaction that can be undone";
            };
            System.out.println(message);
        } while (reader.askContinue("Enter 1 to continue, 0 to stop: "));
    }

    // Screen 5
    private void viewAccounts() {
        ConsoleUtils.header("All Accounts");
        accounts.displayAccounts();
        System.out.println();
        reader.pause();
    }

    // Screen 6
    private void serveNext() {
        ConsoleUtils.header("Serve Next Customer");
        TellerService.ServeResult r = teller.serveNext();

        if (r.request() != null) {
            Account acc = accounts.findAccount(r.request().getAccountNo());
            System.out.println("Now serving: Account " + acc.getAccountNo() + " (" + acc.getHolderName() + ")");
            System.out.println("Request    : " + r.request().getType() + " " + r.request().getAmount());
            System.out.println();
        }

        switch (r.status()) {
            case SERVED -> {
                Transaction t = r.transaction();
                System.out.println("Receipt");
                System.out.println("  Transaction number : #" + t.getTransactionNo());
                System.out.println("  Account            : " + t.getAccountNo());
                System.out.println("  Type               : " + t.getType());
                System.out.println("  Amount             : " + t.getAmount());
                System.out.println("  New balance        : " + r.newBalance());
            }
            case INSUFFICIENT_BALANCE ->
                System.out.println("Insufficient balance (current balance: " + r.newBalance() + ")");
            case NO_CUSTOMERS ->
                System.out.println("No customers waiting");
            case UNDO_HISTORY_FULL ->
                System.out.println("Undo history is full. The customer stays at the front of the line.");
            case LOG_FULL ->
                System.out.println("Transaction log is full. The customer stays at the front of the line.");
        }
        reader.pause();
    }

    // Screen 7
    private void undoLast() {
        ConsoleUtils.header("Undo Last Transaction");
        TransactionService.UndoResult r = transactions.undoLast();
        if (r == null) {
            System.out.println("Nothing to undo");
        } else {
            Transaction t = r.transaction();
            System.out.println("Undone: transaction #" + t.getTransactionNo()
                    + " (" + t.getType() + " " + t.getAmount() + ", account " + t.getAccountNo() + ")");
            System.out.println("New balance: " + r.newBalance());
        }
        reader.pause();
    }

    // Screen 8
    private void showDashboard() {
        ConsoleUtils.header("Dashboard");
        DashboardService.DashboardStats d = dashboard.getStats();

        System.out.println("Accounts           : " + d.accounts());
        System.out.println("Total money        : " + d.totalMoney());

        String front = d.frontRequest() == null ? "" : "  (front account: " + d.frontRequest().getAccountNo() + ")";
        System.out.println("Customers waiting  : " + d.customersWaiting() + front);

        String top = d.topTransaction() == null ? "" : "  (top transaction: #" + d.topTransaction().getTransactionNo() + ")";
        System.out.println("Undo history       : " + d.undoSize() + " / " + BankConstants.UNDO_STACK_CAPACITY + top);

        System.out.println("Transactions       : " + d.totalTransactions());
        System.out.println("Reversed           : " + d.reversedTransactions());
        System.out.println();
        reader.pause();
    }
}