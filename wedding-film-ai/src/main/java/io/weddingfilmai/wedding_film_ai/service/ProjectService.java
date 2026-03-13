package io.weddingfilmai.wedding_film_ai.service;

import io.weddingfilmai.wedding_film_ai.domain.AppUser;
import io.weddingfilmai.wedding_film_ai.domain.Project;
import io.weddingfilmai.wedding_film_ai.events.BeforeDeleteAppUser;
import io.weddingfilmai.wedding_film_ai.events.BeforeDeleteProject;
import io.weddingfilmai.wedding_film_ai.model.ProjectDTO;
import io.weddingfilmai.wedding_film_ai.repos.AppUserRepository;
import io.weddingfilmai.wedding_film_ai.repos.ProjectRepository;
import io.weddingfilmai.wedding_film_ai.util.NotFoundException;
import io.weddingfilmai.wedding_film_ai.util.ReferencedException;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.context.SecurityContextHolder; // <-- Προστέθηκε για το Token!
import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final AppUserRepository appUserRepository;
    private final ApplicationEventPublisher publisher;

    public ProjectService(final ProjectRepository projectRepository,
                          final AppUserRepository appUserRepository, final ApplicationEventPublisher publisher) {
        this.projectRepository = projectRepository;
        this.appUserRepository = appUserRepository;
        this.publisher = publisher;
    }

    // --- 🔐 HELPER METHOD ΓΙΑ ΤΟ SECURITY ---
    // Βρίσκει αυτόματα ποιος είναι συνδεδεμένος διαβάζοντας το Token!
    private AppUser getCurrentUser() {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return appUserRepository.findByEmailIgnoreCase(currentEmail)
                .orElseThrow(() -> new NotFoundException("Δεν βρέθηκε ο συνδεδεμένος χρήστης"));
    }

    public List<ProjectDTO> findAll() {
        AppUser currentUser = getCurrentUser();
        // 🛡️ SECURITY: Φέρνει ΜΟΝΟ τα projects του συγκεκριμένου βιντεογράφου!
        final List<Project> projects = projectRepository.findAllByAppUserId(currentUser.getId());
        return projects.stream()
                .map(project -> mapToDTO(project, new ProjectDTO()))
                .toList();
    }

    public ProjectDTO get(final UUID id) {
        AppUser currentUser = getCurrentUser();
        return projectRepository.findById(id)
                // 🛡️ SECURITY: Αν το project ανήκει σε άλλον, ρίχνει άκυρο (NotFound)
                .filter(project -> project.getAppUser() != null && project.getAppUser().getId().equals(currentUser.getId()))
                .map(project -> mapToDTO(project, new ProjectDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public UUID create(final ProjectDTO projectDTO) {
        final Project project = new Project();
        mapToEntity(projectDTO, project);

        // 🛡️ SECURITY: Αγνοούμε αν κάποιος έστειλε ψεύτικο AppUser_ID από το ίντερνετ.
        // Αναθέτουμε το project με το ζόρι στον λογαριασμό που έκανε το request!
        project.setAppUser(getCurrentUser());

        return projectRepository.save(project).getId();
    }

    public void update(final UUID id, final ProjectDTO projectDTO) {
        AppUser currentUser = getCurrentUser();
        final Project project = projectRepository.findById(id)
                // 🛡️ SECURITY: Ελέγχουμε αν έχει δικαίωμα να το κάνει update
                .filter(p -> p.getAppUser() != null && p.getAppUser().getId().equals(currentUser.getId()))
                .orElseThrow(NotFoundException::new);

        mapToEntity(projectDTO, project);
        project.setAppUser(currentUser); // Σιγουρεύουμε ότι δεν του αλλάζει ιδιοκτήτη
        projectRepository.save(project);
    }

    public void delete(final UUID id) {
        AppUser currentUser = getCurrentUser();
        final Project project = projectRepository.findById(id)
                // 🛡️ SECURITY: Ελέγχουμε αν έχει δικαίωμα να το διαγράψει
                .filter(p -> p.getAppUser() != null && p.getAppUser().getId().equals(currentUser.getId()))
                .orElseThrow(NotFoundException::new);

        publisher.publishEvent(new BeforeDeleteProject(id));
        projectRepository.delete(project);
    }

    private ProjectDTO mapToDTO(final Project project, final ProjectDTO projectDTO) {
        projectDTO.setId(project.getId());
        projectDTO.setCoupleNames(project.getCoupleNames());
        projectDTO.setEventDate(project.getEventDate());
        projectDTO.setStatus(project.getStatus());
        projectDTO.setPackageAmount(project.getPackageAmount());
        projectDTO.setDepositPaid(project.getDepositPaid());
        projectDTO.setDetailsJson(project.getDetailsJson());
        projectDTO.setAppUser(project.getAppUser() == null ? null : project.getAppUser().getId());
        return projectDTO;
    }

    private Project mapToEntity(final ProjectDTO projectDTO, final Project project) {
        project.setCoupleNames(projectDTO.getCoupleNames());
        project.setEventDate(projectDTO.getEventDate());
        project.setStatus(projectDTO.getStatus());
        project.setPackageAmount(projectDTO.getPackageAmount());
        project.setDepositPaid(projectDTO.getDepositPaid());
        project.setDetailsJson(projectDTO.getDetailsJson());
        // Βγάλαμε την ανάθεση του AppUser από εδώ. Την αναλαμβάνει πλέον το Security!
        return project;
    }

    @EventListener(BeforeDeleteAppUser.class)
    public void on(final BeforeDeleteAppUser event) {
        final ReferencedException referencedException = new ReferencedException();
        final Project appUserProject = projectRepository.findFirstByAppUserId(event.getId());
        if (appUserProject != null) {
            referencedException.setKey("appUser.project.appUser.referenced");
            referencedException.addParam(appUserProject.getId());
            throw referencedException;
        }
    }
}