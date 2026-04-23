/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_HR_Recruitment
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Recruitment")
public class X_T_HR_Recruitment extends PO implements I_T_HR_Recruitment, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250717L;

    /** Standard Constructor */
    public X_T_HR_Recruitment (Properties ctx, int T_HR_Recruitment_ID, String trxName)
    {
      super (ctx, T_HR_Recruitment_ID, trxName);
      /** if (T_HR_Recruitment_ID == 0)
        {
			setBudgetedPosition (false);
// N
			setIsApproved (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Recruitment_ID (0);
			setprocessedon (Env.ZERO);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Recruitment (Properties ctx, int T_HR_Recruitment_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Recruitment_ID, trxName, virtualColumns);
      /** if (T_HR_Recruitment_ID == 0)
        {
			setBudgetedPosition (false);
// N
			setIsApproved (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Recruitment_ID (0);
			setprocessedon (Env.ZERO);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Recruitment (Properties ctx, String T_HR_Recruitment_UU, String trxName)
    {
      super (ctx, T_HR_Recruitment_UU, trxName);
      /** if (T_HR_Recruitment_UU == null)
        {
			setBudgetedPosition (false);
// N
			setIsApproved (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Recruitment_ID (0);
			setprocessedon (Env.ZERO);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Recruitment (Properties ctx, String T_HR_Recruitment_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Recruitment_UU, trxName, virtualColumns);
      /** if (T_HR_Recruitment_UU == null)
        {
			setBudgetedPosition (false);
// N
			setIsApproved (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Recruitment_ID (0);
			setprocessedon (Env.ZERO);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Recruitment (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_T_HR_Recruitment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Number of Approved Position.
		@param ApprovedPositionNo Number of Approved Position
	*/
	public void setApprovedPositionNo (int ApprovedPositionNo)
	{
		set_Value (COLUMNNAME_ApprovedPositionNo, Integer.valueOf(ApprovedPositionNo));
	}

	/** Get Number of Approved Position.
		@return Number of Approved Position	  */
	public int getApprovedPositionNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ApprovedPositionNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Budgeted Position.
		@param BudgetedPosition Budgeted Position
	*/
	public void setBudgetedPosition (boolean BudgetedPosition)
	{
		set_Value (COLUMNNAME_BudgetedPosition, Boolean.valueOf(BudgetedPosition));
	}

	/** Get Budgeted Position.
		@return Budgeted Position	  */
	public boolean isBudgetedPosition()
	{
		Object oo = get_Value(COLUMNNAME_BudgetedPosition);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
	{
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_ID)
			.getPO(getC_DocType_ID(), get_TrxName());
	}

	/** Set Document Type.
		@param C_DocType_ID Document type or rules
	*/
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0)
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Document Date.
		@param DateDoc Date of the Document
	*/
	public void setDateDoc (Timestamp DateDoc)
	{
		set_Value (COLUMNNAME_DateDoc, DateDoc);
	}

	/** Get Document Date.
		@return Date of the Document
	  */
	public Timestamp getDateDoc()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateDoc);
	}

	/** Set Department.
		@param Department Department
	*/
	public void setDepartment (String Department)
	{
		set_Value (COLUMNNAME_Department, Department);
	}

	/** Get Department.
		@return Department	  */
	public String getDepartment()
	{
		return (String)get_Value(COLUMNNAME_Department);
	}

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Designation.
		@param Designation Designation
	*/
	public void setDesignation (String Designation)
	{
		set_Value (COLUMNNAME_Designation, Designation);
	}

	/** Get Designation.
		@return Designation	  */
	public String getDesignation()
	{
		return (String)get_Value(COLUMNNAME_Designation);
	}

	/** Set Division.
		@param Division_ID Division
	*/
	public void setDivision_ID (int Division_ID)
	{
		if (Division_ID < 1)
			set_Value (COLUMNNAME_Division_ID, null);
		else
			set_Value (COLUMNNAME_Division_ID, Integer.valueOf(Division_ID));
	}

	/** Get Division.
		@return Division	  */
	public int getDivision_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Division_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** DocAction AD_Reference_ID=135 */
	public static final int DOCACTION_AD_Reference_ID=135;
	/** &lt;None&gt; = -- */
	public static final String DOCACTION_None = "--";
	/** Approve = AP */
	public static final String DOCACTION_Approve = "AP";
	/** Close = CL */
	public static final String DOCACTION_Close = "CL";
	/** Complete = CO */
	public static final String DOCACTION_Complete = "CO";
	/** Invalidate = IN */
	public static final String DOCACTION_Invalidate = "IN";
	/** Post = PO */
	public static final String DOCACTION_Post = "PO";
	/** Prepare = PR */
	public static final String DOCACTION_Prepare = "PR";
	/** Reverse - Accrual = RA */
	public static final String DOCACTION_Reverse_Accrual = "RA";
	/** Reverse - Correct = RC */
	public static final String DOCACTION_Reverse_Correct = "RC";
	/** Re-activate = RE */
	public static final String DOCACTION_Re_Activate = "RE";
	/** Reject = RJ */
	public static final String DOCACTION_Reject = "RJ";
	/** Void = VO */
	public static final String DOCACTION_Void = "VO";
	/** Wait Complete = WC */
	public static final String DOCACTION_WaitComplete = "WC";
	/** Unlock = XL */
	public static final String DOCACTION_Unlock = "XL";
	/** Set Document Action.
		@param DocAction The targeted status of the document
	*/
	public void setDocAction (String DocAction)
	{

		set_Value (COLUMNNAME_DocAction, DocAction);
	}

	/** Get Document Action.
		@return The targeted status of the document
	  */
	public String getDocAction()
	{
		return (String)get_Value(COLUMNNAME_DocAction);
	}

	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Set Document Status.
		@param DocStatus The current status of the document
	*/
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus()
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Document No.
		@param DocumentNo Document sequence number of the document
	*/
	public void setDocumentNo (String DocumentNo)
	{
		set_Value (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo()
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** No Education = 01 */
	public static final String EDUCATION_LEVEL_NoEducation = "01";
	/** Under S.S.C = 02 */
	public static final String EDUCATION_LEVEL_UnderSSC = "02";
	/** SSC or Equivalent = 03 */
	public static final String EDUCATION_LEVEL_SSCOrEquivalent = "03";
	/** HSC or Equivalent = 04 */
	public static final String EDUCATION_LEVEL_HSCOrEquivalent = "04";
	/** Graduate = 05 */
	public static final String EDUCATION_LEVEL_Graduate = "05";
	/** Postgraduate = 06 */
	public static final String EDUCATION_LEVEL_Postgraduate = "06";
	/** Professional Degree = 07 */
	public static final String EDUCATION_LEVEL_ProfessionalDegree = "07";
	/** Set Education_Level.
		@param Education_Level Education_Level
	*/
	public void setEducation_Level (String Education_Level)
	{

		set_Value (COLUMNNAME_Education_Level, Education_Level);
	}

	/** Get Education_Level.
		@return Education_Level	  */
	public String getEducation_Level()
	{
		return (String)get_Value(COLUMNNAME_Education_Level);
	}

	/** Management = Management */
	public static final String EMPLOYEECATEGORIES_Management = "Management";
	/** Non-Management = NonManagement */
	public static final String EMPLOYEECATEGORIES_Non_Management = "NonManagement";
	/** Set Employee Categories.
		@param EmployeeCategories Employee Categories
	*/
	public void setEmployeeCategories (String EmployeeCategories)
	{

		set_Value (COLUMNNAME_EmployeeCategories, EmployeeCategories);
	}

	/** Get Employee Categories.
		@return Employee Categories	  */
	public String getEmployeeCategories()
	{
		return (String)get_Value(COLUMNNAME_EmployeeCategories);
	}

	/** Set Employee ID.
		@param EmployeeID Employee ID
	*/
	public void setEmployeeID (String EmployeeID)
	{
		set_Value (COLUMNNAME_EmployeeID, EmployeeID);
	}

	/** Get Employee ID.
		@return Employee ID	  */
	public String getEmployeeID()
	{
		return (String)get_Value(COLUMNNAME_EmployeeID);
	}

	/** Set Existing Employee in The Same Position.
		@param ExistingEmployeeNo Existing Employee in The Same Position
	*/
	public void setExistingEmployeeNo (int ExistingEmployeeNo)
	{
		set_Value (COLUMNNAME_ExistingEmployeeNo, Integer.valueOf(ExistingEmployeeNo));
	}

	/** Get Existing Employee in The Same Position.
		@return Existing Employee in The Same Position	  */
	public int getExistingEmployeeNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ExistingEmployeeNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Preferred Experience Area.
		@param Experience Preferred Experience Area
	*/
	public void setExperience (String Experience)
	{
		set_Value (COLUMNNAME_Experience, Experience);
	}

	/** Get Preferred Experience Area.
		@return Preferred Experience Area	  */
	public String getExperience()
	{
		return (String)get_Value(COLUMNNAME_Experience);
	}

	public org.eevolution.model.I_HR_Department getHR_Department() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Department)MTable.get(getCtx(), org.eevolution.model.I_HR_Department.Table_ID)
			.getPO(getHR_Department_ID(), get_TrxName());
	}

	/** Set Payroll Department.
		@param HR_Department_ID Payroll Department
	*/
	public void setHR_Department_ID (int HR_Department_ID)
	{
		if (HR_Department_ID < 1)
			set_Value (COLUMNNAME_HR_Department_ID, null);
		else
			set_Value (COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/** Get Payroll Department.
		@return Payroll Department	  */
	public int getHR_Department_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Department getHR_Department_Parent() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Department)MTable.get(getCtx(), org.eevolution.model.I_HR_Department.Table_ID)
			.getPO(getHR_Department_Parent_ID(), get_TrxName());
	}

	/** Set Parent Department.
		@param HR_Department_Parent_ID Parent Department
	*/
	public void setHR_Department_Parent_ID (int HR_Department_Parent_ID)
	{
		if (HR_Department_Parent_ID < 1)
			set_Value (COLUMNNAME_HR_Department_Parent_ID, null);
		else
			set_Value (COLUMNNAME_HR_Department_Parent_ID, Integer.valueOf(HR_Department_Parent_ID));
	}

	/** Get Parent Department.
		@return Parent Department	  */
	public int getHR_Department_Parent_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_Parent_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Management = MT */
	public static final String HR_EMPLOYEE_GROUP_Management = "MT";
	/** Non-Management = NM */
	public static final String HR_EMPLOYEE_GROUP_Non_Management = "NM";
	/** Set Employee Categories.
		@param HR_Employee_Group Employee Categories
	*/
	public void setHR_Employee_Group (String HR_Employee_Group)
	{

		set_Value (COLUMNNAME_HR_Employee_Group, HR_Employee_Group);
	}

	/** Get Employee Categories.
		@return Employee Categories	  */
	public String getHR_Employee_Group()
	{
		return (String)get_Value(COLUMNNAME_HR_Employee_Group);
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Employee)MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
			.getPO(getHR_Employee_ID(), get_TrxName());
	}

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee
	*/
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1)
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Comment/Help.
		@param Help Comment or Hint
	*/
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp()
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set Approved.
		@param IsApproved Indicates if this document requires approval
	*/
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved()
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Factory = F */
	public static final String JOBLOCATION_Factory = "F";
	/** Head Office = H */
	public static final String JOBLOCATION_HeadOffice = "H";
	/** Sales = S */
	public static final String JOBLOCATION_Sales = "S";
	/** Set Job Location.
		@param JobLocation Job Location
	*/
	public void setJobLocation (String JobLocation)
	{

		set_Value (COLUMNNAME_JobLocation, JobLocation);
	}

	/** Get Job Location.
		@return Job Location	  */
	public String getJobLocation()
	{
		return (String)get_Value(COLUMNNAME_JobLocation);
	}

	/** Set MajorSubject.
		@param MajorSubject MajorSubject
	*/
	public void setMajorSubject (String MajorSubject)
	{
		set_Value (COLUMNNAME_MajorSubject, MajorSubject);
	}

	/** Get MajorSubject.
		@return MajorSubject	  */
	public String getMajorSubject()
	{
		return (String)get_Value(COLUMNNAME_MajorSubject);
	}

	/** Set Maximum Age.
		@param MaxAge Maximum Age
	*/
	public void setMaxAge (int MaxAge)
	{
		set_Value (COLUMNNAME_MaxAge, Integer.valueOf(MaxAge));
	}

	/** Get Maximum Age.
		@return Maximum Age	  */
	public int getMaxAge()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MaxAge);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Max Value.
		@param MaxValue Max Value
	*/
	public void setMaxValue (BigDecimal MaxValue)
	{
		set_Value (COLUMNNAME_MaxValue, MaxValue);
	}

	/** Get Max Value.
		@return Max Value	  */
	public BigDecimal getMaxValue()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaxValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Minimum Age.
		@param MinAge Minimum Age
	*/
	public void setMinAge (int MinAge)
	{
		set_Value (COLUMNNAME_MinAge, Integer.valueOf(MinAge));
	}

	/** Get Minimum Age.
		@return Minimum Age	  */
	public int getMinAge()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MinAge);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Min Value.
		@param MinValue Min Value
	*/
	public void setMinValue (BigDecimal MinValue)
	{
		set_Value (COLUMNNAME_MinValue, MinValue);
	}

	/** Get Min Value.
		@return Min Value	  */
	public BigDecimal getMinValue()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MinValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Office Location.
		@param OfficeLocation Office Location
	*/
	public void setOfficeLocation (String OfficeLocation)
	{
		set_Value (COLUMNNAME_OfficeLocation, OfficeLocation);
	}

	/** Get Office Location.
		@return Office Location	  */
	public String getOfficeLocation()
	{
		return (String)get_Value(COLUMNNAME_OfficeLocation);
	}

	/** Set Organization.
		@param Organization Organization
	*/
	public void setOrganization (String Organization)
	{
		set_Value (COLUMNNAME_Organization, Organization);
	}

	/** Get Organization.
		@return Organization	  */
	public String getOrganization()
	{
		return (String)get_Value(COLUMNNAME_Organization);
	}

	/** Set Others.
		@param Others Others
	*/
	public void setOthers (String Others)
	{
		set_Value (COLUMNNAME_Others, Others);
	}

	/** Get Others.
		@return Others	  */
	public String getOthers()
	{
		return (String)get_Value(COLUMNNAME_Others);
	}

	/** New &amp; Replacement = N */
	public static final String POSITIONREQUESTREASON_NewReplacement = "N";
	/** Replacement = R */
	public static final String POSITIONREQUESTREASON_Replacement = "R";
	/** New Vacancy = V */
	public static final String POSITIONREQUESTREASON_NewVacancy = "V";
	/** Set Position Request Reason.
		@param PositionRequestReason Position Request Reason
	*/
	public void setPositionRequestReason (String PositionRequestReason)
	{

		set_Value (COLUMNNAME_PositionRequestReason, PositionRequestReason);
	}

	/** Get Position Request Reason.
		@return Position Request Reason	  */
	public String getPositionRequestReason()
	{
		return (String)get_Value(COLUMNNAME_PositionRequestReason);
	}

	/** Set Number Of Present Requirement.
		@param PresentRequirementNo Number Of Present Requirement
	*/
	public void setPresentRequirementNo (int PresentRequirementNo)
	{
		set_Value (COLUMNNAME_PresentRequirementNo, Integer.valueOf(PresentRequirementNo));
	}

	/** Get Number Of Present Requirement.
		@return Number Of Present Requirement	  */
	public int getPresentRequirementNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PresentRequirementNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Processed.
		@param Processed The document has been processed
	*/
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed()
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now
	*/
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing()
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Professional Degree.
		@param ProfessionalDegree Professional Degree
	*/
	public void setProfessionalDegree (String ProfessionalDegree)
	{
		set_Value (COLUMNNAME_ProfessionalDegree, ProfessionalDegree);
	}

	/** Get Professional Degree.
		@return Professional Degree	  */
	public String getProfessionalDegree()
	{
		return (String)get_Value(COLUMNNAME_ProfessionalDegree);
	}

	/** Set Proposed Position.
		@param ProposedPosition Proposed Position
	*/
	public void setProposedPosition (String ProposedPosition)
	{
		set_Value (COLUMNNAME_ProposedPosition, ProposedPosition);
	}

	/** Get Proposed Position.
		@return Proposed Position	  */
	public String getProposedPosition()
	{
		return (String)get_Value(COLUMNNAME_ProposedPosition);
	}

	/** Set Reason for Request.
		@param ReasonforRequest Reason for Request
	*/
	public void setReasonforRequest (byte[] ReasonforRequest)
	{
		set_Value (COLUMNNAME_ReasonforRequest, ReasonforRequest);
	}

	/** Get Reason for Request.
		@return Reason for Request	  */
	public byte[] getReasonforRequest()
	{
		return (byte[])get_Value(COLUMNNAME_ReasonforRequest);
	}

	public org.compiere.model.I_C_SalesRegion getRegion() throws RuntimeException
	{
		return (org.compiere.model.I_C_SalesRegion)MTable.get(getCtx(), org.compiere.model.I_C_SalesRegion.Table_ID)
			.getPO(getRegion_ID(), get_TrxName());
	}

	/** Set Region.
		@param Region_ID Region
	*/
	public void setRegion_ID (int Region_ID)
	{
		if (Region_ID < 1)
			set_Value (COLUMNNAME_Region_ID, null);
		else
			set_Value (COLUMNNAME_Region_ID, Integer.valueOf(Region_ID));
	}

	/** Get Region.
		@return Region	  */
	public int getRegion_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Region_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Replace Employee ID.
		@param ReplaceEmployee Replace Employee ID
	*/
	public void setReplaceEmployee (String ReplaceEmployee)
	{

		set_Value (COLUMNNAME_ReplaceEmployee, ReplaceEmployee);
	}

	/** Get Replace Employee ID.
		@return Replace Employee ID	  */
	public String getReplaceEmployee()
	{
		return (String)get_Value(COLUMNNAME_ReplaceEmployee);
	}

	/** Set Replaced Employee Info.
		@param ReplacedEmployeeInfo Replaced Employee Info
	*/
	public void setReplacedEmployeeInfo (String ReplacedEmployeeInfo)
	{
		set_Value (COLUMNNAME_ReplacedEmployeeInfo, ReplacedEmployeeInfo);
	}

	/** Get Replaced Employee Info.
		@return Replaced Employee Info	  */
	public String getReplacedEmployeeInfo()
	{
		return (String)get_Value(COLUMNNAME_ReplacedEmployeeInfo);
	}

	public org.eevolution.model.I_HR_Employee getReportTo() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Employee)MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
			.getPO(getReportTo_ID(), get_TrxName());
	}

	/** Set Report To.
		@param ReportTo_ID Report To
	*/
	public void setReportTo_ID (int ReportTo_ID)
	{
		if (ReportTo_ID < 1)
			set_Value (COLUMNNAME_ReportTo_ID, null);
		else
			set_Value (COLUMNNAME_ReportTo_ID, Integer.valueOf(ReportTo_ID));
	}

	/** Get Report To.
		@return Report To	  */
	public int getReportTo_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ReportTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Skills.
		@param Skills Skills
	*/
	public void setSkills (String Skills)
	{
		set_Value (COLUMNNAME_Skills, Skills);
	}

	/** Get Skills.
		@return Skills	  */
	public String getSkills()
	{
		return (String)get_Value(COLUMNNAME_Skills);
	}

	/** Set Subject.
		@param Subject Email Message Subject
	*/
	public void setSubject (String Subject)
	{
		set_Value (COLUMNNAME_Subject, Subject);
	}

	/** Get Subject.
		@return Email Message Subject
	  */
	public String getSubject()
	{
		return (String)get_Value(COLUMNNAME_Subject);
	}

	public org.compiere.model.I_AD_User getSupervisor() throws RuntimeException
	{
		return (org.compiere.model.I_AD_User)MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_ID)
			.getPO(getSupervisor_ID(), get_TrxName());
	}

	/** Set Supervisor.
		@param Supervisor_ID Supervisor for this user/organization - used for escalation and approval
	*/
	public void setSupervisor_ID (int Supervisor_ID)
	{
		if (Supervisor_ID < 1)
			set_Value (COLUMNNAME_Supervisor_ID, null);
		else
			set_Value (COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/** Get Supervisor.
		@return Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Business Unit.
		@param T_BusinessUnit_ID Business Unit
	*/
	public void setT_BusinessUnit_ID (int T_BusinessUnit_ID)
	{
		if (T_BusinessUnit_ID < 1)
			set_Value (COLUMNNAME_T_BusinessUnit_ID, null);
		else
			set_Value (COLUMNNAME_T_BusinessUnit_ID, Integer.valueOf(T_BusinessUnit_ID));
	}

	/** Get Business Unit.
		@return Business Unit	  */
	public int getT_BusinessUnit_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessUnit_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Interviewer Pool.
		@param T_HR_InterviewerPool_ID Interviewer Pool
	*/
	public void setT_HR_InterviewerPool_ID (int T_HR_InterviewerPool_ID)
	{
		if (T_HR_InterviewerPool_ID < 1)
			set_Value (COLUMNNAME_T_HR_InterviewerPool_ID, null);
		else
			set_Value (COLUMNNAME_T_HR_InterviewerPool_ID, Integer.valueOf(T_HR_InterviewerPool_ID));
	}

	/** Get Interviewer Pool.
		@return Interviewer Pool	  */
	public int getT_HR_InterviewerPool_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_InterviewerPool_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR Recruitment.
		@param T_HR_Recruitment_ID HR Recruitment
	*/
	public void setT_HR_Recruitment_ID (int T_HR_Recruitment_ID)
	{
		if (T_HR_Recruitment_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Recruitment_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Recruitment_ID, Integer.valueOf(T_HR_Recruitment_ID));
	}

	/** Get HR Recruitment.
		@return HR Recruitment	  */
	public int getT_HR_Recruitment_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Recruitment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Recruitment_UU.
		@param T_HR_Recruitment_UU T_HR_Recruitment_UU
	*/
	public void setT_HR_Recruitment_UU (String T_HR_Recruitment_UU)
	{
		set_Value (COLUMNNAME_T_HR_Recruitment_UU, T_HR_Recruitment_UU);
	}

	/** Get T_HR_Recruitment_UU.
		@return T_HR_Recruitment_UU	  */
	public String getT_HR_Recruitment_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Recruitment_UU);
	}

	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException
	{
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_ID)
			.getPO(getUser2_ID(), get_TrxName());
	}

	/** Set User Element List 2.
		@param User2_ID User defined list element #2
	*/
	public void setUser2_ID (int User2_ID)
	{
		if (User2_ID < 1)
			set_Value (COLUMNNAME_User2_ID, null);
		else
			set_Value (COLUMNNAME_User2_ID, Integer.valueOf(User2_ID));
	}

	/** Get User Element List 2.
		@return User defined list element #2
	  */
	public int getUser2_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_User2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vacancy No.
		@param VacancyNo Vacancy No
	*/
	public void setVacancyNo (int VacancyNo)
	{
		set_Value (COLUMNNAME_VacancyNo, Integer.valueOf(VacancyNo));
	}

	/** Get Vacancy No.
		@return Vacancy No	  */
	public int getVacancyNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VacancyNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Number Of Vacant Position.
		@param VacantPositionNo Number Of Vacant Position
	*/
	public void setVacantPositionNo (int VacantPositionNo)
	{
		set_Value (COLUMNNAME_VacantPositionNo, Integer.valueOf(VacantPositionNo));
	}

	/** Get Number Of Vacant Position.
		@return Number Of Vacant Position	  */
	public int getVacantPositionNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VacantPositionNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_SalesRegion getZone() throws RuntimeException
	{
		return (org.compiere.model.I_C_SalesRegion)MTable.get(getCtx(), org.compiere.model.I_C_SalesRegion.Table_ID)
			.getPO(getZone_ID(), get_TrxName());
	}

	/** Set Zone.
		@param Zone_ID Zone
	*/
	public void setZone_ID (int Zone_ID)
	{
		if (Zone_ID < 1)
			set_Value (COLUMNNAME_Zone_ID, null);
		else
			set_Value (COLUMNNAME_Zone_ID, Integer.valueOf(Zone_ID));
	}

	/** Get Zone.
		@return Zone	  */
	public int getZone_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Zone_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set processedon.
		@param processedon processedon
	*/
	public void setprocessedon (BigDecimal processedon)
	{
		set_Value (COLUMNNAME_processedon, processedon);
	}

	/** Get processedon.
		@return processedon	  */
	public BigDecimal getprocessedon()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_processedon);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}