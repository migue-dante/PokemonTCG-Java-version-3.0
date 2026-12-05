package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;

public final class ObjectCatalog {

    private ObjectCatalog() {
    }

    public static ObjectCard createPotion() {
        return new PotionCard();
    }

    public static ObjectCard createPokeBall() {
        return new PokeBallCard();
    }

    public static ObjectCard createSpeedBoost() {
        return new SpeedBoostCard();
    }

    public static ArrayList<ObjectCard> createAllObjectCards() {
        ArrayList<ObjectCard> cards = new ArrayList<>();
        cards.add(createPotion());
        cards.add(createPokeBall());
        cards.add(createSpeedBoost());
        return cards;
    }

    public static ObjectCard createCardByName(String cardName) {
        if ("Pocion".equals(cardName)) {
            return createPotion();
        }
        if ("Poke Ball".equals(cardName)) {
            return createPokeBall();
        }
        if ("Turbo Velocidad".equals(cardName)) {
            return createSpeedBoost();
        }
        return null;
    }
}
