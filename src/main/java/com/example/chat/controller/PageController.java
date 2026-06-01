package com.example.chat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.chat.model.User;
import com.example.chat.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

    @Autowired
    private UserRepository userRepository;

    // チャット画面
    @GetMapping("/")
    public String chat(HttpSession session) {
        if (session.getAttribute("loginUser") == null) {
            return "redirect:/login";
        }
        return "nikara";
    }

    // ログイン画面
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ログイン
    @PostMapping("/login")
    @ResponseBody
    public String loginCheck(@RequestBody User user, HttpSession session) {

        User dbUser = userRepository.findByEmail(user.getEmail());

        if (dbUser != null &&
            dbUser.getPassword().equals(user.getPassword())) {

            session.setAttribute("loginUser", dbUser.getEmail());
            return "true";
        }

        return "false";
    }

    // 新規登録
    @PostMapping("/register")
    @ResponseBody
    public String register(@RequestBody User user) {

        userRepository.save(user);
        return "true";
    }

    // ログアウト
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}