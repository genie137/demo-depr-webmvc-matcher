package dev.spring.demo.securitymodule;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import javax.crypto.spec.SecretKeySpec;
import java.util.Arrays;


@AutoConfiguration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, proxyTargetClass = true)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(value = "dmvcrm.old", havingValue = "true", matchIfMissing = false)
public class DemoSecurityModuleAutoConfigureOld {

    @Bean
    public NimbusJwtDecoder jwtDecoder() {
        byte[] key = "TESTTESTTEST".getBytes();
        byte[] paddedKey = key.length < 128 ? Arrays.copyOf(key, 128) : key;
        SecretKeySpec hmacSHA512 = new SecretKeySpec(paddedKey, "HmacSHA512");
        return NimbusJwtDecoder.withSecretKey(hmacSHA512).build();
    }

    @Bean
    @Order(10)
    @ConditionalOnMissingBean
    public SecurityFilterChain defaultModuleSecurityFilterChain(HttpSecurity http, HandlerMappingIntrospector introspector) throws Exception {
        HttpSecurity httpSecurity = http
                .securityMatcher("/**")
                .requestCache(RequestCacheConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(sessionManagement -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(httpSecurityOAuth2ResourceServerConfigurer -> httpSecurityOAuth2ResourceServerConfigurer.jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(JwtAuthenticationToken::new)))
                .authorizeHttpRequests(customizer -> {
                    MvcRequestMatcher.Builder mvcBuilder = new MvcRequestMatcher.Builder(introspector);
                    customizer.requestMatchers(mvcBuilder.pattern(HttpMethod.GET, "/actuator/health/**")).permitAll();
                    customizer.requestMatchers(mvcBuilder.pattern(HttpMethod.GET, "/error")).permitAll();
                    customizer.anyRequest().authenticated();
                });


        return httpSecurity.build();
    }
}
