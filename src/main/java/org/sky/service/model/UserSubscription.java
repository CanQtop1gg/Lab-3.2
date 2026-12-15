package org.sky.service.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.sky.service.exception.PromoCodeExpiredException;

@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
public class UserSubscription extends Subscription {

    // Ручные конструкторы для обратной совместимости с Lab-3.1
    public UserSubscription(String ownerEmail, String phoneNumber, String planName, double basePrice) {
        super(ownerEmail, phoneNumber, planName, basePrice);
    }

    public UserSubscription(String ownerEmail, String phoneNumber, double basePrice) {
        super(ownerEmail, phoneNumber, "STANDARD", basePrice);
    }

    protected UserSubscription() {}

    @Override
    public double calculateBillingPrice() throws PromoCodeExpiredException {
        double totalDiscount = 0;
        for (PromoCode promo : getAppliedPromos()) {
            promo.validateExpiration();
            totalDiscount += promo.getDiscountPercent();
        }
        if (totalDiscount > 100) totalDiscount = 100;

        double optionsSum = getOptions().stream()
                .mapToDouble(Option::getPrice)
                .sum();

        return (getBasePrice() + optionsSum) * (1 - totalDiscount / 100.0);
    }
}