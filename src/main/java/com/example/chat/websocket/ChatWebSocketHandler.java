package com.example.chat.websocket;

import com.example.chat.model.Message;
import com.example.chat.repository.MessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private MessageRepository messageRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private List<WebSocketSession> sessions = Collections.synchronizedList(new ArrayList<>());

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
        Map<String, Object> data = objectMapper.readValue(payload, Map.class);
        String type = (String) data.get("type");

        String loginUser = (String) session.getAttributes().get("loginUser");
        if (loginUser == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }

        if ("join".equals(type)) {
            String room = (String) data.get("room");
            session.getAttributes().put("room", room);
            List<Message> history = messageRepository.findByRoomOrderByDateAsc(room);
            for (Message msg : history) {
                Map<String, Object> msgData = new HashMap<>();
                msgData.put("room", msg.getRoom());
                msgData.put("text", msg.getText());
                msgData.put("username", msg.getUsername());
                msgData.put("number", msg.getNumber());
                msgData.put("date", msg.getDate().format(DateTimeFormatter.ofPattern("MM/dd HH:mm")));
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(msgData)));
            }
            return;
        }

        if ("message".equals(type)) {
            String room = (String) session.getAttributes().get("room");
            if (room == null) return;

            String username = loginUser;
            String text = (String) data.get("text");
            if (text == null || text.isBlank()) return;

            int number = messageRepository.countDistinctUsernameByRoomAndUsername(room, username);
            if (number == 0) {
                number = messageRepository.countDistinctUsernameByRoom(room) + 1;
            }

            LocalDateTime now = LocalDateTime.now();
            Message msg = new Message();
            msg.setRoom(room);
            msg.setUsername(username);
            msg.setText(text);
            msg.setNumber(number);
            msg.setDate(now);
            messageRepository.save(msg);

            Map<String, Object> msgData = new HashMap<>();
            msgData.put("room", room);
            msgData.put("text", text);
            msgData.put("username", username);
            msgData.put("number", number);
            msgData.put("date", now.format(DateTimeFormatter.ofPattern("MM/dd HH:mm")));

            String jsonMessage = objectMapper.writeValueAsString(msgData);
            for (WebSocketSession s : sessions) {
                if (room.equals(s.getAttributes().get("room")) && s.isOpen()) {
                    s.sendMessage(new TextMessage(jsonMessage));
                }
            }
        }
    }
}