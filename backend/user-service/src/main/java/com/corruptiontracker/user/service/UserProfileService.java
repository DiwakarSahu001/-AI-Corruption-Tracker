package com.corruptiontracker.user.service;

import com.corruptiontracker.user.dto.*;
import com.corruptiontracker.user.entity.ProfileStatus;
import com.corruptiontracker.user.entity.UserProfile;
import com.corruptiontracker.user.exception.DuplicateProfileException;
import com.corruptiontracker.user.exception.UserNotFoundException;
import com.corruptiontracker.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository repository;

    @Transactional
    public UserProfileResponse create(CreateUserProfileRequest req) {
        if (repository.existsByAuthUserId(req.getAuthUserId())) {
            throw new DuplicateProfileException("Profile already exists for this user");
        }
        UserProfile profile = UserProfile.builder()
                .authUserId(req.getAuthUserId())
                .firstName(req.getFirstName().trim())
                .lastName(req.getLastName().trim())
                .email(req.getEmail().toLowerCase().trim())
                .status(ProfileStatus.ACTIVE)
                .build();
        return toResponse(repository.save(profile));
    }

    @Cacheable(value = "userProfiles", key = "#authUserId")
    @Transactional(readOnly = true)
    public UserProfileResponse getByAuthUserId(UUID authUserId) {
        return toResponse(findByAuthUserId(authUserId));
    }

    @CacheEvict(value = "userProfiles", key = "#authUserId")
    @Transactional
    public UserProfileResponse updateMe(UUID authUserId, UpdateUserProfileRequest req) {
        UserProfile p = findByAuthUserId(authUserId);
        applyUpdates(p, req);
        return toResponse(repository.save(p));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getById(UUID id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User profile not found")));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserProfileResponse> list(String search, ProfileStatus status, int page, int size) {
        size = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserProfile> result = repository.search(search, status, pageable);
        return PageResponse.<UserProfileResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @CacheEvict(value = "userProfiles", allEntries = true)
    @Transactional
    public UserProfileResponse updateStatus(UUID id, ProfileStatus status) {
        UserProfile p = repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User profile not found"));
        p.setStatus(status);
        return toResponse(repository.save(p));
    }

    @Transactional
    public void softDelete(UUID id) {
        updateStatus(id, ProfileStatus.DELETED);
    }

    private UserProfile findByAuthUserId(UUID authUserId) {
        return repository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new UserNotFoundException("Profile not found"));
    }

    private void applyUpdates(UserProfile p, UpdateUserProfileRequest req) {
        if (req.getFirstName() != null) p.setFirstName(req.getFirstName().trim());
        if (req.getLastName() != null) p.setLastName(req.getLastName().trim());
        if (req.getPhone() != null) p.setPhone(req.getPhone());
        if (req.getDateOfBirth() != null) p.setDateOfBirth(req.getDateOfBirth());
        if (req.getAddress() != null) p.setAddress(req.getAddress());
        if (req.getCity() != null) p.setCity(req.getCity());
        if (req.getState() != null) p.setState(req.getState());
        if (req.getCountry() != null) p.setCountry(req.getCountry());
        if (req.getPostalCode() != null) p.setPostalCode(req.getPostalCode());
        if (req.getProfileImageUrl() != null) p.setProfileImageUrl(req.getProfileImageUrl());
    }

    private UserProfileResponse toResponse(UserProfile p) {
        return UserProfileResponse.builder()
                .id(p.getId())
                .authUserId(p.getAuthUserId())
                .firstName(p.getFirstName())
                .lastName(p.getLastName())
                .email(p.getEmail())
                .phone(p.getPhone())
                .dateOfBirth(p.getDateOfBirth())
                .address(p.getAddress())
                .city(p.getCity())
                .state(p.getState())
                .country(p.getCountry())
                .postalCode(p.getPostalCode())
                .profileImageUrl(p.getProfileImageUrl())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
