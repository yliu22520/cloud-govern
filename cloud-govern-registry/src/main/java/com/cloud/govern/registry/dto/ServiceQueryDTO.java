package com.cloud.govern.registry.dto;

import lombok.Data;

@Data
public class ServiceQueryDTO {
  private int pageNo = 1;
  private int pageSize = 10;
  private String serviceNamePattern;
  private String groupNamePattern;
}
