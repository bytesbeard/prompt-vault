package com.promptvault.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DiffService {

    public List<DiffLine> generateDiff(String oldContent, String newContent) {
        List<DiffLine> diffLines = new ArrayList<>();

        String[] oldLines = oldContent.split("\n", -1);
        String[] newLines = newContent.split("\n", -1);

        int[][] lcs = computeLCS(oldLines, newLines);
        generateDiffFromLCS(oldLines, newLines, lcs, oldLines.length, newLines.length, diffLines);

        return diffLines;
    }

    private int[][] computeLCS(String[] oldLines, String[] newLines) {
        int m = oldLines.length;
        int n = newLines.length;
        int[][] lcs = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (oldLines[i - 1].equals(newLines[j - 1])) {
                    lcs[i][j] = lcs[i - 1][j - 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i - 1][j], lcs[i][j - 1]);
                }
            }
        }

        return lcs;
    }

    private void generateDiffFromLCS(String[] oldLines, String[] newLines, int[][] lcs,
                                      int i, int j, List<DiffLine> result) {
        if (i > 0 && j > 0 && oldLines[i - 1].equals(newLines[j - 1])) {
            generateDiffFromLCS(oldLines, newLines, lcs, i - 1, j - 1, result);
            result.add(new DiffLine(DiffType.UNCHANGED, oldLines[i - 1], i, j));
        } else if (j > 0 && (i == 0 || lcs[i][j - 1] >= lcs[i - 1][j])) {
            generateDiffFromLCS(oldLines, newLines, lcs, i, j - 1, result);
            result.add(new DiffLine(DiffType.ADDED, newLines[j - 1], null, j));
        } else if (i > 0 && (j == 0 || lcs[i][j - 1] < lcs[i - 1][j])) {
            generateDiffFromLCS(oldLines, newLines, lcs, i - 1, j, result);
            result.add(new DiffLine(DiffType.REMOVED, oldLines[i - 1], i, null));
        }
    }

    public String generateUnifiedDiff(String oldContent, String newContent, 
                                       String oldLabel, String newLabel) {
        List<DiffLine> diff = generateDiff(oldContent, newContent);
        StringBuilder sb = new StringBuilder();

        sb.append("--- ").append(oldLabel).append("\n");
        sb.append("+++ ").append(newLabel).append("\n");

        for (DiffLine line : diff) {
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

    public enum DiffType {
        ADDED,
        REMOVED,
        UNCHANGED
    }

    public static class DiffLine {
        private final DiffType type;
        private final String content;
        private final Integer oldLineNumber;
        private final Integer newLineNumber;

        public DiffLine(DiffType type, String content, Integer oldLineNumber, Integer newLineNumber) {
            this.type = type;
            this.content = content;
            this.oldLineNumber = oldLineNumber;
            this.newLineNumber = newLineNumber;
        }

        public DiffType getType() {
            return type;
        }

        public String getContent() {
            return content;
        }

        public Integer getOldLineNumber() {
            return oldLineNumber;
        }

        public Integer getNewLineNumber() {
            return newLineNumber;
        }
    }
}
