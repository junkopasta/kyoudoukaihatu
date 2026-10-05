package com.example.chat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.chat.model.Room;
import com.example.chat.model.User;
import com.example.chat.repository.RoomRepository;
import com.example.chat.repository.UserRepository;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class PageController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoomRepository roomRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/")
    public String chat(HttpSession session) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        return "nikara";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    @ResponseBody
    public Map<String, Object> loginCheck(@RequestBody User user, HttpSession session) {

        Map<String, Object> result = new HashMap<>();

        if (user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            result.put("success", false);
            result.put("message", "メールアドレスとパスワードを入力してください");
            return result;
        }

        User dbUser = userRepository.findByEmail(user.getEmail());

        if (dbUser != null && passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            session.setAttribute("loginUser", dbUser.getEmail());
            result.put("success", true);
            result.put("name", dbUser.getName());
            return result;
        }

        result.put("success", false);
        result.put("message", "メールアドレスまたはパスワードが間違っています");
        return result;
    }

    @PostMapping("/register")
    @ResponseBody
    public Map<String, Object> register(@RequestBody User user) {

        Map<String, Object> result = new HashMap<>();

        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            result.put("success", false);
            result.put("message", "すべての項目を入力してください");
            return result;
        }

        if (!user.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            result.put("success", false);
            result.put("message", "メールアドレスの形式が正しくありません");
            return result;
        }

        if (userRepository.findByEmail(user.getEmail()) != null) {
            result.put("success", false);
            result.put("message", "このメールアドレスは既に登録されています");
            return result;
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        result.put("success", true);
        return result;
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/rooms")
    @ResponseBody
    public List<String> getRooms() {
        return roomRepository.findAll()
                .stream()
                .map(Room::getName)
                .collect(Collectors.toList());
    }

    @PostMapping("/rooms")
    @ResponseBody
    public Map<String, Object> createRoom(@RequestBody Map<String, String> body) {
        Map<String, Object> result = new HashMap<>();
        String name = body.get("name");

        if (name == null || name.isBlank()) {
            result.put("success", false);
            result.put("message", "ルーム名を入力してください");
            return result;
        }

        if (roomRepository.existsByName(name)) {
            result.put("success", false);
            result.put("message", "そのルーム名は既に存在します");
            return result;
        }

        Room room = new Room();
        room.setName(name);
        roomRepository.save(room);

        result.put("success", true);
        return result;
    }
}