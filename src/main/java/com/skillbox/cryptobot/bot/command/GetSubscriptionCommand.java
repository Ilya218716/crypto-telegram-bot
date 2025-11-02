package com.skillbox.cryptobot.bot.command;

import com.skillbox.cryptobot.service.SubscriptionService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.extensions.bots.commandbot.commands.IBotCommand;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.bots.AbsSender;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Service
@Slf4j
@AllArgsConstructor
public class GetSubscriptionCommand implements IBotCommand {

    private final SubscriptionService subscriptionService;

    @Override
    public String getCommandIdentifier() {
        return "get_subscription";
    }

    @Override
    public String getDescription() {
        return "Возвращает текущую подписку";
    }

    @Override
    public void processMessage(AbsSender absSender, Message message, String[] arguments) {
        SendMessage answer = new SendMessage();
        answer.setChatId(message.getChatId());

        try {
            // Получаем информацию о подписке из сервиса
            String subscriptionInfo = subscriptionService.getSubscriptionInfo(message.getChatId());
            answer.setText(subscriptionInfo);
            absSender.execute(answer);

        } catch (Exception e) {
            log.error("Error occurred in /get_subscription command", e);
            try {
                answer.setText("❌ Произошла ошибка при получении информации о подписке");
                absSender.execute(answer);
            } catch (TelegramApiException ex) {
                log.error("Error sending error message", ex);
            }
        }
    }
}