package com.sweetpotato.anywherewithyou.user.dto;

public record UserStatisticsDTO(
        long totalUsers,
        long activeUsers,
        long deactivatedUsers,
        long adminUsers,
        long moderatorUsers,
        long normalUsers
) {}