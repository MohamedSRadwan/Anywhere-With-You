package com.sweetpotato.anywherewithyou.asset.config;

import java.net.URI;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import io.awspring.cloud.autoconfigure.s3.S3ClientCustomizer;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.providers.AwsRegionProvider;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@EnableScheduling
@EnableConfigurationProperties({StorageProperties.class, AssetProperties.class})
public class AssetConfig {
	@Bean
	S3ClientCustomizer s3ChecksumCustomizer() {
		return builder -> builder
				.requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
				.responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED);
	}

	@Bean
	@ConditionalOnMissingBean
	S3Presigner s3Presigner(AwsCredentialsProvider credentialsProvider,
			AwsRegionProvider regionProvider,
			@Value("${spring.cloud.aws.s3.endpoint}") String endpoint) {
		return S3Presigner.builder().credentialsProvider(credentialsProvider)
				.region(regionProvider.getRegion())
				.endpointOverride(URI.create(endpoint))
				.serviceConfiguration(
						S3Configuration.builder().pathStyleAccessEnabled(true).build())
				.build();
	}

	@Bean
	@ConditionalOnMissingBean
	Clock clock() {
		return Clock.systemUTC();
	}
}
