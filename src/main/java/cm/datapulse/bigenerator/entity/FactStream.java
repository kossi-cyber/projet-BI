package cm.datapulse.bigenerator.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "fact_streams", schema = "dw")
public class FactStream {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fact_key") // <-- Remplace "stream_key" par "fact_key"
    private Long factKey;      // <-- Renomme aussi la variable pour rester propre

    @Column(name = "user_key")
    private Long userKey;

    @Column(name = "song_key")
    private Long songKey;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "streamed_at")
    private LocalDateTime streamedAt;
}