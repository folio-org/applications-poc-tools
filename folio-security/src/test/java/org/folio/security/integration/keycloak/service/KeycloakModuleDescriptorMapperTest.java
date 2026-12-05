package org.folio.security.integration.keycloak.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.folio.test.TestUtils.parse;
import static org.folio.test.TestUtils.readString;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.folio.common.domain.model.InterfaceDescriptor;
import org.folio.common.domain.model.ModuleDescriptor;
import org.folio.common.domain.model.RoutingEntry;
import org.folio.test.types.UnitTest;
import org.junit.jupiter.api.Test;
import org.keycloak.representations.idm.authorization.ResourceRepresentation;
import org.keycloak.representations.idm.authorization.ScopeRepresentation;
import org.springframework.http.HttpMethod;

@UnitTest
class KeycloakModuleDescriptorMapperTest {

  private static final ModuleDescriptor MD = parse(readString("json/mappingDescriptor.json"), ModuleDescriptor.class);
  private static final ModuleDescriptor EMPTY_MD =
    parse(readString("json/emptyDescriptor.json"), ModuleDescriptor.class);

  private static final String FOO_RESOURCE = "/foo";
  private static final List<String> FOO_SCOPES = List.of("POST");
  private static final List<String> FOO_PERMS = List.of("POST#foo.item.post");

  private static final String FOO_BY_ID = "/foo/{id}";
  private static final List<String> FOO_BY_ID_SCOPES = List.of("GET", "PUT", "DELETE");
  private static final List<String> FOO_BY_ID_PERMS =
    List.of("GET#foo.item.get", "PUT#foo.item.put", "DELETE#foo.item.delete");

  private static final String FOO_PUBLIC_RESOURCE = "/foo/public";
  private static final List<String> FOO_PUBLIC_SCOPES = List.of("GET");
  private static final List<String> FOO_PUBLIC_PERMS = Collections.emptyList();

  private static final String TIMER_RESOURCE = "/foo/timer";
  private static final List<String> TIMER_PERMISSIONS = Collections.emptyList();
  private static final List<String> TIMER_SCOPES = List.of("POST");

  private static final String SYSTEM_RESOURCE = "/system";
  private static final List<String> SYSTEM_SCOPES = List.of("POST");
  private static final List<String> SYSTEM_PERMS = List.of("POST#system.item.post");

  private final KeycloakModuleDescriptorMapper mapper = new KeycloakModuleDescriptorMapper();

  @Test
  void map_positive() {
    var fooResource = resource(FOO_RESOURCE, FOO_PERMS, FOO_SCOPES);
    var fooByIdResource = resource(FOO_BY_ID, FOO_BY_ID_PERMS, FOO_BY_ID_SCOPES);
    var timerResource = resource(TIMER_RESOURCE, TIMER_PERMISSIONS, TIMER_SCOPES);
    var systemResource = resource(SYSTEM_RESOURCE, SYSTEM_PERMS, SYSTEM_SCOPES);

    var actual = mapper.map(MD, false);

    var resources = actual.getResourceServer().getResources();

    var fooPublicResource = resource(FOO_PUBLIC_RESOURCE, FOO_PUBLIC_PERMS, FOO_PUBLIC_SCOPES);

    assertThat(resources).usingRecursiveFieldByFieldElementComparatorIgnoringFields("id")
      .containsExactlyInAnyOrder(fooResource, fooByIdResource, timerResource, systemResource, fooPublicResource);
  }

  @Test
  void map_positive_excludingSystemInterfaces() {
    var fooResource = resource(FOO_RESOURCE, FOO_PERMS, FOO_SCOPES);
    var fooByIdResource = resource(FOO_BY_ID, FOO_BY_ID_PERMS, FOO_BY_ID_SCOPES);
    var timerResource = resource(TIMER_RESOURCE, TIMER_PERMISSIONS, TIMER_SCOPES);

    var actual = mapper.map(MD, true);

    var resources = actual.getResourceServer().getResources();

    var fooPublicResource = resource(FOO_PUBLIC_RESOURCE, FOO_PUBLIC_PERMS, FOO_PUBLIC_SCOPES);

    assertThat(resources).usingRecursiveFieldByFieldElementComparatorIgnoringFields("id")
      .containsExactlyInAnyOrder(fooResource, fooByIdResource, timerResource, fooPublicResource);
  }

  @Test
  void map_wildcardPermissionsRequired_resourceCreatedWithNoPermissionAttributes() {
    var actual = mapper.map(MD, false);

    var resources = actual.getResourceServer().getResources();
    var publicResource = resources.stream()
      .filter(r -> FOO_PUBLIC_RESOURCE.equals(r.getName()))
      .findFirst();

    assertThat(publicResource).isPresent();
    assertThat(publicResource.get().getAttributes().get("folio_permissions")).isEmpty();
    assertThat(actual.getScopePermissions()).noneMatch(
      p -> p.getResources() != null && p.getResources().contains(FOO_PUBLIC_RESOURCE));
  }

  @Test
  void map_positive_emptyModuleDescriptor() {
    var actual = mapper.map(EMPTY_MD, false);

    var resources = actual.getResourceServer().getResources();
    assertThat(resources).isEmpty();
  }

  @Test
  void map_positive_resourceServerScopesMirrorAllHttpMethods() {
    var actual = mapper.map(EMPTY_MD, false);

    var scopeNames = actual.getResourceServer().getScopes().stream().map(ScopeRepresentation::getName).toList();
    var httpMethodNames = Arrays.stream(HttpMethod.values()).map(HttpMethod::name).toList();
    assertThat(scopeNames).containsExactlyElementsOf(httpMethodNames);
  }

  @Test
  void map_positive_explicitQueryMethodAssociatedWithResourceScope() {
    var descriptor = new ModuleDescriptor().id("mod-foo-1.0.0").provides(List.of(
      new InterfaceDescriptor().id("foo").version("1.0").handlers(List.of(
        new RoutingEntry().methods(List.of("QUERY")).path("/entities/query")))));

    var actual = mapper.map(descriptor, false);

    var resource = actual.getResourceServer().getResources().stream()
      .filter(r -> "/entities/query".equals(r.getName()))
      .findFirst()
      .orElseThrow();
    assertThat(resource.getScopes()).extracting(ScopeRepresentation::getName).containsExactly("QUERY");
  }

  private static ResourceRepresentation resource(String name, List<String> folioPermissions, List<String> scopes) {
    var resource = new ResourceRepresentation();
    scopes.stream().map(ScopeRepresentation::new).forEach(resource::addScope);
    resource.setName(name);
    resource.setAttributes(Map.of("folio_permissions", folioPermissions));
    return resource;
  }
}
