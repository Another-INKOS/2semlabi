import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class FileSystemTask {

    public static void main(String[] args) throws IOException {
        String surname = "Ivanov";
        String name    = "Ivan.txt";

        Path root = Paths.get(surname);

        Files.createDirectories(root);

        Path mainFile = root.resolve(name);
        if (!Files.exists(mainFile)) {
            Files.writeString(mainFile, "Это файл " + name);
        }

        // 3. Создаём вложенные директории dir1/dir2/dir3
        Path dir1 = root.resolve("dir1");
        Path dir2 = dir1.resolve("dir2");
        Path dir3 = dir2.resolve("dir3");
        Files.createDirectories(dir3);
        Path copiedFile = dir3.resolve(name);
        Files.copy(mainFile, copiedFile, StandardCopyOption.REPLACE_EXISTING);

        Path file1 = dir1.resolve("file1");
        if (!Files.exists(file1)) {
            Files.writeString(file1, "Содержимое file1");
        }

        Path file2 = dir2.resolve("file2");
        if (!Files.exists(file2)) {
            Files.writeString(file2, "Содержимое file2");
        }

        System.out.println("=== Обход директории " + surname + " ===");
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted()
                .forEach(p -> {
                    String prefix = Files.isDirectory(p) ? "D: " : "F: ";
                    System.out.println(prefix + root.relativize(p));
                });
        }

        System.out.println("\n=== Удаление " + dir1 + " ===");
        if (Files.exists(dir1)) {
            List<Path> toDelete = new ArrayList<>();
            try (Stream<Path> walk = Files.walk(dir1)) {
                walk.sorted(Comparator.reverseOrder())
                    .forEach(toDelete::add);
            }
            for (Path p : toDelete) {
                Files.delete(p);
            }
            System.out.println("Директория dir1 успешно удалена.");
        }

        System.out.println("\n=== Обход после удаления dir1 ===");
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted()
                .forEach(p -> {
                    String prefix = Files.isDirectory(p) ? "D: " : "F: ";
                    System.out.println(prefix + root.relativize(p));
                });
        }
    }
}