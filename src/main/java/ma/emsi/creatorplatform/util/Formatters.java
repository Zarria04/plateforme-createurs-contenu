package ma.emsi.creatorplatform.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;

/**
 * Formatage des dates et montants, expose aux JSP sous le nom {@code fmtx}
 * (ex. {@code ${fmtx.money(p.amount)}}, {@code ${fmtx.date(c.publishedAt)}}).
 */
public class Formatters {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String date(TemporalAccessor value) {
        if (value == null) return "";
        if (value instanceof LocalDateTime ldt) return DATE_TIME.format(ldt);
        if (value instanceof LocalDate ld) return DATE.format(ld);
        return value.toString();
    }

    public String money(BigDecimal value) {
        if (value == null) return "0,00 MAD";
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.FRANCE));
        return df.format(value) + " MAD";
    }

    public String percent(BigDecimal rate) {
        if (rate == null) return "";
        return rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + " %";
    }
}
