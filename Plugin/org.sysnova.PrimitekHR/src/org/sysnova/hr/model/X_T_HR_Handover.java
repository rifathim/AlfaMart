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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_HR_Handover
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Handover")
public class X_T_HR_Handover extends PO implements I_T_HR_Handover, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250825L;

    /** Standard Constructor */
    public X_T_HR_Handover (Properties ctx, int T_HR_Handover_ID, String trxName)
    {
      super (ctx, T_HR_Handover_ID, trxName);
      /** if (T_HR_Handover_ID == 0)
        {
			setIsApproved (false);
// N
			setIsConfirmed (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Handover_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Handover (Properties ctx, int T_HR_Handover_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Handover_ID, trxName, virtualColumns);
      /** if (T_HR_Handover_ID == 0)
        {
			setIsApproved (false);
// N
			setIsConfirmed (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Handover_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Handover (Properties ctx, String T_HR_Handover_UU, String trxName)
    {
      super (ctx, T_HR_Handover_UU, trxName);
      /** if (T_HR_Handover_UU == null)
        {
			setIsApproved (false);
// N
			setIsConfirmed (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Handover_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Handover (Properties ctx, String T_HR_Handover_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Handover_UU, trxName, virtualColumns);
      /** if (T_HR_Handover_UU == null)
        {
			setIsApproved (false);
// N
			setIsConfirmed (false);
// N
			setProcessed (false);
// N
			setProcessing (false);
// N
			setT_HR_Handover_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Handover (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_Handover[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/** Set Business Partner.
		@param C_BPartner_ID Identifies a Business Partner
	*/
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getConfirmBy() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getConfirmBy_ID(), get_TrxName());
	}

	/** Set ConfirmBy_ID.
		@param ConfirmBy_ID ConfirmBy_ID
	*/
	public void setConfirmBy_ID (int ConfirmBy_ID)
	{
		if (ConfirmBy_ID < 1)
			set_Value (COLUMNNAME_ConfirmBy_ID, null);
		else
			set_Value (COLUMNNAME_ConfirmBy_ID, Integer.valueOf(ConfirmBy_ID));
	}

	/** Get ConfirmBy_ID.
		@return ConfirmBy_ID	  */
	public int getConfirmBy_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ConfirmBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Date Processed.
		@param DateProcessed Date Processed
	*/
	public void setDateProcessed (Timestamp DateProcessed)
	{
		set_Value (COLUMNNAME_DateProcessed, DateProcessed);
	}

	/** Get Date Processed.
		@return Date Processed	  */
	public Timestamp getDateProcessed()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateProcessed);
	}

	/** Set Transaction Date.
		@param DateTrx Transaction Date
	*/
	public void setDateTrx (Timestamp DateTrx)
	{
		set_Value (COLUMNNAME_DateTrx, DateTrx);
	}

	/** Get Transaction Date.
		@return Transaction Date
	  */
	public Timestamp getDateTrx()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTrx);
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

	public org.eevolution.model.I_HR_Department getHR_DepartmentSub() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Department)MTable.get(getCtx(), org.eevolution.model.I_HR_Department.Table_ID)
			.getPO(getHR_DepartmentSub_ID(), get_TrxName());
	}

	/** Set Sub Department.
		@param HR_DepartmentSub_ID Sub Department
	*/
	public void setHR_DepartmentSub_ID (int HR_DepartmentSub_ID)
	{
		if (HR_DepartmentSub_ID < 1)
			set_Value (COLUMNNAME_HR_DepartmentSub_ID, null);
		else
			set_Value (COLUMNNAME_HR_DepartmentSub_ID, Integer.valueOf(HR_DepartmentSub_ID));
	}

	/** Get Sub Department.
		@return Sub Department	  */
	public int getHR_DepartmentSub_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_DepartmentSub_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	public org.eevolution.model.I_HR_Job getHR_Job() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Job)MTable.get(getCtx(), org.eevolution.model.I_HR_Job.Table_ID)
			.getPO(getHR_Job_ID(), get_TrxName());
	}

	/** Set Payroll Job.
		@param HR_Job_ID Payroll Job
	*/
	public void setHR_Job_ID (int HR_Job_ID)
	{
		if (HR_Job_ID < 1)
			set_Value (COLUMNNAME_HR_Job_ID, null);
		else
			set_Value (COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/** Get Payroll Job.
		@return Payroll Job	  */
	public int getHR_Job_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getHandover_To() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getHandover_To_ID(), get_TrxName());
	}

	/** Set Handover To.
		@param Handover_To_ID Handover To
	*/
	public void setHandover_To_ID (int Handover_To_ID)
	{
		if (Handover_To_ID < 1)
			set_Value (COLUMNNAME_Handover_To_ID, null);
		else
			set_Value (COLUMNNAME_Handover_To_ID, Integer.valueOf(Handover_To_ID));
	}

	/** Get Handover To.
		@return Handover To	  */
	public int getHandover_To_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Handover_To_ID);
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

	/** Set Confirmed.
		@param IsConfirmed Assignment is confirmed
	*/
	public void setIsConfirmed (boolean IsConfirmed)
	{
		set_Value (COLUMNNAME_IsConfirmed, Boolean.valueOf(IsConfirmed));
	}

	/** Get Confirmed.
		@return Assignment is confirmed
	  */
	public boolean isConfirmed()
	{
		Object oo = get_Value(COLUMNNAME_IsConfirmed);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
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

	/** Set Service date.
		@param ServiceDate Date service was provided
	*/
	public void setServiceDate (Timestamp ServiceDate)
	{
		set_Value (COLUMNNAME_ServiceDate, ServiceDate);
	}

	/** Get Service date.
		@return Date service was provided
	  */
	public Timestamp getServiceDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_ServiceDate);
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

	/** Set Handover &#8211; Takeover.
		@param T_HR_Handover_ID Handover &#8211; Takeover
	*/
	public void setT_HR_Handover_ID (int T_HR_Handover_ID)
	{
		if (T_HR_Handover_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Handover_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Handover_ID, Integer.valueOf(T_HR_Handover_ID));
	}

	/** Get Handover &#8211; Takeover.
		@return Handover &#8211; Takeover	  */
	public int getT_HR_Handover_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Handover_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Handover_UU.
		@param T_HR_Handover_UU T_HR_Handover_UU
	*/
	public void setT_HR_Handover_UU (String T_HR_Handover_UU)
	{
		set_Value (COLUMNNAME_T_HR_Handover_UU, T_HR_Handover_UU);
	}

	/** Get T_HR_Handover_UU.
		@return T_HR_Handover_UU	  */
	public String getT_HR_Handover_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Handover_UU);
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
}