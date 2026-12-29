package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.utils.Musica;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlayerActivity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.alexa.mimusica.beltran.utils.Musica.isPlayerActivity;
import static com.amazon.ask.request.Predicates.intentName;

@Component
public class PauseIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PauseIntent.class);

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.PauseIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.PauseIntent");

        if (isPlayerActivity(input, PlayerActivity.PLAYING)) {
            return input.getResponseBuilder()
                    .addDirective(Musica.stop())
                    .withShouldEndSession(true)
                    .build();
        }

       return input.getResponseBuilder()
                .withSpeech("Música detenida.")
                .withShouldEndSession(true)
                .build();
    }
}
