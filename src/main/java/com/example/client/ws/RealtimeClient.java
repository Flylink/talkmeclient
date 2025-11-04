package com.example.client.ws;

import com.example.client.util.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

public class RealtimeClient implements WebSocket.Listener {
    private WebSocket ws;
    private Consumer<String> onMessage;

    public CompletableFuture<Void> connect(String wsBase, String token, Consumer<String> onMessage) {
        this.onMessage = onMessage;
        String url = wsBase + "/ws/chat?token=" + token;
        HttpClient client = HttpClient.newHttpClient();
        return client.newWebSocketBuilder()
                .buildAsync(URI.create(url), this)
                .thenAccept(w -> this.ws = w);
    }

    public void send(long toUserId, String content) {
        try {
            var node = Json.M.createObjectNode();
            node.put("type", "send");
            node.put("toUserId", toUserId);
            node.put("content", content);
            ws.sendText(node.toString(), true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override public void onOpen(WebSocket webSocket) { WebSocket.Listener.super.onOpen(webSocket); }
    @Override public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        if (onMessage != null) onMessage.accept(data.toString());
        return WebSocket.Listener.super.onText(webSocket, data, last);
    }
}
