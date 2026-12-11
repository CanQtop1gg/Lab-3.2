package com.skyservice.service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EmailNotification {
    public void sendNotification(String email) {
        log.info("Успешно отправлено уведомление на {}", email);
    }
}