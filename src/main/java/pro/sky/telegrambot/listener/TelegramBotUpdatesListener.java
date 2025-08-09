package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.listener.command.Command;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private final TelegramBot telegramBot;
    private final List<Command> commands;

    public TelegramBotUpdatesListener(TelegramBot telegramBot,
                                      List<Command> commands) {
        this.telegramBot = telegramBot;
        this.commands = commands;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            String message = update.message().text();

            logger.info("Processing update: {}", message);

            Command command = commands.stream()
                    .filter(c -> c.getCall().equals(message))
                    .findFirst()
                    .orElse(null);

            if (command != null) {
                telegramBot.execute(command.execute(update));
            }


//            else if pattern true - напоминание
//            если ничего - ошибка

//            if (message.equals("\\start")) {
//                sendMessage = startCommand.execute(update);
//            }
//            if (message.equals("\\by")) {
//                sendMessage = byCommand.execute(update);
//            }
//
//            if (sendMessage != null) {
//                telegramBot.execute(sendMessage);
//            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private void sendMessage(Long id, String text) {
        SendMessage sendMessage = new SendMessage(id, text);
        telegramBot.execute(sendMessage);
    }

}
