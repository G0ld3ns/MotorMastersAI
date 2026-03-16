package com.motormasters.MotorMastersAI.service;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class VinDecoderService {

    private static final Map<String, String> WMI_MAP = Map.ofEntries(
            Map.entry("1G1", "Chevrolet (USA)"),
            Map.entry("1HG", "Honda (USA)"),
            Map.entry("1FT", "Ford Truck (USA)"),
            Map.entry("2HG", "Honda (Canada)"),
            Map.entry("3VW", "Volkswagen (Mexico)"),
            Map.entry("JHM", "Honda (Japan)"),
            Map.entry("JN1", "Nissan (Japan)"),
            Map.entry("JT2", "Toyota (Japan)"),
            Map.entry("SAL", "Land Rover (UK)"),
            Map.entry("VF1", "Renault (France)"),
            Map.entry("WBA", "BMW (Germany)"),
            Map.entry("WDD", "Mercedes-Benz (Germany)"),
            Map.entry("WVW", "Volkswagen (Germany)"),
            Map.entry("YV1", "Volvo (Sweden)")
    );

    public String decodeManufacturer(String vin) {
        if (vin == null || vin.length() < 3) return "Unknown";
        String wmi = vin.substring(0, 3).toUpperCase();
        return WMI_MAP.getOrDefault(wmi, "Unknown");
    }
}