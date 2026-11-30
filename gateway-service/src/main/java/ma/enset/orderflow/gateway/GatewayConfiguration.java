package ma.enset.orderflow.gateway;

import java.util.*;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.*;

@Configuration
public class GatewayConfiguration {
  @Bean
  RouteLocator routes(RouteLocatorBuilder b) {
    return b.routes()
        .route(
            "customer-command",
            r -> r.path("/api/commands/customers/**").uri("lb://customer-command-service"))
        .route(
            "customer-query",
            r -> r.path("/api/queries/customers/**").uri("lb://customer-query-service"))
        .route(
            "inventory-command",
            r ->
                r.path("/api/commands/products/**", "/api/commands/categories/**")
                    .uri("lb://inventory-command-service"))
        .route(
            "inventory-query",
            r ->
                r.path("/api/queries/products/**", "/api/queries/categories/**")
                    .uri("lb://inventory-query-service"))
        .route(
            "order-command",
            r -> r.path("/api/commands/orders/**").uri("lb://order-command-service"))
        .route("order-query", r -> r.path("/api/queries/orders/**").uri("lb://order-query-service"))
        .route("analytics", r -> r.path("/api/analytics/**").uri("lb://analytics-service"))
        .build();
  }

  @Bean
  SecurityWebFilterChain security(ServerHttpSecurity http) {
    JwtAuthenticationConverter c = new JwtAuthenticationConverter();
    c.setJwtGrantedAuthoritiesConverter(
        jwt -> {
          Map<String, Object> realm = jwt.getClaimAsMap("realm_access");
          if (realm == null || !(realm.get("roles") instanceof List<?> roles)) return List.of();
          return roles.stream()
              .<org.springframework.security.core.GrantedAuthority>map(
                  r -> new SimpleGrantedAuthority("ROLE_" + r))
              .toList();
        });
    return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
        .cors(x -> {})
        .authorizeExchange(
            a ->
                a.pathMatchers("/actuator/health/**")
                    .permitAll()
                    .pathMatchers(org.springframework.http.HttpMethod.GET, "/api/**")
                    .hasAnyRole("USER", "ADMIN")
                    .anyExchange()
                    .hasRole("ADMIN"))
        .oauth2ResourceServer(
            o ->
                o.jwt(
                    j ->
                        j.jwtAuthenticationConverter(
                            new ReactiveJwtAuthenticationConverterAdapter(c))))
        .build();
  }

  @Bean
  CorsConfigurationSource cors() {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "OPTIONS"));
    c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
    s.registerCorsConfiguration("/**", c);
    return s;
  }
}
