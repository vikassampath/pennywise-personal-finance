package com.fintrack.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {
    private static final int LIMIT_PER_MINUTE=10;
    private final Map<String,Window> attempts=new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException,IOException {
        String uri=request.getRequestURI();
        boolean protectedRequest=request.getMethod().equals("POST")&&(
            uri.equals("/api/v1/auth/login")||uri.equals("/api/v1/auth/register")||uri.equals("/api/v1/auth/refresh"));
        if(!protectedRequest){filterChain.doFilter(request,response);return;}

        String key=request.getRemoteAddr()+"|"+uri;
        long now=Instant.now().getEpochSecond();
        Window window=attempts.compute(key,(ignored,current)->{
            if(current==null||now-current.startedAt>=60)return new Window(now);
            current.count++;
            return current;
        });
        if(window.count>LIMIT_PER_MINUTE){
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":\"RATE_LIMITED\",\"message\":\"Too many authentication attempts\"}");
            return;
        }
        filterChain.doFilter(request,response);
    }

    public void clear(){attempts.clear();}

    private static final class Window {
        private final long startedAt;
        private int count=1;
        private Window(long startedAt){this.startedAt=startedAt;}
    }
}
