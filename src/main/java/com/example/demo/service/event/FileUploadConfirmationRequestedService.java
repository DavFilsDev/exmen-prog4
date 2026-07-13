package com.example.demo.service.event;

import com.example.demo.endpoint.event.model.FileUploadConfirmationRequested;
import com.example.demo.file.bucket.BucketComponent;
import com.example.demo.mail.Email;
import com.example.demo.mail.Mailer;
import com.example.demo.repository.UploadedFileRepository;
import com.example.demo.service.ImageGrayscaleConverter;
import jakarta.mail.internet.InternetAddress;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FileUploadConfirmationRequestedService
    implements Consumer<FileUploadConfirmationRequested> {

  private static final Duration LINK_DURATION = Duration.ofDays(7);

  private final UploadedFileRepository uploadedFileRepository;
  private final Mailer mailer;
  private final BucketComponent bucketComponent;
  private final ImageGrayscaleConverter grayscaleConverter;

  @SneakyThrows
  @Override
  public void accept(FileUploadConfirmationRequested event) {
    var entity =
        uploadedFileRepository
            .findById(event.getFileId())
            .orElseThrow(() -> new IllegalStateException("File not found: " + event.getFileId()));

    var extension = extensionOf(entity.getNomFichier());
    var originalKey = "uploads/" + entity.getId() + "/original" + extension;
    var bwKey = "uploads/" + entity.getId() + "/bw" + extension;

    File originalFile = bucketComponent.download(originalKey);
    File bwFile = File.createTempFile("bw-" + entity.getId(), extension);
    grayscaleConverter.toGrayscale(originalFile, bwFile, extension.replace(".", ""));

    bucketComponent.upload(bwFile, bwKey);
    var downloadUrl = bucketComponent.presign(bwKey, LINK_DURATION);

    mailer.accept(
        new Email(
            new InternetAddress(entity.getEmail()),
            List.of(),
            List.of(),
            "Confirmation d'envoi de fichier",
            """
            <p>Votre fichier <strong>%s</strong> a bien été reçu.</p>
            <p><a href="%s">Télécharger la version noir et blanc</a></p>
            """
                .formatted(entity.getNomFichier(), downloadUrl),
            List.of()));
  }

  private static String extensionOf(String fileName) {
    var dot = fileName == null ? -1 : fileName.lastIndexOf('.');
    return dot >= 0 ? fileName.substring(dot) : ".jpg";
  }
}
