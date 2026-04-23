package org.sysnova.hr.callout;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MOrg;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.eevolution.model.X_HR_Department;
import org.eevolution.model.X_HR_Job;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRRecruitment;

public class CallOutRecruitment implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutEmployee.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name)) {

			if (columnName.equalsIgnoreCase(MHRRecruitment.COLUMNNAME_HR_Employee_ID)) {
				if (mField.getValue() != null) {
					if (value != null) {
						return employee(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
			//
			if (columnName.equalsIgnoreCase(MHRRecruitment.COLUMNNAME_ReplaceEmployee)) {
				if (mField.getValue() != null) {
					if (value != null) {
						return replace(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		return null;
	}

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer HR_Employee_ID = (Integer) value;

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			mTab.setValue("Designation", job.getName());
			mTab.setValue("Department", new String(dept.getName()));
			mTab.setValue("Organization", org.getName());
			mTab.setValue("EmployeeID", EmpObj.getValue());
		}
		return "";
	}

	public String replace(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";
		String sql = "";
		if (val != null && !val.isEmpty()) {
			sql = " Select HR_Employee_ID from HR_Employee where lower(value) ='" + val.toLowerCase() + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0) {
			mTab.setValue(MHRRecruitment.COLUMNNAME_ReplaceEmployee, null);
			return Msg.parseTranslation(ctx, "@Invalid@ @Employee@");
		}
				
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		
		//Ensure that a Replacement ID can never be selected twice.
		sql = " Select 1 from T_HR_Recruitment where lower(ReplacedEmployeeInfo) like '%" + EmpObj.getValue().toLowerCase() + "%' ";
		int exists_rec = DB.getSQLValue(null, sql);
		if(exists_rec > 0) {
			mTab.setValue(MHRRecruitment.COLUMNNAME_ReplaceEmployee, null);
			return Msg.parseTranslation(ctx, "@Invalid@ @Employee@ already exists in other request");
		}
		//end
		 
		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);

			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getValue() + "," + EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", "
					+ org.getName();

			String eRempInfo = "" + mTab.getValue("ReplacedEmployeeInfo");
			if (eRempInfo == null || eRempInfo.equals("null")) {
				eRempInfo = "";
			}
			if (eRempInfo.length() > 0) {
				eRempInfo = eRempInfo + " || " + Info;
			} else {
				eRempInfo = Info;
			}

			mTab.setValue("ReplacedEmployeeInfo", eRempInfo);

			mTab.setValue(MHRRecruitment.COLUMNNAME_ReplaceEmployee, null);
		}

		return "";
	}
}
