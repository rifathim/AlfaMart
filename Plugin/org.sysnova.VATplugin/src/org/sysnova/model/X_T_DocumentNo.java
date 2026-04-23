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
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_DocumentNo
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_DocumentNo")
public class X_T_DocumentNo extends PO implements I_T_DocumentNo, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241116L;

    /** Standard Constructor */
    public X_T_DocumentNo (Properties ctx, int T_DocumentNo_ID, String trxName)
    {
      super (ctx, T_DocumentNo_ID, trxName);
      /** if (T_DocumentNo_ID == 0)
        {
			setT_DocumentNo_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_DocumentNo (Properties ctx, int T_DocumentNo_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_DocumentNo_ID, trxName, virtualColumns);
      /** if (T_DocumentNo_ID == 0)
        {
			setT_DocumentNo_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_DocumentNo (Properties ctx, String T_DocumentNo_UU, String trxName)
    {
      super (ctx, T_DocumentNo_UU, trxName);
      /** if (T_DocumentNo_UU == null)
        {
			setT_DocumentNo_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_DocumentNo (Properties ctx, String T_DocumentNo_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_DocumentNo_UU, trxName, virtualColumns);
      /** if (T_DocumentNo_UU == null)
        {
			setT_DocumentNo_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_DocumentNo (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_DocumentNo[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
	{
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_ID)
			.getPO(getC_DocType_ID(), get_TrxName());
	}

	/** Set Document Type.
		@param C_DocType_ID Document type or rules
	*/
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0)
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Year.
		@param CalendarYear Calendar Year
	*/
	public void setCalendarYear (int CalendarYear)
	{
		set_Value (COLUMNNAME_CalendarYear, Integer.valueOf(CalendarYear));
	}

	/** Get Year.
		@return Calendar Year
	  */
	public int getCalendarYear()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CalendarYear);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Current Next.
		@param CurrentNext The next number to be used
	*/
	public void setCurrentNext (int CurrentNext)
	{
		set_Value (COLUMNNAME_CurrentNext, Integer.valueOf(CurrentNext));
	}

	/** Get Current Next.
		@return The next number to be used
	  */
	public int getCurrentNext()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CurrentNext);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	public org.compiere.model.I_M_Warehouse getM_Warehouse() throws RuntimeException
	{
		return (org.compiere.model.I_M_Warehouse)MTable.get(getCtx(), org.compiere.model.I_M_Warehouse.Table_ID)
			.getPO(getM_Warehouse_ID(), get_TrxName());
	}

	/** Set Depot/Branch.
		@param M_Warehouse_ID Storage Warehouse and Service Point
	*/
	public void setM_Warehouse_ID (int M_Warehouse_ID)
	{
		if (M_Warehouse_ID < 1)
			set_Value (COLUMNNAME_M_Warehouse_ID, null);
		else
			set_Value (COLUMNNAME_M_Warehouse_ID, Integer.valueOf(M_Warehouse_ID));
	}

	/** Get Depot/Branch.
		@return Storage Warehouse and Service Point
	  */
	public int getM_Warehouse_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Warehouse_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DocumentNo.
		@param T_DocumentNo_ID T_DocumentNo
	*/
	public void setT_DocumentNo_ID (int T_DocumentNo_ID)
	{
		if (T_DocumentNo_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_DocumentNo_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_DocumentNo_ID, Integer.valueOf(T_DocumentNo_ID));
	}

	/** Get T_DocumentNo.
		@return T_DocumentNo	  */
	public int getT_DocumentNo_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DocumentNo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DocumentNo_UU.
		@param T_DocumentNo_UU T_DocumentNo_UU
	*/
	public void setT_DocumentNo_UU (String T_DocumentNo_UU)
	{
		set_Value (COLUMNNAME_T_DocumentNo_UU, T_DocumentNo_UU);
	}

	/** Get T_DocumentNo_UU.
		@return T_DocumentNo_UU	  */
	public String getT_DocumentNo_UU()
	{
		return (String)get_Value(COLUMNNAME_T_DocumentNo_UU);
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