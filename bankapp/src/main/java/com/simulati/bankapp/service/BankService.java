package com.simulati.bankapp.service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.simulati.bankapp.model.Account;
import com.simulati.bankapp.model.ReportSummary;
import com.simulati.bankapp.model.Transaction;
import com.simulati.bankapp.repository.AccountRepository;
import com.simulati.bankapp.repository.TransactionRepository;

@Service
public class BankService {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Transactional
    public Account createAccount(Account account) {
        account.setAccountNumber("ISB-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
        return repository.save(account);
    }

    @Transactional
    public void transaction(Long id, Double amount, String type) {
        Account acc = repository.findById(id).orElseThrow(() -> new RuntimeException("Account Not Found"));

        if (type.equalsIgnoreCase("WITHDRAW") && acc.getBalance() < amount) {
            transactionRepository.save(new Transaction(type, amount, LocalDateTime.now(), "FAILED", acc));
            throw new RuntimeException("Insufficient Funds");
        }

        acc.setBalance(type.equalsIgnoreCase("DEPOSIT") ? acc.getBalance() + amount : acc.getBalance() - amount);
        repository.save(acc);

        transactionRepository.save(new Transaction(type, amount, LocalDateTime.now(), "SUCCESS", acc));

        sendEmail(acc, amount, type);
    }

    @Transactional
    public void transfer(Long fromId, Long toId, Double amount) {
        if (fromId.equals(toId)) {
            throw new RuntimeException("Source and destination account must differ");
        }
        if (amount == null || amount <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        Account from = repository.findById(fromId).orElseThrow(() -> new RuntimeException("Source account not found"));
        Account to = repository.findById(toId).orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (from.getBalance() < amount) {
            transactionRepository.save(new Transaction("TRANSFER_OUT", amount, LocalDateTime.now(), "FAILED", from));
            throw new RuntimeException("Insufficient funds for transfer");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        repository.save(from);
        repository.save(to);

        transactionRepository.save(new Transaction("TRANSFER_OUT", amount, LocalDateTime.now(), "SUCCESS", from));
        transactionRepository.save(new Transaction("TRANSFER_IN", amount, LocalDateTime.now(), "SUCCESS", to));

        sendEmail(from, amount, "TRANSFER_OUT");
        sendEmail(to, amount, "TRANSFER_IN");
    }

    public ReportSummary getReportingData(String type, LocalDateTime start, LocalDateTime end) {
        String filterType = (type == null || type.equalsIgnoreCase("All Types") || type.equalsIgnoreCase("All")) ? null : type.toUpperCase();

        // This now matches the plural name in the Repository
        List<Transaction> list = transactionRepository.findFilteredTransactions(filterType, start, end);

        double deposits = list.stream()
                .filter(t -> t.getType().equalsIgnoreCase("DEPOSIT") && "SUCCESS".equalsIgnoreCase(t.getStatus()))
                .mapToDouble(Transaction::getAmount).sum();

        double withdrawals = list.stream()
                .filter(t -> t.getType().equalsIgnoreCase("WITHDRAW") && "SUCCESS".equalsIgnoreCase(t.getStatus()))
                .mapToDouble(Transaction::getAmount).sum();

        double failed = list.stream()
                .filter(t -> "FAILED".equalsIgnoreCase(t.getStatus()))
                .mapToDouble(Transaction::getAmount).sum();

        return new ReportSummary(deposits - withdrawals, list.size(), deposits, withdrawals, failed, list);
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account acc = repository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(acc.getEmail());
            msg.setSubject("ISB Bank: Account Closed");
            msg.setText("Hello " + acc.getName() + ",\nYour account " + acc.getAccountNumber() + " has been successfully closed.");
            mailSender.send(msg);
        } catch (MailException e) {
            System.out.println("Email could not be sent, but proceeding with deletion.");
        }

        repository.deleteById(id);
    }

    private void sendEmail(Account acc, Double amount, String type) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(acc.getEmail());
            msg.setSubject("ISB Bank Alert: " + type);
            msg.setText("Hello " + acc.getName() + ",\nYour account was " + type + "ed with $" + amount + ".\nNew Balance: $" + acc.getBalance());
            mailSender.send(msg);
        } catch (MailException e) {
            System.out.println("Transaction email failed.");
        }
    }
}

