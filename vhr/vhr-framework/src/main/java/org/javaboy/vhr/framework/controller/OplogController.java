package org.javaboy.vhr.framework.controller;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.service.IOplogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志管理。
 * 类前缀 /system/log 与 menu.url 的 /system/log/** 对应，仅系统管理员可用。
 */
@RestController
@RequestMapping("/system/log")
public class OplogController {

    @Autowired
    IOplogService oplogService;

    /** 分页查询操作日志，可按操作内容模糊搜索 */
    @GetMapping
    public RespPageBean getOplogByPage(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String operate) {
        return oplogService.getOplogByPage(page, size, operate);
    }

    /** 删除单条日志 */
    @DeleteMapping("/{id}")
    public RespBean deleteOplogById(@PathVariable Integer id) {
        return oplogService.deleteOplogById(id);
    }
}
