package skypro.telegram_bot_app.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import skypro.telegram_bot_app.model.NotificationTask;
import skypro.telegram_bot_app.repository.NotificationTaskRepository;
import skypro.telegram_bot_app.service.NotificationTaskService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private TelegramBot telegramBot;

    @Autowired
    private NotificationTaskRepository notificationTaskRepository;

    @Autowired
    private NotificationTaskService notificationTaskService;

    @PostConstruct
    public void init() {
        try {
            telegramBot.setUpdatesListener(this);
            logger.info("Updates listener successfully registered");
        } catch (Exception e) {
            logger.error("Failed to register updates listener: {}", e.getMessage());
        }
    }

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
                } else {
                    // Пытаемся обработать как напоминание
                    handleReminderMessage(messageText, chatId);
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

    private void handleReminderMessage(String messageText, Long chatId) {
        Optional<NotificationTask> result = notificationTaskService.processReminderMessage(messageText, chatId);

        if (result.isPresent()) {
            NotificationTask savedTask = result.get();
            String confirmationText = String.format(
                    ("Напоминание сохранено!\n" +
                            "Время: %s\n" +
                            "Текст: %s"),
                    savedTask.getTimeReminder().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                    savedTask.getTextMessage()
            );
            sendTextMessage(chatId, confirmationText);
        } else {
            String errorText = "Неверный формат сообщения.\n" +
                    "Используйте формат:\n" +
                    "ДД.ММ.ГГГГ ЧЧ:ММ Текст напоминания\n" +
                    "Пример: 01.07.2027 20:00 Сделать домашнюю работу";
            sendTextMessage(chatId, errorText);
        }
    }

    /**
     * Отправляет текстовое сообщение в чат
     */
    private void sendTextMessage(Long chatId, String text) {
        try {
            com.pengrad.telegrambot.request.SendMessage sendMessage =
                    new com.pengrad.telegrambot.request.SendMessage(chatId, text);
            telegramBot.execute(sendMessage);
            logger.info("Message sent to chat ID: {}", chatId);
        } catch (Exception e) {
            logger.error("Error sending message to chat ID: {}", chatId, e);
        }
    }
}
