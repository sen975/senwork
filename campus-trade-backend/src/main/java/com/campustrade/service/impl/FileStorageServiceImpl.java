package com.campustrade.service.impl;

import com.campustrade.common.ErrorCode;
import com.campustrade.dto.FileUploadResponse;
import com.campustrade.exception.BusinessException;
import com.campustrade.service.FileStorageService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif",
            "image/bmp"
    );
    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.endpoint:http://127.0.0.1:9000}")
    private String minioEndpoint;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    public FileStorageServiceImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Override
    public FileUploadResponse uploadImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "上传文件不能为空");
        }

        String contentType = normalizeContentType(file.getContentType());
        if (!ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "仅支持 JPG、JPEG、PNG、WEBP、GIF、BMP 格式图片");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "单张图片大小不能超过 10MB");
        }

        try {
            String extension = resolveExtension(file.getOriginalFilename(), contentType);
            String objectName = buildObjectName(folder, extension);
            return isMinioAvailable()
                    ? uploadToMinio(file, contentType, objectName)
                    : uploadToLocal(file, contentType, objectName);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "图片上传失败：" + e.getMessage());
        }
    }

    @Override
    public void deleteFileByUrl(String url) {
        if (url == null || url.isBlank()) {
            return;
        }

        if (isMinioUrl(url)) {
            deleteMinioFileByUrl(url);
            return;
        }

        int markerIndex = url.indexOf("/uploads/");
        if (markerIndex < 0) {
            return;
        }

        String objectName = url.substring(markerIndex + "/uploads/".length());
        if (objectName.isBlank()) {
            return;
        }

        try {
            Path targetPath = resolveUploadBaseDir().resolve(objectName.replace("/", java.io.File.separator));
            Files.deleteIfExists(targetPath);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "删除图片失败：" + e.getMessage());
        }
    }

    private FileUploadResponse uploadToMinio(MultipartFile file, String contentType, String objectName) throws Exception {
        ensureBucketExists();

        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(contentType)
                            .build()
            );
        }

        FileUploadResponse response = buildResponse(file, contentType, objectName);
        response.setUrl(buildMinioUrl(objectName));
        return response;
    }

    private FileUploadResponse uploadToLocal(MultipartFile file, String contentType, String objectName) throws IOException {
        Path baseDir = resolveUploadBaseDir();
        Path targetPath = baseDir.resolve(objectName.replace("/", java.io.File.separator));

        Files.createDirectories(targetPath.getParent());
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        FileUploadResponse response = buildResponse(file, contentType, objectName);
        response.setUrl(buildLocalUrl(objectName));
        return response;
    }

    private FileUploadResponse buildResponse(MultipartFile file, String contentType, String objectName) {
        FileUploadResponse response = new FileUploadResponse();
        response.setFileName(objectName);
        response.setContentType(contentType);
        response.setSize(file.getSize());
        return response;
    }

    private boolean isMinioAvailable() {
        try {
            minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void ensureBucketExists() throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    private boolean isMinioUrl(String url) {
        String prefix = minioEndpoint.replaceAll("/+$", "") + "/" + bucketName + "/";
        return url.startsWith(prefix);
    }

    private void deleteMinioFileByUrl(String url) {
        String prefix = minioEndpoint.replaceAll("/+$", "") + "/" + bucketName + "/";
        String objectName = url.substring(prefix.length());
        if (objectName.isBlank()) {
            return;
        }

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "删除图片失败：" + e.getMessage());
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "";
        }
        return contentType.trim().toLowerCase();
    }

    private String resolveExtension(String originalFilename, String contentType) {
        if (originalFilename != null) {
            int index = originalFilename.lastIndexOf('.');
            if (index >= 0 && index < originalFilename.length() - 1) {
                return "." + originalFilename.substring(index + 1).toLowerCase();
            }
        }

        return switch (contentType) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            case "image/bmp" -> ".bmp";
            default -> ".jpg";
        };
    }

    private String buildObjectName(String folder, String extension) {
        String safeFolder = (folder == null || folder.isBlank()) ? "common" : folder.trim().toLowerCase();
        return safeFolder + "/"
                + LocalDate.now() + "/"
                + FILE_TIME_FORMATTER.format(LocalDateTime.now())
                + "-"
                + UUID.randomUUID().toString().replace("-", "")
                + extension;
    }

    private String buildLocalUrl(String objectName) {
        return "/uploads/" + objectName;
    }

    private String buildMinioUrl(String objectName) {
        return minioEndpoint.replaceAll("/+$", "") + "/" + bucketName + "/" + objectName;
    }

    private Path resolveUploadBaseDir() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }
        Files.createDirectories(path);
        return path.normalize();
    }
}
