package org.sysnova.hr.factories;

import java.sql.ResultSet;

import org.adempiere.base.IModelFactory;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.hr.model.MHRAttendance;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;
import org.sysnova.hr.model.MHRHistory;
import org.sysnova.hr.model.MHRLoanApplication;
import org.sysnova.hr.model.MHRPayrollConcept;
import org.sysnova.hr.model.MHRRecruitment;
import org.sysnova.hr.model.MLeaveApplication;

public class MyModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {
		if (tableName.equalsIgnoreCase(MHREmployee.Table_Name))
			return MHREmployee.class;
		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name))
			return MHRRecruitment.class;
		if (tableName.equalsIgnoreCase(MLeaveApplication.Table_Name))
			return MLeaveApplication.class;
		if (tableName.equalsIgnoreCase(MHRPayrollConcept.Table_Name))
			return MHRPayrollConcept.class;	
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name))
			return MHRHandover.class;
		if (tableName.equalsIgnoreCase(MHRLoanApplication.Table_Name))
			return MHRLoanApplication.class;
		if (tableName.equalsIgnoreCase(MHRAttendance.Table_Name))
			return MHRAttendance.class;
		if (tableName.equalsIgnoreCase(MHRHistory.Table_Name))
			return MHRHistory.class;
		return null;

	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if (tableName.equalsIgnoreCase(MHREmployee.Table_Name))
			return new MHREmployee(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name))
			return new MHRRecruitment(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MLeaveApplication.Table_Name))
			return new MLeaveApplication(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRPayrollConcept.Table_Name))
			return new MHRPayrollConcept(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name))
			return new MHRHandover(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRLoanApplication.Table_Name))
			return new MHRLoanApplication(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRAttendance.Table_Name))
			return new MHRAttendance(Env.getCtx(), Record_ID, trxName);
		if (tableName.equalsIgnoreCase(MHRHistory.Table_Name))
			return new MHRHistory(Env.getCtx(), Record_ID, trxName);
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if (tableName.equalsIgnoreCase(MHREmployee.Table_Name))
			return new MHREmployee(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MHRRecruitment.Table_Name))
			return new MHRRecruitment(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MLeaveApplication.Table_Name))
			return new MLeaveApplication(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MHRPayrollConcept.Table_Name))
			return new MHRPayrollConcept(Env.getCtx(), rs, trxName);	
		if (tableName.equalsIgnoreCase(MHRHandover.Table_Name))
			return new MHRHandover(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MHRLoanApplication.Table_Name))
			return new MHRLoanApplication(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MHRAttendance.Table_Name))
			return new MHRAttendance(Env.getCtx(), rs, trxName);
		if (tableName.equalsIgnoreCase(MHRHistory.Table_Name))
			return new MHRHistory(Env.getCtx(), rs, trxName);
		return null;
	}
}
