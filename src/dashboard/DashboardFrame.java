package dashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class DashboardFrame extends JFrame {

    private User user;
    private SalesDAO salesDAO = new SalesDAO();

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("ViteDashboard - Dashboard (" + user.getRole() + ")");
        setSize(900, 600);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Top Panel - Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 1, 10, 10)); // Only Total Sales for now
        int totalSales = salesDAO.getTotalSales();
        JLabel totalSalesCard = new JLabel("Total Sales: ₹" + totalSales);
        totalSalesCard.setFont(new Font("Arial", Font.BOLD, 26));
        totalSalesCard.setHorizontalAlignment(SwingConstants.CENTER);
        totalSalesCard.setOpaque(true);
        totalSalesCard.setBackground(new Color(52, 152, 219));
        totalSalesCard.setForeground(Color.WHITE);
        totalSalesCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        cardsPanel.add(totalSalesCard);

        add(cardsPanel, BorderLayout.NORTH);

        // Center Panel - Chart
        ChartPanelCustom chartPanel = new ChartPanelCustom();
        chartPanel.setData(fetchChartData());
        add(chartPanel, BorderLayout.CENTER);

        // Bottom Panel - Table
        JTable table = new JTable();
        JScrollPane tableScroll = new JScrollPane(table);
        add(tableScroll, BorderLayout.SOUTH);

        populateTable(table);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void populateTable(JTable table) {
        ArrayList<SalesRecord> salesList = salesDAO.getSalesList();

        String[] columns = {"Date", "Product", "Category", "Amount"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (SalesRecord s : salesList) {
            Object[] row = {s.getDate(), s.getProduct(), s.getCategory(), s.getAmount()};
            model.addRow(row);
        }

        table.setModel(model);
    }

    private int[] fetchChartData() {
        // Simple example: total sales per month Jan-Jun
        int[] data = new int[6];
        ArrayList<SalesRecord> salesList = salesDAO.getSalesList();

        for (SalesRecord s : salesList) {
            int month = Integer.parseInt(s.getDate().split("-")[1]); // yyyy-MM-dd
            if (month >= 1 && month <= 6) {
                data[month - 1] += s.getAmount();
            }
        }

        return data;
    }
}
