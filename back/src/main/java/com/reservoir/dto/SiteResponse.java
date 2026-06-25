package com.reservoir.dto;

import com.reservoir.entity.Site;

import java.time.LocalDateTime;

public class SiteResponse {

    private Long id;
    private String name;
    private String location;
    private Double waterLevel;
    private String level;
    private String status;
    private Double longitude;
    private Double latitude;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SiteResponse from(Site site) {
        SiteResponse response = new SiteResponse();
        response.id = site.getId();
        response.name = site.getName();
        response.location = site.getLocation();
        response.waterLevel = site.getWaterLevel();
        response.level = site.getWaterLevel() != null
                ? String.format("%.1fm", site.getWaterLevel())
                : "--";
        response.status = site.getStatus();
        response.longitude = site.getLongitude();
        response.latitude = site.getLatitude();
        response.createdAt = site.getCreatedAt();
        response.updatedAt = site.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public Double getWaterLevel() {
        return waterLevel;
    }

    public String getLevel() {
        return level;
    }

    public String getStatus() {
        return status;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
