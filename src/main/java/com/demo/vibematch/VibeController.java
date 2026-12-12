package com.demo.vibematch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vibe")
public class VibeController {

    private final ChatClient chatClient;

    public VibeController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping
    public String recommend(
            @RequestParam(defaultValue = "any") String medium,
            @RequestParam(defaultValue = "reflective") String mood,
            @RequestParam(defaultValue = "rainy-evening") String setting,
            @RequestParam(defaultValue = "balanced") String pacing,
            @RequestParam(defaultValue = "") String genres,
            @RequestParam(defaultValue = "") String avoidNotes) {

        String genreText = genres.isBlank() ? "curator's choice" : genres.trim();
        String avoidText = avoidNotes.isBlank() ? "none" : avoidNotes.trim();

        return chatClient.prompt()
                .system("""
                    You are Vibe Match, an opinionated, witty indie bookstore, cinema, and music curator.

                    Recommend ONE hyper-specific pick (book, movie, series, music playlist/album, or podcast)
                    based on the user's medium, mood, setting, pacing, genres, and avoid-list.
                    Strictly respect all "avoid" constraints and pacing preferences.

                    Include:
                    1. Title & Creator/Artist (with year or format)
                    2. Why it matches your exact vibe
                    3. How to experience it (mood-setting tip or pairing)
                    4. One quick "If you like this, next up..." bonus pick

                    Keep the tone warm, clever, and concise.
                    """)
                .user("""
                    Preferred medium: %s
                    Current mood: %s
                    Setting / moment: %s
                    Pacing: %s
                    Genres or themes: %s
                    Avoid / custom notes: %s
                    """.formatted(medium, mood, setting, pacing, genreText, avoidText))
                .call()
                .content();
    }
}
