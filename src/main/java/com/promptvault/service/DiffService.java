package com.promptvault.service;

import com.promptvault.entity.PromptVersion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DiffService {

    public List<DiffLine> generateDiff(PromptVersion fromVersion, PromptVersion toVersion) {
        String fromContent = fromVersion != null ? fromVersion.getContent() : "";
        String toContent = toVersion != null ? toVersion.getContent() : "";
        
        return generateDiff(fromContent, toContent);
    }

    public List<DiffLine> generateDiff(String fromContent, String toContent) {
        // Handle null content gracefully
        if (fromContent == null) {
            fromContent = "";
        }
        if (toContent == null) {
            toContent = "";
        }
        
        List<DiffLine> diffLines = new ArrayList<>();
        
        String[] fromLines = fromContent.split("\n", -1);
        String[] toLines = toContent.split("\n", -1);
        
        // Simple line-by-line diff using LCS algorithm
        int[][] lcs = computeLCS(fromLines, toLines);
        
        generateDiffFromLCS(fromLines, toLines, lcs, fromLines.length, toLines.length, diffLines);
        
        return diffLines;
    }

    private int[][] computeLCS(String[] from, String[] to) {
        int m = from.length;
        int n = to.length;
        int[][] lcs = new int[m + 1][n + 1];
        
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (from[i - 1].equals(to[j - 1])) {
                    lcs[i][j] = lcs[i - 1][j - 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i - 1][j], lcs[i][j - 1]);
                }
            }
        }
        
        return lcs;
    }

    private void generateDiffFromLCS(String[] from, String[] to, int[][] lcs, int i, int j, List<DiffLine> result) {
        if (i > 0 && j > 0 && from[i - 1].equals(to[j - 1])) {
            generateDiffFromLCS(from, to, lcs, i - 1, j - 1, result);
            result.add(new DiffLine(DiffType.UNCHANGED, from[i - 1], i, j));
        } else if (j > 0 && (i == 0 || lcs[i][j - 1] >= lcs[i - 1][j])) {
            generateDiffFromLCS(from, to, lcs, i, j - 1, result);
            result.add(new DiffLine(DiffType.ADDED, to[j - 1], null, j));
        } else if (i > 0 && (j == 0 || lcs[i][j - 1] < lcs[i - 1][j])) {
            generateDiffFromLCS(from, to, lcs, i - 1, j, result);
            result.add(new DiffLine(DiffType.REMOVED, from[i - 1], i, null));
        }
    }

    public String generateUnifiedDiff(PromptVersion fromVersion, PromptVersion toVersion) {
        if (fromVersion == null && toVersion == null) {
            return "";
        }
        
        List<DiffLine> diffLines = generateDiff(fromVersion, toVersion);
        StringBuilder sb = new StringBuilder();
        
        String fromLabel = fromVersion != null ? "Version " + fromVersion.getVersionNumber() : "(empty)";
        String toLabel = toVersion != null ? "Version " + toVersion.getVersionNumber() : "(empty)";
        
        sb.append("--- ").append(fromLabel).append("\n");
        sb.append("+++ ").append(toLabel).append("\n");
        
        for (DiffLine line : diffLines) {
            switch (line.getType()) {
                case ADDED:
                    sb.append("+ ").append(line.getContent()).append("\n");
                    break;
                case REMOVED:
                    sb.append("- ").append(line.getContent()).append("\n");
                    break;
                case UNCHANGED:
                    sb.append("  ").append(line.getContent()).append("\n");
                    break;
            }
        }
        
        return sb.toString();
    }

    public boolean hasChanges(PromptVersion fromVersion, PromptVersion toVersion) {
        String fromContent = fromVersion != null ? fromVersion.getContent() : "";
        String toContent = toVersion != null ? toVersion.getContent() : "";
        
        if (fromContent == null) fromContent = "";
        if (toContent == null) toContent = "";
        
        return !fromContent.equals(toContent);
    }

    public enum DiffType {
        ADDED,
        REMOVED,
        UNCHANGED
    }

    public static class DiffLine {
        private final DiffType type;
        private final String content;
        private final Integer fromLineNumber;
        private final Integer toLineNumber;

        public DiffLine(DiffType type, String content, Integer fromLineNumber, Integer toLineNumber) {
            this.type = type;
            this.content = content != null ? content : "";
            this.fromLineNumber = fromLineNumber;
            this.toLineNumber = toLineNumber;
        }

        public DiffType getType() {
            return type;
        }

        public String getContent() {
            return content;
        }

        public Integer getFromLineNumber() {
            return fromLineNumber;
        }

        public Integer getToLineNumber() {
            return toLineNumber;
        }

        public String getCssClass() {
            switch (type) {
                case ADDED:
                    return "diff-added";
                case REMOVED:
                    return "diff-removed";
                default:
                    return "diff-unchanged";
            }
        }
    }
}
