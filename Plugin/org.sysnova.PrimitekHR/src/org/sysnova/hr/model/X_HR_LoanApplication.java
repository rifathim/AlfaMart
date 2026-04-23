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
import org.compiere.util.KeyNamePair;

/** Generated Model for HR_LoanApplication
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="HR_LoanApplication")
public class X_HR_LoanApplication extends PO implements I_HR_LoanApplication, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250909L;

    /** Standard Constructor */
    public X_HR_LoanApplication (Properties ctx, int HR_LoanApplication_ID, String trxName)
    {
      super (ctx, HR_LoanApplication_ID, trxName);
      /** if (HR_LoanApplication_ID == 0)
        {
			setC_BPartnerSR_ID (0);
			setHR_LoanApplication_ID (0);
			setHR_Period_ID (0);
			setInstallmentAmount (Env.ZERO);
			setInstallmentMonths (Env.ZERO);
			setIsApproved (false);
// N
			setLoanAmount (Env.ZERO);
			setLoanPolicy (true);
// Y
			setLoanReason (null);
			setProcessed (false);
// N
			setSupervisor_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_LoanApplication (Properties ctx, int HR_LoanApplication_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_LoanApplication_ID, trxName, virtualColumns);
      /** if (HR_LoanApplication_ID == 0)
        {
			setC_BPartnerSR_ID (0);
			setHR_LoanApplication_ID (0);
			setHR_Period_ID (0);
			setInstallmentAmount (Env.ZERO);
			setInstallmentMonths (Env.ZERO);
			setIsApproved (false);
// N
			setLoanAmount (Env.ZERO);
			setLoanPolicy (true);
// Y
			setLoanReason (null);
			setProcessed (false);
// N
			setSupervisor_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_LoanApplication (Properties ctx, String HR_LoanApplication_UU, String trxName)
    {
      super (ctx, HR_LoanApplication_UU, trxName);
      /** if (HR_LoanApplication_UU == null)
        {
			setC_BPartnerSR_ID (0);
			setHR_LoanApplication_ID (0);
			setHR_Period_ID (0);
			setInstallmentAmount (Env.ZERO);
			setInstallmentMonths (Env.ZERO);
			setIsApproved (false);
// N
			setLoanAmount (Env.ZERO);
			setLoanPolicy (true);
// Y
			setLoanReason (null);
			setProcessed (false);
// N
			setSupervisor_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_LoanApplication (Properties ctx, String HR_LoanApplication_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_LoanApplication_UU, trxName, virtualColumns);
      /** if (HR_LoanApplication_UU == null)
        {
			setC_BPartnerSR_ID (0);
			setHR_LoanApplication_ID (0);
			setHR_Period_ID (0);
			setInstallmentAmount (Env.ZERO);
			setInstallmentMonths (Env.ZERO);
			setIsApproved (false);
// N
			setLoanAmount (Env.ZERO);
			setLoanPolicy (true);
// Y
			setLoanReason (null);
			setProcessed (false);
// N
			setSupervisor_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_HR_LoanApplication (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_HR_LoanApplication[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set Account No.
		@param AccountNo Account Number
	*/
	public void setAccountNo (String AccountNo)
	{
		set_Value (COLUMNNAME_AccountNo, AccountNo);
	}

	/** Get Account No.
		@return Account Number
	  */
	public String getAccountNo()
	{
		return (String)get_Value(COLUMNNAME_AccountNo);
	}

	/** Set ApproveAmount.
		@param ApproveAmount ApproveAmount
	*/
	public void setApproveAmount (BigDecimal ApproveAmount)
	{
		set_Value (COLUMNNAME_ApproveAmount, ApproveAmount);
	}

	/** Get ApproveAmount.
		@return ApproveAmount	  */
	public BigDecimal getApproveAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ApproveAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ApproveAmtInWords.
		@param ApproveAmtInWords ApproveAmtInWords
	*/
	public void setApproveAmtInWords (String ApproveAmtInWords)
	{
		set_Value (COLUMNNAME_ApproveAmtInWords, ApproveAmtInWords);
	}

	/** Get ApproveAmtInWords.
		@return ApproveAmtInWords	  */
	public String getApproveAmtInWords()
	{
		return (String)get_Value(COLUMNNAME_ApproveAmtInWords);
	}

	/** Set Brance.
		@param Brance Brance
	*/
	public void setBrance (String Brance)
	{
		set_Value (COLUMNNAME_Brance, Brance);
	}

	/** Get Brance.
		@return Brance	  */
	public String getBrance()
	{
		return (String)get_Value(COLUMNNAME_Brance);
	}

	public org.compiere.model.I_C_BP_BankAccount getC_BP_BankAccount() throws RuntimeException
	{
		return (org.compiere.model.I_C_BP_BankAccount)MTable.get(getCtx(), org.compiere.model.I_C_BP_BankAccount.Table_ID)
			.getPO(getC_BP_BankAccount_ID(), get_TrxName());
	}

	/** Set Partner Bank Account.
		@param C_BP_BankAccount_ID Bank Account of the Business Partner
	*/
	public void setC_BP_BankAccount_ID (int C_BP_BankAccount_ID)
	{
		if (C_BP_BankAccount_ID < 1)
			set_Value (COLUMNNAME_C_BP_BankAccount_ID, null);
		else
			set_Value (COLUMNNAME_C_BP_BankAccount_ID, Integer.valueOf(C_BP_BankAccount_ID));
	}

	/** Get Partner Bank Account.
		@return Bank Account of the Business Partner
	  */
	public int getC_BP_BankAccount_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_BankAccount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartnerSR() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartnerSR_ID(), get_TrxName());
	}

	/** Set BPartner (Agent).
		@param C_BPartnerSR_ID Business Partner (Agent or Sales Rep)
	*/
	public void setC_BPartnerSR_ID (int C_BPartnerSR_ID)
	{
		if (C_BPartnerSR_ID < 1)
			set_Value (COLUMNNAME_C_BPartnerSR_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartnerSR_ID, Integer.valueOf(C_BPartnerSR_ID));
	}

	/** Get BPartner (Agent).
		@return Business Partner (Agent or Sales Rep)
	  */
	public int getC_BPartnerSR_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartnerSR_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Bank getC_Bank() throws RuntimeException
	{
		return (org.compiere.model.I_C_Bank)MTable.get(getCtx(), org.compiere.model.I_C_Bank.Table_ID)
			.getPO(getC_Bank_ID(), get_TrxName());
	}

	/** Set Bank.
		@param C_Bank_ID Bank
	*/
	public void setC_Bank_ID (int C_Bank_ID)
	{
		if (C_Bank_ID < 1)
			set_Value (COLUMNNAME_C_Bank_ID, null);
		else
			set_Value (COLUMNNAME_C_Bank_ID, Integer.valueOf(C_Bank_ID));
	}

	/** Get Bank.
		@return Bank
	  */
	public int getC_Bank_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Bank_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Date Start.
		@param DateStart Date Start for this Order
	*/
	public void setDateStart (Timestamp DateStart)
	{
		set_Value (COLUMNNAME_DateStart, DateStart);
	}

	/** Get Date Start.
		@return Date Start for this Order
	  */
	public Timestamp getDateStart()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateStart);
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

	/** Set EligibleAmt.
		@param EligibleAmt EligibleAmt
	*/
	public void setEligibleAmt (BigDecimal EligibleAmt)
	{
		set_Value (COLUMNNAME_EligibleAmt, EligibleAmt);
	}

	/** Get EligibleAmt.
		@return EligibleAmt	  */
	public BigDecimal getEligibleAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EligibleAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set GratuityAmt.
		@param GratuityAmt GratuityAmt
	*/
	public void setGratuityAmt (BigDecimal GratuityAmt)
	{
		set_Value (COLUMNNAME_GratuityAmt, GratuityAmt);
	}

	/** Get GratuityAmt.
		@return GratuityAmt	  */
	public BigDecimal getGratuityAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_GratuityAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set HR_LoanApplication.
		@param HR_LoanApplication_ID HR_LoanApplication
	*/
	public void setHR_LoanApplication_ID (int HR_LoanApplication_ID)
	{
		if (HR_LoanApplication_ID < 1)
			set_ValueNoCheck (COLUMNNAME_HR_LoanApplication_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_HR_LoanApplication_ID, Integer.valueOf(HR_LoanApplication_ID));
	}

	/** Get HR_LoanApplication.
		@return HR_LoanApplication	  */
	public int getHR_LoanApplication_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_LoanApplication_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Period getHR_Period() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Period)MTable.get(getCtx(), org.eevolution.model.I_HR_Period.Table_ID)
			.getPO(getHR_Period_ID(), get_TrxName());
	}

	/** Set Payroll Period.
		@param HR_Period_ID Payroll Period
	*/
	public void setHR_Period_ID (int HR_Period_ID)
	{
		if (HR_Period_ID < 1)
			set_Value (COLUMNNAME_HR_Period_ID, null);
		else
			set_Value (COLUMNNAME_HR_Period_ID, Integer.valueOf(HR_Period_ID));
	}

	/** Get Payroll Period.
		@return Payroll Period	  */
	public int getHR_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Period_ID);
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

	/** Set InstallmentAmount.
		@param InstallmentAmount InstallmentAmount
	*/
	public void setInstallmentAmount (BigDecimal InstallmentAmount)
	{
		set_Value (COLUMNNAME_InstallmentAmount, InstallmentAmount);
	}

	/** Get InstallmentAmount.
		@return InstallmentAmount	  */
	public BigDecimal getInstallmentAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InstallmentAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set InstallmentMonths.
		@param InstallmentMonths InstallmentMonths
	*/
	public void setInstallmentMonths (BigDecimal InstallmentMonths)
	{
		set_Value (COLUMNNAME_InstallmentMonths, InstallmentMonths);
	}

	/** Get InstallmentMonths.
		@return InstallmentMonths	  */
	public BigDecimal getInstallmentMonths()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InstallmentMonths);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set LoanAmount.
		@param LoanAmount LoanAmount
	*/
	public void setLoanAmount (BigDecimal LoanAmount)
	{
		set_Value (COLUMNNAME_LoanAmount, LoanAmount);
	}

	/** Get LoanAmount.
		@return LoanAmount	  */
	public BigDecimal getLoanAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LoanAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set LoanAmtInWords.
		@param LoanAmtInWords LoanAmtInWords
	*/
	public void setLoanAmtInWords (String LoanAmtInWords)
	{
		set_Value (COLUMNNAME_LoanAmtInWords, LoanAmtInWords);
	}

	/** Get LoanAmtInWords.
		@return LoanAmtInWords	  */
	public String getLoanAmtInWords()
	{
		return (String)get_Value(COLUMNNAME_LoanAmtInWords);
	}

	/** Set With In Policy.
		@param LoanPolicy With In Policy
	*/
	public void setLoanPolicy (boolean LoanPolicy)
	{
		set_Value (COLUMNNAME_LoanPolicy, Boolean.valueOf(LoanPolicy));
	}

	/** Get With In Policy.
		@return With In Policy	  */
	public boolean isLoanPolicy()
	{
		Object oo = get_Value(COLUMNNAME_LoanPolicy);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Car Purchase = Car Purchase */
	public static final String LOANREASON_CarPurchase = "Car Purchase";
	/** Critical illness of Brother = Critical illness of Brother */
	public static final String LOANREASON_CriticalIllnessOfBrother = "Critical illness of Brother";
	/** Critical illness of Children = Critical illness of Children */
	public static final String LOANREASON_CriticalIllnessOfChildren = "Critical illness of Children";
	/** Critical illness of Parents = Critical illness of Parents */
	public static final String LOANREASON_CriticalIllnessOfParents = "Critical illness of Parents";
	/** Critical illness of Parents-in-law = Critical illness of Parents-in-law */
	public static final String LOANREASON_CriticalIllnessOfParents_In_Law = "Critical illness of Parents-in-law";
	/** Critical illness of Self = Critical illness of Self */
	public static final String LOANREASON_CriticalIllnessOfSelf = "Critical illness of Self";
	/** Critical illness of Sister = Critical illness of Sister */
	public static final String LOANREASON_CriticalIllnessOfSister = "Critical illness of Sister";
	/** Critical illness of Spouse = Critical illness of Spouse */
	public static final String LOANREASON_CriticalIllnessOfSpouse = "Critical illness of Spouse";
	/** Death of Children = Death of Children */
	public static final String LOANREASON_DeathOfChildren = "Death of Children";
	/** Death of Parents = Death of Parents */
	public static final String LOANREASON_DeathOfParents = "Death of Parents";
	/** Death of Spouse = Death of Spouse */
	public static final String LOANREASON_DeathOfSpouse = "Death of Spouse";
	/** Emergency Repairs for Own Dwelling House Damaged = Emergency Repairs for Own Dwelling House Damaged */
	public static final String LOANREASON_EmergencyRepairsForOwnDwellingHouseDamaged = "Emergency Repairs for Own Dwelling House Damaged";
	/** Flat Purchase = Flat Purchase */
	public static final String LOANREASON_FlatPurchase = "Flat Purchase";
	/** Higher Education for Children = Higher Education for Children */
	public static final String LOANREASON_HigherEducationForChildren = "Higher Education for Children";
	/** Higher Education for Self = Higher Education for Self */
	public static final String LOANREASON_HigherEducationForSelf = "Higher Education for Self";
	/** House Renovation = House Renovation */
	public static final String LOANREASON_HouseRenovation = "House Renovation";
	/** Land Purchase = Land Purchase */
	public static final String LOANREASON_LandPurchase = "Land Purchase";
	/** Wedding Expenses for Brother = Wedding Expenses for Brother */
	public static final String LOANREASON_WeddingExpensesForBrother = "Wedding Expenses for Brother";
	/** Wedding Expenses for Children = Wedding Expenses for Children */
	public static final String LOANREASON_WeddingExpensesForChildren = "Wedding Expenses for Children";
	/** Wedding Expenses for Self = Wedding Expenses for Self */
	public static final String LOANREASON_WeddingExpensesForSelf = "Wedding Expenses for Self";
	/** Wedding Expenses for Sister = Wedding Expenses for Sister */
	public static final String LOANREASON_WeddingExpensesForSister = "Wedding Expenses for Sister";
	/** Set LoanReason.
		@param LoanReason LoanReason
	*/
	public void setLoanReason (String LoanReason)
	{

		set_Value (COLUMNNAME_LoanReason, LoanReason);
	}

	/** Get LoanReason.
		@return LoanReason	  */
	public String getLoanReason()
	{
		return (String)get_Value(COLUMNNAME_LoanReason);
	}

	/** Set Name.
		@param Name Alphanumeric identifier of the entity
	*/
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName()
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set Present Salary.
		@param PresentSalary Present Salary
	*/
	public void setPresentSalary (BigDecimal PresentSalary)
	{
		set_Value (COLUMNNAME_PresentSalary, PresentSalary);
	}

	/** Get Present Salary.
		@return Present Salary	  */
	public BigDecimal getPresentSalary()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PresentSalary);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set PreviousLoan.
		@param PreviousLoan PreviousLoan
	*/
	public void setPreviousLoan (BigDecimal PreviousLoan)
	{
		set_Value (COLUMNNAME_PreviousLoan, PreviousLoan);
	}

	/** Get PreviousLoan.
		@return PreviousLoan	  */
	public BigDecimal getPreviousLoan()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PreviousLoan);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set ServiceLength.
		@param ServiceLength ServiceLength
	*/
	public void setServiceLength (String ServiceLength)
	{
		set_Value (COLUMNNAME_ServiceLength, ServiceLength);
	}

	/** Get ServiceLength.
		@return ServiceLength	  */
	public String getServiceLength()
	{
		return (String)get_Value(COLUMNNAME_ServiceLength);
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

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set WorkLocation.
		@param WorkLocation WorkLocation
	*/
	public void setWorkLocation (String WorkLocation)
	{
		set_Value (COLUMNNAME_WorkLocation, WorkLocation);
	}

	/** Get WorkLocation.
		@return WorkLocation	  */
	public String getWorkLocation()
	{
		return (String)get_Value(COLUMNNAME_WorkLocation);
	}
}