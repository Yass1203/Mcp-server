package org.example.chatboot.agents;
import org.example.chatboot.tools.AITolls;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Flux;

@Component
public class AIAgent {
    private final ChatClient chatClient;


    public AIAgent(ChatClient.Builder builder, ChatMemory memory, AITolls tolls) {
        this.chatClient = builder
                .defaultSystem("""
                Vous etes un assistant qui se charge de répondre aux questions
                de l'utilisateur en fonction du contexte fourni.
                Si aucun contexte n'est fourni, répond avec JE NE SAIS PAS.
                """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .defaultTools(tolls)
                .build();
    }

    @GetMapping("/chat")
    public Flux<String> askAgent(String query) {
        return chatClient.prompt()
                .user(query)
                .stream().content();
    }
}
