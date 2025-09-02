package com.summitthai.commons.filemover;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;

public class FileMover {
    private final Path sourcePath;
    private final Path destPath;
    private final GlobMatcher matcher;
    private final boolean dryRun;

    // Statistics counters
    private int filesFound = 0;
    private int filesMoved = 0;
    private int filesSkipped = 0;
    private int filesFailed = 0;

    public FileMover(CliArgs args) {
        this.sourcePath = args.getSourcePath();
        this.destPath = args.getDestPath();
        this.matcher = new GlobMatcher(args.getFilters(), args.isIgnoreCase());
        this.dryRun = args.isDryRun();
    }

    public void run() throws IOException {
        // Create destination directory if it doesn't exist
        if (!dryRun) {
            Files.createDirectories(destPath);
        }

        // Walk through source directory
        Files.walk(sourcePath, FileVisitOption.FOLLOW_LINKS)
            .filter(Files::isRegularFile) // Only process regular files
            .forEach(this::processFile);

        // Print summary
        System.out.println("\nSummary:");
        System.out.println("Files found: " + filesFound);
        System.out.println("Files moved: " + filesMoved);
        System.out.println("Files skipped: " + filesSkipped);
        System.out.println("Files failed: " + filesFailed);
    }

    private void processFile(Path sourceFile) {
        try {
            // Skip if file doesn't match any pattern
            if (!matcher.matches(sourceFile)) {
                return;
            }

            filesFound++;
            Path fileName = sourceFile.getFileName();
            Path targetPath = destPath.resolve(fileName);

            // Check if we should move the file
            if (shouldMoveFile(sourceFile, targetPath)) {
                if (dryRun) {
                    System.out.println("[DRY-RUN] Would move: " + sourceFile + " -> " + targetPath);
                    filesMoved++; // Count as moved for dry-run statistics
                } else {
                    moveFile(sourceFile, targetPath);
                }
            } else {
                System.out.println("Skipping (not newer): " + sourceFile);
                filesSkipped++;
            }
        } catch (IOException e) {
            System.err.println("Error processing file " + sourceFile + ": " + e.getMessage());
            filesFailed++;
        }
    }

    private boolean shouldMoveFile(Path sourceFile, Path targetPath) throws IOException {
        if (!Files.exists(targetPath)) {
            return true;
        }

        // Compare last modified times
        FileTime sourceTime = Files.getLastModifiedTime(sourceFile);
        FileTime targetTime = Files.getLastModifiedTime(targetPath);
        return sourceTime.compareTo(targetTime) > 0;
    }

    private void moveFile(Path sourceFile, Path targetPath) throws IOException {
        try {
            // Try atomic move first
            Files.move(sourceFile, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            System.out.println("Moved: " + sourceFile + " -> " + targetPath);
            filesMoved++;
        } catch (AtomicMoveNotSupportedException e) {
            // Fallback to copy + delete if atomic move fails (e.g., across filesystems)
            Files.copy(sourceFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
            Files.delete(sourceFile);
            System.out.println("Copied and deleted: " + sourceFile + " -> " + targetPath);
            filesMoved++;
        }
    }

    public int getFilesFound() {
        return filesFound;
    }

    public int getFilesMoved() {
        return filesMoved;
    }

    public int getFilesSkipped() {
        return filesSkipped;
    }

    public int getFilesFailed() {
        return filesFailed;
    }
}
