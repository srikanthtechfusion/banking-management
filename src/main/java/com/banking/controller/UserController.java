package com.banking.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.banking.model.User;
import com.banking.service.UserService;
import com.banking.util.ConsoleUtil;

public class UserController {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final UserService userService;
	private final Scanner scanner;

	public UserController(UserService userService, Scanner scanner) {
		this.userService = userService;
		this.scanner = scanner;
	}

	public void registerUser() {

		try {
			System.out.println("\n----- User Registration -----");

			User user = new User();
			user.setFullName(ConsoleUtil.readString(scanner, "Enter full name: "));
			user.setEmail(ConsoleUtil.readString(scanner, "Enter email: "));
			user.setMobileNumber(ConsoleUtil.readString(scanner, "Enter mobile number: "));

			String password = ConsoleUtil.readString(scanner, "Enter password: ");

			User registeredUser = userService.registerUser(user, password);

			System.out.println("Registration successful!");
			System.out.println("User ID: " + registeredUser.getUserId());

		} catch (Exception exception) {
			System.out.println("Registration failed: " + exception.getMessage());
		}
	}

	public Optional<User> loginUser() {

		try {
			System.out.println("\n----- User Login -----");

			String email = ConsoleUtil.readString(scanner, "Enter email: ");
			String password = ConsoleUtil.readString(scanner, "Enter password: ");

			Optional<User> authenticatedUser = userService.authenticateUser(email, password);

			if (authenticatedUser.isPresent()) {
				System.out.println("Login successful!");
				return authenticatedUser;
			}

			System.out.println("Invalid credentials or inactive account.");

		} catch (Exception exception) {
			System.out.println("Login failed: " + exception.getMessage());
		}

		return Optional.empty();
	}

	public void getUserById() {

		try {
			System.out.println("\n----- Find User -----");

			Long userId = ConsoleUtil.readLong(scanner, "Enter user ID: ");

			Optional<User> user = userService.getUserById(userId);

			if (user.isPresent()) {
				printUserDetails(user.get());
			} else {
				System.out.println("User not found.");
			}

		} catch (Exception exception) {
			System.out.println("Unable to retrieve user: " + exception.getMessage());
		}
	}

	public void getAllUsers() {

		try {
			System.out.println("\n----- All Registered Users -----");

			List<User> users = userService.getAllUsers();

			if (users.isEmpty()) {
				System.out.println("No registered users found.");
				return;
			}

			printUserTable(users);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve users: " + exception.getMessage());
		}
	}

	private void printUserDetails(User user) {
		String joinedDate = user.getCreatedAt() != null ? user.getCreatedAt().format(DATE_FORMATTER) : "N/A";

		System.out.println("----------------------------------------");
		System.out.printf("User ID        : %d%n", user.getUserId());
		System.out.printf("Full Name      : %s%n", user.getFullName());
		System.out.printf("Email          : %s%n", user.getEmail());
		System.out.printf("Mobile Number  : %s%n", user.getMobileNumber());
		System.out.printf("Role           : %s%n", user.getRole());
		System.out.printf("Status         : %s%n", user.getStatus());
		System.out.printf("Registered On  : %s%n", joinedDate);
		System.out.println("----------------------------------------");
	}

	private void printUserTable(List<User> users) {
		String border = "------------------------------------------------------------------------------------------------------------";
		System.out.println(border);
		System.out.printf("%-8s | %-22s | %-28s | %-15s | %-10s | %-10s%n",
				"USER ID", "FULL NAME", "EMAIL", "MOBILE", "ROLE", "STATUS");
		System.out.println(border);

		for (User user : users) {
			System.out.printf("%-8d | %-22s | %-28s | %-15s | %-10s | %-10s%n",
					user.getUserId(),
					user.getFullName(),
					user.getEmail(),
					user.getMobileNumber(),
					user.getRole(),
					user.getStatus());
		}
		System.out.println(border);
	}
}
