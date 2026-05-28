package cm.datapulse.bigenerator.batch;

import cm.datapulse.bigenerator.entity.FactStream;
import cm.datapulse.bigenerator.entity.RawStreamEvent;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StreamEventProcessor implements ItemProcessor<RawStreamEvent, FactStream> {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public FactStream process(RawStreamEvent rawEvent) throws Exception {
        // 1. Gérer la dimension User
        entityManager.createNativeQuery(
                        "INSERT INTO dw.dim_users (user_id, user_name) VALUES (?, ?) ON CONFLICT (user_id) DO NOTHING")
                .setParameter(1, rawEvent.getUserId())
                .setParameter(2, rawEvent.getUserName())
                .executeUpdate();

        // Récupération sécurisée via le type Number
        Number userKeyNum = (Number) entityManager.createNativeQuery(
                        "SELECT user_key FROM dw.dim_users WHERE user_id = ?")
                .setParameter(1, rawEvent.getUserId())
                .getSingleResult();
        Long userKey = userKeyNum.longValue();

        // 2. Gérer la dimension Song
        entityManager.createNativeQuery(
                        "INSERT INTO dw.dim_songs (song_id, song_title, artist_name) VALUES (?, ?, ?) ON CONFLICT (song_id) DO NOTHING")
                .setParameter(1, rawEvent.getSongId())
                .setParameter(2, rawEvent.getSongTitle())
                .setParameter(3, rawEvent.getArtistName())
                .executeUpdate();

        // Récupération sécurisée via le type Number
        Number songKeyNum = (Number) entityManager.createNativeQuery(
                        "SELECT song_key FROM dw.dim_songs WHERE song_id = ?")
                .setParameter(1, rawEvent.getSongId())
                .getSingleResult();
        Long songKey = songKeyNum.longValue();

        // 3. Construire la ligne de la table de faits
        FactStream fact = new FactStream();
        fact.setUserKey(userKey);
        fact.setSongKey(songKey);
        fact.setDurationSeconds(rawEvent.getListeningDurationSeconds());
        fact.setStreamedAt(rawEvent.getEventTimestamp());

        return fact;
    }
}