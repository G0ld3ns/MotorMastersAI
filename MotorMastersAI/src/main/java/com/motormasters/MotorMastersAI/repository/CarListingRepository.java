package com.motormasters.MotorMastersAI.repository;

import com.motormasters.MotorMastersAI.model.CarListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarListingRepository extends JpaRepository<CarListing, Long> {
}
