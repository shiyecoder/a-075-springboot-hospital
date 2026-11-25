package com.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.common.Result;
import com.hospital.entity.Registration;
import com.hospital.service.RegistrationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {

    @Resource
    private RegistrationService registrationService;

    @GetMapping("/page")
    public Result<Page<Registration>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String patientName,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) Long departmentId) {
        return Result.success(registrationService.pageList(pageNum, pageSize, patientName, status, departmentId));
    }

    @GetMapping("/{id}")
    public Result<Registration> getById(@PathVariable Long id) {
        return Result.success(registrationService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Registration registration) {
        registration.setRegNo(registrationService.generateRegNo());
        registration.setRegTime(LocalDateTime.now());
        if (registration.getStatus() == null) {
            registration.setStatus(0);
        }
        registrationService.fillRelatedFields(registration);
        registrationService.save(registration);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Registration registration) {
        registrationService.fillRelatedFields(registration);
        registrationService.updateById(registration);
        return Result.success();
    }

    @PutMapping("/{id}/status/{status}")
    public Result<?> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        Registration reg = new Registration();
        reg.setId(id);
        reg.setStatus(status);
        registrationService.updateById(reg);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        registrationService.removeById(id);
        return Result.success();
    }
}
