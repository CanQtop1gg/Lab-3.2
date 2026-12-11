package com.skyservice.service;

import com.skyservice.exception.InvalidSubscriptionException;
import com.skyservice.exception.SubscriptionNotFoundException;
import com.skyservice.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BillingTest {

    private Billing billing;
    private UserSubscription sub1;
    private UserSubscription sub2;

    @BeforeEach
    void setUp() {
        billing = new Billing();

        sub1 = UserSubscription.builder()
                .ownerName("Ivan").email("ivan@test.com").planName("PREMIUM")
                .baseMonthlyPrice(500.0).options(List.of(new Option("4K", 100.0)))
                .appliedPromo(new PromoCode("PROMO", 10.0)).build();

        sub2 = UserSubscription.builder()
                .ownerName("Anna").email("anna@test.com").planName("STANDARD")
                .baseMonthlyPrice(300.0).options(List.of()).build();
    }

    @Test
    void testCalculateBillingPrice_WithOptionsAndPromo() {
        double price = sub1.calculateBillingPrice();
        assertEquals(540.0, price, 0.01);
    }

    @Test
    void testExceptions_NegativePriceAndNotFoundEmail() {
        assertThrows(InvalidSubscriptionException.class, () -> {
            billing.addSubscription(UserSubscription.builder().baseMonthlyPrice(-100).email("bad@test.com").build());
        });

        assertThrows(SubscriptionNotFoundException.class, () -> {
            billing.getSubscriptionByEmail("ghost@test.com");
        });
    }

    @Test
    void testFindVipClients_FilterByPrice() {
        billing.addSubscription(sub1);
        billing.addSubscription(sub2);

        List<UserSubscription> vips = billing.findVipClients(400.0);

        assertEquals(1, vips.size());
        assertEquals("Ivan", vips.get(0).getOwnerName());
    }

    @Test
    void testCalculateTotalRevenue_SumOfSubscriptions() {
        billing.addSubscription(sub1);
        billing.addSubscription(sub2);

        double total = billing.calculateTotalRevenue();

        assertEquals(840.0, total, 0.01);
    }

    @Test
    void testGetSubscriptionsCountByPlan_Grouping() {
        billing.addSubscription(sub1);
        billing.addSubscription(sub2);
        billing.addSubscription(UserSubscription.builder().email("p2@t.com").planName("PREMIUM").baseMonthlyPrice(500).build());

        Map<String, Long> stats = billing.getSubscriptionsCountByPlan();

        assertEquals(2L, stats.get("PREMIUM"));
        assertEquals(1L, stats.get("STANDARD"));
    }

    @Test
    void testPromoCodeApplication_DiscountCalculation() {
        UserSubscription noPromo = UserSubscription.builder().baseMonthlyPrice(1000).email("a@t.com").build();
        UserSubscription withPromo = UserSubscription.builder().baseMonthlyPrice(1000).email("b@t.com")
                .appliedPromo(new PromoCode("HALF", 50.0)).build();

        assertEquals(1000.0, noPromo.calculateBillingPrice());
        assertEquals(500.0, withPromo.calculateBillingPrice());
    }
}