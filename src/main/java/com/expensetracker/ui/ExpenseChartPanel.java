
package com.expensetracker.ui;

import com.expensetracker.dao.TransactionDao;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExpenseChartPanel extends JPanel {

    private final TransactionDao dao = new TransactionDao();

    private Map<String, BigDecimal> categoryData;

    private final Color[] colors = {
            new Color(37, 99, 235),
            new Color(22, 163, 74),
            new Color(234, 88, 12),
            new Color(147, 51, 234),
            new Color(220, 38, 38),
            new Color(8, 145, 178),
            new Color(202, 138, 4),
            new Color(219, 39, 119)
    };

    public ExpenseChartPanel() {

        setBackground(Color.WHITE);

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                ),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        refreshChart();
    }

    public void refreshChart() {

        categoryData = dao.getExpenseByCategory();

        // Calculate height based on number of categories
        int categoryCount =
                categoryData == null ? 0 : categoryData.size();

        int chartHeight = Math.max(
                220,
                100 + (categoryCount * 25)
        );

        setPreferredSize(new Dimension(700, chartHeight));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, chartHeight));

        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setFont(new Font("Arial", Font.BOLD, 17));
        g2.setColor(new Color(30, 41, 59));

        g2.drawString("Expense by Category", 15, 25);

        if (categoryData == null || categoryData.isEmpty()) {

            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.setColor(Color.GRAY);

            g2.drawString(
                    "No expense records available.",
                    20, 100
            );

            g2.dispose();
            return;
        }

        List<String> categories =
                new ArrayList<>(categoryData.keySet());

        BigDecimal total = BigDecimal.ZERO;

        for (BigDecimal amount : categoryData.values()) {

            if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(amount);
            }
        }

        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            g2.dispose();
            return;
        }

        int x = 25;
        int y = 50;
        int size = 140;

        int startAngle = 0;
        int index = 0;

        // Draw pie chart
        for (String category : categories) {

            BigDecimal amount = categoryData.get(category);

            if (amount == null ||
                    amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            int angle = amount.multiply(BigDecimal.valueOf(360))
                    .divide(total, 0, RoundingMode.HALF_UP)
                    .intValue();

            Color color = colors[index % colors.length];

            g2.setColor(color);

            g2.fillArc(
                    x, y, size, size,
                    startAngle, angle
            );

            startAngle += angle;
            index++;
        }

        // Draw complete legend
        int legendX = 200;
        int legendY = 60;

        index = 0;

        for (String category : categories) {

            BigDecimal amount = categoryData.get(category);

            if (amount == null ||
                    amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            Color color = colors[index % colors.length];

            // Color box
            g2.setColor(color);

            g2.fillRect(
                    legendX,
                    legendY - 10,
                    12,
                    12
            );

            // Category and amount
            g2.setColor(new Color(51, 65, 85));

            g2.setFont(new Font("Arial", Font.PLAIN, 12));

            String label = category + " : ₹" +
                    amount.toPlainString();

            g2.drawString(
                    label,
                    legendX + 20,
                    legendY
            );

            legendY += 25;
            index++;
        }

        g2.dispose();
    }
}
