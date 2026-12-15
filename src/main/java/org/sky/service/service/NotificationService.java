package org.sky.service.service;

public interface NotificationService {
    void sendPaymentConfirmation(String email, String phone, double amount);
}