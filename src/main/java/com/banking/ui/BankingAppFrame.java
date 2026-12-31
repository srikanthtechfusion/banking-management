package com.banking.ui;

import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.banking.constants.UserRole;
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

public class BankingAppFrame extends JFrame {

	private static final String LOGIN_CARD = "LOGIN";
	private static final String CUSTOMER_CARD = "CUSTOMER";
	private static final String ADMIN_CARD = "ADMIN";

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel mainContainer = new JPanel(cardLayout);

	private final UserService userService;
	private final AccountService accountService;
	private final TransactionService transactionService;
	private final AuditService auditService;

	private User currentUser;
	private CustomerDashboardPanel customerDashboardPanel;
	private AdminDashboardPanel adminDashboardPanel;

	public BankingAppFrame() {
		// 1. Reuse existing DAOs and Services as-is
		UserDao userDao = new UserDao();
		AccountDao accountDao = new AccountDao();
		BankTransactionDao bankTransactionDao = new BankTransactionDao();
		TransactionEntryDao transactionEntryDao = new TransactionEntryDao();
		TransactionAuditDao transactionAuditDao = new TransactionAuditDao();

		this.userService = new UserService(userDao);
		this.accountService = new AccountService(accountDao, userDao);
		this.transactionService = new TransactionService(accountDao, bankTransactionDao, transactionEntryDao,
				transactionAuditDao);
		this.auditService = new AuditService(transactionAuditDao);

		// 2. Configure Main Window
		setTitle("Banking Management System");
		setSize(950, 620);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				DatabaseConnection.shutdown();
				dispose();
				System.exit(0);
			}
		});

		// 3. Initialize Screens
		LoginPanel loginPanel = new LoginPanel(userService, this::onLoginSuccess);
		customerDashboardPanel = new CustomerDashboardPanel(accountService, transactionService, this::logout);
		adminDashboardPanel = new AdminDashboardPanel(userService, accountService, transactionService, auditService,
				this::logout);

		mainContainer.add(loginPanel, LOGIN_CARD);
		mainContainer.add(customerDashboardPanel, CUSTOMER_CARD);
		mainContainer.add(adminDashboardPanel, ADMIN_CARD);

		add(mainContainer);
		cardLayout.show(mainContainer, LOGIN_CARD);
	}

	private void onLoginSuccess(User user) {
		this.currentUser = user;
		if (user.getRole() == UserRole.ADMIN) {
			adminDashboardPanel.loadAdminData(user);
			cardLayout.show(mainContainer, ADMIN_CARD);
		} else {
			customerDashboardPanel.loadCustomerData(user);
			cardLayout.show(mainContainer, CUSTOMER_CARD);
		}
	}

	private void logout() {
		this.currentUser = null;
		cardLayout.show(mainContainer, LOGIN_CARD);
	}

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) {
		}

		SwingUtilities.invokeLater(() -> new BankingAppFrame().setVisible(true));
	}
}
