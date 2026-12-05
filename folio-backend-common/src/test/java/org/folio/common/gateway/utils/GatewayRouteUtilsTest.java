package org.folio.common.gateway.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.folio.common.domain.model.RoutingEntry;
import org.folio.test.types.UnitTest;
import org.junit.jupiter.api.Test;

@UnitTest
class GatewayRouteUtilsTest {

  @Test
  void getMethods_positive_wildcardExpandsToAllHttpMethods() {
    var methods = GatewayRouteUtils.getMethods(new RoutingEntry().methods(List.of("*")));

    assertThat(methods).containsExactly("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "TRACE", "QUERY");
  }

  @Test
  void getMethods_positive_explicitQueryMethodPreserved() {
    var methods = GatewayRouteUtils.getMethods(new RoutingEntry().methods(List.of("QUERY")));

    assertThat(methods).containsExactly("QUERY");
  }
}
