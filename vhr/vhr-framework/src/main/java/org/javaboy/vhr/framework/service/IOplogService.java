package org.javaboy.vhr.framework.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.javaboy.vhr.framework.entity.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;

/**
 * <p>
 *  服务类
 * </p>
 *
 */
public interface IOplogService extends IService<Oplog> {

    /** 分页查询操作日志，可按操作内容模糊搜索 */
    RespPageBean getOplogByPage(Integer page, Integer size, String operate);

    /** 删除单条日志 */
    RespBean deleteOplogById(Integer id);
}
