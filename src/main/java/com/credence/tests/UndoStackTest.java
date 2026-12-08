package com.credence.tests;

import com.credence.datastructures.UndoStack;
import com.credence.models.Transaction;
import com.credence.models.TransactionType;

public class UndoStackTest {
    public static void main(String[] args) {
        UndoStack s = new UndoStack(3);

        System.out.println("push: " + s.push(new Transaction(1001, 5001, TransactionType.DEPOSIT, 100)));   // true
        System.out.println("push: " + s.push(new Transaction(1002, 5002, TransactionType.WITHDRAW, 50)));   // true
        System.out.println("push: " + s.push(new Transaction(1003, 5001, TransactionType.DEPOSIT, 200)));   // true
        System.out.println("push: " + s.push(new Transaction(1004, 5003, TransactionType.DEPOSIT, 10)));    // false (ممتلئ)
        s.display();

        System.out.println("contains 5002? " + s.contains(5002));   // true
        System.out.println("contains 5009? " + s.contains(5009));   // false
        System.out.println("peek: " + s.peek());                    // 1003

        System.out.println("pop: " + s.pop());                      // 1003
        System.out.println("pop: " + s.pop());                      // 1002
        System.out.println("contains 5002? " + s.contains(5002));   // false
        System.out.println("count = " + s.count());                // 1
        s.pop();
        System.out.println("pop on empty: " + s.pop());             // null
    }
}