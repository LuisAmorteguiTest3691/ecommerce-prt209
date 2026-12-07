package com.thomasgreg.ecommerce.application.helpers;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class OrderNumberHelper {

    private static final String PREFIX = "PED";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private OrderNumberHelper() {
    }

    public static String generate(LocalDateTime moment) {
        return PREFIX + moment.format(FORMAT) + String.format("%04d", RANDOM.nextInt(10_000));
    }
}
