import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 画板绘制类 (View层)
 * 作用：它就像一张画布，不管游戏规则，只负责把二维数组里的数字用图形画出来。
 * 【新增特效】：引入了可一键切换的“皮肤系统”，支持“经典原木版”和“赛博科技版”。
 */
public class BoardPanel extends JPanel {
    
    // 我们把每一个小格子的宽和高定为 40 像素
    public static final int CELL_SIZE = 40;       
    public static final int MARGIN = 40;          
    
    // 主题常量，0代表经典木盘，1代表科幻风
    public static final int THEME_CLASSIC = 0;
    public static final int THEME_CYBER = 1;
    public static final int THEME_CUTE = 2; // 新增可爱风
    
    private int currentTheme = THEME_CLASSIC;

    private GameModel model; 
    private BoardClickListener listener; 

    public interface BoardClickListener {
        void onBoardClicked(int x, int y);
    }

    public BoardPanel(GameModel gameModel, BoardClickListener clickListener) {
        this.model = gameModel;
        this.listener = clickListener;
        
        int totalWidth = GameModel.BOARD_SIZE * CELL_SIZE + MARGIN * 2;
        int totalHeight = GameModel.BOARD_SIZE * CELL_SIZE + MARGIN * 2;
        
        this.setPreferredSize(new Dimension(totalWidth, totalHeight));
        this.setBackground(new Color(222, 184, 135)); // 默认经典背景

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    /**
     * 切换皮肤主题的方法，会被主窗口的菜单调用
     */
    public void setTheme(int theme) {
        this.currentTheme = theme;
        if (theme == THEME_CLASSIC) {
            this.setBackground(new Color(222, 184, 135)); // 经典木色
        } else if (theme == THEME_CYBER) {
            this.setBackground(new Color(15, 20, 35)); // 科技风：深空蓝
        } else if (theme == THEME_CUTE) {
            this.setBackground(new Color(255, 228, 225)); // 可爱风：马卡龙粉 (Misty Rose)
        }
        this.repaint(); // 强制重新画图，实现瞬间一键换肤！
    }

    private void handleMouseClick(int mouseX, int mouseY) {
        int arrayX = (mouseX - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
        int arrayY = (mouseY - MARGIN + CELL_SIZE / 2) / CELL_SIZE;
        
        if (this.listener != null) {
            this.listener.onBoardClicked(arrayX, arrayY);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); 
        Graphics2D g2d = (Graphics2D) g; 
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGridLines(g2d);     
        drawAxisLabels(g2d);    
        drawStarPoints(g2d);    
        drawAllStones(g2d);     
        drawLastMoveMarker(g2d);
    }

    private void drawGridLines(Graphics2D g2d) {
        int size = GameModel.BOARD_SIZE;
        
        // 根据不同皮肤画不同风格的线
        if (currentTheme == THEME_CLASSIC) {
            g2d.setColor(Color.BLACK); 
            g2d.setStroke(new BasicStroke(1));
        } else if (currentTheme == THEME_CYBER) {
            // 科技版：发光的青色半透明网格线
            g2d.setColor(new Color(0, 200, 255, 120)); 
            g2d.setStroke(new BasicStroke(2));
        } else if (currentTheme == THEME_CUTE) {
            // 可爱版：粗白线奶油质感
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        }
        
        for (int i = 0; i < size; i++) {
            int pos = MARGIN + i * CELL_SIZE;
            g2d.drawLine(MARGIN, pos, MARGIN + (size - 1) * CELL_SIZE, pos);
            g2d.drawLine(pos, MARGIN, pos, MARGIN + (size - 1) * CELL_SIZE);
        }
    }

    private void drawAxisLabels(Graphics2D g2d) {
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        
        if (currentTheme == THEME_CLASSIC) {
            g2d.setColor(Color.DARK_GRAY);
        } else if (currentTheme == THEME_CYBER) {
            g2d.setColor(new Color(0, 255, 255)); // 科技版青色字体
        } else if (currentTheme == THEME_CUTE) {
            g2d.setColor(new Color(255, 105, 180)); // 可爱风：猛男粉字体
        }
        
        int size = GameModel.BOARD_SIZE;
        for (int i = 0; i < size; i++) {
            String charLabel = String.valueOf((char)('A' + i));
            int charX = MARGIN + i * CELL_SIZE - 4; 
            int topCharY = MARGIN - 15; 
            g2d.drawString(charLabel, charX, topCharY);
            
            String numLabel = String.valueOf(i + 1);
            int leftNumX = MARGIN - 25;
            int numY = MARGIN + i * CELL_SIZE + 4;
            g2d.drawString(numLabel, leftNumX, numY);
        }
    }

    private void drawStarPoints(Graphics2D g2d) {
        int[] stars = {3, 7, 11}; 
        
        if (currentTheme == THEME_CLASSIC) {
            g2d.setColor(Color.BLACK);
            for (int i = 0; i < stars.length; i++) {
                for (int j = 0; j < stars.length; j++) {
                    int px = MARGIN + stars[i] * CELL_SIZE;
                    int py = MARGIN + stars[j] * CELL_SIZE;
                    g2d.fillOval(px - 4, py - 4, 8, 8); // 普通小圆点
                }
            }
        } else if (currentTheme == THEME_CYBER) {
            // 科技版：把圆点换成具有极客感的“十字雷达准星”
            g2d.setColor(new Color(0, 255, 255));
            g2d.setStroke(new BasicStroke(2));
            for (int i = 0; i < stars.length; i++) {
                for (int j = 0; j < stars.length; j++) {
                    int px = MARGIN + stars[i] * CELL_SIZE;
                    int py = MARGIN + stars[j] * CELL_SIZE;
                    g2d.drawLine(px - 6, py, px + 6, py);
                    g2d.drawLine(px, py - 6, px, py + 6);
                }
            }
        } else if (currentTheme == THEME_CUTE) {
            // 可爱版：画一朵小白花点缀代替星位
            for (int i = 0; i < stars.length; i++) {
                for (int j = 0; j < stars.length; j++) {
                    int px = MARGIN + stars[i] * CELL_SIZE;
                    int py = MARGIN + stars[j] * CELL_SIZE;
                    g2d.setColor(new Color(255, 182, 193)); // 浅粉色底
                    g2d.fillOval(px - 5, py - 5, 10, 10);
                    g2d.setColor(Color.WHITE); // 白色小花心
                    g2d.fillOval(px - 2, py - 2, 4, 4);
                }
            }
        }
    }

    private void drawAllStones(Graphics2D g2d) {
        int[][] currentBoard = this.model.getBoard();
        int size = GameModel.BOARD_SIZE;
        
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int colorValue = currentBoard[row][col];
                if (colorValue == 1) {
                    drawSingleStone(g2d, row, col, true);
                } else if (colorValue == 2) {
                    drawSingleStone(g2d, row, col, false);
                }
            }
        }
    }

