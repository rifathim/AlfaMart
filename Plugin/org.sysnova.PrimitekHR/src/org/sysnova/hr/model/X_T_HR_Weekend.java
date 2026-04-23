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

/** Generated Model for T_HR_Weekend
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Weekend")
public class X_T_HR_Weekend extends PO implements I_T_HR_Weekend, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250810L;

    /** Standard Constructor */
    public X_T_HR_Weekend (Properties ctx, int T_HR_Weekend_ID, String trxName)
    {
      super (ctx, T_HR_Weekend_ID, trxName);
      /** if (T_HR_Weekend_ID == 0)
        {
			setOnFriday (false);
// N
			setOnMonday (false);
// N
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (false);
// N
			setOnTuesday (false);
// N
			setOnWednesday (false);
// N
			setT_HR_Weekend_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Weekend (Properties ctx, int T_HR_Weekend_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Weekend_ID, trxName, virtualColumns);
      /** if (T_HR_Weekend_ID == 0)
        {
			setOnFriday (false);
// N
			setOnMonday (false);
// N
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (false);
// N
			setOnTuesday (false);
// N
			setOnWednesday (false);
// N
			setT_HR_Weekend_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Weekend (Properties ctx, String T_HR_Weekend_UU, String trxName)
    {
      super (ctx, T_HR_Weekend_UU, trxName);
      /** if (T_HR_Weekend_UU == null)
        {
			setOnFriday (false);
// N
			setOnMonday (false);
// N
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (false);
// N
			setOnTuesday (false);
// N
			setOnWednesday (false);
// N
			setT_HR_Weekend_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Weekend (Properties ctx, String T_HR_Weekend_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Weekend_UU, trxName, virtualColumns);
      /** if (T_HR_Weekend_UU == null)
        {
			setOnFriday (false);
// N
			setOnMonday (false);
// N
			setOnSaturday (false);
// N
			setOnSunday (false);
// N
			setOnThursday (false);
// N
			setOnTuesday (false);
// N
			setOnWednesday (false);
// N
			setT_HR_Weekend_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Weekend (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_Weekend[")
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

	/** Set Friday.
		@param OnFriday Available on Fridays
	*/
	public void setOnFriday (boolean OnFriday)
	{
		set_Value (COLUMNNAME_OnFriday, Boolean.valueOf(OnFriday));
	}

	/** Get Friday.
		@return Available on Fridays
	  */
	public boolean isOnFriday()
	{
		Object oo = get_Value(COLUMNNAME_OnFriday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Monday.
		@param OnMonday Available on Mondays
	*/
	public void setOnMonday (boolean OnMonday)
	{
		set_Value (COLUMNNAME_OnMonday, Boolean.valueOf(OnMonday));
	}

	/** Get Monday.
		@return Available on Mondays
	  */
	public boolean isOnMonday()
	{
		Object oo = get_Value(COLUMNNAME_OnMonday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Saturday.
		@param OnSaturday Available on Saturday
	*/
	public void setOnSaturday (boolean OnSaturday)
	{
		set_Value (COLUMNNAME_OnSaturday, Boolean.valueOf(OnSaturday));
	}

	/** Get Saturday.
		@return Available on Saturday
	  */
	public boolean isOnSaturday()
	{
		Object oo = get_Value(COLUMNNAME_OnSaturday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Sunday.
		@param OnSunday Available on Sundays
	*/
	public void setOnSunday (boolean OnSunday)
	{
		set_Value (COLUMNNAME_OnSunday, Boolean.valueOf(OnSunday));
	}

	/** Get Sunday.
		@return Available on Sundays
	  */
	public boolean isOnSunday()
	{
		Object oo = get_Value(COLUMNNAME_OnSunday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Thursday.
		@param OnThursday Available on Thursdays
	*/
	public void setOnThursday (boolean OnThursday)
	{
		set_Value (COLUMNNAME_OnThursday, Boolean.valueOf(OnThursday));
	}

	/** Get Thursday.
		@return Available on Thursdays
	  */
	public boolean isOnThursday()
	{
		Object oo = get_Value(COLUMNNAME_OnThursday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Tuesday.
		@param OnTuesday Available on Tuesdays
	*/
	public void setOnTuesday (boolean OnTuesday)
	{
		set_Value (COLUMNNAME_OnTuesday, Boolean.valueOf(OnTuesday));
	}

	/** Get Tuesday.
		@return Available on Tuesdays
	  */
	public boolean isOnTuesday()
	{
		Object oo = get_Value(COLUMNNAME_OnTuesday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Wednesday.
		@param OnWednesday Available on Wednesdays
	*/
	public void setOnWednesday (boolean OnWednesday)
	{
		set_Value (COLUMNNAME_OnWednesday, Boolean.valueOf(OnWednesday));
	}

	/** Get Wednesday.
		@return Available on Wednesdays
	  */
	public boolean isOnWednesday()
	{
		Object oo = get_Value(COLUMNNAME_OnWednesday);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set T_HR_Weekend.
		@param T_HR_Weekend_ID T_HR_Weekend
	*/
	public void setT_HR_Weekend_ID (int T_HR_Weekend_ID)
	{
		if (T_HR_Weekend_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Weekend_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Weekend_ID, Integer.valueOf(T_HR_Weekend_ID));
	}

	/** Get T_HR_Weekend.
		@return T_HR_Weekend	  */
	public int getT_HR_Weekend_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Weekend_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Weekend_UU.
		@param T_HR_Weekend_UU T_HR_Weekend_UU
	*/
	public void setT_HR_Weekend_UU (String T_HR_Weekend_UU)
	{
		set_Value (COLUMNNAME_T_HR_Weekend_UU, T_HR_Weekend_UU);
	}

	/** Get T_HR_Weekend_UU.
		@return T_HR_Weekend_UU	  */
	public String getT_HR_Weekend_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Weekend_UU);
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
}