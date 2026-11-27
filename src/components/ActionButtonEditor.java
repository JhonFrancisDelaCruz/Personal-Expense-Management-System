package components;

import java.awt.Component;
import java.awt.FlowLayout;
import java.util.function.IntConsumer;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

/**
 * Edit / Delete buttons inside a table cell. The callbacks receive the
 * <em>model</em> row index of the clicked row.
 */
public class ActionButtonEditor extends AbstractCellEditor implements TableCellEditor {

    private final JPanel panel;
    private final JTable table;

    public ActionButtonEditor(JTable table, IntConsumer onEdit, IntConsumer onDelete) {
        this.table = table;
        panel = buildPanel();
        JButton editButton = (JButton) panel.getComponent(0);
        JButton deleteButton = (JButton) panel.getComponent(1);

        editButton.addActionListener(e -> {
            int row = modelRow();
            fireEditingStopped();
            if (row != -1) {
                onEdit.accept(row);
            }
        });
        deleteButton.addActionListener(e -> {
            int row = modelRow();
            fireEditingStopped();
            if (row != -1) {
                onDelete.accept(row);
            }
        });
    }

    /** Installs renderer + editor on the given column. */
    public static void install(JTable table, int column, IntConsumer onEdit, IntConsumer onDelete) {
        table.getColumnModel().getColumn(column).setCellRenderer(new Renderer());
        table.getColumnModel().getColumn(column).setCellEditor(new ActionButtonEditor(table, onEdit, onDelete));
    }

    private int modelRow() {
        int viewRow = table.getEditingRow();
        return viewRow == -1 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    private static JPanel buildPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 3));
        p.add(new JButton("Edit"));
        p.add(new JButton("Delete"));
        return p;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected,
                                                 int row, int column) {
        panel.setBackground(table.getSelectionBackground());
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return null;
    }

    /** Paints the same buttons when the cell is not being edited. */
    private static class Renderer implements TableCellRenderer {

        private final JPanel panel = buildPanel();

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return panel;
        }
    }
}
