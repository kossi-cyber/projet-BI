package cm.datapulse.bigenerator.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "raw_stream_events", schema = "staging")
public class RawStreamEvent {

    @Id
    @Column(name = "event_id")
    private String eventId;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "song_id")
    private String songId;

    @Column(name = "song_title")
    private String songTitle;

    @Column(name = "artist_name")
    private String artistName;

    @Column(name = "listening_duration_seconds")
    private Integer listeningDurationSeconds;

    @Column(name = "event_timestamp")
    private LocalDateTime eventTimestamp;
}