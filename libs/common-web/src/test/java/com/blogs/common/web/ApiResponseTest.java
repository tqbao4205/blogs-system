package com.blogs.common.web;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void buildsSuccessAndErrorResponses() {
        ApiResponse<String> ok = ApiResponse.ok("hello");
        assertThat(ok.success()).isTrue();
        assertThat(ok.status()).isEqualTo(200);
        assertThat(ok.data()).isEqualTo("hello");

        ApiResponse<String> created = ApiResponse.created("Created", "id-1");
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.message()).isEqualTo("Created");

        ApiResponse<Void> error = ApiResponse.error(409, "Conflict");
        assertThat(error.success()).isFalse();
        assertThat(error.status()).isEqualTo(409);
        assertThat(error.data()).isNull();
    }
}
