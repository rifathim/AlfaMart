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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_LeaveType
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_LeaveType")
public class X_T_HR_LeaveType extends PO implements I_T_HR_LeaveType, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250813L;

    /** Standard Constructor */
    public X_T_HR_LeaveType (Properties ctx, int T_HR_LeaveType_ID, String trxName)
    {
      super (ctx, T_HR_LeaveType_ID, trxName);
      /** if (T_HR_LeaveType_ID == 0)
        {
			setName (null);
			setT_HR_LeaveType_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveType (Properties ctx, int T_HR_LeaveType_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveType_ID, trxName, virtualColumns);
      /** if (T_HR_LeaveType_ID == 0)
        {
			setName (null);
			setT_HR_LeaveType_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveType (Properties ctx, String T_HR_LeaveType_UU, String trxName)
    {
      super (ctx, T_HR_LeaveType_UU, trxName);
      /** if (T_HR_LeaveType_UU == null)
        {
			setName (null);
			setT_HR_LeaveType_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveType (Properties ctx, String T_HR_LeaveType_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveType_UU, trxName, virtualColumns);
      /** if (T_HR_LeaveType_UU == null)
        {
			setName (null);
			setT_HR_LeaveType_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_LeaveType (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_LeaveType[")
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

	/** Set T_HR_LeaveType.
		@param T_HR_LeaveType_ID T_HR_LeaveType
	*/
	public void setT_HR_LeaveType_ID (int T_HR_LeaveType_ID)
	{
		if (T_HR_LeaveType_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveType_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveType_ID, Integer.valueOf(T_HR_LeaveType_ID));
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

	/** Set T_HR_LeaveType_UU.
		@param T_HR_LeaveType_UU T_HR_LeaveType_UU
	*/
	public void setT_HR_LeaveType_UU (String T_HR_LeaveType_UU)
	{
		set_Value (COLUMNNAME_T_HR_LeaveType_UU, T_HR_LeaveType_UU);
	}

	/** Get T_HR_LeaveType_UU.
		@return T_HR_LeaveType_UU	  */
	public String getT_HR_LeaveType_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_LeaveType_UU);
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
}