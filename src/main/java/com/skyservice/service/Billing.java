package com.skyservice.service;

import com.skyservice.exception.InvalidSubscriptionException;
import com.skyservice.exception.SubscriptionNotFoundException;
import com.skyservice.model.UserSubscription;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Billing {
    private final Map<String, UserSubscription> database = new HashMap<>();

    public void addSubscription(UserSubscription sub) {
        if (sub.getBaseMonthlyPrice() < 0) {
            throw new InvalidSubscriptionException("Цена не может быть отрицательной!");
        }
        database.put(sub.getEmail(), sub);
    }

    public UserSubscription getSubscriptionByEmail(String email) {
        return Optional.ofNullable(database.get(email))
                .orElseThrow(() -> new SubscriptionNotFoundException("Клиент с email " + email + " не найден"));
    }

    public List<UserSubscription> findVipClients(double minPrice) {
        return database.values().stream()
                .filter(sub -> sub.calculateBillingPrice() > minPrice)
                .toList();
    }

    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(UserSubscription::calculateBillingPrice)
                .sum();
    }

    public Map<String, Long> getSubscriptionsCountByPlan() {
        return database.values().stream()
                .collect(Collectors.groupingBy(UserSubscription::getPlanName, Collectors.counting()));
    }
}