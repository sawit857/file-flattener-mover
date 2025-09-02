package com.summitthai.commons.filemover;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class CliArgs {
    private final Path sourcePath;
    private final Path destPath;
    private final List<String> filters;
    private final boolean dryRun;
    private final boolean ignoreCase;

    private CliArgs(Path sourcePath, Path destPath, List<String> filters, boolean dryRun, boolean ignoreCase) {
        this.sourcePath = sourcePath;
        this.destPath = destPath;
        this.filters = filters;
        this.dryRun = dryRun;
        this.ignoreCase = ignoreCase;
    }

    public Path getSourcePath() {
        return sourcePath;
    }

    public Path getDestPath() {
        return destPath;
    }

    public List<String> getFilters() {
        return filters;
    }

    public boolean isDryRun() {
        return dryRun;
    }

    public boolean isIgnoreCase() {
        return ignoreCase;
    }

    public static CliArgs parse(String[] args) {
        if (args.length == 0 || containsHelp(args)) {
            printUsageAndExit(0);
        }

        Path sourcePath = null;
        Path destPath = null;
        List<String> filters = new ArrayList<>();
        boolean dryRun = false;
        boolean ignoreCase = false;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--source":
                    if (++i < args.length) {
                        sourcePath = Paths.get(args[i]);
                    } else {
                        System.err.println("Error: Missing value for --source");
                        System.exit(1);
                    }
                    break;
                case "--dest":
                    if (++i < args.length) {
                        destPath = Paths.get(args[i]);
                    } else {
                        System.err.println("Error: Missing value for --dest");
                        System.exit(1);
                    }
                    break;
                case "--filter":
                    if (++i < args.length) {
                        filters.add(args[i]);
                    } else {
                        System.err.println("Error: Missing value for --filter");
                        System.exit(1);
                    }
                    break;
                case "--dry-run":
                    dryRun = true;
                    break;
                case "--ignore-case":
                    ignoreCase = true;
                    break;
                default:
                    System.err.println("Error: Unknown argument: " + arg);
                    printUsageAndExit(1);
            }
        }

        // Validate required arguments
        if (sourcePath == null) {
            System.err.println("Error: --source is required");
            System.exit(1);
        }
        if (destPath == null) {
            System.err.println("Error: --dest is required");
            System.exit(1);
        }
        if (filters.isEmpty()) {
            System.err.println("Error: At least one --filter is required");
            System.exit(1);
        }

        // Validate source directory exists
        if (!Files.exists(sourcePath)) {
            System.err.println("Error: Source directory does not exist: " + sourcePath);
            System.exit(1);
        }
        if (!Files.isDirectory(sourcePath)) {
            System.err.println("Error: Source path is not a directory: " + sourcePath);
            System.exit(1);
        }

        return new CliArgs(sourcePath, destPath, filters, dryRun, ignoreCase);
    }

    private static boolean containsHelp(String[] args) {
        for (String arg : args) {
            if (arg.equals("--help") || arg.equals("-h")) {
                return true;
            }
        }
        return false;
    }

    private static void printUsageAndExit(int code) {
        System.out.println("Usage: java -jar file-flattener-mover.jar --source <sourceDir> --dest <destDir> " +
                "--filter <glob> [--filter <glob> ...] [--dry-run] [--ignore-case]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  --source <dir>      Source directory to scan for files (required)");
        System.out.println("  --dest <dir>        Destination directory to move files to (required)");
        System.out.println("  --filter <glob>     File pattern to match (glob format, at least one required)");
        System.out.println("  --dry-run           Show what would be moved without actually moving");
        System.out.println("  --ignore-case       Match file patterns case-insensitively");
        System.out.println("  --help              Show this help message");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  # Move all ZIP and JAR files");
        System.out.println("  java -jar file-flattener-mover.jar --source /data/incoming --dest /data/archive \\\n" +
                "       --filter *.zip --filter *.jar");
        System.out.println();
        System.out.println("  # Preview what would be moved");
        System.out.println("  java -jar file-flattener-mover.jar --source /data/incoming --dest /data/archive \\\n" +
                "       --filter *.zip --dry-run");
        System.exit(code);
    }
}
