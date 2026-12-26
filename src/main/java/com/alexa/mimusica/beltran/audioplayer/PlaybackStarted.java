package com.alexa.mimusica.beltran.audioplayer;

import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Convert;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Request;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlaybackStartedRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;

@Component
public class PlaybackStarted implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlaybackStarted.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(PlaybackStartedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        log.info("Ejecutando PlaybackStarted");

        Request request = input.getRequestEnvelope().getRequest();
        if (!(request instanceof PlaybackStartedRequest startedRequest)) {
            log.warn("Request inesperado en PlaybackStarted: {}", request);
            return input.getResponseBuilder().build();
        }

        String token = startedRequest.getToken();
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Long index = asLong(attributes.get("numeroCancion"));
        if (index == null || index == 0L) {
            attributes.put("isEnd", false);
        }

        List<Cancion> playList = Convert.toList(attributes.get("playList"), Cancion.class);
        if (playList != null && token != null) {
            playList.stream()
                    .filter(track -> track != null && Objects.equals(track.getToken(), token))
                    .findFirst()
                    .ifPresentOrElse(
                            track -> attributes.put("cancion", Convert.toMap(track)),
                            () -> log.warn("No se encontró canción en playList para token='{}'", token)
                    );
        }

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