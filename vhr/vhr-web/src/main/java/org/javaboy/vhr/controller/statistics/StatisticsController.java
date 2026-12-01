package org.javaboy.vhr.controller.statistics;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.statistics.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计模块接口。
 *
 * 菜单表里的 URL 前缀：
 *   /statistics/all/**          综合信息统计
 *   /statistics/score/**        员工积分统计
 *   /statistics/personnel/**    人事信息统计
 *   /statistics/recored/**      人事记录统计（菜单表里是 recored，拼写保留兼容）
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    StatisticsService statisticsService;

    @GetMapping("/all")
    public RespBean getAllStatistics() {
        return RespBean.ok(null, statisticsService.getAllStatistics());
    }

    @GetMapping("/score")
    public RespBean getScoreStatistics() {
        return RespBean.ok(null, statisticsService.getScoreStatistics());
    }

    @GetMapping("/personnel")
    public RespBean getPersonnelStatistics() {
        return RespBean.ok(null, statisticsService.getPersonnelStatistics());
    }

    @GetMapping({"/record", "/recored"})
    public RespBean getRecordStatistics() {
        return RespBean.ok(null, statisticsService.getRecordStatistics());
    }
}
