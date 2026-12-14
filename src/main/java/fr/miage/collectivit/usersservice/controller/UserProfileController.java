package fr.miage.collectivit.usersservice.controller;

import fr.miage.collectivit.usersservice.config.OpenApiConfig;
import fr.miage.collectivit.usersservice.dto.NotificationPreferencesResponse;
import fr.miage.collectivit.usersservice.dto.NotificationPreferencesUpdateRequest;
import fr.miage.collectivit.usersservice.dto.PartnerResponse;
import fr.miage.collectivit.usersservice.dto.UserResponse;
import fr.miage.collectivit.usersservice.dto.UserStoreLinkRequest;
import fr.miage.collectivit.usersservice.dto.UserUpdateRequest;
import fr.miage.collectivit.usersservice.dto.VehicleRequest;
import fr.miage.collectivit.usersservice.dto.VehicleResponse;
import fr.miage.collectivit.usersservice.exception.ForbiddenException;
import fr.miage.collectivit.usersservice.exception.UnauthorizedException;
import fr.miage.collectivit.usersservice.security.JwtAuthInterceptor;
import fr.miage.collectivit.usersservice.service.MarketingUnsubscribeTokenService;
import fr.miage.collectivit.usersservice.service.StockAlertUnsubscribeTokenService;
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
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@Tag(
    name = "User Profile",
    description = "Operations related to managing user profiles and vehicles")
@SuppressWarnings({"PMD.ExcessiveImports", "PMD.TooManyMethods", "PMD.AvoidDuplicateLiterals"})
public class UserProfileController {

  private static final String OK_STATUS = "200";
  private static final String CREATED_STATUS = "201";
  private static final String NO_CONTENT_STATUS = "204";
  private static final String BAD_REQUEST_STATUS = "400";
  private static final String UNAUTHORIZED_STATUS = "401";
  private static final String FORBIDDEN_STATUS = "403";
  private static final String NOT_FOUND_STATUS = "404";
  private static final String CONFLICT_STATUS = "409";
  private static final String USER_NOT_FOUND_MSG = "User profile not found";
  private static final String UNAUTHORIZED_MSG =
      "Unauthorized - Missing authentication headers or token";
  private static final String ACCESS_DENIED_MSG = "Access denied";
  private static final String INVALID_PLATE_MSG = "Invalid license plate";
  private static final String USER_OR_VEHICLE_NOT_FOUND_MSG = "User or vehicle not found";
  private static final String HEADER_USER_ID = "X-User-Id";
  private static final String HEADER_USER_EMAIL = "X-User-Email";
  private static final String ROLE_ADMIN = "ADMIN";
  private static final String ROLE_SERVICE = "SERVICE";

  private final UserProfileService userProfileService;
  private final StockAlertUnsubscribeTokenService unsubscribeTokenService;
  private final MarketingUnsubscribeTokenService marketingUnsubscribeTokenService;

  public UserProfileController(UserProfileService userProfileService) {
    this(userProfileService, null, null);
  }

  public UserProfileController(
      UserProfileService userProfileService,
      StockAlertUnsubscribeTokenService unsubscribeTokenService) {
    this(userProfileService, unsubscribeTokenService, null);
  }

