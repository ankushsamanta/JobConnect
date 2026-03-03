package com.jobconnect.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.jobconnect.enums.AuthProvider;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude="roles")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "USERS")
public class Users{


    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @Column(nullable = false)
    private String name;


    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private AuthProvider auth_provider;


    @Column(nullable = false)
    private String provider_id; // Google "sub"


    //private Boolean is_active;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime created_at;

    //1 user can have multiple roles and multiple roles can be assigned to a user. that's why using many to many
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)  //(fetch = FetchType.EAGER, cascade = {})// ✅ EAGER to ensure roles are available during authentication; avoid ALL cascade on reference data
    @JoinTable(
            name = "user_roles", // this is column name between users and roles table as relational databases (like MySQL) can’t directly represent many-to-many.
            joinColumns = @JoinColumn(name = "user_id"), //from users table
            inverseJoinColumns = @JoinColumn(name = "role_id") // from roles table
    )
    @JsonIgnoreProperties("users")
    private Set<Roles> roles = new HashSet<>();

}
