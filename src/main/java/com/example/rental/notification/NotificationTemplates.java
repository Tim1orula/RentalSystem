package com.example.rental.notification;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Message wording for tenant notifications. Pure, no Spring. */
public final class NotificationTemplates {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private NotificationTemplates() {}

    public static String paymentReceivedSubject() {
        return "Payment received";
    }

    public static String paymentReceivedBody(String firstName, String amount,
            String unitNumber, LocalDate paidOn, String reference) {
        String ref = (reference == null || reference.isBlank())
                ? "" : " Reference: " + reference + ".";
        return "Hi " + firstName + ", we received your payment of " + amount
                + " for unit " + unitNumber + " on " + DATE.format(paidOn) + "."
                + ref + " Thank you.";
    }

    public static String rentChargeSubject() {
        return "New rent charge";
    }

    public static String rentChargeBody(String firstName, String amount, String unitNumber,
            java.time.LocalDate dueDate, String description) {
        String what = (description == null || description.isBlank()) ? "Rent" : description.trim();
        return "Hi " + firstName + ", a new charge is due for unit " + unitNumber + ": "
                + what + " of " + amount + ", due " + DATE.format(dueDate) + ".";
    }

    public static String tenantActivatedSubject() {
        return "Your tenancy is now active";
    }

    public static String tenantActivatedBody(String firstName, String unitNumber) {
        return "Hi " + firstName + ", your security deposit and first rent payment "
                + "for unit " + unitNumber + " are complete. Your tenancy is now active.";
    }

    public static String maintenanceLinkSubject() {
        return "Your maintenance request link";
    }

    public static String maintenanceLinkBody(String firstName, String unitNumber,
            String link, LocalDate expiresOn) {
        return "Hi " + firstName + ", use this secure link to report maintenance "
                + "issues for unit " + unitNumber + ": " + link
                + " It expires on " + DATE.format(expiresOn)
                + ". Please do not share it.";
    }

    public static String reportedPaymentSubject() {
        return "Tenant reported a payment";
    }

    public static String reportedPaymentBody(String tenantName, String unitNumber, String amount, String mpesaCode) {
        return tenantName + " reported a payment of " + amount + " for unit " + unitNumber
                + " with M-Pesa code " + mpesaCode + ". Confirm it in RentFlow under Payments.";
    }

    public static String reportedProblemSubject() {
        return "Tenant reported a maintenance problem";
    }

    public static String reportedProblemBody(String tenantName, String unitNumber, String title) {
        return tenantName + " reported a problem for unit " + unitNumber + ": " + title
                + ". Open RentFlow under Maintenance to review it.";
    }

    public static String overdueSubject() {
        return "Rent payment overdue";
    }

    public static String overdueBody(String firstName, String amount, String unitNumber,
            java.time.LocalDate dueDate, String description) {
        String what = (description == null || description.isBlank()) ? "rent" : description.trim();
        return "Hi " + firstName + ", your " + what + " of " + amount + " for unit " + unitNumber
                + " was due on " + DATE.format(dueDate) + " and is still outstanding. Please pay as soon as possible.";
    }

    public static String maintenanceUpdateSubject() {
        return "Update on your maintenance request";
    }

    public static String maintenanceUpdateBody(String firstName, String title, String statusText) {
        return "Hi " + firstName + ", your request \"" + title + "\" is now " + statusText + ".";
    }

    public static String passwordResetSubject() {
        return "Reset your RentFlow password";
    }

    public static String passwordResetBody(String firstName, String link) {
        return "Hi " + firstName + ", use this link to choose a new password. It expires in 30 minutes. "
                + "If you did not ask for this, ignore this message. " + link;
    }
}
