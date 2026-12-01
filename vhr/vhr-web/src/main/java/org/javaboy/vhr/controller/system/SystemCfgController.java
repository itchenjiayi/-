package org.javaboy.vhr.controller.system;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.service.SystemCfgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统配置，对应菜单 /system/cfg。
 */
@RestController
@RequestMapping("/system/cfg")
public class SystemCfgController {

    @Autowired
    SystemCfgService systemCfgService;

    /** 查询系统信息 + 当前配置 */
    @GetMapping
    public RespBean getSystemCfg() {
        return RespBean.ok(null, systemCfgService.getSystemInfo());
    }

    /** 保存系统配置（内存保存，重启后恢复默认值） */
    @PutMapping
    public RespBean updateSystemCfg(@RequestBody Map<String, String> config) {
        systemCfgService.updateConfig(config);
        return RespBean.ok("保存成功");
    }

    /** 恢复默认配置 */
    @PostMapping("/reset")
    public RespBean resetSystemCfg() {
        systemCfgService.reset();
        return RespBean.ok("已恢复默认配置");
    }
}
