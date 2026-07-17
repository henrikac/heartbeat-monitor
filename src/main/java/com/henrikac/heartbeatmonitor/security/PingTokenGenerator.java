package com.henrikac.heartbeatmonitor.security;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PingTokenGenerator {
    public String generate() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
