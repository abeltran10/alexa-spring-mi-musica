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
public class HelpIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(HelpIntent.class);
    private static final String REPROMPT_HELP = "Vamos, di, pon tal canción de tal grupo.";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.HelpIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.HelpIntent");

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        String usuario = asNonBlankString(attributes.get("usuario"));

        String greeting = (usuario != null) ? "Hola " + usuario + ", " : "Hola, ";
        String speech = greeting + "estás en mi música. Prueba a decir, pon el disco tal de grupo tal.";

        return input.getResponseBuilder()
                .withSpeech(speech)
                .withReprompt(REPROMPT_HELP)
                .build();
    }

    private static String asNonBlankString(Object value) {
        if (value instanceof String str) {
            String trimmed = str.trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
        return null;
    }
}