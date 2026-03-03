package com.jobconnect.service;

import com.jobconnect.dto.JobResponseDTO;
import com.jobconnect.entity.Jobs;
import java.util.List;



public interface JobsService {

    Jobs postJob(Jobs job, String requesterEmail);
    List<JobResponseDTO> getAllJobs();
    List<Jobs> getJobsPostedByUserId(Long userId, String requesterEmail);
    Jobs updateJob(Jobs jobDetails, Long jobId, String requesterEmail);
    boolean deleteJob(Long jobId, String requesterEmail);

}
