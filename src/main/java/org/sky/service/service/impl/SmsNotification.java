package org.sky.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.sky.service.service.NotificationService;

@Slf4j
public class SmsNotification implements NotificationService {
    @Override
    public void sendPaymentConfirmation(String email, String phone, double amount) {
        log.info("SMS → {} ({}) | Подтверждение оплаты: {} руб.", email, phone, String.format("%.2f", amount));
    }
}