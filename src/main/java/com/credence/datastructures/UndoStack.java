package com.credence.datastructures;

import com.credence.models.Transaction;

public class UndoStack {
    private final Transaction[] items;
    private int top;   // عدد العناصر = index أول مكان فاضي

    public UndoStack(int capacity) {
        items = new Transaction[capacity];
        top = 0;
    }

    public boolean isEmpty() { return top == 0; }
    public boolean isFull()  { return top == items.length; }
    public int count()       { return top; }
    public int capacity()    { return items.length; }

    // O(1). مرجّع false لو الـ Stack ممتلئ (Undo history is full)
    public boolean push(Transaction t) {
        if (isFull()) return false;
        items[top++] = t;
        return true;
    }

    // O(1). مرجّع null لو فاضي (Nothing to undo)
    public Transaction pop() {
        if (isEmpty()) return null;
        Transaction t = items[--top];
        items[top] = null;
        return t;
    }

    // آخر عملية من غير ما نشيلها (للـ Dashboard: top transaction)
    public Transaction peek() {
        return isEmpty() ? null : items[top - 1];
    }

    // O(n): هل الحساب ده ليه عملية في الـ Stack؟ (بيتستخدم في Close account)
    public boolean contains(int accountNo) {
        for (int i = 0; i < top; i++) {
            if (items[i].getAccountNo() == accountNo) return true;
        }
        return false;
    }

    // العنصر رقم i من القاع (0 = الأقدم). هنحتاجه لحفظ الـ Stack في MySQL بنفس الترتيب
    public Transaction getAt(int i) {
        if (i < 0 || i >= top) return null;
        return items[i];
    }

    // بيعرض من الأحدث للأقدم
    public void display() {
        if (isEmpty()) {
            System.out.println("Undo history is empty.");
            return;
        }
        for (int i = top - 1; i >= 0; i--) {
            System.out.println((i == top - 1 ? "TOP -> " : "        ") + items[i]);
        }
    }
}