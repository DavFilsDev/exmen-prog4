package com.example.demo.service.event;

import com.example.demo.endpoint.event.model.FileUploadConfirmationRequested;
import com.example.demo.mail.Email;
import com.example.demo.mail.Mailer;
import com.example.demo.repository.UploadedFileRepository;
import jakarta.mail.internet.InternetAddress;
import java.util.List;
import java.util.function.Consumer;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FileUploadConfirmationRequestedService
        implements Consumer<FileUploadConfirmationRequested> {

    private final UploadedFileRepository uploadedFileRepository;
    private final Mailer mailer;

    @SneakyThrows
    @Override
    public void accept(FileUploadConfirmationRequested event) {
        var entity =
                uploadedFileRepository
                        .findById(event.getFileId())
                        .orElseThrow(() -> new IllegalStateException("File not found: " + event.getFileId()));

        mailer.accept(
                new Email(
                        new InternetAddress(entity.getEmail()),
                        List.of(), List.of(),
                        "Confirmation d'envoi de fichier",
                        "<p>Votre fichier <strong>" + entity.getNomFichier() + "</strong> a bien été reçu.</p>",
                        List.of()));
    }
}