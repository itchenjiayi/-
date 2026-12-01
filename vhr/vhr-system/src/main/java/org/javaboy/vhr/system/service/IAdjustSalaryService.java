package org.javaboy.vhr.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.system.entity.AdjustSalary;

public interface IAdjustSalaryService extends IService<AdjustSalary> {

    RespPageBean getAdjustSalaryByPage(Integer page, Integer size, Integer eid, String name);

    RespBean addAdjustSalary(AdjustSalary adjustSalary);

    RespBean updateAdjustSalary(AdjustSalary adjustSalary);

    RespBean deleteAdjustSalaryById(Integer id);
}
