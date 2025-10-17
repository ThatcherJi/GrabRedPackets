import java.awt.*;
import java.awt.event.KeyEvent;

public class Player {
    // 玩家的位置
    private int x, y;
    // 玩家的尺寸
    private static final int WIDTH = 30, HEIGHT = 30;
    // 移动速度
    private static final int SPEED = 5;
    // 移动方向的标志
    private boolean left, right, up, down;
    // 游戏窗口的边界
    private int boundsX, boundsY;

    private Image playerImg; // 玩家图片

    public Player(int x, int y, int boundsX, int boundsY, Image playerImg) {
        this.x = x;
        this.y = y;
        this.boundsX = boundsX;
        this.boundsY = boundsY;
        this.playerImg = playerImg;
    }

    public void draw(Graphics g) {
        // 如果有图片则使用图片，否则画一个黄色方块代替
        if (playerImg != null) {
            g.drawImage(playerImg, x, y, WIDTH, HEIGHT, null);
        } else {
            Color c = g.getColor();
            g.setColor(Color.YELLOW);
            g.fillRect(x, y, WIDTH, HEIGHT);
            g.setColor(c);
        }
    }

    public void move() {
        if (left && x > 0) x -= SPEED;
        if (right && x < boundsX - WIDTH) x += SPEED;
        if (up && y > 60) y -= SPEED; // 留出顶部空间显示信息
        if (down && y < boundsY - HEIGHT) y += SPEED;
    }

    public Rectangle getRect() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:  left = true; break;
            case KeyEvent.VK_RIGHT: right = true; break;
            case KeyEvent.VK_UP:    up = true; break;
            case KeyEvent.VK_DOWN:  down = true; break;
        }
    }

    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:  left = false; break;
            case KeyEvent.VK_RIGHT: right = false; break;
            case KeyEvent.VK_UP:    up = false; break;
            case KeyEvent.VK_DOWN:  down = false; break;
        }
    }
}