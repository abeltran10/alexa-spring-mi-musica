package com.alexa.mimusica.beltran.audioplayer;

import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Convert;
import com.alexa.mimusica.beltran.utils.Musica;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Request;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlayBehavior;
import com.amazon.ask.model.interfaces.audioplayer.PlayDirective;
import com.amazon.ask.model.interfaces.audioplayer.PlaybackNearlyFinishedRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;

@Component
public class PlaybackNearlyFinished implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlaybackNearlyFinished.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(PlaybackNearlyFinishedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        log.info("Ejecutando PlaybackNearlyFinished");

        Request request = input.getRequestEnvelope().getRequest();
        String requestToken = (request instanceof PlaybackNearlyFinishedRequest nearlyFinished)
                ? nearlyFinished.getToken()
                : null;

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Long numeroCancion = asLong(attributes.get("numeroCancion"));
        List<Cancion> playList = Convert.toList(attributes.get("playList"), Cancion.class);

        if (playList == null || playList.isEmpty() || numeroCancion == null) {
            log.warn("Estado insuficiente para encolar siguiente pista: playListSize={}, numeroCancion={}",
                    playList != null ? playList.size() : null, numeroCancion);
            return input.getResponseBuilder().build();
        }

        Cancion cancionActual = Convert.toObject(attributes.get("cancion"), Cancion.class);
        if (cancionActual == null) {
            log.warn("No hay canción actual persistida para obtener expectedPreviousToken");
            return input.getResponseBuilder().build();
        }

        String previousToken = cancionActual.getToken() != null ? cancionActual.getToken() : requestToken;

        int indiceActual = numeroCancion.intValue();
        int siguienteIndice = indiceActual + 1;

        if (indiceActual >= 0 && siguienteIndice < playList.size()) {
            Cancion siguienteCancion = playList.get(siguienteIndice);
            if (siguienteCancion == null) {
                log.warn("Entrada inválida en playList para índice {}", siguienteIndice);
                return input.getResponseBuilder().build();
            }

            PlayDirective playDirective = Musica.playCancion(
                    PlayBehavior.ENQUEUE,
                    siguienteCancion,
                    0L,
                    previousToken
            );

            attributes.put("numeroCancion", (long) siguienteIndice);
            attributes.put("isEnqueue", true);
            Persistencia.savePersistedAttributes(input, attributes);

            log.info("Encolada canción [{}]: {} (prevToken={})",
                    siguienteIndice, siguienteCancion.getTitulo(), previousToken);

            return input.getResponseBuilder()
                    .addDirective(playDirective)
                    .build();
        }

        log.info("No hay más canciones para encolar (índice actual={})", indiceActual);
        attributes.put("isEnqueue", false);
        Persistencia.savePersistedAttributes(input, attributes);

        return input.getResponseBuilder().build();
    }

    private static Long asLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        return null;
    }
}
