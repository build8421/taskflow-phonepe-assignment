package com.taskflow.backend.dto.response;

import java.util.Map;

public record ProjectStatsResponse(
        long total,
        Map<String, Long> byStatus,
        Map<String, Long> byPriority
) {}
