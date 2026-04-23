package org.sysnova.hr.factories;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.eevolution.model.X_HR_Employee;
import org.sysnova.hr.callout.CallOutRecruitment;
import org.sysnova.hr.callout.CalloutAttendence;
import org.sysnova.hr.callout.CalloutEmployee;
import org.sysnova.hr.callout.CalloutHandover;
import org.sysnova.hr.callout.CalloutLoanApplication;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;
import org.sysnova.hr.model.MHRLoanApplication;
import org.sysnova.hr.model.MHRRecruitment;
import org.sysnova.hr.model.X_HR_Experience;
import org.sysnova.hr.model.X_HR_History;
import org.sysnova.hr.model.X_T_HR_Family;
import org.sysnova.hr.model.X_T_HR_Shift;
import org.sysnova.hr.model.X_T_HR_HolidayLine;

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();
		//Employee
		if (tableName.equalsIgnoreCase(MHREmployee.Table_Name)
				&& ((columnName.equalsIgnoreCase(MHREmployee.COLUMNNAME_StartDate))
						|| (columnName.equalsIgnoreCase(MHREmployee.COLUMNNAME_MonthDay)))) {
			list.add(new CalloutEmployee());
		}
		if (tableName.equalsIgnoreCase(X_T_HR_Family.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_T_HR_Family.COLUMNNAME_DOB)) )) {
			list.add(new CalloutEmployee());
		}
		if (tableName.equalsIgnoreCase(X_HR_Experience.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_HR_Experience.COLUMNNAME_StartDate))
						|| (columnName.equalsIgnoreCase(X_HR_Experience.COLUMNNAME_EndDate)))) {
			list.add(new CalloutEmployee());
		}
		//Recruitment
		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name)
				&& (columnName.equalsIgnoreCase(MHRRecruitment.COLUMNNAME_HR_Employee_ID))) {
			list.add(new CallOutRecruitment());
		}
		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name)
				&& (columnName.equalsIgnoreCase(MHRRecruitment.COLUMNNAME_ReplaceEmployee))) {
			list.add(new CallOutRecruitment());
		}
		//Attendence
		if (tableName.equalsIgnoreCase(X_T_HR_Shift.Table_Name)
				&& ( columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_StartTime)
						|| columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_EndTime)
						|| columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_WaitTime)
						|| columnName.equalsIgnoreCase(X_T_HR_Shift.COLUMNNAME_EndWaitTime)
					)
				) {
			list.add(new CalloutAttendence());
		}
		//
		if (tableName.equalsIgnoreCase(X_T_HR_HolidayLine.Table_Name)
				&& ((columnName.equalsIgnoreCase(X_T_HR_HolidayLine.COLUMNNAME_DateFrom))
						|| (columnName.equalsIgnoreCase(X_T_HR_HolidayLine.COLUMNNAME_DateTo)))) {
			list.add(new CalloutAttendence());
		}
		//
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name)
				&& ((columnName.equalsIgnoreCase(MHRHandover.COLUMNNAME_C_BPartner_ID)   ))  
						|| (columnName.equalsIgnoreCase(MHRHandover.COLUMNNAME_Handover_To_ID))) {
			list.add(new CalloutHandover());
		}
		//
		if (tableName.equalsIgnoreCase(MHRLoanApplication.Table_Name)) {
			list.add(new CalloutLoanApplication());
		}
		if (tableName.equalsIgnoreCase(X_HR_History.Table_Name)
				&& (columnName.equalsIgnoreCase(X_HR_History.COLUMNNAME_HR_Employee_ID))) {
			list.add(new CalloutEmployee());
		}

		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}
