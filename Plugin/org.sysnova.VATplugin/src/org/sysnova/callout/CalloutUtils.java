package org.sysnova.callout;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridTabVO;
import org.compiere.util.Env;
import org.sysnova.model.GridTabExt;

/**
 * Utility to create dummy GridTabs for iDempiere 12.
 */
/**Create by Shanzida 2025-10-30**/
public class CalloutUtils {

    /**
     * Creates a dummy GridTab with the requested columns and optional initial values
     */
    public static GridTabExt createDummyTab(Properties ctx, Map<String, Object> initialValues, String... columnNames) {
        GridTabVO vo = new GridTabVO(ctx, 0);
        vo.ctx = ctx;
        vo.AD_Window_ID = 1000002;
        vo.AD_Tab_ID = 1000003;
        vo.WindowNo = 0;
        vo.TableName = "C_InvoiceLine";
        vo.Name = "Invoice Line";
        vo.IsReadOnly = false;
        vo.IsSingleRow = false;

        GridTabExt tab = new GridTabExt(vo);

        if (columnNames != null) {
            for (String col : columnNames) {
                if (!columnExists(tab, col)) {
                    GridFieldVO fvo = GridFieldVO.createParameter(
                            ctx,
                            vo.AD_Window_ID,
                            vo.AD_Tab_ID,
                            0, 0,
                            col,
                            col,
                            0, 0,
                            false, false, null
                    );
                    GridField field = new GridField(fvo);
                    tab.addField(field);
                }
            }
        }

        // Add default fields if they were not already added
        addFieldIfMissing(tab, ctx, vo, "QtyEntered");
        addFieldIfMissing(tab, ctx, vo, "PriceEntered");

        // Set initial values
        if (initialValues != null) {
            for (Map.Entry<String, Object> entry : initialValues.entrySet()) {
                tab.setValue(entry.getKey(), entry.getValue());
            }
        }

        return tab;
    }

    /**
     * Helper to check if column exists in GridTab
     */
    private static boolean columnExists(GridTab tab, String columnName) {
        return tab.getField(columnName) != null;
    }

    /**
     * Helper to add a field if it does not exist
     */
    private static void addFieldIfMissing(GridTabExt tab, Properties ctx, GridTabVO vo, String columnName) {
        if (!columnExists(tab, columnName)) {
            GridFieldVO fvo = GridFieldVO.createParameter(
                    ctx,
                    vo.AD_Window_ID,
                    vo.AD_Tab_ID,
                    0, 0,
                    columnName,
                    columnName,
                    0, 0,
                    false, false, null
            );
            tab.addField(new GridField(fvo));
        }
    }

    /**
     * Convenience method to set value by column name
     */
    public static void setValue(GridTab tab, String columnName, Object value) {
        if (tab != null) {
            ((GridTabExt) tab).setValue(columnName, value);
        }
    }

    /**
     * Print all values for debug
     */
    public static void debugTab(GridTab tab) {
        System.out.println("==== Dummy GridTab Debug ====");
        for (GridField f : tab.getFields()) {
            Object val = tab.getValue(f);
            System.out.println(f.getColumnName() + " = " + (val != null ? val : "null"));
        }
    }
}
