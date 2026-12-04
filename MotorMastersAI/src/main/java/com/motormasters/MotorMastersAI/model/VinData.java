package com.motormasters.MotorMastersAI.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VinData {
    private String vin;
    private boolean valid;
    private String manufacturer;
    private int year;
}
