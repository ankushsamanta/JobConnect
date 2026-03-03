package com.jobconnect.controller;

import com.jobconnect.dto.JobResponseDTO;
import com.jobconnect.entity.Jobs;
import com.jobconnect.service.JobsService;
import com.jobconnect.service.UsersService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/jobs")
@Tag(name="Jobs APIs")
public class JobsController {

    @Autowired
    private JobsService jobsService;

    @Autowired
    private UsersService usersService;

    //@PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    @PostMapping("/post")
    public ResponseEntity<?> postJob(@Valid @RequestBody Jobs job, Authentication auth){
        String email = auth.getName();
        Jobs createdJob = jobsService.postJob(job, email);

        if(createdJob != null) {
            return new ResponseEntity<>(createdJob, HttpStatus.CREATED);
        }
        else
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> getAllJobs()
    {
        return new ResponseEntity<>(jobsService.getAllJobs(), HttpStatus.OK);
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getJobsPostedByUser(@PathVariable Long userId, Authentication auth)
    {
        String email = auth.getName();
        List<Jobs> all = jobsService.getJobsPostedByUserId(userId, email);
        return new ResponseEntity<>(all, HttpStatus.OK);
    }


    @PutMapping("/{jobId}")
    public ResponseEntity<?> updateJob(@RequestBody Jobs jobDetails, @PathVariable Long jobId, Authentication auth)
    {
        String email = auth.getName();
        Jobs updatedJob = jobsService.updateJob(jobDetails, jobId, email);
        if(updatedJob != null) {
            return new ResponseEntity<>(updatedJob, HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }


    @DeleteMapping("/{jobId}")

    public ResponseEntity<?> deleteJob(@PathVariable Long jobId, Authentication auth)
    {
        String email = auth.getName();
        Boolean del = jobsService.deleteJob(jobId, email);
        if(del)
        {
            return new ResponseEntity<>("Job details deleted successfully", HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>("Job details not deleted", HttpStatus.NOT_FOUND);
        }
    }

}
