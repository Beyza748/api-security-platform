package com.platform.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Uygulama ayağa kalktığında terminalde tıklanabilir Swagger ve Health linklerini yazdırır.
 */

@Component
public class StartupLinksLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupLinksLogger.class);

    @Value("${server.port:8080}")
    private String port;

    @EventListener(ApplicationReadyEvent.class)
    public void logStartupLinks() {
        log.info("""

                ----------------------------------------------------------
                  API Security Platform çalışıyor!
                  Swagger UI : http://localhost:{}/swagger-ui.html
                  Health     : http://localhost:{}/actuator/health
                ----------------------------------------------------------""", port, port);
    }
}
