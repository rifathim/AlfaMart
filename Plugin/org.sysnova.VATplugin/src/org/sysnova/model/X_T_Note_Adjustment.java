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
package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_Note_Adjustment
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_Note_Adjustment")
public class X_T_Note_Adjustment extends PO implements I_T_Note_Adjustment, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241223L;

    /** Standard Constructor */
    public X_T_Note_Adjustment (Properties ctx, int T_Note_Adjustment_ID, String trxName)
    {
      super (ctx, T_Note_Adjustment_ID, trxName);
      /** if (T_Note_Adjustment_ID == 0)
        {
			setT_Note_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_Adjustment (Properties ctx, int T_Note_Adjustment_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Note_Adjustment_ID, trxName, virtualColumns);
      /** if (T_Note_Adjustment_ID == 0)
        {
			setT_Note_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_Adjustment (Properties ctx, String T_Note_Adjustment_UU, String trxName)
    {
      super (ctx, T_Note_Adjustment_UU, trxName);
      /** if (T_Note_Adjustment_UU == null)
        {
			setT_Note_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_Adjustment (Properties ctx, String T_Note_Adjustment_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Note_Adjustment_UU, trxName, virtualColumns);
      /** if (T_Note_Adjustment_UU == null)
        {
			setT_Note_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Note_Adjustment (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_Note_Adjustment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getC_Period_ID(), get_TrxName());
	}

	/** Set Period.
		@param C_Period_ID Period of the Calendar
	*/
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1)
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Monthend Note Adjustment Process.
		@param T_Note_Adjustment_ID Monthend Note Adjustment Process
	*/
	public void setT_Note_Adjustment_ID (int T_Note_Adjustment_ID)
	{
		if (T_Note_Adjustment_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_Note_Adjustment_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_Note_Adjustment_ID, Integer.valueOf(T_Note_Adjustment_ID));
	}

	/** Get Monthend Note Adjustment Process.
		@return Monthend Note Adjustment Process	  */
	public int getT_Note_Adjustment_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Note_Adjustment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Note_Adjustment_UU.
		@param T_Note_Adjustment_UU T_Note_Adjustment_UU
	*/
	public void setT_Note_Adjustment_UU (String T_Note_Adjustment_UU)
	{
		set_Value (COLUMNNAME_T_Note_Adjustment_UU, T_Note_Adjustment_UU);
	}

	/** Get T_Note_Adjustment_UU.
		@return T_Note_Adjustment_UU	  */
	public String getT_Note_Adjustment_UU()
	{
		return (String)get_Value(COLUMNNAME_T_Note_Adjustment_UU);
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