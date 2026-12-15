package org.sky.service.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.sky.service.service.NotificationService;

@Slf4j
public class EmailNotification implements NotificationService {
    @Override
    public void sendPaymentConfirmation(String email, String phone, double amount) {
        log.info("EMAIL → {} | Подтверждение оплаты: {} руб.", email, String.format("%.2f", amount));
    }
}