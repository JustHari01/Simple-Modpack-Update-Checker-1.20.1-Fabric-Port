package de.hysky;

import com.sun.net.httpserver.HttpServer;
import de.hysky.config.ConfigManager;
import de.hysky.utils.HttpUtils;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BackportChecks {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var initial = ConfigManager.loadConfig();
        check(initial.configVersion == 2, "default config version");
        Path config = Path.of("config/simple-modpack-update-checker.json");
        check(Files.exists(config), "default config written");
        Files.move(config, Path.of("config/default-snapshot.json"));
        Files.writeString(Path.of("config/simple-modpack-update-checker.txt"), "3.3.3\nKmiWHzQ4\n");
        var migrated = ConfigManager.loadConfig();
        check("3.3.3".equals(migrated.localVersion), "legacy version migrated");
        check("KmiWHzQ4".equals(migrated.identifier), "legacy identifier migrated");
        check(Files.exists(Path.of("config/simple-modpack-update-checker.txt.backup")), "legacy backup saved");
        check("3.3.3".equals(ConfigManager.loadConfig().localVersion), "JSON config reloaded");

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/version", exchange -> {
            byte[] data = "version = \"4.0.0\"\n".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, data.length);
            try (var out = exchange.getResponseBody()) { out.write(data); }
        });
        server.createContext("/error", exchange -> {
            exchange.sendResponseHeaders(503, -1);
            exchange.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            check(HttpUtils.sendGetRequest(base + "/version").contains("4.0.0"), "HTTP response read");
            try {
                HttpUtils.sendGetRequest(base + "/error");
                throw new AssertionError("HTTP failure not reported");
            } catch (IOException expected) {
                check(expected.getMessage().contains("503"), "HTTP status preserved");
            }
        } finally {
            server.stop(0);
        }
        System.out.println("PASS: default config, migration, reload, HTTP success and HTTP error");
    }
}
