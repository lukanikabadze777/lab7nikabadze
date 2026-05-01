
/** Project: Solo Lab 7 Assignment
 * Purpose Details: Space game with stars, spaceship image, sprite obstacles, sounds, shield, health, power-ups, timer, and levels.
 * Course: IST 242
 * Author: Luka Nikabadze
 * Date Developed: 04/26/2026
 * Last Date Changed: 04/30/2026
 * Rev: 2
 */

import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class SpaceGame extends JFrame implements KeyListener {
    private static final int WIDTH = 500;
    private static final int HEIGHT = 500;
    private static final int PLAYER_WIDTH = 50;
    private static final int PLAYER_HEIGHT = 50;
    private static final int OBSTACLE_WIDTH = 35;
    private static final int OBSTACLE_HEIGHT = 35;
    private static final int PROJECTILE_WIDTH = 5;
    private static final int PROJECTILE_HEIGHT = 10;
    private static final int POWERUP_SIZE = 20;
    private static final int PLAYER_SPEED = 8;
    private static final int PROJECTILE_SPEED = 10;

    private int score = 0;
    private int health = 100;
    private int countdown = 60;
    private int level = 1;
    private int tickCount = 0;

    private int shieldUses = 2;
    private int shieldTimer = 0;

    private JPanel gamePanel;
    private JLabel scoreLabel;
    private JLabel healthLabel;
    private JLabel timerLabel;
    private JLabel levelLabel;
    private Timer timer;

    private boolean isGameOver;
    private boolean isProjectileVisible;
    private boolean isFiring;
    private boolean shieldActive;

    private int playerX, playerY;
    private int projectileX, projectileY;

    private java.util.List<Point> obstacles;
    private java.util.List<Point> stars;
    private java.util.List<Color> starColors;
    private java.util.List<Integer> starSpeed;
    private java.util.List<Point> powerUps;

    private Image spaceship;
    private Image rockImage;
    private BufferedImage obstacleSheet;

    public SpaceGame() {
        setTitle("Space Game");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        spaceship = new ImageIcon("spaceship.png").getImage();
        rockImage = new ImageIcon("rock.png").getImage();

        try {
            obstacleSheet = javax.imageio.ImageIO.read(new File("obstacles.png"));
        } catch (Exception e) {
            obstacleSheet = null;
        }

        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };

        gamePanel.setLayout(null);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setBounds(10, 10, 150, 20);
        scoreLabel.setForeground(Color.BLUE);
        gamePanel.add(scoreLabel);

        healthLabel = new JLabel("Health: 100");
        healthLabel.setBounds(10, 30, 150, 20);
        healthLabel.setForeground(Color.GREEN);
        gamePanel.add(healthLabel);

        timerLabel = new JLabel("Time: 60");
        timerLabel.setBounds(10, 50, 150, 20);
        timerLabel.setForeground(Color.WHITE);
        gamePanel.add(timerLabel);

        levelLabel = new JLabel("Level: 1");
        levelLabel.setBounds(10, 70, 150, 20);
        levelLabel.setForeground(Color.ORANGE);
        gamePanel.add(levelLabel);

        add(gamePanel);
        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(this);

        playerX = WIDTH / 2 - PLAYER_WIDTH / 2;
        playerY = HEIGHT - PLAYER_HEIGHT - 60;
        projectileX = playerX + PLAYER_WIDTH / 2 - PROJECTILE_WIDTH / 2;
        projectileY = playerY;

        isProjectileVisible = false;
        isGameOver = false;
        isFiring = false;
        shieldActive = false;

        obstacles = new java.util.ArrayList<>();
        stars = new java.util.ArrayList<>();
        starColors = new java.util.ArrayList<>();
        starSpeed = new java.util.ArrayList<>();
        powerUps = new java.util.ArrayList<>();

        createStars();

        timer = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isGameOver) {
                    update();
                    gamePanel.repaint();
                }
            }
        });

        timer.start();
    }

    private void createStars() {
        Color[] colors = {Color.WHITE, Color.YELLOW, Color.CYAN, Color.PINK, Color.ORANGE};

        for (int i = 0; i < 80; i++) {
            stars.add(new Point((int) (Math.random() * WIDTH), (int) (Math.random() * HEIGHT)));
            starColors.add(colors[(int) (Math.random() * colors.length)]);
            starSpeed.add(1 + (int) (Math.random() * 3));
        }
    }

    private void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < stars.size(); i++) {
            g.setColor(starColors.get(i));
            Point star = stars.get(i);
            g.fillOval(star.x, star.y, 2, 2);
        }

        g.drawImage(spaceship, playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT, null);

        if (shieldActive) {
            g.setColor(Color.CYAN);
            g.drawOval(playerX - 7, playerY - 7, PLAYER_WIDTH + 14, PLAYER_HEIGHT + 14);
            g.drawString("Shield ON", 10, 95);
        }

        g.setColor(Color.CYAN);
        g.drawString("Shield Uses: " + shieldUses, 10, 115);

        if (isProjectileVisible) {
            g.setColor(Color.GREEN);
            g.fillRect(projectileX, projectileY, PROJECTILE_WIDTH, PROJECTILE_HEIGHT);
        }

        drawObstacles(g);
        drawPowerUps(g);

        if (isGameOver) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Game Over!", WIDTH / 2 - 80, HEIGHT / 2);
        }
    }

    private void drawObstacles(Graphics g) {
        for (int i = 0; i < obstacles.size(); i++) {
            Point obstacle = obstacles.get(i);

            if (obstacleSheet != null) {
                int spriteWidth = obstacleSheet.getWidth() / 4;
                int spriteIndex = i % 4;
                BufferedImage sprite = obstacleSheet.getSubimage(
                        spriteIndex * spriteWidth,
                        0,
                        spriteWidth,
                        obstacleSheet.getHeight()
                );
                g.drawImage(sprite, obstacle.x, obstacle.y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT, null);
            } else {
                g.drawImage(rockImage, obstacle.x, obstacle.y, OBSTACLE_WIDTH, OBSTACLE_HEIGHT, null);
            }
        }
    }

    private void drawPowerUps(Graphics g) {
        for (Point powerUp : powerUps) {
            g.setColor(Color.GREEN);
            g.fillOval(powerUp.x, powerUp.y, POWERUP_SIZE, POWERUP_SIZE);
            g.setColor(Color.WHITE);
            g.drawString("+", powerUp.x + 7, powerUp.y + 15);
        }
    }

    private void update() {
        tickCount++;

        moveStars();

        if (tickCount % 50 == 0) {
            countdown--;
        }

        if (shieldActive) {
            shieldTimer++;
            if (shieldTimer >= 250) {
                shieldActive = false;
                shieldTimer = 0;
            }
        }

        if (score >= 100) {
            level = 2;
        }

        int obstacleSpeed = level == 1 ? 3 : 5;
        double obstacleSpawnChance = level == 1 ? 0.02 : 0.04;

        moveObstacles(obstacleSpeed);
        spawnObstacles(obstacleSpawnChance);
        spawnPowerUps();
        movePowerUps();
        moveProjectile();
        checkPlayerObstacleCollision();
        checkProjectileObstacleCollision();
        checkPowerUpCollision();

        if (countdown <= 0 || health <= 0) {
            isGameOver = true;
        }

        scoreLabel.setText("Score: " + score);
        healthLabel.setText("Health: " + health);
        timerLabel.setText("Time: " + countdown);
        levelLabel.setText("Level: " + level);
    }

    private void moveStars() {
        for (int i = 0; i < stars.size(); i++) {
            stars.get(i).y += starSpeed.get(i);

            if (stars.get(i).y > HEIGHT) {
                stars.get(i).y = 0;
                stars.get(i).x = (int) (Math.random() * WIDTH);
            }
        }
    }

    private void moveObstacles(int obstacleSpeed) {
        for (int i = 0; i < obstacles.size(); i++) {
            obstacles.get(i).y += obstacleSpeed;

            if (obstacles.get(i).y > HEIGHT) {
                obstacles.remove(i);
                i--;
            }
        }
    }

    private void spawnObstacles(double obstacleSpawnChance) {
        if (Math.random() < obstacleSpawnChance) {
            int obstacleX = (int) (Math.random() * (WIDTH - OBSTACLE_WIDTH));
            obstacles.add(new Point(obstacleX, 0));
        }
    }

    private void spawnPowerUps() {
        if (Math.random() < 0.005) {
            int powerX = (int) (Math.random() * (WIDTH - POWERUP_SIZE));
            powerUps.add(new Point(powerX, 0));
        }
    }

    private void movePowerUps() {
        for (int i = 0; i < powerUps.size(); i++) {
            powerUps.get(i).y += 3;

            if (powerUps.get(i).y > HEIGHT) {
                powerUps.remove(i);
                i--;
            }
        }
    }

    private void moveProjectile() {
        if (isProjectileVisible) {
            projectileY -= PROJECTILE_SPEED;

            if (projectileY < 0) {
                isProjectileVisible = false;
            }
        }
    }

    private void checkPlayerObstacleCollision() {
        Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);

        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obstacleRect = new Rectangle(
                    obstacles.get(i).x,
                    obstacles.get(i).y,
                    OBSTACLE_WIDTH,
                    OBSTACLE_HEIGHT
            );

            if (playerRect.intersects(obstacleRect)) {
                if (!shieldActive) {
                    health -= 20;
                    playSound("collision.wav");
                }

                obstacles.remove(i);
                i--;
            }
        }
    }

    private void checkProjectileObstacleCollision() {
        Rectangle projectileRect = new Rectangle(projectileX, projectileY, PROJECTILE_WIDTH, PROJECTILE_HEIGHT);

        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obstacleRect = new Rectangle(
                    obstacles.get(i).x,
                    obstacles.get(i).y,
                    OBSTACLE_WIDTH,
                    OBSTACLE_HEIGHT
            );

            if (projectileRect.intersects(obstacleRect)) {
                obstacles.remove(i);
                score += 10;
                isProjectileVisible = false;
                break;
            }
        }
    }

    private void checkPowerUpCollision() {
        Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);

        for (int i = 0; i < powerUps.size(); i++) {
            Rectangle powerRect = new Rectangle(
                    powerUps.get(i).x,
                    powerUps.get(i).y,
                    POWERUP_SIZE,
                    POWERUP_SIZE
            );

            if (playerRect.intersects(powerRect)) {
                health += 15;

                if (health > 100) {
                    health = 100;
                }

                powerUps.remove(i);
                i--;
            }
        }
    }

    private void playSound(String fileName) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(fileName));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound missing: " + fileName);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();

        if (keyCode == KeyEvent.VK_LEFT && playerX > 0) {
            playerX -= PLAYER_SPEED;
        } else if (keyCode == KeyEvent.VK_RIGHT && playerX < WIDTH - PLAYER_WIDTH) {
            playerX += PLAYER_SPEED;
        } else if (keyCode == KeyEvent.VK_CONTROL && shieldUses > 0 && !shieldActive) {
            shieldActive = true;
            shieldUses--;
            shieldTimer = 0;
        } else if (keyCode == KeyEvent.VK_SPACE && !isFiring) {
            isFiring = true;
            projectileX = playerX + PLAYER_WIDTH / 2 - PROJECTILE_WIDTH / 2;
            projectileY = playerY;
            isProjectileVisible = true;
            playSound("fire.wav");

            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(500);
                        isFiring = false;
                    } catch (InterruptedException ex) {
                        ex.printStackTrace();
                    }
                }
            }).start();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SpaceGame().setVisible(true);
            }
        });
    }
}