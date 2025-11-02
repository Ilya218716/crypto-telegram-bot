package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.CryptoCurrencyService;
import com.skillbox.cryptobot.service.SubscriptionService;
import com.skillbox.cryptobot.utils.TextUtil;
import com.skillbox.cryptobot.utils.ValidationUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

/**
 * Обработка команды подписки на курс валюты
 */
@Service
@Slf4j
@AllArgsConstructor
public class SubscribeCommand implements IBotCommand {

    private final SubscriptionService subscriptionService;
    private final CryptoCurrencyService cryptoCurrencyService;

    @Override
    public String getCommandIdentifier() {
        return "subscribe";
    }

    @Override
    public String getDescription() {
        return "Подписывает пользователя на стоимость биткоина";
    }

    @Override
    public void processMessage(AbsSender absSender, Message message, String[] arguments) {
        SendMessage answer = new SendMessage();
        answer.setChatId(message.getChatId());

        try {
            String messageText = message.getText().trim();

            // Валидация команды
            if (!ValidationUtil.isValidSubscribeCommand(messageText)) {
                answer.setText("❌ Используйте команду в формате: /subscribe [цена]\n" +
                        "Например: /subscribe 50000 или /subscribe 45000.50");
                absSender.execute(answer);
                return;
            }

            // Извлекаем цену
            Double targetPrice = ValidationUtil.extractPriceFromCommand(messageText);

            if (targetPrice == null || targetPrice <= 0) {
                answer.setText("❌ Цена должна быть положительным числом");
                absSender.execute(answer);
                return;
            }

            // Проверяем максимальное значение цены (например, 1 миллион)
            if (targetPrice > 1_000_000) {
                answer.setText("❌ Слишком большая цена. Максимум: 1,000,000 USD");
                absSender.execute(answer);
                return;
            }

            // Сохраняем подписку
            subscriptionService.createOrUpdateSubscription(message.getChatId(), targetPrice);

            // Получаем текущую цену
            double currentPrice = cryptoCurrencyService.getBitcoinPrice();

            // Формируем ответ
            String response = "✅ Новая подписка создана на стоимость " +
                    TextUtil.toString(targetPrice) + " USD\n\n" +
                    "📊 Текущая цена биткоина: " + TextUtil.toString(currentPrice) + " USD\n\n";

            // Добавляем информацию, если цена уже достигнута
            if (currentPrice <= targetPrice) {
                response += "🎯 Целевая цена уже достигнута! Следите за уведомлениями.";
            } else {
                double difference = targetPrice - currentPrice;
                response += "📈 До целевой цены осталось: " + TextUtil.toString(difference) + " USD";
            }

            answer.setText(response);
            absSender.execute(answer);

        } catch (Exception e) {
            log.error("Error occurred in /subscribe command", e);
            try {
                answer.setText("❌ Произошла ошибка при создании подписки. Попробуйте еще раз.");
                absSender.execute(answer);
            } catch (TelegramApiException ex) {
                log.error("Error sending error message", ex);
            }
        }
    }
}