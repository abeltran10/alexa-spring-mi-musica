package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.utils.Musica;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.dispatcher.request.handler.impl.IntentRequestHandler;
import com.amazon.ask.model.IntentRequest;
import com.amazon.ask.model.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.alexa.mimusica.beltran.utils.Musica.isAudioPlaying;
import static com.amazon.ask.request.Predicates.intentName;

@Component
public class StopIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(StopIntent.class);

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("AMAZON.StopIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando AMAZON.StopIntent");

        if (isAudioPlaying(input)) {
            return input.getResponseBuilder()
                    .addDirective(Musica.stop())
                    .withSpeech("Música detenida")
                    .withShouldEndSession(true)
                    .build();
        }

        String speech = "¿Qué canción quieres escuchar? Si prefieres salir, di salir.";
        return input.getResponseBuilder()
                .withSpeech(speech)
                .withReprompt(speech)
                .withShouldEndSession(false)
                .build();
    }

}
