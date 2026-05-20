package com.campustrade.controller;

import com.campustrade.common.Result;
import com.campustrade.dto.FileUploadResponse;
import com.campustrade.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/files")
public class FileUploadController {

    private final FileStorageService fileStorageService;

    public FileUploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @Operation(summary = "上传图片到 MinIO")
    @PostMapping("/images")
    public Result<FileUploadResponse> uploadImage(@RequestParam("file") MultipartFile file,
                                                  @RequestParam(value = "folder", defaultValue = "common") String folder) {
        return Result.success(fileStorageService.uploadImage(file, folder));
    }

    @Operation(summary = "按 URL 删除 MinIO 图片")
    @DeleteMapping("/images")
    public Result<Void> deleteImage(@RequestParam("url") String url) {
        fileStorageService.deleteFileByUrl(url);
        return Result.success(null);
    }
}
