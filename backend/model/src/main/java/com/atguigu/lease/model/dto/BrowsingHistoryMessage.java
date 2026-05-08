package com.atguigu.lease.model.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class BrowsingHistoryMessage implements Serializable {
    private Long userId;
    private Long roomId;
}
