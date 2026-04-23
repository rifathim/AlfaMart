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
import org.compiere.util.Env;
import org.compiere.model.*;
/** Generated Model for T_InvoiceCorrection
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_InvoiceCorrection extends PO implements I_T_InvoiceCorrection, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241202L;

    /** Standard Constructor */
    public X_T_InvoiceCorrection (Properties ctx, int T_InvoiceCorrection_ID, String trxName)
    {
      super (ctx, T_InvoiceCorrection_ID, trxName);
      /** if (T_InvoiceCorrection_ID == 0)
        {
			setT_InvoiceCorrection_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_InvoiceCorrection (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_InvoiceCorrection[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Addition Amount.
		@param add_amt Addition Amount	  */
	public void setadd_amt (BigDecimal add_amt)
	{
		set_Value (COLUMNNAME_add_amt, add_amt);
	}

	/** Get Addition Amount.
		@return Addition Amount	  */
	public BigDecimal getadd_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_add_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getadd_prod() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getadd_prod_ID(), get_TrxName());	}

	/** Set Addition Service Product.
		@param add_prod_ID Addition Service Product	  */
	public void setadd_prod_ID (int add_prod_ID)
	{
		if (add_prod_ID < 1) 
			set_Value (COLUMNNAME_add_prod_ID, null);
		else 
			set_Value (COLUMNNAME_add_prod_ID, Integer.valueOf(add_prod_ID));
	}

	/** Get Addition Service Product.
		@return Addition Service Product	  */
	public int getadd_prod_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_add_prod_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Invoice getC_Invoice() throws RuntimeException
    {
		return (org.compiere.model.I_C_Invoice)MTable.get(getCtx(), org.compiere.model.I_C_Invoice.Table_Name)
			.getPO(getC_Invoice_ID(), get_TrxName());	}

	/** Set Invoice.
		@param C_Invoice_ID 
		Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID)
	{
		if (C_Invoice_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
	}

	/** Get Invoice.
		@return Invoice Identifier
	  */
	public int getC_Invoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Invoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_InvoiceLine getC_InvoiceLine() throws RuntimeException
    {
		return (org.compiere.model.I_C_InvoiceLine)MTable.get(getCtx(), org.compiere.model.I_C_InvoiceLine.Table_Name)
			.getPO(getC_InvoiceLine_ID(), get_TrxName());	}

	/** Set Invoice Line.
		@param C_InvoiceLine_ID 
		Invoice Detail Line
	  */
	public void setC_InvoiceLine_ID (int C_InvoiceLine_ID)
	{
		if (C_InvoiceLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_InvoiceLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_InvoiceLine_ID, Integer.valueOf(C_InvoiceLine_ID));
	}

	/** Get Invoice Line.
		@return Invoice Detail Line
	  */
	public int getC_InvoiceLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_InvoiceLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Deduction Amount.
		@param deduct_amt Deduction Amount	  */
	public void setdeduct_amt (BigDecimal deduct_amt)
	{
		set_Value (COLUMNNAME_deduct_amt, deduct_amt);
	}

	/** Get Deduction Amount.
		@return Deduction Amount	  */
	public BigDecimal getdeduct_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_deduct_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getdeduct_prod() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getdeduct_prod_ID(), get_TrxName());	}

	/** Set Deduction Service Product.
		@param deduct_prod_ID Deduction Service Product	  */
	public void setdeduct_prod_ID (int deduct_prod_ID)
	{
		if (deduct_prod_ID < 1) 
			set_Value (COLUMNNAME_deduct_prod_ID, null);
		else 
			set_Value (COLUMNNAME_deduct_prod_ID, Integer.valueOf(deduct_prod_ID));
	}

	/** Get Deduction Service Product.
		@return Deduction Service Product	  */
	public int getdeduct_prod_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_deduct_prod_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Line Amount.
		@param LineNetAmt 
		Line Extended Amount (Quantity * Actual Price) without Freight and Charges
	  */
	public void setLineNetAmt (BigDecimal LineNetAmt)
	{
		set_ValueNoCheck (COLUMNNAME_LineNetAmt, LineNetAmt);
	}

	/** Get Line Amount.
		@return Line Extended Amount (Quantity * Actual Price) without Freight and Charges
	  */
	public BigDecimal getLineNetAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LineNetAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_Bill_Checking getT_Bill_Checking() throws RuntimeException
    {
		return (I_T_Bill_Checking)MTable.get(getCtx(), I_T_Bill_Checking.Table_Name)
			.getPO(getT_Bill_Checking_ID(), get_TrxName());	}

	/** Set T_Bill_Checking.
		@param T_Bill_Checking_ID T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID)
	{
		if (T_Bill_Checking_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Bill_Checking_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Bill_Checking_ID, Integer.valueOf(T_Bill_Checking_ID));
	}

	/** Get T_Bill_Checking.
		@return T_Bill_Checking	  */
	public int getT_Bill_Checking_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Bill_Checking_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_InvoiceCorrection.
		@param T_InvoiceCorrection_ID T_InvoiceCorrection	  */
	public void setT_InvoiceCorrection_ID (int T_InvoiceCorrection_ID)
	{
		if (T_InvoiceCorrection_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_InvoiceCorrection_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_InvoiceCorrection_ID, Integer.valueOf(T_InvoiceCorrection_ID));
	}

	/** Get T_InvoiceCorrection.
		@return T_InvoiceCorrection	  */
	public int getT_InvoiceCorrection_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_InvoiceCorrection_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_InvoiceCorrection_UU.
		@param T_InvoiceCorrection_UU T_InvoiceCorrection_UU	  */
	public void setT_InvoiceCorrection_UU (String T_InvoiceCorrection_UU)
	{
		set_Value (COLUMNNAME_T_InvoiceCorrection_UU, T_InvoiceCorrection_UU);
	}

	/** Get T_InvoiceCorrection_UU.
		@return T_InvoiceCorrection_UU	  */
	public String getT_InvoiceCorrection_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_InvoiceCorrection_UU);
	}
}