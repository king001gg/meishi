package com.delicious.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /** 上传图片, 返回访问 URL */
    String uploadImage(MultipartFile file);
}
