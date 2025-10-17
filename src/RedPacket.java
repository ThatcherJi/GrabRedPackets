import java.awt.*;
import java.util.concurrent.ThreadLocalRandom;

public class RedPacket {
    private double x, y;
    private static final int WIDTH = 30, HEIGHT = 40; // 红包尺寸
    private static final double SPEED = 2.5;
    private double degree;
    private int boundsX, boundsY;
    private double value; // 红包的金额

    private Image packetImg; // 红包图片

    public RedPacket(int boundsX, int boundsY, Image packetImg) {
        this.boundsX = boundsX;
        this.boundsY = boundsY;
        this.packetImg = packetImg;
        reset(); // 初始化位置和金额
    }

    // 重置红包的位置和金额（当被抢到后调用）
    public void reset() {
        // 随机生成在窗口内，避免一开始就在边缘
        this.x = ThreadLocalRandom.current().nextInt(50, boundsX - 50);
        this.y = ThreadLocalRandom.current().nextInt(50, boundsY - 50);
        // 随机飞行角度
        this.degree = Math.random() * Math.PI * 2;
        // 随机金额，0.01到10元之间
        this.value = ThreadLocalRandom.current().nextDouble(0.01, 10.0);
    }

    public void draw(Graphics g) {
        // 如果有图片则使用图片，否则画一个红色方块代替
        if (packetImg != null) {
            g.drawImage(packetImg, (int)x, (int)y, WIDTH, HEIGHT, null);
        } else {
            Color c = g.getColor();
            g.setColor(Color.RED);
            g.fillRect((int)x, (int)y, WIDTH, HEIGHT);
            g.setColor(c);
        }
    }

    public void move() {
        x += SPEED * Math.cos(degree);
        y += SPEED * Math.sin(degree);

        // 边界反弹
        if (y <= 60 || y >= boundsY - HEIGHT) { // 避开顶部信息区
            degree = -degree;
        }
        if (x <= 0 || x >= boundsX - WIDTH) {
            degree = Math.PI - degree;
        }
    }

    public Rectangle getRect() {
        return new Rectangle((int)x, (int)y, WIDTH, HEIGHT);
    }

    public double getValue() {
        return value;
    }
}