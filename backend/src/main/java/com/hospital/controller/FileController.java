package com.hospital.controller;

import com.hospital.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        try {
            // 确保上传目录存在
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // 生成唯一文件名
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            // 保存文件到D盘
            File dest = new File(uploadPath + fileName);
            file.transferTo(dest);
            // 返回访问路径
            return Result.success("上传成功", fileName);
        } catch (IOException e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{fileName}")
    public Result<?> delete(@PathVariable String fileName) {
        File file = new File(uploadPath + fileName);
        if (file.exists()) {
            file.delete();
        }
        return Result.success();
    }
}
