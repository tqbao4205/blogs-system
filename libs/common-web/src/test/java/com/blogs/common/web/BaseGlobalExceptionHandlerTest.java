package com.blogs.common.web;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class BaseGlobalExceptionHandlerTest {

    private final BaseGlobalExceptionHandler handler = new BaseGlobalExceptionHandler() {};

    @Test
    void handlesIllegalArgument() {
        ResponseEntity<ApiResponse<Void>> res = handler.handleIllegalArgument(new IllegalArgumentException("bad"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody().success()).isFalse();
        assertThat(res.getBody().message()).isEqualTo("bad");
    }

    @Test
    void handlesRateLimit() {
        RequestNotPermitted ex = RequestNotPermitted.createRequestNotPermitted(RateLimiter.ofDefaults("test"));
        ResponseEntity<ApiResponse<Void>> res = handler.handleRateLimit(ex);
        assertThat(res.getStatusCode().value()).isEqualTo(429);
        assertThat(res.getBody().success()).isFalse();
    }

    @Test
    void handlesCircuitOpen() {
        CallNotPermittedException ex = CallNotPermittedException.createCallNotPermittedException(
                CircuitBreaker.ofDefaults("test")
        );
        ResponseEntity<ApiResponse<Void>> res = handler.handleCircuitOpen(ex);
        assertThat(res.getStatusCode().value()).isEqualTo(503);
        assertThat(res.getBody().success()).isFalse();
    }
}
