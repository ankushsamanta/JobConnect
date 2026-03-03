package com.jobconnect.dto;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Set<String> roles;
}
