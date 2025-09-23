package ru.em.bcms.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/docs")
public class OpenApiController {

    @GetMapping(value = "/openapi.yaml", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Resource> getOpenApiSpec() {
        Resource resource = new ClassPathResource("docs/openapi.yaml");
        return ResponseEntity.ok(resource);
    }
}

