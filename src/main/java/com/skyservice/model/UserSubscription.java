package com.skyservice.model;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.List;

@Getter
@Setter
@ToString(callSuper = true)
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class UserSubscription extends Subscription {
    private String ownerName;
    private String email;

    @Builder.Default
    private List<Option> options = List.of();
    private PromoCode appliedPromo;

    @Override
    public double calculateBillingPrice() {
        double optionsSum = options.stream().mapToDouble(Option::getPrice).sum();
        double total = getBaseMonthlyPrice() + optionsSum;

        if (appliedPromo != null) {
            total -= total * (appliedPromo.getDiscountPercent() / 100.0);
        }
        return total;
    }
}