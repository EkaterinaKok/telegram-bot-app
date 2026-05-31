package skypro.telegram_bot_app.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skypro.telegram_bot_app.model.NotificationTask;
import skypro.telegram_bot_app.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(ReminderSchedulerService.class);

    private final NotificationTaskRepository repository;
    private final TelegramBot telegramBot;

    @Scheduled(cron = "*/10 * * * * *") // Запуск каждую секунду для максимальной точности
    @Transactional
    public void sendScheduledReminders() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startOfCurrentMinute = now.truncatedTo(ChronoUnit.MINUTES);
            LocalDateTime startOfNextMinute = startOfCurrentMinute.plusMinutes(1);

            logger.info("Checking reminders for range: {} - {}", startOfCurrentMinute, startOfNextMinute);

            List<NotificationTask> remindersInRange = repository.findRemindersForCurrentMinuteRange(
                    startOfCurrentMinute, startOfNextMinute);
            logger.info("Found {} reminders to process", remindersInRange.size());

            for (NotificationTask reminder : remindersInRange) {
                try {
                    sendReminderToUser(reminder);
                    markReminderAsSent(reminder.getId());
                    logger.info("Successfully sent reminder ID {} to chat {}",
                            reminder.getId(), reminder.getChatId());
                } catch (Exception e) {
                    logger.error("Failed to process reminder ID {} for chat {}: {}",
                            reminder.getId(), reminder.getChatId(), e.getMessage());
                    // В реальной системе здесь можно добавить логику повторных попыток
                }
            }
        } catch (Exception e) {
            logger.error("Critical error in reminder scheduler: ", e);
        }
    }

    private void sendReminderToUser(NotificationTask reminder) {
        Long chatId = reminder.getChatId();
        String messageText = reminder.getTextMessage();

        // Форматируем сообщение с заголовком
        String formattedMessage = String.format(
                ("⏰ Напоминание!\n\n%s"), messageText);

        try {
            SendMessage sendMessage = new SendMessage(chatId, formattedMessage);
            telegramBot.execute(sendMessage);
            logger.info("Reminder sent to chat ID: {} with text: '{}'", chatId, messageText);
        } catch (Exception e) {
            logger.error("Failed to send reminder to chat ID {}: {}", chatId, e.getMessage());
            throw e; // Передаём исключение выше для обработки в цикле
        }
    }

    private void markReminderAsSent(Long taskId) {
        repository.updateIsSentById(taskId, true);
        logger.info("Marked reminder ID {} as sent", taskId);
    }
}
