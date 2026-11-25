package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Patient;
import com.hospital.mapper.PatientMapper;
import org.springframework.stereotype.Service;

@Service
public class PatientService extends ServiceImpl<PatientMapper, Patient> {

    public Page<Patient> pageList(int pageNum, int pageSize, String name, String phone) {
        Page<Patient> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Patient> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like("name", name);
        }
        if (StrUtil.isNotBlank(phone)) {
            wrapper.like("phone", phone);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(page, wrapper);
    }
}
