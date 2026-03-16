package com.motormasters.MotorMastersAI.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "car_photos")
@Getter
@Setter
public class CarPhoto {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "request_id", nullable = false)
    private String requestId;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Lob
    @Column(name = "image_data", columnDefinition = "MEDIUMBLOB")
    private byte[] imageData;

}
