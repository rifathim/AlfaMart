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

/** Generated Model for T_HR_Roster
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Roster")
public class X_T_HR_Roster extends PO implements I_T_HR_Roster, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250723L;

    /** Standard Constructor */
    public X_T_HR_Roster (Properties ctx, int T_HR_Roster_ID, String trxName)
    {
      super (ctx, T_HR_Roster_ID, trxName);
      /** if (T_HR_Roster_ID == 0)
        {
			setT_HR_Roster_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Roster (Properties ctx, int T_HR_Roster_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Roster_ID, trxName, virtualColumns);
      /** if (T_HR_Roster_ID == 0)
        {
			setT_HR_Roster_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Roster (Properties ctx, String T_HR_Roster_UU, String trxName)
    {
      super (ctx, T_HR_Roster_UU, trxName);
      /** if (T_HR_Roster_UU == null)
        {
			setT_HR_Roster_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Roster (Properties ctx, String T_HR_Roster_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Roster_UU, trxName, virtualColumns);
      /** if (T_HR_Roster_UU == null)
        {
			setT_HR_Roster_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Roster (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_Roster[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param Date1 Date when business is not conducted
	*/
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1()
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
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

	/** Set T_HR_Roster.
		@param T_HR_Roster_ID T_HR_Roster
	*/
	public void setT_HR_Roster_ID (int T_HR_Roster_ID)
	{
		if (T_HR_Roster_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Roster_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Roster_ID, Integer.valueOf(T_HR_Roster_ID));
	}

	/** Get T_HR_Roster.
		@return T_HR_Roster	  */
	public int getT_HR_Roster_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Roster_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Roster_UU.
		@param T_HR_Roster_UU T_HR_Roster_UU
	*/
	public void setT_HR_Roster_UU (String T_HR_Roster_UU)
	{
		set_Value (COLUMNNAME_T_HR_Roster_UU, T_HR_Roster_UU);
	}

	/** Get T_HR_Roster_UU.
		@return T_HR_Roster_UU	  */
	public String getT_HR_Roster_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Roster_UU);
	}

	public I_T_HR_Shift getT_HR_Shift() throws RuntimeException
	{
		return (I_T_HR_Shift)MTable.get(getCtx(), I_T_HR_Shift.Table_ID)
			.getPO(getT_HR_Shift_ID(), get_TrxName());
	}

	/** Set HR Shift.
		@param T_HR_Shift_ID HR Shift
	*/
	public void setT_HR_Shift_ID (int T_HR_Shift_ID)
	{
		if (T_HR_Shift_ID < 1)
			set_Value (COLUMNNAME_T_HR_Shift_ID, null);
		else
			set_Value (COLUMNNAME_T_HR_Shift_ID, Integer.valueOf(T_HR_Shift_ID));
	}

	/** Get HR Shift.
		@return HR Shift	  */
	public int getT_HR_Shift_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Shift_ID);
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
}