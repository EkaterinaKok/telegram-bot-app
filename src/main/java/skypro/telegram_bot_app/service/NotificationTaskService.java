package skypro.telegram_bot_app.service;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import skypro.telegram_bot_app.model.NotificationTask;
import skypro.telegram_bot_app.repository.NotificationTaskRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class NotificationTaskService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);

    private final NotificationTaskRepository repository;

    private static final Pattern REMINDER_PATTERN =
            Pattern.compile("^(\\d{2}\\.\\d{2}\\.\\d{4}\\s+\\d{2}:\\d{2})\\s+(.+)$", Pattern.MULTILINE);

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public Optional<NotificationTask> processReminderMessage(String messageText, Long chatId) {
        logger.info("Parsing message: '{}'", messageText);

        Matcher matcher = REMINDER_PATTERN.matcher(messageText.trim());

        if (matcher.matches()) {
            logger.info("Pattern matched. Date group: '{}', Text group: '{}'", matcher.group(1), matcher.group(2));

            try {
                String dateTimeString = matcher.group(1);
                String reminderText = matcher.group(2).trim();

                LocalDateTime reminderTime = LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);

                LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
                // Разрешаем напоминания на текущую минуту, даже если секунды прошли
                if (reminderTime.isBefore(currentMinute)) {
                    logger.warn("Reminder date is in the past (before current minute): {}", reminderTime);
                    return Optional.empty();
                }

                NotificationTask task = new NotificationTask(
                        null, chatId, reminderText, reminderTime, false, LocalDateTime.now()
                );

                NotificationTask savedTask = repository.save(task);
                logger.info("Reminder saved with ID: {}", savedTask.getId());
                return Optional.of(savedTask);
            } catch (Exception e) {
                logger.error("Error processing reminder: ", e);
                return Optional.empty();
            }
        } else {
            logger.warn("Message does not match pattern: '{}'", messageText);
            return Optional.empty();
        }
    }
}
