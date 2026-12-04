package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public final class TrainerCatalog {

    private TrainerCatalog() {
    }

    public static TrainerCard createProfessorResearch() {
        return new ProfessorResearchCard();
    }

    public static TrainerCard createMisty() {
        return new MistyCard();
    }

    public static ArrayList<TrainerCard> createAllTrainerCards() {
        ArrayList<TrainerCard> cards = new ArrayList<>();
        cards.add(createProfessorResearch());
        cards.add(createMisty());
        return cards;
    }

    public static TrainerCard createCardByName(String cardName) {
        if ("Investigacion del Profesor".equals(cardName)) {
            return createProfessorResearch();
        }
        if ("Misty".equals(cardName)) {
            return createMisty();
        }
        return null;
    }
}
