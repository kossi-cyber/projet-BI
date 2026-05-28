package cm.datapulse.bigenerator.model;

import java.time.LocalDateTime;

public record StreamRow(
        Long userId,
        String songId,
        int durationSeconds,
        LocalDateTime streamTime
) {}