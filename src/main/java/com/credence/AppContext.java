package com.credence;

import com.credence.services.AccountService;
import com.credence.services.BankState;
import com.credence.services.DashboardService;
import com.credence.services.PersistenceService;
import com.credence.services.TellerService;
import com.credence.services.TransactionService;

// كل الـ Services جاهزة في مكان واحد، والـ Console والـ GUI الاتنين بيستخدموه
public record AppContext(BankState state,
                         AccountService accounts,
                         TellerService teller,
                         TransactionService transactions,
                         DashboardService dashboard,
                         boolean persistent,
                         String startupMessage) {

    public static AppContext start() {
        PersistenceService persistence = new PersistenceService();
        BankState state = persistence.load();
        boolean persistent = state != null;
        String message;

        if (persistent) {
            state.setPersistence(persistence);
            message = "Connected to database. Saved data loaded ("
                    + state.getAccounts().count() + " accounts, "
                    + state.getTellerLine().count() + " waiting, "
                    + state.getLog().count() + " transactions).";
        } else {
            // قاعدة الأمان: من غير تحميل ناجح، مفيش حفظ خالص
            state = new BankState();
            message = "WARNING: database unavailable (" + persistence.getLoadError() + "). "
                    + "Running without saving: all data will be lost when the program closes.";
        }

        return of(state, persistent, message);
    }

    // للاختبارات: حالة جاهزة من غير Database
    public static AppContext of(BankState state, boolean persistent, String message) {
        return new AppContext(state,
                new AccountService(state),
                new TellerService(state),
                new TransactionService(state),
                new DashboardService(state),
                persistent, message);
    }
}
