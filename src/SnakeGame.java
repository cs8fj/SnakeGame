import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SnakeGame extends JPanel implements ActionListener {
    private static final int CELL = 25;
    private static final int GRID = 24;
    private static final int START_DELAY = 140;
    private final LinkedList<Point> snake = new LinkedList();
    private final Random random = new Random();
    private final Timer timer = new Timer(140, this);
    private Point food;
    private Direction direction;
    private Direction nextDirection;
    private int score;
    private int highScore;
    private boolean gameOver;
    private boolean paused;

    public SnakeGame() {
        this.setPreferredSize(new Dimension(600, 625));
        this.setFocusable(true);
        this.addKeyListener(new KeyAdapter() {
            {
                Objects.requireNonNull(SnakeGame.this);
            }

            public void keyPressed(KeyEvent e) {
                SnakeGame.this.handleKey(e.getKeyCode());
            }
        });
        this.startGame();
    }

    private void startGame() {
        this.snake.clear();

        for(int i = 0; i < 3; ++i) {
            this.snake.add(new Point(10 - i, 12)); // where the snake starts
        }

        this.direction = this.nextDirection = SnakeGame.Direction.RIGHT; //where the snake first direction
        this.score = 0;
        this.gameOver = this.paused = false;
        this.spawnFood();
        this.timer.setDelay(140);// SPEED OF THE SNAKE
        this.timer.start();
    }

    private void spawnFood() {
        do {
            this.food = new Point(this.random.nextInt(24), this.random.nextInt(24)); //randowm spawn of food
        } while(this.snake.contains(this.food));

    }

    //Handling the keyborad by asci code
    private void handleKey(int key) {
        if (key == 38 && this.direction != SnakeGame.Direction.DOWN) {
            this.nextDirection = SnakeGame.Direction.UP;
        }

        if (key == 40 && this.direction != SnakeGame.Direction.UP) {
            this.nextDirection = SnakeGame.Direction.DOWN;
        }

        if (key == 37 && this.direction != SnakeGame.Direction.RIGHT) {
            this.nextDirection = SnakeGame.Direction.LEFT;
        }

        if (key == 39 && this.direction != SnakeGame.Direction.LEFT) {
            this.nextDirection = SnakeGame.Direction.RIGHT;
        }

        if (key == 80 && !this.gameOver) {
            this.paused = !this.paused;
        }

        if (key == 82 && this.gameOver) {
            this.startGame();
        }

        this.repaint();
    }

    public void actionPerformed(ActionEvent e) {
        if (!this.paused && !this.gameOver) {
            this.move();
        }

        this.repaint();
    }

    private void move() {
        this.direction = this.nextDirection;
        Point head = new Point((Point)this.snake.getFirst());
        switch (this.direction.ordinal()) {
            case 0 -> --head.y;
            case 1 -> ++head.y;
            case 2 -> --head.x;
            case 3 -> ++head.x;
        }

        boolean eating = head.equals(this.food);
        if (!eating) {
            this.snake.removeLast();
        }

        boolean hitWall = head.x < 0 || head.y < 0 || head.x >= 24 || head.y >= 24;
        if (!hitWall && !this.snake.contains(head)) {
            this.snake.addFirst(head);
            if (eating) {
                this.score += 10;//increasing the score value
                this.highScore = Math.max(this.highScore, this.score);
                this.timer.setDelay(Math.max(60, this.timer.getDelay() - 4)); //increase speed of the snake each time a food is eaten
                this.spawnFood();
            }

        } else {
            this.gameOver = true;
            this.timer.stop();
        }
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for(int x = 0; x < 24; ++x) {
            for(int y = 0; y < 24; ++y) {
                g.setColor((x + y) % 2 == 0 ? new Color(20, 24, 38) : new Color(25, 30, 46)); //different color for the grid
                g.fillRect(x * 25, y * 25, 25, 25);// background grid draw

            }
        }

        g.setColor(new Color(255, 0, 0)); //food color
        g.fillOval(this.food.x * 25 + 3, this.food.y * 25 + 3, 19, 19);//draw the food shape

        int i = 0;

        for(Point p : this.snake) {
            float fade = (float)(i++) / (float)this.snake.size();
            g.setColor(Color.getHSBColor(0.35F + 0.2F * fade, 0.8F, 0.95F - 0.35F * fade));//snake color
            g.fillRoundRect(p.x * 25 + 1, p.y * 25 + 1, 23, 23, 100, 100);//snake shape
        }

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", 1, 16));
        g.drawString("Score: " + this.score + "   Best: " + this.highScore + "   (P = pause)", 10, 620);

        g.setColor(Color.WHITE); //white color for font only at (game over and pausing)
        if (this.gameOver) {
            this.drawCentered(g, "GAME OVER - press R");
        } else if (this.paused) {
            this.drawCentered(g, "PAUSED");
        }

    }

    private void drawCentered(Graphics2D g, String text) {
        g.setFont(new Font("SansSerif", 1, 40)); //font size of game over and pause
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (this.getWidth() - width) / 2, this.getHeight() / 2);
    }

    public static void main(String[] args) { //frame of the game properties
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake Game");
            SnakeGame game = new SnakeGame();
            frame.add(game);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo((Component)null);
            frame.setDefaultCloseOperation(3);
            frame.setVisible(true);
            game.requestFocusInWindow();
        });
    }

    private static enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT;

        private Direction() {
        }
    }
}