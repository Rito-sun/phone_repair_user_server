package com.phonerepair.controller;

import com.phonerepair.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UploadController {

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @PostMapping("/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            log.info("开始上传头像，文件名: {}, 大小: {} bytes",
                    file.getOriginalFilename(), file.getSize());

            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }

            // 检查文件大小 (2MB限制)
            long maxSize = 10 * 1024 * 1024; // 2MB
            if (file.getSize() > maxSize) {
                return Result.error("文件大小不能超过2MB");
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + fileExtension;

            // 获取上传目录
            File uploadDir = getUploadDir();
            log.info("上传目录: {}", uploadDir.getAbsolutePath());

            // 保存文件
            File dest = new File(uploadDir, filename);
            log.info("保存文件到: {}", dest.getAbsolutePath());

            // 使用transferTo方法
            file.transferTo(dest);

            // 构建访问URL
            String fileUrl = "/uploads/" + filename;

            log.info("头像上传成功: {}", fileUrl);
            return Result.success("上传成功", fileUrl);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("系统错误", e);
            return Result.error("系统错误: " + e.getMessage());
        }
    }

    private File getUploadDir() throws IOException {
        File uploadDir;

        // 如果配置的是绝对路径
        if (uploadPath.startsWith("/") || uploadPath.contains(":") || uploadPath.startsWith("\\")) {
            uploadDir = new File(uploadPath);
        } else {
            // 相对路径，相对于项目根目录
            String projectRoot = System.getProperty("user.dir");
            uploadDir = new File(projectRoot, uploadPath);
        }

        // 确保目录存在
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created && !uploadDir.exists()) {
                throw new IOException("无法创建上传目录: " + uploadDir.getAbsolutePath());
            }
            log.info("创建上传目录: {}", uploadDir.getAbsolutePath());
        }

        // 确保目录可写
        if (!uploadDir.canWrite()) {
            throw new IOException("上传目录不可写: " + uploadDir.getAbsolutePath());
        }

        return uploadDir;
    }

    @GetMapping("/test")
    public Result testUpload() {
        return Result.success("上传服务正常运行");
    }

    @GetMapping("/info")
    public Result uploadInfo() {
        Map<String, String> info = new HashMap<>();

        // 项目根目录
        info.put("projectRoot", System.getProperty("user.dir"));

        // 配置的上传路径
        info.put("configPath", uploadPath);

        // 解析后的路径
        try {
            File uploadDir = getUploadDir();
            info.put("uploadDir", uploadDir.getAbsolutePath());
            info.put("uploadDirExists", String.valueOf(uploadDir.exists()));
            info.put("uploadDirCanWrite", String.valueOf(uploadDir.canWrite()));
        } catch (Exception e) {
            info.put("error", e.getMessage());
        }

        return Result.success("上传目录信息", info);
    }
}