package com.jobconnect.service;

import com.jobconnect.entity.Applications;

import java.util.List;

public interface ApplicationsService {
   Applications applyToJob(Long userId, Long jobId);
   List<Applications> getAllApplications(String email);
   List<Applications> getApplicationsByUserId(Long userId, String email);
   List<Applications> getApplicationsByJobId(Long jobId, String requesterEmail);
   Boolean deleteApplication(Long applicationId, String requestEmail);
   Applications updateApplicationStatus(Long applicationId, String newStatus, String requesterEmail);


}
