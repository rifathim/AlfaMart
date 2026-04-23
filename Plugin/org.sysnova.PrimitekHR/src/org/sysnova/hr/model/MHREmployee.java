package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.List;
import java.util.Properties;
import java.util.ArrayList;

import org.compiere.model.MBPartner;
import org.compiere.model.MTable;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.hr.model.X_HR_Employee;
import org.sysnova.hr.process.KFG_IncrementCalculation_Testing;
import org.compiere.model.Query;

public class MHREmployee extends X_HR_Employee {

	public MHREmployee(Properties ctx, int HR_Employee_ID, String trxName) {
		super(ctx, HR_Employee_ID, trxName);
	}

	public MHREmployee(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}
	//

	protected boolean beforeSave(boolean newRecord) {
		Timestamp StartDate = getStartDate();
		Timestamp ConfirmDate = getConfirmDate();

		if (StartDate != null && ConfirmDate != null && ConfirmDate.before(StartDate)) {
			log.saveError("DateInconsistent", "Probation & Confirmation Date Inconsistent");
			return false;
		}
		return true;
	} // beforeSave

	/*
	 * This will be called if save() is used. But I use saveEx() method which does
	 * not call the before save and after save
	 */
	protected boolean afterSave(boolean newRecord, boolean success) {
		MBPartner bp = new MBPartner(Env.getCtx(), getC_BPartner_ID(), get_TrxName());
		MHREmployee e = new MHREmployee(Env.getCtx(), getHR_Employee_ID(), get_TrxName());
		e.setName(bp.getName());
		e.setValue(bp.getValue());
		e.save();
		return true;
	} // afterSave

	// column
	public static final String COLUMNNAME_Value = "Value";

