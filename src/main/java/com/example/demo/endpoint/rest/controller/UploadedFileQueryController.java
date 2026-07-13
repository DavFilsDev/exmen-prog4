package com.example.demo.endpoint.rest.controller;

import com.example.demo.dto.UploadedFileResponse;
import com.example.demo.entity.UploadedFileEntity;
import com.example.demo.repository.UploadedFileRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/files")
@AllArgsConstructor
public class UploadedFileQueryController {

    private final UploadedFileRepository uploadedFileRepository;

    @GetMapping
    public List<UploadedFileResponse> findAll() {
        return uploadedFileRepository.findAll().stream().map(this::toResponse).toList();
    }

    private UploadedFileResponse toResponse(UploadedFileEntity entity) {
        return new UploadedFileResponse(
                entity.getId(), entity.getNomFichier(), entity.getEmail(), entity.getCreatedAt());
    }
}