package com.groupeisi.productservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
public class MinioService {

    private final S3Client s3Client;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public MinioService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Upload un fichier vers MinIO et retourne l'URL de l'objet.
     */
    public String uploadFile(MultipartFile file, UUID lotId) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".jpg";

        // Clé de l'objet: lotId/photo_uuid.ext
        String objectKey = String.format("lots/%s/%s%s",
                lotId.toString(),
                UUID.randomUUID().toString(),
                fileExtension);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        // Retourne l'URL de l'objet (utilisable si MinIO est exposé publiquement)
        return String.format("%s/%s/%s",
                s3Client.serviceClientConfiguration().endpointOverride().get().toString(),
                bucketName,
                objectKey);
    }
}