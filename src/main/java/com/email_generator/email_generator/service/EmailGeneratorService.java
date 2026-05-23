package com.email_generator.email_generator.service;

import com.email_generator.email_generator.dto.EmailRequest;
import com.email_generator.email_generator.dto.EmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailGeneratorService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    private final WebClient webClient = WebClient.builder().build();
//    webclient is Spring’s modern, reactive HTTP client used to
//    make the actual network requests to Groq's servers

    public EmailResponse generateEmail(EmailRequest req) {
        String prompt = buildPrompt(req);

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "You are an expert career coach who writes compelling cold outreach emails. " +
                                        "Always respond in this exact format:\n" +
                                        "SUBJECT: <subject line>\n" +
                                        "BODY:\n<email body>"),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7
//                this method is packing up a packet of data (a JSON payload) to
//                send to the AI. It tells the AI exactly what to do and how to behave.
        );

        Map response = webClient.post().uri(apiUrl)  //here we open up a connection to the Groq API web address.
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve().bodyToMono(Map.class)//Tells the server to process the request and turn the AI's raw JSON response back into a readable Java Map
                .block();//Pauses java program and forces it to wait right here until the AI finishes writing and sends the reply back.

        String content = (String) ((Map)((Map) //Converts that raw data firmly into a Java String variable named content.
                ((List) response.get("choices"))//Groq can technically generate multiple email options at once. This grabs that list of choices.
                        .get(0))//It grabs the very first choice (the best one).
                        .get("message"))//Inside that choice, it looks at the message packet.
                        .get("content");//Inside the message packet, it extracts the actual text string written by the AI.

        return parseResponse(content);//Passes that raw text to your parseResponse method, which splits it neatly into a separate Subject Line
                                    // and Email Body application to use.
    }

    private String buildPrompt(EmailRequest req) {
        return String.format("""
            Write a cold outreach email for a job application with these details:
            - Target Company: %s
            - Job Role: %s
            - My Skills: %s
            - My Name: %s
            - Tone: %s
            
            The email should:
            1. Have a strong subject line
            2. Open with something specific about the company (not generic)
            3. Highlight 2-3 most relevant skills with brief context
            4. End with a clear, low-pressure call to action
            5. Be under 200 words
            """,
                req.getCompanyName(), req.getJobRole(),
                req.getSkills(), req.getYourName(), req.getTone()
        );
    }

    private EmailResponse parseResponse(String content) {
        String subject = "", body = "";
        if (content.contains("SUBJECT:") && content.contains("BODY:")) {
            subject = content.substring(content.indexOf("SUBJECT:") + 8,//do thsi to not include SUBJECT:
                    content.indexOf("BODY:")).trim();
            body = content.substring(content.indexOf("BODY:") + 5).trim();
        } else {
            body = content; // fallback
        }
        return new EmailResponse(subject, body);
    }
}
