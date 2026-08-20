package com.delicious.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.delicious.common.BusinessException;
import com.delicious.service.FileService;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Set;

@Service
public class FileServiceImpl implements FileService {

    @Value("${upload.path:./uploads/}")
    private String uploadPath;

    /** 允许的图片类型 */
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Override
    public String uploadImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 校验类型
        String ext = FileUtil.extName(file.getOriginalFilename()).toLowerCase();
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("不支持的文件类型: " + ext + ", 仅支持: " + ALLOWED_EXT);
        }

        // 生成文件名
        String fileName = IdUtil.fastSimpleUUID() + "." + ext;

        // 确保目录存在
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File destFile = new File(dir, fileName);
        try {
            // Thumbnailator 压缩后保存 (宽高不超过 1920)
            Thumbnails.of(file.getInputStream())
                    .size(1920, 1920)
                    .keepAspectRatio(true)
                    .outputQuality(0.85)
                    .toFile(destFile);
        } catch (IOException e) {
            throw new BusinessException("图片上传失败: " + e.getMessage());
        }

        return "/uploads/" + fileName;
    }
}
