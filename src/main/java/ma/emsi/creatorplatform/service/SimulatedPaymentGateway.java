package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.model.Payment;

import java.math.BigDecimal;

/**
 * Passerelle simulee : accepte tout paiement dont le montant est positif et
 * inferieur au plafond de 10 000 MAD par transaction.
 */
public class SimulatedPaymentGateway implements PaymentGateway {

    static final BigDecimal MAX_PER_TRANSACTION = new BigDecimal("10000.00");

    @Override
    public boolean charge(Payment payment) {
        BigDecimal amount = payment.getAmount();
        return amount != null && amount.signum() > 0 && amount.compareTo(MAX_PER_TRANSACTION) <= 0;
    }
}
