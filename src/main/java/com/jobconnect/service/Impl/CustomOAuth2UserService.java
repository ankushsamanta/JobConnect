package com.jobconnect.service.Impl;

import com.jobconnect.entity.Roles;
import com.jobconnect.entity.Users;
import com.jobconnect.enums.AuthProvider;
import com.jobconnect.repository.RolesRepository;
import com.jobconnect.repository.UsersRepository;
import com.jobconnect.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private RolesRepository rolesRepository;

    @Autowired
    private EmailService emailService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException
    {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String providerId = oAuth2User.getAttribute("sub");

        Optional<Users> optionalUser = usersRepository.findByEmail(email);

        boolean isNewUser = false;

        Users user;
        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            user.setAuth_provider(AuthProvider.GOOGLE);
            user.setProvider_id(providerId);
        } else {
            user = new Users();
            user.setEmail(email);
            user.setName(name);
            user.setAuth_provider(AuthProvider.GOOGLE);
            user.setProvider_id(providerId);

            Roles defaultRole = rolesRepository.findByRoleName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));

            Set<Roles> roles = new HashSet<>();
            roles.add(defaultRole);
            user.setRoles(roles);
            isNewUser = true;
        }

        usersRepository.save(user);
        if(isNewUser)
        {
            emailService.sendWelcomeMail(
                    user.getEmail(),
                    "Welcome to JobConnect",
                    "Hi " + user.getName() + ",\n\n" +
                            "Welcome to JobConnect!\n" +
                            "You have successfully signed up using Google.\n\n" +
                            "Happy job hunting!\n\n" +
                            "Regards,\nJobConnect Team"
            );
        }


        return oAuth2User;
    }
}