package com.lms.user.service;

import com.lms.user.exception.DuplicateProfileException;
import com.lms.user.exception.UserNotFoundException;
import com.lms.user.model.UserProfile;
import com.lms.user.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository repository;

    public UserProfileService(UserProfileRepository repository) {
        this.repository = repository;
    }

    public UserProfile createProfile(UserProfile profile) {
        if (repository.existsByEmail(profile.getEmail())) {
            throw new DuplicateProfileException("Profile already exists for email: " + profile.getEmail());
        }
        return repository.save(profile);
    }

    public List<UserProfile> getAllProfiles() {
        return repository.findAll();
    }

    public UserProfile getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User profile not found with ID: " + id));
    }

    public UserProfile getByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User profile not found with email: " + email));
    }

    public List<UserProfile> getByRole(String role) {
        return repository.findByRoleIgnoreCase(role);
    }

    public UserProfile updateProfile(Long id, UserProfile updated) {
        UserProfile existing = getById(id);
        existing.setFullName(updated.getFullName());
        existing.setDepartment(updated.getDepartment());
        existing.setBio(updated.getBio());
        existing.setPhone(updated.getPhone());
        if (updated.getRole() != null && !updated.getRole().isBlank()) {
            existing.setRole(updated.getRole());
        }
        return repository.save(existing);
    }

    public void deleteProfile(Long id) {
        UserProfile existing = getById(id);
        repository.delete(existing);
    }
}
