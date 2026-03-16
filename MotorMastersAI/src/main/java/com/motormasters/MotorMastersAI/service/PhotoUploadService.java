package com.motormasters.MotorMastersAI.service;

import com.motormasters.MotorMastersAI.entity.CarPhoto;
import com.motormasters.MotorMastersAI.repository.CarPhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PhotoUploadService {
    private final CarPhotoRepository repository;

    public void uploadPhotos(String requestId, List<MultipartFile> files) {

        for (MultipartFile file : files) {

            try {

                CarPhoto photo = new CarPhoto();
                photo.setRequestId(requestId);
                photo.setFileName(file.getOriginalFilename());
                photo.setFileType(file.getContentType());
                photo.setImageData(file.getBytes());

                repository.save(photo);

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Failed to store photo");
            }

        }

        sendToGeminiAsync(requestId);
    }

    @Async
    public void sendToGeminiAsync(String requestId) {

        // Mock Gemini integration
        System.out.println("Sending photos for analysis: " + requestId);

    }

}
