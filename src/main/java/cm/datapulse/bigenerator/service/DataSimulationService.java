
package cm.datapulse.bigenerator.service;

import cm.datapulse.bigenerator.entity.RawStreamEvent;
import cm.datapulse.bigenerator.repository.RawStreamEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class DataSimulationService {

    private final RawStreamEventRepository repository;
    private final Random random = new Random();

    // Listes de données fictives pour la simulation
    private final List<String> users = List.of("Jean", "Claire", "Paul", "Alice", "Michel", "Géraldine");
    private final List<String[]> songs = List.of(
            new String[]{"S1", "Casting", "Gims"},
            new String[]{"S2", "Seyaa", "Booba"},
            new String[]{"S3", "Drill FR", "Gazo"},
            new String[]{"S4", "Hôtel de la plage", "SDM"},
            new String[]{"S5", "Merco Benz", "Josman"}
    );

    public DataSimulationService(RawStreamEventRepository repository) {
        this.repository = repository;
    }

    // Cette méthode va s'exécuter automatiquement toutes les 2 secondes (2000 ms)
    @Scheduled(fixedRate = 2000)
    public void generateFakeStreamEvent() {
        int indexUser = random.nextInt(users.size());
        String[] randomSong = songs.get(random.nextInt(songs.size()));

        RawStreamEvent event = new RawStreamEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setUserId("USR-" + indexUser);
        event.setUserName(users.get(indexUser));
        event.setSongId(randomSong[0]);
        event.setSongTitle(randomSong[1]);
        event.setArtistName(randomSong[2]);
        // Durée aléatoire d'écoute entre 30 et 300 secondes
        event.setListeningDurationSeconds(30 + random.nextInt(270));
        event.setEventTimestamp(LocalDateTime.now());

        repository.save(event);
        System.out.println("🚀 [Staging] Nouvel événement inséré pour l'utilisateur : " + event.getUserName());
    }
}