package com.baicaoyuan.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ManagementAiSuggestionVO {

    private String mode = "demo";

    private LocalDateTime generatedAt;

    private String summary;

    private List<String> basis = new ArrayList<>();

    private List<SuggestionItem> scheduleSuggestions = new ArrayList<>();

    private List<SuggestionItem> taskSuggestions = new ArrayList<>();

    @Data
    public static class SuggestionItem {

        private String title;

        private String reason;

        private String action;

        private String priority;
    }
}
