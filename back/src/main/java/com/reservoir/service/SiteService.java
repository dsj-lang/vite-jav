package com.reservoir.service;

import com.reservoir.dto.SiteRequest;
import com.reservoir.dto.SiteResponse;
import com.reservoir.entity.Site;
import com.reservoir.repository.SiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SiteService {

    private final SiteRepository siteRepository;

    public SiteService(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }

    public List<SiteResponse> listSites(String keyword) {
        List<Site> sites;
        if (StringUtils.hasText(keyword)) {
            sites = siteRepository.findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
                    keyword.trim(), keyword.trim());
        } else {
            sites = siteRepository.findAll();
        }
        return sites.stream().map(SiteResponse::from).toList();
    }

    public SiteResponse getSite(Long id) {
        return SiteResponse.from(findSite(id));
    }

    @Transactional
    public SiteResponse createSite(SiteRequest request) {
        Site site = new Site();
        applyRequest(site, request);
        return SiteResponse.from(siteRepository.save(site));
    }

    @Transactional
    public SiteResponse updateSite(Long id, SiteRequest request) {
        Site site = findSite(id);
        applyRequest(site, request);
        return SiteResponse.from(siteRepository.save(site));
    }

    @Transactional
    public void deleteSite(Long id) {
        if (!siteRepository.existsById(id)) {
            throw new SiteNotFoundException(id);
        }
        siteRepository.deleteById(id);
    }

    private Site findSite(Long id) {
        return siteRepository.findById(id)
                .orElseThrow(() -> new SiteNotFoundException(id));
    }

    private void applyRequest(Site site, SiteRequest request) {
        site.setName(request.getName().trim());
        site.setLocation(request.getLocation().trim());
        site.setWaterLevel(request.getWaterLevel());
        site.setStatus(normalizeStatus(request.getStatus()));
        site.setLongitude(request.getLongitude());
        site.setLatitude(request.getLatitude());
    }

    private String normalizeStatus(String status) {
        if ("在线".equals(status) || "ONLINE".equalsIgnoreCase(status)) {
            return "在线";
        }
        if ("离线".equals(status) || "OFFLINE".equalsIgnoreCase(status)) {
            return "离线";
        }
        throw new IllegalArgumentException("状态只能是「在线」或「离线」");
    }
}
