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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_LeaveTypeLine
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_LeaveTypeLine")
public class X_T_HR_LeaveTypeLine extends PO implements I_T_HR_LeaveTypeLine, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250813L;

    /** Standard Constructor */
    public X_T_HR_LeaveTypeLine (Properties ctx, int T_HR_LeaveTypeLine_ID, String trxName)
    {
      super (ctx, T_HR_LeaveTypeLine_ID, trxName);
      /** if (T_HR_LeaveTypeLine_ID == 0)
        {
			setEmploymentStatus (null);
			setT_HR_LeaveTypeLine_ID (0);
			setT_HR_LeaveType_ID (0);
			setValue (null);
			setisProrated (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveTypeLine (Properties ctx, int T_HR_LeaveTypeLine_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveTypeLine_ID, trxName, virtualColumns);
      /** if (T_HR_LeaveTypeLine_ID == 0)
        {
			setEmploymentStatus (null);
			setT_HR_LeaveTypeLine_ID (0);
			setT_HR_LeaveType_ID (0);
			setValue (null);
			setisProrated (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveTypeLine (Properties ctx, String T_HR_LeaveTypeLine_UU, String trxName)
    {
      super (ctx, T_HR_LeaveTypeLine_UU, trxName);
      /** if (T_HR_LeaveTypeLine_UU == null)
        {
			setEmploymentStatus (null);
			setT_HR_LeaveTypeLine_ID (0);
			setT_HR_LeaveType_ID (0);
			setValue (null);
			setisProrated (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveTypeLine (Properties ctx, String T_HR_LeaveTypeLine_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveTypeLine_UU, trxName, virtualColumns);
      /** if (T_HR_LeaveTypeLine_UU == null)
        {
			setEmploymentStatus (null);
			setT_HR_LeaveTypeLine_ID (0);
			setT_HR_LeaveType_ID (0);
			setValue (null);
			setisProrated (false);
// N
        } */
    }

    /** Load Constructor */
    public X_T_HR_LeaveTypeLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_LeaveTypeLine[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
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

	/** Daily/Casual = Casual */
	public static final String EMPLOYMENTSTATUS_DailyCasual = "Casual";
	/** Consultant = Consultant */
	public static final String EMPLOYMENTSTATUS_Consultant = "Consultant";
	/** Contractual = Contractual */
	public static final String EMPLOYMENTSTATUS_Contractual = "Contractual";
	/** Intern = Intern */
	public static final String EMPLOYMENTSTATUS_Intern = "Intern";
	/** Part-Time = Part-Time */
	public static final String EMPLOYMENTSTATUS_Part_Time = "Part-Time";
	/** Permanent = Permanent */
	public static final String EMPLOYMENTSTATUS_Permanent = "Permanent";
	/** Probation = Probation */
	public static final String EMPLOYMENTSTATUS_Probation = "Probation";
	/** Temporary = Temporary */
	public static final String EMPLOYMENTSTATUS_Temporary = "Temporary";
	/** Set Employment Status.
		@param EmploymentStatus Employment Status
	*/
	public void setEmploymentStatus (String EmploymentStatus)
	{

		set_Value (COLUMNNAME_EmploymentStatus, EmploymentStatus);
	}

	/** Get Employment Status.
		@return Employment Status	  */
	public String getEmploymentStatus()
	{
		return (String)get_Value(COLUMNNAME_EmploymentStatus);
	}

	/** Set Frequency.
		@param Frequency Frequency of events
	*/
	public void setFrequency (int Frequency)
	{
		set_Value (COLUMNNAME_Frequency, Integer.valueOf(Frequency));
	}

	/** Get Frequency.
		@return Frequency of events
	  */
	public int getFrequency()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Frequency);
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

	/** Daily = Daily */
	public static final String LEAVEFREQUENCYTYPE_Daily = "Daily";
	/** Job Life Time = LifeTime */
	public static final String LEAVEFREQUENCYTYPE_JobLifeTime = "LifeTime";
	/** Montly = Montly */
	public static final String LEAVEFREQUENCYTYPE_Montly = "Montly";
	/** Yearly = Yearly */
	public static final String LEAVEFREQUENCYTYPE_Yearly = "Yearly";
	/** Set Leave Frequency Type.
		@param LeaveFrequencyType Frequency of event
	*/
	public void setLeaveFrequencyType (String LeaveFrequencyType)
	{

		set_Value (COLUMNNAME_LeaveFrequencyType, LeaveFrequencyType);
	}

	/** Get Leave Frequency Type.
		@return Frequency of event
	  */
	public String getLeaveFrequencyType()
	{
		return (String)get_Value(COLUMNNAME_LeaveFrequencyType);
	}

	/** Paid = Paid */
	public static final String LEAVEPAYMENTTYPE_Paid = "Paid";
	/** Unpaid = Unpaid */
	public static final String LEAVEPAYMENTTYPE_Unpaid = "Unpaid";
	/** Set Leave Payment Type.
		@param LeavePaymentType Frequency of event
	*/
	public void setLeavePaymentType (String LeavePaymentType)
	{

		set_Value (COLUMNNAME_LeavePaymentType, LeavePaymentType);
	}

	/** Get Leave Payment Type.
		@return Frequency of event
	  */
	public String getLeavePaymentType()
	{
		return (String)get_Value(COLUMNNAME_LeavePaymentType);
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

	/** Set Quantity.
		@param Qty Quantity
	*/
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_HR_LeaveTypeLine.
		@param T_HR_LeaveTypeLine_ID T_HR_LeaveTypeLine
	*/
	public void setT_HR_LeaveTypeLine_ID (int T_HR_LeaveTypeLine_ID)
	{
		if (T_HR_LeaveTypeLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveTypeLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveTypeLine_ID, Integer.valueOf(T_HR_LeaveTypeLine_ID));
	}

	/** Get T_HR_LeaveTypeLine.
		@return T_HR_LeaveTypeLine	  */
	public int getT_HR_LeaveTypeLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_LeaveTypeLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_LeaveTypeLine_UU.
		@param T_HR_LeaveTypeLine_UU T_HR_LeaveTypeLine_UU
	*/
	public void setT_HR_LeaveTypeLine_UU (String T_HR_LeaveTypeLine_UU)
	{
		set_Value (COLUMNNAME_T_HR_LeaveTypeLine_UU, T_HR_LeaveTypeLine_UU);
	}

	/** Get T_HR_LeaveTypeLine_UU.
		@return T_HR_LeaveTypeLine_UU	  */
	public String getT_HR_LeaveTypeLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_LeaveTypeLine_UU);
	}

	public I_T_HR_LeaveType getT_HR_LeaveType() throws RuntimeException
	{
		return (I_T_HR_LeaveType)MTable.get(getCtx(), I_T_HR_LeaveType.Table_ID)
			.getPO(getT_HR_LeaveType_ID(), get_TrxName());
	}

	/** Set T_HR_LeaveType.
		@param T_HR_LeaveType_ID T_HR_LeaveType
	*/
	public void setT_HR_LeaveType_ID (int T_HR_LeaveType_ID)
	{
		if (T_HR_LeaveType_ID < 1)
			set_Value (COLUMNNAME_T_HR_LeaveType_ID, null);
		else
			set_Value (COLUMNNAME_T_HR_LeaveType_ID, Integer.valueOf(T_HR_LeaveType_ID));
	}

	/** Get T_HR_LeaveType.
		@return T_HR_LeaveType	  */
	public int getT_HR_LeaveType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_LeaveType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set isProrated.
		@param isProrated isProrated
	*/
	public void setisProrated (boolean isProrated)
	{
		set_Value (COLUMNNAME_isProrated, Boolean.valueOf(isProrated));
	}

	/** Get isProrated.
		@return isProrated	  */
	public boolean isProrated()
	{
		Object oo = get_Value(COLUMNNAME_isProrated);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
}