package br.com.vitola.orcamento.audio;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.vosk.Model;
import org.vosk.Recognizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.sound.sampled.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Map;

@Service
public class AudioService {
    private final AudioProperties properties;
    private final ObjectMapper mapper;

    public AudioService(AudioProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    public String transcrever(MultipartFile arquivo) {
        validarArquivo(arquivo);
        Path modelPath = Path.of(properties.voskModelPath()).toAbsolutePath().normalize();
        if (!Files.isDirectory(modelPath)) {
            throw new IllegalStateException("Modelo Vosk não encontrado em " + modelPath
                    + ". Baixe um modelo português e configure VOSK_MODEL_PATH.");
        }

        AudioFormat formatoDestino = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                16000.0f, 16, 1, 2, 16000.0f, false);
        try (InputStream bruto = new BufferedInputStream(arquivo.getInputStream());
             AudioInputStream original = AudioSystem.getAudioInputStream(bruto);
             AudioInputStream pcm = AudioSystem.getAudioInputStream(formatoDestino, original);
             Model model = new Model(modelPath.toString());
             Recognizer recognizer = new Recognizer(model, 16000.0f)) {
            byte[] buffer = new byte[4096];
            while (true) {
                int bytes = pcm.read(buffer);
                if (bytes < 0) break;
                if (bytes > 0) recognizer.acceptWaveForm(buffer, bytes);
            }
            Map<?, ?> resultado = mapper.readValue(recognizer.getFinalResult(), Map.class);
            Object texto = resultado.get("text");
            if (texto == null || texto.toString().isBlank()) {
                throw new IllegalArgumentException("Não foi possível identificar fala no áudio.");
            }
            return texto.toString();
        } catch (UnsupportedAudioFileException e) {
            throw new IllegalArgumentException("Formato de áudio inválido. Envie um arquivo WAV válido.", e);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Falha na transcrição. Verifique se o WAV é compatível e se o modelo Vosk está íntegro.", e);
        }
    }

    public byte[] sintetizar(String texto) {
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException("Texto para síntese não pode estar vazio.");
        Path model = Path.of(properties.piperModelPath()).toAbsolutePath().normalize();
        if (!Files.isRegularFile(model)) {
            throw new IllegalStateException("Modelo de voz Piper não encontrado em " + model
                    + ". Configure PIPER_MODEL_PATH.");
        }
        Path output = null;
        try {
            output = Files.createTempFile("resposta-audio-", ".wav");
            Process process = new ProcessBuilder(properties.piperExecutable(), "--model", model.toString(),
                    "--output_file", output.toString()).redirectErrorStream(true).start();
            try (Writer writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                writer.write(texto);
                writer.write(System.lineSeparator());
            }
            String log;
            try (InputStream stream = process.getInputStream()) {
                log = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
            int exit = process.waitFor();
            if (exit != 0 || !Files.exists(output) || Files.size(output) == 0) {
                throw new IllegalStateException("Piper não conseguiu gerar o áudio: " + log);
            }
            return Files.readAllBytes(output);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível executar o Piper. Verifique se está instalado e no PATH.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Síntese de voz interrompida.", e);
        } finally {
            if (output != null) try { Files.deleteIfExists(output); } catch (IOException ignored) {}
        }
    }

    private void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) throw new IllegalArgumentException("Envie um arquivo de áudio.");
        if (arquivo.getSize() > properties.maxFileSizeBytes()) throw new IllegalArgumentException("Arquivo excede o limite permitido.");
        String nome = arquivo.getOriginalFilename();
        if (nome == null || !nome.toLowerCase().endsWith(".wav")) {
            throw new IllegalArgumentException("Formato não suportado. Envie áudio WAV.");
        }
    }
}
