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

/** Generated Model for T_RecruitmentCandidate
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_RecruitmentCandidate")
public class X_T_RecruitmentCandidate extends PO implements I_T_RecruitmentCandidate, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250804L;

    /** Standard Constructor */
    public X_T_RecruitmentCandidate (Properties ctx, int T_RecruitmentCandidate_ID, String trxName)
    {
      super (ctx, T_RecruitmentCandidate_ID, trxName);
      /** if (T_RecruitmentCandidate_ID == 0)
        {
			setIsCreated (false);
// N
			setIsPrinted (false);
// N
			setIsShortList (false);
// N
			setName (null);
			setT_RecruitmentCandidate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_RecruitmentCandidate (Properties ctx, int T_RecruitmentCandidate_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_RecruitmentCandidate_ID, trxName, virtualColumns);
      /** if (T_RecruitmentCandidate_ID == 0)
        {
			setIsCreated (false);
// N
			setIsPrinted (false);
// N
			setIsShortList (false);
// N
			setName (null);
			setT_RecruitmentCandidate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_RecruitmentCandidate (Properties ctx, String T_RecruitmentCandidate_UU, String trxName)
    {
      super (ctx, T_RecruitmentCandidate_UU, trxName);
      /** if (T_RecruitmentCandidate_UU == null)
        {
			setIsCreated (false);
// N
			setIsPrinted (false);
// N
			setIsShortList (false);
// N
			setName (null);
			setT_RecruitmentCandidate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_RecruitmentCandidate (Properties ctx, String T_RecruitmentCandidate_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_RecruitmentCandidate_UU, trxName, virtualColumns);
      /** if (T_RecruitmentCandidate_UU == null)
        {
			setIsCreated (false);
// N
			setIsPrinted (false);
// N
			setIsShortList (false);
// N
			setName (null);
			setT_RecruitmentCandidate_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_RecruitmentCandidate (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_RecruitmentCandidate[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount Amount in a defined currency
	*/
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Average Cost.
		@param CostAverage Weighted average costs
	*/
	public void setCostAverage (BigDecimal CostAverage)
	{
		set_Value (COLUMNNAME_CostAverage, CostAverage);
	}

	/** Get Average Cost.
		@return Weighted average costs
	  */
	public BigDecimal getCostAverage()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CostAverage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set DegreeName.
		@param DegreeName DegreeName
	*/
	public void setDegreeName (String DegreeName)
	{
		set_Value (COLUMNNAME_DegreeName, DegreeName);
	}

	/** Get DegreeName.
		@return DegreeName	  */
	public String getDegreeName()
	{
		return (String)get_Value(COLUMNNAME_DegreeName);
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

	/** Set EMail Address.
		@param EMail Electronic Mail Address
	*/
	public void setEMail (String EMail)
	{
		set_Value (COLUMNNAME_EMail, EMail);
	}

	/** Get EMail Address.
		@return Electronic Mail Address
	  */
	public String getEMail()
	{
		return (String)get_Value(COLUMNNAME_EMail);
	}

	/** Set Educational_Institute_Name.
		@param Educational_Institute_Name Educational_Institute_Name
	*/
	public void setEducational_Institute_Name (String Educational_Institute_Name)
	{
		set_Value (COLUMNNAME_Educational_Institute_Name, Educational_Institute_Name);
	}

	/** Get Educational_Institute_Name.
		@return Educational_Institute_Name	  */
	public String getEducational_Institute_Name()
	{
		return (String)get_Value(COLUMNNAME_Educational_Institute_Name);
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

	/** Set Records created.
		@param IsCreated Records created
	*/
	public void setIsCreated (boolean IsCreated)
	{
		set_Value (COLUMNNAME_IsCreated, Boolean.valueOf(IsCreated));
	}

	/** Get Records created.
		@return Records created	  */
	public boolean isCreated()
	{
		Object oo = get_Value(COLUMNNAME_IsCreated);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Printed.
		@param IsPrinted Indicates if this document / line is printed
	*/
	public void setIsPrinted (boolean IsPrinted)
	{
		set_Value (COLUMNNAME_IsPrinted, Boolean.valueOf(IsPrinted));
	}

	/** Get Printed.
		@return Indicates if this document / line is printed
	  */
	public boolean isPrinted()
	{
		Object oo = get_Value(COLUMNNAME_IsPrinted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Short list.
		@param IsShortList This record is in the short list
	*/
	public void setIsShortList (boolean IsShortList)
	{
		set_Value (COLUMNNAME_IsShortList, Boolean.valueOf(IsShortList));
	}

	/** Get Short list.
		@return This record is in the short list
	  */
	public boolean isShortList()
	{
		Object oo = get_Value(COLUMNNAME_IsShortList);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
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

	/** Set Phone.
		@param Phone Identifies a telephone number
	*/
	public void setPhone (String Phone)
	{
		set_Value (COLUMNNAME_Phone, Phone);
	}

	/** Get Phone.
		@return Identifies a telephone number
	  */
	public String getPhone()
	{
		return (String)get_Value(COLUMNNAME_Phone);
	}

	public I_T_HR_Recruitment getT_HR_Recruitment() throws RuntimeException
	{
		return (I_T_HR_Recruitment)MTable.get(getCtx(), I_T_HR_Recruitment.Table_ID)
			.getPO(getT_HR_Recruitment_ID(), get_TrxName());
	}

	/** Set HR Recruitment.
		@param T_HR_Recruitment_ID HR Recruitment
	*/
	public void setT_HR_Recruitment_ID (int T_HR_Recruitment_ID)
	{
		if (T_HR_Recruitment_ID < 1)
			set_Value (COLUMNNAME_T_HR_Recruitment_ID, null);
		else
			set_Value (COLUMNNAME_T_HR_Recruitment_ID, Integer.valueOf(T_HR_Recruitment_ID));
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

	/** Set Recruitment Candidate.
		@param T_RecruitmentCandidate_ID Recruitment Candidate
	*/
	public void setT_RecruitmentCandidate_ID (int T_RecruitmentCandidate_ID)
	{
		if (T_RecruitmentCandidate_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_RecruitmentCandidate_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_RecruitmentCandidate_ID, Integer.valueOf(T_RecruitmentCandidate_ID));
	}

	/** Get Recruitment Candidate.
		@return Recruitment Candidate	  */
	public int getT_RecruitmentCandidate_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RecruitmentCandidate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_RecruitmentCandidate_UU.
		@param T_RecruitmentCandidate_UU T_RecruitmentCandidate_UU
	*/
	public void setT_RecruitmentCandidate_UU (String T_RecruitmentCandidate_UU)
	{
		set_Value (COLUMNNAME_T_RecruitmentCandidate_UU, T_RecruitmentCandidate_UU);
	}

	/** Get T_RecruitmentCandidate_UU.
		@return T_RecruitmentCandidate_UU	  */
	public String getT_RecruitmentCandidate_UU()
	{
		return (String)get_Value(COLUMNNAME_T_RecruitmentCandidate_UU);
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
	
	public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";
	public void setHR_Department_ID (int HR_Department_ID)
	{
		if (HR_Department_ID < 1)
			set_Value (COLUMNNAME_HR_Department_ID, null);
		else
			set_Value (COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}
	public int getHR_Department_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
	public static final String COLUMNNAME_User2_ID = "User2_ID";
	public void setUser2_ID (int User2_ID)
	{
		if (User2_ID < 1)
			set_Value (COLUMNNAME_User2_ID, null);
		else
			set_Value (COLUMNNAME_User2_ID, Integer.valueOf(User2_ID));
	}
	public int getUser2_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_User2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	 


}