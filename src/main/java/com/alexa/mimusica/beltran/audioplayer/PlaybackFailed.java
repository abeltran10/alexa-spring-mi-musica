package com.alexa.mimusica.beltran.audioplayer;

import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.interfaces.audioplayer.PlaybackFailedRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;

import com.amazon.ask.model.Request;
import com.amazon.ask.model.interfaces.audioplayer.Error;
import com.amazon.ask.model.interfaces.audioplayer.ErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@Component
public class PlaybackFailed implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlaybackFailed.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(PlaybackFailedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        log.info("Ejecutando PlaybackFailed");

        Request request = input.getRequestEnvelope().getRequest();
        if (request instanceof PlaybackFailedRequest failedRequest) {
            Error error = failedRequest.getError();
            ErrorType errorType = error != null ? error.getType() : null;
            String message = error != null ? error.getMessage() : null;
            log.error("Error en AudioPlayer: type={}, token={}, message={}",
                    errorType, failedRequest.getToken(), message);
        } else {
            log.warn("Request inesperado en PlaybackFailed: {}", request);
        }

        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        attributes.put("isPlayback", false);
        attributes.put("isEnqueue", false);
        Persistencia.savePersistedAttributes(input, attributes);

        return input.getResponseBuilder().build();
    }
}
