package com.jobconnect.serviceImpl;

import com.jobconnect.entity.Jobs;
import com.jobconnect.entity.Roles;
import com.jobconnect.entity.Users;
import com.jobconnect.exception.AuthorizationException;
import com.jobconnect.repository.JobsRepository;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.Impl.JobsServiceImpl;
import com.jobconnect.service.JobsService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.*;

import org.springframework.test.context.bean.override.mockito.MockitoBean;


@SpringBootTest
@Disabled
class JobsServiceImplTest {

    @Autowired
    private JobsService jobsService;

    @MockitoBean
    private JobsRepository jobsRepository;

    @MockitoBean
    private UsersRepository usersRepository;

    @MockitoBean
    private RolesRepository roleRepository;

    @Test
    void postJob_shouldAllowRecruiter() {
        Roles recruiterRole = new Roles();
        recruiterRole.setRoleName("ROLE_RECRUITER");
        Users recruiter = new Users();
        recruiter.setId(1L);
        recruiter.setEmail("recruiter@test.com");
        recruiter.setRoles(Set.of(recruiterRole));


        Jobs job = new Jobs();
        job.setJob_title("Java Dev");

        when(usersRepository.findByEmail("recruiter@test.com"))
                .thenReturn(Optional.of(recruiter));
        when(jobsRepository.save(job))
                .thenReturn(job);

        Jobs savedJob = jobsService.postJob(job, "recruiter@test.com");

        assertNotNull(savedJob);
        verify(jobsRepository).save(job);
    }


    @Test
    void updateJob_shouldThrowException_whenUnauthorized() {
        Users owner = new Users();
        Roles userRole = new Roles();
        userRole.setRoleName("ROLE_USER");
        owner.setId(1L);

        Users requester = new Users();
        requester.setId(2L);
        requester.setEmail("user@test.com");
        requester.setRoles(Set.of(userRole));

        Jobs job = new Jobs();
        job.setId(10L);
        job.setPostedBy(owner);

        when(jobsRepository.findById(10L))
                .thenReturn(Optional.of(job));
        when(usersRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(requester));

        assertThrows(AuthorizationException.class, () -> jobsService.updateJob(new Jobs(), 10L, "user@test.com"));
    }
}
