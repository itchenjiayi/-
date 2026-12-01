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
 * 数据备份与恢复，对应菜单 /system/data。
 */
@RestController
@RequestMapping("/system/data")
public class SystemDataController {

    @Autowired
    SystemDataService systemDataService;

    @Autowired
    AdminGuard adminGuard;

    /** 查询备份文件列表 */
    @GetMapping("/backups")
    public RespBean listBackups() {
        return RespBean.ok(null, systemDataService.listBackups());
    }

    /** 立即备份数据库 */
    @PostMapping("/backup")
    public RespBean backup() {
        adminGuard.requireAdmin();
        return systemDataService.backup();
    }

    /** 用指定备份文件恢复数据库，需要 confirm=true */
    @PostMapping("/restore")
    public RespBean restore(@RequestParam String fileName,
                            @RequestParam(defaultValue = "false") boolean confirm) {
        adminGuard.requireAdmin();
        if (!confirm) {
            return RespBean.error("恢复会覆盖现有数据，请传 confirm=true 确认");
        }
        return systemDataService.restore(fileName);
    }
}
