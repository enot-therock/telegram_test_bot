package pro.sky.telegrambot.schedule;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationSchedule {

    private static final Logger logger = LoggerFactory.getLogger(NotificationSchedule.class);

    @Autowired
    private final NotificationTaskRepository notificationTaskRepository;
    private final TelegramBot telegramBot;

    public NotificationSchedule(NotificationTaskRepository notificationTaskRepository,
                                TelegramBot telegramBot) {
        this.notificationTaskRepository = notificationTaskRepository;
        this.telegramBot = telegramBot;
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void sendInAMinute() {
        List<NotificationTask> currentDataTime = notificationTaskRepository.
                findCurrentTask(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));

        try {
            for (NotificationTask notificationTask : currentDataTime) {
                telegramBot.execute(new SendMessage(notificationTask.getChatId(), notificationTask.getMessage()));
            }
        } catch (Exception e) {
            logger.error("Ошибка отправки уведомления", e);
        }
    }
}
