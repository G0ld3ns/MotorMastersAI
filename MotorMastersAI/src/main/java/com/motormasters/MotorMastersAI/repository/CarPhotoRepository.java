package com.motormasters.MotorMastersAI.repository;


import com.motormasters.MotorMastersAI.entity.CarPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CarPhotoRepository extends JpaRepository<CarPhoto, UUID> {
}