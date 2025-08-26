package dev.spring.demo.dmvcrm;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "dmvcrm.new=true")
class NewServletPathsApplicationTestsWithMvcRequestMatcher {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private List<ServletRegistrationBean<?>> servletRegistrationBeans;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Test
    void contextLoads() {
        assertThat(securityFilterChain).isNotNull();
    }

    @DisplayName("Validate the existence of multiple ServletRegistrations.")
    @Test
    void multipleServletRegistrations() {
        assertThat(servletRegistrationBeans).hasSizeGreaterThan(1);
    }

    @DisplayName("Validate no ServletRegistration on the root.")
    @Test
    void servletPathsNotRoot() {
         servletRegistrationBeans.forEach(servletRegistrationBean -> {
            assertThat(servletRegistrationBean.getUrlMappings()).hasSize(1);
            assertThat(servletRegistrationBean.getUrlMappings().iterator().next()).isNotEqualTo("/");
        });
    }

    /**
     * Fails because:
     *  This method cannot decide whether these patterns are Spring MVC patterns or not. This is because there is more than one mappable servlet in your servlet context:
     */
    @DisplayName("Secured endpoint from the security-module is indeed secured, behind the configured servlet-path.")
    @Test
    void servletPathTest() {
        ResponseEntity<String> response = testRestTemplate.getForEntity("http://localhost:%d/service/test".formatted(port), String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(401);
    }

    /**
     * Fails because:
     *  This method cannot decide whether these patterns are Spring MVC patterns or not. This is because there is more than one mappable servlet in your servlet context:
     */
    @DisplayName("Open endpoint from the security-module is indeed open, behind the configured servlet-path.")
    @Test
    void servletPathActuatorHealthTest() {
        ResponseEntity<String> response = testRestTemplate.getForEntity("http://localhost:%d/service/actuator/health".formatted(port), String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }
}
