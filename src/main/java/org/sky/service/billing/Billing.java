package org.sky.service.billing;

import lombok.extern.slf4j.Slf4j;
import org.sky.service.exception.*;
import org.sky.service.model.Subscription;
import org.sky.service.service.NotificationService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class Billing {
    private final Map<String, Subscription> database = new HashMap<>();
    private final Map<String, Subscription> phoneDatabase = new HashMap<>();
    private final NotificationService notificationService;

    public Billing(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void registerSubscription(String email, Subscription sub)
            throws DuplicateSubscriptionException, DuplicatePhoneException {
        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException(
                    "Пользователь с email " + email + " уже зарегистрирован");
        }
        if (phoneDatabase.containsKey(sub.getPhoneNumber())) {
            throw new DuplicatePhoneException(
                    "Номер телефона " + sub.getPhoneNumber() + " уже зарегистрирован");
        }
        database.put(email, sub);
        phoneDatabase.put(sub.getPhoneNumber(), sub);
        log.info("Зарегистрирован: {} (тел: {})", email, sub.getPhoneNumber());
    }

    public void processPaymentByEmail(String email)
            throws SubscriptionNotFoundException, PromoCodeExpiredException, InsufficientFundsException {
        Subscription sub = database.get(email);
        if (sub == null) {
            throw new SubscriptionNotFoundException(
                    "Пользователь с email " + email + " не зарегистрирован в SkyService!");
        }
        double price = sub.calculateBillingPrice();
        log.info("Оплата по {} | Сумма: {} руб.", email, String.format("%.2f", price));
        notificationService.sendPaymentConfirmation(sub.getOwnerEmail(), sub.getPhoneNumber(), price);
    }

    // ===== Stream API методы (Lab-3.2) =====

    public List<Subscription> findVipClients(double minPrice) {
        return database.values().stream()
                .filter(sub -> {
                    try {
                        return sub.calculateBillingPrice() > minPrice;
                    } catch (Exception e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(sub -> {
                    try {
                        return sub.calculateBillingPrice();
                    } catch (Exception e) {
                        return 0;
                    }
                })
                .sum();
    }

    public Map<String, Long> getSubscriptionsCountByPlan() {
        return database.values().stream()
                .collect(Collectors.groupingBy(
                        Subscription::getPlanName,
                        Collectors.counting()));
    }

    public Map<String, Subscription> getDatabase() {
        return database;
    }
}