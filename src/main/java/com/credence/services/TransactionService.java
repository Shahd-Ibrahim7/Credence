package com.credence.services;

import com.credence.models.Account;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;

public class TransactionService {

    public record UndoResult(Transaction transaction, long newBalance) {}

    // comparisons = عدد المقارنات في الـ Binary Search (Screen 12)
    public record SearchResult(Transaction transaction, int comparisons) {}

    private final BankState state;

    public TransactionService(BankState state) {
        this.state = state;
    }

    // مرجّع null لو مفيش حاجة تتلغي (Nothing to undo)
    public UndoResult undoLast() {
        Transaction t = state.getUndoStack().peek();
        if (t == null) return null;

        Account account = state.getAccounts().find(t.getAccountNo());

        // بنعكس العملية. الـ Stack بيضمن إن كل العمليات الأحدث اتلغت قبل كده،
        // فسحب مبلغ إيداع ملغي مش هيقدر يدّي رصيد سالب
        if (t.getType() == TransactionType.DEPOSIT) {
            account.withdraw(t.getAmount());
        } else {
            account.deposit(t.getAmount());
        }

        state.getUndoStack().pop();
        t.markReversed();
        state.saveChanges();
        return new UndoResult(t, account.getBalance());
    }

    public SearchResult findByTransactionNo(int transactionNo) {
        Transaction t = state.getLog().findByTransactionNo(transactionNo);
        return new SearchResult(t, state.getLog().getLastComparisons());
    }

    public Transaction[] findByAccountNo(int accountNo) {
        return state.getLog().findByAccountNo(accountNo);
    }

    // For the GUI: the undo history, newest (top of the stack) first
    public Transaction[] getUndoHistory() {
        int n = state.getUndoStack().count();
        Transaction[] result = new Transaction[n];
        for (int i = 0; i < n; i++) {
            result[i] = state.getUndoStack().getAt(n - 1 - i);
        }
        return result;
    }
}
