package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.model.VinData;
import com.motormasters.MotorMastersAI.service.VinDecoderService;
import com.motormasters.MotorMastersAI.service.VinValidatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vin")
@RequiredArgsConstructor
public class VinController {

    private final VinValidatorService vinValidatorService;
    private final VinDecoderService vinDecoderService;

    @PostMapping("/decode")
    public ResponseEntity<VinData> decode(@RequestBody VinRequest request) {
        String vin = request.vin();
        boolean valid = vinValidatorService.isValid(vin);

        if (!valid) {
            return ResponseEntity.badRequest().body(
                    VinData.builder()
                            .vin(vin)
                            .valid(false)
                            .manufacturer("Unknown")
                            .year(-1)
                            .build()
            );
        }

        VinData result = VinData.builder()
                .vin(vin.toUpperCase())
                .valid(true)
                .manufacturer(vinDecoderService.decodeManufacturer(vin))
                .year(vinDecoderService.decodeYear(vin))
                .build();

        return ResponseEntity.ok(result);
    }

    public record VinRequest(String vin) {}
}