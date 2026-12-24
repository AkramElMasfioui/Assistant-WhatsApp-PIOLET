
package com.piolet.piolet_whats.whatsapp.service;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AudioTranscriptionService {

    private final TranscriptionModel transcriptionModel;

    public AudioTranscriptionService(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribe(byte[] audioBytes) {

        Path temporaryFile = null;

        try {
            // Créer un fichier temporaire OGG.
            temporaryFile = Files.createTempFile("whatsapp-audio-", ".ogg");

            Files.write(temporaryFile, audioBytes);

            // Envoyer le fichier à Gemini pour transcription.
            FileSystemResource audioResource =
                    new FileSystemResource(temporaryFile.toFile());

            AudioTranscriptionPrompt prompt =
                    new AudioTranscriptionPrompt(audioResource);

            AudioTranscriptionResponse response =
                    transcriptionModel.call(prompt);

            if (response == null
                    || response.getResult() == null
                    || response.getResult().getOutput() == null) {
                throw new IllegalStateException("Transcription vide.");
            }

            String transcript = response.getResult().getOutput();
            if (transcript == null || transcript.isBlank()) {
                throw new IllegalStateException("Aucune parole détectée.");
            }

            return transcript.trim();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Impossible de transcrire le message audio.", exception);

        } finally {
            // Supprimer le fichier temporaire dans tous les cas.
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException exception) {
                    // Ne pas masquer l'erreur principale.
                }
            }
        }
    }
}
