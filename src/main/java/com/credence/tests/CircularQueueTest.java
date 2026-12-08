package com.credence.tests;

import com.credence.datastructures.CircularQueue;
import com.credence.models.TellerRequest;
import com.credence.models.TransactionType;

public class CircularQueueTest {
    public static void main(String[] args) {
        CircularQueue q = new CircularQueue(3);

        System.out.println("pos: " + q.enqueue(new TellerRequest(5001, TransactionType.DEPOSIT, 100)));   // 1
        System.out.println("pos: " + q.enqueue(new TellerRequest(5002, TransactionType.WITHDRAW, 50)));   // 2
        System.out.println("pos: " + q.enqueue(new TellerRequest(5003, TransactionType.DEPOSIT, 200)));   // 3
        System.out.println("full: " + q.enqueue(new TellerRequest(5004, TransactionType.DEPOSIT, 10)));   // -1
        q.display();

        System.out.println("served: " + q.dequeue());   // 5001
        System.out.println("pos: " + q.enqueue(new TellerRequest(5004, TransactionType.DEPOSIT, 10)));    // 3 (لفّة الدايرة)
        System.out.println("contains 5001? " + q.contains(5001));   // false
        System.out.println("contains 5004? " + q.contains(5004));   // true
        q.display();   // 5002 ثم 5003 ثم 5004
        System.out.println("count = " + q.count());   // 3
    }
}