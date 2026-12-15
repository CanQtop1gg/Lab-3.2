package org.sky.service.model;

import lombok.Getter;
import lombok.ToString;
import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.PromoCodeExpiredException;

import java.time.LocalDate;
import java.util.regex.Pattern;

@Getter
@ToString
public class PromoCode {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9_-]+$");

    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || code.isBlank()) {
            throw new InvalidPromoCodeException("Промокод не может быть пустым");
        }
        if (!CODE_PATTERN.matcher(code).matches()) {
            throw new InvalidPromoCodeException("Промокод содержит недопустимые символы: " + code);
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new InvalidPromoCodeException("Скидка должна быть в диапазоне [0; 100]: " + discountPercent);
        }
        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }

    public void validateExpiration() throws PromoCodeExpiredException {
        if (expirationDate != null && expirationDate.isBefore(LocalDate.now())) {
            throw new PromoCodeExpiredException("Промокод " + code + " просрочен");
        }
    }
}