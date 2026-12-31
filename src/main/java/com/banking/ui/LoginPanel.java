package com.banking.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.banking.model.User;
import com.banking.service.UserService;

public class LoginPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final UserService userService;
	private final Consumer<User> onLoginSuccess;

	private final JTextField loginEmailField = new JTextField(22);
	private final JPasswordField loginPasswordField = new JPasswordField(22);

	private final JTextField regNameField = new JTextField(22);
	private final JTextField regEmailField = new JTextField(22);
	private final JTextField regMobileField = new JTextField(22);
	private final JPasswordField regPasswordField = new JPasswordField(22);

	public LoginPanel(UserService userService, Consumer<User> onLoginSuccess) {
		this.userService = userService;
		this.onLoginSuccess = onLoginSuccess;

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

		JLabel titleLabel = new JLabel("BANKING MANAGEMENT SYSTEM", SwingConstants.CENTER);
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
		add(titleLabel, BorderLayout.NORTH);

		JTabbedPane tabbedPane = new JTabbedPane();
		tabbedPane.addTab("Login", createLoginForm());
		tabbedPane.addTab("Register", createRegisterForm());

		add(tabbedPane, BorderLayout.CENTER);
	}

	private JPanel createLoginForm() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		panel.add(new JLabel("Email:"), gbc);
		gbc.gridx = 1;
		panel.add(loginEmailField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		panel.add(new JLabel("Password:"), gbc);
		gbc.gridx = 1;
		panel.add(loginPasswordField, gbc);

		JButton loginBtn = new JButton("Login");
		loginBtn.addActionListener(e -> handleLogin());
		gbc.gridx = 1;
		gbc.gridy = 2;
		panel.add(loginBtn, gbc);

		return panel;
	}

	private JPanel createRegisterForm() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		panel.add(new JLabel("Full Name:"), gbc);
		gbc.gridx = 1;
		panel.add(regNameField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		panel.add(new JLabel("Email:"), gbc);
		gbc.gridx = 1;
		panel.add(regEmailField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		panel.add(new JLabel("Mobile Number:"), gbc);
		gbc.gridx = 1;
		panel.add(regMobileField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 3;
		panel.add(new JLabel("Password:"), gbc);
		gbc.gridx = 1;
		panel.add(regPasswordField, gbc);

		JButton registerBtn = new JButton("Create Account");
		registerBtn.addActionListener(e -> handleRegister());
		gbc.gridx = 1;
		gbc.gridy = 4;
		panel.add(registerBtn, gbc);

		return panel;
	}

	private void handleLogin() {
		try {
			String email = loginEmailField.getText().trim();
			String password = new String(loginPasswordField.getPassword());

			Optional<User> userOpt = userService.authenticateUser(email, password);
			if (userOpt.isPresent()) {
				loginPasswordField.setText("");
				onLoginSuccess.accept(userOpt.get());
			} else {
				JOptionPane.showMessageDialog(this, "Invalid email or password (or inactive account).", "Login Failed",
						JOptionPane.ERROR_MESSAGE);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleRegister() {
		try {
			User user = new User();
			user.setFullName(regNameField.getText().trim());
			user.setEmail(regEmailField.getText().trim());
			user.setMobileNumber(regMobileField.getText().trim());

			String plainPassword = new String(regPasswordField.getPassword());

			userService.registerUser(user, plainPassword);
			JOptionPane.showMessageDialog(this, "Registration successful! Please log in.", "Success",
					JOptionPane.INFORMATION_MESSAGE);

			regNameField.setText("");
			regEmailField.setText("");
			regMobileField.setText("");
			regPasswordField.setText("");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
		}
	}

}
