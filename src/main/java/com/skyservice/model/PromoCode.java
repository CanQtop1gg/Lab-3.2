package com.skyservice.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class PromoCode {
    private String code;
    private double discountPercent;
}