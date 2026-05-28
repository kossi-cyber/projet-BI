package bi_generator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"bi_generator", "cm.datapulse.bigenerator"})
@EntityScan(basePackages = "cm.datapulse.bigenerator.entity")
@EnableJpaRepositories(basePackages = "cm.datapulse.bigenerator.repository")
public class BiGeneratorApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiGeneratorApplication.class, args);
	}
}