package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.ThemeManager;
import com.pokemonJavaTCG.view.audio.BackgroundMusic;
import com.pokemonJavaTCG.view.audio.AudioManager;
import com.pokemonJavaTCG.view.components.PokemonSlotPanel;
import com.pokemonJavaTCG.view.components.RoundedPanel;
import com.pokemonJavaTCG.view.dialogs.BattleDialogs;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Hand;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.TrainerCard;

public class GameWindows extends JPanel {

    private final BattleDialogs dialogs = new BattleDialogs(this);
    // Rutas y colores
    private static final String BG_PATH = "/images/backgrounds/Bosque_Verde_HGSS.png";
    private static final String LOGO3_PATH = "/images/windowsAccessories/logo3.png";
    private static final String ENERGY_BASE_PATH = "/images/typesPokemons/typesEnergy/";

    private static final Color BLUE_COLOR = new Color(14, 76, 117);
    private static final Color CARD_COLOR = new Color(208, 214, 222, 235);
    private static final Color SELECTION_BORDER_COLOR = new Color(255, 204, 0);

    // Modos de acción
    private static final String MODE_NONE = "NONE";
    private static final String MODE_ENERGY = "ENERGY";
    private static final String MODE_EVOLVE = "EVOLVE";
    private static final String MODE_PLACE_BENCH = "PLACE_BENCH";

    // Componentes visuales
    private Image backgroundImage;
    private JLabel playerTwoScoreLabel;
    private JLabel playerOneScoreLabel;
    private JLabel turnLabel;
    private JTextArea eventLogArea;

    private PokemonSlotPanel playerTwoActiveSlot;
    private PokemonSlotPanel playerTwoBenchSlotOne;
    private PokemonSlotPanel playerTwoBenchSlotTwo;
    private PokemonSlotPanel playerOneActiveSlot;
    private PokemonSlotPanel playerOneBenchSlotOne;
    private PokemonSlotPanel playerOneBenchSlotTwo;

    private JPanel handCardsPanel;
    private JButton energyButton;
    private JButton evolveButton;
    private JButton attackButton;
    private JButton retreatButton;
    private JButton endTurnButton;
    private JLabel fieldEnergyIconLabel;

    // Estado de la partida
    private String playerOneName;
    private String playerOneDeck;
    private String playerTwoName;
    private String playerTwoDeck;
    private int playerOnePoints = 0;
    private int playerTwoPoints = 0;
    private int playerOneDeckCount = 0;
    private int playerTwoDeckCount = 0;
    private boolean gameFinished;
    private int currentPlayer = 1;
    private boolean fieldEnergyAvailable = true;
    private String currentFieldEnergy = "Fire";

    private List<VisualCardData> playerOneHand = new ArrayList<>();
    private List<VisualCardData> playerTwoHand = new ArrayList<>();
    private PokemonCard[] playerOneBenchOrder = new PokemonCard[2];
    private PokemonCard[] playerTwoBenchOrder = new PokemonCard[2];
    private int pendingBenchSlot = -1;

    private String currentMode = MODE_NONE;
    private int selectedCardIndex = -1;
    private JLabel selectedCardLabel = null;
    private PokemonCard selectedBenchPokemon = null;

    // Solo se lee el modelo
    private final GameController controller;
    private Game game;

    public GameWindows(GameController controller, String playerOneName, String playerOneDeck,
            String playerTwoName, String playerTwoDeck) {
        this.controller = controller;
        this.playerOneName = playerOneName;
        this.playerOneDeck = playerOneDeck;
        this.playerTwoName = playerTwoName;
        this.playerTwoDeck = playerTwoDeck;
        this.currentFieldEnergy = mapDeckToEnergy(playerOneDeck);

        loadBackground();
        initComponents();
        BackgroundMusic.playBattle();
    }

    // =========================================================
    // ACTUALIZACIÓN DESDE EL CONTROLADOR
    // =========================================================

    public void refresh(Game game) {
        this.game = game;
        if (game == null || game.getCurrentPlayer() == null) {
            return;
        }
        loadPlayerField(1, game.getPlayerOne(), playerOneDeck, playerOneBenchOrder);
        loadPlayerField(2, game.getPlayerTwo(), playerTwoDeck, playerTwoBenchOrder);
        pendingBenchSlot = -1;

        if (game.getCurrentPlayer() == game.getPlayerOne()) {
            currentPlayer = 1;
        } else {
            currentPlayer = 2;
        }
        currentFieldEnergy = mapDeckToEnergy(getCurrentPlayerDeck());
        fieldEnergyAvailable = game.getCurrentPlayer().getAvailableEnergy() > 0;
        clearSelection();
        updateTurnVisualState();
    }

