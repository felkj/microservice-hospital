package com.gft.ms_exames_consultas.config;

import jakarta.annotation.PostConstruct;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class KeycloakDataInitializer {

    private final String serverUrl = "http://keycloak:8080"; // ajuste se necessário
    private final String masterRealm = "master";
    private final String adminUser = "admin";
    private final String adminPassword = "admin";

    private final String newRealmName = "main";

    @PostConstruct
    public void init() {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(masterRealm)
                .username(adminUser)
                .password(adminPassword)
                .clientId("admin-cli")
                .grantType(OAuth2Constants.PASSWORD)
                .build();

        boolean realmExists = keycloak.realms().findAll().stream()
                .anyMatch(r -> r.getRealm().equals(newRealmName));

        if (!realmExists) {
            RealmRepresentation realm = new RealmRepresentation();
            realm.setRealm(newRealmName);
            realm.setEnabled(true);
            keycloak.realms().create(realm);

            RealmResource realmResource = keycloak.realm(newRealmName);
            createRole(realmResource, "USER");
            createRole(realmResource, "ADMIN");
            createRole(realmResource, "MEDICO");

            ClientRepresentation client = new ClientRepresentation();
            client.setClientId("client_app");
            client.setPublicClient(true);
            client.setDirectAccessGrantsEnabled(true);
            realmResource.clients().create(client);

            createUser(realmResource, "user", "user", "USER");
            createUser(realmResource, "admin", "admin", "ADMIN");
            createUser(realmResource, "medico", "medico", "MEDICO");

            System.out.println("Realm, cliente e usuários padrão criados!");
        }
    }

    private void createRole(RealmResource realmResource, String roleName) {
        RoleRepresentation role = new RoleRepresentation();
        role.setName(roleName);
        role.setDescription("Role " + roleName);
        realmResource.roles().create(role);
    }

    private void createUser(RealmResource realmResource, String username, String password, String roleName) {
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEnabled(true);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        user.setCredentials(Arrays.asList(credential));

        realmResource.users().create(user);

        UserRepresentation createdUser = realmResource.users().search(username).get(0);
        RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
        realmResource.users().get(createdUser.getId()).roles().realmLevel().add(Arrays.asList(role));
    }
}
