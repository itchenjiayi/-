package org.javaboy.vhr.system.service;

import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.system.entity.Joblevel;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IJoblevelService extends IService<Joblevel> {

    RespBean addJoblevel(Joblevel joblevel);

    RespBean updateJoblevel(Joblevel joblevel);

    RespBean deleteJoblevelById(Integer id);
}
