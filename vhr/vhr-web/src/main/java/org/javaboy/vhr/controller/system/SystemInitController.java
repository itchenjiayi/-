package org.javaboy.vhr.controller.system;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.security.AdminGuard;
import org.javaboy.vhr.framework.service.SystemDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统初始化，对应菜单 /system/init。
 */
@RestController
@RequestMapping("/system/init")
public class SystemInitController {

    @Autowired
    SystemDataService systemDataService;

    @Autowired
    AdminGuard adminGuard;

    /** 查询数据库状态：关键表行数、是否已初始化 */
    @GetMapping("/status")
    public RespBean status() {
        return RespBean.ok(null, systemDataService.getDatabaseStatus());
    }

    /** 按配置的初始化脚本重新导入数据库，需要 confirm=true */
    @PostMapping
    public RespBean init(@RequestParam(defaultValue = "false") boolean confirm) {
        adminGuard.requireAdmin();
        if (!confirm) {
            return RespBean.error("初始化会重新导入数据库脚本，请传 confirm=true 确认");
        }
        return systemDataService.init();
    }
}
