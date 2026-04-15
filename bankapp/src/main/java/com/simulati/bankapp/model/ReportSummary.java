package com.simulati.bankapp.model;

import java.util.List;

public class ReportSummary {
    private final double totalBalance;
    private final long transactionCount;
    private final double totalDeposits;
    private final double totalWithdrawals;
    private final double totalFailed;
    private final List<Transaction> transactions;

    public ReportSummary(double totalBalance, long count, double deposits, double withdrawals, double failed, List<Transaction> transactions) {
        this.totalBalance = totalBalance;
        this.transactionCount = count;
        this.totalDeposits = deposits;
        this.totalWithdrawals = withdrawals;
        this.totalFailed = failed;
        this.transactions = transactions;
    }

    // Getters and Setters
    public double getTotalBalance() { return totalBalance; }
    public long getTransactionCount() { return transactionCount; }
    public double getTotalDeposits() { return totalDeposits; }
    public double getTotalWithdrawals() { return totalWithdrawals; }
    public double getTotalFailed() { return totalFailed; }
    public List<Transaction> getTransactions() { return transactions; }
}