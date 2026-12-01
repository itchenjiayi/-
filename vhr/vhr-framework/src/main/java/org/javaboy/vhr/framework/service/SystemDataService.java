package org.javaboy.vhr.framework.service;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.service.cache.EvictAllDictionaries;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 系统数据维护：数据库备份、恢复、初始化。
 *
 * 备份/恢复通过 MySQL 自带的 mysqldump / mysql 命令行完成，
 * 路径和命令都可以在 application.yaml 里配置（vhr.mysqldump / vhr.mysql）。
 */
@Service
public class SystemDataService {

    private static final Pattern URL_PATTERN =
            Pattern.compile("jdbc:mysql://([^:/?]+)(?::(\\d+))?/([^?]+).*");

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${vhr.backup-dir:./backup}")
    private String backupDir;

    @Value("${vhr.mysqldump:mysqldump}")
    private String mysqldump;

    @Value("${vhr.mysql:mysql}")
    private String mysql;

    @Value("${vhr.init-script:}")
    private String initScript;

    private final JdbcTemplate jdbcTemplate;

    public SystemDataService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** 列出备份目录下的 .sql 文件 */
    public List<Map<String, Object>> listBackups() {
        Path dir = backupPath();
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(path -> path.getFileName().toString().toLowerCase().endsWith(".sql"))
                    .sorted(Comparator.comparing((Path path) -> path.getFileName().toString()).reversed())
                    .map(path -> {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("fileName", path.getFileName().toString());
                        item.put("size", safeSize(path));
                        item.put("lastModified", safeLastModified(path));
                        return item;
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new IllegalStateException("读取备份目录失败：" + dir, e);
        }
    }

    /** 生成一次完整备份 */
    public RespBean backup() {
        Path dir = backupPath();
        String fileName = "vhr_" + database() + "_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        Path file = dir.resolve(fileName).toAbsolutePath().normalize();

        List<String> command = new ArrayList<>();
        command.add(mysqldump);
        command.add("--host=" + host());
        command.add("--port=" + port());
        command.add("--user=" + username);
        command.add("--default-character-set=utf8mb4");
        command.add("--single-transaction");
        command.add("--routines");
        command.add("--result-file=" + file);
        command.add(database());

        ProcessResult result = run(command, null);
        if (result.exitCode == 0 && Files.exists(file)) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("fileName", fileName);
            data.put("size", safeSize(file));
            return RespBean.ok("备份成功", data);
        }
        return RespBean.error("备份失败：" + result.output);
    }

    /** 用备份文件恢复数据库（会覆盖现有数据） */
    @EvictAllDictionaries
    public RespBean restore(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return RespBean.error("备份文件名不能为空");
        }
        try {
            Path dir = backupPath().toRealPath();
            Path file = dir.resolve(fileName).normalize();
            if (!Files.exists(file)) {
                return RespBean.error("备份文件不存在：" + fileName);
            }
            Path realFile = file.toRealPath();
            if (!realFile.startsWith(dir) || !Files.isRegularFile(realFile)) {
                return RespBean.error("备份文件不存在：" + fileName);
            }
            return importSql(realFile, "恢复");
        } catch (IOException e) {
            return RespBean.error("备份文件不可读：" + fileName);
        }
    }

    /** 按配置的初始化脚本重新导入数据库（会覆盖现有数据） */
    @EvictAllDictionaries
    public RespBean init() {
        if (initScript == null || initScript.trim().isEmpty()) {
            return RespBean.error("未配置初始化脚本，请设置 vhr.init-script");
        }
        try {
            Path file = Paths.get(initScript).toAbsolutePath().normalize().toRealPath();
            if (!Files.isRegularFile(file)) {
                return RespBean.error("初始化脚本不存在：" + file);
            }
            return importSql(file, "初始化");
        } catch (IOException e) {
            return RespBean.error("初始化脚本不存在：" + initScript);
        }
    }

    /** 数据库状态：各关键表的行数，用于判断是否已经初始化 */
    public Map<String, Object> getDatabaseStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("database", database());
        status.put("host", host());
        status.put("port", port());

        List<String> tables = Arrays.asList(
                "hr", "employee", "department", "menu", "salary",
                "employeetrain", "employeeremove", "adjustsalary");
        for (String table : tables) {
            try {
                Long count = jdbcTemplate.queryForObject("select count(*) from " + table, Long.class);
                status.put(table, count == null ? 0L : count);
            } catch (Exception e) {
                status.put(table, -1);
            }
        }

        Object employeeCount = status.get("employee");
        status.put("initialized", employeeCount instanceof Number && ((Number) employeeCount).longValue() > 0);
        return status;
    }

    private RespBean importSql(Path file, String action) {
        List<String> command = new ArrayList<>();
        command.add(mysql);
        command.add("--host=" + host());
        command.add("--port=" + port());
        command.add("--user=" + username);
        command.add("--default-character-set=utf8mb4");
        command.add(database());

        ProcessResult result = run(command, file.toFile());
        if (result.exitCode == 0) {
            return RespBean.ok(action + "成功");
        }
        return RespBean.error(action + "失败：" + result.output);
    }

    private ProcessResult run(List<String> command, File inputFile) {
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            if (password != null && !password.isEmpty()) {
                builder.environment().put("MYSQL_PWD", password);
            }
            if (inputFile != null) {
                builder.redirectInput(ProcessBuilder.Redirect.from(inputFile));
            }
            Process process = builder.start();
            String output;
            try (InputStream inputStream = process.getInputStream()) {
                output = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            int exitCode = process.waitFor();
            return new ProcessResult(exitCode, output);
        } catch (IOException e) {
            return new ProcessResult(-1, "无法执行命令 " + command.get(0) + "：" + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ProcessResult(-1, "命令执行被中断：" + e.getMessage());
        }
    }

    private Path backupPath() {
        Path dir = Paths.get(backupDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("创建备份目录失败：" + dir, e);
        }
        return dir;
    }

    private long safeSize(Path path) {
        try {
            return Files.size(path);
        } catch (IOException e) {
            return 0L;
        }
    }

    private String safeLastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toString();
        } catch (IOException e) {
            return "";
        }
    }

    private String host() {
        return matcher().group(1);
    }

    private String port() {
        String port = matcher().group(2);
        return port == null ? "3306" : port;
    }

    private String database() {
        return matcher().group(3);
    }

    private Matcher matcher() {
        Matcher matcher = URL_PATTERN.matcher(datasourceUrl == null ? "" : datasourceUrl);
        if (!matcher.matches()) {
            throw new IllegalStateException("无法解析数据源 URL：" + datasourceUrl);
        }
        return matcher;
    }

    private static class ProcessResult {
        private final int exitCode;
        private final String output;

        private ProcessResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output == null ? "" : output.trim();
        }
    }
}
