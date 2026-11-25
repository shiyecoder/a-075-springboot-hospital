package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.DrugOutbound;
import com.hospital.mapper.DrugOutboundMapper;
import org.springframework.stereotype.Service;

@Service
public class DrugOutboundService extends ServiceImpl<DrugOutboundMapper, DrugOutbound> {

    public Page<DrugOutbound> pageList(int pageNum, int pageSize, String drugName, String patientName) {
        Page<DrugOutbound> page = new Page<>(pageNum, pageSize);
        QueryWrapper<DrugOutbound> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(drugName)) {
            wrapper.like("drug_name", drugName);
        }
        if (StrUtil.isNotBlank(patientName)) {
            wrapper.like("patient_name", patientName);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(page, wrapper);
    }
}
