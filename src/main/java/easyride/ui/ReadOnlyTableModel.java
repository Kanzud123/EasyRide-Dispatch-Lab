package easyride.ui;

import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
public final class ReadOnlyTableModel extends DefaultTableModel {
    public ReadOnlyTableModel(String... columns) { super(columns, 0); }
    @Override public boolean isCellEditable(int row, int column) { return false; }
    @Override public Class<?> getColumnClass(int column) {
        return IntStream.range(0, getRowCount()).mapToObj(row -> getValueAt(row, column)).filter(Objects::nonNull)
                .<Class<?>>map(Object::getClass).findFirst().orElse(Object.class);
    }
    public void replaceRows(List<Object[]> rows) {
        dataVector.clear(); rows.forEach(row -> dataVector.add(convertToVector(row))); fireTableDataChanged();
    }
}
