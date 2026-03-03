package com.jobconnect.serviceImpl;

import com.jobconnect.entity.Applications;
import com.jobconnect.entity.Jobs;
import com.jobconnect.entity.Users;
import com.jobconnect.enums.ApplicationStatus;
import com.jobconnect.exception.AuthorizationException;
import com.jobconnect.repository.ApplicationsRepository;
import com.jobconnect.repository.JobsRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.Impl.ApplicationsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Disabled
@SpringBootTest
class ApplicationsServiceImplTest {

    @Autowired
    private ApplicationsServiceImpl applicationsService;

    @MockitoBean
    private ApplicationsRepository applicationsRepository;

    @MockitoBean
    private JobsRepository jobsRepository;

    @MockitoBean
    private UsersRepository usersRepository;

    private Users user;
    private Jobs job;
    private Applications application;

    @BeforeEach
    void setUp() {
        user = new Users();
        user.setId(1L);
        user.setEmail("user@test.com");

        job = new Jobs();
        job.setId(10L);

        application = new Applications();
        application.setApplication_id(100L);
        application.setUser(user);
        application.setJob(job);
    }

    // ✅ SUCCESS: apply for job
    @Test
    void applyJob_success() {
        when(usersRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));
        when(jobsRepository.findById(job.getId()))
                .thenReturn(Optional.of(job));
        when(applicationsRepository.save(application))
                .thenReturn(application);

        Applications result =
                applicationsService.applyToJob(job.getId(), user.getId());

        assertNotNull(result);
        assertEquals(user.getId(), result.getUser().getId());
        verify(applicationsRepository).save(application);
    }

    // if user not found
    @Test
    void applyJob_userNotFound_shouldThrowException() {
        when(usersRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                applicationsService.applyToJob(job.getId(), user.getId()));
    }

    // unauthorized delete
    @Test
    void deleteApplication_unauthorizedUser_shouldThrowAuthorizationException() {
        Users anotherUser = new Users();
        anotherUser.setId(2L);
        anotherUser.setEmail("other@test.com");

        when(applicationsRepository.findById(application.getApplication_id()))
                .thenReturn(Optional.of(application));
        when(usersRepository.findByEmail(anotherUser.getEmail()))
                .thenReturn(Optional.of(anotherUser));

        assertThrows(AuthorizationException.class, () ->
                applicationsService.deleteApplication(
                        application.getApplication_id(), anotherUser.getEmail()));
    }
}
