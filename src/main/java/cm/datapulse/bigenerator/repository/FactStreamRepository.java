package cm.datapulse.bigenerator.repository;

import cm.datapulse.bigenerator.entity.FactStream;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStreamRepository extends JpaRepository<FactStream, Long> {
}