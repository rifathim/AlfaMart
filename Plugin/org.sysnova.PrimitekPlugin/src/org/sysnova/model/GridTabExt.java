package org.sysnova.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridTabVO;
import org.compiere.model.GridTable;

/**Create by Shanzida 2025-11-30**/
public class GridTabExt extends GridTab {

    private List<GridField> m_fields;
    private Map<String, Object> m_data;

    public GridTabExt(GridTabVO vo) {
        super(vo, null); // pass null IStatusBar
        m_fields = new ArrayList<>();
        m_data = new HashMap<>();
        // Initialize m_mTable using the correct constructor
        try {
            java.lang.reflect.Field mTableField = GridTab.class.getDeclaredField("m_mTable");
            mTableField.setAccessible(true);

            GridTable table = new GridTable(
                vo.ctx,           // Properties context
                vo.AD_Table_ID,   // Table ID
                vo.TableName,     // Table Name
                vo.WindowNo,      // Window No
                vo.AD_Tab_ID,     // Tab No
                false             // withAccessControl
            );

            mTableField.set(this, table);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize m_mTable", e);
        }
   
    }

    public void addField(GridField field) {
        if (field == null) return;
        field.setGridTab(this);
        m_fields.add(field);
    }

    @Override
    public GridField getField(String columnName) {
        for (GridField f : m_fields) {
            if (f.getColumnName().equals(columnName)) return f;
        }
        return null;
    }

    @Override
    public GridField[] getFields() {
        return m_fields.toArray(new GridField[0]);
    }

    @Override
    public String setValue(String columnName, Object value) {
        GridField field = getField(columnName);
        if (field != null) {
            setValue(field, value);
        } else {
            if (value != null) m_data.put(columnName, value);
            else m_data.remove(columnName);
        }
        return "";
    }

    @Override
    public String setValue(GridField field, Object value) {
        if (field == null) return null;

        Object oldValue = m_data.get(field.getColumnName());
        if ((oldValue == null && value == null) || (oldValue != null && oldValue.equals(value))) {
            return null; // no change
        }

        m_data.put(field.getColumnName(), value);
        return "";
    }

    @Override
    public Object getValue(String columnName) {
        return m_data.get(columnName);
    }

    @Override
    public int getWindowNo() {
        return 0;
    }

    @Override
    public int getAD_Table_ID() {
        return 0;
    }

    public void query(int AD_Column_ID) {
        // backend mock: do nothing
    }
}
