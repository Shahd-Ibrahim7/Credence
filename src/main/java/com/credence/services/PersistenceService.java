package com.credence.services;

import com.credence.database.DatabaseConnection;
import com.credence.database.DatabaseInitializer;
import com.credence.repositories.AccountRepository;
import com.credence.repositories.BankStateRepository;
import com.credence.repositories.QueueRepository;
import com.credence.repositories.TransactionRepository;
import com.credence.repositories.UndoRepository;
import java.sql.Connection;
import java.sql.SQLException;

public class PersistenceService implements StatePersistence {

    private final AccountRepository accountRepo = new AccountRepository();
    private final TransactionRepository transactionRepo = new TransactionRepository();
    private final QueueRepository queueRepo = new QueueRepository();
    private final UndoRepository undoRepo = new UndoRepository();
    private final BankStateRepository stateRepo = new BankStateRepository();

    private String loadError = null;
    private boolean lastSaveFailed = false;

    public String getLoadError() { return loadError; }

    // بيحمّل الحالة من MySQL ويبني الـ Data Structures بنفس الترتيب
    // مرجّع BankState جاهز، أو null لو التحميل فشل (وساعتها البرنامج يشتغل من غير حفظ)
    public BankState load() {
        try {
            DatabaseInitializer.createTables();
            BankState state = new BankState();
            try (Connection conn = DatabaseConnection.open()) {
                accountRepo.loadInto(conn, state.getAccounts());
                transactionRepo.loadInto(conn, state.getLog());                    // الأول
                undoRepo.loadInto(conn, state.getUndoStack(), state.getLog());     // بعد الـ Log
                queueRepo.loadInto(conn, state.getTellerLine());

                BankStateRepository.Counters c = stateRepo.load(conn);
                if (c != null) {
                    state.setNextAccountNo(c.nextAccountNo());
                    state.setNextTransactionNo(c.nextTransactionNo());
                }
            }
            return state;
        } catch (Exception e) {
            loadError = e.getClass().getSimpleName() + ": " + e.getMessage();
            return null;
        }
    }

    // لقطة كاملة في transaction واحدة
    @Override
    public void save(BankState state) {
        try (Connection conn = DatabaseConnection.open()) {
            conn.setAutoCommit(false);
            try {
                accountRepo.saveAll(conn, state.getAccounts());
                transactionRepo.saveAll(conn, state.getLog());
                undoRepo.saveAll(conn, state.getUndoStack());
                queueRepo.saveAll(conn, state.getTellerLine());
                stateRepo.save(conn, state.getNextAccountNo(), state.getNextTransactionNo());
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
            if (lastSaveFailed) {
                System.out.println("Database connection restored. All data saved.");
                lastSaveFailed = false;
            }
        } catch (SQLException e) {
            // البرنامج يكمل. التحذير بيتطبع مرة واحدة بس
            if (!lastSaveFailed) {
                System.out.println("WARNING: could not save to the database (" + e.getMessage()
                        + "). Will retry after the next operation.");
                lastSaveFailed = true;
            }
        }
    }
}