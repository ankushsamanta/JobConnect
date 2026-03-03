package com.jobconnect.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "JOBS")
public class Jobs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long id;

    @NotBlank
    @Size(min = 1, max = 100)
    private String job_title;

    @NotBlank
    private String job_description;

    @NotBlank
    private String location;

    @NotBlank
    private String skills;

    @NotBlank
    private String experience;

    @ManyToOne(fetch = FetchType.LAZY)  // Many jobs can be posted by one user
    @JoinColumn(name = "posted_by", nullable = false)
    private Users postedBy;

    @CreationTimestamp
    private LocalDateTime created_at;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL) // one job can hv many applications
    private List<Applications> applications;


}
