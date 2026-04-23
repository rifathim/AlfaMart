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
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_Shift
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Shift")
public class X_T_HR_Shift extends PO implements I_T_HR_Shift, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250722L;

    /** Standard Constructor */
    public X_T_HR_Shift (Properties ctx, int T_HR_Shift_ID, String trxName)
    {
      super (ctx, T_HR_Shift_ID, trxName);
      /** if (T_HR_Shift_ID == 0)
        {
			setName (null);
			setT_HR_Shift_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Shift (Properties ctx, int T_HR_Shift_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Shift_ID, trxName, virtualColumns);
      /** if (T_HR_Shift_ID == 0)
        {
			setName (null);
			setT_HR_Shift_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Shift (Properties ctx, String T_HR_Shift_UU, String trxName)
    {
      super (ctx, T_HR_Shift_UU, trxName);
      /** if (T_HR_Shift_UU == null)
        {
			setName (null);
			setT_HR_Shift_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Shift (Properties ctx, String T_HR_Shift_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Shift_UU, trxName, virtualColumns);
      /** if (T_HR_Shift_UU == null)
        {
			setName (null);
			setT_HR_Shift_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Shift (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_Shift[")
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

	/** Set Duration.
		@param Duration Normal Duration in Duration Unit
	*/
	public void setDuration (String Duration)
	{
		set_Value (COLUMNNAME_Duration, Duration);
	}

	/** Get Duration.
		@return Normal Duration in Duration Unit
	  */
	public String getDuration()
	{
		return (String)get_Value(COLUMNNAME_Duration);
	}

	/** Set Duration Real.
		@param DurationReal Duration Real
	*/
	public void setDurationReal (String DurationReal)
	{
		set_Value (COLUMNNAME_DurationReal, DurationReal);
	}

	/** Get Duration Real.
		@return Duration Real	  */
	public String getDurationReal()
	{
		return (String)get_Value(COLUMNNAME_DurationReal);
	}

	/** Set End Time.
		@param EndTime End of the time span
	*/
	public void setEndTime (Timestamp EndTime)
	{
		set_Value (COLUMNNAME_EndTime, EndTime);
	}

	/** Get End Time.
		@return End of the time span
	  */
	public Timestamp getEndTime()
	{
		return (Timestamp)get_Value(COLUMNNAME_EndTime);
	}

	/** Set End Wait.
		@param EndWaitTime End of sleep time
	*/
	public void setEndWaitTime (Timestamp EndWaitTime)
	{
		set_Value (COLUMNNAME_EndWaitTime, EndWaitTime);
	}

	/** Get End Wait.
		@return End of sleep time
	  */
	public Timestamp getEndWaitTime()
	{
		return (Timestamp)get_Value(COLUMNNAME_EndWaitTime);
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

	/** Set Queuing Time.
		@param QueuingTime Queue time is the time a job waits at a work center before begin handled.
	*/
	public void setQueuingTime (Timestamp QueuingTime)
	{
		set_Value (COLUMNNAME_QueuingTime, QueuingTime);
	}

	/** Get Queuing Time.
		@return Queue time is the time a job waits at a work center before begin handled.
	  */
	public Timestamp getQueuingTime()
	{
		return (Timestamp)get_Value(COLUMNNAME_QueuingTime);
	}

	/** Set Start Time.
		@param StartTime Time started
	*/
	public void setStartTime (Timestamp StartTime)
	{
		set_Value (COLUMNNAME_StartTime, StartTime);
	}

	/** Get Start Time.
		@return Time started
	  */
	public Timestamp getStartTime()
	{
		return (Timestamp)get_Value(COLUMNNAME_StartTime);
	}

	/** Set HR Shift.
		@param T_HR_Shift_ID HR Shift
	*/
	public void setT_HR_Shift_ID (int T_HR_Shift_ID)
	{
		if (T_HR_Shift_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Shift_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Shift_ID, Integer.valueOf(T_HR_Shift_ID));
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

	/** Set T_HR_Shift_UU.
		@param T_HR_Shift_UU T_HR_Shift_UU
	*/
	public void setT_HR_Shift_UU (String T_HR_Shift_UU)
	{
		set_Value (COLUMNNAME_T_HR_Shift_UU, T_HR_Shift_UU);
	}

	/** Get T_HR_Shift_UU.
		@return T_HR_Shift_UU	  */
	public String getT_HR_Shift_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Shift_UU);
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

	/** Set Wait Time.
		@param WaitTime Time in minutes to wait (sleep)
	*/
	public void setWaitTime (Timestamp WaitTime)
	{
		set_Value (COLUMNNAME_WaitTime, WaitTime);
	}

	/** Get Wait Time.
		@return Time in minutes to wait (sleep)
	  */
	public Timestamp getWaitTime()
	{
		return (Timestamp)get_Value(COLUMNNAME_WaitTime);
	}
}