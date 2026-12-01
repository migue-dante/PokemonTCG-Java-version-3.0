package com.pokemonJavaTCG.view.dialogs;

import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;

public final class BattleDialogs {
    private final Component parent;

    public BattleDialogs(Component parent) {
        this.parent = parent;
    }

    public void showPreparation(String playerName) {
        showInformation("Preparación de " + playerName + ".\nQue el otro jugador no mire la pantalla.",
                "Preparación");
    }

    public PokemonCard chooseBasicPokemon(List<PokemonCard> basics, String playerName, String message,
            boolean allowFinish) {
        String[] options = pokemonOptions(basics, true, allowFinish);
        if (options.length == 0) {
            return null;
        }
        int choice = showOptions(message, playerName, options);
        return selectedItem(basics, choice);
    }

    public Attack chooseAttack(PokemonCard attacker) {
        List<Attack> attacks = attacker.getAttacks();
        String[] options = attackOptions(attacks);
        int choice = showOptions("Selecciona el ataque de " + attacker.getName() + ":", "Atacar", options);
        return selectedItem(attacks, choice);
    }

    public PokemonCard chooseNewActivePokemon(String playerName, List<PokemonCard> bench) {
        String[] options = pokemonOptions(bench, true, false);
        int choice = -1;
        while (choice < 0) {
            choice = showOptions(playerName + ", elige tu nuevo Pokémon activo:", "Nuevo Pokémon activo", options);
        }
        return selectedItem(bench, choice);
    }

    public PokemonCard chooseRetreatPokemon(String activeName, int retreatCost, List<PokemonCard> bench) {
        String[] options = pokemonOptions(bench, true, false);
        int choice = showOptions("¿Qué Pokémon de la banca reemplaza a " + activeName
                + "? (costo: " + retreatCost + " energía)", "Retirada", options);
        return selectedItem(bench, choice);
    }

    public PokemonCard chooseWaterPokemon(List<PokemonCard> pokemon) {
        int choice = showOptions("¿A qué Pokémon de Agua le das la energía?", "Misty",
                pokemonOptions(pokemon, false, false));
        return selectedItem(pokemon, choice);
    }

    public boolean confirmBenchSelection(String pokemonName) {
        return confirm("¿Deseas seleccionar a " + pokemonName + " para ponerlo en la banca?", "Banca");
    }

    public boolean confirmPotion(String cardName) {
        return confirm("¿Deseas usar " + cardName + "? Luego selecciona el Pokémon que quieres curar.",
                "Usar Poción");
    }

    public boolean confirmCard(String cardName) {
        return confirm("¿Deseas usar " + cardName + "?", "Usar carta");
    }

    public void showEvolutionInstructions() {
        showInformation("Selecciona un Pokémon de tu equipo para evolucionarlo.", "Evolucionar");
    }

    public void showEvolution(String pokemonName, String evolutionName) {
        showInformation("¡" + pokemonName + " evolucionó a " + evolutionName + "!", "Evolución");
    }

    public void showAttackResult(String result) {
        showInformation(result, "Ataque");
    }

    public void showWinner(String winner) {
        showInformation("¡" + winner + " gana la partida!", "Partida terminada");
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(parent, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void showInformation(String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private int showOptions(String message, String title, String[] options) {
        return JOptionPane.showOptionDialog(parent, message, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
    }

    static String[] pokemonOptions(List<PokemonCard> pokemon, boolean showHealth, boolean allowFinish) {
        String[] options = new String[pokemon.size() + (allowFinish ? 1 : 0)];
        for (int i = 0; i < pokemon.size(); i++) {
            PokemonCard card = pokemon.get(i);
            options[i] = card.getName() + (showHealth ? " (" + card.getHealthPoints() + " PS)" : "");
        }
        if (allowFinish) {
            options[options.length - 1] = "Terminar";
        }
        return options;
    }

    static String[] attackOptions(List<Attack> attacks) {
        String[] options = new String[attacks.size()];
        for (int i = 0; i < attacks.size(); i++) {
            Attack attack = attacks.get(i);
            options[i] = attack.getName() + " (" + attack.getBaseDamage() + " de daño - Costo: "
                    + attack.getEnergyCost() + ")";
        }
        return options;
    }

    static <T> T selectedItem(List<T> items, int choice) {
        return choice >= 0 && choice < items.size() ? items.get(choice) : null;
    }
}
