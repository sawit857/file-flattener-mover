package com.summitthai.commons.filemover;

public class Main {
    public static void main(String[] args) {
        try {
            // Parse command line arguments
            CliArgs cliArgs = CliArgs.parse(args);
            
            // Create and run the file mover
            FileMover mover = new FileMover(cliArgs);
            mover.run();
            
            // Set exit code based on whether any files failed
            System.exit(mover.getFilesFailed() > 0 ? 1 : 0);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
