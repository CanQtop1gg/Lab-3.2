package com.skyservice.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@ToString
@SuperBuilder
public abstract class Subscription {
    private String planName;
    private double baseMonthlyPrice;

    public abstract double calculateBillingPrice();
}