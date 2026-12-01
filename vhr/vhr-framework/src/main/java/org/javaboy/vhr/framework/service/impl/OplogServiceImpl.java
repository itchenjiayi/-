package org.javaboy.vhr.framework.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.entity.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.framework.mapper.OplogMapper;
import org.javaboy.vhr.framework.service.IOplogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class OplogServiceImpl extends ServiceImpl<OplogMapper, Oplog> implements IOplogService {

    @Override
    public RespPageBean getOplogByPage(Integer page, Integer size, String operate) {
        IPage<Oplog> result = baseMapper.getOplogByPage(new Page<>(page, size), operate);
        List<Oplog> records = result.getRecords();
        return new RespPageBean(result.getTotal(), records);
    }

    @Override
    @Transactional
    public RespBean deleteOplogById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("日志不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
