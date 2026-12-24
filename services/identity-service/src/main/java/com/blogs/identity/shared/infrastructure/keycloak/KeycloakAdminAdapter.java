package com.blogs.identity.shared.infrastructure.keycloak;

import com.blogs.identity.shared.application.command.TokenResponse;
import com.blogs.identity.shared.application.port.IdentityProviderPort;
import com.blogs.identity.shared.domain.exception.InvalidCredentialsException;
import com.blogs.identity.shared.domain.exception.UserAlreadyExistsException;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class KeycloakAdminAdapter implements IdentityProviderPort {

    private static final String CB_NAME = "keycloak-admin";

    private final Keycloak keycloak;
    private final KeycloakAdminProperties properties;
    private final RestClient restClient = RestClient.create();

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public UUID createUser(Email email, String displayName, String rawPassword, Role role) {
        RealmResource realm = realm();

        UserRepresentation user = new UserRepresentation();
        user.setUsername(email.value());
        user.setEmail(email.value());
        user.setFirstName(displayName);
        user.setLastName("-");
        user.setEnabled(true);
        user.setEmailVerified(false);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setTemporary(false);
        credential.setValue(rawPassword);
        user.setCredentials(List.of(credential));

        try (Response response = realm.users().create(user)) {
            if (response.getStatus() == Response.Status.CONFLICT.getStatusCode()) {
                throw new UserAlreadyExistsException(email.value());
            }
            if (response.getStatus() != Response.Status.CREATED.getStatusCode()) {
                throw new IllegalStateException("Keycloak failed to create user, status=" + response.getStatus());
            }
            String userId = CreatedResponseUtil.getCreatedId(response);
            RoleRepresentation roleRep = realm.roles().get(role.toKeycloakRole()).toRepresentation();
            realm.users().get(userId).roles().realmLevel().add(List.of(roleRep));
            return UUID.fromString(userId);
        }
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public TokenResponse login(Email email, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("username", email.value());
        form.add("password", password);
        return requestToken(form);
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public TokenResponse refreshToken(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("refresh_token", refreshToken);
        return requestToken(form);
    }

    @Override
    public String buildOAuthAuthorizeUrl(String provider, String redirectUri) {
        String authEndpoint = properties.getServerUrl() + "/realms/" + properties.getRealm()
                + "/protocol/openid-connect/auth";
        return UriComponentsBuilder.fromUriString(authEndpoint)
                .queryParam("client_id", "blogs-web")
                .queryParam("response_type", "code")
                .queryParam("scope", "openid email profile")
                .queryParam("redirect_uri", redirectUri)
                .queryParam("kc_idp_hint", provider)
                .build()
                .encode()
                .toUriString();
    }

    @SuppressWarnings("unchecked")
    private TokenResponse requestToken(MultiValueMap<String, String> form) {
        String tokenUrl = properties.getServerUrl() + "/realms/" + properties.getRealm()
                + "/protocol/openid-connect/token";
        try {
            Map<String, Object> body = restClient.post()
                    .uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);
            if (body == null || !body.containsKey("access_token")) {
                throw new InvalidCredentialsException();
            }
            return new TokenResponse(
                    (String) body.get("access_token"),
                    (String) body.get("refresh_token"),
                    ((Number) body.getOrDefault("expires_in", 0)).longValue(),
                    ((Number) body.getOrDefault("refresh_expires_in", 0)).longValue(),
                    (String) body.getOrDefault("token_type", "Bearer")
            );
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.BadRequest ex) {
            throw new InvalidCredentialsException();
        }
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public boolean existsByEmail(Email email) {
        return !realm().users().searchByEmail(email.value(), true).isEmpty();
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public void sendVerifyEmail(UUID userId) {
        realm().users().get(userId.toString()).sendVerifyEmail();
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public void revokeSessions(UUID userId, boolean allDevices) {
        if (allDevices) {
            realm().users().get(userId.toString()).logout();
        }
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public void changePassword(UUID userId, String newPassword) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setTemporary(false);
        credential.setValue(newPassword);
        realm().users().get(userId.toString()).resetPassword(credential);
    }

    @Override
    @CircuitBreaker(name = CB_NAME)
    @Retry(name = CB_NAME)
    public void setUserEnabled(UUID userId, boolean enabled) {
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(enabled);
        realm().users().get(userId.toString()).update(user);
    }

    private RealmResource realm() {
        return keycloak.realm(properties.getRealm());
    }
}
