package com.alexa.mimusica.beltran.intents;

import com.alexa.mimusica.beltran.dao.CancionDAO;
import com.alexa.mimusica.beltran.model.Cancion;
import com.alexa.mimusica.beltran.utils.Convert;
import com.alexa.mimusica.beltran.utils.Musica;
import com.alexa.mimusica.beltran.utils.Persistencia;
import com.alexa.mimusica.beltran.utils.Slots;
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

import static com.alexa.mimusica.beltran.utils.Slots.cleanSlot;
import static com.amazon.ask.request.Predicates.intentName;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@Component
public class PlayListIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlayListIntent.class);
    private static final String REPROMPT_DEFAULT = "¿Qué quieres escuchar?";
    private static final int FIRST_TRACK_INDEX = 0;

    private final CancionDAO cancionDAO;

    public PlayListIntent(CancionDAO cancionDAO) {
        this.cancionDAO = Objects.requireNonNull(cancionDAO, "CancionDAO must not be null");
    }

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("PlayListIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando PlayListIntent");

        String usuario = cleanSlot(Slots.getSlots(input, "usuario"));
        log.info("usuario='{}'", usuario);

        if (usuario == null) {
            return input.getResponseBuilder()
                    .withSpeech("No he entendido de qué usuario quieres la lista. " + REPROMPT_DEFAULT)
                    .withReprompt(REPROMPT_DEFAULT)
                    .build();
        }

        List<Cancion> playList = cancionDAO.getPlaylistByUsuario(usuario);
        if (playList == null || playList.isEmpty()) {
            return input.getResponseBuilder()
                    .withSpeech("No he encontrado canciones en la lista de " + usuario + ". " + REPROMPT_DEFAULT)
                    .withReprompt(REPROMPT_DEFAULT)
                    .build();
        }

        Cancion cancion = playList.get(FIRST_TRACK_INDEX);
        persistPlaybackState(input, usuario, playList, cancion);

        PlayDirective playDirective = Musica.playCancion(PlayBehavior.REPLACE_ALL, cancion, 0L, null);
        String propietario = (cancion.getPropietario() != null && !cancion.getPropietario().isBlank())
                ? cancion.getPropietario()
                : usuario;
        String speech = "Reproduciendo la lista de canciones de " + propietario;

        return input.getResponseBuilder()
                .withSpeech(speech)
                .addDirective(playDirective)
                .withShouldEndSession(true)
                .build();
    }

    private void persistPlaybackState(
            HandlerInput input,
            String usuario,
            List<Cancion> playList,
            Cancion cancion
    ) {
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        attributes.put("usuario", usuario);
        attributes.put("numeroCancion", FIRST_TRACK_INDEX);
        attributes.put("playList", Convert.toMapList(playList));
        attributes.put("cancion", Convert.toMap(cancion));
        Persistencia.savePersistedAttributes(input, attributes);
    }
}