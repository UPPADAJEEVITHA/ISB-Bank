package com.simulati.bankapp.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.simulati.bankapp.model.Account;
import com.simulati.bankapp.model.ReportSummary;
import com.simulati.bankapp.repository.AccountRepository;
import com.simulati.bankapp.service.BankService;
@RestController
@RequestMapping("/api/accounts")
public class BankRestController {
    @Autowired private BankService service;
    @Autowired private AccountRepository repository;

    @GetMapping
    public List<Account> getAll() { return repository.findAll(); }

    @PostMapping("/create")
    public Account create(@RequestBody Account acc) { return service.createAccount(acc); }

    @PostMapping("/{id}/deposit")
    public void deposit(@PathVariable Long id, @RequestParam Double amount) { service.transaction(id, amount, "DEPOSIT"); }

    @PostMapping("/{id}/withdraw")
    public void withdraw(@PathVariable Long id, @RequestParam Double amount) { service.transaction(id, amount, "WITHDRAW"); }

    @PostMapping("/transfer")
    public void transfer(@RequestParam Long fromId, @RequestParam Long toId, @RequestParam Double amount) {
        service.transfer(fromId, toId, amount);
    }

    @PostMapping("/{fromId}/transfer/{toId}")
    public void transferPath(@PathVariable Long fromId, @PathVariable Long toId, @RequestParam Double amount) {
        service.transfer(fromId, toId, amount);
    }

    @DeleteMapping("/{id}")
    public void deleteAccount(@PathVariable Long id) {
        service.deleteAccount(id);
    }

    @GetMapping("/reports/filter")
    public ReportSummary getFilteredReport(
    @RequestParam(required = false) String type,
    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

    LocalDateTime start = startDate.atStartOfDay();
    LocalDateTime end = endDate.atTime(LocalTime.MAX);

    return service.getReportingData(type, start, end);
    }
}