    private void drawSingleStone(Graphics2D g2d, int gridX, int gridY, boolean isBlack) {
        int startX = MARGIN + gridX * CELL_SIZE - CELL_SIZE / 2 + 2;
        int startY = MARGIN + gridY * CELL_SIZE - CELL_SIZE / 2 + 2;
        int stoneSize = CELL_SIZE - 4; 

        if (currentTheme == THEME_CLASSIC) {
            // 经典版的 3D 渐变玻璃球
            if (isBlack) {
                RadialGradientPaint paint = new RadialGradientPaint(
                    new Point(startX + stoneSize / 3, startY + stoneSize / 3), stoneSize, 
                    new float[]{0.0f, 1.0f}, new Color[]{Color.LIGHT_GRAY, Color.BLACK});
                g2d.setPaint(paint);
            } else {
                RadialGradientPaint paint = new RadialGradientPaint(
                    new Point(startX + stoneSize / 3, startY + stoneSize / 3), stoneSize, 
                    new float[]{0.0f, 1.0f}, new Color[]{Color.WHITE, Color.GRAY});
                g2d.setPaint(paint);
            }
            g2d.fillOval(startX, startY, stoneSize, stoneSize); 
        } else if (currentTheme == THEME_CYBER) {
            // 科技版：扁平霓虹风格，类似数字矩阵节点芯片
            if (isBlack) {
                g2d.setColor(new Color(10, 20, 60)); // 深渊蓝内核
                g2d.fillOval(startX, startY, stoneSize, stoneSize);
                g2d.setColor(new Color(0, 255, 255)); // 霓虹青色边框
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(startX, startY, stoneSize, stoneSize);
                g2d.fillRect(startX + stoneSize/2 - 2, startY + stoneSize/2 - 2, 4, 4); // 核心芯片发光点
            } else {
                g2d.setColor(new Color(230, 240, 255)); // 亮白内核
                g2d.fillOval(startX, startY, stoneSize, stoneSize);
                g2d.setColor(new Color(255, 0, 255)); // 霓虹品红边框
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(startX, startY, stoneSize, stoneSize);
                g2d.setColor(Color.BLACK);
                g2d.fillRect(startX + stoneSize/2 - 2, startY + stoneSize/2 - 2, 4, 4);
            }
        } else if (currentTheme == THEME_CUTE) {
            // 可爱版：用代码强行画出小动物头像 (黑巧克力熊 vs 奶油雪兔)
            if (isBlack) {
                // 黑子变成了巧克力熊
                g2d.setColor(new Color(101, 67, 33)); // 巧克力色
                g2d.fillOval(startX, startY - 4, 12, 12); // 左耳
                g2d.fillOval(startX + stoneSize - 12, startY - 4, 12, 12); // 右耳
                g2d.fillOval(startX, startY, stoneSize, stoneSize); // 圆圆的熊脸
                
                // 腮红
                g2d.setColor(new Color(255, 182, 193, 180));
                g2d.fillOval(startX + 4, startY + stoneSize/2 + 2, 8, 5);
                g2d.fillOval(startX + stoneSize - 12, startY + stoneSize/2 + 2, 8, 5);
                
                // 豆豆眼
                g2d.setColor(Color.BLACK);
                g2d.fillOval(startX + 10, startY + 12, 4, 4);
                g2d.fillOval(startX + stoneSize - 14, startY + 12, 4, 4);
            } else {
                // 白子变成了奶油雪兔
                g2d.setColor(new Color(255, 250, 250)); // 奶油白
                g2d.fillOval(startX + 6, startY - 12, 8, 20); // 左长耳
                g2d.fillOval(startX + stoneSize - 14, startY - 12, 8, 20); // 右长耳
                g2d.fillOval(startX, startY, stoneSize, stoneSize); // 兔脸
                
                // 腮红
                g2d.setColor(new Color(255, 105, 180, 150));
                g2d.fillOval(startX + 4, startY + stoneSize/2 + 2, 8, 5);
                g2d.fillOval(startX + stoneSize - 12, startY + stoneSize/2 + 2, 8, 5);
                
                // 豆豆眼
                g2d.setColor(Color.BLACK);
                g2d.fillOval(startX + 10, startY + 14, 4, 4);
                g2d.fillOval(startX + stoneSize - 14, startY + 14, 4, 4);
            }
        }
    }

