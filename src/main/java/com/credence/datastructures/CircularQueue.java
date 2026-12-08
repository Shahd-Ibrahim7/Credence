package com.credence.datastructures;

import com.credence.models.TellerRequest;

public class CircularQueue {
    private final TellerRequest[] items;
    private int front;   // index أول عنصر
    private int size;    // عدد العناصر الحالي

    public CircularQueue(int capacity) {
        items = new TellerRequest[capacity];
        front = 0;
        size = 0;
    }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull()  { return size == items.length; }
    public int count()       { return size; }
    public int capacity()    { return items.length; }

    // O(1). مرجّع ترتيب العميل في الطابور (1 = الأول)، أو -1 لو الطابور ممتلئ
    public int enqueue(TellerRequest request) {
        if (isFull()) return -1;
        int rear = (front + size) % items.length;   // هنا الدايرة: لو وصلنا للآخر نرجع للبداية
        items[rear] = request;
        size++;
        return size;
    }

    // O(1). مرجّع null لو الطابور فاضي
    public TellerRequest dequeue() {
        if (isEmpty()) return null;
        TellerRequest request = items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return request;
    }

    // الأول من غير ما نشيله (للـ Dashboard)
    public TellerRequest peek() {
        return isEmpty() ? null : items[front];
    }

    // O(n): هل الحساب ده مستني في الطابور؟ (بيتستخدم في Close account)
    public boolean contains(int accountNo) {
        for (int i = 0; i < size; i++) {
            if (items[(front + i) % items.length].getAccountNo() == accountNo) return true;
        }
        return false;
    }

    // العنصر رقم i من الأول (0 = الأول). هنحتاجه بعدين لحفظ الطابور في MySQL بنفس الترتيب
    public TellerRequest getAt(int i) {
        if (i < 0 || i >= size) return null;
        return items[(front + i) % items.length];
    }

    public void display() {
        if (isEmpty()) {
            System.out.println("No customers waiting.");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.println((i + 1) + ". " + getAt(i));
        }
    }
}