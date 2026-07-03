import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * 极简优雅风入场动画 (Zen Splash Screen)
 * 使用三角函数实现双星螺旋碰撞、冲击波特效和纯净的淡入淡出。
 * 彻底抛弃花里胡哨的赛博朋克风，主打一个“苹果级”的高级质感。
 */
public class SplashAnimation extends JWindow {
    private double angle = 0;
    private double radius = 100; // 初始旋转半径
    private int phase = 0;       // 0: 盘旋接近, 1: 碰撞爆炸, 2: 停顿淡出
    
    private float shockwaveRadius = 0;
    private float shockwaveAlpha = 1.0f;
    private float textAlpha = 0f;
    private float globalAlpha = 0f;
    private int holdFrames = 0;

    public SplashAnimation() {
        setSize(400, 400);
        setLocationRelativeTo(null); // 屏幕居中
        setBackground(new Color(0, 0, 0, 0)); // 透明底色

        // 60FPS 的丝滑动画定时器
        Timer timer = new Timer(16, e -> { 
            if (phase == 0) {
                // 窗口整体淡入
                if (globalAlpha < 1f) globalAlpha = Math.min(1f, globalAlpha + 0.05f);
                
                angle += 0.15; // 旋转速度
                radius -= 0.8; // 螺旋向内缩小半径
                
                if (radius <= 0) {
                    radius = 0;
                    phase = 1; // 撞击！进入下一阶段
                }
            } else if (phase == 1) {
                shockwaveRadius += 6; // 冲击波放大
                shockwaveAlpha = Math.max(0f, shockwaveAlpha - 0.04f); // 冲击波消散
                textAlpha = Math.min(1f, textAlpha + 0.05f); // 文字浮现
                
                if (shockwaveAlpha <= 0 && textAlpha >= 1f) {
                    phase = 2; // 进入悬停展示阶段
                }
            } else if (phase == 2) {
                holdFrames++;
                if (holdFrames > 50) { // 悬停大约 0.8 秒后，整体淡出
                    globalAlpha = Math.max(0f, globalAlpha - 0.05f); 
                    if (globalAlpha <= 0) {
                        ((Timer)e.getSource()).stop();
                        dispose(); // 销毁动画窗口
                        
                        // 正式启动主界面
                        SwingUtilities.invokeLater(() -> {
                            GomokuGame window = new GomokuGame();
                            window.setVisible(true);
                        });
                    }
                }
            }
            repaint(); // 每一帧重新绘图
        });
        timer.start();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));

        // 1. 画一个质感极佳的深色高级灰背景
        RoundRectangle2D bg = new RoundRectangle2D.Float(10, 10, 380, 380, 30, 30);
        g2d.setColor(new Color(25, 25, 25));
        g2d.fill(bg);
        // 画一圈细微的边框，增加层次感
        g2d.setColor(new Color(50, 50, 50));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(bg);

        // 画面中心坐标
        int cx = 200;
        int cy = 170;

        if (phase == 0) {
            // 通过三角函数 (sin, cos) 计算黑白双子的相对运动轨迹
            int bx = cx + (int)(radius * Math.cos(angle));
            int by = cy + (int)(radius * Math.sin(angle));
            // 白子在黑子的对立面 (+ PI，即 180 度)
            int wx = cx + (int)(radius * Math.cos(angle + Math.PI));
            int wy = cy + (int)(radius * Math.sin(angle + Math.PI));

            // 画一个极简的轨道辅助线（若隐若现）
            g2d.setColor(new Color(255, 255, 255, 20));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawOval(cx - (int)radius, cy - (int)radius, (int)radius*2, (int)radius*2);

            // 画出具有 3D 渐变效果的黑白双子
            drawStone(g2d, bx, by, 36, true);
            drawStone(g2d, wx, wy, 36, false);
            
        } else {
            // 碰撞后的特效
            if (phase == 1) {
                // 蓝色的能量冲击波往外扩散
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shockwaveAlpha * globalAlpha));
                g2d.setColor(new Color(0, 180, 255));
                g2d.setStroke(new BasicStroke(3));
                g2d.drawOval(cx - (int)shockwaveRadius, cy - (int)shockwaveRadius, (int)shockwaveRadius*2, (int)shockwaveRadius*2);
            }
            
            // 画面中心留下一颗黑子
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, globalAlpha));
            drawStone(g2d, cx, cy, 36, true); 
            
            // 极简风文字淡入
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, textAlpha * globalAlpha));
            g2d.setFont(new Font("Arial", Font.BOLD, 38));
            g2d.setColor(Color.WHITE);
            String text = "GOMOKU";
            int tw = g2d.getFontMetrics().stringWidth(text);
            g2d.drawString(text, cx - tw/2, cy + 90);
            
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 15));
            g2d.setColor(new Color(150, 150, 150));
            String sub = "优 雅 · 极 简 · 博 弈";
            int sw = g2d.getFontMetrics().stringWidth(sub);
            g2d.drawString(sub, cx - sw/2, cy + 125);
        }
    }

    /**
     * 复用 3D 棋子渲染算法
     */
    private void drawStone(Graphics2D g2d, int x, int y, int size, boolean isBlack) {
        if (isBlack) {
            RadialGradientPaint paint = new RadialGradientPaint(
                new Point(x - size/4, y - size/4), size, 
                new float[]{0.0f, 1.0f}, 
                new Color[]{Color.LIGHT_GRAY, Color.BLACK}
            );
            g2d.setPaint(paint);
        } else {
            RadialGradientPaint paint = new RadialGradientPaint(
                new Point(x - size/4, y - size/4), size, 
                new float[]{0.0f, 1.0f}, 
                new Color[]{Color.WHITE, new Color(150, 150, 150)}
            );
            g2d.setPaint(paint);
        }
        g2d.fillOval(x - size/2, y - size/2, size, size);
    }
}
