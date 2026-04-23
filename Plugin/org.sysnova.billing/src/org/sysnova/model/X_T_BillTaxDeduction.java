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

/** Generated Model for T_BillTaxDeduction
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BillTaxDeduction extends PO implements I_T_BillTaxDeduction, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241201L;

    /** Standard Constructor */
    public X_T_BillTaxDeduction (Properties ctx, int T_BillTaxDeduction_ID, String trxName)
    {
      super (ctx, T_BillTaxDeduction_ID, trxName);
      /** if (T_BillTaxDeduction_ID == 0)
        {
			setT_BillTaxDeduction_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BillTaxDeduction (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BillTaxDeduction[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Charge getC_Charge() throws RuntimeException
    {
		return (org.compiere.model.I_C_Charge)MTable.get(getCtx(), org.compiere.model.I_C_Charge.Table_Name)
			.getPO(getC_Charge_ID(), get_TrxName());	}

	/** Set Charge.
		@param C_Charge_ID 
		Additional document charges
	  */
	public void setC_Charge_ID (int C_Charge_ID)
	{
		if (C_Charge_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Charge_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Charge_ID, Integer.valueOf(C_Charge_ID));
	}

	/** Get Charge.
		@return Additional document charges
	  */
	public int getC_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Charge_ID);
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

	/** Set Invoiced Amount.
		@param InvoicedAmt 
		The amount invoiced
	  */
	public void setInvoicedAmt (BigDecimal InvoicedAmt)
	{
		set_ValueNoCheck (COLUMNNAME_InvoicedAmt, InvoicedAmt);
	}

	/** Get Invoiced Amount.
		@return The amount invoiced
	  */
	public BigDecimal getInvoicedAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InvoicedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getM_Product_ID(), get_TrxName());	}

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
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
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Rate.
		@param Rate 
		Rate or Tax or Exchange
	  */
	public void setRate (BigDecimal Rate)
	{
		set_Value (COLUMNNAME_Rate, Rate);
	}

	/** Get Rate.
		@return Rate or Tax or Exchange
	  */
	public BigDecimal getRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Rate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Tax Section.
		@param tax_section Tax Section	  */
	public void settax_section (String tax_section)
	{
		set_ValueNoCheck (COLUMNNAME_tax_section, tax_section);
	}

	/** Get Tax Section.
		@return Tax Section	  */
	public String gettax_section () 
	{
		return (String)get_Value(COLUMNNAME_tax_section);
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

	/** Set T_BillTaxDeduction.
		@param T_BillTaxDeduction_ID T_BillTaxDeduction	  */
	public void setT_BillTaxDeduction_ID (int T_BillTaxDeduction_ID)
	{
		if (T_BillTaxDeduction_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BillTaxDeduction_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BillTaxDeduction_ID, Integer.valueOf(T_BillTaxDeduction_ID));
	}

	/** Get T_BillTaxDeduction.
		@return T_BillTaxDeduction	  */
	public int getT_BillTaxDeduction_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BillTaxDeduction_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BillTaxDeduction_UU.
		@param T_BillTaxDeduction_UU T_BillTaxDeduction_UU	  */
	public void setT_BillTaxDeduction_UU (String T_BillTaxDeduction_UU)
	{
		set_Value (COLUMNNAME_T_BillTaxDeduction_UU, T_BillTaxDeduction_UU);
	}

	/** Get T_BillTaxDeduction_UU.
		@return T_BillTaxDeduction_UU	  */
	public String getT_BillTaxDeduction_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BillTaxDeduction_UU);
	}

	public I_T_TDS getT_TDS() throws RuntimeException
    {
		return (I_T_TDS)MTable.get(getCtx(), I_T_TDS.Table_Name)
			.getPO(getT_TDS_ID(), get_TrxName());	}

	/** Set T_TDS.
		@param T_TDS_ID T_TDS	  */
	public void setT_TDS_ID (int T_TDS_ID)
	{
		if (T_TDS_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_TDS_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}

	/** Get T_TDS.
		@return T_TDS	  */
	public int getT_TDS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Vat Amount.
		@param VatAmt Vat Amount	  */
	public void setVatAmt (BigDecimal VatAmt)
	{
		set_Value (COLUMNNAME_VatAmt, VatAmt);
	}

	/** Get Vat Amount.
		@return Vat Amount	  */
	public BigDecimal getVatAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VatAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getvat_product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getvat_product_ID(), get_TrxName());	}

	/** Set VAT Product ID.
		@param vat_product_ID VAT Product ID	  */
	public void setvat_product_ID (int vat_product_ID)
	{
		if (vat_product_ID < 1) 
			set_Value (COLUMNNAME_vat_product_ID, null);
		else 
			set_Value (COLUMNNAME_vat_product_ID, Integer.valueOf(vat_product_ID));
	}

	/** Get VAT Product ID.
		@return VAT Product ID	  */
	public int getvat_product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_vat_product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set VAT Rate.
		@param VAT_Rate 
		VAT_Rate
	  */
	public void setVAT_Rate (BigDecimal VAT_Rate)
	{
		set_Value (COLUMNNAME_VAT_Rate, VAT_Rate);
	}

	/** Get VAT Rate.
		@return VAT_Rate
	  */
	public BigDecimal getVAT_Rate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VAT_Rate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//
	/** Set Sales Order Line.
	@param C_OrderLine_ID Sales Order Line
	*/
	public void setC_OrderLine_ID (int C_OrderLine_ID)
	{
		if (C_OrderLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_C_OrderLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_C_OrderLine_ID, Integer.valueOf(C_OrderLine_ID));
	}
	
	/** Get Sales Order Line.
		@return Sales Order Line
	  */
	public int getC_OrderLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_OrderLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//


}