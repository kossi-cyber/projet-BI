package cm.datapulse.bigenerator.config; // Ajuste le package selon ton projet

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StreamJobScheduler {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job streamEtlJob; // Doit correspondre au nom de ton @Bean de Job

    // Exécute le job toutes les 60 secondes (60000 millisecondes) pour le test
    @Scheduled(fixedRate = 60000)
    public void runScheduledJob() {
        try {
            System.out.println("⏰ Déclenchement automatique du Job ETL...");

            JobParameters params = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis()) // Rend les paramètres uniques
                    .toJobParameters();

            jobLauncher.run(streamEtlJob, params);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'exécution planifiée du Job: " + e.getMessage());
        }
    }
}