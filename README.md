# File Flattener and Mover

A Java utility to recursively scan a directory and move files matching specified patterns to a destination directory, flattening the directory structure.

## Features

- Recursively scans source directory for files matching glob patterns
- Moves files to destination directory with a flat structure (no subdirectories)
- Compares last modified times and only moves newer files
- Supports multiple glob patterns (e.g., `*.zip`, `*.jar`)
- Case-sensitive or case-insensitive pattern matching
- Dry-run mode to preview operations
- Cross-filesystem support (falls back to copy+delete when atomic move isn't possible)

## Building

```bash
mvn -q -DskipTests package
```

This will create a runnable JAR file in the `target` directory.

## Usage

```bash
java -jar target/file-flattener-mover-1.0.0-shaded.jar \
  --source <sourceDir> \
  --dest <destDir> \
  --filter <glob> [--filter <glob> ...] \
  [--dry-run] [--ignore-case]
```

### Required Arguments

- `--source <dir>`: Source directory to scan for files
- `--dest <dir>`: Destination directory for moved files
- `--filter <glob>`: File pattern to match (glob format, can be specified multiple times)

### Optional Arguments

- `--dry-run`: Show what would be moved without actually moving
- `--ignore-case`: Match file patterns case-insensitively
- `--help`: Show help message

### Examples

Move all ZIP and JAR files:
```bash
java -jar target/file-flattener-mover-1.0.0-shaded.jar \
  --source /data/incoming \
  --dest /data/archive \
  --filter *.zip --filter *.jar
```

Preview what would be moved:
```bash
java -jar target/file-flattener-mover-1.0.0-shaded.jar \
  --source /data/incoming \
  --dest /data/archive \
  --filter *.zip --dry-run
```

Case-insensitive matching:
```bash
java -jar target/file-flattener-mover-1.0.0-shaded.jar \
  --source /data/incoming \
  --dest /data/archive \
  --filter *.ZIP --ignore-case
```

## Helper Scripts

The project includes helper scripts in the `bin` directory:

- `run-mover.sh` (Unix/Linux/macOS)
- `run-mover.bat` (Windows)

Make the shell script executable:
```bash
chmod +x bin/run-mover.sh
```

Then you can run it as:
```bash
./bin/run-mover.sh --source /data/incoming --dest /data/archive --filter *.zip
```

## Exit Codes

- 0: Success (all operations completed without errors)
- 1: Error (missing arguments, invalid paths, or file operation failures)
