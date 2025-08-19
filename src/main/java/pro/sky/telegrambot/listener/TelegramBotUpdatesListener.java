package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.listener.service.command.Command;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.schedule.NotificationSchedule;

import javax.annotation.PostConstruct;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static pro.sky.telegrambot.listener.utils.PatternUtils.PATTERN_DATA_TYPE;
import static pro.sky.telegrambot.listener.utils.PatternUtils.PATTERN_STRING;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    @Autowired
    private final TelegramBot telegramBot;
    private final List<Command> commands;
    private final NotificationSchedule notificationSchedule;
    private final NotificationTaskRepository notificationTaskRepository;

    public TelegramBotUpdatesListener(TelegramBot telegramBot,
                                      List<Command> commands,
                                      NotificationSchedule notificationSchedule,
                                      NotificationTaskRepository notificationTaskRepository) {
        this.telegramBot = telegramBot;
        this.commands = commands;
        this.notificationSchedule = notificationSchedule;
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    @Transactional
    public int process(List<Update> updates) {
        updates.forEach(update -> {

            NotificationTask notificationTask = new NotificationTask();

            String message = update.message().text();

            Pattern pattern = Pattern.compile(PATTERN_STRING);
            Matcher matcher = pattern.matcher(message);

            logger.info("Processing update: {}", message);

            Command command = commands.stream()
                    .filter(c -> c.getCall().equals(message))
                    .findFirst()
                    .orElse(null);

            if (command != null) {
                telegramBot.execute(command.execute(update));
            }
            if (matcher.matches()) {

                try {
                    LocalDateTime date = LocalDateTime.parse(matcher.group(1),
                            DateTimeFormatter.ofPattern(PATTERN_DATA_TYPE));

                    notificationTask.setDate(date);
                } catch (DateTimeException e) {
                    logger.error("Ошибка парсинга даты: {}", e.getMessage());
                }

                String text = matcher.group(3);

                notificationTask.setMessage(text);
                notificationTask.setChatId(update.message().chat().id());

                notificationTaskRepository.save(notificationTask);

                notificationSchedule.sendInAMinute();
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    public void sendMessage(Long id, String text) {
        SendMessage sendMessage = new SendMessage(id, text);
        telegramBot.execute(sendMessage);
    }

}
