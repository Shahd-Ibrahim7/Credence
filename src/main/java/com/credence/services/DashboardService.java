package com.credence.services;

import com.credence.models.TellerRequest;
import com.credence.models.Transaction;

public class DashboardService {

    public record DashboardStats(int accounts, long totalMoney,
                                 int customersWaiting, TellerRequest frontRequest,
                                 int undoSize, Transaction topTransaction,
                                 int totalTransactions, int reversedTransactions) {}

    private final BankState state;

    public DashboardService(BankState state) {
        this.state = state;
    }

    public DashboardStats getStats() {
        return new DashboardStats(
                state.getAccounts().count(),
                state.getAccounts().getTotalBalance(),
                state.getTellerLine().count(),
                state.getTellerLine().peek(),
                state.getUndoStack().count(),
                state.getUndoStack().peek(),
                state.getLog().count(),
                state.getLog().countReversed());
    }
}