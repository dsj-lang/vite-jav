package com.reservoir.service;

public class SiteNotFoundException extends RuntimeException {

    public SiteNotFoundException(Long id) {
        super("站点不存在: " + id);
    }
}
