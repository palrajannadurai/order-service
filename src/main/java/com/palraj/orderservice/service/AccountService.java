package com.palraj.orderservice.service;

import com.palraj.orderservice.common.exception.ResourceNotFoundException;
import com.palraj.orderservice.dto.WithdrawRequest;
import com.palraj.orderservice.models.Account;
import com.palraj.orderservice.repository.AccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;

    @Transactional
    public Account withdraw(Long accountId, WithdrawRequest req) {
        Account account = accountRepository.findById(accountId).
                orElseThrow(() -> new ResourceNotFoundException("No account found with id: " + accountId ));
        /* compareTo() returns an integer:
         * Negative (< 0) : First value is smaller
         * Zero     (== 0): Both values are equal
         * Positive (> 0) : First value is greater
         * */
        if (account.getBalance().compareTo(req.amount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        /* Simulate some business operation */
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        account.setBalance(account.getBalance().subtract(req.amount()));
        /* Hibernate checks @Version when flushing */
        return accountRepository.saveAndFlush(account);
    }

    @Transactional
    public Account withdrawWithPessimisticLock(Long accountId, WithdrawRequest req) {
        Account account = accountRepository.findByIdForUpdate(accountId);
        /* compareTo() returns an integer:
         * Negative (< 0) : First value is smaller
         * Zero     (== 0): Both values are equal
         * Positive (> 0) : First value is greater
         * */
        if (account.getBalance().compareTo(req.amount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }
        /* Simulate some business operation */
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        account.setBalance(account.getBalance().subtract(req.amount()));
        /* Hibernate checks @Version when flushing */
        return accountRepository.saveAndFlush(account);
    }
}
