package gui;

import game.GameEngine;
import sound.SoundManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameFrame extends JFrame {
    private final GameEngine gameEngine;
    private final GamePanel gamePanel;
    private final JLabel timeLabel;
    private final JLabel defenderHpLabel;
    private final JLabel defenderRpLabel;
    private final JLabel fleaHpLabel;
    private final JLabel trainingStatusLabel;
    private final JProgressBar timeBar;
    private final JProgressBar defenderHpBar;
    private final JProgressBar fleaHpBar;
    private final JTextArea logArea;
    private final JButton attackButton;
    private final JButton trainButton;
    private final JButton vitaminButton;
    private final JButton skipButton;
    private final JButton restartButton;

    public GameFrame() {
        gameEngine = new GameEngine();
        gamePanel = new GamePanel();
        timeLabel = new JLabel();
        defenderHpLabel = new JLabel();
        defenderRpLabel = new JLabel();
        fleaHpLabel = new JLabel();
        trainingStatusLabel = new JLabel();
        timeBar = new JProgressBar(0, gameEngine.getMaxTime());
        defenderHpBar = new JProgressBar(0, gameEngine.getDefender().getMaxHp());
        fleaHpBar = new JProgressBar(0, gameEngine.getFlea().getMaxHp());
        logArea = new JTextArea();
        attackButton = new JButton("⚔️ Serang Flea");
        trainButton = new JButton("💪 Latihan");
        vitaminButton = new JButton("💊 Beli Vitamin");
        skipButton = new JButton("⏭️ Lewati Waktu");
        restartButton = new JButton("🔄 Restart Game");

        configureFrame();
        buildLayout();
        registerActions();
        appendLog("THE FLEA DEFENDER\nBertahan hidup selama 300 detik. Flea menyerang otomatis setiap 20 detik.\nVitamin membutuhkan 20 RP dan memulihkan 30 HP.\nLatihan tidak bisa dilakukan dua kali berturut-turut.\n");
        updateView();
    }

    private void configureFrame() {
        setTitle("The Flea Defender");
        setSize(1000, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void buildLayout() {
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("⚔️ THE FLEA DEFENDER ⚔️", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(200, 50, 50));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(gamePanel, BorderLayout.CENTER);
        centerPanel.add(createStatusPanel(), BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(createLogPanel(), BorderLayout.CENTER);
        bottomPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new GridLayout(5, 2, 10, 8));
        statusPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 50, 50), 2),
                "Status Game",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(200, 50, 50)
        ));
        statusPanel.setPreferredSize(new Dimension(280, 220));
        statusPanel.setBackground(new Color(240, 240, 240));

        statusPanel.add(timeLabel);
        statusPanel.add(timeBar);
        statusPanel.add(defenderHpLabel);
        statusPanel.add(defenderHpBar);
        statusPanel.add(defenderRpLabel);
        statusPanel.add(new JLabel("Vitamin: 20 RP / +30 HP"));
        statusPanel.add(fleaHpLabel);
        statusPanel.add(fleaHpBar);
        statusPanel.add(trainingStatusLabel);
        statusPanel.add(new JLabel("Target: Bertahan sampai 300 detik"));

        timeBar.setStringPainted(true);
        timeBar.setForeground(new Color(0, 150, 255));
        defenderHpBar.setStringPainted(true);
        fleaHpBar.setStringPainted(true);
        fleaHpBar.setForeground(new Color(255, 80, 80));

        return statusPanel;
    }

    private JScrollPane createLogPanel() {
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setBackground(new Color(40, 40, 40));
        logArea.setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                "📜 Log Permainan",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12)
        ));
        scrollPane.setPreferredSize(new Dimension(0, 130));
        return scrollPane;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        styleButton(attackButton, new Color(220, 50, 50), Color.WHITE);
        styleButton(trainButton, new Color(50, 180, 50), Color.WHITE);
        styleButton(vitaminButton, new Color(50, 150, 220), Color.WHITE);
        styleButton(skipButton, new Color(200, 160, 40), Color.WHITE);
        styleButton(restartButton, new Color(100, 100, 100), Color.WHITE);

        buttonPanel.add(attackButton);
        buttonPanel.add(trainButton);
        buttonPanel.add(vitaminButton);
        buttonPanel.add(skipButton);
        buttonPanel.add(restartButton);
        return buttonPanel;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
    }

    // ============ AKSI TOMBOL DENGAN SUARA ============
    private void registerActions() {
        attackButton.addActionListener(e -> {
            SoundManager.play("attack");
            runAction(gameEngine.attackFlea());
        });
        trainButton.addActionListener(e -> {
            SoundManager.play("train");
            String msg = gameEngine.trainDefender();
            runAction(msg);
            // Trigger healing effect jika berhasil (ada [HEAL])
            if (msg.contains("[HEAL]")) {
                gamePanel.triggerHealEffect();
            }
        });
        vitaminButton.addActionListener(e -> {
            SoundManager.play("buy");
            String msg = gameEngine.buyVitamin();
            runAction(msg);
            if (msg.contains("[HEAL]")) {
                gamePanel.triggerHealEffect();
            }
        });
        skipButton.addActionListener(e -> {
            runAction(gameEngine.skipTime());
        });
        restartButton.addActionListener(e -> restartGame());
    }

    private void runAction(String message) {
        appendLog(message);
        if (message.startsWith("[COMBAT]")) {
            gamePanel.triggerAttackAnimation();
        }
        if (gameEngine.isFinished()) {
            appendLog(gameEngine.getSummary());
            if (gameEngine.isWin()) {
                SoundManager.play("win");
                gamePanel.showEndScreen(true);
            } else {
                SoundManager.play("gameover");
                gamePanel.showEndScreen(false);
            }
        }
        updateView();
    }

    private void restartGame() {
        gameEngine.reset();
        gamePanel.resetAnimation();
        gamePanel.clearParticles();
        gamePanel.hideEndScreen();
        logArea.setText("");
        appendLog("Game baru dimulai. Bertahan hidup sampai 300 detik.\n");
        updateView();
    }

    private void updateView() {
        timeLabel.setText("⏱️ Waktu: " + gameEngine.getCurrentTime() + " / " + gameEngine.getMaxTime() + " detik");
        defenderHpLabel.setText("❤️ HP Defender: " + gameEngine.getDefender().getHp() + " / " + gameEngine.getDefender().getMaxHp());
        defenderRpLabel.setText("💰 RP Defender: " + gameEngine.getDefender().getResourcePoint());
        fleaHpLabel.setText("🪰 HP Flea: " + gameEngine.getFlea().getHp() + " / " + gameEngine.getFlea().getMaxHp());
        trainingStatusLabel.setText("🏋️ Status Latihan: " + gameEngine.getTrainingStatus());

        timeBar.setValue(gameEngine.getCurrentTime());
        timeBar.setString(gameEngine.getCurrentTime() + " / " + gameEngine.getMaxTime());
        defenderHpBar.setValue(gameEngine.getDefender().getHp());
        defenderHpBar.setString(gameEngine.getDefender().getHp() + " / " + gameEngine.getDefender().getMaxHp());
        fleaHpBar.setValue(gameEngine.getFlea().getHp());
        fleaHpBar.setString(gameEngine.getFlea().getHp() + " / " + gameEngine.getFlea().getMaxHp());

        updateBarColor(defenderHpBar, gameEngine.getDefender().getHp(), gameEngine.getDefender().getMaxHp());
        updateBarColor(fleaHpBar, gameEngine.getFlea().getHp(), gameEngine.getFlea().getMaxHp());
        updateBarColor(timeBar, gameEngine.getCurrentTime(), gameEngine.getMaxTime());

        boolean active = !gameEngine.isFinished();
        attackButton.setEnabled(active && !gamePanel.isAnimating());
        trainButton.setEnabled(active && gameEngine.canTrain());
        vitaminButton.setEnabled(active);
        skipButton.setEnabled(active);

        gamePanel.repaint();
    }

    private void updateBarColor(JProgressBar bar, int current, int max) {
        double ratio = (double) current / max;
        if (ratio > 0.6) {
            bar.setForeground(new Color(0, 200, 0));
        } else if (ratio > 0.3) {
            bar.setForeground(new Color(255, 200, 0));
        } else {
            bar.setForeground(new Color(255, 50, 50));
        }
    }

    private void appendLog(String message) {
        logArea.append(message);
        if (!message.endsWith("\n")) {
            logArea.append("\n");
        }
        logArea.append("\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // ==================== INNER CLASS GAME PANEL ====================
    private class GamePanel extends JPanel {
        private BufferedImage backgroundImage;
        private BufferedImage defenderImage;
        private BufferedImage fleaImage;

        // ---- Animasi Serangan ----
        private final int ATTACK_OFFSET = 220;
        private int defenderOffsetX = 0;
        private int fleaShake = 0;
        private int animationStep = 0;
        private final int TOTAL_STEPS = 20;
        private boolean animating = false;
        private Timer animTimer;
        private int flashAlpha = 0;

        // ---- Animasi Idle ----
        private int idleOffsetDef = 0;
        private int idleOffsetFlea = 0;
        private boolean idleDirection = true;
        private Timer idleTimer;

        // ---- End Screen ----
        private boolean showEnd = false;
        private boolean isWin = false;
        private float endAlpha = 0f;
        private float endScale = 0.2f;
        private Timer endTimer;

        // ---- Healing Effect ----
        private int healFlash = 0;          // 0-255, overlay hijau
        private Timer healTimer;
        private List<Particle> healParticles = new ArrayList<>();
        private Timer healParticleTimer;

        // ---- Partikel Serangan ----
        private List<Particle> particles = new ArrayList<>();
        private Timer particleTimer;

        public GamePanel() {
            setPreferredSize(new Dimension(640, 380));
            setBackground(new Color(20, 20, 30));
            loadImages();
            setupAnimationTimer();
            setupIdleTimer();
            setupParticleTimer();
            setupHealTimer();
            setupHealParticleTimer();
            setupEndTimer();
        }

        private void loadImages() {
            try {
                backgroundImage = ImageIO.read(new File("assets/images/background.png"));
                defenderImage = ImageIO.read(new File("assets/images/defender.png"));
                fleaImage = ImageIO.read(new File("assets/images/flea.png"));
                System.out.println("Gambar dimuat dari folder assets/");
            } catch (IOException e) {
                try {
                    URL bgUrl = getClass().getResource("/images/background.png");
                    URL defUrl = getClass().getResource("/images/defender.png");
                    URL fleaUrl = getClass().getResource("/images/flea.png");
                    if (bgUrl != null) backgroundImage = ImageIO.read(bgUrl);
                    if (defUrl != null) defenderImage = ImageIO.read(defUrl);
                    if (fleaUrl != null) fleaImage = ImageIO.read(fleaUrl);
                    if (backgroundImage != null) System.out.println("Gambar dimuat dari classpath");
                } catch (IOException ex) {
                    System.err.println("Gagal memuat gambar: " + ex.getMessage());
                }
            }

            if (backgroundImage == null) {
                backgroundImage = new BufferedImage(640, 380, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = backgroundImage.createGraphics();
                g.setColor(new Color(50, 150, 200));
                g.fillRect(0, 0, 640, 380);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                g.drawString("Background not found", 220, 180);
                g.dispose();
            }
            if (defenderImage == null) {
                defenderImage = new BufferedImage(140, 140, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = defenderImage.createGraphics();
                g.setColor(Color.GREEN);
                g.fillOval(10, 10, 120, 120);
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.drawString("DEF", 35, 75);
                g.dispose();
            }
            if (fleaImage == null) {
                fleaImage = new BufferedImage(120, 120, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = fleaImage.createGraphics();
                g.setColor(Color.RED);
                g.fillOval(10, 10, 100, 100);
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 22));
                g.drawString("FLEA", 20, 65);
                g.dispose();
            }
        }

        // ---- TIMER ANIMASI SERANGAN ----
        private void setupAnimationTimer() {
            animTimer = new Timer(40, e -> {
                try {
                    if (animationStep < TOTAL_STEPS) {
                        if (animationStep < 10) {
                            defenderOffsetX = (animationStep + 1) * (ATTACK_OFFSET / 10);
                            flashAlpha = 180 - (animationStep * 18);
                        } else {
                            int step = animationStep - 10;
                            defenderOffsetX = ATTACK_OFFSET - (step + 1) * (ATTACK_OFFSET / 10);
                            flashAlpha = 0;
                        }
                        fleaShake = (animationStep % 2 == 0) ? 6 : 0;
                        animationStep++;
                        repaint();
                    } else {
                        animating = false;
                        defenderOffsetX = 0;
                        fleaShake = 0;
                        flashAlpha = 0;
                        animTimer.stop();
                        SwingUtilities.invokeLater(() -> {
                            attackButton.setEnabled(true);
                            updateView();
                        });
                        repaint();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    animTimer.stop();
                    SwingUtilities.invokeLater(() -> attackButton.setEnabled(true));
                }
            });
        }

        // ---- TIMER IDLE ----
        private void setupIdleTimer() {
            idleTimer = new Timer(200, e -> {
                if (!animating && !showEnd) {
                    if (idleDirection) {
                        idleOffsetDef += 1;
                        idleOffsetFlea += 1;
                        if (idleOffsetDef >= 4) idleDirection = false;
                    } else {
                        idleOffsetDef -= 1;
                        idleOffsetFlea -= 1;
                        if (idleOffsetDef <= -4) idleDirection = true;
                    }
                    idleOffsetFlea += (Math.random() > 0.5) ? 1 : -1;
                    if (idleOffsetFlea > 5) idleOffsetFlea = 5;
                    if (idleOffsetFlea < -5) idleOffsetFlea = -5;
                    repaint();
                }
            });
            idleTimer.start();
        }

        // ---- TIMER PARTIKEL SERANGAN ----
        private void setupParticleTimer() {
            particleTimer = new Timer(50, e -> {
                Iterator<Particle> it = particles.iterator();
                while (it.hasNext()) {
                    Particle p = it.next();
                    p.update();
                    if (p.isDead()) it.remove();
                }
                repaint();
            });
            particleTimer.start();
        }

        // ---- HEALING EFFECT ----
        private void setupHealTimer() {
            healTimer = new Timer(50, e -> {
                if (healFlash > 0) {
                    healFlash -= 15;
                    if (healFlash < 0) healFlash = 0;
                    repaint();
                }
            });
            healTimer.start();
        }

        private void setupHealParticleTimer() {
            healParticleTimer = new Timer(50, e -> {
                Iterator<Particle> it = healParticles.iterator();
                while (it.hasNext()) {
                    Particle p = it.next();
                    p.update();
                    if (p.isDead()) it.remove();
                }
                repaint();
            });
            healParticleTimer.start();
        }

        public void triggerHealEffect() {
            if (gameEngine.isFinished()) return;
            healFlash = 200;
            // Buat partikel hijau di sekitar Defender
            int baseDefX = 100 + defenderOffsetX;
            int baseDefY = getHeight() - 180 + idleOffsetDef;
            for (int i = 0; i < 20; i++) {
                int angle = (int)(Math.random() * 360);
                int speed = (int)(Math.random() * 4 + 2);
                int size = (int)(Math.random() * 6 + 3);
                Color color = new Color(
                        50 + (int)(Math.random() * 100),
                        200 + (int)(Math.random() * 55),
                        50 + (int)(Math.random() * 100)
                );
                healParticles.add(new Particle(
                        baseDefX + 70, baseDefY + 70,
                        Math.cos(Math.toRadians(angle)) * speed,
                        Math.sin(Math.toRadians(angle)) * speed - 3,
                        size, color, 30 + (int)(Math.random() * 30)
                ));
            }
        }

        // ---- END SCREEN ----
        private void setupEndTimer() {
            endTimer = new Timer(30, e -> {
                if (showEnd) {
                    if (endScale < 1.2f) {
                        endScale += 0.08f;
                        if (endScale > 1.2f) endScale = 1.2f;
                    }
                    if (endAlpha < 1f) {
                        endAlpha += 0.05f;
                        if (endAlpha > 1f) endAlpha = 1f;
                    }
                    repaint();
                }
            });
            endTimer.start();
        }

        public void showEndScreen(boolean win) {
            showEnd = true;
            isWin = win;
            endAlpha = 0f;
            endScale = 0.2f;
            // Nonaktifkan idle saat end screen
            if (idleTimer.isRunning()) idleTimer.stop();
        }

        public void hideEndScreen() {
            showEnd = false;
            endAlpha = 0f;
            endScale = 0.2f;
            if (!idleTimer.isRunning()) idleTimer.start();
            repaint();
        }

        // ---- TRIGGER ANIMASI SERANGAN ----
        public void triggerAttackAnimation() {
            if (animating || gameEngine.isFinished() || showEnd) return;
            animating = true;
            animationStep = 0;
            defenderOffsetX = 0;
            fleaShake = 0;
            flashAlpha = 180;
            attackButton.setEnabled(false);
            animTimer.start();

            int baseFleaX = getWidth() - 220 + 60;
            int baseFleaY = getHeight() - 160 + 60;
            for (int i = 0; i < 30; i++) {
                int angle = (int)(Math.random() * 360);
                int speed = (int)(Math.random() * 8 + 3);
                int size = (int)(Math.random() * 8 + 4);
                Color color = new Color(
                        255,
                        (int)(Math.random() * 200 + 55),
                        (int)(Math.random() * 100)
                );
                particles.add(new Particle(
                        baseFleaX, baseFleaY,
                        Math.cos(Math.toRadians(angle)) * speed,
                        Math.sin(Math.toRadians(angle)) * speed - 1,
                        size, color, 30 + (int)(Math.random() * 30)
                ));
            }
        }

        public void resetAnimation() {
            if (animTimer.isRunning()) animTimer.stop();
            animating = false;
            animationStep = 0;
            defenderOffsetX = 0;
            fleaShake = 0;
            flashAlpha = 0;
            healFlash = 0;
            healParticles.clear();
            idleOffsetDef = 0;
            idleOffsetFlea = 0;
            attackButton.setEnabled(true);
            hideEndScreen();
            repaint();
        }

        public void clearParticles() {
            particles.clear();
            healParticles.clear();
        }

        public boolean isAnimating() {
            return animating;
        }

        // ---- GAMBAR HP BAR ----
        private void drawHealthBar(Graphics g, int x, int y, int width, int height, int current, int max, String label) {
            double ratio = (double) current / max;
            Color barColor;
            if (ratio > 0.6) {
                int green = 200;
                int red = (int) (255 * (1 - (ratio - 0.6) / 0.4));
                barColor = new Color(red, green, 0);
            } else if (ratio > 0.3) {
                int green = (int) (200 * ((ratio - 0.3) / 0.3));
                barColor = new Color(255, green, 0);
            } else {
                barColor = new Color(200, 0, 0);
            }

            g.setColor(new Color(60, 60, 60));
            g.fillRect(x, y, width, height);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, width, height);

            int fillWidth = (int) (width * ratio);
            if (fillWidth > 0) {
                g.setColor(barColor);
                g.fillRect(x + 1, y + 1, fillWidth - 1, height - 2);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            String text = label + " " + current + "/" + max;
            FontMetrics fm = g.getFontMetrics();
            int textX = x + (width - fm.stringWidth(text)) / 2;
            int textY = y + (height + fm.getAscent()) / 2 - 2;
            g.drawString(text, textX, textY);
        }

        // ---- PAINT COMPONENT ----
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            // Background
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }

            // Efek gelap progresif
            int timeLeft = gameEngine.getMaxTime() - gameEngine.getCurrentTime();
            double timeRatio = (double) timeLeft / gameEngine.getMaxTime();
            double hpRatio = (double) gameEngine.getDefender().getHp() / gameEngine.getDefender().getMaxHp();
            int darkAlpha = (int)((1 - timeRatio) * 80 + (1 - hpRatio) * 40);
            if (darkAlpha > 0) {
                g2.setColor(new Color(0, 0, 0, Math.min(darkAlpha, 120)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // Kilatan merah (serangan)
            if (flashAlpha > 0) {
                int alpha = Math.min(flashAlpha, 200);
                g2.setColor(new Color(255, 0, 0, alpha));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // Partikel serangan
            for (Particle p : particles) {
                p.draw(g2);
            }

            // Healing overlay hijau
            if (healFlash > 0) {
                g2.setColor(new Color(0, 255, 0, Math.min(healFlash, 150)));
                // Lingkaran di sekitar Defender
                int defX = 100 + defenderOffsetX;
                int defY = getHeight() - 180 + idleOffsetDef;
                g2.fillOval(defX - 20, defY - 20, 180, 180);
            }

            // Partikel healing
            for (Particle p : healParticles) {
                p.draw(g2);
            }

            // Posisi karakter
            int baseDefX = 100;
            int baseDefY = getHeight() - 180;
            int baseFleaX = getWidth() - 220;
            int baseFleaY = getHeight() - 160;

            int defY = baseDefY + idleOffsetDef;
            int fleaY = baseFleaY + idleOffsetFlea;
            int defX = baseDefX + defenderOffsetX;
            int fleaX = baseFleaX + fleaShake;

            // HP Bar
            int barWidth = 120;
            int barHeight = 20;
            drawHealthBar(g, defX + 10, defY - 35, barWidth, barHeight,
                    gameEngine.getDefender().getHp(), gameEngine.getDefender().getMaxHp(), "DEF");
            drawHealthBar(g, fleaX + 10, fleaY - 35, barWidth, barHeight,
                    gameEngine.getFlea().getHp(), gameEngine.getFlea().getMaxHp(), "FLEA");

            // Gambar karakter
            if (defenderImage != null) {
                g.drawImage(defenderImage, defX, defY, 140, 140, this);
            }
            if (fleaImage != null) {
                g.drawImage(fleaImage, fleaX, fleaY, 120, 120, this);
            }

            // Nama di bawah
            g.setFont(new Font("Arial", Font.BOLD, 18));
            drawShadowedString(g, "DEFENDER", defX + 15, defY + 160, new Color(100, 255, 100), Color.BLACK);
            drawShadowedString(g, "FLEA", fleaX + 25, fleaY + 140, new Color(255, 100, 100), Color.BLACK);

            // ---- END SCREEN ----
            if (showEnd) {
                // Background gelap transparan
                g2.setColor(new Color(0, 0, 0, (int)(endAlpha * 200)));
                g2.fillRect(0, 0, getWidth(), getHeight());

                String text = isWin ? "🎉 VICTORY! 🎉" : "💀 GAME OVER 💀";
                Color textColor = isWin ? new Color(255, 215, 0) : new Color(255, 50, 50);
                g2.setColor(textColor);
                g2.setFont(new Font("Arial", Font.BOLD, (int)(48 * endScale)));
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = getHeight() / 2 - 40;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(endAlpha, 1f)));
                g2.drawString(text, textX, textY);

                // Subtitle
                g2.setFont(new Font("Arial", Font.BOLD, (int)(18 * endScale)));
                String sub = isWin ? "Kamu berhasil bertahan 300 detik!" : "Defender telah gugur...";
                fm = g2.getFontMetrics();
                textX = (getWidth() - fm.stringWidth(sub)) / 2;
                g2.setColor(Color.WHITE);
                g2.drawString(sub, textX, textY + 50);

                // Reset composite
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }
        }

        private void drawShadowedString(Graphics g, String text, int x, int y, Color fg, Color shadow) {
            g.setColor(shadow);
            g.drawString(text, x+1, y+1);
            g.setColor(fg);
            g.drawString(text, x, y);
        }

        // ---- PARTICLE INNER CLASS (digunakan untuk serangan & healing) ----
        private class Particle {
            private double x, y, vx, vy;
            private int size;
            private Color color;
            private int life, maxLife;

            public Particle(double x, double y, double vx, double vy, int size, Color color, int life) {
                this.x = x;
                this.y = y;
                this.vx = vx;
                this.vy = vy;
                this.size = size;
                this.color = color;
                this.life = life;
                this.maxLife = life;
            }

            public void update() {
                x += vx;
                y += vy;
                vy += 0.15;
                life--;
            }

            public boolean isDead() {
                return life <= 0;
            }

            public void draw(Graphics2D g) {
                float alpha = (float) life / maxLife;
                int r = color.getRed();
                int gr = color.getGreen();
                int b = color.getBlue();
                g.setColor(new Color(r, gr, b, (int)(alpha * 255)));
                g.fillOval((int)x - size/2, (int)y - size/2, size, size);
            }
        }
    }
}