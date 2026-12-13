package com.time.documentaccess.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.time.documentaccess.dto.ApiResponse;
import com.time.documentaccess.dto.AuthDtos;
import com.time.documentaccess.security.AuthCookieService;
import com.time.documentaccess.service.AuthService;
import com.time.documentaccess.service.CurrentUserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth; private final AuthCookieService cookies; private final CurrentUserService current;
    public AuthController(AuthService auth,AuthCookieService cookies,CurrentUserService current){this.auth=auth;this.cookies=cookies;this.current=current;}
    @GetMapping("/csrf") public ApiResponse<AuthDtos.CsrfView> csrf(CsrfToken token){
        return ApiResponse.ok("CSRF token generated",new AuthDtos.CsrfView(token.getHeaderName(),token.getToken()));
    }
    @PostMapping("/register") public ResponseEntity<ApiResponse<AuthDtos.UserView>> register(@Valid @RequestBody AuthDtos.RegisterRequest body){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Registration successful",auth.register(body)));
    }
    @PostMapping("/login") public ApiResponse<AuthDtos.UserView> login(@Valid @RequestBody AuthDtos.LoginRequest body,HttpServletResponse response){
        var result=auth.login(body); cookies.set(response,result.token()); return ApiResponse.ok("Login successful",result.user());
    }
    @PostMapping("/logout") public ApiResponse<Void> logout(HttpServletRequest request,HttpServletResponse response){
        if(request.getCookies()!=null) for(Cookie c:request.getCookies()) if(AuthCookieService.COOKIE_NAME.equals(c.getName())) auth.revoke(c.getValue());
        cookies.clear(response); return ApiResponse.ok("Logout successful",null);
    }
    @GetMapping("/me") public ApiResponse<AuthDtos.UserView> me(){return ApiResponse.ok("Current user",AuthService.view(current.require()));}
}
