package com.cibc.ecif_simulator.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

    @GetMapping("/hc-api")
    public String healthCheck() {
        return "UI GOV is running";
    }
}