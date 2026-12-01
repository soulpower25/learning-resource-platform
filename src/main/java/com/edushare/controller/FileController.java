package com.edushare.controller;

import com.edushare.common.BizException;
import com.edushare.common.Result;
import com.edushare.security.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传：资源文件统一保存到 uploads 目录，返回可访问 URL
 */
@RestController
public class FileController {

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @PostMapping("/api/files")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file,
                                              HttpSession session) throws IOException {
        SessionUtil.requireUserId(session);
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            ext = original.substring(dot).toLowerCase();
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path target = dir.resolve(storedName);
        file.transferTo(target);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fileName", original);
        data.put("storedName", storedName);
        data.put("fileUrl", "/uploads/" + storedName);
        data.put("fileSize", file.getSize());
        return Result.ok("上传成功", data);
    }
}
