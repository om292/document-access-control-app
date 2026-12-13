package com.time.documentaccess.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.time.documentaccess.exception.ApiException;
import com.time.documentaccess.model.AppUser;
import com.time.documentaccess.repository.UserRepository;

@Service
public class CurrentUserService {
    private final UserRepository users;
    public CurrentUserService(UserRepository users){this.users=users;}
    public AppUser require() {
        Authentication auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !auth.isAuthenticated()) throw ApiException.forbidden("Authentication required");
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> ApiException.forbidden("Account is unavailable"));
    }
}
