package com.jobconnect.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jobconnect.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "roles")
@Table(
        name = "APPLICATIONS",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "job_id"})
)
public class Applications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long application_id;

    @ManyToOne(fetch = FetchType.LAZY) // Many applications for one job.
    @JoinColumn(name = "job_id", nullable = false)
    @JsonIgnore
    private Jobs job;

    @ManyToOne(fetch = FetchType.LAZY) //One user can apply to many jobs(applications)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private Users user;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime applied_at;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false)
    private ApplicationStatus applicationStatus;


}
