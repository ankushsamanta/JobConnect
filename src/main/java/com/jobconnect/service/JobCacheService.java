package com.jobconnect.service;

import com.jobconnect.dto.JobResponseDTO;
import com.jobconnect.entity.Jobs;

import java.util.List;

public interface JobCacheService {

    List<JobResponseDTO> getAllJobsFromCache();

    void saveAllJobsToCache(List<JobResponseDTO> jobs);

    void deleteAllJobsCache();
}
