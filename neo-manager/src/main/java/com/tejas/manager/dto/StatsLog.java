package com.tejas.manager.dto;

import lombok.Data;

@Data
public class StatsLog {
    private String type;
    private String message;
    private long timestamp;
}
