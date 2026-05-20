package com.campustrade.dto;

import lombok.Data;

@Data
public class FileUploadResponse {

    private String fileName;

    private String contentType;

    private Long size;

    private String url;
}
