package org.sky.service.billing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sky.service.exception.*;
import org.sky.service.model.*;
import org.sky.service.service.impl.EmailNotification;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BillingTest {

    private Billing billing;
    private UserSubscription sub1;
    private UserSubscription sub2;

    @BeforeEach
    void setUp() {
        billing = new Billing(new EmailNotification());

        sub1 = new UserSubscription("ivan@test.com", "+79001111111", "PREMIUM", 500);
        sub1.addPromo(new PromoCode("PROMO10", 10, LocalDate.of(2027, 12, 31)));
        sub1.addOption(new Option("4K", 100));

        sub2 = new UserSubscription("anna@test.com", "+79002222222", "STANDARD", 300);
    }

    @Test
    void testCalculateBillingPrice_WithOptionsAndPromo() throws PromoCodeExpiredException {
        // (500 + 100) * (1 - 10/100) = 540
        assertEquals(540.0, sub1.calculateBillingPrice(), 0.01);
    }

    @Test
    void testExceptions_NegativePriceAndNotFoundEmail() {
        assertThrows(InvalidSubscriptionException.class, () -> {
            new UserSubscription("bad@test.com", "+79003333333", "STANDARD", -100);
        });

        assertThrows(SubscriptionNotFoundException.class, () -> {
            billing.processPaymentByEmail("ghost@test.com");
        });
    }

    @Test
    void testFindVipClients_FilterByPrice() throws PromoCodeExpiredException, DuplicateSubscriptionException, DuplicatePhoneException {
        billing.registerSubscription(sub1.getOwnerEmail(), sub1);
        billing.registerSubscription(sub2.getOwnerEmail(), sub2);

        List<Subscription> vips = billing.findVipClients(400.0);

        assertEquals(1, vips.size());
        assertEquals("ivan@test.com", vips.get(0).getOwnerEmail());
    }

    @Test
    void testCalculateTotalRevenue_SumOfSubscriptions() throws PromoCodeExpiredException, DuplicateSubscriptionException, DuplicatePhoneException {
        billing.registerSubscription(sub1.getOwnerEmail(), sub1);
        billing.registerSubscription(sub2.getOwnerEmail(), sub2);

        double total = billing.calculateTotalRevenue();

        // sub1: 540, sub2: 300
        assertEquals(840.0, total, 0.01);
    }

    @Test
    void testGetSubscriptionsCountByPlan_Grouping() throws DuplicateSubscriptionException, DuplicatePhoneException {
        billing.registerSubscription(sub1.getOwnerEmail(), sub1);
        billing.registerSubscription(sub2.getOwnerEmail(), sub2);

        UserSubscription sub3 = new UserSubscription("p2@t.com", "+79004444444", "PREMIUM", 500);
        billing.registerSubscription(sub3.getOwnerEmail(), sub3);

        Map<String, Long> stats = billing.getSubscriptionsCountByPlan();

        assertEquals(2L, stats.get("PREMIUM"));
        assertEquals(1L, stats.get("STANDARD"));
    }

    @Test
    void testPromoCodeApplication_DiscountCalculation() throws PromoCodeExpiredException {
        UserSubscription noPromo = new UserSubscription("a@t.com", "+79005555555", "VIP", 1000);
        UserSubscription withPromo = new UserSubscription("b@t.com", "+79006666666", "VIP", 1000);
        withPromo.addPromo(new PromoCode("HALF", 50, LocalDate.of(2027, 12, 31)));

        assertEquals(1000.0, noPromo.calculateBillingPrice(), 0.01);
        assertEquals(500.0, withPromo.calculateBillingPrice(), 0.01);
    }

    @Test
    void testDuplicatePhoneException() throws DuplicateSubscriptionException, DuplicatePhoneException {
        billing.registerSubscription(sub1.getOwnerEmail(), sub1);

        UserSubscription duplicatePhone = new UserSubscription("new@test.com", "+79001111111", "STANDARD", 200);

        assertThrows(DuplicatePhoneException.class, () -> {
            billing.registerSubscription("new@test.com", duplicatePhone);
        });
    }
}