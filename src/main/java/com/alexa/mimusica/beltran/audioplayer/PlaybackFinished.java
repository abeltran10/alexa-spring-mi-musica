package com.alexa.mimusica.beltran.audioplayer;

import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Convert;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlaybackFinishedRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;

@Component
public class PlaybackFinished implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlaybackFinished.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(PlaybackFinishedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        log.info("Ejecutando PlaybackFinished");

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);

        Long index = asLong(attributes.get("numeroCancion"));
        List<Cancion> playList = Convert.toList(attributes.get("playList"), Cancion.class); ;
        boolean isEnqueue = Boolean.TRUE.equals(asBoolean(attributes.get("isEnqueue")));

        attributes.put("offset", 0L);

        boolean reachedEnd = isPlaylistEnd(index, playList, isEnqueue);
        if (reachedEnd) {
            attributes.put("isEnd", true);
            attributes.put("isEnqueue", false);
            log.info("Fin de la reproducción detectado (isEnd=true, index={})", index);
        } else {
            attributes.put("isEnd", false);
            log.info("Canción finalizada con continuación pendiente (index={}, isEnqueue={})", index, isEnqueue);
        }

        Persistencia.savePersistedAttributes(input, attributes);

        return input.getResponseBuilder().build();
    }

    private static boolean isPlaylistEnd(Long index, List<Cancion> playList, boolean isEnqueue) {
        if (index == null) {
            return true;
        }
        if (playList == null || playList.isEmpty()) {
            return !isEnqueue;
        }
        long effectiveIndex = isEnqueue ? index : index + 1L;
        return effectiveIndex >= playList.size();
    }

    private static Long asLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        return null;
    }

    private static Boolean asBoolean(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null ? Boolean.parseBoolean(value.toString()) : null;
    }
}
