package com.credence.ui.components;

import com.credence.ui.Theme;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Read-only styled table. Rows are plain Object[][] arrays (no collections).
public class DataTable extends JPanel {
    private final String[] columns;
    private Object[][] rows = new Object[0][];
    private final boolean[] right;
    private final CardLayout cards = new CardLayout();
    private final JTable table;
    private final AbstractTableModel model = new AbstractTableModel() {
        @Override public int getRowCount() { return rows.length; }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int c) { return columns[c]; }
        @Override public Object getValueAt(int r, int c) { return rows[r][c]; }
    };

    public DataTable(String emptyMessage, String... columns) {
        this.columns = columns;
        this.right = new boolean[columns.length];
        setOpaque(false);
        setLayout(cards);

        table = new JTable(model);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.BEIGE);
        table.setSelectionForeground(Theme.CHARCOAL);
        table.setBackground(Theme.WHITE);
        table.setFont(Theme.sans(Font.PLAIN, 13.5f));
        table.setForeground(Theme.CHARCOAL);
        table.setDefaultRenderer(Object.class, new CellRenderer());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(100, 38));
        header.setDefaultRenderer(new HeaderRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(header);
        scroll.setBorder(new MatteBorder(1, 0, 0, 0, Theme.LIGHT_GRAY));
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.setOpaque(false);

        JLabel empty = new JLabel(emptyMessage, SwingConstants.CENTER);
        empty.setFont(Theme.sans(Font.ITALIC, 14f));
        empty.setForeground(Theme.TEXT_MUTED);
        JPanel emptyPanel = new JPanel(new java.awt.BorderLayout());
        emptyPanel.setOpaque(false);
        emptyPanel.add(empty);

        add(scroll, "table");
        add(emptyPanel, "empty");
        cards.show(this, "empty");
    }

    public DataTable alignRight(int... cols) {
        for (int c : cols) right[c] = true;
        return this;
    }

    public void setRows(Object[][] newRows) {
        this.rows = newRows;
        model.fireTableDataChanged();
        cards.show(this, newRows.length == 0 ? "empty" : "table");
    }

    public int rowCount() { return rows.length; }

    public Object cell(int row, int col) { return rows[row][col]; }

    private class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setBorder(new javax.swing.border.CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Theme.LIGHT_GRAY), new EmptyBorder(0, 14, 0, 14)));
            setHorizontalAlignment(right[c] ? SwingConstants.RIGHT : SwingConstants.LEFT);
            String s = String.valueOf(v);
            Color fg = Theme.CHARCOAL;
            int style = Font.PLAIN;
            if (s.equals("Reversed")) { fg = Theme.DANGER; style = Font.BOLD; }
            else if (s.equals("Completed")) { fg = Theme.SUCCESS; style = Font.BOLD; }
            setForeground(fg);
            setFont(Theme.sans(style, 13.5f));
            setBackground(sel ? Theme.BEIGE : Theme.WHITE);
            return this;
        }
    }

    private class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setText(String.valueOf(v).toUpperCase());
            setFont(Theme.tracked(Theme.sans(Font.BOLD, 11f), 0.08f));
            setForeground(Theme.TEXT_MUTED);
            setBackground(Theme.BEIGE);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(right[c] ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }
}
