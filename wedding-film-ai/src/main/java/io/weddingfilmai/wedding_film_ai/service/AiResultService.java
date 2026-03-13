package io.weddingfilmai.wedding_film_ai.service;

import io.weddingfilmai.wedding_film_ai.domain.AiResult;
import io.weddingfilmai.wedding_film_ai.domain.Project;
import io.weddingfilmai.wedding_film_ai.events.BeforeDeleteProject;
import io.weddingfilmai.wedding_film_ai.model.AiResultDTO;
import io.weddingfilmai.wedding_film_ai.repos.AiResultRepository;
import io.weddingfilmai.wedding_film_ai.repos.ProjectRepository;
import io.weddingfilmai.wedding_film_ai.util.NotFoundException;
import io.weddingfilmai.wedding_film_ai.util.ReferencedException;
import java.util.List;
import java.util.UUID;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class AiResultService {

    private final AiResultRepository aiResultRepository;
    private final ProjectRepository projectRepository;

    public AiResultService(final AiResultRepository aiResultRepository,
            final ProjectRepository projectRepository) {
        this.aiResultRepository = aiResultRepository;
        this.projectRepository = projectRepository;
    }

    public List<AiResultDTO> findAll() {
        final List<AiResult> aiResults = aiResultRepository.findAll(Sort.by("id"));
        return aiResults.stream()
                .map(aiResult -> mapToDTO(aiResult, new AiResultDTO()))
                .toList();
    }

    public AiResultDTO get(final UUID id) {
        return aiResultRepository.findById(id)
                .map(aiResult -> mapToDTO(aiResult, new AiResultDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public UUID create(final AiResultDTO aiResultDTO) {
        final AiResult aiResult = new AiResult();
        mapToEntity(aiResultDTO, aiResult);
        return aiResultRepository.save(aiResult).getId();
    }

    public void update(final UUID id, final AiResultDTO aiResultDTO) {
        final AiResult aiResult = aiResultRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(aiResultDTO, aiResult);
        aiResultRepository.save(aiResult);
    }

    public void delete(final UUID id) {
        final AiResult aiResult = aiResultRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        aiResultRepository.delete(aiResult);
    }

    private AiResultDTO mapToDTO(final AiResult aiResult, final AiResultDTO aiResultDTO) {
        aiResultDTO.setId(aiResult.getId());
        aiResultDTO.setModuleType(aiResult.getModuleType());
        aiResultDTO.setContent(aiResult.getContent());
        aiResultDTO.setVersion(aiResult.getVersion());
        aiResultDTO.setProject(aiResult.getProject() == null ? null : aiResult.getProject().getId());
        return aiResultDTO;
    }

    private AiResult mapToEntity(final AiResultDTO aiResultDTO, final AiResult aiResult) {
        aiResult.setModuleType(aiResultDTO.getModuleType());
        aiResult.setContent(aiResultDTO.getContent());
        aiResult.setVersion(aiResultDTO.getVersion());
        final Project project = aiResultDTO.getProject() == null ? null : projectRepository.findById(aiResultDTO.getProject())
                .orElseThrow(() -> new NotFoundException("project not found"));
        aiResult.setProject(project);
        return aiResult;
    }

    @EventListener(BeforeDeleteProject.class)
    public void on(final BeforeDeleteProject event) {
        final ReferencedException referencedException = new ReferencedException();
        final AiResult projectAiResult = aiResultRepository.findFirstByProjectId(event.getId());
        if (projectAiResult != null) {
            referencedException.setKey("project.aiResult.project.referenced");
            referencedException.addParam(projectAiResult.getId());
            throw referencedException;
        }
    }

}
