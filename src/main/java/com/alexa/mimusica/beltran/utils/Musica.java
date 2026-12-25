package com.alexa.mimusica.beltran.utils;

import com.alexa.mimusica.beltran.model.Cancion;
import com.amazon.ask.dispatcher.request.handler.HandlerInput;
import com.amazon.ask.model.interfaces.audioplayer.*;


public class Musica {

    public Musica() {

    }

    public static PlayDirective playCancion (PlayBehavior playBehavior, Cancion cancion, Long offset, String expectedPreviousToken) {
        Stream stream = Stream.builder()
                .withUrl(cancion.getUbicacion())
                .withToken(cancion.getToken())
                .withOffsetInMilliseconds(offset)
                .withExpectedPreviousToken(expectedPreviousToken)
                .build();

        AudioItem item = AudioItem.builder().withStream(stream).build();

        PlayDirective playDirective = PlayDirective.builder()
                .withPlayBehavior(playBehavior)
                .withAudioItem(item)
                .build();

        return playDirective;
    }

    public static StopDirective stop() {
            return StopDirective.builder().build();
    }

    public static PlayerActivity getPlayerActivity(HandlerInput input) {
        if (input == null
                || input.getRequestEnvelope() == null
                || input.getRequestEnvelope().getContext() == null
                || input.getRequestEnvelope().getContext().getAudioPlayer() == null) {
            return null;
        }
        return input.getRequestEnvelope().getContext().getAudioPlayer().getPlayerActivity();
    }

    public static boolean isPlayerActivity(HandlerInput input, PlayerActivity... activities) {
        PlayerActivity current = getPlayerActivity(input);
        if (current == null || activities == null) {
            return false;
        }
        for (PlayerActivity activity : activities) {
            if (current == activity) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAudioPlaying(HandlerInput input) {
        return isPlayerActivity(input, PlayerActivity.PLAYING, PlayerActivity.PAUSED);
    }

}
