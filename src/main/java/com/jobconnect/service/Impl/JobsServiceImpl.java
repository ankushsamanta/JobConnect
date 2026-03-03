package com.jobconnect.service.Impl;

import com.jobconnect.dto.JobResponseDTO;
import com.jobconnect.entity.Jobs;
import com.jobconnect.entity.Users;
import com.jobconnect.exception.AuthorizationException;
import com.jobconnect.repository.JobsRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.JobCacheService;
import com.jobconnect.service.JobsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JobsServiceImpl implements JobsService {

    @Autowired
    private JobCacheService jobCacheService;

    @Autowired
    private JobsRepository jobsRepository;

    @Autowired
    private UsersRepository usersRepository;


    //RECRUITER
    @Override
    public Jobs postJob(Jobs job, String requesterEmail) {

        Users user = usersRepository.findByEmail(requesterEmail).orElseThrow(()->new RuntimeException("User not found"));

        boolean isAllowed = user.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN") || r.getRoleName().equals("ROLE_RECRUITER"));

        if(!isAllowed) {
            log.warn("Unauthorized job post attempt by email={}, roles={}", requesterEmail, user.getRoles());
            throw new AuthorizationException("User is not authorized to post jobs");
        }
        job.setPostedBy(user);
        log.info("Job is successfully posted");
        return jobsRepository.save(job);

    }

    @Override
    public List<JobResponseDTO> getAllJobs() {

        List<JobResponseDTO> cachedJobs = jobCacheService.getAllJobsFromCache();
        if (cachedJobs != null && !cachedJobs.isEmpty()) {
            log.info("Fetched jobs from Redis cache");
            return cachedJobs;
        }

        List<JobResponseDTO> jobs = jobsRepository.findAll()
                .stream()
                .map(job -> new JobResponseDTO(
                job.getId(),
                job.getJob_title(),
                job.getJob_description(),
                job.getLocation(),
                job.getSkills(),
                job.getExperience(),
                job.getCreated_at().toString(),
                new JobResponseDTO.PostedByDTO(
                        job.getPostedBy().getId(),
                        job.getPostedBy().getName(),
                        job.getPostedBy().getEmail()
                )
        )).collect(Collectors.toList());

        jobCacheService.saveAllJobsToCache(jobs);
        log.info("Fetched the jobs from DB and stored in cache");

        return jobs;
    }

    //ADMIN. RECRUITER
    @Override
    public List<Jobs> getJobsPostedByUserId(Long userId, String requesterEmail) {

        Users requester = usersRepository.findByEmail(requesterEmail).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = requester.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));

        if(!isAdmin && !requester.getId().equals(userId))
        {
            log.warn("Unauthorized access to jobs list");
            throw new AuthorizationException("You are not allowed to view these jobs");
        }
        return jobsRepository.findByPostedBy_Id(userId);
    }


    //ADMIN. RECRUITER
    @Override
    public Jobs updateJob(Jobs jobDetails, Long jobId, String requesterEmail) {
        Jobs job = jobsRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        // Logged-in user (from JWT)
        //String email = auth.getName();
        Users requester = usersRepository.findByEmail(requesterEmail).orElseThrow(() -> new RuntimeException("User not found"));

        // Check permissions
        boolean isRecruiterForThisJob = job.getPostedBy().getId().equals(requester.getId());
        boolean isAdmin = requester.getRoles().stream().anyMatch(role -> role.getRoleName().equals("ROLE_ADMIN"));

        if (!isRecruiterForThisJob && !isAdmin) {
            log.warn("Unauthorized update attempt: jobId={}, userId={}, roles={}", jobId, requester.getId(), requester.getRoles());

            throw new AuthorizationException("You are not allowed to update this job");
        }

        job.setJob_title(jobDetails.getJob_title());
        job.setJob_description(jobDetails.getJob_description());
        job.setSkills(jobDetails.getSkills());
        job.setExperience(jobDetails.getExperience());
        jobCacheService.deleteAllJobsCache();
        log.info("Job updated successfully by user id {}", requester.getId());
        return jobsRepository.save(job);
    }


    //ADMIN. RECRUITER
    @Override
    public boolean deleteJob(Long jobId, String requesterEmail) {
        Jobs job = jobsRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        Users requester = usersRepository.findByEmail(requesterEmail).orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = requester.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ROLE_ADMIN"));
        boolean isReqruiterForThisJob = job.getPostedBy().getId().equals(requester.getId());

        if(!isAdmin && !isReqruiterForThisJob)
        {
            log.warn("Unauthorized job delete attempt for jobid {} and the requesterid is {}" , jobId, requester.getId());
            throw new AuthorizationException("User is unauthorized to delete job ");
        }

        jobsRepository.delete(job);
        jobCacheService.deleteAllJobsCache();
        log.info("Job successfully deleted");
        return true;
    }
}