    private void loadPlayerField(int playerNumber, Player player, String deckName, PokemonCard[] benchOrder) {
        String energyType = mapDeckToEnergy(deckName);
        syncBenchSlots(player.getBank(), benchOrder);

        setPokemonSlot(playerNumber, 0, toVisualPokemon(player.getActivePokemon(), energyType));
        setPokemonSlot(playerNumber, 1, toVisualPokemon(benchOrder[0], energyType));
        setPokemonSlot(playerNumber, 2, toVisualPokemon(benchOrder[1], energyType));
        setPlayerHand(playerNumber, toVisualHand(player.getHand()));
        if (playerNumber == 1) {
            playerOneDeckCount = player.getDeck().size();
        } else {
            playerTwoDeckCount = player.getDeck().size();
        }
        setPlayerPoints(playerNumber, player.getPrizePoints());
    }

    // Ubicar banca en pantalla
    private void syncBenchSlots(ArrayList<PokemonCard> bank, PokemonCard[] benchOrder) {
        List<Integer> freedSlots = new ArrayList<>();
        for (int i = 0; i < benchOrder.length; i++) {
            if (benchOrder[i] != null && !bank.contains(benchOrder[i])) {
                benchOrder[i] = null;
                freedSlots.add(i);
            }
        }
        for (PokemonCard pokemon : bank) {
            if (benchOrder[0] == pokemon || benchOrder[1] == pokemon) {
                continue;
            }
            int slot;
            if (!freedSlots.isEmpty()) {
                slot = freedSlots.remove(0);
            } else if (pendingBenchSlot >= 0 && benchOrder[pendingBenchSlot] == null) {
                slot = pendingBenchSlot;
            } else if (benchOrder[0] == null) {
                slot = 0;
            } else {
                slot = 1;
            }
            benchOrder[slot] = pokemon;
        }
    }

    private VisualPokemonData toVisualPokemon(PokemonCard pokemon, String energyType) {
        if (pokemon == null) {
            return null;
        }
        ArrayList<Attack> attackList = pokemon.getAttacks();
        String[] attackNames = new String[attackList.size()];
        int[] attackDamages = new int[attackList.size()];
        int[] energyCosts = new int[attackList.size()];
        for (int i = 0; i < attackList.size(); i++) {
            attackNames[i] = attackList.get(i).getName();
            attackDamages[i] = attackList.get(i).getBaseDamage();
            energyCosts[i] = attackList.get(i).getEnergyCost();
        }

        VisualPokemonData data = new VisualPokemonData(pokemon.getName(), pokemon.getImagePath(),
                pokemon.getAudioPath(), pokemon.getHealthPoints(), pokemon.getMaxHealthPoints(),
                pokemon.getRetreatCost(), attackNames, attackDamages, energyCosts);
        data.energyType = energyType;
        data.energyDisplayName = getEnergyDisplayName(energyType);
        data.energyCount = pokemon.getAttachedEnergy();
        data.stage = getStageName(pokemon);
        return data;
    }

    private String getStageName(PokemonCard pokemon) {
        if (pokemon.getPhase() == 2) {
            return "Fase 1";
        }
        if (pokemon.getPhase() == 3) {
            return "Fase 2";
        }
        return "Básico";
    }

    private List<VisualCardData> toVisualHand(Hand hand) {
        List<VisualCardData> visualHand = new ArrayList<>();
        for (AbstractCard card : hand.getCards()) {
            if (card instanceof PokemonCard) {
                PokemonCard pokemon = (PokemonCard) card;
                VisualPokemonData pokemonData = toVisualPokemon(pokemon, "");
                visualHand.add(new VisualCardData(pokemon.getName(), "POKEMON", pokemon.getImagePath(),
                        pokemon.getEvolvesFrom(), pokemonData));
            } else {
                String category = "OBJETO";
                if (card instanceof TrainerCard) {
                    category = "ENTRENADOR";
                }
                visualHand.add(new VisualCardData(card.getName(), category, buildSpritePath(card), null, null));
            }
        }
        return visualHand;
    }

