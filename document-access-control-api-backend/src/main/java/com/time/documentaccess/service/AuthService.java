package com.time.documentaccess.service;

import java.time.Instant;
import java.util.Date;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.time.documentaccess.dto.AuthDtos;
import com.time.documentaccess.exception.ApiException;
import com.time.documentaccess.model.AppUser;
import com.time.documentaccess.model.RevokedToken;
import com.time.documentaccess.model.Role;
import com.time.documentaccess.repository.RevokedTokenRepository;
import com.time.documentaccess.repository.UserRepository;
import com.time.documentaccess.security.JwtService;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager; private final JwtService jwt;
    private final RevokedTokenRepository revoked;
    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager,
                       JwtService jwt, RevokedTokenRepository revoked) {
        this.users=users; this.encoder=encoder; this.authenticationManager=authenticationManager; this.jwt=jwt; this.revoked=revoked;
    }
    public AuthDtos.UserView register(AuthDtos.RegisterRequest request) {
        String email=request.email().trim().toLowerCase();
        if(users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("An account with this email already exists");
        AppUser user=new AppUser(); user.setName(request.name().trim()); user.setEmail(email);
        user.setPasswordHash(encoder.encode(request.password())); user.setRole(Role.USER); user.setActive(true);
        return view(users.save(user));
    }
    public LoginResult login(AuthDtos.LoginRequest request) {
        try { authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(),request.password())); }
        catch(DisabledException ex){throw new ApiException(HttpStatus.FORBIDDEN,"Account is inactive");}
        catch(BadCredentialsException ex){throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");}
        AppUser user=users.findByEmailIgnoreCase(request.email().trim()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!user.isActive()) throw new ApiException(HttpStatus.FORBIDDEN,"Account is inactive");
        user.setLastLoginAt(Instant.now()); users.save(user);
        return new LoginResult(view(user),jwt.generate(user));
    }
    public void revoke(String token) {
        if(token==null || token.isBlank()) return;
        try {
            var claims=jwt.parse(token);
            if(claims.getId()!=null && claims.getExpiration()!=null) {
                RevokedToken row=new RevokedToken(); row.setJti(claims.getId()); row.setExpiresAt(claims.getExpiration().toInstant()); revoked.save(row);
            }
        } catch(Exception ignored) { /* An invalid cookie is already unusable. */ }
    }
    public static AuthDtos.UserView view(AppUser u){return new AuthDtos.UserView(u.getId(),u.getName(),u.getEmail(),u.getRole().name(),u.isActive());}
    public record LoginResult(AuthDtos.UserView user,String token){}
}
