package com.dfl.aihrsystem.dto;

import lombok.Data;

@Data
public class KbQueryDTO {
    private String keyword;
    private String category;
    private String status;
    private Integer page = 1;
    private Integer size = 10;
    private Integer offset;
}