package com.campus.runner.service.impl;

import com.campus.runner.common.BizException;
import com.campus.runner.common.ResultCode;
import com.campus.runner.service.UploadService;
import com.campus.runner.vo.UploadVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 本地图片上传实现。
 *
 * <p>只接受 JPG、PNG、GIF、WebP 图片，并通过文件头魔数判断真实图片类型，不信任客户端传入的扩展名。
 * 文件保存到配置项 {@code app.upload.dir} 指定的目录，使用 UUID 重命名，避免路径穿越和文件名冲突。
 */
@Slf4j
@Service
public class UploadServiceImpl implements UploadService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final String URL_PREFIX = "/uploads/";

    private static final byte[] PNG_MAGIC = new byte[]{
            (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final byte[] JPEG_MAGIC = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF
    };

    private final Path uploadDir;

    public UploadServiceImpl(@Value("${app.upload.dir:upload}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public UploadVO uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.BAD_REQUEST, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BizException(ResultCode.BAD_REQUEST, "图片大小不能超过 5MB");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException exception) {
            log.error("读取上传图片失败", exception);
            throw new BizException(ResultCode.INTERNAL_ERROR, "图片上传失败，请稍后重试");
        }

        String extension = detectExtension(content);
        if (extension == null) {
            throw new BizException(ResultCode.BAD_REQUEST, "仅支持 JPG、PNG、GIF、WebP 格式的图片");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = uploadDir.resolve(fileName).normalize();
        try {
            Files.createDirectories(uploadDir);
            if (!target.startsWith(uploadDir)) {
                throw new IOException("非法的上传路径");
            }
            Files.write(target, content);
        } catch (IOException exception) {
            log.error("保存上传图片失败: {}", target, exception);
            throw new BizException(ResultCode.INTERNAL_ERROR, "图片上传失败，请稍后重试");
        }

        UploadVO vo = new UploadVO();
        vo.setUrl(URL_PREFIX + fileName);
        vo.setFileName(fileName);
        vo.setOriginalName(file.getOriginalFilename());
        vo.setSize(content.length);
        vo.setContentType(contentTypeOf(extension));
        return vo;
    }

    /**
     * 按文件头识别图片格式并返回可信扩展名。
     */
    private String detectExtension(byte[] content) {
        if (startsWith(content, PNG_MAGIC)) {
            return "png";
        }
        if (startsWith(content, JPEG_MAGIC)) {
            return "jpg";
        }
        if (startsWith(content, "GIF87a".getBytes(StandardCharsets.US_ASCII))
                || startsWith(content, "GIF89a".getBytes(StandardCharsets.US_ASCII))) {
            return "gif";
        }
        if (content.length >= 12
                && startsWith(content, "RIFF".getBytes(StandardCharsets.US_ASCII))
                && matches(content, 8, "WEBP")) {
            return "webp";
        }
        return null;
    }

    private boolean startsWith(byte[] content, byte[] prefix) {
        if (content == null || content.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (content[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean matches(byte[] content, int offset, String expected) {
        byte[] bytes = expected.getBytes(StandardCharsets.US_ASCII);
        if (content.length < offset + bytes.length) {
            return false;
        }
        for (int i = 0; i < bytes.length; i++) {
            if (content[offset + i] != bytes[i]) {
                return false;
            }
        }
        return true;
    }

    private String contentTypeOf(String extension) {
        return switch (extension) {
            case "png" -> "image/png";
            case "jpg" -> "image/jpeg";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }
}
