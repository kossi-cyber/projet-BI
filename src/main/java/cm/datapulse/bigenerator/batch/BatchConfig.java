package cm.datapulse.bigenerator.batch;

import cm.datapulse.bigenerator.model.StreamRow;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    // 1. LE READER : Lit les lignes de streams depuis ta source (Staging/Raw)
    @Bean
    public JdbcCursorItemReader<StreamRow> streamReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<StreamRow>()
                .name("streamReader")
                .dataSource(dataSource)
                // ⚠️ AJUSTE CETTE REQUÊTE : Mets le vrai nom de ta table source
                .sql("SELECT user_id, song_id, duration_seconds, stream_time FROM public.raw_streams")
                .rowMapper((rs, rowNum) -> new StreamRow(
                        rs.getLong("user_id"),
                        rs.getString("song_id"),
                        rs.getInt("duration_seconds"),
                        rs.getTimestamp("stream_time").toLocalDateTime()
                ))
                .build();
    }

    // 2. LE PROCESSOR : Nettoie ou filtre les données (Ex: Ignorer les streams < 5s)
    @Bean
    public ItemProcessor<StreamRow, StreamRow> streamProcessor() {
        return item -> {
            if (item.durationSeconds() < 5) {
                return null; // En retournant null, Spring Batch ignore cette ligne (Skip)
            }
            return item;
        };
    }

    // 3. LE WRITER : Écrit par paquets (Bulk/Batch) dans ton Data Warehouse
    @Bean
    public JdbcBatchItemWriter<StreamRow> streamWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<StreamRow>()
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                // :userId, :songId, :durationSeconds, :streamTime mappent directement le Record
                .sql("INSERT INTO dw.fact_streams (user_key, song_key, duration_seconds, stream_date) " +
                        "VALUES (:userId, :songId, :durationSeconds, :streamTime)")
                .dataSource(dataSource)
                .build();
    }

    // 4. LE STEP 1 (ETL Chunk) : Traitement par paquets de 100 lignes
    @Bean
    public Step etlStep(JobRepository jobRepository,
                        PlatformTransactionManager transactionManager,
                        JdbcCursorItemReader<StreamRow> streamReader,
                        ItemProcessor<StreamRow, StreamRow> streamProcessor,
                        JdbcBatchItemWriter<StreamRow> streamWriter) {
        return new StepBuilder("etlStep", jobRepository)
                .<StreamRow, StreamRow>chunk(100, transactionManager)
                .reader(streamReader)
                .processor(streamProcessor)
                .writer(streamWriter)
                .build();
    }

    // 5. LE TASKLET D'AGRÉGATION (Génère le Datamart)
    @Bean
    public Tasklet aggregateMusicStatsTasklet(JdbcTemplate jdbcTemplate) {
        return (contribution, chunkContext) -> {
            System.out.println("📊 [BI-Datamart] Calcul des agrégations en cours...");
            String sql = "INSERT INTO dw.daily_music_stats (user_key, total_duration_seconds, songs_count) " +
                    "SELECT user_key, SUM(duration_seconds), COUNT(DISTINCT song_key) " +
                    "FROM dw.fact_streams " +
                    "GROUP BY user_key";
            jdbcTemplate.execute(sql);
            System.out.println("✅ [BI-Datamart] Statistiques quotidiennes mises à jour !");
            return RepeatStatus.FINISHED;
        };
    }

    // 6. LE STEP 2 (Aggregation Tasklet)
    @Bean
    public Step aggregationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, Tasklet aggregateMusicStatsTasklet) {
        return new StepBuilder("aggregationStep", jobRepository)
                .tasklet(aggregateMusicStatsTasklet, transactionManager)
                .build();
    }

    // 7. LE JOB COMPLET
    @Bean
    public Job streamEtlJob(JobRepository jobRepository, Step etlStep, Step aggregationStep) {
        return new JobBuilder("streamEtlJob", jobRepository)
                .start(etlStep)
                .next(aggregationStep)
                .build();
    }
}