package fr.miage.collectivit.usersservice.service.client;

import fr.miage.collectivit.usersservice.security.JwtTokenService;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class CampaignSegmentsHttpClient implements CampaignSegmentsClient {

  private static final String BEARER_PREFIX = "Bearer ";

  private final RestClient loyaltyRestClient;
  private final RestClient salesRestClient;
  private final JwtTokenService jwtTokenService;

  @SuppressWarnings("PMD.CloseResource")
  public CampaignSegmentsHttpClient(
      @Value("${LOYALTY_SERVICE_URL:http://loyalty-service:8080}") String loyaltyServiceUrl,
      @Value("${SALES_SERVICE_URL:http://sales-service:8080}") String salesServiceUrl,
      JwtTokenService jwtTokenService) {
    HttpClient httpClient =
        HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(2))
            .build();
    JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
    factory.setReadTimeout(Duration.ofSeconds(3));
    this.loyaltyRestClient =
        RestClient.builder().baseUrl(loyaltyServiceUrl).requestFactory(factory).build();
    this.salesRestClient =
        RestClient.builder().baseUrl(salesServiceUrl).requestFactory(factory).build();
    this.jwtTokenService = jwtTokenService;
  }

  @Override
  public List<String> getActiveVfpUserIds() {
    return fetchIds(loyaltyRestClient, "/v1/loyalty/internal/segments/vfp-members");
  }

  @Override
  public List<String> getNearVfpUserIds(int minPurchases) {
    return fetchIds(
        loyaltyRestClient, "/v1/loyalty/internal/segments/near-vfp?minPurchases=" + minPurchases);
  }

  @Override
  public List<String> getStoreCustomerIds(UUID storeUid) {
    if (storeUid == null) {
      return Collections.emptyList();
    }
    return fetchIds(salesRestClient, "/v1/sales/internal/segments/store-customers/" + storeUid);
  }

  @Override
  public List<String> getActiveUserIdsSinceDays(int days) {
    return fetchIds(salesRestClient, "/v1/sales/internal/segments/active-since?days=" + days);
  }

  @Override
  public UserLoyaltyContext getUserLoyaltyContext(UUID userPublicId) {
    if (userPublicId == null) {
      return UserLoyaltyContext.empty();
    }
    try {
      String token = jwtTokenService.generateServiceToken();
      UserLoyaltyContext ctx =
          loyaltyRestClient
              .get()
              .uri("/v1/loyalty/internal/segments/user-context/" + userPublicId)
              .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + token)
              .retrieve()
              .body(UserLoyaltyContext.class);
      return ctx != null ? ctx : UserLoyaltyContext.empty();
    } catch (RestClientException ex) {
      if (log.isDebugEnabled()) {
        log.debug("Failed to fetch loyalty context for user {}: {}", userPublicId, ex.getMessage());
      }
      return UserLoyaltyContext.empty();
    }
  }

  @Override
  public Map<UUID, UserLoyaltyContext> getUsersLoyaltyContext(List<UUID> userPublicIds) {
    if (userPublicIds == null || userPublicIds.isEmpty()) {
      return Collections.emptyMap();
    }
    try {
      String token = jwtTokenService.generateServiceToken();
      List<String> idStrings =
          userPublicIds.stream().filter(Objects::nonNull).map(UUID::toString).distinct().toList();
      Map<String, UserLoyaltyContext> raw =
          loyaltyRestClient
              .post()
              .uri("/v1/loyalty/internal/segments/users-context")
              .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + token)
              .body(idStrings)
              .retrieve()
              .body(new ParameterizedTypeReference<Map<String, UserLoyaltyContext>>() {});
      if (raw == null || raw.isEmpty()) {
        return Collections.emptyMap();
      }
      Map<UUID, UserLoyaltyContext> mapped = new HashMap<>();
      raw.forEach(
          (key, value) -> {
            if (value != null) {
              try {
                mapped.put(UUID.fromString(key), value);
              } catch (IllegalArgumentException ignored) {
                // Skip non-UUID keys
              }
            }
          });
      return mapped;
    } catch (RestClientException ex) {
      if (log.isWarnEnabled()) {
        log.warn("Failed to batch fetch loyalty context: {}", ex.getMessage());
      }
      return Collections.emptyMap();
    }
  }

  private List<String> fetchIds(RestClient client, String uri) {
    try {
      String token = jwtTokenService.generateServiceToken();
      List<String> ids =
          client
              .get()
              .uri(uri)
              .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + token)
              .retrieve()
              .body(new ParameterizedTypeReference<List<String>>() {});
      return ids != null ? ids : Collections.emptyList();
    } catch (RestClientException ex) {
      if (log.isWarnEnabled()) {
        log.warn("Failed to resolve segment from {}: {}", uri, ex.getMessage());
      }
      return Collections.emptyList();
    }
  }
}
