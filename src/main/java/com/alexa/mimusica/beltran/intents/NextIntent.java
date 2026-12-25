package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Convert;
import com.alexa.mimusica.beltran.utils.Musica;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlayBehavior;
import com.amazon.ask.model.interfaces.audioplayer.PlayDirective;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.intentName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NextIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(NextIntent.class);

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.NextIntent"))) {
            return false;
        }
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        Boolean isPlayback = asBoolean(attributes.get("isPlayback"));
        return Boolean.TRUE.equals(isPlayback);
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.NextIntent");

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Long numeroCancion = asLong(attributes.get("numeroCancion"));
        List<Map<String, Object>> playList = (List<Map<String, Object>>)attributes.get("playList");
        boolean isEnqueue = Boolean.TRUE.equals(asBoolean(attributes.get("isEnqueue")));

        if (playList == null || playList.isEmpty() || numeroCancion == null) {
            log.warn("Estado insuficiente para NextIntent: playList={}, numeroCancion={}", playList, numeroCancion);
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);
            return input.getResponseBuilder().build();
        }

        long indiceActual = isEnqueue ? Math.max(0L, numeroCancion - 1L) : numeroCancion;
        int siguienteIndice = (int) (indiceActual + 1L);

        Optional<Response> response;
        if (siguienteIndice >= 0 && siguienteIndice < playList.size()) {
            Cancion cancionSiguiente = new Cancion(playList.get(siguienteIndice));

            attributes.put("numeroCancion", (long) siguienteIndice);
            attributes.put("cancion", Convert.toMap(cancionSiguiente));
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);

            log.info("Reproduciendo siguiente canción [{}]: {}", siguienteIndice, cancionSiguiente.getTitulo());
            PlayDirective playDirective = Musica.playCancion(
                    PlayBehavior.REPLACE_ALL, cancionSiguiente, 0L, null
            );
            response = input.getResponseBuilder()
                    .addDirective(playDirective)
                    .build();
        } else {
            log.info("Fin de la playlist alcanzado en índice {}", indiceActual);
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);
            response = input.getResponseBuilder()
                    .withSpeech("Has llegado al final de la lista.")
                    .withShouldEndSession(true)
                    .build();
        }

        return response;
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null ? Boolean.parseBoolean(value.toString()) : null;
    }

    private static Long asLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        return null;
    }
}