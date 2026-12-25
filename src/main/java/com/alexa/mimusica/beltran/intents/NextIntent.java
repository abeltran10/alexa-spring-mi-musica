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
import com.amazon.ask.model.interfaces.audioplayer.PlayerActivity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.alexa.mimusica.beltran.utils.Musica.isPlayerActivity;
import static com.amazon.ask.request.Predicates.intentName;

@Component
public class NextIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(NextIntent.class);

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.NextIntent"))) {
            return false;
        }
        if (isPlayerActivity(input, PlayerActivity.IDLE)) {
            return false;
        }
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        List<Map<String, Object>> playList = (List<Map<String, Object>>)attributes.get("playList");
        return playList != null && !playList.isEmpty();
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

        // Si ya se encoló la siguiente en PlaybackNearlyFinished, numeroCancion ya apunta a esa pista.
        int siguienteIndice = isEnqueue ? numeroCancion.intValue() : numeroCancion.intValue() + 1;

        if (siguienteIndice >= 0 && siguienteIndice < playList.size()) {
            Cancion cancionSiguiente = new Cancion(playList.get(siguienteIndice));

            attributes.put("numeroCancion", (long) siguienteIndice);
            attributes.put("cancion", Convert.toMap(cancionSiguiente));
            attributes.put("isEnqueue", false);
            attributes.put("isEnd", false);
            attributes.put("offset", 0L);
            Persistencia.savePersistedAttributes(input, attributes);

            log.info("Reproduciendo siguiente canción [{}]: {}", siguienteIndice, cancionSiguiente.getTitulo());
            PlayDirective playDirective = Musica.playCancion(
                    PlayBehavior.REPLACE_ALL, cancionSiguiente, 0L, null
            );

            return input.getResponseBuilder()
                    .addDirective(playDirective)
                    .build();
        }

        log.info("Fin de la playlist alcanzado en índice {}", numeroCancion);
        attributes.put("isEnqueue", false);
        attributes.put("isEnd", true);
        Persistencia.savePersistedAttributes(input, attributes);

        return input.getResponseBuilder()
                .withSpeech("Ya estás en la última canción de la lista.")
                .withShouldEndSession(true)
                .build();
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