	public void setValue(String Value) {
		set_Value(COLUMNNAME_Value, Value);
	}

	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}
	//

	public static final String COLUMNNAME_MonthDay = "MonthDay";

	public void setMonthDay(BigDecimal MonthDay) {
		set_Value(COLUMNNAME_MonthDay, MonthDay);
	}

	public BigDecimal getMonthDay() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_MonthDay);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	//
	public static final String COLUMNNAME_ConfirmDate = "ConfirmDate";

	public void setConfirmDate(Timestamp ConfirmDate) {
		set_Value(COLUMNNAME_ConfirmDate, ConfirmDate);
	}

	public Timestamp getConfirmDate() {
		return (Timestamp) get_Value(COLUMNNAME_ConfirmDate);
	}

	//
	public static final String COLUMNNAME_EMailUser = "EMailUser";

	public void setEMailUser(String EMailUser) {
		set_Value(COLUMNNAME_EMailUser, EMailUser);
	}

	public String getEMailUser() {
		return (String) get_Value(COLUMNNAME_EMailUser);
	}

	//
	public static final String COLUMNNAME_Phone2 = "Phone2";

	public void setPhone2(String Phone2) {
		set_Value(COLUMNNAME_Phone2, Phone2);
	}

	public String getPhone2() {
		return (String) get_Value(COLUMNNAME_Phone2);
	}

	//
	public static final String COLUMNNAME_Help = "Help";

	public void setHelp(String Help) {
		set_Value(COLUMNNAME_Help, Help);
	}

	public String getHelp() {
		return (String) get_Value(COLUMNNAME_Help);
	}

	//
	public static final String COLUMNNAME_T_HR_Shift_ID = "T_HR_Shift_ID";

	public void setT_HR_Shift_ID(int T_HR_Shift_ID) {
		if (T_HR_Shift_ID < 1)
			set_Value(COLUMNNAME_T_HR_Shift_ID, null);
		else
			set_Value(COLUMNNAME_T_HR_Shift_ID, Integer.valueOf(T_HR_Shift_ID));
	}

	/**
	 * Get HR Shift.
	 * 
	 * @return HR Shift
	 */
	public int getT_HR_Shift_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_HR_Shift_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	//

	public static MBPartner[] getEmployees(KFG_IncrementCalculation_Testing incrementCalculation_Testing) {
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer();
		whereClause.append(" EXISTS (SELECT 1 FROM HR_Employee e WHERE e.C_BPartner_ID = C_BPartner.C_BPartner_ID ");
		whereClause.append(" AND e.IsActive='Y' ");

		if (incrementCalculation_Testing.getHR_Payroll_ID() != 0
				&& incrementCalculation_Testing.getHR_Period_ID() != 0) {
			whereClause.append(" AND (e.HR_Payroll_ID=?) ");
			params.add(incrementCalculation_Testing.getHR_Payroll_ID());
		}

		if (incrementCalculation_Testing.getHR_Period_ID() != 0) {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(new X_HR_Period(incrementCalculation_Testing.getCtx(),
					incrementCalculation_Testing.getHR_Period_ID(), null).getEndDate());
		} else {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(incrementCalculation_Testing.getDateAcct());
		}

		if (incrementCalculation_Testing.getHR_Department_ID() != 0) {
			whereClause.append(" AND e.HR_Department_ID =? ");
			params.add(incrementCalculation_Testing.getHR_Department_ID());
		}

		whereClause.append(" ) ");

		if (incrementCalculation_Testing.getC_BPartner_ID() != 0) {
			whereClause.append(" AND C_BPartner_ID =? ");
			params.add(incrementCalculation_Testing.getC_BPartner_ID());
		}

		String trxName = incrementCalculation_Testing.get_TrxName();
		MTable table = new MTable(incrementCalculation_Testing.getCtx(), MBPartner.Table_ID, trxName);
		String where = whereClause.toString();
		List<MBPartner> list = new Query(table, where, trxName).setParameters(params).list();

		return list.toArray(new MBPartner[list.size()]);
	}

	public static MBPartner[] getEmployees(MHRProcess p) {
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer();
		whereClause.append(" EXISTS (SELECT 1 FROM HR_Employee e WHERE e.C_BPartner_ID = C_BPartner.C_BPartner_ID");
		whereClause.append(" AND e.IsActive='Y' ");
		if (p.getHR_Payroll_ID() != 0 && p.getHR_Period_ID() != 0) {
			whereClause.append(" AND (e.HR_Payroll_ID=?) ");
			params.add(p.getHR_Payroll_ID());
		}
		if (p.getHR_Period_ID() != 0) {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(new X_HR_Period(p.getCtx(), p.getHR_Period_ID(), p.get_TrxName()).getEndDate());
		} else {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(p.getDateAcct());
		}

		if (p.getHR_Department_ID() != 0) {
			whereClause.append(" AND e.HR_Department_ID =? ");
			params.add(p.getHR_Department_ID());
		}
		whereClause.append(" ) ");

		if (p.getC_BPartner_ID() != 0) {
			whereClause.append(" AND C_BPartner_ID =? ");
			params.add(p.getC_BPartner_ID());
		}
		MTable table = new MTable(p.getCtx(), MBPartner.Table_ID, p.get_TrxName());
		String where = whereClause.toString();
		List<MBPartner> list = new Query(table, where, p.get_TrxName()).setParameters(params).list();

		return list.toArray(new MBPartner[list.size()]);

	} // getEmployees

	public static MHREmployee getActiveEmployee(Properties ctx, int C_BPartner_ID, String trxName) {
		MTable table = new MTable(ctx, Table_ID, trxName);
		String whereClause = " IsActive='Y' AND C_BPartner_ID =" + C_BPartner_ID;
		List<MHREmployee> list = new Query(table, whereClause, trxName).list();
		return list.get(0);

	}

	//
	public static final String COLUMNNAME_HR_DepartmentSub_ID = "HR_DepartmentSub_ID";
	public void setHR_DepartmentSub_ID(int HR_DepartmentSub_ID) {
		if (HR_DepartmentSub_ID < 1)
			set_Value(COLUMNNAME_HR_DepartmentSub_ID, null);
		else
			set_Value(COLUMNNAME_HR_DepartmentSub_ID, Integer.valueOf(HR_DepartmentSub_ID));
	}
	public int getHR_DepartmentSub_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_DepartmentSub_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	//
	public static final String COLUMNNAME_FatherName = "FatherName";
	public void setFatherName (String FatherName)
	{
		set_Value (COLUMNNAME_FatherName, FatherName);
	}
	public String getFatherName()
	{
		return (String)get_Value(COLUMNNAME_FatherName);
	}
	
	public static final String COLUMNNAME_MotherName = "MotherName";
	public void setMotherName (String MotherName)
	{
		set_Value (COLUMNNAME_MotherName, MotherName);
	}
	public String getMotherName()
	{
		return (String)get_Value(COLUMNNAME_MotherName);
	}
	
	public static final String COLUMNNAME_MaritalStatus = "MaritalStatus";
	public void setMaritalStatus (String MaritalStatus)
	{

		set_Value (COLUMNNAME_MaritalStatus, MaritalStatus);
	}
	public String getMaritalStatus()
	{
		return (String)get_Value(COLUMNNAME_MaritalStatus);
	}
	
	public static final String COLUMNNAME_T_Nationality_ID = "T_Nationality_ID";
	public void setT_Nationality_ID (int T_Nationality_ID)
	{
		if (T_Nationality_ID < 1)
			set_Value (COLUMNNAME_T_Nationality_ID, null);
		else
			set_Value (COLUMNNAME_T_Nationality_ID, Integer.valueOf(T_Nationality_ID));
	}

	/** Get Nationality.
		@return Nationality	  */
	public int getT_Nationality_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Nationality_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_NID = "NID";
	public void setNID (String NID)
	{
		set_Value (COLUMNNAME_NID, NID);
	}
	public String getNID()
	{
		return (String)get_Value(COLUMNNAME_NID);
	}

	public static final String COLUMNNAME_Birthday = "Birthday";
	public void setBirthday (Timestamp Birthday)
	{
		set_Value (COLUMNNAME_Birthday, Birthday);
	}
	public Timestamp getBirthday()
	{
		return (Timestamp)get_Value(COLUMNNAME_Birthday);
	}
	
	public static final String COLUMNNAME_Gender = "Gender";
	public void setGender (String Gender)
	{

		set_Value (COLUMNNAME_Gender, Gender);
	}
	public String getGender()
	{
		return (String)get_Value(COLUMNNAME_Gender);
	}
	
	public static final String COLUMNNAME_Religion = "Religion";
	public void setReligion (String Religion)
	{
		set_Value (COLUMNNAME_Religion, Religion);
	}
	public String getReligion()
	{
		return (String)get_Value(COLUMNNAME_Religion);
	}
	
	public static final String COLUMNNAME_BloodGroup = "BloodGroup";
	public void setBloodGroup (String BloodGroup)
	{

		set_Value (COLUMNNAME_BloodGroup, BloodGroup);
	}
	public String getBloodGroup()
	{
		return (String)get_Value(COLUMNNAME_BloodGroup);
	}
	
	public static final String COLUMNNAME_tin = "tin";
	public void settin (String tin)
	{
		set_Value (COLUMNNAME_tin, tin);
	}
	public String gettin()
	{
		return (String)get_Value(COLUMNNAME_tin);
	}
	
	public static final String COLUMNNAME_T_JobGrade_ID = "T_JobGrade_ID";
	public void setT_JobGrade_ID (int T_JobGrade_ID)
	{
		if (T_JobGrade_ID < 1)
			set_Value (COLUMNNAME_T_JobGrade_ID, null);
		else
			set_Value (COLUMNNAME_T_JobGrade_ID, Integer.valueOf(T_JobGrade_ID));
	}
	public int getT_JobGrade_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_JobGrade_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public static final String COLUMNNAME_EMail = "EMail";
	public void setEMail (String EMail)
	{
		set_Value (COLUMNNAME_EMail, EMail);
	}	
	public String getEMail()
	{
		return (String)get_Value(COLUMNNAME_EMail);
	}
	 
	public static final String COLUMNNAME_Phone = "Phone";
	public void setPhone (String Phone)
	{
		set_Value (COLUMNNAME_Phone, Phone);
	}
	public String getPhone()
	{
		return (String)get_Value(COLUMNNAME_Phone);
	}
	
	public static final String COLUMNNAME_ContactName = "ContactName";
	public void setContactName (String ContactName)
	{
		set_Value (COLUMNNAME_ContactName, ContactName);
	}
	public String getContactName()
	{
		return (String)get_Value(COLUMNNAME_ContactName);
	}

	public static final String COLUMNNAME_ContactNo = "ContactNo";
	public void setContactNo (String ContactNo)
	{
		set_Value (COLUMNNAME_ContactNo, ContactNo);
	}
	public String getContactNo()
	{
		return (String)get_Value(COLUMNNAME_ContactNo);
	}

	public static final String COLUMNNAME_ContactRelation = "ContactRelation";
	public void setContactRelation (String ContactRelation)
	{
		set_Value (COLUMNNAME_ContactRelation, ContactRelation);
	}
	public String getContactRelation()
	{
		return (String)get_Value(COLUMNNAME_ContactRelation);
	}

	
	//

}
