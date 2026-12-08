package br.com.vitola.orcamento.audio;

import br.com.vitola.orcamento.ia.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;

@RestController
@RequestMapping("/api/audio")
public class AudioController {
    private final AudioService audioService;
    private final ChatService chatService;

    public AudioController(AudioService audioService, ChatService chatService) {
        this.audioService = audioService;
        this.chatService = chatService;
    }

    @PostMapping(value = "/comando", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AudioResponse processar(@RequestPart("arquivo") MultipartFile arquivo) {
        String transcricao = audioService.transcrever(arquivo);
        String resposta = chatService.conversar(transcricao);
        byte[] audio = audioService.sintetizar(resposta);
        return new AudioResponse(transcricao, resposta, "audio/wav",
                Base64.getEncoder().encodeToString(audio));
    }

    public record AudioResponse(String transcricao, String resposta, String formatoAudio, String audioBase64) {}
}
