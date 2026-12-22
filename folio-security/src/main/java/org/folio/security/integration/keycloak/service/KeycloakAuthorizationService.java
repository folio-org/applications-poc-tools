package org.folio.security.integration.keycloak.service;

import static java.util.Optional.ofNullable;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.folio.common.utils.OkapiHeaders.TENANT;
import static org.folio.security.integration.keycloak.service.KeycloakTokenValidator.resolveTenant;
import static org.keycloak.OAuth2Constants.UMA_GRANT_TYPE;

import io.smallrye.jwt.auth.principal.ParseException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.folio.common.domain.model.RoutingEntry;
import org.folio.jwt.openid.JsonWebTokenParser;
import org.folio.security.domain.model.AuthUserPrincipal;
import org.folio.security.exception.ForbiddenException;
import org.folio.security.exception.NotAuthorizedException;
import org.folio.security.exception.RoutingEntryMatchingException;
import org.folio.security.integration.keycloak.client.KeycloakAuthClient;
import org.folio.security.integration.keycloak.configuration.properties.KeycloakProperties;
import org.folio.security.service.AbstractAuthorizationService;
import org.folio.security.service.RoutingEntryMatcher;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Log4j2
@RequiredArgsConstructor
public class KeycloakAuthorizationService extends AbstractAuthorizationService {

  private static final Set<String> INVALID_TOKEN_ERRORS = Set.of("invalid_grant", "invalid_token");

  private final KeycloakProperties properties;
  private final KeycloakAuthClient keycloakClient;
  private final RoutingEntryMatcher routingEntryMatcher;
  private final JsonWebTokenParser jsonWebTokenParser;
  private final ObjectMapper objectMapper;

  @Override
  public Authentication authorize(HttpServletRequest request, String token) {
    var path = getRequestPath(request);
    var method = request.getMethod();
    var routingEntry = routingEntryMatcher.lookup(method, path)
      .orElseThrow(() -> new RoutingEntryMatchingException("Unable to resolve routing entry for path: " + path));

    JsonWebToken accessToken;
    try {
      accessToken = jsonWebTokenParser.parse(token);
    } catch (ParseException e) {
      throw new NotAuthorizedException("Not authorized");
    }
    var perms = routingEntry.getPermissionsRequired();
    return isEmpty(perms) || isWildcardPermissionsRequired(perms)
      ? checkTenantMatching(accessToken, request)
      : evaluatePermissions(routingEntry, method, accessToken, token);
  }

  private Authentication checkTenantMatching(JsonWebToken accessToken, HttpServletRequest request) {
    var headerTenant = request.getHeader(TENANT);
    var resolvedTenant = resolveTenant(accessToken.getIssuer());
    if (!Objects.equals(resolvedTenant, headerTenant)) {
      log.debug("Resolved tenant is not the same as x-okapi-tenant: resolvedTenant = {}, x-okapi-tenant = {}",
        resolvedTenant, headerTenant);
    }

    return createAuthentication(accessToken);
  }

  private Authentication evaluatePermissions(RoutingEntry re, String method, JsonWebToken jwt, String jwtStr) {
    log.info("Evaluating user permissions to {}", re);
    var body = prepareRequestBody(re, method);
    try {
      keycloakClient.evaluatePermissions(body, "Bearer " + jwtStr);
      return createAuthentication(jwt);
    } catch (HttpClientErrorException.Forbidden e) {
      throw new ForbiddenException("Access forbidden", e);
    } catch (HttpClientErrorException.Unauthorized e) {
      throw new NotAuthorizedException("Not authorized", e);
    } catch (HttpClientErrorException.BadRequest e) {
      if (isInvalidTokenResponse(e)) {
        throw new NotAuthorizedException("Not authorized", e);
      }
      throw e;
    }
  }

  /**
   * Checks if Keycloak rejected the bearer token itself. Since Keycloak 26.6.2 such a rejection is returned as
   * {@code 400 invalid_grant} instead of {@code 401}.
   */
  private boolean isInvalidTokenResponse(HttpClientErrorException.BadRequest exception) {
    var body = exception.getResponseBodyAsString();
    if (body.isBlank()) {
      return false;
    }

    try {
      var error = objectMapper.readTree(body).path("error").asString("");
      return INVALID_TOKEN_ERRORS.contains(error);
    } catch (JacksonException e) {
      log.debug("Failed to parse Keycloak authorization error response", e);
      return false;
    }
  }

  private MultiValueMap<String, String> prepareRequestBody(RoutingEntry routingEntry, String scope) {
    var resource = StringUtils.getIfEmpty(routingEntry.getPath(), routingEntry::getPathPattern);
    MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    body.add("grant_type", UMA_GRANT_TYPE);
    body.add("audience", properties.getClient().getClientId());
    body.add("permission", resource + "#" + scope);
    return body;
  }

  private static PreAuthenticatedAuthenticationToken createAuthentication(JsonWebToken accessToken) {
    var authUserPrincipal = new AuthUserPrincipal()
      .userId(getFolioUserId(accessToken))
      .authUserId(accessToken.getSubject())
      .tenant(resolveTenant(accessToken.getIssuer()));

    return new PreAuthenticatedAuthenticationToken(authUserPrincipal, null, Collections.emptyList());
  }

  private static boolean isWildcardPermissionsRequired(List<String> permissions) {
    return permissions.size() == 1 && "*".equals(permissions.get(0));
  }

  private static UUID getFolioUserId(JsonWebToken accessToken) {
    return ofNullable(accessToken)
      .map(token -> token.getClaim("user_id"))
      .filter(String.class::isInstance)
      .map(String.class::cast)
      .map(UUID::fromString)
      .orElse(null);
  }
}
