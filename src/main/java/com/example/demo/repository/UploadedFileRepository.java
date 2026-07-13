package com.example.demo.repository;

import com.example.demo.entity.UploadedFileEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedFileRepository extends JpaRepository<UploadedFileEntity, UUID> {}
