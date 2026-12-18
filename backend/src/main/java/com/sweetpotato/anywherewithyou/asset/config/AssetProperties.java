package com.sweetpotato.anywherewithyou.asset.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "awy.assets")
public record AssetProperties(@DefaultValue("16777216") long maximumImagePixels,
		@DefaultValue("1h") Duration pendingTimeout,
		@DefaultValue("100") int cleanupBatchSize) {
}
