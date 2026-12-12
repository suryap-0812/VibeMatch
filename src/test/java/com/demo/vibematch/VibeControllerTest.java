package com.demo.vibematch;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VibeControllerTest {

	@Test
	void recommendIncludesVibeFiltersAndAvoidNotesInPrompt() {
		ChatClient.Builder builder = mock(ChatClient.Builder.class);
		ChatClient chatClient = mock(ChatClient.class);
		ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
		ChatClient.CallResponseSpec responseSpec = mock(ChatClient.CallResponseSpec.class);

		when(builder.build()).thenReturn(chatClient);
		when(chatClient.prompt()).thenReturn(requestSpec);
		when(requestSpec.system(anyString())).thenReturn(requestSpec);
		when(requestSpec.user(anyString())).thenReturn(requestSpec);
		when(requestSpec.call()).thenReturn(responseSpec);
		when(responseSpec.content()).thenReturn("Piranesi by Susanna Clarke");

		VibeController controller = new VibeController(builder);
		String result = controller.recommend(
				"book",
				"curious",
				"rainy-evening",
				"slow-burn",
				"mystery, fantasy",
				"no horror"
		);

		assertEquals("Piranesi by Susanna Clarke", result);

		ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
		verify(requestSpec).user(userPromptCaptor.capture());
		String userPrompt = userPromptCaptor.getValue();

		assertTrue(userPrompt.contains("book"));
		assertTrue(userPrompt.contains("curious"));
		assertTrue(userPrompt.contains("rainy-evening"));
		assertTrue(userPrompt.contains("slow-burn"));
		assertTrue(userPrompt.contains("mystery, fantasy"));
		assertTrue(userPrompt.contains("no horror"));
	}
}
