package com.hospital.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.Drug;
import com.hospital.entity.DrugInbound;
import com.hospital.entity.DrugOutbound;
import com.hospital.entity.Patient;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionDetail;
import com.hospital.entity.SysUser;
import com.hospital.mapper.DrugMapper;
import com.hospital.mapper.DrugOutboundMapper;
import com.hospital.mapper.PatientMapper;
import com.hospital.mapper.PrescriptionDetailMapper;
import com.hospital.mapper.PrescriptionMapper;
import com.hospital.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PrescriptionService extends ServiceImpl<PrescriptionMapper, Prescription> {

    @Resource
    private PrescriptionDetailMapper prescriptionDetailMapper;
    @Resource
    private DrugMapper drugMapper;
    @Resource
    private DrugOutboundMapper drugOutboundMapper;
    @Resource
    private PatientMapper patientMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    public Page<Prescription> pageList(int pageNum, int pageSize, String patientName, Integer status) {
        Page<Prescription> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Prescription> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(patientName)) {
            wrapper.like("patient_name", patientName);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Prescription> result = baseMapper.selectPage(page, wrapper);
        result.getRecords().forEach(p -> {
            QueryWrapper<PrescriptionDetail> dw = new QueryWrapper<>();
            dw.eq("prescription_id", p.getId());
            p.setDetails(prescriptionDetailMapper.selectList(dw));
        });
        return result;
    }

    @Transactional
    public void savePrescription(Prescription prescription) {
        prescription.setPrescriptionNo(generatePrescriptionNo());
        fillRelatedFields(prescription);
        // 计算总金额
        BigDecimal total = BigDecimal.ZERO;
        if (prescription.getDetails() != null) {
            for (PrescriptionDetail detail : prescription.getDetails()) {
                BigDecimal amount = detail.getUnitPrice().multiply(new BigDecimal(detail.getQuantity()));
                detail.setAmount(amount);
                total = total.add(amount);
            }
        }
        prescription.setTotalAmount(total);
        prescription.setStatus(0);
        baseMapper.insert(prescription);
        // 保存明细
        if (prescription.getDetails() != null) {
            for (PrescriptionDetail detail : prescription.getDetails()) {
                detail.setPrescriptionId(prescription.getId());
                prescriptionDetailMapper.insert(detail);
            }
        }
    }

    public void fillRelatedFields(Prescription prescription) {
        if (prescription == null) {
            return;
        }
        if (prescription.getPatientId() != null) {
            Patient patient = patientMapper.selectById(prescription.getPatientId());
            if (patient != null) {
                prescription.setPatientName(patient.getName());
            }
        }
        if (prescription.getDoctorId() != null) {
            SysUser doctor = sysUserMapper.selectById(prescription.getDoctorId());
            if (doctor != null) {
                prescription.setDoctorName(StrUtil.blankToDefault(doctor.getName(), doctor.getUsername()));
            }
        }
    }

    @Transactional
    public void dispense(Long prescriptionId, Long operatorId, String operatorName) {
        Prescription prescription = baseMapper.selectById(prescriptionId);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        if (prescription.getStatus() != 0) {
            throw new RuntimeException("该处方不是待发药状态");
        }
        QueryWrapper<PrescriptionDetail> dw = new QueryWrapper<>();
        dw.eq("prescription_id", prescriptionId);
        List<PrescriptionDetail> details = prescriptionDetailMapper.selectList(dw);

        // 检查库存并扣减
        for (PrescriptionDetail detail : details) {
            Drug drug = drugMapper.selectById(detail.getDrugId());
            if (drug == null || drug.getStock() < detail.getQuantity()) {
                throw new RuntimeException("药品【" + detail.getDrugName() + "】库存不足");
            }
            drug.setStock(drug.getStock() - detail.getQuantity());
            drugMapper.updateById(drug);

            // 创建出库记录
            DrugOutbound outbound = new DrugOutbound();
            outbound.setOutboundNo(generateOutboundNo());
            outbound.setDrugId(detail.getDrugId());
            outbound.setDrugName(detail.getDrugName());
            outbound.setQuantity(detail.getQuantity());
            outbound.setPrescriptionId(prescriptionId);
            outbound.setPatientName(prescription.getPatientName());
            outbound.setOperatorId(operatorId);
            outbound.setOperatorName(operatorName);
            outbound.setRemark("处方发药");
            drugOutboundMapper.insert(outbound);
        }

        // 更新处方状态
        prescription.setStatus(1);
        baseMapper.updateById(prescription);
    }

    private String generatePrescriptionNo() {
        String prefix = "RX" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<Prescription> wrapper = new QueryWrapper<>();
        wrapper.likeRight("prescription_no", prefix).orderByDesc("prescription_no").last("LIMIT 1");
        Prescription last = baseMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getPrescriptionNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }

    private String generateOutboundNo() {
        String prefix = "OUT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        QueryWrapper<DrugOutbound> wrapper = new QueryWrapper<>();
        wrapper.likeRight("outbound_no", prefix).orderByDesc("outbound_no").last("LIMIT 1");
        DrugOutbound last = drugOutboundMapper.selectOne(wrapper);
        int seq = 1;
        if (last != null) {
            String lastNo = last.getOutboundNo();
            seq = Integer.parseInt(lastNo.substring(lastNo.length() - 3)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }
}
