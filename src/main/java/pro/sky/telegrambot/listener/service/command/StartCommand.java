package pro.sky.telegrambot.listener.service.command;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class StartCommand implements Command {

    @Override
    public SendMessage execute(Update update) {
        return new SendMessage(update.message().chat().id(),
                update.message().chat().username() + " - Hello!!!");
    }

    @Override
    public String getCall() {
        return "/start";
    }
}
