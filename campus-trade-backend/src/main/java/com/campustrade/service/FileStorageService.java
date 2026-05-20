package com.campustrade.service;

import com.campustrade.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    FileUploadResponse uploadImage(MultipartFile file, String folder);

    void deleteFileByUrl(String url);
}
