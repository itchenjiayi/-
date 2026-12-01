package org.javaboy.vhr.employee.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.javaboy.vhr.employee.entity.Nation;
import org.javaboy.vhr.employee.mapper.NationMapper;
import org.javaboy.vhr.employee.service.INationService;
import org.springframework.stereotype.Service;

@Service
public class NationServiceImpl extends ServiceImpl<NationMapper, Nation> implements INationService {
}
