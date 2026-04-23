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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_SD_AdjustmentLine
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_SD_AdjustmentLine")
public class X_T_SD_AdjustmentLine extends PO implements I_T_SD_AdjustmentLine, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250127L;

    /** Standard Constructor */
    public X_T_SD_AdjustmentLine (Properties ctx, int T_SD_AdjustmentLine_ID, String trxName)
    {
      super (ctx, T_SD_AdjustmentLine_ID, trxName);
      /** if (T_SD_AdjustmentLine_ID == 0)
        {
			setT_SD_AdjustmentLine_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_AdjustmentLine (Properties ctx, int T_SD_AdjustmentLine_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_SD_AdjustmentLine_ID, trxName, virtualColumns);
      /** if (T_SD_AdjustmentLine_ID == 0)
        {
			setT_SD_AdjustmentLine_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_AdjustmentLine (Properties ctx, String T_SD_AdjustmentLine_UU, String trxName)
    {
      super (ctx, T_SD_AdjustmentLine_UU, trxName);
      /** if (T_SD_AdjustmentLine_UU == null)
        {
			setT_SD_AdjustmentLine_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_AdjustmentLine (Properties ctx, String T_SD_AdjustmentLine_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_SD_AdjustmentLine_UU, trxName, virtualColumns);
      /** if (T_SD_AdjustmentLine_UU == null)
        {
			setT_SD_AdjustmentLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_SD_AdjustmentLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_SD_AdjustmentLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Invoice getC_Invoice() throws RuntimeException
	{
		return (org.compiere.model.I_C_Invoice)MTable.get(getCtx(), org.compiere.model.I_C_Invoice.Table_ID)
			.getPO(getC_Invoice_ID(), get_TrxName());
	}

	/** Set Invoice.
		@param C_Invoice_ID Invoice Identifier
	*/
	public void setC_Invoice_ID (int C_Invoice_ID)
	{
		if (C_Invoice_ID < 1)
			set_Value (COLUMNNAME_C_Invoice_ID, null);
		else
			set_Value (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
	}

	/** Get Invoice.
		@return Invoice Identifier
	  */
	public int getC_Invoice_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Invoice_ID);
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

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
	{
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_ID)
			.getPO(getM_Product_ID(), get_TrxName());
	}

	/** Set Product.
		@param M_Product_ID Product, Service, Item
	*/
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1)
			set_Value (COLUMNNAME_M_Product_ID, null);
		else
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set T_SD_AdjustmentLine.
		@param T_SD_AdjustmentLine_ID T_SD_AdjustmentLine
	*/
	public void setT_SD_AdjustmentLine_ID (int T_SD_AdjustmentLine_ID)
	{
		if (T_SD_AdjustmentLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_SD_AdjustmentLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_SD_AdjustmentLine_ID, Integer.valueOf(T_SD_AdjustmentLine_ID));
	}

	/** Get T_SD_AdjustmentLine.
		@return T_SD_AdjustmentLine	  */
	public int getT_SD_AdjustmentLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SD_AdjustmentLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_SD_AdjustmentLine_UU.
		@param T_SD_AdjustmentLine_UU T_SD_AdjustmentLine_UU
	*/
	public void setT_SD_AdjustmentLine_UU (String T_SD_AdjustmentLine_UU)
	{
		set_Value (COLUMNNAME_T_SD_AdjustmentLine_UU, T_SD_AdjustmentLine_UU);
	}

	/** Get T_SD_AdjustmentLine_UU.
		@return T_SD_AdjustmentLine_UU	  */
	public String getT_SD_AdjustmentLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_SD_AdjustmentLine_UU);
	}

	public I_T_SD_Adjustment getT_SD_Adjustment() throws RuntimeException
	{
		return (I_T_SD_Adjustment)MTable.get(getCtx(), I_T_SD_Adjustment.Table_ID)
			.getPO(getT_SD_Adjustment_ID(), get_TrxName());
	}

	/** Set Application for adjustment of SD.
		@param T_SD_Adjustment_ID Application for adjustment of SD
	*/
	public void setT_SD_Adjustment_ID (int T_SD_Adjustment_ID)
	{
		if (T_SD_Adjustment_ID < 1)
			set_Value (COLUMNNAME_T_SD_Adjustment_ID, null);
		else
			set_Value (COLUMNNAME_T_SD_Adjustment_ID, Integer.valueOf(T_SD_Adjustment_ID));
	}

	/** Get Application for adjustment of SD.
		@return Application for adjustment of SD	  */
	public int getT_SD_Adjustment_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SD_Adjustment_ID);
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