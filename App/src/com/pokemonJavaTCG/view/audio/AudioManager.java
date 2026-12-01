package com.pokemonJavaTCG.view.audio;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.util.ValidationUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class AudioManager {
    private static final AudioManager INSTANCE = new AudioManager(AudioManager::openClip);

    @FunctionalInterface
    interface ClipLoader {
        Clip load(String path) throws IOException, UnsupportedAudioFileException, LineUnavailableException;
    }

    private final ClipLoader loader;
    private final Set<Clip> effects = new HashSet<>();
    private boolean muted;
    private String currentTrack;
    private Clip music;

    AudioManager(ClipLoader loader) {
        this.loader = loader;
    }

    public static AudioManager getInstance() {
        return INSTANCE;
    }

    public synchronized boolean isMuted() {
        return muted;
    }

    public synchronized void setMuted(boolean muted) {
        if (this.muted == muted) {
            return;
        }
        this.muted = muted;
        if (muted) {
            closeMusic();
            for (Clip effect : new ArrayList<>(effects)) {
                effect.stop();
                effect.close();
            }
            effects.clear();
        } else if (currentTrack != null) {
            startMusic();
        }
    }

    public synchronized void playMusic(String path) {
        if (!ValidationUtil.hasText(path)) {
            System.err.println("Invalid background music path: " + path);
            return;
        }
        if (path.equals(currentTrack) && (muted || music != null && music.isRunning())) {
            return;
        }
        closeMusic();
        currentTrack = path;
        if (!muted) {
            startMusic();
        }
    }

    public synchronized void stopMusic() {
        currentTrack = null;
        closeMusic();
    }

    public synchronized void playEffect(String path) {
        if (muted || !ValidationUtil.hasText(path)) {
            return;
        }
        Clip clip = null;
        try {
            clip = loader.load(path);
            Clip effect = clip;
            effects.add(effect);
            effect.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    synchronized (AudioManager.this) {
                        if (effects.remove(effect)) {
                            effect.close();
                        }
                    }
                }
            });
            effect.start();
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException exception) {
            if (clip != null) {
                effects.remove(clip);
                clip.close();
            }
            System.err.println("Unable to play audio " + path + ": " + exception.getMessage());
        }
    }

    private void startMusic() {
        Clip clip = null;
        try {
            clip = loader.load(currentTrack);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            music = clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException | IllegalArgumentException exception) {
            if (clip != null) {
                clip.close();
            }
            System.err.println("Unable to play background music " + currentTrack + ": " + exception.getMessage());
        }
    }

    private void closeMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }

    private static Clip openClip(String path)
            throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        URL resource = ResourceManager.findResource(path);
        if (resource == null) {
            throw new FileNotFoundException("Audio resource not found: " + path);
        }
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(resource)) {
            Clip clip = AudioSystem.getClip();
            try {
                clip.open(stream);
                return clip;
            } catch (IOException | LineUnavailableException | IllegalArgumentException exception) {
                clip.close();
                throw exception;
            }
        }
    }
}
