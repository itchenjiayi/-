package org.javaboy.vhr.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.system.entity.Joblevel;
import org.javaboy.vhr.system.mapper.JoblevelMapper;
import org.javaboy.vhr.system.service.IJoblevelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class JoblevelServiceImpl extends ServiceImpl<JoblevelMapper, Joblevel> implements IJoblevelService {

    @Override
    @Transactional
    @Oplog("新增职称")
    public RespBean addJoblevel(Joblevel joblevel) {
        if (joblevel.getName() == null || joblevel.getName().trim().isEmpty()) {
            throw new BusinessException("职称名称不能为空");
        }
        if (count(new QueryWrapper<Joblevel>().eq("name", joblevel.getName())) > 0) {
            throw new BusinessException("职称名称重复，添加失败");
        }
        if (joblevel.getCreateDate() == null) {
            joblevel.setCreateDate(LocalDateTime.now());
        }
        if (joblevel.getEnabled() == null) {
            joblevel.setEnabled(true);
        }
        if (!save(joblevel)) {
            throw new BusinessException("添加失败");
        }
        return RespBean.ok("添加成功");
    }

    @Override
    @Transactional
    @Oplog("更新职称")
    public RespBean updateJoblevel(Joblevel joblevel) {
        if (joblevel.getId() == null) {
            throw new BusinessException("职称 id 不能为空");
        }
        if (joblevel.getName() != null && !joblevel.getName().trim().isEmpty()
                && count(new QueryWrapper<Joblevel>()
                        .eq("name", joblevel.getName())
                        .ne("id", joblevel.getId())) > 0) {
            throw new BusinessException("职称名称重复，更新失败");
        }
        if (!updateById(joblevel)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除职称")
    public RespBean deleteJoblevelById(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("数据不存在，删除失败");
        }
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }
}
