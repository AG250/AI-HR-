package com.dfl.aihrsystem.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class Project {
    private String name;
    private String role;
    private String duration;
    private String description;
    private List<String> technologies;
}