package net.outmoded.outmodedEngine.config;

import net.outmoded.outmodedEngine.Co;
import net.outmoded.outmodedEngine.defaultformats.blockbench.BBModelTemplate;
import net.outmoded.outmodedEngine.template.ModelTemplateManager;
import org.bukkit.NamespacedKey;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModelLoaderUtil {
    public static int RECURSION_LIMIT = 5; // number of sub files in can scan


    public static void loadModelRecursive(Path path, int depth){
        depth++;
        if (depth >= RECURSION_LIMIT)
            throw new IllegalArgumentException("max file nesting of "+depth+" exceeded");

        if (Files.isDirectory(path)){
            try (Stream<Path> stream = Files.list(path)) {
                int finalDepth = depth;

                stream.forEach(path1 -> {
                    loadModelRecursive(path1, finalDepth);
                });

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return;
        }

        if (!path.getFileName().toString().endsWith(".json")){
            return;
        }

        try {
            InputStream inputStream = Files.newInputStream(path);
            String json = readFromInputStream(inputStream);
            NamespacedKey key = new NamespacedKey("outmoded_engine", removeFileExtension(path.getFileName().toString(), false));
            BBModelTemplate template = new BBModelTemplate(json, key);

            ModelTemplateManager.getInstance().registerModelTemplate(key, template);
            Co.warnD("loaded model: "+path.getFileName().toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // stolen for baeldung
    private static String readFromInputStream(InputStream inputStream)
            throws IOException {
        StringBuilder resultStringBuilder = new StringBuilder();
        try (BufferedReader br
                     = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = br.readLine()) != null) {
                resultStringBuilder.append(line).append("\n");
            }
        }
        return resultStringBuilder.toString();
    }

    // stolen for baeldung
    public static String removeFileExtension(String filename, boolean removeAllExtensions) {
        if (filename == null || filename.isEmpty()) {
            return filename;
        }

        String extPattern = "(?<!^)[.]" + (removeAllExtensions ? ".*" : "[^.]*$");
        return filename.replaceAll(extPattern, "");
    }

}
