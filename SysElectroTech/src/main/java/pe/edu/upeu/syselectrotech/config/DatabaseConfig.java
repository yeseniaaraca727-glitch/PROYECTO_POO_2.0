package pe.edu.upeu.syselectrotech.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConfig {

    private static HikariDataSource dataSource;

    private DatabaseConfig() {}

    public static synchronized void init() {
        if (dataSource != null && !dataSource.isClosed()) return;

        Properties props = loadProperties("application.properties");

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setDriverClassName(props.getProperty("db.driver", "org.h2.Driver"));
        config.setUsername(props.getProperty("db.username", "sa"));
        config.setPassword(props.getProperty("db.password", ""));
        config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "5")));
        config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minimumIdle", "1")));
        config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
        config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
        config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
        config.setPoolName("SysElectroTechPool");

        dataSource = new HikariDataSource(config);
        System.out.println(">>> Pool HikariCP iniciado: " + props.getProperty("db.url"));

        boolean ddlAuto = Boolean.parseBoolean(props.getProperty("db.ddl.auto", "true"));
        if (ddlAuto) {
            String script = props.getProperty("db.ddl.script", "schema_et.sql");
            runDdlScript(script);
        }
    }

    public static DataSource getDataSource() {
        if (dataSource == null || dataSource.isClosed()) init();
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private static Properties loadProperties(String filename) {
        Properties props = new Properties();
        try (InputStream is = DatabaseConfig.class.getClassLoader().getResourceAsStream(filename)) {
            if (is == null) throw new RuntimeException("No se encontro " + filename + " en classpath");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo " + filename, e);
        }
        return props;
    }

    private static void runDdlScript(String scriptName) {
        System.out.println(">>> Ejecutando DDL: " + scriptName);
        try (InputStream is = DatabaseConfig.class.getClassLoader().getResourceAsStream(scriptName)) {
            if (is == null) {
                System.out.println(">>> ADVERTENCIA: script " + scriptName + " no encontrado");
                return;
            }

            // Leer con UTF-8 explícito
            String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            String[] statements = sql.split(";");

            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {

                int ok = 0, skip = 0, error = 0;
                for (String raw : statements) {
                    // Limpiar líneas de comentario y espacios
                    StringBuilder sb = new StringBuilder();
                    for (String line : raw.split("\n")) {
                        String trimmed = line.trim();
                        if (!trimmed.startsWith("--") && !trimmed.isEmpty()) {
                            sb.append(trimmed).append(" ");
                        }
                    }
                    String s = sb.toString().trim();
                    if (s.isEmpty()) continue;

                    try {
                        stmt.execute(s);
                        ok++;
                        // Log especial para inserciones de datos
                        if (s.toUpperCase().startsWith("MERGE") || s.toUpperCase().startsWith("INSERT")) {
                            System.out.println(">>> DDL OK: " + s.substring(0, Math.min(70, s.length())));
                        }
                    } catch (SQLException e) {
                        String msg = e.getMessage() != null ? e.getMessage() : "";
                        // Ignorar: tabla ya existe, constraint ya existe, clave duplicada
                        if (msg.contains("already exists") || msg.contains("Duplicate")
                                || e.getErrorCode() == 23001 || e.getErrorCode() == 23505
                                || msg.contains("Unique index") || msg.contains("PRIMARY")) {
                            skip++;
                        } else {
                            // Error real — mostrar completo
                            error++;
                            System.err.println(">>> DDL ERROR [" + e.getErrorCode() + "]: " + msg);
                            System.err.println("    SQL: " + s.substring(0, Math.min(100, s.length())));
                        }
                    }
                }
                System.out.println(">>> DDL completado: " + ok + " ejecutadas, " + skip + " omitidas, " + error + " errores");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error ejecutando DDL: " + scriptName, e);
        }
    }
}
