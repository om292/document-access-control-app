package com.time.documentaccess.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.time.documentaccess.model.AppUser;
import com.time.documentaccess.model.Role;
import com.time.documentaccess.repository.UserRepository;

@Component
public class AdminInitializer implements ApplicationRunner {
    private final UserRepository users; private final PasswordEncoder encoder;
    @Value("${app.admin.name:}") private String name;
    @Value("${app.admin.email:}") private String email;
    @Value("${app.admin.password:}") private String password;
    public AdminInitializer(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
    @Override public void run(ApplicationArguments args){
        if(email==null || email.isBlank()) return;
        if(password==null || password.length()<12) throw new IllegalStateException("APP_ADMIN_PASSWORD must contain at least 12 characters when bootstrapping an admin");
        String normalized=email.trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(normalized)) return;
        AppUser admin=new AppUser(); admin.setName(name==null||name.isBlank()?"System Administrator":name.trim());
        admin.setEmail(normalized); admin.setPasswordHash(encoder.encode(password)); admin.setRole(Role.ADMIN); admin.setActive(true);
        users.save(admin);
    }
}
