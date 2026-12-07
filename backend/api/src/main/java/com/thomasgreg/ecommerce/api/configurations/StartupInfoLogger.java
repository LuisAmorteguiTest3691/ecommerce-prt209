package com.thomasgreg.ecommerce.api.configurations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class StartupInfoLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupInfoLogger.class);

    private final Environment environment;

    public StartupInfoLogger(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logApplicationUrls() {
        String port = environment.getProperty("local.server.port");
        if (port == null) {
            return;
        }

        String contextPath = environment.getProperty("server.servlet.context-path", "");
        String scalarPath = environment.getProperty("scalar.path", "/scalar");
        String baseUrl = "http://localhost:" + port + contextPath;

        log.info("""

                ----------------------------------------------------------
                  Ecommerce API iniciada correctamente
                  API:      {}
                  Scalar:   {}{}
                  OpenAPI:  {}/v3/api-docs
                ----------------------------------------------------------""",
                baseUrl, baseUrl, scalarPath, baseUrl);
    }
}
