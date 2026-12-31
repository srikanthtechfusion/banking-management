package com.banking.controller;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.constants.AccountType;
import com.banking.model.Account;
import com.banking.service.AccountService;
import com.banking.util.ConsoleUtil;

public class AccountController {

	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final AccountService accountService;
	private final Scanner scanner;

	public AccountController(AccountService accountService, Scanner scanner) {
		this.accountService = accountService;
		this.scanner = scanner;
	}

	public void openAccount(Long userId) {

		try {
			System.out.println("\n----- Open Bank Account -----");

			Account account = new Account();
			account.setUserId(userId);

			System.out.println("Select account type:");
			System.out.println("1. SAVINGS");
			System.out.println("2. CURRENT");

			int choice = ConsoleUtil.readInt(scanner, "Enter choice: ");

			AccountType accountType = switch (choice) {
			case 1 -> AccountType.SAVINGS;
			case 2 -> AccountType.CURRENT;
			default -> throw new IllegalArgumentException("Invalid account type selection");
			};

			account.setAccountType(accountType);

			Account createdAccount = accountService.openAccount(account);

			System.out.println("Account opened successfully!");
			System.out.println("Generated Account Number: " + createdAccount.getAccountNumber());
			printAccountDetails(createdAccount);

		} catch (Exception exception) {
			System.out.println("Unable to open account: " + exception.getMessage());
		}
	}

	public void getAccountByNumber(Long userId) {

		try {
			System.out.println("\n----- Account Details -----");

			String accountNumber = selectUserAccount(userId);
			if (accountNumber == null) {
				return;
			}

			Account account = accountService.getAccountByNumber(accountNumber, userId);

			printAccountDetails(account);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account: " + exception.getMessage());
		}
	}

	public void getAccountsByUserId(Long userId) {

		try {
			List<Account> accounts = accountService.getAccountsByUserId(userId);

			if (accounts.isEmpty()) {
				System.out.println("No accounts found for this user.");
				return;
			}

			printAccountTable(accounts);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve accounts: " + exception.getMessage());
		}
	}

	public void getAccountById() {

		try {
			System.out.println("\n----- Account Details (Admin) -----");
			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");

			Optional<Account> account = accountService.getAccountById(accountId);

			if (account.isPresent()) {
				printAdminAccountTable(List.of(account.get()));
			} else {
				System.out.println("Account not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve account: " + exception.getMessage());
		}
	}

	public void getAllAccounts() {

		try {
			System.out.println("\n----- All Bank Accounts -----");

			List<Account> accounts = accountService.getAllAccounts();

			if (accounts.isEmpty()) {
				System.out.println("No accounts found.");
				return;
			}

			printAdminAccountTable(accounts);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve accounts: " + exception.getMessage());
		}
	}

	private void printAdminAccountTable(List<Account> accounts) {
		String border = "-----------------------------------------------------------------------------------------------";
		System.out.println(border);
		System.out.printf("%-10s | %-8s | %-16s | %-10s | %-15s | %-10s%n", "ACCOUNT ID", "USER ID", "ACCOUNT NUMBER",
				"TYPE", "BALANCE", "STATUS");
		System.out.println(border);

		for (Account acc : accounts) {
			System.out.printf("%-10d | %-8d | %-16s | %-10s | %15s | %-10s%n", acc.getAccountId(), acc.getUserId(),
					acc.getAccountNumber(), acc.getAccountType(), String.format("₹%,.2f", acc.getBalance()), acc.getStatus());
		}
		System.out.println(border);
	}

	public void freezeAccount() {
		updateAccountStatus(true);
	}

	public void activateAccount() {
		updateAccountStatus(false);
	}

	private void updateAccountStatus(boolean freeze) {

		try {
			Long accountId = ConsoleUtil.readLong(scanner, "Enter account ID: ");

			if (freeze) {
				accountService.freezeAccount(accountId);
				System.out.println("Account frozen successfully.");
			} else {
				accountService.activateAccount(accountId);
				System.out.println("Account activated successfully.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to update account status: " + exception.getMessage());
		}
	}

	// Reusable helper: auto-selects if 1 account, or lets user pick from a numbered
	// list
	private String selectUserAccount(Long userId) throws SQLException {

		List<Account> accounts = accountService.getAccountsByUserId(userId);

		if (accounts.isEmpty()) {
			System.out.println("No accounts found for your profile. Please open an account first.");
			return null;
		}

		if (accounts.size() == 1) {
			return accounts.get(0).getAccountNumber();
		}

		System.out.println("Your Accounts:");
		for (int i = 0; i < accounts.size(); i++) {
			Account acc = accounts.get(i);
			System.out.println((i + 1) + ". " + acc.getAccountNumber() + " (" + acc.getAccountType() + ")");
		}

		int choice = ConsoleUtil.readInt(scanner, "Select account (1-" + accounts.size() + "): ");

		if (choice < 1 || choice > accounts.size()) {
			throw new IllegalArgumentException("Invalid account selection");
		}

		return accounts.get(choice - 1).getAccountNumber();
	}

	private void printAccountDetails(Account account) {
		String openedDate = account.getCreatedAt() != null ? account.getCreatedAt().format(DATE_TIME_FORMATTER) : "N/A";

		System.out.println("----------------------------------------");
		System.out.printf("Account Number : %s%n", account.getAccountNumber());
		System.out.printf("Account Type   : %s%n", account.getAccountType());
		System.out.printf("Balance        : ₹%,.2f%n", account.getBalance());
		System.out.printf("Status         : %s%n", account.getStatus());
		System.out.printf("Opened On      : %s%n", openedDate);
		System.out.println("----------------------------------------");
	}

	private void printAccountTable(List<Account> accounts) {
		System.out.println("---------------------------------------------------------------------");
		System.out.printf("%-16s | %-10s | %-15s | %-10s%n", "ACCOUNT NUMBER", "TYPE", "BALANCE", "STATUS");
		System.out.println("---------------------------------------------------------------------");

		for (Account acc : accounts) {
			System.out.printf("%-16s | %-10s | %15s | %-10s%n", acc.getAccountNumber(), acc.getAccountType(),
					String.format("%,.2f", acc.getBalance()), acc.getStatus());
		}
		System.out.println("---------------------------------------------------------------------");
	}

}
