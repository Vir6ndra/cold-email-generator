package com.email_generator.email_generator.controller;

import com.email_generator.email_generator.dto.EmailRequest;
import com.email_generator.email_generator.dto.EmailResponse;
import com.email_generator.email_generator.service.EmailGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class EmailController {

    private final EmailGeneratorService service;

    @PostMapping("/generate")
    public ResponseEntity<EmailResponse> generate(@RequestBody EmailRequest request) {
        return ResponseEntity.ok(service.generateEmail(request));
    }
}
