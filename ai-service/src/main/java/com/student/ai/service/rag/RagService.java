package com.student.ai.service.rag;

import cn.hutool.core.util.StrUtil;
import com.student.ai.mapper.RagKnowledgeMapper;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final RagKnowledgeMapper knowledgeMapper;
    private EmbeddingStore<TextSegment> embeddingStore;
    private EmbeddingModel embeddingModel;

    public void initVectorStore(EmbeddingStore<TextSegment> store, EmbeddingModel model) {
        this.embeddingStore = store;
        this.embeddingModel = model;
    }

    public String searchKnowledge(String query) {
        if (embeddingModel == null || embeddingStore == null) {
            return searchDatabaseKnowledge(query);
        }

        try {
            Embedding queryEmbedding = embeddingModel.embed(query).content();
            List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(queryEmbedding, 3);
            if (!matches.isEmpty()) {
                StringBuilder context = new StringBuilder();
                for (EmbeddingMatch<TextSegment> match : matches) {
                    if (match.score() > 0.7) {
                        context.append(match.embedded().text()).append("\n");
                    }
                }
                if (StrUtil.isNotBlank(context.toString())) {
                    return context.toString();
                }
            }
        } catch (Exception e) {
            log.warn("Vector search failed, falling back to DB search", e);
        }

        return searchDatabaseKnowledge(query);
    }

    private String searchDatabaseKnowledge(String query) {
        List<Map<String, Object>> results = knowledgeMapper.searchKnowledge(query);
        if (results.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> row : results) {
            sb.append(row.getOrDefault("content", "")).append("\n");
        }
        return sb.toString();
    }
}
