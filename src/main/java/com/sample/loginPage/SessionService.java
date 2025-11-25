package com.sample.loginPage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

    public class SessionService {

        private final Map<String, String> sessions = new ConcurrentHashMap<>();

        // create token
        public String createSession(String identifier) {
            String token = UUID.randomUUID().toString();
            sessions.put(token, identifier);
            return token;
        }

        // validate token
        public String getIdentifierFromToken(String token) {
            return sessions.get(token);
        }
    }

