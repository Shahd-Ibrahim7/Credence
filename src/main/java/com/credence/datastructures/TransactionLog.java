package com.credence.datastructures;

import com.credence.models.Transaction;
import com.credence.models.TransactionStatus;

public class TransactionLog {
    private final Transaction[] items;
    private int size;
    private int lastComparisons;   // عدد المقارنات في آخر Binary Search

    public TransactionLog(int capacity) {
        items = new Transaction[capacity];
        size = 0;
        lastComparisons = 0;
    }

    public boolean isFull()  { return size == items.length; }
    public int count()       { return size; }
    public int capacity()    { return items.length; }
    public int getLastComparisons() { return lastComparisons; }

    // O(1). الإضافة دايمًا في الآخر، وأرقام المعاملات بتزيد فالـ Array بيفضل مرتب
    // مرجّع false لو الـ Log ممتلئ
    public boolean add(Transaction t) {
        if (isFull()) return false;
        items[size++] = t;
        return true;
    }

    // Binary Search بـ transaction number: O(log n)
    // بيعدّ كل خانة بنفحصها كمقارنة واحدة. مرجّع null لو مش موجود
    public Transaction findByTransactionNo(int transactionNo) {
        lastComparisons = 0;
        int low = 0;
        int high = size - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            lastComparisons++;
            int midNo = items[mid].getTransactionNo();
            if (midNo == transactionNo) return items[mid];
            if (midNo < transactionNo) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    // Linear Search بـ account number: O(n)
    // لازم خطي لأن الـ Array مرتب بـ transaction number مش بـ account number
    // مرجّع Array بحجم النتائج بالظبط (طوله 0 لو مفيش نتائج)
    public Transaction[] findByAccountNo(int accountNo) {
        int matches = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].getAccountNo() == accountNo) matches++;
        }
        Transaction[] result = new Transaction[matches];
        int k = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].getAccountNo() == accountNo) result[k++] = items[i];
        }
        return result;
    }

    public int countReversed() {
        int n = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].getStatus() == TransactionStatus.REVERSED) n++;
        }
        return n;
    }

    // للـ Persistence بعدين
    public Transaction getAt(int i) {
        if (i < 0 || i >= size) return null;
        return items[i];
    }

    public void display() {
        if (size == 0) {
            System.out.println("No transactions.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.println(items[i]);
        }
    }
}