  @Autowired
  public UserProfileController(
      UserProfileService userProfileService,
      StockAlertUnsubscribeTokenService unsubscribeTokenService,
      MarketingUnsubscribeTokenService marketingUnsubscribeTokenService) {
    this.userProfileService = userProfileService;
    this.unsubscribeTokenService = unsubscribeTokenService;
    this.marketingUnsubscribeTokenService = marketingUnsubscribeTokenService;
  }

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
    String effectiveUserId = resolveAuthId(userIdHeader, servletRequest);
    String effectiveUserEmail = resolveAuthEmail(userEmailHeader, servletRequest);
    return ResponseEntity.ok(
        userProfileService.getCurrentUserProfile(effectiveUserId, effectiveUserEmail));
  }

  private String resolveAuthId(String headerId, HttpServletRequest servletRequest) {
    if (servletRequest != null) {
      String jwtUserId = (String) servletRequest.getAttribute(JwtAuthInterceptor.ATTR_USER_ID);
      return (jwtUserId != null && !jwtUserId.isBlank()) ? jwtUserId : null;
    }
    return (headerId != null && !headerId.isBlank()) ? headerId : null;
  }

  private String resolveAuthEmail(String headerEmail, HttpServletRequest servletRequest) {
    if (servletRequest != null) {
      String jwtEmail = (String) servletRequest.getAttribute(JwtAuthInterceptor.ATTR_USER_EMAIL);
      return (jwtEmail != null && !jwtEmail.isBlank()) ? jwtEmail : null;
    }
    return (headerEmail != null && !headerEmail.isBlank()) ? headerEmail : null;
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
    checkUserAccess(userId, servletRequest);
    return ResponseEntity.ok(userProfileService.getUserProfile(userId));
  }

  private record CallerIdentity(String role, String userId) {
    boolean isPrivileged() {
      return ROLE_ADMIN.equalsIgnoreCase(role) || ROLE_SERVICE.equalsIgnoreCase(role);
    }

    boolean isMissing() {
      return role == null && userId == null;
    }
  }

  private CallerIdentity extractCallerIdentity(HttpServletRequest servletRequest) {
    if (servletRequest == null) {
      throw new UnauthorizedException("Authentication context is required.");
    }
    String role = (String) servletRequest.getAttribute(JwtAuthInterceptor.ATTR_USER_ROLE);
    String authUserId = resolveAuthId(null, servletRequest);
    CallerIdentity caller = new CallerIdentity(role, authUserId);
    if (caller.isMissing()) {
      throw new UnauthorizedException("Authentication context is required.");
    }
    return caller;
  }

  private void checkUserAccess(UUID targetUserId, HttpServletRequest servletRequest) {
    if (targetUserId == null) {
      throw new UnauthorizedException("Authentication context is required.");
    }
    CallerIdentity caller = extractCallerIdentity(servletRequest);
    if (caller.isPrivileged()) {
      return;
    }
    if (!isTargetUser(targetUserId, caller.userId())) {
      throw new ForbiddenException(
          "Access denied: you are not authorized to access or modify this user's resources.");
    }
  }

  private boolean isTargetUser(UUID targetUserId, String authUserId) {
    if (authUserId == null || authUserId.isBlank()) {
      return false;
    }
    try {
      return UUID.fromString(authUserId.trim()).equals(targetUserId);
    } catch (IllegalArgumentException ignored) {
      return false;
    }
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
    if (!extractCallerIdentity(servletRequest).isPrivileged()) {
      throw new ForbiddenException(
          "Access denied: only administrators or internal services can link stores to users.");
    }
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
    checkUserAccess(userId, servletRequest);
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
    checkUserAccess(userId, servletRequest);
    userProfileService.deleteUserProfile(userId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{userId}/vehicles")
  @Operation(
      summary = "Get user vehicles",
      description = "Retrieves the list of registered vehicles for a user",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "List of vehicles",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = VehicleResponse.class)))),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = ACCESS_DENIED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<List<VehicleResponse>> getVehicles(
      @Parameter(
              description = "UUID identifier of the owner user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      HttpServletRequest servletRequest) {
    checkUserAccess(userId, servletRequest);
    return ResponseEntity.ok(userProfileService.getVehicles(userId));
  }

  @PostMapping("/{userId}/vehicles")
  @Operation(
      summary = "Add vehicle",
      description = "Associates a new license plate to the specified user",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = CREATED_STATUS,
        description = "Vehicle successfully added",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = VehicleResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = INVALID_PLATE_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = ACCESS_DENIED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = CONFLICT_STATUS,
        description = "Vehicle license plate already registered for this user",
        content = @Content)
  })
  public ResponseEntity<VehicleResponse> addVehicle(
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Vehicle information to add",
              required = true)
          @RequestBody
          VehicleRequest request,
      HttpServletRequest servletRequest) {
    checkUserAccess(userId, servletRequest);
    VehicleResponse response = userProfileService.addVehicle(userId, request);
    URI location = URI.create("/v1/users/" + userId + "/vehicles/" + response.licensePlate());
    return ResponseEntity.created(location).body(response);
  }

  @PutMapping("/{userId}/vehicles/{vehicleId}")
  @Operation(
      summary = "Update vehicle",
      description = "Updates an existing license plate for the specified user",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "Vehicle successfully updated",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = VehicleResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = INVALID_PLATE_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = ACCESS_DENIED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_OR_VEHICLE_NOT_FOUND_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = CONFLICT_STATUS,
        description = "New vehicle license plate already registered for this user",
        content = @Content)
  })
  public ResponseEntity<VehicleResponse> updateVehicle(
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      @Parameter(
              description = "Vehicle identifier or previous license plate",
              example = "AA-123-BB",
              required = true)
          @PathVariable
          String vehicleId,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "New license plate details",
              required = true)
          @RequestBody
          VehicleRequest request,
      HttpServletRequest servletRequest) {
    checkUserAccess(userId, servletRequest);
    return ResponseEntity.ok(userProfileService.updateVehicle(userId, vehicleId, request));
  }

  @DeleteMapping("/{userId}/vehicles/{vehicleId}")
  @Operation(
      summary = "Remove vehicle",
      description = "Disassociates a vehicle from the specified user",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = NO_CONTENT_STATUS,
        description = "Vehicle successfully removed",
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = ACCESS_DENIED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_OR_VEHICLE_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<Void> removeVehicle(
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              required = true)
          @PathVariable
          UUID userId,
      @Parameter(
              description = "Vehicle identifier or license plate to delete",
              example = "AA-123-BB",
              required = true)
          @PathVariable
          String vehicleId,
      HttpServletRequest servletRequest) {
    checkUserAccess(userId, servletRequest);
    userProfileService.removeVehicle(userId, vehicleId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/me/vehicles")
  @Operation(
      summary = "Get current user vehicles",
      description = "Retrieves the list of registered vehicles for the authenticated client",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "List of vehicles",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = VehicleResponse.class)))),
    @ApiResponse(
        responseCode = UNAUTHORIZED_STATUS,
        description = UNAUTHORIZED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Only clients can register vehicles",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<List<VehicleResponse>> getCurrentUserVehicles(
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
          @RequestHeader(value = HEADER_USER_ID, required = false)
          String userIdHeader,
      @Parameter(description = "Email address of the user", example = "alice.dupont@example.com")
          @RequestHeader(value = HEADER_USER_EMAIL, required = false)
          String userEmailHeader,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    String authEmail = resolveAuthEmail(userEmailHeader, servletRequest);
    return ResponseEntity.ok(userProfileService.getCurrentUserVehicles(authUserId, authEmail));
  }

  @PostMapping("/me/vehicles")
  @Operation(
      summary = "Add vehicle for current user",
      description = "Associates a new license plate to the authenticated client",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = CREATED_STATUS,
        description = "Vehicle successfully added",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = VehicleResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = INVALID_PLATE_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = UNAUTHORIZED_STATUS,
        description = UNAUTHORIZED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Only clients can register vehicles",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_NOT_FOUND_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = CONFLICT_STATUS,
        description = "Vehicle license plate already registered for this user",
        content = @Content)
  })
  public ResponseEntity<VehicleResponse> addCurrentUserVehicle(
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
          @RequestHeader(value = HEADER_USER_ID, required = false)
          String userIdHeader,
      @Parameter(description = "Email address of the user", example = "alice.dupont@example.com")
          @RequestHeader(value = HEADER_USER_EMAIL, required = false)
          String userEmailHeader,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Vehicle information to register",
              required = true)
          @RequestBody
          VehicleRequest request,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    String authEmail = resolveAuthEmail(userEmailHeader, servletRequest);
    VehicleResponse response =
        userProfileService.addCurrentUserVehicle(authUserId, authEmail, request);
    URI location = URI.create("/v1/users/me/vehicles/" + response.licensePlate());
    return ResponseEntity.created(location).body(response);
  }

  @PutMapping("/me/vehicles/{vehicleId}")
  @Operation(
      summary = "Update vehicle for current user",
      description = "Updates an existing license plate for the authenticated client",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = OK_STATUS,
        description = "Vehicle successfully updated",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = VehicleResponse.class))),
    @ApiResponse(
        responseCode = BAD_REQUEST_STATUS,
        description = INVALID_PLATE_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = UNAUTHORIZED_STATUS,
        description = UNAUTHORIZED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Only clients can modify vehicles",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_OR_VEHICLE_NOT_FOUND_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = CONFLICT_STATUS,
        description = "New vehicle license plate already registered for this user",
        content = @Content)
  })
  public ResponseEntity<VehicleResponse> updateCurrentUserVehicle(
      @Parameter(
              description = "Current vehicle identifier or license plate",
              example = "AA-123-BB",
              required = true)
          @PathVariable
          String vehicleId,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Nouvelle plaque d'immatriculation",
              required = true)
          @RequestBody
          VehicleRequest request,
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
          @RequestHeader(value = HEADER_USER_ID, required = false)
          String userIdHeader,
      @Parameter(description = "Email address of the user", example = "alice.dupont@example.com")
          @RequestHeader(value = HEADER_USER_EMAIL, required = false)
          String userEmailHeader,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    String authEmail = resolveAuthEmail(userEmailHeader, servletRequest);
    return ResponseEntity.ok(
        userProfileService.updateCurrentUserVehicle(authUserId, authEmail, vehicleId, request));
  }

  @DeleteMapping("/me/vehicles/{vehicleId}")
  @Operation(
      summary = "Remove vehicle for current user",
      description = "Disassociates a vehicle from the authenticated client",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  @ApiResponses({
    @ApiResponse(
        responseCode = NO_CONTENT_STATUS,
        description = "Vehicle successfully removed",
        content = @Content),
    @ApiResponse(
        responseCode = UNAUTHORIZED_STATUS,
        description = UNAUTHORIZED_MSG,
        content = @Content),
    @ApiResponse(
        responseCode = FORBIDDEN_STATUS,
        description = "Forbidden - Only clients can remove vehicles",
        content = @Content),
    @ApiResponse(
        responseCode = NOT_FOUND_STATUS,
        description = USER_OR_VEHICLE_NOT_FOUND_MSG,
        content = @Content)
  })
  public ResponseEntity<Void> removeCurrentUserVehicle(
      @Parameter(
              description = "Vehicle identifier or license plate to delete",
              example = "AA-123-BB",
              required = true)
          @PathVariable
          String vehicleId,
      @Parameter(
              description = "UUID identifier of the user",
              example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
          @RequestHeader(value = HEADER_USER_ID, required = false)
          String userIdHeader,
      @Parameter(description = "Email address of the user", example = "alice.dupont@example.com")
          @RequestHeader(value = HEADER_USER_EMAIL, required = false)
          String userEmailHeader,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    String authEmail = resolveAuthEmail(userEmailHeader, servletRequest);
    userProfileService.removeCurrentUserVehicle(authUserId, authEmail, vehicleId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/me/notification-preferences")
  @Operation(
      summary = "Get current user email notification preferences",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<NotificationPreferencesResponse> getNotificationPreferences(
      @RequestHeader(value = HEADER_USER_ID, required = false) String userIdHeader,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    return ResponseEntity.ok(userProfileService.getNotificationPreferences(authUserId));
  }

  @PatchMapping("/me/notification-preferences")
  @Operation(
      summary = "Update current user email notification preferences",
      security = @SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME))
  public ResponseEntity<NotificationPreferencesResponse> updateNotificationPreferences(
      @RequestBody NotificationPreferencesUpdateRequest request,
      @RequestHeader(value = HEADER_USER_ID, required = false) String userIdHeader,
      HttpServletRequest servletRequest) {
    String authUserId = resolveAuthId(userIdHeader, servletRequest);
    return ResponseEntity.ok(userProfileService.updateNotificationPreferences(authUserId, request));
  }

  @PostMapping(
      value = "/{userId}/stock-alerts/unsubscribe",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Unsubscribe user from stock alert emails via signed Bearer token")
  public ResponseEntity<Map<String, String>> unsubscribeStockAlerts(
      @PathVariable UUID userId,
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
    String token =
        authHeader != null && authHeader.startsWith("Bearer ")
            ? authHeader.substring("Bearer ".length()).trim()
            : "";
    if (unsubscribeTokenService == null || !unsubscribeTokenService.isValidToken(userId, token)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(
              Map.of(
                  "status",
                  "invalid",
                  "message",
                  "Ce lien de désabonnement est invalide ou a expiré."));
    }
    userProfileService.unsubscribeStockAlerts(userId);
    return ResponseEntity.ok(
        Map.of(
            "status",
            "unsubscribed",
            "message",
            "Vous ne recevrez plus d'emails d'alerte de stock pour votre compte commerçant."));
  }

  @PostMapping(
      value = "/{userId}/marketing-emails/unsubscribe",
      produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(
      summary = "Unsubscribe user from promotional/newsletter emails via signed Bearer token")
  public ResponseEntity<Map<String, String>> unsubscribeMarketingEmails(
      @PathVariable UUID userId,
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
    String token =
        authHeader != null && authHeader.startsWith("Bearer ")
            ? authHeader.substring("Bearer ".length()).trim()
            : "";
    if (marketingUnsubscribeTokenService == null
        || !marketingUnsubscribeTokenService.isValidToken(userId, token)) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(
              Map.of(
                  "status",
                  "invalid",
                  "message",
                  "Ce lien de désabonnement est invalide ou a expiré."));
    }
    userProfileService.unsubscribeMarketingEmails(userId);
    return ResponseEntity.ok(
        Map.of(
            "status",
            "unsubscribed",
            "message",
            "Vous ne recevrez plus d'e-mails promotionnels, d'enquêtes ou de newsletters ShopLoc."));
  }
}
