package com.example.catchthecoins; // Κρατήστε το δικό σας package!
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import java.util.Random;
public class HelloController {
    @FXML private Pane gamePane;
    @FXML private Rectangle player;
    @FXML private Circle coin;
    @FXML private Circle bomb; // Νέο στοιχείο: Βόμβα
    @FXML private Label lblScore;
    @FXML private Button btnRestart; // Νέο στοιχείο: Κουμπί Restart
    private int score = 0;
    private double coinSpeed = 3.0;
    private double bombSpeed = 4.0; // Η βόμβα πέφτει λίγο πιο γρήγορα!
    private Random random = new Random();
    private AnimationTimer gameLoop;
    @FXML
    public void initialize() {
        resetObject(coin);
        resetObject(bomb);
        // 1. ΕΛΕΓΧΟΣ ΠΛΗΚΤΡΟΛΟΓΙΟΥ
        gamePane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    if (event.getCode() == KeyCode.LEFT && player.getLayoutX() > 0) {
                        player.setLayoutX(player.getLayoutX() - 25);
                    } else if (event.getCode() == KeyCode.RIGHT && player.getLayoutX() < 400) {
                        player.setLayoutX(player.getLayoutX() + 25);
                    }
                });
            }
        });
        // 2. ΤΟ "ΡΟΛΟΪ" ΤΟΥ ΠΑΙΧΝΙΔΙΟΥ
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Κίνηση νομίσματος & βόμβας προς τα κάτω
                coin.setLayoutY(coin.getLayoutY() + coinSpeed);
                bomb.setLayoutY(bomb.getLayoutY() + bombSpeed);
                // Α. Έπιασε ο παίκτης το νόμισμα;
                if (player.getBoundsInParent().intersects(coin.getBoundsInParent())) {
                    score += 10;
                    lblScore.setText("Σκορ: " + score);
                    coinSpeed += 0.25;
                    bombSpeed += 0.20;
                    resetObject(coin);
                }
                // Β. Έπεσε το νόμισμα κάτω χωρίς να το πιάσει; -> Game Over
                if (coin.getLayoutY() > 500) {
                    endGame("Έχασες το νόμισμα!");
                }
                // Γ. Ακούμπησε ο παίκτης τη βόμβα; -> Άμεσο Game Over!
                if (player.getBoundsInParent().intersects(bomb.getBoundsInParent())) {
                    endGame("Πάτησες βόμβα! ΜΠΟΥΜ!");
                }
                // Δ. Αν η βόμβα πέσει κάτω χωρίς να ακουμπήσει τον παίκτη, απλώς ξαναπέφτει από ψηλά
                if (bomb.getLayoutY() > 500) {
                    resetObject(bomb);
                }
            }
        };
        gameLoop.start();
    }
    // Επαναφέρει οποιονδήποτε κύκλο (νόμισμα ή βόμβα) ψηλά σε τυχαία θέση X
    private void resetObject(Circle obj) {
        obj.setLayoutY(-20); // Ξεκινάει λίγο πάνω από την οθόνη για ομαλή είσοδο
        obj.setLayoutX(random.nextInt(440) + 30);
    }
    // Διαδικασία λήξης παιχνιδιού
    private void endGame(String reason) {
        gameLoop.stop(); // Σταματάμε το παιχνίδι
        btnRestart.setVisible(true); // Εμφανίζουμε το κουμπί Restart!
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Game Over");
            alert.setHeaderText(reason);
            alert.setContentText("Τελικό Σκορ: " + score + " πόντοι!");
            alert.showAndWait();
        });
    }
    // 3. ΕΠΑΝΕΚΚΙΝΗΣΗ ΠΑΙΧΝΙΔΙΟΥ (On Action του btnRestart)
    @FXML
    protected void restartGame() {
        // Επαναφορά μεταβλητών
        score = 0;
        coinSpeed = 3.0;
        bombSpeed = 4.0;
        lblScore.setText("Σκορ: 0");
        // Επαναφορά θέσεων
        player.setLayoutX(200);
        resetObject(coin);
        resetObject(bomb);
        // Απόκρυψη κουμπιού & επιστροφή εστίασης (focus) στην πίστα για να δουλεύουν τα βελάκια!
                btnRestart.setVisible(false);
        gamePane.requestFocus();
        // Εκκίνηση ξανά
        gameLoop.start();
    }
}
