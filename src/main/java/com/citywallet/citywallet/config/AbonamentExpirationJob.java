package com.citywallet.citywallet.config;

import com.citywallet.citywallet.Service.AbonamentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AbonamentExpirationJob {

    private final AbonamentService abonamentService;

    @Scheduled(cron = "0 0 0 * * *")
    public void expireAbonamente() {
        log.info("Running abonament expiration job");
        abonamentService.expireAbonamente();
    }
}
