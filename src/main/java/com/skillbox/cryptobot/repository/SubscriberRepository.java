package com.skillbox.cryptobot.repository;

import com.skillbox.cryptobot.entity.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriberRepository extends JpaRepository<Subscriber, UUID> {

    // Найти подписчика по chatId
    Optional<Subscriber> findByTelegramChatId(Long telegramChatId);

    // Найти всех подписчиков, у которых целевая цена >= текущей цены
    @Query("SELECT s FROM Subscriber s WHERE s.targetPrice IS NOT NULL AND s.targetPrice >= :currentPrice")
    List<Subscriber> findSubscribersWithTargetPriceAboveOrEqual(double currentPrice);

    // Проверить существование подписчика по chatId
    boolean existsByTelegramChatId(Long telegramChatId);
}