//package com.karrman.rider.service;
//
//import com.karrman.rider.config.S3ConfigProperties;
//import org.springframework.stereotype.Service;
//import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
//import software.amazon.awssdk.regions.Region;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.model.PutObjectRequest;
//import software.amazon.awssdk.services.s3.model.S3Exception;
//import software.amazon.awssdk.services.s3.presigner.S3Presigner;
//import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
//import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
//import software.amazon.awssdk.core.sync.RequestBody;
//
//import java.net.URL;
//import java.time.Duration;
//
//@Service
//public class S3Service {
//
//    private final S3ConfigProperties config;
//    private final S3Client s3;
//    private final S3Presigner presigner;
//
//    public S3Service(S3ConfigProperties config) {
//        this.config = config;
//
//        // Create a standard S3 client (for uploads, reads)
//        this.s3 = S3Client.builder()
//                .region(Region.of(config.getRegion()))
//                .credentialsProvider(DefaultCredentialsProvider.create())
//                .build();
//
//        // Create a presigner (for generating pre-signed URLs)
//        this.presigner = S3Presigner.builder()
//                .region(Region.of(config.getRegion()))
//                .credentialsProvider(DefaultCredentialsProvider.create())
//                .build();
//    }
//
//    /** Uploads a small file directly to S3. */
//    public void uploadObject(String key, byte[] data) {
//        try {
//            PutObjectRequest request = PutObjectRequest.builder()
//                    .bucket(config.getBucket())
//                    .key(key)
//                    .build();
//
//            s3.putObject(request, RequestBody.fromBytes(data));
//        } catch (S3Exception e) {
//            throw new RuntimeException("S3 upload failed: " + e.awsErrorDetails().errorMessage(), e);
//        }
//    }
//
//    /** Generates a pre-signed upload URL valid for the given duration. */
//    public URL generatePresignedUploadUrl(String key, Duration expiry) {
//        PutObjectRequest request = PutObjectRequest.builder()
//                .bucket(config.getBucket())
//                .key(key)
//                .build();
//
//        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
//                .signatureDuration(expiry)
//                .putObjectRequest(request)
//                .build();
//
//        PresignedPutObjectRequest presignedRequest = presigner.presignPutObject(presignRequest);
//        return presignedRequest.url();
//    }
//}


package com.karrman.rider.service;

import com.karrman.rider.config.S3ConfigProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.time.Duration;

/**
 * S3Service — Hybrid Mode
 * ------------------------
 * ✅ Works with AWS S3 in production
 * ✅ Works with local disk when S3 credentials are not provided
 */
@Service
public class S3Service {

    private final S3ConfigProperties props;
    private final S3Client s3Client;
    private final S3Presigner presigner;
    private final boolean localMode;

    public S3Service(S3ConfigProperties props) {
        this.props = props;
        this.localMode = (props.getAccessKey() == null || props.getSecretKey() == null);

        if (localMode) {
            System.out.println("⚙️  Running in LOCAL S3 mode — files will be saved to /tmp/s3/");
            this.s3Client = null;
            this.presigner = null;
        } else {
            AwsBasicCredentials creds = AwsBasicCredentials.create(
                    props.getAccessKey(),
                    props.getSecretKey()
            );
            Region region = Region.of(props.getRegion());
            this.s3Client = S3Client.builder()
                    .region(region)
                    .credentialsProvider(StaticCredentialsProvider.create(creds))
                    .build();
            this.presigner = S3Presigner.builder()
                    .region(region)
                    .credentialsProvider(StaticCredentialsProvider.create(creds))
                    .build();

            System.out.println("✅ Connected to AWS S3 bucket: " + props.getBucket());
        }
    }

    /** Generate a presigned upload URL or local placeholder */
    public URL generatePresignedUploadUrl(String key, Duration duration) {
        try {
            if (localMode) {
                // Local file path simulation
                File file = new File("/tmp/s3/" + key);
                file.getParentFile().mkdirs();
                file.createNewFile();
                return file.toURI().toURL();
            }

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(props.getBucket())
                    .key(key)
                    .build();

            PresignedPutObjectRequest presignedRequest = presigner.presignPutObject(presign ->
                    presign.signatureDuration(duration)
                            .putObjectRequest(putObjectRequest));

            return presignedRequest.url();

        } catch (IOException e) {
            throw new RuntimeException("Failed to create local file or presigned URL", e);
        }
    }

    /** Local-only helper: write content to fake S3 file */
    public void uploadLocalFile(String key, byte[] content) {
        if (!localMode) throw new IllegalStateException("uploadLocalFile is for local mode only");

        try {
            File file = new File("/tmp/s3/" + key);
            file.getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(content);
            }
            System.out.println("💾 Saved local S3 file: " + file.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
