package ma.emsi.creatorplatform.service;

import ma.emsi.creatorplatform.dao.*;
import ma.emsi.creatorplatform.model.*;
import ma.emsi.creatorplatform.util.JpaUtil;
import ma.emsi.creatorplatform.util.Json;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Statistiques des tableaux de bord (createur et administrateur).
 * Les resultats sont des Map pour etre lus directement en EL dans les JSP.
 */
public class StatsService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    public Map<String, Object> creatorDashboard(User creator) {
        return JpaUtil.read(em -> {
            Map<String, Object> s = new LinkedHashMap<>();
            ContentViewDao views = new ContentViewDao(em);
            PaymentDao payments = new PaymentDao(em);
            SubscriptionDao subs = new SubscriptionDao(em);

            List<Payment> earned = payments.findCompletedByBeneficiary(creator);
            BigDecimal gross = sum(earned, Payment::getAmount);
            BigDecimal net = sum(earned, Payment::computeCreatorShare);
            BigDecimal tips = sum(earned.stream().filter(p -> p.getType() == PaymentType.TIP).toList(), Payment::computeCreatorShare);

            s.put("totalViews", views.countByCreator(creator));
            s.put("activeSubscribers", subs.countActiveSubscribers(creator));
            s.put("contentCount", new ContentDao(em).countByCreator(creator));
            s.put("grossRevenue", gross);
            s.put("netRevenue", net);
            s.put("tipsRevenue", tips);
            s.put("subscriptionRevenue", net.subtract(tips));

            // Vues des 30 derniers jours
            LocalDate today = LocalDate.now();
            LocalDate start = today.minusDays(29);
            Map<LocalDate, Long> perDay = views.viewDatesSince(creator, start.atStartOfDay()).stream()
                    .collect(Collectors.groupingBy(LocalDateTime::toLocalDate, Collectors.counting()));
            List<String> dayLabels = new ArrayList<>();
            List<Long> dayValues = new ArrayList<>();
            for (LocalDate d = start; !d.isAfter(today); d = d.plusDays(1)) {
                dayLabels.add(DAY.format(d));
                dayValues.add(perDay.getOrDefault(d, 0L));
            }
            s.put("viewsLabels", Json.strings(dayLabels));
            s.put("viewsValues", Json.numbers(dayValues));
            s.put("views30", dayValues.stream().mapToLong(Long::longValue).sum());

            // Revenus nets par mois (6 derniers mois)
            putMonthly(s, "revenue", earned, Payment::computeCreatorShare);

            // Abonnes actifs par plan
            List<SubscriptionPlan> plans = new SubscriptionPlanDao(em).findByCreator(creator, false);
            List<Subscription> creatorSubs = subs.findByCreator(creator);
            List<String> planLabels = new ArrayList<>();
            List<Long> planValues = new ArrayList<>();
            for (SubscriptionPlan p : plans) {
                planLabels.add(p.getName());
                planValues.add(creatorSubs.stream().filter(x -> x.getPlan().equals(p) && x.isActive()).count());
            }
            s.put("planLabels", Json.strings(planLabels));
            s.put("planValues", Json.numbers(planValues));

            // Top contenus
            List<Map<String, Object>> top = new ArrayList<>();
            for (Object[] row : views.topContents(creator, 5)) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", row[0]);
                m.put("title", row[1]);
                m.put("views", row[2]);
                top.add(m);
            }
            s.put("topContents", top);
            s.put("recentTips", new TipDao(em).findByCreator(creator, 5));
            return s;
        });
    }

    public Map<String, Object> adminDashboard() {
        return JpaUtil.read(em -> {
            Map<String, Object> s = new LinkedHashMap<>();
            UserDao users = new UserDao(em);
            PaymentDao payments = new PaymentDao(em);
            s.put("fans", users.countByRole(Role.FAN));
            s.put("creators", users.countByRole(Role.CREATOR));
            s.put("admins", users.countByRole(Role.ADMIN));
            s.put("contents", new ContentDao(em).count());
            s.put("flagged", new ContentDao(em).countFlagged());
            s.put("activeSubscriptions", new SubscriptionDao(em).countAllActive());
            s.put("volume", payments.sumAmountCompleted());
            s.put("commission", payments.sumCommissionCompleted());
            s.put("transactions", payments.count());

            List<Payment> recent = payments.findCompletedSince(YearMonth.now().minusMonths(5).atDay(1).atStartOfDay());
            putMonthly(s, "volume", recent, Payment::getAmount);
            putMonthly(s, "commission", recent, Payment::getCommission);

            // Classement des createurs par revenu net
            Map<User, BigDecimal> byCreator = new HashMap<>();
            for (Payment p : payments.search(null, PaymentStatus.COMPLETED, null, null, null)) {
                byCreator.merge(p.getBeneficiary(), p.computeCreatorShare(), BigDecimal::add);
            }
            List<Map<String, Object>> top = byCreator.entrySet().stream()
                    .sorted(Map.Entry.<User, BigDecimal>comparingByValue().reversed())
                    .limit(5)
                    .map(e -> {
                        Map<String, Object> m = new HashMap<>();
                        m.put("creator", e.getKey());
                        m.put("revenue", e.getValue());
                        return m;
                    }).toList();
            s.put("topCreators", top);
            s.put("roleLabels", Json.strings(List.of("Fans", "Createurs", "Administrateurs")));
            s.put("roleValues", Json.numbers(List.of((Long) s.get("fans"), (Long) s.get("creators"), (Long) s.get("admins"))));
            return s;
        });
    }

    private static void putMonthly(Map<String, Object> s, String prefix, List<Payment> payments,
                                   Function<Payment, BigDecimal> value) {
        YearMonth now = YearMonth.now();
        Map<YearMonth, BigDecimal> perMonth = new HashMap<>();
        for (Payment p : payments) {
            if (p.getPaidAt() != null) {
                perMonth.merge(YearMonth.from(p.getPaidAt()), value.apply(p), BigDecimal::add);
            }
        }
        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth m = now.minusMonths(i);
            labels.add(MONTH.format(m));
            values.add(perMonth.getOrDefault(m, BigDecimal.ZERO));
        }
        s.put(prefix + "Labels", Json.strings(labels));
        s.put(prefix + "Values", Json.numbers(values));
    }

    private static BigDecimal sum(List<Payment> payments, Function<Payment, BigDecimal> f) {
        return payments.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
