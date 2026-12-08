package com.petdiary.service.impl;

import com.petdiary.exception.BizException;
import com.petdiary.service.UploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class UploadServiceImpl implements UploadService {

    private static final long MAX_SIZE = 2 * 1024 * 1024L;
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif");
    private static final Set<String> ALLOWED_CONTENT_TYPE =
            Set.of("image/jpeg", "image/png", "image/gif");

    @Value("${upload.dir}")
    private String uploadDir;

    @Override
    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BizException("图片不能超过 2MB");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BizException("只允许上传 jpg、png、gif 格式的图片");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPE.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new BizException("图片内容类型不合法");
        }
        String actualType = detectType(file);
        if (!matchesExtension(ext, actualType)) {
            throw new BizException("图片内容与文件格式不匹配");
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename).toAbsolutePath().toFile());
        } catch (IOException e) {
            throw new BizException("图片保存失败，请稍后重试");
        }
        return "uploads/" + filename;
    }

    /**
     * 读取文件头判断真实图片类型，防止改后缀绕过。
     */
    private String detectType(MultipartFile file) {
        byte[] header = new byte[8];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.read(header);
        } catch (IOException e) {
            throw new BizException("图片读取失败，请重新上传");
        }
        if (read < 3) {
            return "";
        }
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (read >= 8
                && (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G'
                && (header[4] & 0xFF) == 0x0D && (header[5] & 0xFF) == 0x0A
                && (header[6] & 0xFF) == 0x1A && (header[7] & 0xFF) == 0x0A) {
            return "png";
        }
        if (header[0] == 'G' && header[1] == 'I' && header[2] == 'F' && header[3] == '8') {
            return "gif";
        }
        return "";
    }

    private boolean matchesExtension(String ext, String actualType) {
        if ("jpeg".equals(ext)) {
            ext = "jpg";
        }
        return ext.equals(actualType);
    }
}
