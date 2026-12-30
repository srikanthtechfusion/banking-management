package com.banking;

import java.util.Optional;
import java.util.Scanner;

import com.banking.constants.UserRole;
import com.banking.controller.AccountController;
import com.banking.controller.AuditController;
import com.banking.controller.TransactionController;
import com.banking.controller.UserController;
import com.banking.dao.AccountDao;
import com.banking.dao.BankTransactionDao;
import com.banking.dao.TransactionAuditDao;
import com.banking.dao.TransactionEntryDao;
import com.banking.dao.UserDao;
import com.banking.model.User;
import com.banking.service.AccountService;
import com.banking.service.AuditService;
import com.banking.service.TransactionService;
import com.banking.service.UserService;
import com.banking.util.DatabaseConnection;

public class BmsConsoleApplication {

	private static User currentUser = null;

	public static void main(String[] args) {

		try (Scanner scanner = new Scanner(System.in)) {

			// 1. Dependency Creation (DAOs -> Services -> Controllers)
			UserDao userDao = new UserDao();
			AccountDao accountDao = new AccountDao();
			BankTransactionDao bankTransactionDao = new BankTransactionDao();
			TransactionEntryDao transactionEntryDao = new TransactionEntryDao();
			TransactionAuditDao transactionAuditDao = new TransactionAuditDao();

			UserService userService = new UserService(userDao);
			AccountService accountService = new AccountService(accountDao, userDao);
			TransactionService transactionService = new TransactionService(accountDao, bankTransactionDao,
					transactionEntryDao, transactionAuditDao);
			AuditService auditService = new AuditService(transactionAuditDao);

			UserController userController = new UserController(userService, scanner);
			AccountController accountController = new AccountController(accountService, scanner);
			TransactionController transactionController = new TransactionController(transactionService, accountService,
					scanner);
			AuditController auditController = new AuditController(auditService, scanner);

			// 2. Application Loop & Menu Navigation
			boolean running = true;
			while (running) {
				if (currentUser == null) {
					running = showMainMenu(scanner, userController);
				} else if (currentUser.getRole() == UserRole.ADMIN) {
					showAdminMenu(scanner, userController, accountController, transactionController, auditController);
				} else {
					showCustomerMenu(scanner, accountController, transactionController);
				}
			}

		} catch (Exception exception) {
			System.out.println("Application error: " + exception.getMessage());
		} finally {
			// 3. Shutdown connection pool
			DatabaseConnection.shutdown();
			System.out.println("Application exited. Goodbye!");
		}
	}

	private static boolean showMainMenu(Scanner scanner, UserController userController) {
		System.out.println("\n========================================");
		System.out.println("          BANKING MANAGEMENT SYSTEM");
		System.out.println("========================================");
		System.out.println("1. Register");
		System.out.println("2. Login");
		System.out.println("3. Exit");
		System.out.print("Enter choice: ");

		String choice = scanner.nextLine().trim();

		switch (choice) {
		case "1" -> userController.registerUser();
		case "2" -> {
			Optional<User> loggedInUser = userController.loginUser();
			loggedInUser.ifPresent(user -> currentUser = user);
		}
		case "3" -> {
			return false;
		}
		default -> System.out.println("Invalid choice. Please enter 1, 2, or 3.");
		}

		return true;
	}

	private static void showCustomerMenu(Scanner scanner, AccountController accountController,
			TransactionController transactionController) {

		Long userId = currentUser.getUserId();

		System.out.println("\n============== CUSTOMER MENU ==============");
		System.out.println("Logged in as: " + currentUser.getFullName());
		System.out.println("1. Open bank account");
		System.out.println("2. View my accounts");
		System.out.println("3. View account details");
		System.out.println("4. Deposit money");
		System.out.println("5. Withdraw money");
		System.out.println("6. Transfer money");
		System.out.println("7. View transaction history");
		System.out.println("8. View account statement");
		System.out.println("9. Logout");
		System.out.print("Enter choice: ");

		String choice = scanner.nextLine().trim();

		switch (choice) {
		case "1" -> accountController.openAccount(userId);
		case "2" -> accountController.getAccountsByUserId(userId);
		case "3" -> accountController.getAccountByNumber(userId);
		case "4" -> transactionController.deposit(userId);
		case "5" -> transactionController.withdraw(userId);
		case "6" -> transactionController.transfer(userId);
		case "7" -> transactionController.getTransactionHistory(userId);
		case "8" -> transactionController.getAccountStatement(userId);
		case "9" -> logout();
		default -> System.out.println("Invalid choice. Please enter a number between 1 and 9.");
		}
	}

	private static void showAdminMenu(Scanner scanner, UserController userController, AccountController accountController,
			TransactionController transactionController, AuditController auditController) {

		System.out.println("\n================ ADMIN MENU ===============");
		System.out.println("Logged in as: " + currentUser.getFullName() + " (ADMIN)");
		System.out.println("1. View all users");
		System.out.println("2. View user details");
		System.out.println("3. View all bank accounts");
		System.out.println("4. View account details");
		System.out.println("5. Freeze account");
		System.out.println("6. Activate account");
		System.out.println("7. View transaction details");
		System.out.println("8. View transaction audit history");
		System.out.println("9. Logout");
		System.out.print("Enter choice: ");

		String choice = scanner.nextLine().trim();

		switch (choice) {
		case "1" -> userController.getAllUsers();
		case "2" -> userController.getUserById();
		case "3" -> accountController.getAllAccounts();
		case "4" -> accountController.getAccountById();
		case "5" -> accountController.freezeAccount();
		case "6" -> accountController.activateAccount();
		case "7" -> transactionController.getTransactionByReferenceNumber();
		case "8" -> auditController.getAuditHistory();
		case "9" -> logout();
		default -> System.out.println("Invalid choice. Please enter a number between 1 and 9.");
		}
	}

	private static void logout() {
		System.out.println("Logging out " + currentUser.getFullName() + "...");
		currentUser = null;
	}
}
