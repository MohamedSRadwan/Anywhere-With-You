package com.sweetpotato.anywherewithyou.asset.service;

import java.util.Set;

public record AssetPolicy(Set<String> allowedContentTypes, long maximumSize) {
}
