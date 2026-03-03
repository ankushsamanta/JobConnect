package com.jobconnect.controller;

import com.jobconnect.entity.Applications;
import com.jobconnect.service.ApplicationsService;
import com.jobconnect.service.UsersService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
@Tag(name="Applications APIs")
public class ApplicationsController {

    @Autowired
    private ApplicationsService applicationsService;

    @Autowired
    private UsersService usersService;

    @PostMapping("/apply/{jobId}")
    public ResponseEntity<?> applyToJob(@PathVariable Long jobId, Authentication auth) {

        String email = auth.getName();
        Long userId = usersService.getUserIdByEmail(email);
        try {
            Applications application = applicationsService.applyToJob(userId, jobId);
            return new ResponseEntity<>(application, HttpStatus.CREATED);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Applications>> getAllApplications(Authentication auth) {
        List<Applications> application = applicationsService.getAllApplications(auth.getName());
        return new ResponseEntity<>(application, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<?> getApplicationByUserId(@PathVariable Long userId , Authentication auth) {
        List<Applications> application = applicationsService.getApplicationsByUserId(userId,auth.getName());
        if (!application.isEmpty()) {
            return new ResponseEntity<>(application, HttpStatus.OK);
        }
        return new ResponseEntity<>("No applications found for this user", HttpStatus.NOT_FOUND);
    }

    @GetMapping("/job/{jobId}")
    //@PreAuthorize("hasRole('ADMIN') or hasRole('RECRUITER')")
    public ResponseEntity<?> getApplicationsByJobId(@PathVariable Long jobId, Authentication auth) {

        List<Applications> all = applicationsService.getApplicationsByJobId(jobId, auth.getName());
        if(all != null && !all.isEmpty())
        {
            return new ResponseEntity<>(all, HttpStatus.OK);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No applications found for this job");
    }


    @DeleteMapping("/{applicationId}")
    //@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteApplicationById(@PathVariable Long applicationId, Authentication auth) {
        Boolean del = applicationsService.deleteApplication(applicationId, auth.getName());
        if (del) {
            return new ResponseEntity<>("Application details deleted successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Application details not deleted", HttpStatus.NOT_FOUND);
        }
    }

    //@PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<?> updateApplicationStatus(@PathVariable Long applicationId, @RequestParam String newStatus, Authentication auth) {
        String email = auth.getName();
        Applications application = applicationsService.updateApplicationStatus(applicationId, newStatus, email);
        if (application != null) {
            return ResponseEntity.ok(application);

        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Application not found");
    }


}
