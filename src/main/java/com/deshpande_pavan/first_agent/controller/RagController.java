package com.deshpande_pavan.first_agent.controller;

import com.deshpande_pavan.first_agent.response.AskResponse;
import com.deshpande_pavan.first_agent.response.IngestResponse;
import com.deshpande_pavan.first_agent.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ingest")
    public IngestResponse ingest(@RequestBody List<String> texts) {
        log.info("POST /api/rag/ingest chunks={}", texts.size());
        ragService.ingest(texts);
        return new IngestResponse(texts.size());
    }

    @GetMapping("/ask")
    public AskResponse askRag(@RequestParam String question) {
        log.info("GET /api/rag/ask question={}", question);
        return ragService.askQuestion(question);
    }

}
