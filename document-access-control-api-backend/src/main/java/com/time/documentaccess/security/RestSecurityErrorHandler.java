package com.time.documentaccess.security;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RestSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {
    public record ErrorBody(boolean success,String message,int status,String path,Instant timestamp,Map<String,String> errors){}
    private final ObjectMapper mapper;
    public RestSecurityErrorHandler(ObjectMapper mapper){this.mapper=mapper;}
    @Override public void commence(HttpServletRequest req,HttpServletResponse res,org.springframework.security.core.AuthenticationException ex)throws IOException{
        write(req,res,401,"Authentication is required or the session has expired");
    }
    @Override public void handle(HttpServletRequest req,HttpServletResponse res,AccessDeniedException ex)throws IOException{
        write(req,res,403,"Access denied");
    }
    private void write(HttpServletRequest req,HttpServletResponse res,int status,String message)throws IOException{
        res.setStatus(status);res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(res.getOutputStream(),new ErrorBody(false,message,status,req.getRequestURI(),Instant.now(),Map.of()));
    }
}
