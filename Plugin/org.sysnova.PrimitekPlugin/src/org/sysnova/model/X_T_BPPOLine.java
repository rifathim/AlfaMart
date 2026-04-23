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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for T_BPPOLine
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="T_BPPOLine")
public class X_T_BPPOLine extends PO implements I_T_BPPOLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230523L;

    /** Standard Constructor */
    public X_T_BPPOLine (Properties ctx, int T_BPPOLine_ID, String trxName)
    {
      super (ctx, T_BPPOLine_ID, trxName);
      /** if (T_BPPOLine_ID == 0)
        {
			setT_BPPOLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BPPOLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_BPPOLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException
	{
		return (org.compiere.model.I_C_Order)MTable.get(getCtx(), org.compiere.model.I_C_Order.Table_ID)
			.getPO(getC_Order_ID(), get_TrxName());
	}

	/** Set Order.
		@param C_Order_ID Order
	*/
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1)
			set_Value (COLUMNNAME_C_Order_ID, null);
		else
			set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Date Ordered.
		@param DateOrdered Date of Order
	*/
	public void setDateOrdered (Timestamp DateOrdered)
	{
		set_Value (COLUMNNAME_DateOrdered, DateOrdered);
	}

	/** Get Date Ordered.
		@return Date of Order
	  */
	public Timestamp getDateOrdered()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateOrdered);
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

	/** Set Grand Total.
		@param GrandTotal Total amount of document
	*/
	public void setGrandTotal (BigDecimal GrandTotal)
	{
		set_Value (COLUMNNAME_GrandTotal, GrandTotal);
	}

	/** Get Grand Total.
		@return Total amount of document
	  */
	public BigDecimal getGrandTotal()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_GrandTotal);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_BPPOHeader getT_BPPOHeader() throws RuntimeException
	{
		return (I_T_BPPOHeader)MTable.get(getCtx(), I_T_BPPOHeader.Table_ID)
			.getPO(getT_BPPOHeader_ID(), get_TrxName());
	}

	/** Set BP PO History.
		@param T_BPPOHeader_ID BP PO History
	*/
	public void setT_BPPOHeader_ID (int T_BPPOHeader_ID)
	{
		if (T_BPPOHeader_ID < 1)
			set_Value (COLUMNNAME_T_BPPOHeader_ID, null);
		else
			set_Value (COLUMNNAME_T_BPPOHeader_ID, Integer.valueOf(T_BPPOHeader_ID));
	}

	/** Get BP PO History.
		@return BP PO History	  */
	public int getT_BPPOHeader_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BPPOHeader_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set PO Lines.
		@param T_BPPOLine_ID PO Lines
	*/
	public void setT_BPPOLine_ID (int T_BPPOLine_ID)
	{
		if (T_BPPOLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_BPPOLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_BPPOLine_ID, Integer.valueOf(T_BPPOLine_ID));
	}

	/** Get PO Lines.
		@return PO Lines	  */
	public int getT_BPPOLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BPPOLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BPPOLine_UU.
		@param T_BPPOLine_UU T_BPPOLine_UU
	*/
	public void setT_BPPOLine_UU (String T_BPPOLine_UU)
	{
		set_Value (COLUMNNAME_T_BPPOLine_UU, T_BPPOLine_UU);
	}

	/** Get T_BPPOLine_UU.
		@return T_BPPOLine_UU	  */
	public String getT_BPPOLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_BPPOLine_UU);
	}

	/** Set Total Lines.
		@param TotalLines Total of all document lines
	*/
	public void setTotalLines (BigDecimal TotalLines)
	{
		set_Value (COLUMNNAME_TotalLines, TotalLines);
	}

	/** Get Total Lines.
		@return Total of all document lines
	  */
	public BigDecimal getTotalLines()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalLines);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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