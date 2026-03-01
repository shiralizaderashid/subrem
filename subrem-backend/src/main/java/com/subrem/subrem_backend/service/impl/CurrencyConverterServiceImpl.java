package com.subrem.subrem_backend.service.impl;

import com.subrem.subrem_backend.service.CurrencyConverterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class CurrencyConverterServiceImpl implements CurrencyConverterService {

    private static final String CACHE_KEY_PREFIX = "currency:rate:";
    private static final Duration CACHE_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate;

    public CurrencyConverterServiceImpl(
            @Autowired(required = false) StringRedisTemplate redisTemplate,
            RestTemplate restTemplate) {
        this.redisTemplate = redisTemplate;
        this.restTemplate = restTemplate;
    }

    @Value("${app.currency.api-url:https://api.frankfurter.app/latest}")
    private String apiBaseUrl;

    @Override
    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        String from = normalizeCurrency(fromCurrency);
        String to = normalizeCurrency(toCurrency);
        if (from.equals(to)) {
            return amount.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal rate = getCachedRate(from, to).orElseGet(() -> fetchAndCacheRate(from, to));
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeCurrency(String code) {
        return code != null ? code.toUpperCase().trim() : "USD";
    }

    private Optional<BigDecimal> getCachedRate(String from, String to) {
        if (redisTemplate == null) return Optional.empty();
        try {
            String key = CACHE_KEY_PREFIX + from + ":" + to;
            String value = redisTemplate.opsForValue().get(key);
            if (value != null) {
                return Optional.of(new BigDecimal(value));
            }
        } catch (Exception e) {
            log.debug("Redis cache read failed, fetching from API: {}", e.getMessage());
        }
        return Optional.empty();
    }

    private void cacheRate(String from, String to, BigDecimal rate) {
        if (redisTemplate == null) return;
        try {
            String key = CACHE_KEY_PREFIX + from + ":" + to;
            redisTemplate.opsForValue().set(key, rate.toPlainString(), CACHE_TTL);
        } catch (Exception e) {
            log.debug("Redis cache write failed: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private BigDecimal fetchAndCacheRate(String from, String to) {
        String url = apiBaseUrl + "?from=" + from + "&to=" + to;
        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.get("rates") instanceof Map<?, ?> rates) {
                Object rateObj = rates.get(to);
                if (rateObj != null) {
                    BigDecimal rate = new BigDecimal(rateObj.toString());
                    cacheRate(from, to, rate);
                    return rate;
                }
            }
        } catch (Exception e) {
            log.warn("Currency API failed for {}/{}: {}", from, to, e.getMessage());
        }
        return BigDecimal.ONE;
    }
}
