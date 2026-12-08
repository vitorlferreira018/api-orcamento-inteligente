package br.com.vitola.orcamento.audio;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.audio")
public record AudioProperties(String voskModelPath, String piperExecutable, String piperModelPath,
                              long maxFileSizeBytes) {}
