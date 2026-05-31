package skypro.telegram_bot_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableJpaRepositories(basePackages = "skypro.telegram_bot_app.repository")
public class TelegramBotAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(TelegramBotAppApplication.class, args);
    }
}
