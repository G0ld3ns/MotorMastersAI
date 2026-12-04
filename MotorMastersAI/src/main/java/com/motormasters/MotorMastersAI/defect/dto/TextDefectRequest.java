package com.motormasters.MotorMastersAI.defect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TextDefectRequest {

    @NotBlank(message = "Skelbimo tekstas negali būti tuščias")
    @Size(max = 5000, message = "Tekstas negali viršyti 5000 simbolių")
    private String text;

    public TextDefectRequest() {}

    public TextDefectRequest(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}