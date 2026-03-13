package io.weddingfilmai.wedding_film_ai.repos;

import io.weddingfilmai.wedding_film_ai.domain.AiResult;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AiResultRepository extends JpaRepository<AiResult, UUID> {

    AiResult findFirstByProjectId(UUID id);

}
