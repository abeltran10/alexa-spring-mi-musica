package com.alexa.mimusica.beltran.audioplayer;

import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlaybackStoppedRequest;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;

import com.amazon.ask.model.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class PlaybackStopped implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlaybackStopped.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(PlaybackStoppedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        log.info("Ejecutando PlaybackStopped");

        Request request = input.getRequestEnvelope().getRequest();
        long offset = 0L;
        if (request instanceof PlaybackStoppedRequest stoppedRequest) {
            Long reportedOffset = stoppedRequest.getOffsetInMilliseconds();
            offset = (reportedOffset != null && reportedOffset >= 0L) ? reportedOffset : 0L;
        }

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        attributes.put("offset", offset);
        attributes.put("isPlayback", false);

        Persistencia.savePersistedAttributes(input, attributes);

        log.info("Reproducción detenida en offset={} ms", offset);
        return input.getResponseBuilder().build();
    }
}
