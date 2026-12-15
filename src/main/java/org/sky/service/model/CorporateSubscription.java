package org.sky.service.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.PromoCodeExpiredException;

@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
public class CorporateSubscription extends Subscription {
    private double balanceLimit;

    public CorporateSubscription(String ownerEmail, String phoneNumber, String planName, double basePrice, double balanceLimit) {
        super(ownerEmail, phoneNumber, planName, basePrice);
        this.balanceLimit = balanceLimit;
    }

    public CorporateSubscription(String ownerEmail, String phoneNumber, double basePrice, double balanceLimit) {
        super(ownerEmail, phoneNumber, "PREMIUM", basePrice);
        this.balanceLimit = balanceLimit;
    }

    protected CorporateSubscription() {}

    @Override
    public double calculateBillingPrice() throws PromoCodeExpiredException, InsufficientFundsException {
        double optionsSum = getOptions().stream()
                .mapToDouble(Option::getPrice)
                .sum();

        double price = getBasePrice() + optionsSum;

        for (PromoCode promo : getAppliedPromos()) {
            promo.validateExpiration();
            price -= price * promo.getDiscountPercent() / 100.0;
        }

        if (price > balanceLimit) {
            throw new InsufficientFundsException(
                    "Недостаточно средств на корпоративном счёте. Нужно: " + price
                            + ", доступно: " + balanceLimit);
        }
        return price;
    }
}