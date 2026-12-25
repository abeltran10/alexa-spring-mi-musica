package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Musica;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlayBehavior;
import com.amazon.ask.model.interfaces.audioplayer.PlayDirective;
import com.amazon.ask.model.interfaces.audioplayer.PlayerActivity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

import static com.alexa.mimusica.beltran.utils.Musica.isPlayerActivity;
import static com.amazon.ask.request.Predicates.intentName;

@Component
public class ResumeIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(ResumeIntent.class);
    private static final String REPROMPT_DEFAULT = "¿Qué quieres escuchar?";

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.ResumeIntent"))) {
            return false;
        }
        if (isPlayerActivity(input, PlayerActivity.PLAYING)) {
            return false;
        }

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        boolean isEnd = Boolean.TRUE.equals(asBoolean(attributes.get("isEnd")));
        return !isEnd;
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.ResumeIntent");

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Map<String, Object> cancionMap = (Map<String, Object>)attributes.get("cancion");
        if (cancionMap == null || cancionMap.isEmpty()) {
            log.warn("No hay canción persistida para reanudar");
            return input.getResponseBuilder()
                    .withSpeech("No tengo ninguna canción pausada para reanudar. " + REPROMPT_DEFAULT)
                    .withReprompt(REPROMPT_DEFAULT)
                    .build();
        }

        long offset = asLongOrDefault(attributes.get("offset"), 0L);
        Cancion cancion = new Cancion(cancionMap);

        log.info("Reanudando canción='{}' desde offset={} ms", cancion.getTitulo(), offset);

        PlayDirective playDirective = Musica.playCancion(PlayBehavior.REPLACE_ALL, cancion, offset, null);

        return input.getResponseBuilder()
                .withSpeech("Reanudando " + cancion.getTitulo() + " de " + cancion.getAutor())
                .addDirective(playDirective)
                .withShouldEndSession(true)
                .build();
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null ? Boolean.parseBoolean(value.toString()) : null;
    }

    private static long asLongOrDefault(Object value, long defaultValue) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        return defaultValue;
    }
}