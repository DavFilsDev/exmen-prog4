package com.example.demo.dto;

import java.time.Instant;
import java.util.UUID;

public record UploadedFileResponse(UUID id, String nomFichier, String email, Instant createdAt) {}
