package br.com.vitola.orcamento.ia;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistente")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) { this.chatService = chatService; }

    @PostMapping("/chat")
    public ChatResponse conversar(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(chatService.conversar(request.mensagem()));
    }
}
