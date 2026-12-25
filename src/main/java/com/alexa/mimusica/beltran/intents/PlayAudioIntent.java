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
public class PlayAudioIntent implements IntentRequestHandler {

    private static final Logger log = LoggerFactory.getLogger(PlayAudioIntent.class);
    private static final String REPROMPT_DEFAULT = "¿Qué quieres escuchar?";

    private final CancionDAO cancionDAO;

    public PlayAudioIntent(CancionDAO cancionDAO) {
        this.cancionDAO = Objects.requireNonNull(cancionDAO, "CancionDAO must not be null");
    }

    @Override
    public boolean canHandle(HandlerInput input, IntentRequest intentRequest) {
        return input.matches(intentName("PlayAudioIntent"));
    }

    @Override
    public Optional<Response> handle(HandlerInput input, IntentRequest intentRequest) {
        log.info("Ejecutando PlayAudioIntent");

        String disco = cleanSlot(Slots.getSlots(input, "disco"));
        String grupo = cleanSlot(Slots.getSlots(input, "grupo"));
        String titulo = cleanSlot(Slots.getSlots(input, "titulo"));

        if (grupo == null && titulo != null && titulo.contains(" de ")) {
            int lastDe = titulo.lastIndexOf(" de ");
            grupo = cleanSlot(titulo.substring(lastDe + 4));
            titulo = cleanSlot(titulo.substring(0, lastDe));
            log.info("Slot rescatado desde titulo -> titulo='{{}}', grupo='{{}}'", titulo, grupo);
        }

        PlaybackSelection selection = resolvePlayback(disco, grupo, titulo);

        if (selection.cancion() == null) {
            return input.getResponseBuilder()
                    .withSpeech(selection.speech())
                    .withReprompt(REPROMPT_DEFAULT)
                    .build();
        }

        persistPlaybackState(input, selection);

        Cancion cancion = selection.cancion();
        log.info("Reproduciendo canción: {{}}", cancion.getTitulo());

        PlayDirective playDirective = Musica.playCancion(PlayBehavior.REPLACE_ALL, cancion, 0L, null);

        return input.getResponseBuilder()
                .withSpeech(selection.speech())
                .addDirective(playDirective)
                .withShouldEndSession(true)
                .build();
    }

    private PlaybackSelection resolvePlayback(String disco, String grupo, String titulo) {
        if (disco != null) {
            return selectByDisco(grupo, disco);
        }
        if (titulo != null) {
            return selectByTitulo(grupo, titulo);
        }
        return selectByGrupo(grupo);
    }

    private PlaybackSelection selectByDisco(String grupo, String disco) {
        log.info("Buscando disco '{{}}' del grupo '{{}}'", disco, grupo);
        List<Cancion> playList = cancionDAO.getCancionesByGrupoDisco(grupo, disco);
        if (playList.isEmpty()) {
            return new PlaybackSelection(
                    null,
                    null,
                    0,
                    "No existe el disco " + disco + " de " + safeLabel(grupo) + ". " + REPROMPT_DEFAULT
            );
        }
        Cancion cancion = playList.get(0);
        return new PlaybackSelection(
                cancion,
                playList,
                0,
                "Reproduciendo el disco " + cancion.getDisco() + " de " + cancion.getAutor()
        );
    }

    private PlaybackSelection selectByTitulo(String grupo, String titulo) {
        log.info("Buscando canción '{{}}' del grupo '{{}}'", titulo, grupo);
        Cancion cancion = cancionDAO.getCancionByAutorTituloDisco(grupo, titulo, null);
        if (cancion == null) {
            return new PlaybackSelection(
                    null,
                    null,
                    null,
                    "No existe la canción " + titulo + " de " + safeLabel(grupo) + ". " + REPROMPT_DEFAULT
            );
        }
        return new PlaybackSelection(
                cancion,
                null,
                null,
                "Reproduciendo la canción " + cancion.getTitulo() + " de " + cancion.getAutor()
        );
    }

    private PlaybackSelection selectByGrupo(String grupo) {
        log.info("Buscando canciones del grupo '{{}}'", grupo);
        List<Cancion> playList = cancionDAO.getCancionesByGrupo(grupo);
        if (playList.isEmpty()) {
            return new PlaybackSelection(
                    null,
                    null,
                    0,
                    "No existe el grupo " + safeLabel(grupo) + ". " + REPROMPT_DEFAULT
            );
        }
        Cancion cancion = playList.get(0);
        return new PlaybackSelection(
                cancion,
                playList,
                0,
                "Reproduciendo canciones de " + cancion.getAutor()
        );
    }

    private void persistPlaybackState(HandlerInput input, PlaybackSelection selection) {
        Map<String, Object> attributes = Persistencia.getPersistedAttributes(input);
        attributes.put("numeroCancion", selection.numeroCancion());
        List<Map<String, Object>> mapList = (selection.playList() != null)
                ? Convert.toMapList(selection.playList())
                : null;
        attributes.put("playList", mapList);
        attributes.put("cancion", Convert.toMap(selection.cancion()));
        Persistencia.savePersistedAttributes(input, attributes);
    }



    private static String safeLabel(String value) {
        return value != null ? value : "ese grupo";
    }

    private record PlaybackSelection(
            Cancion cancion,
            List<Cancion> playList,
            Integer numeroCancion,
            String speech
    ) { }
}
