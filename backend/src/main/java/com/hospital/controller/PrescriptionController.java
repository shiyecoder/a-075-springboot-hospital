package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Prescription;
import com.hospital.service.PrescriptionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/prescription")
public class PrescriptionController {

    @Resource
    private PrescriptionService prescriptionService;

    @GetMapping("/page")
    public Result<Page<Prescription>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String patientName,
                                            @RequestParam(required = false) Integer status) {
        return Result.success(prescriptionService.pageList(pageNum, pageSize, patientName, status));
    }

    @GetMapping("/{id}")
    public Result<Prescription> getById(@PathVariable Long id) {
        return Result.success(prescriptionService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Prescription prescription, HttpServletRequest request) {
        try {
            if (prescription.getDoctorId() == null) {
                Object userId = request.getAttribute("userId");
                if (userId instanceof Number) {
                    prescription.setDoctorId(((Number) userId).longValue());
                } else if (userId != null) {
                    prescription.setDoctorId(Long.parseLong(String.valueOf(userId)));
                }
            }
            prescriptionService.savePrescription(prescription);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/dispense")
    public Result<?> dispense(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");
            prescriptionService.dispense(id, userId, username);
            return Result.success("发药成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancel(@PathVariable Long id) {
        Prescription p = new Prescription();
        p.setId(id);
        p.setStatus(2);
        prescriptionService.updateById(p);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        prescriptionService.removeById(id);
        return Result.success();
    }
}
