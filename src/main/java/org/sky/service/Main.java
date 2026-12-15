package org.sky.service;

import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.sky.service.billing.Billing;
import org.sky.service.exception.*;
import org.sky.service.model.*;
import org.sky.service.service.NotificationService;
import org.sky.service.service.impl.EmailNotification;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Slf4j
public class Main {
    public static void main(String[] args) {
        NotificationService emailNotifier = new EmailNotification();
        Billing billing = new Billing(emailNotifier);

        // ========== ДЕМОНСТРАЦИЯ ИСКЛЮЧЕНИЙ (Lab-3.1) ==========

        // Сценарий 1: Успешная регистрация
        try {
            Subscription s1 = new UserSubscription("anna@sky.ru", "+79001234567", "PREMIUM", 500);
            s1.addPromo(new PromoCode("WELCOME20", 20, LocalDate.of(2027, 1, 1)));
            s1.addOption(new Option("4K Video", 150));
            billing.registerSubscription(s1.getOwnerEmail(), s1);
        } catch (DuplicateSubscriptionException | DuplicatePhoneException e) {
            log.error("Ошибка регистрации: {}", e.getMessage());
        }

        // Сценарий 2: Успешная оплата
        System.out.println("\n========== Сценарий 1: УСПЕШНАЯ ОПЛАТА ==========");
        try {
            billing.processPaymentByEmail("anna@sky.ru");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            log.error("Ошибка: {}", e.getMessage());
        }

        // Сценарий 3: Проверяемое исключение
        System.out.println("\n========== Сценарий 2: ПРОВЕРЯЕМОЕ ИСКЛЮЧЕНИЕ ==========");
        try {
            billing.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException e) {
            log.error("ПЕРЕХВАЧЕНО: {}", e.getMessage());
            System.out.println("→ Программа продолжает работать");
        } catch (PromoCodeExpiredException | InsufficientFundsException e) {
            log.error("Ошибка: {}", e.getMessage());
        }

        // Сценарий 4: Непроверяемое исключение
        System.out.println("\n========== Сценарий 3: НЕПРОВЕРЯЕМОЕ ИСКЛЮЧЕНИЕ ==========");
        try {
            Subscription bad = new UserSubscription("bad@sky.ru", "+70000000000", "STANDARD", -100);
        } catch (InvalidSubscriptionException e) {
            log.error("ПЕРЕХВАЧЕНО: {}", e.getMessage());
            System.out.println("→ Подписка с отрицательной ценой не создана");
        }

        // Сценарий 5: некорректный email
        System.out.println("\n========== Сценарий 4: НЕКОРРЕКТНЫЙ EMAIL ==========");
        try {
            Subscription badEmail = new UserSubscription("not-an-email", "+70000000000", "STANDARD", 100);
        } catch (InvalidEmailException e) {
            log.error("ПЕРЕХВАЧЕНО: {}", e.getMessage());
        }

        // Сценарий 6: некорректный телефон
        System.out.println("\n========== Сценарий 5: НЕКОРРЕКТНЫЙ ТЕЛЕФОН ==========");
        try {
            Subscription badPhone = new UserSubscription("test@sky.ru", "not-a-phone", "STANDARD", 100);
        } catch (InvalidPhoneException e) {
            log.error("ПЕРЕХВАЧЕНО: {}", e.getMessage());
        }

        // Сценарий 7: дубликат email
        System.out.println("\n========== Сценарий 6: ДУБЛИКАТ EMAIL ==========");
        try {
            billing.registerSubscription("anna@sky.ru", new UserSubscription("anna@sky.ru", "+79111111111", "STANDARD", 100));
        } catch (DuplicateSubscriptionException e) {
            log.error("ПЕРЕХВАЧЕНО: {}", e.getMessage());
        } catch (DuplicatePhoneException e) {
            throw new RuntimeException(e);
        }

        // ========== ГЕНЕРАЦИЯ ДАННЫХ ЧЕРЕЗ DATAFAKER (Lab-3.2) ==========
        System.out.println("\n========== Генерация 50 пользователей через Datafaker ==========");
        Faker faker = new Faker(new Locale("en"));

        String[] plans = {"STANDARD", "PREMIUM", "VIP"};
        List<Option> availableOptions = List.of(
                new Option("4K Video", 150.0),
                new Option("Ad-Free", 100.0),
                new Option("Multi-screen", 200.0)
        );

        for (int i = 0; i < 50; i++) {
            String email = faker.internet().emailAddress();
            String phone = "+" + faker.number().digits(11);
            String plan = plans[faker.random().nextInt(0, plans.length - 1)];

            double basePrice = switch (plan) {
                case "PREMIUM" -> 500.0;
                case "VIP" -> 1000.0;
                default -> 300.0;
            };

            Subscription sub = UserSubscription.builder()
                    .ownerEmail(email)
                    .phoneNumber(phone)
                    .planName(plan)
                    .basePrice(basePrice)
                    .build();

            for (Option opt : availableOptions) {
                if (faker.random().nextBoolean()) {
                    sub.addOption(opt);
                }
            }

            if (faker.random().nextInt(0, 100) < 30) {
                sub.addPromo(new PromoCode("SALE20", 20.0, LocalDate.of(2027, 12, 31)));
            }

            try {
                billing.registerSubscription(email, sub);
            } catch (DuplicateSubscriptionException | DuplicatePhoneException e) {
                log.warn("Пропуск дубликата: {}", e.getMessage());
            }
        }

        // ========== АНАЛИТИКА ЧЕРЕЗ STREAM API (Lab-3.2) ==========
        System.out.println("\n========== Аналитика (Stream API) ==========");
        System.out.println("Общая выручка: " + String.format("%.2f", billing.calculateTotalRevenue()) + " руб.");

        List<Subscription> vipClients = billing.findVipClients(1000.0);
        System.out.println("Количество VIP-клиентов (чек > 1000): " + vipClients.size());

        System.out.println("Статистика по тарифам: " + billing.getSubscriptionsCountByPlan());

        System.out.println("\n[MAIN] Работа завершена штатно.");
    }
}