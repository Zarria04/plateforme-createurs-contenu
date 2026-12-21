package ma.emsi.creatorplatform.util;

import java.math.BigDecimal;

/** Parametres de la plateforme. Le taux de commission est surchargeable par PLATFORM_COMMISSION_RATE. */
public final class AppConfig {

    /** Commission prelevee par la plateforme sur chaque paiement : 15 %. */
    public static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("0.15");

    private AppConfig() {
    }

    public static BigDecimal commissionRate() {
        String v = System.getProperty("PLATFORM_COMMISSION_RATE", System.getenv("PLATFORM_COMMISSION_RATE"));
        if (v != null && !v.isBlank()) {
            try {
                BigDecimal rate = new BigDecimal(v.trim());
                if (rate.signum() >= 0 && rate.compareTo(BigDecimal.ONE) < 0) {
                    return rate;
                }
            } catch (NumberFormatException ignored) {
                // valeur invalide : on garde le taux par defaut
            }
        }
        return DEFAULT_COMMISSION_RATE;
    }
}
