package com.motormasters.MotorMastersAI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
public class PhotoUploadControllerIntegrationTests {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private static final String REQUEST_ID = "f7bbb05b-c1eb-4c6b-acf0-5abaf69c3360";

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(this.webApplicationContext).build();
    }

    @Test
    void ShouldUploadPhotosSuccessfully() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("files", "photo1.jpg", "image/jpeg", new byte[]{1,2,3});
        MockMultipartFile file2 = new MockMultipartFile("files", "photo2.png", "image/png", new byte[]{4,5,6});

        mockMvc.perform(multipart("/upload-photos/" + REQUEST_ID)
                .file(file1)
                .file(file2)
                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk());
    }

    @Test
    void ShouldReturnBadRequestWhenTooManyFiles() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile("files", "p1.jpg", "image/jpeg", new byte[]{1});
        MockMultipartFile file2 = new MockMultipartFile("files", "p2.jpg", "image/jpeg", new byte[]{2});
        MockMultipartFile file3 = new MockMultipartFile("files", "p3.jpg", "image/jpeg", new byte[]{3});
        MockMultipartFile file4 = new MockMultipartFile("files", "p4.jpg", "image/jpeg", new byte[]{4});
        MockMultipartFile file5 = new MockMultipartFile("files", "p5.jpg", "image/jpeg", new byte[]{5});
        MockMultipartFile file6 = new MockMultipartFile("files", "p6.jpg", "image/jpeg", new byte[]{6});

        mockMvc.perform(multipart("/upload-photos/" + REQUEST_ID)
                .file(file1)
                .file(file2)
                .file(file3)
                .file(file4)
                .file(file5)
                .file(file6)
                .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isBadRequest());
    }
}
