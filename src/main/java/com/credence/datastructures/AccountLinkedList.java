package com.credence.datastructures;

import com.credence.models.Account;

public class AccountLinkedList {

    private static class Node {
        Account data;
        Node next;
        Node(Account data) { this.data = data; }
    }

    private Node head;
    private Node tail;
    private int size;

    // إضافة في آخر القائمة: O(1) بفضل الـ tail
    // أرقام الحسابات بتزيد دايمًا فالقائمة هتفضل مرتبة
    public void add(Account account) {
        Node node = new Node(account);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    // بحث خطي: O(n). مرجّع null لو مش موجود
    public Account find(int accountNo) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.getAccountNo() == accountNo) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    // حذف: O(n). مرجّع true لو اتحذف
    public boolean remove(int accountNo) {
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (cur.data.getAccountNo() == accountNo) {
                if (prev == null) head = cur.next;
                else prev.next = cur.next;
                if (cur == tail) tail = prev;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public int count() { return size; }

    public long getTotalBalance() {
        long total = 0;
        Node cur = head;
        while (cur != null) {
            total += cur.data.getBalance();
            cur = cur.next;
        }
        return total;
    }

    public void display() {
        if (head == null) {
            System.out.println("No accounts.");
            return;
        }
        System.out.printf("%-12s %-25s %-10s%n", "Account No", "Holder Name", "Balance");
        Node cur = head;
        while (cur != null) {
            Account a = cur.data;
            System.out.printf("%-12d %-25s %-10d%n",
                    a.getAccountNo(), a.getHolderName(), a.getBalance());
            cur = cur.next;
        }
    }

        // O(n): بيرجّع Array فيها الحسابات بالترتيب (للحفظ في الـ Database)
    public Account[] toArray() {
        Account[] result = new Account[size];
        Node cur = head;
        int i = 0;
        while (cur != null) {
            result[i++] = cur.data;
            cur = cur.next;
        }
        return result;
    }
}