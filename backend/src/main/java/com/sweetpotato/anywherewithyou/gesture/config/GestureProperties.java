package com.sweetpotato.anywherewithyou.gesture.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "awy.gestures")
public record GestureProperties(@DefaultValue("5MB") DataSize maximumSize,
		@DefaultValue("10") int maximumUnattached,
		@DefaultValue("24h") Duration unattachedGracePeriod,
		@DefaultValue("100") int cleanupBatchSize) {
}
