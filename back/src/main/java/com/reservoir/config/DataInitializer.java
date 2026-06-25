package com.reservoir.config;

import com.reservoir.entity.Site;
import com.reservoir.repository.SiteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SiteRepository siteRepository;

    public DataInitializer(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }

    @Override
    public void run(String... args) {
        if (siteRepository.count() > 0) {
            return;
        }

        siteRepository.save(createSite("东山水库监测站", "东山区", 156.8, "在线", 118.9123, 32.1156));
        siteRepository.save(createSite("西河水库监测站", "西河区", 142.3, "在线", 118.7312, 32.0045));
        siteRepository.save(createSite("南岭水库监测站", "南岭镇", null, "离线", 118.8398, 31.9522));
        siteRepository.save(createSite("北湖水库监测站", "北湖乡", 168.1, "在线", 118.6280, 32.0589));
        siteRepository.save(createSite("南京主站", "玄武区", 156.8, "在线", 118.7969, 32.0603));
        siteRepository.save(createSite("江宁气象站", "江宁区", 145.6, "在线", 118.8398, 31.9522));
    }

    private Site createSite(String name, String location, Double waterLevel, String status,
                            Double longitude, Double latitude) {
        Site site = new Site();
        site.setName(name);
        site.setLocation(location);
        site.setWaterLevel(waterLevel);
        site.setStatus(status);
        site.setLongitude(longitude);
        site.setLatitude(latitude);
        return site;
    }
}
