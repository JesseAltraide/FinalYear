package com.example.finalyearproject.service;

import com.example.finalyearproject.model.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;

@Service
public class S3Service {

    @Autowired
    private S3Client s3Client;

    @Autowired
    private UserService userService;

    @Value("${aws.bucket.name}")
    private String bucketName;

    public String uploadFile(MultipartFile file, String courseCode, Integer week) throws IOException {

        String fileName = file.getOriginalFilename();

        String key = "courses/" + courseCode + "/week" + week + "/"
                + System.currentTimeMillis() + "-" + fileName;

        s3Client.putObject(
                PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build(),
                RequestBody.fromBytes(file.getBytes()));

        return key;
    }

    public byte[] downloadFile(String key) {
        try{
            ResponseBytes<GetObjectResponse> objectAsBytes = s3Client.getObjectAsBytes(GetObjectRequest
                    .builder()
                    .bucket(bucketName)
                    .key(key)
                    .build());

            return objectAsBytes.asByteArray();
        }catch (S3Exception e){
            throw new RuntimeException("Failed to download file!", e);
        }
    }


}
