package iuh.fit.controller;

import iuh.fit.services.ChatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final List<Map<String, String>> chatHistory = new ArrayList<>();

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chat")
    public String chatPage(Model model) {
        model.addAttribute("chatHistory", chatHistory);
        return "chat"; // trả về chat.html
    }

    @PostMapping("/chat")
    public String chatSubmit(@RequestParam String message, Model model) {
        String aiResponse = chatService.ask(message);
        chatHistory.add(Map.of("user", message, "ai", aiResponse));
        model.addAttribute("chatHistory", chatHistory);
        return "chat";
    }
}
