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
public class ContinueIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(ContinueIntent.class);
    private static final String SPEECH_PROMPT = "¿Qué canción quieres escuchar ahora?";
    private static final String REPROMPT_PROMPT = "¿Qué quieres escuchar?";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.ContinueIntent"))) {
            return false;
        }
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        Boolean isEnd = asBoolean(attributes.get("isEnd"));
        return Boolean.TRUE.equals(isEnd);
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.ContinueIntent");

        return input.getResponseBuilder()
                .withSpeech(SPEECH_PROMPT)
                .withReprompt(REPROMPT_PROMPT)
                .build();
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null ? Boolean.parseBoolean(value.toString()) : null;
    }
}
