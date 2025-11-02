package com.skillbox.cryptobot.service;

import com.skillbox.cryptobot.bot.CryptoBot;
import com.skillbox.cryptobot.entity.Subscriber;
import com.skillbox.cryptobot.utils.TextUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final CryptoBot cryptoBot;
    private final SubscriptionService subscriptionService;

    /**
     * Отправить уведомление подписчику
     */
    public void sendNotification(Subscriber subscriber, double currentPrice) {
        SendMessage message = new SendMessage();
        message.setChatId(subscriber.getTelegramChatId().toString());
        message.setText("🚨 Пора покупать! Стоимость биткоина " +
                TextUtil.toString(currentPrice) + " USD\n" +
                "📋 Вы подписаны на: " + subscriber.getTargetPrice() + " USD");

        try {
            cryptoBot.execute(message);
            // Обновляем время последнего уведомления
            subscriptionService.updateLastNotificationTime(subscriber.getTelegramChatId());
            log.info("Notification sent to user: {}, current price: {}, target: {}",
                    subscriber.getTelegramChatId(), currentPrice, subscriber.getTargetPrice());
        } catch (TelegramApiException e) {
            log.error("Failed to send notification to user: {}", subscriber.getTelegramChatId(), e);
        }
    }

    /**
     * Отправить уведомления всем подходящим подписчикам
     */
    public void sendNotificationsToSubscribers(List<Subscriber> subscribers, double currentPrice) {
        if (subscribers.isEmpty()) {
            log.debug("No subscribers to notify for price: {}", currentPrice);
            return;
        }

        log.info("Sending notifications to {} subscribers for price: {}",
                subscribers.size(), currentPrice);

        subscribers.forEach(subscriber -> sendNotification(subscriber, currentPrice));
    }
}