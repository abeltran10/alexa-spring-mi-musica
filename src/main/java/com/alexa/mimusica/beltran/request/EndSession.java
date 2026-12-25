package com.alexa.mimusica.beltran.request;

import com.alexa.mimusica.beltran.utils.Persistencia;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.RequestHandler;
import com.amazon.ask.model.Response;
import com.amazon.ask.model.SessionEndedRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.amazon.ask.request.Predicates.requestType;


import com.amazon.ask.model.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class EndSession implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(EndSession.class);

    @Override
    public boolean canHandle(HandlerInput input) {
        return input.matches(requestType(SessionEndedRequest.class));
    }

    @Override
    public Optional<Response> handle(HandlerInput input) {
        Request request = input.getRequestEnvelope().getRequest();
        if (request instanceof SessionEndedRequest endedRequest) {
            if (endedRequest.getError() != null) {
                log.warn("EndSession con error: reason={}, type={}, message={}",
                        endedRequest.getReason(),
                        endedRequest.getError().getType(),
                        endedRequest.getError().getMessage());
            } else {
                log.info("EndSession: reason={}", endedRequest.getReason());
            }
        } else {
            log.warn("EndSession con request inesperado: {}", request);
        }

        try {
            Persistencia.deletePersistedAttributes(input);
        } catch (RuntimeException ex) {
            log.error("No se pudieron eliminar los atributos persistidos al cerrar sesión", ex);
        }

        return input.getResponseBuilder().build();
    }
}
