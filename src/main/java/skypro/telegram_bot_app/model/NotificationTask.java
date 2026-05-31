package skypro.telegram_bot_app.model;

import jakarta.persistence.*; // Важно: jakarta, а не javax
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_task")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "text_message", nullable = false, columnDefinition = "TEXT")
    private String textMessage;

    @Column(name = "time_reminder", nullable = false)
    private LocalDateTime timeReminder;

    @Column(name = "is_sent", nullable = false)
    private Boolean isSent = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
