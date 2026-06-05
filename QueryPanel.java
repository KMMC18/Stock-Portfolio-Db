package StockPortFolioDB;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Tab 3 – Data Query.
 *
 * Query 1 – Transactions by Investor
 *     Filters : Investor (dropdown), Trade Type (All / BUY / SELL),
 *               Sort (Date newest first / oldest first / Quantity high→low)
 *     Joins   : INVESTOR → TRADETRANSACTION → STOCK → COMPANY
 *     Columns : Trade Date, Trade Type, Ticker Symbol, Company Name,
 *               Industry, Quantity, Price per Share
 *
 * Query 2 – Top N Stocks by Total Trade Volume
 *     Filters : Industry (dropdown — All or specific), Top N (5 / 15 / 25 / All)
 *     Joins   : STOCK → TRADETRANSACTION → COMPANY (GROUP BY + SUM/COUNT)
 *     Columns : Rank, Ticker Symbol, Company Name, Industry,
 *               Total Shares Traded, Number of Transactions
 */
public class QueryPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // ── Query 1 ──────────────────────────────────────────────────
    private JComboBox<String> cmbQ1Investor;
    private JComboBox<String> cmbQ1TradeType;
    private JComboBox<String> cmbQ1Sort;
    private JTable            tblQ1;
    private DefaultTableModel mdlQ1;
    private JLabel            lblQ1Count;

    // ── Query 2 ──────────────────────────────────────────────────
    private JComboBox<String> cmbQ2Industry;
    private JComboBox<String> cmbQ2TopN;
    private JTable            tblQ2;
    private DefaultTableModel mdlQ2;
    private JLabel            lblQ2Count;

    public QueryPanel() {
        setLayout(new BorderLayout(0, 0));

        JLabel hint = new JLabel("  Set filters and click Run Query to display results.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        add(hint, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane(JTabbedPane.LEFT);
        subTabs.addTab("Transactions by Investor", buildQuery1());
        subTabs.addTab("Top N by Trade Volume",    buildQuery2());

        add(subTabs, BorderLayout.CENTER);
    }

    /** Called by StockPortfolioGUI when this tab gains focus. */
    public void refreshCombos() {
        loadInvestorsIntoCombo(cmbQ1Investor);
        loadIndustriesIntoCombo(cmbQ2Industry);
    }

    // ── Query 1 – Transactions by Investor ───────────────────────
    private JPanel buildQuery1() {
        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filters.setBorder(new TitledBorder("Filters"));

        cmbQ1Investor  = new JComboBox<>();
        loadInvestorsIntoCombo(cmbQ1Investor);

        cmbQ1TradeType = new JComboBox<>(new String[]{"All", "BUY", "SELL"});

        cmbQ1Sort = new JComboBox<>(new String[]{
            "Date (Newest First)",
            "Date (Oldest First)",
            "Quantity (High → Low)"
        });

        filters.add(new JLabel("Investor:"));
        filters.add(cmbQ1Investor);
        filters.add(Box.createHorizontalStrut(10));
        filters.add(new JLabel("Trade Type:"));
        filters.add(cmbQ1TradeType);
        filters.add(Box.createHorizontalStrut(10));
        filters.add(new JLabel("Sort:"));
        filters.add(cmbQ1Sort);

        JButton btnRun = runButton();
        filters.add(Box.createHorizontalStrut(16));
        filters.add(btnRun);

        outer.add(filters, BorderLayout.NORTH);

        mdlQ1 = new DefaultTableModel(
            new String[]{"Trade Date", "Trade Type", "Ticker Symbol",
                         "Company Name", "Industry", "Quantity", "Price per Share"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblQ1 = styledTable(mdlQ1);
        outer.add(new JScrollPane(tblQ1), BorderLayout.CENTER);

        lblQ1Count = countLabel();
        outer.add(lblQ1Count, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> runQuery1());
        return outer;
    }

    private void runQuery1() {
        String investorItem = (String) cmbQ1Investor.getSelectedItem();
        if (investorItem == null) return;
        int investorId = extractId(investorItem);

        String tradeType = (String) cmbQ1TradeType.getSelectedItem();
        boolean allTypes = "All".equals(tradeType);

        String orderBy;
        switch (cmbQ1Sort.getSelectedIndex()) {
            case 1:  orderBy = "t.TradeDate ASC";   break;
            case 2:  orderBy = "t.Quantity DESC";    break;
            default: orderBy = "t.TradeDate DESC";   break;
        }

        StringBuilder sql = new StringBuilder(
            "SELECT t.TradeDate, t.TradeType, s.TickerSymbol, " +
            "       c.CompanyName, c.Industry, t.Quantity, t.PricePerShare " +
            "FROM TRADETRANSACTION t " +
            "JOIN BROKERAGEACCOUNT ba ON t.AccountID = ba.AccountID " +
            "JOIN INVESTOR inv        ON ba.InvestorID = inv.InvestorID " +
            "JOIN STOCK s             ON t.StockID = s.StockID " +
            "JOIN COMPANY c           ON s.CompanyID = c.CompanyID " +
            "WHERE inv.InvestorID = ? "
        );
        if (!allTypes) sql.append("AND t.TradeType = ? ");
        sql.append("ORDER BY ").append(orderBy);

        mdlQ1.setRowCount(0);
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, investorId);
            if (!allTypes) ps.setString(idx, tradeType);

            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                mdlQ1.addRow(new Object[]{
                    rs.getDate("TradeDate"),
                    rs.getString("TradeType"),
                    rs.getString("TickerSymbol"),
                    rs.getString("CompanyName"),
                    rs.getString("Industry"),
                    String.format("%,d", rs.getInt("Quantity")),
                    String.format("$%.2f", rs.getDouble("PricePerShare"))
                });
                count++;
            }
            lblQ1Count.setText("  " + count + " record(s) returned.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Query error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Query 2 – Top N Stocks by Total Trade Volume ─────────────
    private JPanel buildQuery2() {
        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filters.setBorder(new TitledBorder("Filters"));

        cmbQ2Industry = new JComboBox<>();
        loadIndustriesIntoCombo(cmbQ2Industry);

        cmbQ2TopN = new JComboBox<>(new String[]{"Top 5", "Top 15", "Top 25", "All"});
        cmbQ2TopN.setSelectedIndex(0);

        filters.add(new JLabel("Industry:"));
        filters.add(cmbQ2Industry);
        filters.add(Box.createHorizontalStrut(16));
        filters.add(new JLabel("Show:"));
        filters.add(cmbQ2TopN);

        JButton btnRun = runButton();
        filters.add(Box.createHorizontalStrut(16));
        filters.add(btnRun);

        outer.add(filters, BorderLayout.NORTH);

        mdlQ2 = new DefaultTableModel(
            new String[]{"Rank", "Ticker Symbol", "Company Name",
                         "Industry", "Total Shares Traded", "Number of Transactions"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblQ2 = styledTable(mdlQ2);
        outer.add(new JScrollPane(tblQ2), BorderLayout.CENTER);

        lblQ2Count = countLabel();
        outer.add(lblQ2Count, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> runQuery2());
        return outer;
    }

    private void runQuery2() {
        String industryItem = (String) cmbQ2Industry.getSelectedItem();
        boolean allIndustries = industryItem == null || industryItem.equals("All Industries");

        String topNStr = (String) cmbQ2TopN.getSelectedItem();
        boolean limitAll = "All".equals(topNStr);
        int limit = limitAll ? Integer.MAX_VALUE : Integer.parseInt(topNStr.replace("Top ", ""));

        StringBuilder sql = new StringBuilder(
            "SELECT s.TickerSymbol, c.CompanyName, c.Industry, " +
            "       SUM(t.Quantity) AS TotalShares, COUNT(t.TransactionID) AS NumTransactions " +
            "FROM STOCK s " +
            "JOIN COMPANY c           ON s.CompanyID = c.CompanyID " +
            "JOIN TRADETRANSACTION t  ON t.StockID = s.StockID "
        );
        if (!allIndustries) sql.append("WHERE c.Industry = ? ");
        sql.append("GROUP BY s.StockID, s.TickerSymbol, c.CompanyName, c.Industry ");
        sql.append("ORDER BY TotalShares DESC");
        if (!limitAll) sql.append(" LIMIT ?");

        mdlQ2.setRowCount(0);
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (!allIndustries) ps.setString(idx++, industryItem);
            if (!limitAll)      ps.setInt(idx, limit);

            ResultSet rs = ps.executeQuery();
            int rank = 1, count = 0;
            while (rs.next()) {
                mdlQ2.addRow(new Object[]{
                    rank++,
                    rs.getString("TickerSymbol"),
                    rs.getString("CompanyName"),
                    rs.getString("Industry"),
                    String.format("%,d", rs.getLong("TotalShares")),
                    String.format("%,d", rs.getInt("NumTransactions"))
                });
                count++;
            }
            lblQ2Count.setText("  " + count + " record(s) returned.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Query error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── DB loaders ───────────────────────────────────────────────
    private void loadInvestorsIntoCombo(JComboBox<String> cmb) {
        cmb.removeAllItems();
        try {
            Connection con = DatabaseConnection.getConnection();
            if (con == null || con.isClosed()) {
                cmb.addItem("(no connection)");
                return;
            }
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT InvestorID, FirstName, LastName FROM INVESTOR ORDER BY LastName, FirstName");
            while (rs.next())
                cmb.addItem(rs.getInt(1) + " – " + rs.getString(2) + " " + rs.getString(3));
            if (cmb.getItemCount() == 0)
                cmb.addItem("(no investors found)");
        } catch (SQLException ex) {
            cmb.addItem("(connection error)");
            System.out.println("loadInvestorsIntoCombo error: " + ex.getMessage());
        }
    }

    private void loadIndustriesIntoCombo(JComboBox<String> cmb) {
        cmb.removeAllItems();
        cmb.addItem("All Industries");
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT Industry FROM COMPANY ORDER BY Industry")) {
            while (rs.next()) cmb.addItem(rs.getString(1));
        } catch (SQLException ex) { /* keep "All Industries" only */ }
    }

    // ── Utilities ────────────────────────────────────────────────
    private int extractId(String item) {
        return Integer.parseInt(item.split(" – ")[0].trim());
    }

    private JButton runButton() {
        JButton btn = new JButton("Run Query");
        btn.setBackground(new Color(60, 130, 200));
        btn.setForeground(Color.BLUE);
        btn.setFocusPainted(false);
        return btn;
    }

    private JLabel countLabel() {
        JLabel lbl = new JLabel("Run a query to see results.");
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lbl.setForeground(Color.GRAY);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
        return lbl;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        return table;
    }
}
