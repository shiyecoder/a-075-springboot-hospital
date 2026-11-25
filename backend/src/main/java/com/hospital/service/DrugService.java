package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Drug;
import com.hospital.entity.DrugInbound;
import com.hospital.mapper.DrugInboundMapper;
import com.hospital.mapper.DrugMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class DrugService extends ServiceImpl<DrugMapper, Drug> {

    @Resource
    private DrugInboundMapper drugInboundMapper;

    public Page<Drug> pageList(int pageNum, int pageSize, String name, String category) {
        Page<Drug> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Drug> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(name)) {
            wrapper.like("name", name);
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq("category", category);
        }
        wrapper.orderByDesc("create_time");
        return baseMapper.selectPage(page, wrapper);
    }

    @Transactional
    public void inbound(DrugInbound inbound) {
        if (inbound.getDrugId() == null) {
            throw new RuntimeException("请选择药品");
        }
        if (inbound.getQuantity() == null || inbound.getQuantity() <= 0) {
            throw new RuntimeException("入库数量必须大于0");
        }

        Drug drug = baseMapper.selectById(inbound.getDrugId());
        if (drug == null) {
            throw new RuntimeException("药品不存在");
        }

        if (inbound.getUnitPrice() == null) {
            inbound.setUnitPrice(inbound.getPurchasePrice());
        }
        if (inbound.getUnitPrice() == null) {
            inbound.setUnitPrice(drug.getPurchasePrice());
        }
        if (inbound.getUnitPrice() == null) {
            throw new RuntimeException("请输入进价");
        }

        inbound.setInboundNo(generateInboundNo());
        if (StrUtil.isBlank(inbound.getDrugName())) {
            inbound.setDrugName(drug.getName());
        }
        inbound.setTotalAmount(inbound.getUnitPrice().multiply(new BigDecimal(inbound.getQuantity())));
        drugInboundMapper.insert(inbound);

        // 更新库存
        drug.setStock(drug.getStock() + inbound.getQuantity());
        baseMapper.updateById(drug);
    }

    public Page<DrugInbound> inboundPageList(int pageNum, int pageSize, String drugName) {
        Page<DrugInbound> page = new Page<>(pageNum, pageSize);
        QueryWrapper<DrugInbound> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(drugName)) {
            wrapper.like("drug_name", drugName);
        }
        wrapper.orderByDesc("create_time");
        return drugInboundMapper.selectPage(page, wrapper);
    }

    private String generateInboundNo() {
        String prefix = "IN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<DrugInbound> wrapper = new QueryWrapper<>();
        wrapper.likeRight("inbound_no", prefix).orderByDesc("inbound_no").last("LIMIT 1");
        DrugInbound last = drugInboundMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getInboundNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }
}
