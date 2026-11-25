package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Billing;
import com.hospital.entity.BillingDetail;
import com.hospital.entity.Patient;
import com.hospital.mapper.BillingDetailMapper;
import com.hospital.mapper.BillingMapper;
import com.hospital.mapper.PatientMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class BillingService extends ServiceImpl<BillingMapper, Billing> {

    @Resource
    private BillingDetailMapper billingDetailMapper;
    @Resource
    private PatientMapper patientMapper;

    public Page<Billing> pageList(int pageNum, int pageSize, String patientName, Integer status) {
        Page<Billing> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Billing> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(patientName)) {
            wrapper.like("patient_name", patientName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Billing> result = baseMapper.selectPage(page, wrapper);
        result.getRecords().forEach(b -> {
            QueryWrapper<BillingDetail> dw = new QueryWrapper<>();
            dw.eq("billing_id", b.getId());
            b.setDetails(billingDetailMapper.selectList(dw));
        });
        return result;
    }

    @Transactional
    public void saveBilling(Billing billing) {
        if (billing.getPatientId() == null) {
            throw new RuntimeException("请选择患者");
        }
        Patient patient = patientMapper.selectById(billing.getPatientId());
        if (patient == null) {
            throw new RuntimeException("患者不存在");
        }
        billing.setPatientName(patient.getName());

        billing.setBillNo(generateBillNo());
        BigDecimal total = BigDecimal.ZERO;
        if (billing.getDetails() != null) {
            for (BillingDetail detail : billing.getDetails()) {
                if (detail.getUnitPrice() == null) {
                    detail.setUnitPrice(detail.getPrice());
                }
                if (detail.getUnitPrice() == null) {
                    throw new RuntimeException("收费明细单价不能为空");
                }
                if (detail.getQuantity() == null || detail.getQuantity() <= 0) {
                    throw new RuntimeException("收费明细数量必须大于0");
                }
                BigDecimal amount = detail.getUnitPrice().multiply(new BigDecimal(detail.getQuantity()));
                detail.setAmount(amount);
                total = total.add(amount);
            }
        }
        billing.setTotalAmount(total);
        billing.setStatus(0);
        baseMapper.insert(billing);
        if (billing.getDetails() != null) {
            for (BillingDetail detail : billing.getDetails()) {
                detail.setBillingId(billing.getId());
                billingDetailMapper.insert(detail);
            }
        }
    }

    @Transactional
    public void pay(Long billingId, Integer payType) {
        Billing billing = baseMapper.selectById(billingId);
        if (billing == null) {
            throw new RuntimeException("账单不存在");
        }
        if (billing.getStatus() != 0) {
            throw new RuntimeException("该账单不是待支付状态");
        }
        billing.setPayType(payType);
        billing.setPaidAmount(billing.getTotalAmount());
        billing.setPayTime(LocalDateTime.now());
        billing.setStatus(1);
        baseMapper.updateById(billing);
    }

    private String generateBillNo() {
        String prefix = "BILL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<Billing> wrapper = new QueryWrapper<>();
        wrapper.likeRight("bill_no", prefix).orderByDesc("bill_no").last("LIMIT 1");
        Billing last = baseMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getBillNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }
}