    private String buildSpritePath(AbstractCard card) {
        if (card instanceof PokemonCard) {
            return ((PokemonCard) card).getImagePath();
        }
        String name = card.getName();
        if (name.equals("Pocion") || name.equals("Poción")) {
            return "/images/objects/potion.png";
        }
        if (name.equals("Poke Ball")) {
            return "/images/objects/pokeball.png";
        }
        if (name.equals("Turbo Velocidad")) {
            return "/images/objects/x-speed.png";
        }
        if (name.equals("Investigacion del Profesor")) {
            return "/images/trainers/oak.png";
        }
        if (name.equals("Misty")) {
            return "/images/trainers/misty.png";
        }
        return null;
    }

    // =========================================================
    // CONSTRUCCIÓN DE INTERFAZ
    // =========================================================

    private void loadBackground() {
        URL resourceUrl = ResourceManager.findResource(BG_PATH);
        if (resourceUrl != null) {
            backgroundImage = new ImageIcon(resourceUrl).getImage();
        } else {
            System.err.println("Background resource not found: " + BG_PATH);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 26, getWidth(), 418, this);
        }
    }

    private void initComponents() {
        setLayout(null);
        setPreferredSize(new Dimension(800, 500));

        // Barras superior e inferior
        JPanel topRedBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(topRedBar);
        topRedBar.setBounds(0, 0, 800, 26);
        add(topRedBar);

        JPanel bottomRedBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(bottomRedBar);
        bottomRedBar.setLayout(null);
        bottomRedBar.setBounds(0, 444, 800, 56);
        add(bottomRedBar);

        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = ResourceManager.loadIcon(LOGO3_PATH, 215, 50);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        }
        logoLabel.setBounds(10, 3, 215, 50);
        bottomRedBar.add(logoLabel);

        // Energía del campo
        RoundedPanel fieldEnergyPanel = new RoundedPanel(20, CARD_COLOR);
        fieldEnergyPanel.setLayout(null);
        fieldEnergyPanel.setBounds(455, 8, 195, 40);
        bottomRedBar.add(fieldEnergyPanel);

        JLabel fieldEnergyTextLabel = new JLabel("Energía del campo", SwingConstants.CENTER);
        fieldEnergyTextLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldEnergyTextLabel.setBounds(8, 10, 120, 20);
        fieldEnergyPanel.add(fieldEnergyTextLabel);

        fieldEnergyIconLabel = new JLabel("", SwingConstants.CENTER);
        fieldEnergyIconLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        fieldEnergyIconLabel.setBounds(130, 8, 56, 24);
        fieldEnergyPanel.add(fieldEnergyIconLabel);

        endTurnButton = createBlueButton("Pasar turno", 15);
        endTurnButton.setBounds(660, 6, 130, 44);
        bottomRedBar.add(endTurnButton);

        // Marcadores y turno
        RoundedPanel playerTwoScorePanel = new RoundedPanel(25, CARD_COLOR);
        playerTwoScorePanel.setLayout(null);
        playerTwoScorePanel.setBounds(12, 32, 205, 34);
        add(playerTwoScorePanel);

        playerTwoScoreLabel = new JLabel(playerTwoName + ": 0/3", SwingConstants.CENTER);
        playerTwoScoreLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        playerTwoScoreLabel.setBounds(5, 4, 195, 26);
        playerTwoScorePanel.add(playerTwoScoreLabel);

        RoundedPanel turnPanel = new RoundedPanel(20, BLUE_COLOR);
        turnPanel.setLayout(null);
        turnPanel.setBounds(305, 34, 190, 30);
        add(turnPanel);

        turnLabel = new JLabel("", SwingConstants.CENTER);
        turnLabel.setForeground(Color.WHITE);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        turnLabel.setBounds(5, 3, 180, 24);
        turnPanel.add(turnLabel);

        RoundedPanel playerOneScorePanel = new RoundedPanel(25, CARD_COLOR);
        playerOneScorePanel.setLayout(null);
        playerOneScorePanel.setBounds(583, 32, 205, 34);
        add(playerOneScorePanel);

        playerOneScoreLabel = new JLabel(playerOneName + ": 0/3", SwingConstants.CENTER);
        playerOneScoreLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        playerOneScoreLabel.setBounds(5, 4, 195, 26);
        playerOneScorePanel.add(playerOneScoreLabel);

        // Espacios del jugador 2 (izquierda)
        playerTwoBenchSlotOne = createPokemonSlot(2, 1, 15, 74, 158, 84);
        playerTwoBenchSlotTwo = createPokemonSlot(2, 2, 15, 165, 158, 84);
        addFieldLabel("Pokémon en banca", 32, 253, 124);

        playerTwoActiveSlot = createPokemonSlot(2, 0, 188, 130, 168, 92);
        addFieldLabel("Pokémon activo", 217, 226, 110);

        // Espacios del jugador 1 (derecha)
        playerOneActiveSlot = createPokemonSlot(1, 0, 444, 130, 168, 92);
        addFieldLabel("Pokémon activo", 473, 226, 110);

        playerOneBenchSlotOne = createPokemonSlot(1, 1, 627, 74, 158, 84);
        playerOneBenchSlotTwo = createPokemonSlot(1, 2, 627, 165, 158, 84);
        addFieldLabel("Pokémon en banca", 644, 253, 124);

        // Registro de eventos
        RoundedPanel eventLogPanel = new RoundedPanel(20, CARD_COLOR);
        eventLogPanel.setLayout(null);
        eventLogPanel.setBounds(188, 252, 424, 100);
        add(eventLogPanel);

        eventLogArea = new JTextArea();
        eventLogArea.setEditable(false);
        eventLogArea.setLineWrap(true);
        eventLogArea.setWrapStyleWord(true);
        eventLogArea.setFont(new Font("SansSerif", Font.PLAIN, 11));
        eventLogArea.setOpaque(false);

        JScrollPane eventLogScroll = new JScrollPane(eventLogArea);
        eventLogScroll.setOpaque(false);
        eventLogScroll.getViewport().setOpaque(false);
        eventLogScroll.setBorder(null);
        eventLogScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        eventLogScroll.setBounds(10, 6, 406, 88);
        eventLogPanel.add(eventLogScroll);

        // Mano desplazable
        addFieldLabel("Mano", 15, 336, 75);

        RoundedPanel handContainerPanel = new RoundedPanel(25, CARD_COLOR);
        handContainerPanel.setLayout(null);
        handContainerPanel.setBounds(15, 360, 590, 76);
        add(handContainerPanel);

        handCardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        handCardsPanel.setOpaque(false);

        JScrollPane handScrollPane = new JScrollPane(handCardsPanel);
        handScrollPane.setOpaque(false);
        handScrollPane.getViewport().setOpaque(false);
        handScrollPane.setBorder(null);
        handScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        handScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        handScrollPane.setBounds(10, 4, 570, 68);
        handContainerPanel.add(handScrollPane);

        // Botones de acción
        energyButton = createBlueButton("Energía", 12);
        energyButton.setBounds(615, 360, 84, 35);
        add(energyButton);

        evolveButton = createBlueButton("Evolucionar", 12);
        evolveButton.setBounds(704, 360, 86, 35);
        add(evolveButton);

        attackButton = createBlueButton("Atacar", 12);
        attackButton.setBounds(615, 401, 84, 35);
        add(attackButton);

        retreatButton = createBlueButton("Retirada", 12);
        retreatButton.setBounds(704, 401, 86, 35);
        add(retreatButton);

        configureButtonActions();
        updateTurnVisualState();
    }

    private PokemonSlotPanel createPokemonSlot(int owner, int slotType, int x, int y, int width, int height) {
        final PokemonSlotPanel slot = new PokemonSlotPanel(owner, slotType, CARD_COLOR);
        slot.setBounds(x, y, width, height);
        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleFieldSlotClick(slot);
            }
        });
        add(slot);
        return slot;
    }

    private void addFieldLabel(String text, int x, int y, int width) {
        RoundedPanel pill = new RoundedPanel(16, CARD_COLOR);
        pill.setLayout(null);
        pill.setBounds(x, y, width, 20);
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setBounds(2, 2, width - 4, 16);
        pill.add(lbl);
        add(pill);
    }

    private JButton createBlueButton(String text, int fontSize) {
        JButton btn = new JButton(text);
        btn.setBackground(BLUE_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        return btn;
    }

    // =========================================================
    // EVENTOS DE BOTONES: TODO VA AL CONTROLADOR
    // =========================================================

    private void configureButtonActions() {
        energyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                toggleActionMode(MODE_ENERGY, energyButton);
            }
        });

        evolveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                toggleActionMode(MODE_EVOLVE, evolveButton);
                if (currentMode.equals(MODE_EVOLVE)) {
                    dialogs.showEvolutionInstructions();
                }
            }
        });

        retreatButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                clearSelection();
                controller.retreat();
            }
        });

        attackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                clearSelection();
                controller.attack();
            }
        });

        endTurnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                clearSelection();
                controller.endTurn();
            }
        });
    }

    // =========================================================
    // INTERACCIÓN CON TABLERO Y MANO
    // =========================================================

    private void handleFieldSlotClick(PokemonSlotPanel slot) {
        if (game == null || gameFinished) {
            return;
        }
        PokemonCard pokemon = getPokemonInSlot(slot);

        if (currentMode.equals(MODE_PLACE_BENCH)) {
            handlePlaceBenchClick(slot, pokemon);
            return;
        }
        if (currentMode.equals(MODE_ENERGY)) {
            clearSelection();
            controller.attachEnergy(pokemon);
            return;
        }
        if (currentMode.equals(MODE_EVOLVE)) {
            clearSelection();
            if (controller.evolve(pokemon)) {
                PokemonCard evolution = getPokemonInSlot(slot);
                AudioManager.getInstance().playEffect(evolution.getAudioPath());
                dialogs.showEvolution(pokemon.getName(), evolution.getName());
            }
            return;
        }

        if (slot.getData() != null) {
            AudioManager.getInstance().playEffect(slot.getData().audioPath);
        }
    }

    private void handlePlaceBenchClick(PokemonSlotPanel slot, PokemonCard occupyingPokemon) {
        if (slot.getOwner() != currentPlayer) {
            showWarning("No puedes colocar Pokémon en el campo rival.");
            return;
        }
        if (slot.getSlotType() == 0) {
            showWarning("Selecciona uno de los dos espacios de la banca.");
            return;
        }
        if (occupyingPokemon != null) {
            showWarning("Ese espacio de la banca ya está ocupado.");
            return;
        }

        PokemonCard pokemon = selectedBenchPokemon;
        clearSelection();
        pendingBenchSlot = slot.getSlotType() - 1;
        if (controller.placeOnBench(pokemon)) {
            AudioManager.getInstance().playEffect(pokemon.getAudioPath());
        }
        pendingBenchSlot = -1;
    }

    private void handleHandCardClick(int index, JLabel cardLabel) {
        if (game == null || gameFinished) {
            return;
        }
        AbstractCard card = game.getCurrentPlayer().getHand().getCard(index);
        if (card == null) {
            return;
        }

        // Selección de Pokémon básico para banca
        if (card instanceof PokemonCard) {
            PokemonCard pokemon = (PokemonCard) card;
            if (!pokemon.isBasicPokemon()) {
                clearSelection();
                showWarning("Para usar " + pokemon.getName() + ", toca el botón Evolucionar y luego el Pokémon que quieres evolucionar.");
                return;
            }
            if (currentMode.equals(MODE_PLACE_BENCH) && selectedCardIndex == index) {
                clearSelection();
                return;
            }

            clearSelection();
            if (!dialogs.confirmBenchSelection(pokemon.getName())) {
                return;
            }

            currentMode = MODE_PLACE_BENCH;
            selectedCardIndex = index;
            selectedBenchPokemon = pokemon;
            selectedCardLabel = cardLabel;
            cardLabel.setBorder(BorderFactory.createLineBorder(SELECTION_BORDER_COLOR, 3));
            return;
        }

        // Cartas de entrenador u objeto
        clearSelection();
        if (dialogs.confirmCard(card.getName())) {
            controller.playCard(card);
        }
    }

    // =========================================================
    // ESTADO VISUAL Y CONSULTAS AUXILIARES
    // =========================================================

    private void toggleActionMode(String newMode, JButton targetButton) {
        if (currentMode.equals(newMode)) {
            clearSelection();
        } else {
            clearSelection();
            currentMode = newMode;
            targetButton.setBorder(BorderFactory.createLineBorder(SELECTION_BORDER_COLOR, 3));
        }
    }

    private void clearSelection() {
        currentMode = MODE_NONE;
        selectedCardIndex = -1;
        selectedBenchPokemon = null;
        if (selectedCardLabel != null) {
            selectedCardLabel.setBorder(null);
            selectedCardLabel = null;
        }
        energyButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        evolveButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        retreatButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
    }

    private void updateTurnVisualState() {
        if (game != null && game.getTurnNumber() > 0) {
            turnLabel.setText("Turno " + game.getTurnNumber() + ": " + getCurrentPlayerName());
        } else {
            turnLabel.setText("Turno: " + getCurrentPlayerName());
        }
        updateFieldEnergyIcon();
        refreshHandVisual();
    }

    private void updateFieldEnergyIcon() {
        if (!fieldEnergyAvailable) {
            fieldEnergyIconLabel.setIcon(null);
            fieldEnergyIconLabel.setText("Usada");
            return;
        }
        fieldEnergyIconLabel.setText("");
        ImageIcon icon = ResourceManager.loadIcon(ENERGY_BASE_PATH + currentFieldEnergy + ".png", 52, 22);
        if (icon != null) {
            fieldEnergyIconLabel.setIcon(icon);
        } else {
            fieldEnergyIconLabel.setText(getEnergyDisplayName(currentFieldEnergy).toUpperCase());
        }
    }

    private void updateScoreMarkers() {
        playerOneScoreLabel.setText(playerOneName + ": " + playerOnePoints + "/3 · Mazo " + playerOneDeckCount);
        playerTwoScoreLabel.setText(playerTwoName + ": " + playerTwoPoints + "/3 · Mazo " + playerTwoDeckCount);
        playerOneScoreLabel.setToolTipText(playerOneScoreLabel.getText());
        playerTwoScoreLabel.setToolTipText(playerTwoScoreLabel.getText());
    }

    // Pantalla de cambio
    public void showTurnTransition(String nextPlayerName) {
        handCardsPanel.removeAll();
        handCardsPanel.revalidate();
        handCardsPanel.repaint();
        turnLabel.setText("Cambio de turno");

        String[] options = {"Continuar"};
        JOptionPane.showOptionDialog(this,
                "Turno de " + nextPlayerName + ".\nPásale el computador y presiona Continuar.",
                "Cambio de turno", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);
    }

    // Devuelve la opción elegida
    public int finishGame(String winnerName, String reason) {
        gameFinished = true;
        clearSelection();
        energyButton.setEnabled(false);
        evolveButton.setEnabled(false);
        retreatButton.setEnabled(false);
        attackButton.setEnabled(false);
        endTurnButton.setEnabled(false);
        BackgroundMusic.stop();

        addLog("Fin de la partida. " + reason);
        String message = "¡" + winnerName + " es el nuevo Campeón Pokémon!\n" + reason
                + "\n\n¿Qué quieres hacer?";
        String[] options = {"Nueva partida", "Salir"};
        return JOptionPane.showOptionDialog(this, message, "Partida terminada",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
    }

    public void addLog(String message) {
        eventLogArea.append(message.replace("\n", " ") + "\n");
        eventLogArea.setCaretPosition(eventLogArea.getDocument().getLength());
    }

    private void refreshHandVisual() {
        handCardsPanel.removeAll();
        List<VisualCardData> currentHand = getCurrentHand();

        for (int i = 0; i < currentHand.size(); i++) {
            final int index = i;
            VisualCardData card = currentHand.get(i);
            final JLabel spriteLabel = new JLabel();
            spriteLabel.setPreferredSize(new Dimension(54, 54));
            spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);
            spriteLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            spriteLabel.setToolTipText(card.name);

            ImageIcon icon = ResourceManager.loadSprite(card.spritePath, 50, 50);
            if (icon != null) {
                spriteLabel.setIcon(icon);
            } else {
                spriteLabel.setText(card.name);
            }

            spriteLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleHandCardClick(index, spriteLabel);
                }
            });
            handCardsPanel.add(spriteLabel);
        }

        handCardsPanel.revalidate();
        handCardsPanel.repaint();
    }

    private PokemonCard getPokemonInSlot(PokemonSlotPanel slot) {
        Player owner;
        PokemonCard[] benchOrder;
        if (slot.getOwner() == 1) {
            owner = game.getPlayerOne();
            benchOrder = playerOneBenchOrder;
        } else {
            owner = game.getPlayerTwo();
            benchOrder = playerTwoBenchOrder;
        }
        if (slot.getSlotType() == 0) {
            return owner.getActivePokemon();
        }
        return benchOrder[slot.getSlotType() - 1];
    }

    private List<VisualCardData> getCurrentHand() {
        if (currentPlayer == 1) {
            return playerOneHand;
        }
        return playerTwoHand;
    }

    private String getCurrentPlayerName() {
        if (currentPlayer == 1) {
            return playerOneName;
        }
        return playerTwoName;
    }

    private String getCurrentPlayerDeck() {
        if (currentPlayer == 1) {
            return playerOneDeck;
        }
        return playerTwoDeck;
    }

    private String mapDeckToEnergy(String deck) {
        if (deck == null) return "Normal";
        String deckName = deck.toLowerCase();
        if (deckName.contains("fuego")) return "Fire";
        if (deckName.contains("agua")) return "Water";
        if (deckName.contains("el")) return "Electric";
        if (deckName.contains("ps")) return "Psychic";
        return "Normal";
    }

    private String getEnergyDisplayName(String energyType) {
        if (energyType == null) return "";
        if (energyType.equalsIgnoreCase("Fire")) return "Fuego";
        if (energyType.equalsIgnoreCase("Water")) return "Agua";
        if (energyType.equalsIgnoreCase("Electric")) return "Eléctrica";
        if (energyType.equalsIgnoreCase("Psychic")) return "Psíquica";
        return energyType;
    }

    private void showWarning(String message) {
        dialogs.showWarning(message);
    }

    // =========================================================
    // CONTRATO PÚBLICO Y DTOs
    // =========================================================

    public void setPokemonSlot(int playerNumber, int position, VisualPokemonData data) {
        PokemonSlotPanel targetSlot = getSlot(playerNumber, position);
        if (targetSlot != null) {
            targetSlot.setPokemon(data);
        }
    }

    public void setPlayerHand(int playerNumber, List<VisualCardData> cards) {
        if (playerNumber == 1) {
            this.playerOneHand = cards;
        } else {
            this.playerTwoHand = cards;
        }
        if (this.currentPlayer == playerNumber) {
            refreshHandVisual();
        }
    }

    public void setPlayerPoints(int playerNumber, int points) {
        if (playerNumber == 1) {
            this.playerOnePoints = points;
        } else {
            this.playerTwoPoints = points;
        }
        updateScoreMarkers();
    }

    private PokemonSlotPanel getSlot(int playerNumber, int position) {
        if (playerNumber == 1) {
            if (position == 0) return playerOneActiveSlot;
            if (position == 1) return playerOneBenchSlotOne;
            if (position == 2) return playerOneBenchSlotTwo;
        } else {
            if (position == 0) return playerTwoActiveSlot;
            if (position == 1) return playerTwoBenchSlotOne;
            if (position == 2) return playerTwoBenchSlotTwo;
        }
        return null;
    }

    public static class VisualPokemonData {
        public String name;
        public String spritePath;
        public String audioPath;
        public int currentHp;
        public int maxHp;
        public int retreatCost;
        public String energyType = "";
        public String energyDisplayName = "";
        public int energyCount = 0;
        public String stage = "";
        public String[] attacks;
        public int[] attackDamages;
        public int[] energyCosts;

        public VisualPokemonData(String name, String spritePath, String audioPath, int currentHp, int maxHp,
                int retreatCost, String[] attacks, int[] attackDamages, int[] energyCosts) {
            this.name = name;
            this.spritePath = spritePath;
            this.audioPath = audioPath;
            this.currentHp = currentHp;
            this.maxHp = maxHp;
            this.retreatCost = retreatCost;
            this.attacks = attacks;
            this.attackDamages = attackDamages;
            this.energyCosts = energyCosts;
        }
    }

    public static class VisualCardData {
        public String name;
        public String category;
        public String spritePath;
        public String evolvesFrom;
        public VisualPokemonData pokemonData;

        public VisualCardData(String name, String category, String spritePath, String evolvesFrom, VisualPokemonData pokemonData) {
            this.name = name;
            this.category = category;
            this.spritePath = spritePath;
            this.evolvesFrom = evolvesFrom;
            this.pokemonData = pokemonData;
        }
    }
}