package com.banking.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.banking.constants.AccountType;
import com.banking.model.Account;
import com.banking.model.BankTransaction;
import com.banking.model.User;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;

public class CustomerDashboardPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final AccountService accountService;
	private final TransactionService transactionService;
	private final Runnable onLogout;

	private User currentUser;
	private final JLabel welcomeLabel = new JLabel("Welcome");

	// Accounts Tab
	private final DefaultTableModel accountsTableModel = new DefaultTableModel(
			new String[] { "Account Number", "Type", "Balance (₹)", "Status", "Opened On" }, 0) {
		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};
	private final JComboBox<AccountType> newAccountTypeBox = new JComboBox<>(AccountType.values());

	// Transactions Tab
	private final JComboBox<String> txnAccountBox = new JComboBox<>();
	private final JComboBox<String> txnTypeBox = new JComboBox<>(new String[] { "DEPOSIT", "WITHDRAWAL", "TRANSFER" });
	private final JTextField destAccountField = new JTextField(18);
	private final JTextField amountField = new JTextField(18);

	// Statement Tab
	private final JComboBox<String> stmtAccountBox = new JComboBox<>();
	private final JTextField fromDateField = new JTextField(LocalDate.now().minusMonths(1).toString(), 10);
	private final JTextField toDateField = new JTextField(LocalDate.now().toString(), 10);
	private final DefaultTableModel statementTableModel = new DefaultTableModel(
			new String[] { "Reference No.", "Type", "Amount (₹)", "Status", "Date & Time", "Description" }, 0) {
		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};

	public CustomerDashboardPanel(AccountService accountService, TransactionService transactionService,
			Runnable onLogout) {
		this.accountService = accountService;
		this.transactionService = transactionService;
		this.onLogout = onLogout;

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		// Top Header
		JPanel headerPanel = new JPanel(new BorderLayout());
		welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
		headerPanel.add(welcomeLabel, BorderLayout.WEST);

		JButton logoutBtn = new JButton("Logout");
		logoutBtn.addActionListener(e -> onLogout.run());
		headerPanel.add(logoutBtn, BorderLayout.EAST);
		add(headerPanel, BorderLayout.NORTH);

		// Main Tabs
		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("My Accounts", createAccountsTab());
		tabs.addTab("Deposit / Withdraw / Transfer", createTransactionsTab());
		tabs.addTab("Account Statement", createStatementTab());
		add(tabs, BorderLayout.CENTER);
	}

	public void loadCustomerData(User user) {
		this.currentUser = user;
		welcomeLabel.setText("Customer Portal — " + user.getFullName() + " (ID: " + user.getUserId() + ")");
		refreshAccounts();
	}

	private JPanel createAccountsTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));

		JTable table = new JTable(accountsTableModel);
		panel.add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		bottomBar.add(new JLabel("Open New Account:"));
		bottomBar.add(newAccountTypeBox);

		JButton openBtn = new JButton("Open Account");
		openBtn.addActionListener(e -> handleOpenAccount());
		bottomBar.add(openBtn);

		JButton refreshBtn = new JButton("Refresh");
		refreshBtn.addActionListener(e -> refreshAccounts());
		bottomBar.add(refreshBtn);

		panel.add(bottomBar, BorderLayout.SOUTH);
		return panel;
	}

	private JPanel createTransactionsTab() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		panel.add(new JLabel("Transaction Type:"), gbc);
		gbc.gridx = 1;
		panel.add(txnTypeBox, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		panel.add(new JLabel("Your Account:"), gbc);
		gbc.gridx = 1;
		panel.add(txnAccountBox, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		panel.add(new JLabel("Destination Account (Transfer only):"), gbc);
		gbc.gridx = 1;
		panel.add(destAccountField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		panel.add(new JLabel("Amount (₹):"), gbc);
		gbc.gridx = 1;
		panel.add(amountField, gbc);

		destAccountField.setEnabled(false);
		txnTypeBox.addActionListener(e -> destAccountField.setEnabled("TRANSFER".equals(txnTypeBox.getSelectedItem())));

		JButton submitBtn = new JButton("Execute Transaction");
		submitBtn.addActionListener(e -> handleExecuteTransaction());
		gbc.gridx = 1;
		gbc.gridy = 4;
		panel.add(submitBtn, gbc);

		return panel;
	}

	private JPanel createStatementTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));

		JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filterBar.add(new JLabel("Account:"));
		filterBar.add(stmtAccountBox);
		filterBar.add(new JLabel("From (yyyy-MM-dd):"));
		filterBar.add(fromDateField);
		filterBar.add(new JLabel("To (yyyy-MM-dd):"));
		filterBar.add(toDateField);

		JButton loadBtn = new JButton("View Statement");
		loadBtn.addActionListener(e -> handleLoadStatement());
		filterBar.add(loadBtn);

		panel.add(filterBar, BorderLayout.NORTH);
		panel.add(new JScrollPane(new JTable(statementTableModel)), BorderLayout.CENTER);

		return panel;
	}

	private void refreshAccounts() {
		try {
			List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
			accountsTableModel.setRowCount(0);
			txnAccountBox.removeAllItems();
			stmtAccountBox.removeAllItems();

			for (Account acc : accounts) {
				String opened = acc.getCreatedAt() != null ? acc.getCreatedAt().format(DATE_FORMATTER) : "N/A";
				accountsTableModel.addRow(new Object[] { acc.getAccountNumber(), acc.getAccountType(),
						String.format("%,.2f", acc.getBalance()), acc.getStatus(), opened });
				txnAccountBox.addItem(acc.getAccountNumber());
				stmtAccountBox.addItem(acc.getAccountNumber());
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleOpenAccount() {
		try {
			Account account = new Account();
			account.setUserId(currentUser.getUserId());
			account.setAccountType((AccountType) newAccountTypeBox.getSelectedItem());

			Account created = accountService.openAccount(account);
			JOptionPane.showMessageDialog(this, "Account opened! Account Number: " + created.getAccountNumber(), "Success",
					JOptionPane.INFORMATION_MESSAGE);
			refreshAccounts();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Open Account Failed", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleExecuteTransaction() {
		try {
			String accountNumber = (String) txnAccountBox.getSelectedItem();
			if (accountNumber == null) {
				throw new IllegalStateException("Please open an account first.");
			}

			BigDecimal amount = new BigDecimal(amountField.getText().trim());
			String type = (String) txnTypeBox.getSelectedItem();
			Long userId = currentUser.getUserId();

			BankTransaction txn = switch (type) {
			case "DEPOSIT" -> transactionService.deposit(accountNumber, userId, amount);
			case "WITHDRAWAL" -> transactionService.withdraw(accountNumber, userId, amount);
			case "TRANSFER" -> transactionService.transfer(accountNumber, destAccountField.getText().trim(), userId, amount);
			default -> throw new IllegalArgumentException("Unknown transaction type");
			};

			JOptionPane.showMessageDialog(this, type + " successful!\nReference: " + txn.getReferenceNumber(),
					"Transaction Completed", JOptionPane.INFORMATION_MESSAGE);

			amountField.setText("");
			destAccountField.setText("");
			refreshAccounts();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaction Failed", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleLoadStatement() {
		try {
			String accountNumber = (String) stmtAccountBox.getSelectedItem();
			if (accountNumber == null) {
				throw new IllegalStateException("No account selected.");
			}

			LocalDate from = LocalDate.parse(fromDateField.getText().trim());
			LocalDate to = LocalDate.parse(toDateField.getText().trim());

			List<BankTransaction> list = transactionService.getAccountTransactionHistory(accountNumber,
					currentUser.getUserId(), from.atStartOfDay(), to.atTime(LocalTime.MAX));

			statementTableModel.setRowCount(0);
			for (BankTransaction txn : list) {
				String timestamp = txn.getCreatedAt() != null ? txn.getCreatedAt().format(DATE_FORMATTER) : "N/A";
				statementTableModel.addRow(new Object[] { txn.getReferenceNumber(), txn.getTransactionType(),
						String.format("%,.2f", txn.getAmount()), txn.getStatus(), timestamp, txn.getDescription() });
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Statement Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
