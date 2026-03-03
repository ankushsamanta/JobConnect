package com.jobconnect.dto;

import lombok.*;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class JobResponseDTO {
    private Long id;
    private String job_title;
    private String job_description;
    private String location;
    private String skills;
    private String experience;
    private String created_at;

    private PostedByDTO postedBy; // only minimal user info

    @Getter @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class PostedByDTO {
        private Long id;
        private String name;
        private String email;
    }
}
