package cm.datapulse.bigenerator.repository;

import cm.datapulse.bigenerator.entity.RawStreamEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RawStreamEventRepository extends JpaRepository<RawStreamEvent, String> {
}