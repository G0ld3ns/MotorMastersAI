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
    private static final Map<Character, Integer> YEAR_MAP = Map.ofEntries(
            Map.entry('A', 1980), Map.entry('B', 1981), Map.entry('C', 1982),
            Map.entry('D', 1983), Map.entry('E', 1984), Map.entry('F', 1985),
            Map.entry('G', 1986), Map.entry('H', 1987), Map.entry('J', 1988),
            Map.entry('K', 1989), Map.entry('L', 1990), Map.entry('M', 1991),
            Map.entry('N', 1992), Map.entry('P', 1993), Map.entry('R', 1994),
            Map.entry('S', 1995), Map.entry('T', 1996), Map.entry('V', 1997),
            Map.entry('W', 1998), Map.entry('X', 1999), Map.entry('Y', 2000),
            Map.entry('1', 2001), Map.entry('2', 2002), Map.entry('3', 2003),
            Map.entry('4', 2004), Map.entry('5', 2005), Map.entry('6', 2006),
            Map.entry('7', 2007), Map.entry('8', 2008), Map.entry('9', 2009)
    );

    public String decodeManufacturer(String vin) {
        if (vin == null || vin.length() < 3) return "Unknown";
        String wmi = vin.substring(0, 3).toUpperCase();
        return WMI_MAP.getOrDefault(wmi, "Unknown");
    }
    public int decodeYear(String vin) {
        if (vin == null || vin.length() < 10) return -1;
        char yearChar = Character.toUpperCase(vin.charAt(9));
        return YEAR_MAP.getOrDefault(yearChar, -1);
    }
}