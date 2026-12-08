package com.credence.ui.console;


import com.credence.models.Account;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;
import com.credence.services.AccountService;
import com.credence.services.TellerService;
import com.credence.services.TransactionService;
import com.credence.utils.ConsoleUtils;
import com.credence.utils.InputReader;

public class CustomerConsole {
    private final AccountService accounts;
    private final TellerService teller;
    private final TransactionService transactions;
    private final InputReader reader;

    public CustomerConsole(AccountService accounts, TellerService teller,
                           TransactionService transactions, InputReader reader) {
        this.accounts = accounts;
        this.teller = teller;
        this.transactions = transactions;
        this.reader = reader;
    }

    // Screen 9
    public void run() {
        while (true) {
            ConsoleUtils.header("Customer Menu");
            System.out.println("1. Join the teller line");
            System.out.println("2. Check balance");
            System.out.println("3. Find transaction");
            System.out.println("4. Back");
            int choice = reader.readChoice("Enter your choice: ");
            switch (choice) {
                case 1 -> joinLine();
                case 2 -> checkBalance();
                case 3 -> findTransaction();
                case 4 -> { return; }
                default -> {
                    System.out.println("Invalid choice");
                    reader.pause();
                }
            }
        }
    }

    // Screen 10
    private void joinLine() {
        do {
            ConsoleUtils.header("Join the Teller Line");
            int no = reader.readNumber("Enter account number: ", "account number");
            if (accounts.findAccount(no) == null) {
                System.out.println("Account not found");
                continue;   // بيروح لشرط while (سؤال 1 أو 0)
            }
            TransactionType type = readType();
            long amount = reader.readAmount("Enter amount: ");

            TellerService.JoinResult r = teller.joinLine(no, type, amount);
            switch (r.status()) {
                case QUEUED -> System.out.println("Request accepted. Your position in the line: " + r.position());
                case LINE_FULL -> System.out.println("Line is full. Please come back later.");
                case ACCOUNT_NOT_FOUND -> System.out.println("Account not found");
                case INVALID_AMOUNT -> System.out.println("Invalid amount");
            }
        } while (reader.askContinue("Enter 1 to continue, 0 to go back: "));
    }

    private TransactionType readType() {
        while (true) {
            int c = reader.readChoice("Enter 1 for Deposit or 2 for Withdraw: ");
            if (c == 1) return TransactionType.DEPOSIT;
            if (c == 2) return TransactionType.WITHDRAW;
            System.out.println("Invalid choice");
        }
    }

    // Screen 11
    private void checkBalance() {
        ConsoleUtils.header("Check Balance");
        int no = reader.readNumber("Enter account number: ", "account number");
        Account acc = accounts.findAccount(no);
        if (acc == null) {
            System.out.println("Account not found");
        } else {
            System.out.println("Holder name : " + acc.getHolderName());
            System.out.println("Balance     : " + acc.getBalance());
        }
        reader.pause();
    }

    // Screen 12
    private void findTransaction() {
        ConsoleUtils.header("Find Transaction");
        System.out.println("1. Search by account number");
        System.out.println("2. Search by transaction number");
        int choice = reader.readChoice("Enter your choice: ");
        switch (choice) {
            case 1 -> searchByAccount();
            case 2 -> searchByTransactionNo();
            default -> System.out.println("Invalid choice");
        }
        reader.pause();
    }

    private void searchByAccount() {
        int no = reader.readNumber("Enter account number: ", "account number");
        Transaction[] found = transactions.findByAccountNo(no);
        if (found.length == 0) {
            System.out.println("Not found");
            return;
        }
        for (Transaction t : found) {
            System.out.println(t);
        }
    }

    private void searchByTransactionNo() {
        int no = reader.readNumber("Enter transaction number: ", "transaction number");
        TransactionService.SearchResult r = transactions.findByTransactionNo(no);
        if (r.transaction() == null) {
            System.out.println("Not found");
        } else {
            System.out.println(r.transaction());
        }
        System.out.println("Comparisons: " + r.comparisons());
    }
}