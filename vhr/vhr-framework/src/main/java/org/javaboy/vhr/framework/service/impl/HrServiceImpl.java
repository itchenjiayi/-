package org.javaboy.vhr.framework.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.RespPageBean;
import org.javaboy.vhr.framework.exception.BusinessException;
import org.javaboy.vhr.framework.mapper.HrMapper;
import org.javaboy.vhr.framework.mapper.OplogMapper;
import org.javaboy.vhr.framework.service.IHrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HrServiceImpl extends ServiceImpl<HrMapper, Hr> implements IHrService {

    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    HrMapper hrMapper;

    @Autowired
    OplogMapper oplogMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Hr hr = getOne(new QueryWrapper<Hr>().lambda().eq(Hr::getUsername, username));
        if (hr == null) {
            throw new UsernameNotFoundException("用户不存在，登录失败");
        }
        hr.setRoles(hrMapper.getHrRolesByHrId(hr.getId()));
        return hr;
    }

    @Override
    public RespPageBean getHrByPage(Integer page, Integer size, String name) {
        QueryWrapper<Hr> qw = new QueryWrapper<>();
        if (name != null && !name.trim().isEmpty()) {
            qw.and(w -> w.like("name", name).or().like("username", name));
        }
        qw.orderByAsc("id");
        Page<Hr> result = page(new Page<>(page, size), qw);
        List<Hr> records = result.getRecords();
        for (Hr hr : records) {
            hr.setPassword(null);
            hr.setRoles(hrMapper.getHrRolesByHrId(hr.getId()));
        }
        return new RespPageBean(result.getTotal(), records);
    }

    @Override
    @Oplog("新增操作员")
    public RespBean addHr(Hr hr) {
        if (hr.getUsername() == null || hr.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        long count = count(new QueryWrapper<Hr>().eq("username", hr.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在，添加失败");
        }
        String rawPassword = hr.getPassword() == null || hr.getPassword().trim().isEmpty()
                ? DEFAULT_PASSWORD : hr.getPassword();
        hr.setPassword(passwordEncoder.encode(rawPassword));
        if (hr.getEnabled() == null) {
            hr.setEnabled(true);
        }
        if (hr.getUserface() == null || hr.getUserface().trim().isEmpty()) {
            hr.setUserface("https://www.gravatar.com/avatar/?d=mp");
        }
        if (!save(hr)) {
            throw new BusinessException("添加失败");
        }
        hr.setPassword(null);
        return RespBean.ok("添加成功", hr);
    }

    @Override
    @Oplog("更新操作员")
    public RespBean updateHr(Hr hr) {
        if (hr.getId() == null) {
            throw new BusinessException("操作员 id 不能为空");
        }
        if (hr.getUsername() != null && !hr.getUsername().trim().isEmpty()) {
            long count = count(new QueryWrapper<Hr>()
                    .eq("username", hr.getUsername())
                    .ne("id", hr.getId()));
            if (count > 0) {
                throw new BusinessException("用户名已存在，更新失败");
            }
        }
        if (hr.getPassword() == null || hr.getPassword().trim().isEmpty()) {
            hr.setPassword(null);
        } else {
            hr.setPassword(passwordEncoder.encode(hr.getPassword()));
        }
        if (hr.getUserface() != null && hr.getUserface().trim().isEmpty()) {
            hr.setUserface(null);
        }
        if (!updateById(hr)) {
            throw new BusinessException("更新失败");
        }
        return RespBean.ok("更新成功");
    }

    @Override
    @Transactional
    @Oplog("删除操作员")
    public RespBean deleteHr(Integer id) {
        if (getById(id) == null) {
            throw new BusinessException("操作员不存在，删除失败");
        }
        if (oplogMapper.countOplogByHrId(id) > 0) {
            throw new BusinessException("该操作员已有操作日志，无法删除");
        }
        hrMapper.deleteHrRoles(id);
        if (!removeById(id)) {
            throw new BusinessException("删除失败");
        }
        return RespBean.ok("删除成功");
    }

    @Override
    public List<Integer> getHrRoleIds(Integer hrid) {
        return hrMapper.getHrRoleIds(hrid);
    }

    @Override
    @Transactional
    @Oplog("分配操作员角色")
    public RespBean updateHrRoles(Integer hrid, List<Integer> rids) {
        if (getById(hrid) == null) {
            throw new BusinessException("操作员不存在");
        }
        hrMapper.deleteHrRoles(hrid);
        if (rids != null) {
            for (Integer rid : rids) {
                hrMapper.insertHrRole(hrid, rid);
            }
        }
        return RespBean.ok("角色分配成功");
    }
}
