package com.motormasters.MotorMastersAI.unit;

import com.motormasters.MotorMastersAI.entity.CarPhoto;
import com.motormasters.MotorMastersAI.repository.CarPhotoRepository;
import com.motormasters.MotorMastersAI.service.PhotoUploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PhotoUploadServiceTest {

    private CarPhotoRepository repository;
    private PhotoUploadService service;

    @BeforeEach
    void setUp() {
        repository = mock(CarPhotoRepository.class);
        service = new PhotoUploadService(repository);
    }

    @Test
    void uploadPhotos_savesAllFiles() throws Exception {
        // Arrange
        String requestId = "REQ123";

        MultipartFile file1 = mock(MultipartFile.class);
        when(file1.getOriginalFilename()).thenReturn("photo1.jpg");
        when(file1.getContentType()).thenReturn("image/jpeg");
        when(file1.getBytes()).thenReturn(new byte[]{1, 2, 3});

        MultipartFile file2 = mock(MultipartFile.class);
        when(file2.getOriginalFilename()).thenReturn("photo2.png");
        when(file2.getContentType()).thenReturn("image/png");
        when(file2.getBytes()).thenReturn(new byte[]{4, 5, 6, 7});

        List<MultipartFile> files = Arrays.asList(file1, file2);

        // Act
        service.uploadPhotos(requestId, files);

        // Assert
        ArgumentCaptor<CarPhoto> captor = ArgumentCaptor.forClass(CarPhoto.class);
        verify(repository, times(2)).save(captor.capture());

        List<CarPhoto> savedPhotos = captor.getAllValues();

        // Check first photo
        CarPhoto saved1 = savedPhotos.get(0);
        assertEquals("REQ123", saved1.getRequestId());
        assertEquals("photo1.jpg", saved1.getFileName());
        assertEquals("image/jpeg", saved1.getFileType());
        assertArrayEquals(new byte[]{1, 2, 3}, saved1.getImageData());

        // Check second photo
        CarPhoto saved2 = savedPhotos.get(1);
        assertEquals("REQ123", saved2.getRequestId());
        assertEquals("photo2.png", saved2.getFileName());
        assertEquals("image/png", saved2.getFileType());
        assertArrayEquals(new byte[]{4, 5, 6, 7}, saved2.getImageData());
    }

    @Test
    void uploadPhotos_throwsRuntimeException_onSaveError() throws Exception {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("photo.jpg");
        when(file.getContentType()).thenReturn("image/jpeg");
        when(file.getBytes()).thenReturn(new byte[]{1, 2, 3});

        doThrow(new RuntimeException("DB error")).when(repository).save(any(CarPhoto.class));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.uploadPhotos("REQ999", List.of(file)));

        assertEquals("Failed to store photo", exception.getMessage());
    }
}