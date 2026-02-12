package com.masaratx.filemanagement.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
@ConfigurationProperties(prefix = "aws.s3")
@Getter
@Setter
public class S3Config {

    private String bucketName;
    private String region;
    private String accessKey;
    private String secretKey;
    private String endpoint;

    @Bean
    public S3Client s3Client() {
        String regionStr = (region != null && !region.isEmpty()) ? region : "us-east-1";
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(regionStr))
                .httpClient(UrlConnectionHttpClient.builder().build()); // Explicitly use URLConnection HTTP client

        // Support credentials if provided, otherwise use default credential chain
        if (accessKey != null && !accessKey.isEmpty() && secretKey != null && !secretKey.isEmpty()) {
            AwsBasicCredentials awsCredentials = AwsBasicCredentials.create(accessKey, secretKey);
            builder.credentialsProvider(StaticCredentialsProvider.create(awsCredentials));
        }

        // Support for S3-compatible storage (e.g., MinIO, LocalStack)
        if (endpoint != null && !endpoint.isEmpty()) {
            builder.endpointOverride(URI.create(endpoint));
        }

        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        String regionStr = (region != null && !region.isEmpty()) ? region : "us-east-1";
        S3Presigner.Builder builder = S3Presigner.builder()
                .region(Region.of(regionStr));

        // Support credentials if provided, otherwise use default credential chain
        if (accessKey != null && !accessKey.isEmpty() && secretKey != null && !secretKey.isEmpty()) {
            AwsBasicCredentials awsCredentials = AwsBasicCredentials.create(accessKey, secretKey);
            builder.credentialsProvider(StaticCredentialsProvider.create(awsCredentials));
        }

        // Support for S3-compatible storage (e.g., MinIO, LocalStack)
        if (endpoint != null && !endpoint.isEmpty()) {
            builder.endpointOverride(URI.create(endpoint));
        }

        return builder.build();
    }
}

