package com.banking.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import com.banking.model.TransactionAudit;
import com.banking.service.AuditService;
import com.banking.util.ConsoleUtil;

public class AuditController {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final AuditService auditService;
	private final Scanner scanner;

	public AuditController(AuditService auditService, Scanner scanner) {
		this.auditService = auditService;
		this.scanner = scanner;
	}

	public void getAuditHistory() {

		try {
			System.out.println("\n----- Transaction Audit History -----");

			Long transactionId = ConsoleUtil.readLong(scanner, "Enter transaction ID: ");

			List<TransactionAudit> auditHistory = auditService.getAuditHistory(transactionId);

			if (auditHistory.isEmpty()) {
				System.out.println("No audit records found for this transaction.");
				return;
			}

			printAuditTable(auditHistory);

		} catch (Exception exception) {
			System.out.println("Unable to retrieve audit history: " + exception.getMessage());
		}
	}

	private void printAuditTable(List<TransactionAudit> audits) {
		String border = "-----------------------------------------------------------------------------------------------------------------------------";
		System.out.println(border);
		System.out.printf("%-10s | %-24s | %-12s | %-12s | %-12s | %-16s | %-25s%n", "AUDIT ID", "ACTION", "OLD STATUS",
				"NEW STATUS", "CHANGED BY", "DATE & TIME", "REMARKS");
		System.out.println(border);

		for (TransactionAudit audit : audits) {
			String timestamp = audit.getChangedAt() != null ? audit.getChangedAt().format(DATE_FORMATTER) : "N/A";
			String oldStatus = audit.getOldStatus() != null ? audit.getOldStatus() : "-";
			String newStatus = audit.getNewStatus() != null ? audit.getNewStatus() : "-";
			String remarks = audit.getRemarks() != null ? audit.getRemarks() : "";

			System.out.printf("%-10d | %-24s | %-12s | %-12s | %-12d | %-16s | %-25s%n", audit.getAuditId(),
					audit.getAction(), oldStatus, newStatus, audit.getChangedBy(), timestamp, remarks);
		}
		System.out.println(border);
	}
}
