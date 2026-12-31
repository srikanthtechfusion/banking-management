package com.banking.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.banking.model.Account;
import com.banking.model.BankTransaction;
import com.banking.model.TransactionAudit;
import com.banking.model.TransactionEntry;
import com.banking.model.User;
import com.banking.service.AccountService;
import com.banking.service.AuditService;
import com.banking.service.TransactionService;
import com.banking.service.UserService;

public class AdminDashboardPanel extends JPanel {

	private final UserService userService;
	private final AccountService accountService;
	private final TransactionService transactionService;
	private final AuditService auditService;
	private final Runnable onLogout;

	private final JLabel welcomeLabel = new JLabel("Admin Portal");

	// Users Table
	private final DefaultTableModel usersTableModel = new DefaultTableModel(
			new String[] { "User ID", "Full Name", "Email", "Mobile", "Role", "Status" }, 0) {
		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};

	// Accounts Table
	private final DefaultTableModel accountsTableModel = new DefaultTableModel(
			new String[] { "Account ID", "User ID", "Account Number", "Type", "Balance (₹)", "Status" }, 0) {
		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};
	private final JTable accountsTable = new JTable(accountsTableModel);

	// Transaction & Audit Lookup
	private final JTextField refSearchField = new JTextField(25);
	private final JTextArea txnDetailsArea = new JTextArea(16, 60);

	public AdminDashboardPanel(UserService userService, AccountService accountService,
			TransactionService transactionService, AuditService auditService, Runnable onLogout) {
		this.userService = userService;
		this.accountService = accountService;
		this.transactionService = transactionService;
		this.auditService = auditService;
		this.onLogout = onLogout;

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		// Header
		JPanel headerPanel = new JPanel(new BorderLayout());
		welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
		headerPanel.add(welcomeLabel, BorderLayout.WEST);

		JButton logoutBtn = new JButton("Logout");
		logoutBtn.addActionListener(e -> onLogout.run());
		headerPanel.add(logoutBtn, BorderLayout.EAST);
		add(headerPanel, BorderLayout.NORTH);

		// Tabs
		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("All Users", createUsersTab());
		tabs.addTab("Manage Accounts", createAccountsTab());
		tabs.addTab("Transaction & Audit Lookup", createLookupTab());
		add(tabs, BorderLayout.CENTER);
	}

	public void loadAdminData(User admin) {
		welcomeLabel.setText("Admin Portal — " + admin.getFullName() + " (ADMIN)");
		refreshUsers();
		refreshAccounts();
	}

	private JPanel createUsersTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.add(new JScrollPane(new JTable(usersTableModel)), BorderLayout.CENTER);

		JButton refreshBtn = new JButton("Refresh Users");
		refreshBtn.addActionListener(e -> refreshUsers());
		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
		bottom.add(refreshBtn);
		panel.add(bottom, BorderLayout.SOUTH);

		return panel;
	}

	private JPanel createAccountsTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.add(new JScrollPane(accountsTable), BorderLayout.CENTER);

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton freezeBtn = new JButton("Freeze Selected Account");
		freezeBtn.addActionListener(e -> handleAccountStatusChange(true));

		JButton activateBtn = new JButton("Activate Selected Account");
		activateBtn.addActionListener(e -> handleAccountStatusChange(false));

		JButton refreshBtn = new JButton("Refresh Accounts");
		refreshBtn.addActionListener(e -> refreshAccounts());

		actions.add(freezeBtn);
		actions.add(activateBtn);
		actions.add(refreshBtn);
		panel.add(actions, BorderLayout.SOUTH);

		return panel;
	}

	private JPanel createLookupTab() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));

		JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		topBar.add(new JLabel("Transaction Reference No.:"));
		topBar.add(refSearchField);

		JButton searchBtn = new JButton("Search");
		searchBtn.addActionListener(e -> handleLookupTransaction());
		topBar.add(searchBtn);

		txnDetailsArea.setEditable(false);
		txnDetailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

		panel.add(topBar, BorderLayout.NORTH);
		panel.add(new JScrollPane(txnDetailsArea), BorderLayout.CENTER);

		return panel;
	}

	private void refreshUsers() {
		try {
			List<User> users = userService.getAllUsers();
			usersTableModel.setRowCount(0);
			for (User u : users) {
				usersTableModel.addRow(new Object[] { u.getUserId(), u.getFullName(), u.getEmail(), u.getMobileNumber(),
						u.getRole(), u.getStatus() });
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void refreshAccounts() {
		try {
			List<Account> accounts = accountService.getAllAccounts();
			accountsTableModel.setRowCount(0);
			for (Account acc : accounts) {
				accountsTableModel.addRow(new Object[] { acc.getAccountId(), acc.getUserId(), acc.getAccountNumber(),
						acc.getAccountType(), String.format("%,.2f", acc.getBalance()), acc.getStatus() });
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage(), "Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleAccountStatusChange(boolean freeze) {
		int selectedRow = accountsTable.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Please select an account row first.", "No Selection",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Long accountId = (Long) accountsTableModel.getValueAt(selectedRow, 0);
		try {
			if (freeze) {
				accountService.freezeAccount(accountId);
				JOptionPane.showMessageDialog(this, "Account frozen successfully.");
			} else {
				accountService.activateAccount(accountId);
				JOptionPane.showMessageDialog(this, "Account activated successfully.");
			}
			refreshAccounts();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Status Update Failed", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleLookupTransaction() {
		try {
			String ref = refSearchField.getText().trim();
			Optional<BankTransaction> txnOpt = transactionService.getTransactionByReferenceNumber(ref);

			if (txnOpt.isEmpty()) {
				txnDetailsArea.setText("No transaction found for reference: " + ref);
				return;
			}

			BankTransaction txn = txnOpt.get();
			StringBuilder sb = new StringBuilder();
			sb.append("=== TRANSACTION DETAILS ===\n");
			sb.append("ID          : ").append(txn.getTransactionId()).append("\n");
			sb.append("Reference   : ").append(txn.getReferenceNumber()).append("\n");
			sb.append("Type        : ").append(txn.getTransactionType()).append("\n");
			sb.append("Amount      : ₹").append(txn.getAmount()).append("\n");
			sb.append("Status      : ").append(txn.getStatus()).append("\n");
			sb.append("Initiated By: User ID ").append(txn.getInitiatedBy()).append("\n");
			sb.append("Description : ").append(txn.getDescription()).append("\n\n");

			List<TransactionEntry> entries = transactionService.getTransactionEntries(txn.getTransactionId());
			sb.append("=== LEDGER ENTRIES ===\n");
			for (TransactionEntry entry : entries) {
				sb.append(String.format("Entry #%d | Account ID: %d | %s | ₹%s%n", entry.getEntryId(), entry.getAccountId(),
						entry.getEntryType(), entry.getAmount()));
			}

			List<TransactionAudit> audits = auditService.getAuditHistory(txn.getTransactionId());
			sb.append("\n=== AUDIT LOGS ===\n");
			for (TransactionAudit audit : audits) {
				sb.append(String.format("[%s] %s -> %s (By User %d): %s%n", audit.getAction(), audit.getOldStatus(),
						audit.getNewStatus(), audit.getChangedBy(), audit.getRemarks()));
			}

			txnDetailsArea.setText(sb.toString());
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Lookup Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
