package iuh.fit.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {
    private final ChatClient chatClient;
    private final List<String> documentChunks = new ArrayList<>();

    public ChatService(ChatClient.Builder chatClient) throws IOException {
        this.chatClient = chatClient.build();
        loadDocument();
    }

    // Load file txt và chia thành các chunk nhỏ
    private void loadDocument() throws IOException {
        File file = ResourceUtils.getFile("classpath:term-of-service.txt");
        String content = new String(Files.readAllBytes(file.toPath()));
        String[] chunks = content.split("\\n\\n");
        for (String chunk : chunks) {
            if (!chunk.isBlank()) documentChunks.add(chunk.trim());
        }
    }

    // Lấy chunk liên quan theo keyword (simple retriever)
    private String retrieveRelevantChunk(String question) {
        for (String chunk : documentChunks) {
            if (chunk.toLowerCase().contains(question.toLowerCase())) {
                return chunk;
            }
        }
        return String.join("\n", documentChunks); // fallback: toàn bộ
    }

    public String ask(String question) {
        String prompt = "Bạn là trợ lý cho project shopping. " +
                "Trả lời người dùng về project, các entity, quy trình, ... " +
                "Sử dụng định dạng đẹp: xuống dòng, bullet list, số thứ tự, và phân đoạn rõ ràng. " +
                "Ví dụ: \n- User\n- Product\n- Customer\n" +
                "Câu hỏi của người dùng: " + question;

        return chatClient.prompt().user(prompt).call().content();
    }

}
