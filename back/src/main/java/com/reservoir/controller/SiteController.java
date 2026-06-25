package com.reservoir.controller;

import com.reservoir.dto.SiteRequest;
import com.reservoir.dto.SiteResponse;
import com.reservoir.service.SiteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    private final SiteService siteService;

    public SiteController(SiteService siteService) {
        this.siteService = siteService;
    }

    @GetMapping
    public List<SiteResponse> listSites(@RequestParam(required = false) String keyword) {
        return siteService.listSites(keyword);
    }

    @GetMapping("/{id}")
    public SiteResponse getSite(@PathVariable Long id) {
        return siteService.getSite(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiteResponse createSite(@Valid @RequestBody SiteRequest request) {
        return siteService.createSite(request);
    }

    @PutMapping("/{id}")
    public SiteResponse updateSite(@PathVariable Long id, @Valid @RequestBody SiteRequest request) {
        return siteService.updateSite(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSite(@PathVariable Long id) {
        siteService.deleteSite(id);
    }
}
