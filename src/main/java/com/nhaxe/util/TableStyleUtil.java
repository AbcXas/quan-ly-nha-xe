package com.nhaxe.util;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

public final class TableStyleUtil {

    public static final Color GRID_COLOR = new Color(0xE2, 0xE8, 0xF0);
    public static final Color ALTERNATE_ROW_COLOR = new Color(0xF8, 0xFA, 0xFC);

    private static final Border CELL_PADDING = BorderFactory.createEmptyBorder(0, 8, 0, 8);

    private TableStyleUtil() {
    }

    public static void applyStyle(JTable table, int[] alignments, int[] preferredWidths) {
        if (table == null) {
            return;
        }

        UIManager.put("Table.alternateRowColor", ALTERNATE_ROW_COLOR);
        table.putClientProperty("FlatLaf.style", "showHorizontalLines: true; showVerticalLines: true");

        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(GRID_COLOR);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(new Font("Segoe UI", Font.BOLD, 13));
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        }

        AlignedCellRenderer leftRenderer = new AlignedCellRenderer(SwingConstants.LEFT);
        AlignedCellRenderer centerRenderer = new AlignedCellRenderer(SwingConstants.CENTER);
        AlignedCellRenderer rightRenderer = new AlignedCellRenderer(SwingConstants.RIGHT);

        TableColumnModel columnModel = table.getColumnModel();
        int columnCount = columnModel.getColumnCount();
        for (int i = 0; i < columnCount; i++) {
            TableColumn column = columnModel.getColumn(i);

            int align = (alignments != null && i < alignments.length)
                    ? alignments[i]
                    : SwingConstants.LEFT;
            if (align == SwingConstants.CENTER) {
                column.setCellRenderer(centerRenderer);
            } else if (align == SwingConstants.RIGHT) {
                column.setCellRenderer(rightRenderer);
            } else {
                column.setCellRenderer(leftRenderer);
            }

            if (preferredWidths != null && i < preferredWidths.length && preferredWidths[i] > 0) {
                column.setPreferredWidth(preferredWidths[i]);
            }
        }
    }

    private static final class AlignedCellRenderer extends DefaultTableCellRenderer {

        private final int alignment;

        private AlignedCellRenderer(int alignment) {
            this.alignment = alignment;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(alignment);
            setBorder(CELL_PADDING);
            return this;
        }
    }
}
