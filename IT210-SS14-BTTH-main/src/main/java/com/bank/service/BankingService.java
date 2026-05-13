package com.bank.service;

import com.bank.entity.Account;
import com.bank.entity.TransactionLog;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class BankingService {

    @Autowired
    private SessionFactory sessionFactory;

    public void transferMoney(Long fromId, Long toId, double amount, boolean simulateError) throws Exception {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Account fromAccount = session.get(Account.class, fromId);
            Account toAccount = session.get(Account.class, toId);

            if (fromAccount == null || toAccount == null) {
                throw new Exception("Tài khoản không tồn tại!");
            }
            if (fromAccount.getBalance() < amount) {
                throw new Exception("Số dư không đủ!");
            }

            fromAccount.setBalance(fromAccount.getBalance() - amount);
            session.update(fromAccount);

            if (simulateError) {
                throw new Exception("Lỗi mạng đột ngột! Dữ liệu sẽ bị Rollback.");
            }

            toAccount.setBalance(toAccount.getBalance() + amount);
            session.update(toAccount);

            TransactionLog log = new TransactionLog(null, fromId, toId, amount, "SUCCESS", LocalDateTime.now());
            session.save(log);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
}