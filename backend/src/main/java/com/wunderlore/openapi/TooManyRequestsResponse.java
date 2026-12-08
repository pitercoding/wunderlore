package com.wunderlore.openapi;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.http.ProblemDetail;

import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

// Documents the 429 error response of an endpoint. The body is always a ProblemDetail
// (RFC 9457), sent as application/problem+json.
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
        responseCode = "429",
        description = "Too many creations in a short time. The Retry-After header says how many seconds to wait.",
        headers = @Header(name = "Retry-After", description = "Seconds to wait before trying again.",
                schema = @Schema(type = "integer")),
        content = @Content(mediaType = "application/problem+json",
                schema = @Schema(implementation = ProblemDetail.class)))
public @interface TooManyRequestsResponse {
}
