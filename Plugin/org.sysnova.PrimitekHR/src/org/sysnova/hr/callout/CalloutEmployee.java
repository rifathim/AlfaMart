/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.hr.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MProduct;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;
import org.sysnova.hr.model.X_HR_Employee;
import org.sysnova.hr.model.X_HR_Experience;
import org.sysnova.hr.model.X_HR_History;
import org.sysnova.hr.model.X_T_HR_Family;

/**
 * HR Employee
 *
 * @author Ayesha
 */
public class CalloutEmployee implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutEmployee.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();
		//
		if (tableName.equalsIgnoreCase(MHREmployee.Table_Name)
				&& ((columnName.equalsIgnoreCase(MHREmployee.COLUMNNAME_StartDate))
						|| columnName.equalsIgnoreCase(MHREmployee.COLUMNNAME_MonthDay))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return updateProbation(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase(X_HR_Experience.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_HR_Experience.COLUMNNAME_StartDate))
						|| columnName.equalsIgnoreCase(X_HR_Experience.COLUMNNAME_EndDate))) {
			if (mField.getValue() != null) {
				if (value != null) {
					return updateService(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase(X_T_HR_Family.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_T_HR_Family.COLUMNNAME_DOB)) )) {
			if (mField.getValue() != null) {
				if (value != null) {
					return calculateAge(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		
		if (tableName.equalsIgnoreCase(X_HR_History.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_HR_History.COLUMNNAME_HR_Employee_ID)) )) {
			if (mField.getValue() != null) {
				if (value != null) {
					return getEmployeeBasicInfo(ctx, WindowNo, mTab, mField, value);
				}
			}
		}
		return null;
	}

	private String calculateAge(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		Timestamp dob = (Timestamp) value;
		String sql = "SELECT EXTRACT(YEAR FROM AGE(now()::date, '" + dob + "'::date)) AS year_difference " + "";
		BigDecimal year = DB.getSQLValueBD(null, sql);
		if (year != null) {
			mTab.setValue("Age", year);
		}
		
		return null;
	}

	private String updateService(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp StartDate = (Timestamp) mTab.getValue("StartDate");
		Timestamp EndDate = (Timestamp) mTab.getValue("EndDate");
		if (StartDate != null && EndDate != null) {
			String sqlserviceLeng = "select (age( '" + EndDate + "', '" + StartDate + "'))" + "";
			String serviceLeng = DB.getSQLValueString(null, sqlserviceLeng);

			if (serviceLeng != null) {
				mTab.setValue("ServiceLength", serviceLeng);
			}
		}

		return null;
	}

	/**
	 * T_ProformaInvoiceLine - Default UOM/Description for Product.
	 * 
	 * @param ctx      context
	 * @param WindowNo window no
	 * @param mTab     tab model
	 * @param mField   field model
	 * @param value    new value
	 * @return error message or ""
	 */
	public String updateProbation(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Timestamp StartDate = (Timestamp) mTab.getValue("StartDate");
		BigDecimal day = (BigDecimal) mTab.getValue("MonthDay");

		if (StartDate != null && day != null) {
			Date StartDate_d = new Date(StartDate.getTime());
			int day_i = day.intValue();
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(StartDate_d);
			calendar.add(Calendar.DATE, day_i);
			Date confirmDate = calendar.getTime();
			Timestamp confirmDate_ts = new Timestamp(confirmDate.getTime());

			if (confirmDate_ts.before(StartDate)) {
				if (mField.getColumnName().equals(MHREmployee.COLUMNNAME_StartDate)) {
					mTab.setValue("StartDate", null);
				}
				if (mField.getColumnName().equals(MHREmployee.COLUMNNAME_MonthDay)) {
					mTab.setValue("MonthDay", null);
				}
				return "DateInconsistent";
			}

			mTab.setValue("ConfirmDate", confirmDate_ts);

		} else
			return "";

		return "";
	} // product
	
	//shyamal
	private String getEmployeeBasicInfo(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {


		int employee_id = (int) mTab.getValue("HR_Employee_ID");
		X_HR_Employee emp = new X_HR_Employee(Env.getCtx(), employee_id, null);
		
		String grossSql="select coalesce(amount,0) as amt from hr_attribute where HR_Employee_ID="+employee_id+" and (hr_concept_id=(select hr_concept_id from hr_concept where type='B'))";
		BigDecimal salary=(BigDecimal)DB.getSQLValueBD(null, grossSql);
		if(salary==null) 
		{
			salary=Env.ZERO;
			mTab.setValue("HR_Employee_ID", null);
			return "This Employee's gross salary not defined";
		}
		mTab.setValue("Value", emp.getValue());
		mTab.setValue("HR_PayrollFrom_ID", emp.getHR_Payroll_ID());
		mTab.setValue("HR_Payroll_ID", emp.getHR_Payroll_ID());
		mTab.setValue("HR_DepartmentFrom_ID", emp.getHR_Department_ID());
		mTab.setValue("HR_Department_ID", emp.getHR_Department_ID());
		mTab.setValue("HR_JobFrom_ID", emp.getHR_Job_ID());
		mTab.setValue("HR_Job_ID", emp.getHR_Job_ID());
		mTab.setValue("Status", emp.getStatus());
		mTab.setValue("PresentSalary", salary);

		return null;
	}

} // CalloutInOut
