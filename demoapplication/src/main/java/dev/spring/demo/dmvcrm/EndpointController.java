package dev.spring.demo.dmvcrm;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EndpointController {

    @GetMapping(value = "/actuator/health", produces = "application/json")
    public ResponseEntity<String> getActuatorHealth() {
        return new ResponseEntity<>("OK", HttpStatus.OK);
    }

    @GetMapping(value = "/test", produces = "application/json")
    public ResponseEntity<String> getTest() {
        return new ResponseEntity<>("TEST", HttpStatus.OK);
    }
}
