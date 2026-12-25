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
public class PreviousIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PreviousIntent.class);

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        if (!input.matches(intentName("AMAZON.PreviousIntent"))) {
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
        log.info("Ejecutando AMAZON.PreviousIntent");

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Long numeroCancion = asLong(attributes.get("numeroCancion"));
        List<Map<String, Object>> playList = (List<Map<String, Object>>)attributes.get("playList");
        boolean isEnqueue = Boolean.TRUE.equals(asBoolean(attributes.get("isEnqueue")));

        if (playList == null || playList.isEmpty() || numeroCancion == null) {
            log.warn("Estado insuficiente para PreviousIntent: playList={}, numeroCancion={}", playList, numeroCancion);
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);
            return input.getResponseBuilder().build();
        }

        long indiceActual = isEnqueue ? Math.max(0L, numeroCancion - 1L) : numeroCancion;
        int anteriorIndice = (int) (indiceActual - 1L);

        Optional<Response> response;
        if (anteriorIndice >= 0 && anteriorIndice < playList.size()) {
            Cancion cancionAnterior = new Cancion(playList.get(anteriorIndice));

            attributes.put("numeroCancion", (long) anteriorIndice);
            attributes.put("cancion", Convert.toMap(cancionAnterior));
            attributes.put("isEnqueue", false);
            attributes.put("isEnd", false);
            Persistencia.savePersistedAttributes(input, attributes);

            log.info("Reproduciendo canción anterior [{}]: {}", anteriorIndice, cancionAnterior.getTitulo());
            PlayDirective playDirective = Musica.playCancion(
                    PlayBehavior.REPLACE_ALL, cancionAnterior, 0L, null
            );
            response = input.getResponseBuilder()
                    .addDirective(playDirective)
                    .build();
        } else {
            log.info("Inicio de la playlist alcanzado en índice {}", indiceActual);
            attributes.put("isEnqueue", false);
            Persistencia.savePersistedAttributes(input, attributes);
            response = input.getResponseBuilder()
                    .withSpeech("Ya estás en la primera canción de la lista.")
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
