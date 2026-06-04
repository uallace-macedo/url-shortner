package com.uallace.ziplink_core.modules.url.schedulers;

import com.uallace.ziplink_core.modules.url.UrlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UrlScheduler {
    private UrlService urlService;

    @Scheduled(cron = "0 0 0 * * *")
    public void deleteInactiveAfter30Days() {
        log.info("Verifying inactive urls...");
        int deleted = urlService.deleteUrlsInactivedAbove30Days();
        log.info("Deleted {} urls", deleted);
    }
}
