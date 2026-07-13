package com.example.demo.endpoint.rest.controller;

import com.example.demo.dto.UploadedFileResponse;
import com.example.demo.endpoint.event.EventProducer;
import com.example.demo.endpoint.event.model.FileUploadConfirmationRequested;
import com.example.demo.service.UploadedFileService;
import java.util.List;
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
    private final EventProducer<FileUploadConfirmationRequested> eventProducer;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadedFileResponse> upload(
            @RequestParam("email") String email, @RequestParam("file") MultipartFile file) {
        var entity = uploadedFileService.storeUpload(email, file);

        eventProducer.accept(
                List.of(FileUploadConfirmationRequested.builder().fileId(entity.getId()).build()));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        new UploadedFileResponse(
                                entity.getId(), entity.getNomFichier(), entity.getEmail(), entity.getCreatedAt()));
    }
}