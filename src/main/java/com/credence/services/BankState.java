package com.credence.services;

import com.credence.constants.BankConstants;
import com.credence.datastructures.AccountLinkedList;
import com.credence.datastructures.CircularQueue;
import com.credence.datastructures.TransactionLog;
import com.credence.datastructures.UndoStack;

// حالة البنك كلها في مكان واحد: الـ Structures الأربعة + العدّادات
public class BankState {
    private final AccountLinkedList accounts = new AccountLinkedList();
    private final CircularQueue tellerLine = new CircularQueue(BankConstants.TELLER_LINE_CAPACITY);
    private final UndoStack undoStack = new UndoStack(BankConstants.UNDO_STACK_CAPACITY);
    private final TransactionLog log = new TransactionLog(BankConstants.TRANSACTION_LOG_CAPACITY);

    // العدّادات منفصلة عن الـ Linked List عشان أرقام الحسابات ما تتكررش حتى لو الحساب اتقفل
    private int nextAccountNo = BankConstants.FIRST_ACCOUNT_NO;
    private int nextTransactionNo = BankConstants.FIRST_TRANSACTION_NO;

    public AccountLinkedList getAccounts() { return accounts; }
    public CircularQueue getTellerLine()   { return tellerLine; }
    public UndoStack getUndoStack()        { return undoStack; }
    public TransactionLog getLog()         { return log; }

    // بياخد الرقم الحالي ويزوّد العدّاد
    public int takeNextAccountNo()     { return nextAccountNo++; }
    public int takeNextTransactionNo() { return nextTransactionNo++; }

    // للـ Persistence: لما نسترجع العدّادات من MySQL
    public int getNextAccountNo()                  { return nextAccountNo; }
    public int getNextTransactionNo()              { return nextTransactionNo; }
    public void setNextAccountNo(int n)            { nextAccountNo = n; }
    public void setNextTransactionNo(int n)        { nextTransactionNo = n; }

        // الافتراضي: مفيش حفظ (عشان الاختبارات القديمة تفضل شغالة)
    private StatePersistence persistence = state -> { };

    public void setPersistence(StatePersistence persistence) {
        this.persistence = persistence;
    }

    public void saveChanges() {
        persistence.save(this);
    }
}