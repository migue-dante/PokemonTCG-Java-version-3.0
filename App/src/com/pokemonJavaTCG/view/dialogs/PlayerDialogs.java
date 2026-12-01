package com.pokemonJavaTCG.view.dialogs;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class PlayerDialogs {
    private PlayerDialogs() {
    }

    public static void showMissingPlayerData(Component parent) {
        JOptionPane.showMessageDialog(parent, "Debe ingresar el nombre y seleccionar un deck.",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
}
