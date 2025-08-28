import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird implements ActionListener, KeyListener {

    JFrame jframe;
    JPanel jpanel;
    Timer timer;
    int ticks, yMotion, score;
    boolean gameOver, started;
    Rectangle bird;
    ArrayList<Rectangle> pipes;

    public FlappyBird() {
        jframe = new JFrame("Flappy Bird");
        jpanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };

        jframe.setSize(800, 600);
        jframe.add(jpanel);
        jframe.addKeyListener(this);
        jframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jframe.setResizable(false);
        jframe.setVisible(true);

        bird = new Rectangle(400, 300, 20, 20);
        pipes = new ArrayList<>();

        timer = new Timer(20, this);
        timer.start();
    }

    public void addPipe(boolean start) {
        int space = 200;
        int width = 100;
        int height = 50 + new Random().nextInt(300);

        if (start) {
            pipes.add(new Rectangle(800 + width + pipes.size() * 300, 600 - height, width, height));
            pipes.add(new Rectangle(800 + width + (pipes.size() - 1) * 300, 0, width, 600 - height - space));
        } else {
            pipes.add(new Rectangle(pipes.get(pipes.size() - 1).x + 600, 600 - height, width, height));
            pipes.add(new Rectangle(pipes.get(pipes.size() - 1).x, 0, width, 600 - height - space));
        }
    }

    public void jump() {
        if (gameOver) {
            bird = new Rectangle(400, 300, 20, 20);
            pipes.clear();
            yMotion = 0;
            score = 0;
            addPipe(true);
            addPipe(true);
            addPipe(true);
            addPipe(true);
            gameOver = false;
        }

        if (!started) {
            started = true;
        }

        if (yMotion > 0) {
            yMotion = 0;
        }
        yMotion -= 10;
    }

    public void draw(Graphics g) {
        g.setColor(Color.cyan);
        g.fillRect(0, 0, 800, 600);

        g.setColor(Color.orange);
        g.fillRect(0, 500, 800, 100);

        g.setColor(Color.green);
        g.fillRect(0, 500, 800, 20);

        g.setColor(Color.red);
        g.fillRect(bird.x, bird.y, bird.width, bird.height);

        for (Rectangle pipe : pipes) {
            g.setColor(Color.green.darker());
            g.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
        }

        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 50));

        if (!started) {
            g.drawString("Press SPACE to Start", 150, 300);
        }

        if (gameOver) {
            g.drawString("Game Over", 250, 300);
        }

        if (!gameOver && started) {
            g.drawString(String.valueOf(score), 375, 100);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int speed = 10;
        ticks++;

        if (started) {
            for (int i = 0; i < pipes.size(); i++) {
                Rectangle pipe = pipes.get(i);
                pipe.x -= speed;
            }

            if (ticks % 2 == 0 && yMotion < 15) {
                yMotion += 2;
            }

            bird.y += yMotion;

            ArrayList<Rectangle> toRemove = new ArrayList<>();
            for (Rectangle pipe : pipes) {
                if (pipe.x + pipe.width < 0) {
                    toRemove.add(pipe);
                }

                if (pipe.intersects(bird)) {
                    gameOver = true;
                    bird.x = pipe.x - bird.width;
                }
            }

            pipes.removeAll(toRemove);

            if (ticks % 90 == 0) {
                addPipe(false);
            }

            for (Rectangle pipe : pipes) {
                if (pipe.y == 0 && bird.x + bird.width / 2 > pipe.x + pipe.width / 2 - 10
                        && bird.x + bird.width / 2 < pipe.x + pipe.width / 2 + 10) {
                    score++;
                }
            }

            if (bird.y > 500 || bird.y < 0) {
                gameOver = true;
            }

            if (bird.y + yMotion >= 500) {
                bird.y = 500 - bird.height;
            }
        }

        jpanel.repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            jump();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        new FlappyBird();
    }
}
