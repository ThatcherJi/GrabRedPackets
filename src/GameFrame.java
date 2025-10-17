import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
// git

public class GameFrame extends Frame {
    // 窗口尺寸常量
    public static final int GAME_WIDTH = 600;
    public static final int GAME_HEIGHT = 600;
    // --- 新增：游戏总时长（秒） ---
    public static final int GAME_DURATION_SECONDS = 30;

    // 游戏对象
    private Player player;
    private List<RedPacket> redPackets = new ArrayList<>();
    private static final int PACKET_COUNT = 15; // 屏幕上红包的数量

    // 游戏状态
    private boolean gameOver = false;
    private long gameStartTime;
    private long timeLeft = GAME_DURATION_SECONDS; // 倒计时

    // --- 新增：计分变量 ---
    private int collectedCount = 0; // 收集到的红包个数
    private double totalAmount = 0.0; // 收集到的总金额

    // 加载图片 (请准备 player.png 和 redpacket.png)
    Image bgImg = loadImage("/images/bg.png");
    Image playerImg = loadImage("/images/player.png");
    Image packetImg = loadImage("/images/redpacket.png");


    public static void main(String[] args) {
        GameFrame frame = new GameFrame();
        frame.launchFrame();
    }

    public void launchFrame() {
        setTitle("抢红包游戏");
        setSize(GAME_WIDTH, GAME_HEIGHT);
        setLocation(400, 100);
        setResizable(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        // 记录游戏开始时间
        gameStartTime = System.currentTimeMillis();

        // 创建玩家对象
        player = new Player(285, 500, GAME_WIDTH, GAME_HEIGHT, playerImg);

        // 创建红包对象
        for (int i = 0; i < PACKET_COUNT; i++) {
            redPackets.add(new RedPacket(GAME_WIDTH, GAME_HEIGHT, packetImg));
        }

        // 启动键盘监听
        addKeyListener(new KeyMonitor());
        setVisible(true);
        new PaintThread().start();
    }

    @Override
    public void paint(Graphics g) {
        if (bgImg != null) {
            g.drawImage(bgImg, 0, 0, GAME_WIDTH, GAME_HEIGHT, null);
        }

        // 显示游戏信息
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g.drawString("倒计时: " + (timeLeft < 0 ? 0 : timeLeft) + " 秒", 20, 50);
        g.drawString("红包个数: " + collectedCount, 250, 50);
        g.drawString("总金额: " + String.format("%.2f", totalAmount) + " 元", 430, 50);

        if (gameOver) {
            // 如果游戏结束，显示最终得分
            g.setColor(Color.ORANGE);
            g.setFont(new Font("微软雅黑", Font.BOLD, 50));
            g.drawString("时间到!", 200, 250);
            g.setFont(new Font("微软雅黑", Font.BOLD, 30));
            g.drawString("最终获得 " + collectedCount + " 个红包", 180, 320);
            g.drawString("总计 " + String.format("%.2f", totalAmount) + " 元", 220, 370);
        } else {
            // 游戏未结束，绘制玩家和红包
            player.draw(g);
            for (RedPacket packet : redPackets) {
                packet.draw(g);
            }
        }
    }

    // 游戏主循环线程
    class PaintThread extends Thread {
        @Override
        public void run() {
            while (true) {
                if (!gameOver) {
                    // 更新倒计时
                    long elapsed = (System.currentTimeMillis() - gameStartTime) / 1000;
                    timeLeft = GAME_DURATION_SECONDS - elapsed;
                    if (timeLeft <= 0) {
                        gameOver = true;
                    }

                    // 移动所有对象
                    player.move();
                    for (RedPacket packet : redPackets) {
                        packet.move();
                        // --- 核心改动：碰撞检测逻辑 ---
                        if (player.getRect().intersects(packet.getRect())) {
                            // 碰撞后，计分并重置红包
                            totalAmount += packet.getValue(); // 累加金额
                            collectedCount++;                 // 增加个数
                            packet.reset();                   // 重置红包
                        }
                    }
                }
                repaint();
                try {
                    Thread.sleep(30); // 调整刷新率
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 键盘监听器
    class KeyMonitor extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (!gameOver) player.keyPressed(e);
        }

        @Override
        public void keyReleased(KeyEvent e) {
            if (!gameOver) player.keyReleased(e);
        }
    }

    // 双缓冲技术
    private Image offScreenImage = null;
    public void update(Graphics g) {
        if (offScreenImage == null) {
            offScreenImage = this.createImage(GAME_WIDTH, GAME_HEIGHT);
        }
        Graphics gOffScreen = offScreenImage.getGraphics();
        paint(gOffScreen);
        g.drawImage(offScreenImage, 0, 0, null);
    }

    // 封装的图片加载方法
    public Image loadImage(String imagePath) {
        URL imageUrl = getClass().getResource(imagePath);
        if (imageUrl != null) {
            try {
                return ImageIO.read(imageUrl);
            } catch (IOException e) {
                System.err.println("图片加载失败: " + imagePath);
                e.printStackTrace();
            }
        } else {
            System.err.println("找不到图片资源: " + imagePath);
        }
        return null;
    }
}