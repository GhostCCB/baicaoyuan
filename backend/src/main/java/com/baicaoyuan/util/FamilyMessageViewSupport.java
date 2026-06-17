package com.baicaoyuan.util;

import com.baicaoyuan.vo.FamilyMessageVO;

public final class FamilyMessageViewSupport {

    private FamilyMessageViewSupport() {
    }

    public static FamilyMessageVO enrich(FamilyMessageVO vo) {
        String status = blankToDefault(vo.getStatus(), "sent");
        String targetType = blankToDefault(vo.getTargetType(), "");
        String category = categoryOf(vo.getContent());
        String readStatus = "sent".equals(status) ? "unread" : "read";
        String replyStatus = replyStatusOf(targetType, status);

        vo.setReadStatus(readStatus);
        vo.setReadStatusName("unread".equals(readStatus) ? "未读" : "已读");
        vo.setReplyStatus(replyStatus);
        vo.setReplyStatusName("replied".equals(replyStatus) ? "已回复" : "待回复");
        vo.setRequiresReply(requiresReply(targetType, status));
        vo.setCategory(category);
        vo.setCategoryName(categoryName(category));
        vo.setAiReplyDraft(aiReplyDraft(vo, category));
        return vo;
    }

    public static String categoryOf(String content) {
        String text = content == null ? "" : content;
        if (containsAny(text, "投诉", "不满", "不满意", "差评")) {
            return "complaint";
        }
        if (containsAny(text, "建议", "优化", "增加", "改进")) {
            return "suggestion";
        }
        if (containsAny(text, "特殊", "需求", "需要", "希望", "协助", "帮忙")) {
            return "special_request";
        }
        return "consultation";
    }

    private static String replyStatusOf(String targetType, String status) {
        if (targetType.endsWith("_reply") || "replied".equals(status)) {
            return "replied";
        }
        return "pending";
    }

    private static boolean requiresReply(String targetType, String status) {
        return ("caregiver".equals(targetType) || "manager".equals(targetType))
                && !"replied".equals(status);
    }

    private static String categoryName(String category) {
        return switch (category) {
            case "complaint" -> "投诉";
            case "suggestion" -> "建议";
            case "special_request" -> "特殊需求";
            default -> "咨询";
        };
    }

    private static String aiReplyDraft(FamilyMessageVO vo, String category) {
        String elderlyName = blankToDefault(vo.getElderlyName(), "老人");
        String familyName = blankToDefault(vo.getFamilyName(), "家属");
        String categoryName = categoryName(category);
        return "AI回复草稿预留：已收到" + familyName + "关于" + elderlyName
                + "的" + categoryName + "，建议先确认事实并给出下一步处理时间。";
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static String blankToDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
