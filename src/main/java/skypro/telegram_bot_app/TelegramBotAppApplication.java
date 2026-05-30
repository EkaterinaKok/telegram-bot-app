package skypro.telegram_bot_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TelegramBotAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(TelegramBotAppApplication.class, args);
	}

}
