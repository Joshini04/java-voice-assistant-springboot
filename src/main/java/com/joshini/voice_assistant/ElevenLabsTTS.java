package com.joshini.voice_assistant;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

public class ElevenLabsTTS {

    public static String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }



    // Reusable version of the TTS logic.
    // Unlike main(), this takes text as input and RETURNS audio bytes
    // instead of reading from console / saving to a file.
    // This is what lets a web request "call" this logic directly.

    public static byte[] generateSpeech(String text, String apiKey, String voiceId) throws Exception {

        text = escapeJson(text);

        URL url = new URL("https://api.elevenlabs.io/v1/text-to-speech/" + voiceId);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("xi-api-key", apiKey);
        conn.setDoOutput(true);

        String jsonInput = "{"
                + "\"text\":\"" + text + "\","
                + "\"voice_settings\":{"
                + "\"stability\":0.5,"
                + "\"similarity_boost\":0.8"
                + "}"
                + "}";

        OutputStream os = conn.getOutputStream();
        byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
        os.write(input, 0, input.length);
        os.close();

        int responseCode = conn.getResponseCode();

        if (responseCode == 200) {
            InputStream in = conn.getInputStream();
            byte[] audioBytes = in.readAllBytes();
            in.close();
            return audioBytes;
        } else {
            throw new IOException("ElevenLabs API error, code: " + responseCode);
        }
    }




    public static void main(String[] args) {
        try {
            Properties props = new Properties();
            FileInputStream fis = new FileInputStream("config.properties");
            props.load(fis);

            String apiKey = props.getProperty("API_KEY");
            String voiceId = props.getProperty("VOICE_ID");

            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            System.out.print("Enter text to convert into speech: ");
            String text = reader.readLine();
            text = escapeJson(text);

            URL url = new URL("https://api.elevenlabs.io/v1/text-to-speech/" + voiceId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("xi-api-key", apiKey);
            conn.setDoOutput(true);

            String jsonInput = "{"
                    + "\"text\":\"" + text + "\","
                    + "\"voice_settings\":{"
                    + "\"stability\":0.5,"
                    + "\"similarity_boost\":0.8"
                    + "}"
                    + "}";

            OutputStream os = conn.getOutputStream();
            byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
            os.close();

            int responseCode = conn.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            if (responseCode == 200) {
                InputStream in = conn.getInputStream();
                Files.copy(in, Paths.get("assistant_output.mp3"), StandardCopyOption.REPLACE_EXISTING);
                in.close();
                System.out.println("Audio generated successfully!");
            } else {
                System.out.println("Failed to generate audio.");
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                String line;
                while ((line = errorReader.readLine()) != null) {
                    System.out.println(line);
                }
            }

        } catch (Exception e) {
            System.out.println("Failed to generate audio.");
            e.printStackTrace();
        }
    }
}