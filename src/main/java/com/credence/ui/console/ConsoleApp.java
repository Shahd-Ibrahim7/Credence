package com.credence.ui.console;


import com.credence.utils.ConsoleUtils;
import com.credence.utils.InputReader;

public class ConsoleApp {
    private final InputReader reader;
    private final AdminConsole admin;
    private final CustomerConsole customer;

    public ConsoleApp(InputReader reader, AdminConsole admin, CustomerConsole customer) {
        this.reader = reader;
        this.admin = admin;
        this.customer = customer;
    }

    public void run() {
        while (true) {
            ConsoleUtils.header("CREDENCE  |  Bank Branch System");
            System.out.println("1. Admin");
            System.out.println("2. Customer");
            System.out.println("3. Exit");
            int choice = reader.readChoice("Enter your choice: ");
            switch (choice) {
                case 1 -> admin.run();
                case 2 -> customer.run();
                case 3 -> {
                    System.out.println("Thank you for banking with Credence. Goodbye!");
                    return;
                }
                default -> {
                    System.out.println("Invalid choice");
                    reader.pause();
                }
            }
        }
    }
}