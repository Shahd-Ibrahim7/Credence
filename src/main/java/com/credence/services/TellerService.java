package com.credence.services;

import com.credence.constants.BankConstants;
import com.credence.datastructures.CircularQueue;
import com.credence.models.Account;
import com.credence.models.TellerRequest;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;


public class TellerService {

    public enum JoinStatus { QUEUED, LINE_FULL, ACCOUNT_NOT_FOUND, INVALID_AMOUNT }

    // position = ترتيب العميل في الطابور (0 لو ما دخلش)
    public record JoinResult(JoinStatus status, int position) {}

    public enum ServeStatus {
        SERVED, INSUFFICIENT_BALANCE, NO_CUSTOMERS, UNDO_HISTORY_FULL, LOG_FULL
    }

    // request = العميل اللي اتخدم (null لو مفيش عملاء)
    // transaction = المعاملة (null لو الطلب اترفض)
    // newBalance = رصيد الحساب بعد العملية
    public record ServeResult(ServeStatus status, TellerRequest request,
                              Transaction transaction, long newBalance) {}

    private final BankState state;

    public TellerService(BankState state) {
        this.state = state;
    }

    public JoinResult joinLine(int accountNo, TransactionType type, long amount) {
        if (state.getAccounts().find(accountNo) == null) {
            return new JoinResult(JoinStatus.ACCOUNT_NOT_FOUND, 0);
        }
        if (amount <= 0 || amount > BankConstants.MAX_AMOUNT) {
            return new JoinResult(JoinStatus.INVALID_AMOUNT, 0);
        }
        if (state.getTellerLine().isFull()) {
            return new JoinResult(JoinStatus.LINE_FULL, 0);
        }
        int position = state.getTellerLine().enqueue(new TellerRequest(accountNo, type, amount));
        state.saveChanges();
        return new JoinResult(JoinStatus.QUEUED, position);
    }

    public ServeResult serveNext() {
        TellerRequest next = state.getTellerLine().peek();
        if (next == null) {
            return new ServeResult(ServeStatus.NO_CUSTOMERS, null, null, 0);
        }

        // الحساب موجود دايمًا لأن closeAccount بيرفض قفل حساب مستني في الطابور
        Account account = state.getAccounts().find(next.getAccountNo());

        // مشاكل من ناحية البنك: العميل يفضل في أول الطابور ومفيش حاجة بتتغير
        if (state.getUndoStack().isFull()) {
            return new ServeResult(ServeStatus.UNDO_HISTORY_FULL, next, null, account.getBalance());
        }
        if (state.getLog().isFull()) {
            return new ServeResult(ServeStatus.LOG_FULL, next, null, account.getBalance());
        }

        // من هنا الطلب بيتعالج: العميل بيخرج من الطابور سواء نجح أو اترفض
                state.getTellerLine().dequeue();

        if (next.getType() == TransactionType.WITHDRAW) {
            if (!account.withdraw(next.getAmount())) {
                state.saveChanges();   // الطابور اتغيّر (العميل خرج)، فلازم يتحفظ
                return new ServeResult(ServeStatus.INSUFFICIENT_BALANCE, next, null, account.getBalance());
            }
        } else {
            account.deposit(next.getAmount());
        }

        Transaction transaction = new Transaction(
                state.takeNextTransactionNo(), next.getAccountNo(), next.getType(), next.getAmount());
        state.getLog().add(transaction);
        state.getUndoStack().push(transaction);
        state.saveChanges();

        return new ServeResult(ServeStatus.SERVED, next, transaction, account.getBalance());
    }

        // للعرض في الـ GUI: الطلبات المنتظرة بالترتيب (من غير ما نغيّر الطابور)
    public TellerRequest[] getWaitingRequests() {
        CircularQueue line = state.getTellerLine();
        TellerRequest[] result = new TellerRequest[line.count()];
        for (int i = 0; i < result.length; i++) {
            result[i] = line.getAt(i);
        }
        return result;
    } 
}