package hospital.service;

import hospital.model.PaymentTransaction;

/**
 * Abstraction for payment authorization, verification, and refund processing (DIP).
 */
public interface PaymentProcessor {
    PaymentTransaction authorizeDeposit(String patientId, double amount, String details);
    boolean refund(String transactionId, double amount);
    boolean verifyTransaction(String transactionId);
    String createReceipt(String transactionId);
    PaymentTransaction findTransaction(String id);
}
