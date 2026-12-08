package com.credence.services;

import com.credence.models.Account;

public class AccountService {

    public enum CloseResult {
        SUCCESS, NOT_FOUND, BALANCE_NOT_ZERO, CUSTOMER_IN_LINE, HAS_UNDOABLE_TRANSACTION
    }

    private final BankState state;

    public AccountService(BankState state) {
        this.state = state;
    }

    // الاسم لازم يكون اتـ validate قبل كده في الـ Menu، ودي حماية إضافية بس
        public Account openAccount(String holderName) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name must not be empty");
        }
        Account account = new Account(state.takeNextAccountNo(), holderName.trim());
        state.getAccounts().add(account);
        state.saveChanges();
        return account;
    }

    // الترتيب بنفس ترتيب الأسباب في الـ PDF (Screen 4)
    public CloseResult closeAccount(int accountNo) {
        Account account = state.getAccounts().find(accountNo);
        if (account == null)                          return CloseResult.NOT_FOUND;
        if (account.getBalance() != 0)                return CloseResult.BALANCE_NOT_ZERO;
        if (state.getTellerLine().contains(accountNo)) return CloseResult.CUSTOMER_IN_LINE;
        if (state.getUndoStack().contains(accountNo))  return CloseResult.HAS_UNDOABLE_TRANSACTION;

        state.getAccounts().remove(accountNo);
        state.saveChanges();
        return CloseResult.SUCCESS;
    }

    public Account findAccount(int accountNo) {
        return state.getAccounts().find(accountNo);
    }

    public void displayAccounts() {
        state.getAccounts().display();
    }

    // For the GUI: every account in list order (a plain array, no collections)
    public Account[] getAllAccounts() {
        return state.getAccounts().toArray();
    }
}
