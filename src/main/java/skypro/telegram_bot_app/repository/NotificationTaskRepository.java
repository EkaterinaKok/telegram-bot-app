package skypro.telegram_bot_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import skypro.telegram_bot_app.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;


public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    @Query("SELECT n FROM NotificationTask n WHERE n.timeReminder <= :currentTime AND n.isSent = false")
    List<NotificationTask> findPendingReminders(@Param("currentTime") LocalDateTime currentTime);


    List<NotificationTask> findByChatIdAndIsSentFalse(Long chatId);


    @Query("SELECT n FROM NotificationTask n " +
            "WHERE n.timeReminder BETWEEN :start AND :end " +
            "AND n.isSent = false " +
            "ORDER BY n.timeReminder ASC")
    List<NotificationTask> findUpcomingReminders(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );


    @Modifying
    @Query("UPDATE NotificationTask n SET n.isSent = :isSent WHERE n.id = :id")
    void updateIsSentById(@Param("id") Long id, @Param("isSent") Boolean isSent);

    @Query("SELECT n FROM NotificationTask n " +
            "WHERE n.timeReminder = :currentMinute " +
            "AND n.isSent = false")
    List<NotificationTask> findRemindersForCurrentMinute(
            @Param("currentMinute") LocalDateTime currentMinute);

    @Query("SELECT n FROM NotificationTask n " +
            "WHERE n.timeReminder >= :startOfMinute " +
            "AND n.timeReminder < :startOfNextMinute " +
            "AND n.isSent = false " +
            "ORDER BY n.timeReminder ASC")
    List<NotificationTask> findRemindersForCurrentMinuteRange(
            @Param("startOfMinute") LocalDateTime startOfMinute,
            @Param("startOfNextMinute") LocalDateTime startOfNextMinute);
}
