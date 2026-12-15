package com.incident.management.controller;

import com.incident.management.dto.AuthResponse;
import com.incident.management.dto.LoginRequest;
import com.incident.management.dto.RegisterRequest;
import com.incident.management.exception.GlobalExceptionHandler.ApiError;
import com.incident.management.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Public endpoints for user registration and JWT login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Register a new user",
            description = "Creates a REPORTER or RESOLVER account in MongoDB and returns a JWT Bearer token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User registered successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error (invalid email, blank field, short password, or invalid role)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-14T15:30:00Z",
                                      "status": 400,
                                      "error": "Bad Request",
                                      "message": "email: Email must be valid",
                                      "fieldErrors": {
                                        "email": "Email must be valid"
                                      }
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Email already registered",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-14T15:30:00Z",
                                      "status": 409,
                                      "error": "Conflict",
                                      "message": "An account with this email already exists"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<AuthResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Registration payload",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(name = "Reporter", value = """
                                            {
                                              "name": "Alice Reporter",
                                              "email": "reporter@example.com",
                                              "password": "Password@123",
                                              "role": "REPORTER"
                                            }
                                            """),
                                    @ExampleObject(name = "Resolver", value = """
                                            {
                                              "name": "Bob Resolver",
                                              "email": "resolver@example.com",
                                              "password": "Password@123",
                                              "role": "RESOLVER"
                                            }
                                            """)
                            }
                    )
            )
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(
            summary = "Authenticate user and issue JWT",
            description = "Validates email and password against MongoDB and returns a JWT Bearer token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Login successful",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid email or password",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "timestamp": "2026-12-14T15:30:00Z",
                                      "status": 401,
                                      "error": "Unauthorized",
                                      "message": "Invalid email or password"
                                    }
                                    """)
                    )
            )
    })
    public ResponseEntity<AuthResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Login credentials",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "email": "reporter@example.com",
                                      "password": "Password@123"
                                    }
                                    """)
                    )
            )
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }
}
