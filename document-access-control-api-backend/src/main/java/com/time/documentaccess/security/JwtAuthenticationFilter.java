package com.time.documentaccess.security;

import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.time.documentaccess.repository.UserRepository;
import com.time.documentaccess.repository.RevokedTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository users;
    private final RevokedTokenRepository revoked;
    public JwtAuthenticationFilter(JwtService jwtService, UserRepository users, RevokedTokenRepository revoked) {
        this.jwtService=jwtService; this.users=users; this.revoked=revoked;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = null;
        Cookie[] cookies=request.getCookies();
        if(cookies!=null) for(Cookie cookie:cookies) if(AuthCookieService.COOKIE_NAME.equals(cookie.getName())) token=cookie.getValue();
        if(token!=null && !token.isBlank() && SecurityContextHolder.getContext().getAuthentication()==null) {
            try {
                var claims=jwtService.parse(token);
                String jti=claims.getId();
                var user=users.findByEmailIgnoreCase(claims.getSubject()).orElse(null);
                if(user!=null && user.isActive() && (jti==null || !revoked.existsByJti(jti))) {
                    var auth=new UsernamePasswordAuthenticationToken(user.getEmail(), null,
                            List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().name())));
                    auth.setDetails(user.getId());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch(Exception ignored) { SecurityContextHolder.clearContext(); }
        }
        chain.doFilter(request,response);
    }
}
