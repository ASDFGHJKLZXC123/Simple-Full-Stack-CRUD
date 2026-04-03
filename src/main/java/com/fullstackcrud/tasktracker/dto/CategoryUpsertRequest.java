package com.fullstackcrud.tasktracker.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CategoryUpsertRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
