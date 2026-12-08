package com.credence.services;

// الـ Services بتنادي على ده بعد كل عملية ناجحة، ومتعرفش بتحفظ فين
public interface StatePersistence {
    void save(BankState state);
}