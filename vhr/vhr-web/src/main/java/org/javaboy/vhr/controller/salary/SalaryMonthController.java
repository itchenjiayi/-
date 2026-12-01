package org.javaboy.vhr.controller.salary;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.salary.service.IEmpsalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 月末处理，对应菜单 /salary/month。
 *
 * 当前数据库没有“月度工资明细表”，因此这里按现有 salary / empsalary 账套实时汇总，
 * 返回应发、养老、医疗、公积金、实发等统计结果，不落库。
 */
@RestController
@RequestMapping("/salary/month")
public class SalaryMonthController {

    @Autowired
    IEmpsalaryService empsalaryService;

    /** 查询当前月末汇总（不落库） */
    @GetMapping
    public RespBean getMonthSummary() {
        return RespBean.ok(null, empsalaryService.getMonthSummary());
    }

    /** 执行月末处理：实时汇总当前工资账套并返回结果 */
    @PostMapping
    public RespBean processMonth(@RequestParam(required = false) String month) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("month", month);
        result.put("summary", empsalaryService.getMonthSummary());
        result.put("message", "月末处理完成（按当前工资账套实时汇总，未生成月度明细）");
        return RespBean.ok("月末处理完成", result);
    }
}
