package com.example.chat.websocket;
 
import org.springframework.stereotype.Component; 
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private List<WebSocketSession> sessions = Collections.synchronizedList(new ArrayList<>());

    private Map<String, Map<String, Integer>> roomUsers = new HashMap<>();
    private Map<String, List<String>> roomMessages = new HashMap<>();
  
    @Override
public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    sessions.remove(session);
}



    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        String payload = message.getPayload();

        // JSONを簡易的に処理（本来はObjectMapper使う）
        if (payload.contains("\"type\":\"join\"")) {

            String room = extractValue(payload, "room");
            session.getAttributes().put("room", room);

            roomUsers.putIfAbsent(room, new HashMap<>());
            roomMessages.putIfAbsent(room, new ArrayList<>());

            // 過去ログ送信
            for (String msg : roomMessages.get(room)) {
                session.sendMessage(new TextMessage(msg));
            }

            return;
        }

        if (payload.contains("\"type\":\"message\"")) {

            String room = (String) session.getAttributes().get("room");
            if (room == null) return;

            String username = extractValue(payload, "username");
            String text = extractValue(payload, "text");

            Map<String, Integer> users = roomUsers.get(room);

            users.putIfAbsent(username, users.size() + 1);
            int number = users.get(username);

            String messageData = String.format(
                    "{\"room\":\"%s\",\"text\":\"%s\",\"username\":\"%s\",\"number\":%d}",
                    room, text, username, number
            );

            roomMessages.get(room).add(messageData);

            for (WebSocketSession s : sessions) {
                if (room.equals(s.getAttributes().get("room"))) {
                    s.sendMessage(new TextMessage(messageData));
                }
            }
        }
    }

    private String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern) + pattern.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}