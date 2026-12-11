package com.skyservice;

import com.skyservice.model.*;
import com.skyservice.service.*;
import net.datafaker.Faker;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Faker faker = new Faker(new Locale("en"));
        Billing billing = new Billing();
        EmailNotification notifier = new EmailNotification();

        String[] plans = {"STANDARD", "PREMIUM", "VIP"};
        List<Option> availableOptions = List.of(
                new Option("4K Video", 150.0),
                new Option("Ad-Free", 100.0),
                new Option("Multi-screen", 200.0)
        );

        System.out.println("--- Генерация 50 пользователей ---");
        for (int i = 0; i < 50; i++) {
            String name = faker.name().fullName();
            String email = faker.internet().emailAddress();
            String plan = plans[faker.random().nextInt(plans.length)];

            double basePrice = switch (plan) {
                case "PREMIUM" -> 500.0;
                case "VIP" -> 1000.0;
                default -> 300.0;
            };

            List<Option> userOptions = new ArrayList<>();
            for (Option opt : availableOptions) {
                if (faker.random().nextBoolean()) {
                    userOptions.add(opt);
                }
            }

            PromoCode promo = faker.random().nextBoolean() ? new PromoCode("SALE20", 20.0) : null;

            UserSubscription sub = UserSubscription.builder()
                    .ownerName(name)
                    .email(email)
                    .planName(plan)
                    .baseMonthlyPrice(basePrice)
                    .options(userOptions)
                    .appliedPromo(promo)
                    .build();

            billing.addSubscription(sub);
            notifier.sendNotification(email);
        }

        System.out.println("\n--- Аналитика (Stream API) ---");
        System.out.println("Общая выручка: " + String.format("%.2f", billing.calculateTotalRevenue()) + " руб.");

        List<UserSubscription> vipClients = billing.findVipClients(1000.0);
        System.out.println("Количество VIP-клиентов (чек > 1000): " + vipClients.size());

        System.out.println("Статистика по тарифам: " + billing.getSubscriptionsCountByPlan());
    }
}