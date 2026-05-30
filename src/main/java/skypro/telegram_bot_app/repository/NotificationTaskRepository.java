package skypro.telegram_bot_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import skypro.telegram_bot_app.model.NotificationTask;

public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    @Modifying
    @Query("UPDATE NotificationTask n SET n.isSent = :isSent WHERE n.id = :id")
    void updateIsSentById(@Param("id") Long id, @Param("isSent") Boolean isSent);
}
