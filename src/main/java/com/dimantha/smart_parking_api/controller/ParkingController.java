package com.dimantha.smart_parking_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ParkingController {
    @GetMapping("/")
    public String home() {
        return "Welcome to Smart Parking Management System API!";
    }
}
