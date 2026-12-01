package com.pokemonJavaTCG.view.components;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.audio.AudioManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public final class SoundToggleButton extends JButton {
    private final AudioManager audio;
    private final ImageIcon soundIcon;
    private final ImageIcon muteIcon;

    public SoundToggleButton(AudioManager audio) {
        this.audio = audio;
        soundIcon = ResourceManager.loadIcon("/images/windowsAccessories/sound.png", 22, 22);
        muteIcon = ResourceManager.loadIcon("/images/windowsAccessories/mute.png", 22, 22);
        setPreferredSize(new Dimension(28, 28));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addActionListener(event -> {
            audio.setMuted(!audio.isMuted());
            updateState();
        });
        updateState();
    }

    private void updateState() {
        boolean muted = audio.isMuted();
        ImageIcon icon = muted ? muteIcon : soundIcon;
        String label = muted ? "Activar sonido" : "Silenciar sonido";
        setIcon(icon);
        setText(icon == null ? (muted ? "M" : "S") : null);
        setToolTipText(label);
        getAccessibleContext().setAccessibleName(label);
    }
}
