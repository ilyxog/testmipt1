import java.nio.file.Path;

public class PathValidator {
    public static Path resolveSafe(Path baseDir, String relativeFile) {
        if (baseDir == null || relativeFile == null || relativeFile.isEmpty()) {
            return null;
        }

        Path normalizedBase = baseDir.toAbsolutePath().normalize();
        Path resolved = baseDir.resolve(relativeFile).normalize().toAbsolutePath().normalize();

        if (!resolved.startsWith(normalizedBase)) {
            return null;
        }

        return resolved;
    }

    public static void main(String[] args) {
        Path base = Path.of("workspace", "reports").toAbsolutePath().normalize();
        System.out.println(resolveSafe(base, "2026/q1.txt"));
        System.out.println(resolveSafe(base, "../../etc/passwd"));
    }
}
