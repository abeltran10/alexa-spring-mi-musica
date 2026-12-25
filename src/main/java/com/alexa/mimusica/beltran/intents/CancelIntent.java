package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.utils.Musica;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.intentName;

@Component
public class CancelIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(CancelIntent.class);
    private static final String SPEECH_CANCEL = "Hasta luego.";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.CancelIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.CancelIntent");

        try {
            Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
            attributes.put("isPlayback", false);
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);
        } catch (RuntimeException ex) {
            log.warn("No se pudo actualizar el estado de reproducción en CancelIntent", ex);
        }

        return input.getResponseBuilder()
                .addDirective(Musica.stop())
                .withSpeech(SPEECH_CANCEL)
                .withShouldEndSession(true)
                .build();
    }
}
