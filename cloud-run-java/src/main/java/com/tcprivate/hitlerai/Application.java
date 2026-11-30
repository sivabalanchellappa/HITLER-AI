package com.tcprivate.hitlerai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
@RestController
public class Application {
  private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
  public static void main(String[] args) { SpringApplication.run(Application.class, args); }
  @GetMapping("/api/health") public Map<String,Object> health() { return Map.of("ok", true, "service", "hitler-ai-java-api"); }
  @PostMapping("/api/chat") public Map<String,String> chat(@RequestBody Map<String,Object> body) throws Exception {
    String prompt = String.valueOf(body.getOrDefault("prompt", "")).trim();
    if (prompt.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A prompt is required.");
    String key = System.getenv("GEMINI_API_KEY");
    if (key == null || key.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Gemini is not configured.");
    String model = System.getenv().getOrDefault("GEMINI_MODEL", "gemini-2.5-flash");
    String agent = String.valueOf(body.getOrDefault("agent", "Head"));
    String system = "You are " + agent + ", a helpful specialist AI assistant. Be accurate, transparent about uncertainty, and actionable.";
    String json = "{\"systemInstruction\":{\"parts\":[{\"text\":" + quote(system) + "}]},\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":" + quote(prompt) + "}]}]}";
    HttpRequest req = HttpRequest.newBuilder(URI.create("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + key))
      .timeout(Duration.ofSeconds(60)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
    HttpResponse<String> response = client.send(req, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() >= 400) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini request failed (" + response.statusCode() + ").");
    JsonNode root = new ObjectMapper().readTree(response.body());
    String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
    return Map.of("answer", text);
  }
  private static String quote(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""; }
}
