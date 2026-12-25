package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.utils.Musica;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.amazon.ask.request.Predicates.intentName;

@Component
public class PauseIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PauseIntent.class);
    private static final String SPEECH_PAUSED = "Música detenida";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.PauseIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.PauseIntent");

        return input.getResponseBuilder()
                .addDirective(Musica.stop())
                .withSpeech(SPEECH_PAUSED)
                .withShouldEndSession(true)
                .build();
    }
}
