package com.example.payment.controller.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GradleModuleDto {
    private String id;
    private String name;
    private String description;
    private String script;
    private String groupName;
    private String groupOwner;
    private String relationConfig;
}
