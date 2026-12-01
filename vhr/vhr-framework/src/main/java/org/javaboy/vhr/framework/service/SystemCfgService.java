package org.javaboy.vhr.framework.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统配置：当前项目没有 sys_config 表，配置放在内存中，重启后恢复默认值。
 * 这样既能把 /system/cfg 页面跑通，又不会擅自改动数据库结构。
 */
@Service
public class SystemCfgService {

    private final Map<String, String> config = new ConcurrentHashMap<>();

    public SystemCfgService() {
        reset();
    }

    public Map<String, String> getConfig() {
        return new LinkedHashMap<>(config);
    }

    public void updateConfig(Map<String, String> values) {
        if (values == null) {
            return;
        }
        values.forEach((key, value) -> {
            if (key != null && value != null) {
                config.put(key, value);
            }
        });
    }

    public void reset() {
        config.clear();
        config.put("systemName", "vhr 人力资源管理系统");
        config.put("company", "javaboy");
        config.put("version", "0.0.2");
        config.put("pageSize", "10");
        config.put("theme", "light");
        config.put("backupKeepDays", "30");
    }

    public Map<String, Object> getSystemInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("osName", System.getProperty("os.name"));
        info.put("osArch", System.getProperty("os.arch"));
        info.put("userDir", System.getProperty("user.dir"));
        info.put("serverTime", LocalDateTime.now());
        info.put("config", getConfig());
        return info;
    }
}
