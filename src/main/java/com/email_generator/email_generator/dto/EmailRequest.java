package com.email_generator.email_generator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmailRequest {
    private String companyName;
    private String jobRole;
    private String skills;
    private String yourName;        // optional but makes email realistic
    private String tone;            // "professional" | "friendly" | "concise"
}
