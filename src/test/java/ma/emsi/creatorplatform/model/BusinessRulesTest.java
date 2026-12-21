package ma.emsi.creatorplatform.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests des regles metier portees par les entites. */
class BusinessRulesTest {

    private User creator;
    private User otherCreator;
    private User fan;
    private User admin;
    private SubscriptionPlan bronze;
    private SubscriptionPlan gold;
    private Content premiumLevel2;

    @BeforeEach
    void setUp() {
        creator = user(1L, Role.CREATOR);
        otherCreator = user(2L, Role.CREATOR);
        fan = user(3L, Role.FAN);
        admin = user(4L, Role.ADMIN);
        bronze = plan(10L, creator, 1, "29.00");
        gold = plan(11L, creator, 2, "79.00");
        premiumLevel2 = new Content();
        premiumLevel2.setCreator(creator);
        premiumLevel2.setVisibility(Visibility.PREMIUM);
        premiumLevel2.setMinTierLevel(2);
    }

    @Test
    void freeContentIsAccessibleToEveryone() {
        Content free = new Content();
        free.setCreator(creator);
        free.setVisibility(Visibility.FREE);
        assertTrue(free.isAccessibleBy(null, List.of()));
        assertTrue(free.isAccessibleBy(fan, List.of()));
    }

    @Test
    void premiumContentIsLockedForVisitorsAndNonSubscribers() {
        assertFalse(premiumLevel2.isAccessibleBy(null, List.of()));
        assertFalse(premiumLevel2.isAccessibleBy(fan, List.of()));
    }

    @Test
    void premiumContentIsOpenToOwnerAndAdmin() {
        assertTrue(premiumLevel2.isAccessibleBy(creator, List.of()));
        assertTrue(premiumLevel2.isAccessibleBy(admin, List.of()));
        assertFalse(premiumLevel2.isAccessibleBy(otherCreator, List.of()));
    }

    @Test
    void premiumContentRequiresSufficientTier() {
        Subscription low = new Subscription(fan, bronze, LocalDate.now());
        assertFalse(premiumLevel2.isAccessibleBy(fan, List.of(low)));
        Subscription high = new Subscription(fan, gold, LocalDate.now());
        assertTrue(premiumLevel2.isAccessibleBy(fan, List.of(high)));
    }

    @Test
    void premiumContentRequiresSubscriptionToTheSameCreator() {
        SubscriptionPlan foreign = plan(20L, otherCreator, 5, "99.00");
        Subscription s = new Subscription(fan, foreign, LocalDate.now());
        assertFalse(premiumLevel2.isAccessibleBy(fan, List.of(s)));
    }

    @Test
    void cancelledOrExpiredSubscriptionGivesNoAccess() {
        Subscription cancelled = new Subscription(fan, gold, LocalDate.now());
        cancelled.cancel();
        assertFalse(premiumLevel2.isAccessibleBy(fan, List.of(cancelled)));

        Subscription old = new Subscription(fan, gold, LocalDate.now().minusMonths(3));
        assertFalse(old.isActive());
        assertFalse(premiumLevel2.isAccessibleBy(fan, List.of(old)));
    }

    @Test
    void subscriptionLastsOneMonthAndExpires() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        Subscription s = new Subscription(fan, bronze, start);
        assertEquals(LocalDate.of(2026, 12, 1), s.getEndDate());
        assertTrue(s.isActiveOn(LocalDate.of(2026, 12, 1)));
        assertFalse(s.isActiveOn(LocalDate.of(2026, 12, 2)));
        assertTrue(s.expireIfOverdue(LocalDate.of(2026, 12, 2)));
        assertEquals(SubscriptionStatus.EXPIRED, s.getStatus());
    }

    @Test
    void renewExtendsActiveSubscriptionAndRestartsExpiredOne() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        Subscription s = new Subscription(fan, bronze, start);
        s.renewOn(LocalDate.of(2026, 11, 20));
        assertEquals(LocalDate.of(2027, 1, 1), s.getEndDate());

        s.setStatus(SubscriptionStatus.EXPIRED);
        s.renewOn(LocalDate.of(2027, 2, 10));
        assertEquals(LocalDate.of(2027, 2, 10), s.getStartDate());
        assertEquals(LocalDate.of(2027, 3, 10), s.getEndDate());
        assertEquals(SubscriptionStatus.ACTIVE, s.getStatus());
    }

    @Test
    void cancellingTwiceIsRejected() {
        Subscription s = new Subscription(fan, bronze, LocalDate.now());
        s.cancel();
        assertThrows(IllegalStateException.class, s::cancel);
    }

    @Test
    void commissionOf15PercentAndCreatorShare() {
        Payment p = new Payment();
        p.setAmount(new BigDecimal("79.00"));
        p.applyCommissionRate(new BigDecimal("0.15"));
        assertEquals(new BigDecimal("11.85"), p.getCommission());
        assertEquals(new BigDecimal("67.15"), p.computeCreatorShare());
        assertEquals(p.getAmount(), p.getCommission().add(p.computeCreatorShare()));
    }

    @Test
    void commissionIsRoundedToTheCent() {
        Payment p = new Payment();
        p.setAmount(new BigDecimal("33.33"));
        p.applyCommissionRate(new BigDecimal("0.15"));
        assertEquals(new BigDecimal("5.00"), p.getCommission());
        assertEquals(new BigDecimal("28.33"), p.computeCreatorShare());
    }

    @Test
    void invalidCommissionRateIsRejected() {
        Payment p = new Payment();
        p.setAmount(BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class, () -> p.applyCommissionRate(new BigDecimal("1.5")));
        assertThrows(IllegalArgumentException.class, () -> p.applyCommissionRate(new BigDecimal("-0.1")));
    }

    private static User user(Long id, Role role) {
        User u = new User("u" + id, "u" + id + "@test.ma", "x", role);
        u.setId(id);
        return u;
    }

    private static SubscriptionPlan plan(Long id, User creator, int tier, String price) {
        SubscriptionPlan p = new SubscriptionPlan();
        p.setId(id);
        p.setCreator(creator);
        p.setTierLevel(tier);
        p.setName("Plan " + tier);
        p.setMonthlyPrice(new BigDecimal(price));
        return p;
    }
}
