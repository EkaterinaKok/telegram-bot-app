package skypro.telegram_bot_app.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.GetMe;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @PostConstruct
    public void init() {
        try {
            telegramBot.setUpdatesListener(this);
            logger.info("Updates listener successfully registered");
        } catch (Exception e) {
            logger.error("Failed to register updates listener: {}", e.getMessage());
            // Здесь можно добавить логику повторных попыток
        }
    }
    /* private boolean isTelegramApiAvailable() {
        try {
            // Простой запрос для проверки связи
            var response = telegramBot.execute(new GetMe());
            return response != null;
        } catch (Exception e) {
            logger.warn("Telegram API not available: {}", e.getMessage());
            return false;
        }
    }*/

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            // Проверяем, что апдейт содержит сообщение
            if (update.message() != null && update.message().text() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();

                // Обрабатываем команду /start
                if ("/start".equals(messageText)) {
                    sendWelcomeMessage(chatId);
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendWelcomeMessage(Long chatId) {
        String welcomeText = "Привет! Я бот-напоминатель. " +
                "Отправьте мне сообщение в формате:\n" +
                "ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n" +
                "И я напомню вам в нужное время!";

        try {
            com.pengrad.telegrambot.request.SendMessage sendMessage =
                    new com.pengrad.telegrambot.request.SendMessage(chatId, welcomeText);
            telegramBot.execute(sendMessage);
            logger.info("Welcome message sent to chat ID: {}", chatId);
        } catch (Exception e) {
            logger.error("Error sending welcome message to chat ID: {}", chatId, e);
        }
    }

}
