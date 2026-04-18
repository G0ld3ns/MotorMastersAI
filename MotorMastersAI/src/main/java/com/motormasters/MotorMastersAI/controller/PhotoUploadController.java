package com.motormasters.MotorMastersAI.controller;

import com.motormasters.MotorMastersAI.service.PhotoUploadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/upload-photos")
@CrossOrigin(origins = "http://localhost:5173")
public class PhotoUploadController {

    private final PhotoUploadService service;

    public PhotoUploadController(PhotoUploadService service) {
        this.service = service;
    }

    @PostMapping("/{requestId}")
    public ResponseEntity<?> uploadPhotos(
            @PathVariable String requestId,
            @RequestParam("files") List<MultipartFile> files
    ) {

        if (files.isEmpty() || files.size() > 5) {
            return ResponseEntity.badRequest().body("Upload 1-5 images");
        }

        service.uploadPhotos(requestId, files);

        return ResponseEntity.ok().build();
    }
}