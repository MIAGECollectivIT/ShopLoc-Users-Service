package fr.miage.collectivit.usersservice.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.collectivit.usersservice.entity.Admin;
import fr.miage.collectivit.usersservice.entity.Client;
import fr.miage.collectivit.usersservice.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.LocalDate;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtTokenServiceTest {

  private JwtTokenService jwtTokenService;

  @BeforeEach
  void setUp() throws Exception {
    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
    kpg.initialize(2048);
    KeyPair keyPair = kpg.generateKeyPair();
    String privateKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
    String publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());

    jwtTokenService = new JwtTokenService();
    ReflectionTestUtils.setField(jwtTokenService, "privateKeyString", privateKeyBase64);
    ReflectionTestUtils.setField(jwtTokenService, "publicKeyString", publicKeyBase64);
    ReflectionTestUtils.setField(jwtTokenService, "issuer", "shoploc-auth-service");
    ReflectionTestUtils.setField(jwtTokenService, "expirationMs", 7200000L);
    jwtTokenService.init();
  }

  @Test
  @DisplayName("Generates valid token with claims userId, role, email, and clientCode for Client")
  void shouldGenerateAndValidateTokenSuccessfully() {
    UUID publicId = UUID.randomUUID();
    Client user =
        Client.builder()
            .publicId(publicId)
            .email("alice@shoploc.fr")
            .clientCode("CL12345")
            .firstName("Alice")
            .lastName("Citoyenne")
            .birthDate(LocalDate.of(1985, 4, 12))
            .build();

    String token = jwtTokenService.generateToken(user);
    assertThat(token).isNotBlank();

    Claims claims = jwtTokenService.validateAndExtractClaims(token);
    assertThat(claims.getSubject()).isEqualTo(publicId.toString());
    assertThat(claims.get("userId", String.class)).isEqualTo(publicId.toString());
    assertThat(claims.get("dbId")).isNull();
    assertThat(claims.get("email", String.class)).isEqualTo("alice@shoploc.fr");
    assertThat(claims.get("role", String.class)).isEqualTo("CLIENT");
    assertThat(claims.get("clientCode", String.class)).isEqualTo("CL12345");
  }

  @Test
  @DisplayName("Generates token for Admin without clientCode claim")
  void shouldGenerateTokenForAdminWithoutClientCode() {
    UUID publicId = UUID.randomUUID();
    Admin admin =
        Admin.builder()
            .publicId(publicId)
            .email("admin@shoploc.fr")
            .firstName("Marius")
            .lastName("Vasseur")
            .birthDate(LocalDate.of(1982, 5, 14))
            .build();

    String token = jwtTokenService.generateToken(admin);
    Claims claims = jwtTokenService.validateAndExtractClaims(token);

    assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    assertThat(claims.get("clientCode", String.class)).isNull();
  }

  @Test
  @DisplayName("Rejects malformed or forged token with UnauthorizedException")
  void shouldRejectMalformedToken() {
    assertThatThrownBy(() -> jwtTokenService.validateAndExtractClaims("not.a.valid.jwt.token"))
        .isInstanceOf(UnauthorizedException.class);
  }

  @Test
  @DisplayName("Rejects token with unexpected issuer")
  void shouldRejectTokenWithInvalidIssuer() throws Exception {
    java.security.PrivateKey privateKey =
        (java.security.PrivateKey) ReflectionTestUtils.getField(jwtTokenService, "rsaPrivateKey");
    String wrongIssuerToken =
        Jwts.builder()
            .subject(UUID.randomUUID().toString())
            .issuer("rogue-issuer")
            .claim("userId", UUID.randomUUID().toString())
            .claim("role", "ADMIN")
            .signWith(privateKey, Jwts.SIG.RS256)
            .compact();

    assertThatThrownBy(() -> jwtTokenService.validateAndExtractClaims(wrongIssuerToken))
        .isInstanceOf(UnauthorizedException.class)
        .hasMessage("Invalid or expired authentication token.");
  }
}
