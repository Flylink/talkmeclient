package com.example.client.api;

import com.example.client.util.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {
    private final String base;
    private String token;
    private final HttpClient http = HttpClient.newHttpClient();

    public ApiClient(String base) {this.base = base;}
    public void setToken(String t){this.token = t;}
    public String getToken(){return token;}

    public record AuthReq(String username, String password) {}
    public record AuthRes(String token, Long userId, String username) {}

    public AuthRes register(String u, String p) throws Exception {
        return auth("/api/auth/register", u, p);
    }
    public AuthRes login(String u, String p) throws Exception {
        return auth("/api/auth/login", u, p);
    }
    private AuthRes auth(String path, String u, String p) throws Exception {
        var body = Json.M.writeValueAsString(new AuthReq(u,p));
        var req = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        var res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode()!=200) throw new RuntimeException("HTTP "+res.statusCode()+": "+res.body());
        var obj = Json.M.readValue(res.body(), AuthRes.class);
        this.token = obj.token();
        return obj;
    }
}
