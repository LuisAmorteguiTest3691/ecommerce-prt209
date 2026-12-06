package com.thomasgreg.ecommerce.api.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController
{
    @GetMapping
    public Map<String, Object> get()
    {
        return Map.of(
                "status", "OK",
                "service", "ecommerce-api",
                "timestamp", LocalDateTime.now().toString()
        );
    }
}