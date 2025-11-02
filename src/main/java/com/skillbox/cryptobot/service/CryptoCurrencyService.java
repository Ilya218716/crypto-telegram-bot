package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.client.BinanceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class CryptoCurrencyService {
    private final AtomicReference<Double> price = new AtomicReference<>();
    private final BinanceClient client;

    public CryptoCurrencyService(BinanceClient client) {
        this.client = client;
    }

    /**
     * Получить текущую цену биткоина
     */
    public double getBitcoinPrice() throws IOException {
        if (price.get() == null) {
            updateBitcoinPrice();
        }
        return price.get();
    }

    /**
     * Обновление цены каждые 30 секунд
     */
    @Scheduled(fixedRate = 30, timeUnit = TimeUnit.SECONDS)
    public void updateBitcoinPrice() {
        try {
            double currentPrice = client.getBitcoinPrice();
            price.set(currentPrice);
            log.debug("Bitcoin price updated: {}", currentPrice);
        } catch (IOException e) {
            log.error("Failed to update bitcoin price", e);
        }
    }

    /**
     * Получить цену без исключения (для scheduler)
     */
    public double getBitcoinPriceSafe() {
        try {
            return getBitcoinPrice();
        } catch (IOException e) {
            log.error("Error getting bitcoin price", e);
            return -1; // Возвращаем -1 в случае ошибки
        }
    }
}