package com.verdanthorizons.api.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Logs a failure in code another mod supplied (a listener, a provider, a filter) so that it is skipped instead of
 * taking the game down. The first few failures of each kind are logged with their stack trace; after that they are
 * silent. Not part of the API: for Explorer Map's own use.
 */
public final class ApiGuard {

    private static final Logger LOGGER = LoggerFactory.getLogger("verdant-horizons-api");
    private static final int LOGGED_PER_SITE = 3;
    private static final Map<String, AtomicInteger> FAILURES = new ConcurrentHashMap<>();

    private ApiGuard() {}

    /** For a caller that catches the exception itself. */
    public static void failed(String site, RuntimeException e) {
        try {
            int count = FAILURES.computeIfAbsent(site, key -> new AtomicInteger()).incrementAndGet();
            if (count <= LOGGED_PER_SITE) {
                LOGGER.error("[VerdantHorizonsApi] {} failed and was skipped{}", site,
                        count == LOGGED_PER_SITE ? " (further failures here are not logged)" : "", e);
            }
        } catch (RuntimeException ignored) {
            // Reporting a failure must never be the thing that fails.
        }
    }
}
