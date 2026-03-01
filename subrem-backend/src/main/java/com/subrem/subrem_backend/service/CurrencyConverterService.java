package com.subrem.subrem_backend.service;

import java.math.BigDecimal;

/**
 * Converts monetary amounts between currencies using external rates (cached in Redis).
 */
public interface CurrencyConverterService {

    /**
     * Convert amount from one currency to another.
     * Same currency returns the same amount.
     *
     * @param amount       amount in source currency
     * @param fromCurrency source currency code (e.g. USD)
     * @param toCurrency   target currency code (e.g. EUR)
     * @return converted amount in target currency
     */
    BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency);
}
