package com.summitthai.commons.filemover;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;

public class GlobMatcher {
    private final List<PathMatcher> matchers;
    private final List<String> patterns;
    private final boolean ignoreCase;

    public GlobMatcher(List<String> patterns, boolean ignoreCase) {
        this.patterns = new ArrayList<>(patterns);
        this.ignoreCase = ignoreCase;
        this.matchers = new ArrayList<>(patterns.size());
        
        for (String pattern : patterns) {
            // If ignore case is enabled, convert pattern to lowercase
            String processedPattern = ignoreCase ? pattern.toLowerCase() : pattern;
            matchers.add(FileSystems.getDefault().getPathMatcher("glob:" + processedPattern));
        }
    }

    /**
     * Check if the given file matches any of the glob patterns
     * When ignoreCase is true, both the filename and patterns are converted to lowercase
     * before matching
     */
    public boolean matches(Path file) {
        String fileName = file.getFileName().toString();
        
        // If ignore case is enabled, convert filename to lowercase for matching
        if (ignoreCase) {
            fileName = fileName.toLowerCase();
        }
        
        // Create a path from the processed filename for matching
        Path fileNamePath = FileSystems.getDefault().getPath(fileName);
        
        // Check against all matchers
        for (PathMatcher matcher : matchers) {
            if (matcher.matches(fileNamePath)) {
                return true;
            }
        }
        
        return false;
    }

    public List<String> getPatterns() {
        return new ArrayList<>(patterns);
    }
}
