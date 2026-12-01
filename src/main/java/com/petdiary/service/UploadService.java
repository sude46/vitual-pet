package com.petdiary.service;

import org.springframework.web.multipart.MultipartFile;

public interface UploadService {

    /**
     * 校验并保存图片，返回可直接访问的相对路径（uploads/xxx.png）
     */
    String saveImage(MultipartFile file);
}
