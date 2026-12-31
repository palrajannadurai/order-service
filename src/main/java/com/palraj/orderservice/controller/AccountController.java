package com.palraj.orderservice.controller;

import com.palraj.orderservice.dto.WithdrawRequest;
import com.palraj.orderservice.models.Account;
import com.palraj.orderservice.service.AccountService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @RequestBody  WithdrawRequest withdrawRequest) {
        return accountService.withdraw(id, withdrawRequest);
    }

    @PostMapping("/{id}/withdraw-pessimistic")
    public Account withdrawPessimistic(@PathVariable Long id, @RequestBody  WithdrawRequest withdrawRequest) {
        return accountService.withdrawWithPessimisticLock(id, withdrawRequest);
    }
}
