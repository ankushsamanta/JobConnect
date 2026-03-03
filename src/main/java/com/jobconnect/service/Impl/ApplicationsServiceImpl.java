package com.jobconnect.service.Impl;

import com.jobconnect.entity.Applications;
import com.jobconnect.entity.Jobs;
import com.jobconnect.entity.Users;
import com.jobconnect.enums.ApplicationStatus;
import com.jobconnect.exception.AuthorizationException;
import com.jobconnect.repository.ApplicationsRepository;
import com.jobconnect.repository.JobsRepository;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.ApplicationsService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Slf4j
public class ApplicationsServiceImpl implements ApplicationsService {


    @Autowired
    private ApplicationsRepository applicationsRepository;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private JobsRepository jobsRepository;

    @Autowired
    private RolesRepository rolesRepository;


    @Override
    @Transactional
    public Applications applyToJob(Long userId, Long jobId) {
        if (applicationsRepository.existsByUser_IdAndJob_Id(userId, jobId)) {
            log.warn("Duplicate attempt found for userid {} and jobid {}", userId, jobId);
            throw new IllegalStateException("You have already applied to this job.");
        }
        Users user = usersRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Jobs job = jobsRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));

        if (job.getPostedBy() != null && job.getPostedBy().getId().equals(userId)) {
            log.warn("User with userid {} attempted to apply to own job with jobid {}", userId, jobId);
            throw new IllegalStateException("You cannot apply to your own job.");
        }
            Applications application = new Applications();
            application.setUser(user);
            application.setJob(job);
            application.setApplicationStatus(ApplicationStatus.APPLIED);

            return applicationsRepository.save(application);

    }

    @Override
    public List<Applications> getAllApplications(String email) {
        Users user  = usersRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            log.warn("Unauthorized access attempt to ALL applications by {}", email);
            throw new AuthorizationException("Only ADMIN can view all applications");
        }

        return applicationsRepository.findAll();

    }

    @Override
    public List<Applications> getApplicationsByUserId(Long userId, String email) {
        Users userEmail = usersRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAdmin = userEmail.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        if(!isAdmin && !userEmail.getId().equals(userId))
        {
            log.warn("Unauthorized access attempt: requesterId={}, targetUserId={}",
                    userEmail.getId(), userId);
            throw new AuthorizationException("You can view only your own applications");
        }
            return applicationsRepository.findByUser_Id(userId);
        }



    @Override
    //ADMIN, RECRUITER
    public List<Applications> getApplicationsByJobId(Long jobId, String requesterEmail) {
        Jobs job = jobsRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        Users userEmail = usersRepository.findByEmail(requesterEmail).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = userEmail.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));
        boolean isRecruiterForThisJob = job.getPostedBy() != null && job.getPostedBy().getId().equals(userEmail.getId());

        if(!isAdmin && !isRecruiterForThisJob)
        {
            log.warn("Unauthorized job applications access: jobId={}, requesterEmail={}", jobId, requesterEmail);
            throw new AuthorizationException("You are not allowed to view these applications");
        }
            return applicationsRepository.findByJob_Id(jobId);
    }

    @Override
    public Boolean deleteApplication(Long applicationId, String requestEmail) {
        Applications application = applicationsRepository.findById(applicationId).orElseThrow(() -> new RuntimeException("Application not found"));
        Users requester = usersRepository.findByEmail(requestEmail).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = requester.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        if (!isAdmin && !application.getUser().getId().equals(requester.getId())) {
            throw new AuthorizationException("User " + requester + " is unauthorized to delete application " + applicationId);
        }
        applicationsRepository.delete(application);
        log.info("Application {} deleted by user {}", applicationId, requestEmail);
        return true;
    }

    @Override
    public Applications updateApplicationStatus(Long appId, String newStatus, String requesterEmail) {
        Applications app = applicationsRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Users requester = usersRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = requester.getRoles().stream()
                .anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        boolean isRecruiterForThisJob = app.getJob() != null
                && app.getJob().getPostedBy() != null
                && app.getJob().getPostedBy().getId().equals(requester.getId());

        if (!isAdmin && !isRecruiterForThisJob) {
            log.warn("Unauthorized update attempt for applicationID {} by {}",appId, requesterEmail);
            throw new AuthorizationException("You are not allowed to update this application.");
        }
        // validate status value against enum
        ApplicationStatus status;
        try {
             status = ApplicationStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("Invalid application status {} provided by {}",newStatus, requesterEmail);
            throw new IllegalArgumentException("Invalid application status");
        }
        app.setApplicationStatus(status);
        return applicationsRepository.save(app);
    }


}
