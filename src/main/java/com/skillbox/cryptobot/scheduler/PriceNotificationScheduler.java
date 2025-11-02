package com.skillbox.cryptobot.scheduler;

import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.service.CryptoCurrencyService;
import com.skillbox.cryptobot.service.NotificationService;
import com.skillbox.cryptobot.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PriceNotificationScheduler {

    private final CryptoCurrencyService cryptoCurrencyService;
    private final SubscriptionService subscriptionService;
    private final NotificationService notificationService;

    /**
     * Проверяем цену каждые 2 минуты и отправляем уведомления
     */
    @Scheduled(fixedRateString = "${telegram.bot.notify.delay.value}",
            timeUnit = java.util.concurrent.TimeUnit.MINUTES)
    public void checkPricesAndNotify() {
        try {
            log.debug("Checking bitcoin price for notifications...");

            // Получаем текущую цену биткоина безопасным методом
            double currentPrice = cryptoCurrencyService.getBitcoinPriceSafe();

            // Если произошла ошибка получения цены, пропускаем итерацию
            if (currentPrice <= 0) {
                log.warn("Skipping notification check due to price retrieval error");
                return;
            }

            log.debug("Current bitcoin price: {}", currentPrice);

            // Находим подписчиков, которым нужно отправить уведомление
            List<Subscriber> subscribersToNotify = subscriptionService
                    .getSubscribersToNotify(currentPrice);

            log.info("Found {} subscribers to notify for price: {}",
                    subscribersToNotify.size(), currentPrice);

            // Отправляем уведомления
            notificationService.sendNotificationsToSubscribers(subscribersToNotify, currentPrice);

        } catch (Exception e) {
            log.error("Unexpected error in price notification scheduler", e);
        }
    }
}