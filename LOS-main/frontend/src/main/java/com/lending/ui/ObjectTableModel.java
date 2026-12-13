package com.lending.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Simple table model backed by already-formatted display strings. */
public class ObjectTableModel extends AbstractTableModel {

    private final List<String> columns;
    private List<List<String>> rows = new ArrayList<>();

    public ObjectTableModel(List<String> columns) {
        this.columns = new ArrayList<>(columns);
    }

    public void setColumns(List<String> newColumns) {
        columns.clear();
        columns.addAll(newColumns);
        fireTableStructureChanged();
    }

    public void setRows(List<List<String>> newRows) {
        rows = new ArrayList<>();
        for (List<String> row : newRows) {
            rows.add(new ArrayList<>(row));
        }
        fireTableDataChanged();
    }

    public void clear() {
        setRows(List.of());
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return rows.get(rowIndex).get(columnIndex);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
