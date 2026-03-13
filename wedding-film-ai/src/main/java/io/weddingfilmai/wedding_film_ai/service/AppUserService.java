package io.weddingfilmai.wedding_film_ai.service;

import io.weddingfilmai.wedding_film_ai.domain.AppUser;
import io.weddingfilmai.wedding_film_ai.events.BeforeDeleteAppUser;
import io.weddingfilmai.wedding_film_ai.model.AppUserDTO;
import io.weddingfilmai.wedding_film_ai.repos.AppUserRepository;
import io.weddingfilmai.wedding_film_ai.util.NotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final ApplicationEventPublisher publisher;

    public AppUserService(final AppUserRepository appUserRepository,
            final ApplicationEventPublisher publisher) {
        this.appUserRepository = appUserRepository;
        this.publisher = publisher;
    }

    public List<AppUserDTO> findAll() {
        final List<AppUser> appUsers = appUserRepository.findAll(Sort.by("id"));
        return appUsers.stream()
                .map(appUser -> mapToDTO(appUser, new AppUserDTO()))
                .toList();
    }

    public AppUserDTO get(final UUID id) {
        return appUserRepository.findById(id)
                .map(appUser -> mapToDTO(appUser, new AppUserDTO()))
                .orElseThrow(NotFoundException::new);
    }

    public UUID create(final AppUserDTO appUserDTO) {
        final AppUser appUser = new AppUser();
        mapToEntity(appUserDTO, appUser);
        return appUserRepository.save(appUser).getId();
    }

    public void update(final UUID id, final AppUserDTO appUserDTO) {
        final AppUser appUser = appUserRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        mapToEntity(appUserDTO, appUser);
        appUserRepository.save(appUser);
    }

    public void delete(final UUID id) {
        final AppUser appUser = appUserRepository.findById(id)
                .orElseThrow(NotFoundException::new);
        publisher.publishEvent(new BeforeDeleteAppUser(id));
        appUserRepository.delete(appUser);
    }

    private AppUserDTO mapToDTO(final AppUser appUser, final AppUserDTO appUserDTO) {
        appUserDTO.setId(appUser.getId());
        appUserDTO.setEmail(appUser.getEmail());
        appUserDTO.setPassword(appUser.getPassword());
        appUserDTO.setOpenAiKey(appUser.getOpenAiKey());
        appUserDTO.setBusinessName(appUser.getBusinessName());
        appUserDTO.setBrandColorPrimary(appUser.getBrandColorPrimary());
        appUserDTO.setLogoUrl(appUser.getLogoUrl());
        return appUserDTO;
    }

    private AppUser mapToEntity(final AppUserDTO appUserDTO, final AppUser appUser) {
        appUser.setEmail(appUserDTO.getEmail());
        appUser.setPassword(appUserDTO.getPassword());
        appUser.setOpenAiKey(appUserDTO.getOpenAiKey());
        appUser.setBusinessName(appUserDTO.getBusinessName());
        appUser.setBrandColorPrimary(appUserDTO.getBrandColorPrimary());
        appUser.setLogoUrl(appUserDTO.getLogoUrl());
        return appUser;
    }

    public boolean emailExists(final String email) {
        return appUserRepository.existsByEmailIgnoreCase(email);
    }

}
