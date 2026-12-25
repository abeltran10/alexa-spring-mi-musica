package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.intentName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class StopIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(StopIntent.class);
    private static final String SPEECH_PROMPT =
            "¿Qué canción quieres escuchar? Si prefieres salir, di salir.";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.StopIntent"))
                && !input.matches(intentName("AMAZON.PauseIntent"))) {
            return false;
        }
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        boolean isPlayback = Boolean.TRUE.equals(asBoolean(attributes.get("isPlayback")));
        return !isPlayback;
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando StopIntent (sin reproducción activa)");

        return input.getResponseBuilder()
                .withSpeech(SPEECH_PROMPT)
                .withReprompt(SPEECH_PROMPT)
                .build();
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null ? Boolean.parseBoolean(value.toString()) : null;
    }
}
