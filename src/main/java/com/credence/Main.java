package com.credence;

import com.credence.ui.console.AdminConsole;
import com.credence.ui.console.ConsoleApp;
import com.credence.ui.console.CustomerConsole;
import com.credence.utils.InputReader;

public class Main {
    public static void main(String[] args) {
        AppContext ctx = AppContext.start();
        System.out.println(ctx.startupMessage());

        InputReader reader = new InputReader();
        AdminConsole admin = new AdminConsole(ctx.accounts(), ctx.teller(),
                ctx.transactions(), ctx.dashboard(), reader);
        CustomerConsole customer = new CustomerConsole(ctx.accounts(), ctx.teller(),
                ctx.transactions(), reader);

        new ConsoleApp(reader, admin, customer).run();
    }
}