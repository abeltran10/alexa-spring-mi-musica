package com.alexa.mimusica.beltran.intents;

import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.amazon.ask.request.Predicates.intentName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class FallbackIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(FallbackIntent.class);
    private static final String SPEECH_FALLBACK = "No te he entendido. ¿Qué quieres decir?";
    private static final String REPROMPT_FALLBACK = "¿Qué canción, disco o grupo quieres escuchar?";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.FallbackIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.FallbackIntent");

        return input.getResponseBuilder()
                .withSpeech(SPEECH_FALLBACK)
                .withReprompt(REPROMPT_FALLBACK)
                .withShouldEndSession(false)
                .build();
    }
}
