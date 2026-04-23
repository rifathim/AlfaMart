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

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for LT_Retest_History
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="LT_Retest_History")
public class X_LT_Retest_History extends PO implements I_LT_Retest_History, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230413L;

    /** Standard Constructor */
    public X_LT_Retest_History (Properties ctx, int LT_Retest_History_ID, String trxName)
    {
      super (ctx, LT_Retest_History_ID, trxName);
      /** if (LT_Retest_History_ID == 0)
        {
			setLT_Retest_History_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_LT_Retest_History (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_LT_Retest_History[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	public I_LT_Analysis getLT_Analysis() throws RuntimeException
	{
		return (I_LT_Analysis)MTable.get(getCtx(), I_LT_Analysis.Table_ID)
			.getPO(getLT_Analysis_ID(), get_TrxName());
	}

	/** Set LT_Analysis.
		@param LT_Analysis_ID LT_Analysis
	*/
	public void setLT_Analysis_ID (int LT_Analysis_ID)
	{
		if (LT_Analysis_ID < 1)
			set_Value (COLUMNNAME_LT_Analysis_ID, null);
		else
			set_Value (COLUMNNAME_LT_Analysis_ID, Integer.valueOf(LT_Analysis_ID));
	}

	/** Get LT_Analysis.
		@return LT_Analysis	  */
	public int getLT_Analysis_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Analysis_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Retest History.
		@param LT_Retest_History_ID Retest History
	*/
	public void setLT_Retest_History_ID (int LT_Retest_History_ID)
	{
		if (LT_Retest_History_ID < 1)
			set_ValueNoCheck (COLUMNNAME_LT_Retest_History_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_LT_Retest_History_ID, Integer.valueOf(LT_Retest_History_ID));
	}

	/** Get Retest History.
		@return Retest History	  */
	public int getLT_Retest_History_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Retest_History_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LT_Retest_History_UU.
		@param LT_Retest_History_UU LT_Retest_History_UU
	*/
	public void setLT_Retest_History_UU (String LT_Retest_History_UU)
	{
		set_Value (COLUMNNAME_LT_Retest_History_UU, LT_Retest_History_UU);
	}

	/** Get LT_Retest_History_UU.
		@return LT_Retest_History_UU	  */
	public String getLT_Retest_History_UU()
	{
		return (String)get_Value(COLUMNNAME_LT_Retest_History_UU);
	}

	public I_LT_Retest getLT_Retest() throws RuntimeException
	{
		return (I_LT_Retest)MTable.get(getCtx(), I_LT_Retest.Table_ID)
			.getPO(getLT_Retest_ID(), get_TrxName());
	}

	/** Set Retest.
		@param LT_Retest_ID Retest
	*/
	public void setLT_Retest_ID (int LT_Retest_ID)
	{
		if (LT_Retest_ID < 1)
			set_Value (COLUMNNAME_LT_Retest_ID, null);
		else
			set_Value (COLUMNNAME_LT_Retest_ID, Integer.valueOf(LT_Retest_ID));
	}

	/** Get Retest.
		@return Retest	  */
	public int getLT_Retest_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Retest_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_LT_SampleRegistration getLT_SampleRegistration() throws RuntimeException
	{
		return (I_LT_SampleRegistration)MTable.get(getCtx(), I_LT_SampleRegistration.Table_ID)
			.getPO(getLT_SampleRegistration_ID(), get_TrxName());
	}

	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration
	*/
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1)
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, null);
		else
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, Integer.valueOf(LT_SampleRegistration_ID));
	}

	/** Get LT_SampleRegistration.
		@return LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_SampleRegistration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set retestDate.
		@param retestDate retestDate
	*/
	public void setretestDate (Timestamp retestDate)
	{
		set_Value (COLUMNNAME_retestDate, retestDate);
	}

	/** Get retestDate.
		@return retestDate	  */
	public Timestamp getretestDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_retestDate);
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