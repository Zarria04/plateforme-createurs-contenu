package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.model.Payment;

/** Passerelle de paiement. Dans ce projet academique, elle est simulee (aucune donnee bancaire n'est collectee). */
public interface PaymentGateway {

    /** @return true si le paiement est accepte. */
    boolean charge(Payment payment);
}
