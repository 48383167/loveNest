package com.lovenest.controller;

import com.lovenest.common.BusinessException;
import com.lovenest.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/file")
public class FileController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final Path uploadPath;

    public FileController(@Value("${upload.path:./uploads}") String uploadPath) {
        this.uploadPath = Paths.get(uploadPath).toAbsolutePath().normalize();
    }

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = getAllowedExtension(originalFilename);
        try {
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;

            Files.createDirectories(uploadPath);
            Path dest = uploadPath.resolve(filename).normalize();
            if (!dest.startsWith(uploadPath)) {
                throw new BusinessException("文件名不合法");
            }
            file.transferTo(dest);

            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/" + filename);
            return Result.success(result);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    private String getAllowedExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException("仅支持 jpg、png、gif、webp 图片");
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 jpg、png、gif、webp 图片");
        }
        return extension;
    }
}
