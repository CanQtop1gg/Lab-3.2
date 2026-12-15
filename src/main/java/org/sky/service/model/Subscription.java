package org.sky.service.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.sky.service.exception.*;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Getter
@Setter
@ToString
@SuperBuilder
public abstract class Subscription {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{10,15}$");

    protected String ownerEmail;
    protected String phoneNumber;
    protected String planName;
    protected double basePrice;

    @Builder.Default
    protected List<PromoCode> appliedPromos;

    @Builder.Default
    protected List<Option> options;

    // Основной конструктор с явной инициализацией списков
    protected Subscription(String ownerEmail, String phoneNumber, String planName, double basePrice) {
        validateEmail(ownerEmail);
        validatePhone(phoneNumber);
        if (basePrice <= 0) {
            throw new InvalidSubscriptionException(
                    "Базовая стоимость подписки должна быть > 0, получено: " + basePrice);
        }
        this.ownerEmail = ownerEmail;
        this.phoneNumber = phoneNumber;
        this.planName = planName;
        this.basePrice = basePrice;
        // ⬇️ ЯВНАЯ ИНИЦИАЛИЗАЦИЯ — это решает проблему
        this.appliedPromos = new ArrayList<>();
        this.options = new ArrayList<>();
    }

    // Пустой конструктор для @SuperBuilder
    protected Subscription() {
        this.appliedPromos = new ArrayList<>();
        this.options = new ArrayList<>();
    }

    public static void validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new InvalidEmailException("Некорректный email: " + email);
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new InvalidPhoneException("Некорректный номер телефона: " + phone);
        }
    }

    public void addPromo(PromoCode promo) {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод не может быть null");
        }
        if (appliedPromos == null) {
            appliedPromos = new ArrayList<>();
        }
        appliedPromos.add(promo);
    }

    public void addOption(Option option) {
        if (option == null) {
            throw new IllegalArgumentException("Опция не может быть null");
        }
        if (options == null) {
            options = new ArrayList<>();
        }
        options.add(option);
    }

    public abstract double calculateBillingPrice() throws PromoCodeExpiredException, InsufficientFundsException;
}