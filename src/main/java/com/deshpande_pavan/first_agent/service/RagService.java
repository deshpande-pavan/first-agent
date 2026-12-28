package com.deshpande_pavan.first_agent.service;

import com.deshpande_pavan.first_agent.response.AskResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient ragChatClient;

    public RagService(VectorStore vectorStore, @Qualifier("ragChatClient") ChatClient ragChatClient) {
        this.vectorStore = vectorStore;
        this.ragChatClient = ragChatClient;
    }

    public void ingest(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            throw new IllegalArgumentException("texts must not be null or empty");
        }

        List<Document> documents = texts.stream().map(Document::new).toList();
        long start = System.currentTimeMillis();
        vectorStore.add(documents);
        log.info("Ingested {} documents in {} ms", documents.size(), System.currentTimeMillis() - start);
    }


    public AskResponse askQuestion(String question) {
        return askQuestion(question, 4);
    }

    private AskResponse askQuestion(String question, int topK) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question must not be null or blank");
        }

        long retrievalStart = System.currentTimeMillis();
        List<Document> relevant = vectorStore.similaritySearch(
                SearchRequest
                        .builder()
                        .query(question)
                        .topK(topK)
                        .build()
        );

        long retrievalMs = System.currentTimeMillis() - retrievalStart;
        log.info("Retrieved {} documents in {} ms for question {}", relevant.size(), retrievalMs, question);

        relevant.forEach(document -> log.debug("Chunk id={} chars={} score={}",
                document.getId(),
                document.getText() != null ? document.getText().length() : 0,
                document.getScore() != null ? document.getScore().doubleValue() : "0.0"));

        String context = relevant.stream().map(Document::getText).collect(Collectors.joining("\n\n---\n\n"));

        String prompt = """
                Context:
                %s
                
                Question: %s
                """.formatted(context, question);
        log.info("Prompt generated={}", prompt);

        String answer = ragChatClient
                .prompt()
                .user(prompt)
                .call()
                .content();

        log.info("Answer generated for question={}: {}", question, answer);
        return new AskResponse(answer);
    }
}
