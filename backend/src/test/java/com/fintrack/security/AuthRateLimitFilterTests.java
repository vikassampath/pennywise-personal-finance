package com.fintrack.security;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class AuthRateLimitFilterTests {
    @Test
    void rejectsAuthenticationRequestsAfterConfiguredLimit() throws Exception {
        AuthRateLimitFilter filter=new AuthRateLimitFilter();
        int successful=0;
        for(int i=0;i<12;i++){
            MockHttpServletRequest request=new MockHttpServletRequest("POST","/api/v1/auth/login");
            request.setRemoteAddr("127.0.0.1");
            MockHttpServletResponse response=new MockHttpServletResponse();
            filter.doFilter(request,response,(jakarta.servlet.ServletRequest req,jakarta.servlet.ServletResponse res)->{});
            if(response.getStatus()!=429)successful++;
        }
        assertThat(successful).isEqualTo(10);
    }

    @Test
    void doesNotRateLimitOrdinaryApiRequests() throws Exception {
        AuthRateLimitFilter filter=new AuthRateLimitFilter();
        MockHttpServletRequest request=new MockHttpServletRequest("GET","/api/v1/dashboard/summary");
        request.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse response=new MockHttpServletResponse();
        filter.doFilter(request,response,(jakarta.servlet.ServletRequest req,jakarta.servlet.ServletResponse res)->{});
        assertThat(response.getStatus()).isEqualTo(200);
    }
}
