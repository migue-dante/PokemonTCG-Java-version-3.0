package com.pokemonJavaTCG.view.data;

public final class VisualPokemonData {
    private final String name;
    private final String spritePath;
    private final String audioPath;
    private final int currentHp;
    private final int maxHp;
    private final String energyDisplayName;
    private final int energyCount;
    private final String stage;

    public VisualPokemonData(String name, String spritePath, String audioPath, int currentHp, int maxHp,
            String energyDisplayName, int energyCount, String stage) {
        this.name = name;
        this.spritePath = spritePath;
        this.audioPath = audioPath;
        this.currentHp = currentHp;
        this.maxHp = maxHp;
        this.energyDisplayName = energyDisplayName;
        this.energyCount = energyCount;
        this.stage = stage;
    }

    public String getName() { return name; }
    public String getSpritePath() { return spritePath; }
    public String getAudioPath() { return audioPath; }
    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public String getEnergyDisplayName() { return energyDisplayName; }
    public int getEnergyCount() { return energyCount; }
    public String getStage() { return stage; }
}
