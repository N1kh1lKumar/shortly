package com.shortly;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    @Test
    void returnsTooManyRequestsAtLimit() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/url/shorten");
        request.setRemoteAddr("127.0.0.1");

        MockHttpServletResponse first = new MockHttpServletResponse();
        filter.doFilter(request, first, new MockFilterChain());
        assertEquals(200, first.getStatus());

        MockHttpServletResponse second = new MockHttpServletResponse();
        filter.doFilter(request, second, new MockFilterChain());
        assertEquals(429, second.getStatus());
    }

    @Test
    void ignoresNonShortenRequests() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/abc123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(200, response.getStatus());
    }
}