    private void drawLastMoveMarker(Graphics2D g2d) {
        List<Point> history = this.model.getHistory();
        if (history.size() > 0) {
            Point lastPoint = history.get(history.size() - 1);
            int boxX = MARGIN + lastPoint.x * CELL_SIZE - 5;
            int boxY = MARGIN + lastPoint.y * CELL_SIZE - 5;
            
            if (currentTheme == THEME_CLASSIC) {
                g2d.setColor(Color.RED);
                g2d.drawRect(boxX + 2, boxY + 2, 6, 6); // 简单的红框
            } else if (currentTheme == THEME_CYBER) {
                // 科技版：画一个类似于狙击步枪雷达锁定的四个角括弧 [ ]
                g2d.setColor(Color.YELLOW);
                g2d.setStroke(new BasicStroke(2));
                int s = 10; // 括弧的边长
                // 左上角
                g2d.drawLine(boxX, boxY, boxX + 4, boxY);
                g2d.drawLine(boxX, boxY, boxX, boxY + 4);
                // 右上角
                g2d.drawLine(boxX + s, boxY, boxX + s - 4, boxY);
                g2d.drawLine(boxX + s, boxY, boxX + s, boxY + 4);
                // 左下角
                g2d.drawLine(boxX, boxY + s, boxX + 4, boxY + s);
                g2d.drawLine(boxX, boxY + s, boxX, boxY + s - 4);
                // 右下角
                g2d.drawLine(boxX + s, boxY + s, boxX + s - 4, boxY + s);
                g2d.drawLine(boxX + s, boxY + s, boxX + s, boxY + s - 4);
            } else if (currentTheme == THEME_CUTE) {
                // 可爱版：画一个粉红色的虚线圆圈光环圈住刚下的小动物
                g2d.setColor(new Color(255, 20, 147)); // 深粉色
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{4}, 0));
                g2d.drawOval(boxX - 4, boxY - 4, 18, 18);
            }
        }
    }
}
