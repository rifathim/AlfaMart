package org.sysnova.hr.callout;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;

public class CalloutHandover implements IColumnCallout {

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {
		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();
		//
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name)
				&& ((columnName.equalsIgnoreCase(MHRHandover.COLUMNNAME_C_BPartner_ID)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return updateEmployeeInfo(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name)
				&& ((columnName.equalsIgnoreCase(MHRHandover.COLUMNNAME_Handover_To_ID)))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return updateHandoverInfo(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}

	private String updateHandoverInfo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int C_BPartner_ID = (int) value;
		String sql = "SELECT HR_Employee_ID FROM HR_Employee WHERE C_BPartner_ID = " + C_BPartner_ID
				+ " AND IsActive='Y' ";
		int HR_Employee_ID = DB.getSQLValue(null, sql);

		// get Employee Info
		if (HR_Employee_ID > 0) {
			MHREmployee emp = new MHREmployee(ctx, HR_Employee_ID, null);
			mTab.setValue(MHRHandover.COLUMNNAME_HR_DepartmentSub_ID, emp.getHR_Department_ID());
		}
		return null;
	}

	//
	private String updateEmployeeInfo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int C_BPartner_ID = (int) value;
		String sql = "SELECT HR_Employee_ID FROM HR_Employee WHERE C_BPartner_ID = " + C_BPartner_ID + " ";
		int HR_Employee_ID = DB.getSQLValue(null, sql);

		// check in handover table
		String sql1 = "SELECT 1 FROM T_HR_Handover WHERE C_BPartner_ID = " + C_BPartner_ID + " AND IsActive='Y' ";
		int rec_ID = DB.getSQLValue(null, sql1);
		if (rec_ID > 0) {
			mTab.setValue(MHRHandover.COLUMNNAME_C_BPartner_ID, null);
			return "This Employee already exists in Handover List";
		}

		// get Employee Info
		if (HR_Employee_ID > 0) {
			MHREmployee emp = new MHREmployee(ctx, HR_Employee_ID, null);
			mTab.setValue(MHRHandover.COLUMNNAME_HR_Job_ID, emp.getHR_Job_ID());
			mTab.setValue(MHRHandover.COLUMNNAME_HR_Department_ID, emp.getHR_Department_ID());
			mTab.setValue(MHRHandover.COLUMNNAME_EmployeeID, emp.getValue());
			mTab.setValue(MHRHandover.COLUMNNAME_User2_ID, emp.getUser2_ID());
		}
		return null;
	}

}
