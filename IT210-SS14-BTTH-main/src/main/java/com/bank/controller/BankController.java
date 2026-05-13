package com.bank.controller;

import com.bank.service.BankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BankController {

    @Autowired
    private BankingService bankingService;

    @GetMapping("/transfer")
    public String showTransferForm() {
        return "transfer";
    }

    @PostMapping("/transfer")
    public String processTransfer(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam double amount,
            @RequestParam(defaultValue = "false") boolean simulateError,
            Model model) {

        try {
            bankingService.transferMoney(fromAccountId, toAccountId, amount, simulateError);
            model.addAttribute("message", "Chuyển khoản thành công!");
            model.addAttribute("messageType", "success");
        } catch (Exception e) {
            model.addAttribute("message", "Giao dịch thất bại: " + e.getMessage());
            model.addAttribute("messageType", "error");
        }
        return "transfer";
    }
}