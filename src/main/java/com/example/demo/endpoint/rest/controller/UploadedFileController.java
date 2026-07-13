package com.example.demo.endpoint.rest.controller;

import com.example.demo.dto.UploadedFileResponse;
import com.example.demo.entity.UploadedFileEntity;
import com.example.demo.service.UploadedFileService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
@AllArgsConstructor
public class UploadedFileController {

    private final UploadedFileService uploadedFileService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadedFileResponse> upload(
            @RequestParam("email") String email, @RequestParam("file") MultipartFile file) {
        var entity = uploadedFileService.storeUpload(email, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        new UploadedFileResponse(
                                entity.getId(), entity.getNomFichier(), entity.getEmail(), entity.getCreatedAt()));
    }
}