package com.blogs.identity.shared.infrastructure.keycloak;

import com.blogs.identity.shared.domain.exception.UserAlreadyExistsException;
import com.blogs.identity.shared.domain.model.Email;
import com.blogs.identity.shared.domain.model.Role;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KeycloakAdminAdapterTest {

    @Mock private Keycloak keycloak;
    @Mock private RealmResource realmResource;
    @Mock private UsersResource usersResource;
    @Mock private UserResource userResource;
    @Mock private RolesResource rolesResource;
    @Mock private RoleResource roleResource;
    @Mock private RoleMappingResource roleMappingResource;
    @Mock private RoleScopeResource roleScopeResource;
    @Mock private Response response;

    private KeycloakAdminAdapter adapter;

    @BeforeEach
    void setUp() {
        KeycloakAdminProperties props = new KeycloakAdminProperties();
        props.setServerUrl("http://localhost:8080");
        props.setRealm("blogs-system");
        adapter = new KeycloakAdminAdapter(keycloak, props);
    }

    @Test
    void buildsOAuthAuthorizeUrl() {
        String url = adapter.buildOAuthAuthorizeUrl("google", "http://localhost:3000/cb");
        assertThat(url)
                .startsWith("http://localhost:8080/realms/blogs-system/protocol/openid-connect/auth")
                .contains("client_id=blogs-web")
                .contains("kc_idp_hint=google");
    }

    private void stubRealm() {
        when(keycloak.realm("blogs-system")).thenReturn(realmResource);
        when(realmResource.users()).thenReturn(usersResource);
    }

    @Test
    void createsUserAndAssignsRole() {
        stubRealm();
        UUID expectedId = UUID.randomUUID();
        RoleRepresentation roleRep = new RoleRepresentation("member", "desc", false);

        when(usersResource.create(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(201);
        when(response.getStatusInfo()).thenReturn(Response.Status.CREATED);
        when(response.getLocation()).thenReturn(URI.create("http://localhost:8080/admin/realms/blogs-system/users/" + expectedId));
        when(realmResource.roles()).thenReturn(rolesResource);
        when(rolesResource.get("member")).thenReturn(roleResource);
        when(roleResource.toRepresentation()).thenReturn(roleRep);
        when(usersResource.get(expectedId.toString())).thenReturn(userResource);
        when(userResource.roles()).thenReturn(roleMappingResource);
        when(roleMappingResource.realmLevel()).thenReturn(roleScopeResource);

        UUID id = adapter.createUser(new Email("a@b.com"), "Alice", "Pass1234", Role.MEMBER);

        assertThat(id).isEqualTo(expectedId);
        verify(roleScopeResource).add(List.of(roleRep));
    }

    @Test
    void throwsOnConflict() {
        stubRealm();
        when(usersResource.create(any())).thenReturn(response);
        when(response.getStatus()).thenReturn(409);

        assertThatThrownBy(() -> adapter.createUser(new Email("a@b.com"), "Alice", "Pass1234", Role.MEMBER))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void handlesExistsVerifyLogoutAndChangePassword() {
        stubRealm();
        UUID id = UUID.randomUUID();
        when(usersResource.searchByEmail("a@b.com", true)).thenReturn(List.of(new UserRepresentation()));
        when(usersResource.get(id.toString())).thenReturn(userResource);

        assertThat(adapter.existsByEmail(new Email("a@b.com"))).isTrue();
        adapter.sendVerifyEmail(id);
        adapter.revokeSessions(id, true);
        adapter.changePassword(id, "NewPass123");

        verify(userResource).sendVerifyEmail();
        verify(userResource).logout();
        verify(userResource).resetPassword(any());
    }
}
