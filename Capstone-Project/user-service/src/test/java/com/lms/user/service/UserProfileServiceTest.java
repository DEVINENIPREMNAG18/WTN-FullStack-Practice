package com.lms.user.service;

import com.lms.user.exception.DuplicateProfileException;
import com.lms.user.exception.UserNotFoundException;
import com.lms.user.model.UserProfile;
import com.lms.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository repository;

    @InjectMocks
    private UserProfileService service;

    private UserProfile sample;

    @BeforeEach
    void setUp() {
        sample = new UserProfile();
        sample.setId(1L);
        sample.setFullName("Prem Nag");
        sample.setEmail("prem.student@lms.edu");
        sample.setRole("STUDENT");
        sample.setDepartment("ECE");
    }

    @Test
    void createProfile_ShouldSave_WhenEmailIsUnique() {
        when(repository.existsByEmail(sample.getEmail())).thenReturn(false);
        when(repository.save(any(UserProfile.class))).thenReturn(sample);

        UserProfile created = service.createProfile(sample);
        assertEquals("Prem Nag", created.getFullName());
        verify(repository, times(1)).save(sample);
    }

    @Test
    void createProfile_ShouldThrow_WhenDuplicateEmail() {
        when(repository.existsByEmail(sample.getEmail())).thenReturn(true);
        assertThrows(DuplicateProfileException.class, () -> service.createProfile(sample));
    }

    @Test
    void getById_ShouldThrow_WhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> service.getById(99L));
    }
}
