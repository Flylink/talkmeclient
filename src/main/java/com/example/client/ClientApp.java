package com.example.client;

import com.example.client.api.ApiClient;
import com.example.client.ws.RealtimeClient;
import com.example.client.util.Json;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ClientApp extends Application {
    private final String base = "http://localhost:8080";
    private final String wsBase = "ws://localhost:8080";

    private ApiClient api = new ApiClient(base);
    private RealtimeClient rt = new RealtimeClient();

    private Long myId;
    private TextArea chatArea;

    @Override
    public void start(Stage stage) {
        stage.setTitle("MeTalk");
        stage.setScene(loginScene(stage));
        stage.show();
    }

    private Scene loginScene(Stage stage) {
        TextField user = new TextField(); user.setPromptText("username");
        PasswordField pass = new PasswordField(); pass.setPromptText("password");
        Button login = new Button("Login");
        Button reg = new Button("Register");
        Label status = new Label();
        HBox btns = new HBox(10, login, reg);
        VBox box = new VBox(10, new Label("Sign in"), user, pass, btns, status);
        box.setPadding(new Insets(20));

        login.setOnAction(e -> {
            try {
                var r = api.login(user.getText(), pass.getText());
                myId = r.userId();
                connectWsAndOpenChat(stage);
            } catch (Exception ex) { status.setText("Login failed: "+ex.getMessage()); }
        });
        reg.setOnAction(e -> {
            try {
                var r = api.register(user.getText(), pass.getText());
                myId = r.userId();
                connectWsAndOpenChat(stage);
            } catch (Exception ex) { status.setText("Register failed: "+ex.getMessage()); }
        });

        return new Scene(box, 360, 220);
    }

    private void connectWsAndOpenChat(Stage stage) throws Exception {
        rt.connect(wsBase, api.getToken(), msg -> {
            try {
                var node = Json.M.readTree(msg);
                if (node.has("type") && node.get("type").asText().equals("message")) {
                    long from = node.get("fromUserId").asLong();
                    String content = node.get("content").asText();
                    appendMessageToChat("[" + from + "] " + content);
                }
            } catch (Exception e) {
                appendMessageToChat("[error] " + e.getMessage());
            }
        }).join();
        stage.setScene(chatScene(stage));
    }

    private Scene chatScene(Stage stage) {
        TextField toId = new TextField(); toId.setPromptText("to userId");
        TextField input = new TextField(); input.setPromptText("message...");
        Button send = new Button("Send");
        chatArea = new TextArea(); chatArea.setEditable(false);

        send.setOnAction(e -> {
            try {
                long to = Long.parseLong(toId.getText());
                String content = input.getText();
                rt.send(to, content);
                input.clear();
            } catch (Exception ex) {
                appendMessageToChat("[error] " + ex.getMessage());
            }
        });

        BorderPane root = new BorderPane();
        root.setCenter(chatArea);
        HBox bottom = new HBox(10, new Label("To:"), toId, input, send);
        bottom.setPadding(new Insets(10));
        root.setBottom(bottom);
        return new Scene(root, 640, 480);
    }

    private void appendMessageToChat(String s) {
        javafx.application.Platform.runLater(() -> {
            chatArea.appendText(s + "\n");
        });
    }

    public static void main(String[] args) { launch(args); }
}
