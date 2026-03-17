package com.example.tariff;

import java.io.InputStream;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

/**
 * Simple configuration manager that loads the YAML file located at src/main/resources/application.yml.
 * It provides host, port and logFile path.
 */
public class ConfigManager {
    private String host = "localhost";
    private int port = 8081;
    private String logFile = "logs/tariff.log";

    @SuppressWarnings("unchecked")
    public ConfigManager() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.yml")) {
            if (in != null) {
                Yaml yaml = new Yaml();
                Map<String, Object> data = yaml.load(in);
                if (data != null) {
                    Object h = data.get("host");
                    if (h instanceof String) {
                        host = (String) h;
                    }
                    Object p = data.get("port");
                    if (p instanceof Number) {
                        port = ((Number) p).intValue();
                    }
                    Object l = data.get("logFile");
                    if (l instanceof String) {
                        logFile = (String) l;
                    }
                }
            }
        } catch (Exception e) {
            // If any error occurs, keep defaults and log later via SLF4J.
        }
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getLogFile() {
        return logFile;
    }
}
