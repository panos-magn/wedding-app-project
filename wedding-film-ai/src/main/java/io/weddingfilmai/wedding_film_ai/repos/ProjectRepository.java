package io.weddingfilmai.wedding_film_ai.repos;

import io.weddingfilmai.wedding_film_ai.domain.Project;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Project findFirstByAppUserId(UUID id);
    List<Project> findAllByAppUserId(UUID appUserId);

}
