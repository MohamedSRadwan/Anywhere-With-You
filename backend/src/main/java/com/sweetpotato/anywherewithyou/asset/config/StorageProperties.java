package com.sweetpotato.anywherewithyou.asset.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "awy.storage")
public record StorageProperties(@NotBlank String privateBucket,
		@NotBlank String publicBucket, @NotBlank String publicBaseUrl,
		@DefaultValue("30m") Duration presignedUrlTtl) {
}
