package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.PartnerResponse;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import fr.miage.collectivit.usersservice.dto.UserStoreLinkRequest;
import fr.miage.collectivit.usersservice.dto.UserUpdateRequest;
import fr.miage.collectivit.usersservice.security.AuthenticatedCallerResolver;
import fr.miage.collectivit.usersservice.security.RoleAccessChecker;
import fr.miage.collectivit.usersservice.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/users", "/api/v1/users"})
@RequiredArgsConstructor
@Tag(
    name = "User Profile",
    description = "Operations related to managing user profiles, partners and store links")
@SuppressWarnings({"PMD.ExcessiveImports", "PMD.AvoidDuplicateLiterals"})
public class UserProfileController {

  private static final String OK_STATUS = "200";
  private static final String NO_CONTENT_STATUS = "204";
  private static final String BAD_REQUEST_STATUS = "400";
  private static final String UNAUTHORIZED_STATUS = "401";
  private static final String FORBIDDEN_STATUS = "403";
  private static final String NOT_FOUND_STATUS = "404";
  private static final String USER_NOT_FOUND_MSG = "User profile not found";
  private static final String UNAUTHORIZED_MSG =
      "Unauthorized - Missing authentication headers or token";
  private static final String ACCESS_DENIED_MSG = "Access denied";
  private static final String HEADER_USER_ID = "X-User-Id";
  private static final String HEADER_USER_EMAIL = "X-User-Email";

  private final UserProfileService userProfileService;

  @GetMapping("/me")
  @Operation(
      summary = "Get current user profile",
      description =
          "Retrieves the authenticated user's profile using identity headers or JWT session",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "Current user profile retrieved",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = UNAUTHORIZED_STATUS,
        description = UNAUTHORIZED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<UserResponse> getCurrentUserProfile(
      @Parameter(
              description = "UUID identifier forwarded by the gateway",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
          @RequestHeader(value = HEADER_USER_ID, required = false)
          String userIdHeader,
      @Parameter(
              description = "Email address forwarded by the gateway",
              example = "alice.dupont@example.com")
          @RequestHeader(value = HEADER_USER_EMAIL, required = false)
          String userEmailHeader,
      HttpServletRequest servletRequest) {
    String effectiveUserId =
        AuthenticatedCallerResolver.resolveAuthId(userIdHeader, servletRequest);
    String effectiveUserEmail =
        AuthenticatedCallerResolver.resolveAuthEmail(userEmailHeader, servletRequest);
    return ResponseEntity.ok(
        userProfileService.getCurrentUserProfile(effectiveUserId, effectiveUserEmail));
  }

  @GetMapping("/partners")
  @Operation(
      summary = "List partner merchants",
      description = "Retrieves active registered partners for store linking",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "List of partners matching criteria",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = PartnerResponse.class))))
  })
  public ResponseEntity<List<PartnerResponse>> getPartners(
      @Parameter(description = "Textual filter on merchant name or brand", example = "boulangerie")
          @RequestParam(value = "query", required = false)
          String query,
      @Parameter(description = "Maximum number of results to return", example = "20")
          @RequestParam(value = "limit", required = false, defaultValue = "20")
          int limit) {
    return ResponseEntity.ok(userProfileService.getPartners(query, limit));
  }

  @GetMapping("/{userId}")
  @Operation(
      summary = "Get user profile",
      description = "Retrieves user profile details by public user UUID",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "User profile found",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = "Invalid user UUID format",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Access denied: cannot view another user's personal profile",
        content = @Content)
  })
  public ResponseEntity<UserResponse> getUserProfile(
      @Parameter(
              description = "Public UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      HttpServletRequest servletRequest) {
    AuthenticatedCallerResolver.requireSelfOrPrivileged(userId, servletRequest);
    return ResponseEntity.ok(userProfileService.getUserProfile(userId));
  }

  @PostMapping("/stores")
  @Operation(
      summary = "Link store to user",
      description = "Records a relationship between a partner user and a store",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "Store successfully linked to user",
        content = @Content),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = "Invalid request payload",
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = ACCESS_DENIED_MSG,
        content = @Content)
  })
  public ResponseEntity<Void> linkStoreToUser(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Link payload between partner and store",
              required = true)
          @RequestBody
          UserStoreLinkRequest request,
      HttpServletRequest servletRequest) {
    RoleAccessChecker.requirePrivileged(
        servletRequest,
        "Access denied: only administrators or internal services can link stores to users.");
    userProfileService.linkStoreToUser(request.userId(), request.storeUid());
    return ResponseEntity.ok().build();
  }

  @PutMapping("/{userId}")
  @Operation(
      summary = "Update user profile",
      description = "Updates personal details for the specified user",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "User profile updated",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = "Invalid request payload",
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Access denied",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<UserResponse> updateUserProfile(
      @Parameter(
              description = "UUID identifier of the user to update",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Updated profile data",
              required = true)
          @RequestBody
          UserUpdateRequest request,
      HttpServletRequest servletRequest) {
    AuthenticatedCallerResolver.requireSelfOrPrivileged(userId, servletRequest);
    return ResponseEntity.ok(userProfileService.updateUserProfile(userId, request));
  }

  @DeleteMapping("/{userId}")
  @Operation(
      summary = "Delete user profile",
      description = "Deletes user profile by public user ID",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = NO_CONTENT_STATUS,
        description = "User profile successfully deleted",
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Access denied",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<Void> deleteUserProfile(
      @Parameter(
              description = "UUID identifier of the user to delete",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      HttpServletRequest servletRequest) {
    AuthenticatedCallerResolver.requireSelfOrPrivileged(userId, servletRequest);
    userProfileService.deleteUserProfile(userId);
    return ResponseEntity.noContent().build();
  }
}
