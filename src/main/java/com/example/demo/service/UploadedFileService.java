package com.example.demo.service;

import com.example.demo.entity.UploadedFileEntity;
import com.example.demo.file.bucket.BucketComponent;
import com.example.demo.repository.UploadedFileRepository;
import java.io.File;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@AllArgsConstructor
public class UploadedFileService {

    private final UploadedFileRepository uploadedFileRepository;
    private final BucketComponent bucketComponent;

    @SneakyThrows
    public UploadedFileEntity storeUpload(String email, MultipartFile file) {
        var entity =
                uploadedFileRepository.save(
                        UploadedFileEntity.builder()
                                .nomFichier(file.getOriginalFilename())
                                .email(email)
                                .createdAt(Instant.now())
                                .build());

        var tempFile = File.createTempFile("upload-" + entity.getId(), extensionOf(file));
        file.transferTo(tempFile);
        bucketComponent.upload(tempFile, originalKey(entity.getId(), file));

        return entity;
    }

    public static String originalKey(UUID id, MultipartFile file) {
        return "uploads/" + id + "/original" + extensionOf(file);
    }

    public static String bwKey(UUID id, MultipartFile file) {
        return "uploads/" + id + "/bw" + extensionOf(file);
    }

    private static String extensionOf(MultipartFile file) {
        var name = file.getOriginalFilename();
        var dot = name == null ? -1 : name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot) : ".jpg";
    }
}