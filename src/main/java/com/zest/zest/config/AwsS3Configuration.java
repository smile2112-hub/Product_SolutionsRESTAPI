package com.zest.zest.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class AwsS3Configuration {

    @Bean(destroyMethod = "close")
    public S3Client s3Client(@Value("${AWS_REGION:us-east-1}") String region) {
        return S3Client.builder()
                .region(Region.of(region))
                .build();
    }
}
