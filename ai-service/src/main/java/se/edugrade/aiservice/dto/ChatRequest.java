package se.edugrade.aiservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ChatRequest {
    @NotBlank
    @Size(max = 4000, message = "Meddelandet får vara högst 4000 tecken")
    private String message;
    private List<Map<String, String>> history;
    @Size(max = 12000, message = "Kontexten får vara högst 12000 tecken")
    private String context;
}
