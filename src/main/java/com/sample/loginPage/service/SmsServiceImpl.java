package com.sample.loginPage.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SmsServiceImpl implements SmsService {
    private final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);

    @Override
    public void sendSms(String phoneNumber, String message) {
        // Replace with real SMS provider integration (Twilio, Nexmo, etc.)
        log.info("Mock SMS to {}: {}", phoneNumber, message);
    }
}