package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.repository.SubscriberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriberRepository subscriberRepository;
    @Value("${notification.cooldown.minutes:10}")
    private int notificationCooldownMinutes;

    /**
     * Создать или обновить подписку пользователя
     */
    @Transactional
    public void createOrUpdateSubscription(Long chatId, Double targetPrice) {
        Optional<Subscriber> existingSubscriber = subscriberRepository.findByTelegramChatId(chatId);

        Subscriber subscriber;
        if (existingSubscriber.isPresent()) {
            subscriber = existingSubscriber.get();
            log.info("Updating subscription for user {}: {} -> {}", chatId, subscriber.getTargetPrice(), targetPrice);
        } else {
            subscriber = Subscriber.builder()
                    .telegramChatId(chatId)
                    .build();
            log.info("Creating new subscription for user {}: {}", chatId, targetPrice);
        }

        subscriber.setTargetPrice(targetPrice);
        subscriberRepository.save(subscriber);
    }

    /**
     * Получить информацию о подписке пользователя
     */
    public String getSubscriptionInfo(Long chatId) {
        Optional<Subscriber> subscriber = subscriberRepository.findByTelegramChatId(chatId);

        if (subscriber.isPresent() && subscriber.get().getTargetPrice() != null) {
            Double targetPrice = subscriber.get().getTargetPrice();
            return "Вы подписаны на стоимость биткоина " + targetPrice + " USD";
        } else {
            return "Активные подписки отсутствуют";
        }
    }

    /**
     * Отменить подписку пользователя (установить targetPrice в null)
     */
    @Transactional
    public void unsubscribe(Long chatId) {
        Optional<Subscriber> subscriberOpt = subscriberRepository.findByTelegramChatId(chatId);
        if (subscriberOpt.isPresent()) {
            Subscriber subscriber = subscriberOpt.get();
            subscriber.setTargetPrice(null);
            subscriberRepository.save(subscriber);
            log.info("Subscription canceled for user: {}", chatId);
        }
    }

    /**
     * Создать запись о пользователе при команде /start
     */
    @Transactional
    public void createUserIfNotExists(Long chatId) {
        if (!subscriberRepository.existsByTelegramChatId(chatId)) {
            Subscriber subscriber = Subscriber.builder()
                    .telegramChatId(chatId)
                    .targetPrice(null)
                    .build();
            subscriberRepository.save(subscriber);
            log.info("New user registered: {}", chatId);
        }
    }
    /**
     * Найти подписчиков, которым нужно отправить уведомление
     */
    public List<Subscriber> getSubscribersToNotify(double currentPrice) {
        return subscriberRepository.findSubscribersWithTargetPriceAboveOrEqual(currentPrice)
                .stream()
                .filter(this::shouldSendNotification)
                .toList();
    }

    /**
     * Проверить, можно ли отправлять уведомление пользователю
     * (прошло ли достаточно времени с последнего уведомления)
     */
    private boolean shouldSendNotification(Subscriber subscriber) {
        if (subscriber.getLastNotificationTime() == null) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastNotification = subscriber.getLastNotificationTime();
        LocalDateTime nextAllowedNotification = lastNotification.plusMinutes(notificationCooldownMinutes);

        return now.isAfter(nextAllowedNotification);
    }

    /**
     * Обновить время последнего уведомления для пользователя
     */
    @Transactional
    public void updateLastNotificationTime(Long chatId) {
        Optional<Subscriber> subscriberOpt = subscriberRepository.findByTelegramChatId(chatId);
        if (subscriberOpt.isPresent()) {
            Subscriber subscriber = subscriberOpt.get();
            subscriber.setLastNotificationTime(LocalDateTime.now());
            subscriberRepository.save(subscriber);
            log.debug("Updated last notification time for user: {}", chatId);
        }
    }
    public boolean isPriceTargetReached(Long chatId, double currentPrice) {
        Optional<Subscriber> subscriberOpt = subscriberRepository.findByTelegramChatId(chatId);
        if (subscriberOpt.isEmpty() || subscriberOpt.get().getTargetPrice() == null) {
            return false;
        }

        Double targetPrice = subscriberOpt.get().getTargetPrice();
        return currentPrice <= targetPrice;
    }

    /**
     * Получить целевую цену пользователя
     */
    public Optional<Double> getUserTargetPrice(Long chatId) {
        return subscriberRepository.findByTelegramChatId(chatId)
                .map(Subscriber::getTargetPrice);
    }
}