package org.javaboy.vhr.framework.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.Menu;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.vo.MenuVO;
import org.javaboy.vhr.framework.entity.vo.MenuWithRole;
import org.javaboy.vhr.framework.mapper.MenuMapper;
import org.javaboy.vhr.framework.service.IMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements IMenuService {

    @Autowired
    MenuMapper menuMapper;

    @Override
    public RespBean getMenusByHrId() {
        Hr principal = (Hr) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<MenuVO> menus = menuMapper.getMenusByHrId(principal.getId());
        return menus != null && !menus.isEmpty() ? RespBean.ok("加载成功", menus) : RespBean.error("未加载到菜单数据");
    }

    @Override
    public List<MenuWithRole> getAllMenusWithRole() {
        return menuMapper.getAllMenusWithRole();
    }
}
