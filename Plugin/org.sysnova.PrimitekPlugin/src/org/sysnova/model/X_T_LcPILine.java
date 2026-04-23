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

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for T_LcPILine
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="T_LcPILine")
public class X_T_LcPILine extends PO implements I_T_LcPILine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220618L;

    /** Standard Constructor */
    public X_T_LcPILine (Properties ctx, int T_LcPILine_ID, String trxName)
    {
      super (ctx, T_LcPILine_ID, trxName);
      /** if (T_LcPILine_ID == 0)
        {
			setT_LcPILine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_LcPILine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_LcPILine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount Amount in a defined currency
	*/
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public org.compiere.model.I_C_OrderLine getC_OrderLine() throws RuntimeException
	{
		return (org.compiere.model.I_C_OrderLine)MTable.get(getCtx(), org.compiere.model.I_C_OrderLine.Table_ID)
			.getPO(getC_OrderLine_ID(), get_TrxName());
	}

	/** Set Sales Order Line.
		@param C_OrderLine_ID Sales Order Line
	*/
	public void setC_OrderLine_ID (int C_OrderLine_ID)
	{
		if (C_OrderLine_ID < 1)
			set_Value (COLUMNNAME_C_OrderLine_ID, null);
		else
			set_Value (COLUMNNAME_C_OrderLine_ID, Integer.valueOf(C_OrderLine_ID));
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

	/** Set Country of origin .
		@param Country_Of_Origin_ID Country of origin 
	*/
	public void setCountry_Of_Origin_ID (int Country_Of_Origin_ID)
	{
		if (Country_Of_Origin_ID < 1)
			set_Value (COLUMNNAME_Country_Of_Origin_ID, null);
		else
			set_Value (COLUMNNAME_Country_Of_Origin_ID, Integer.valueOf(Country_Of_Origin_ID));
	}

	/** Get Country of origin .
		@return Country of origin 	  */
	public int getCountry_Of_Origin_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Country_Of_Origin_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
	{
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_ID)
			.getPO(getC_UOM_ID(), get_TrxName());
	}

	/** Set UOM.
		@param C_UOM_ID Unit of Measure
	*/
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1)
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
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

	/** Set FOBValue.
		@param FOBValue FOBValue
	*/
	public void setFOBValue (String FOBValue)
	{
		set_Value (COLUMNNAME_FOBValue, FOBValue);
	}

	/** Get FOBValue.
		@return FOBValue	  */
	public String getFOBValue()
	{
		return (String)get_Value(COLUMNNAME_FOBValue);
	}

	/** Set Freight Amount.
		@param FreightAmt Freight Amount 
	*/
	public void setFreightAmt (BigDecimal FreightAmt)
	{
		set_Value (COLUMNNAME_FreightAmt, FreightAmt);
	}

	/** Get Freight Amount.
		@return Freight Amount 
	  */
	public BigDecimal getFreightAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FreightAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set hscode.
		@param hscode hscode
	*/
	public void sethscode (String hscode)
	{
		set_Value (COLUMNNAME_hscode, hscode);
	}

	/** Get hscode.
		@return hscode	  */
	public String gethscode()
	{
		return (String)get_Value(COLUMNNAME_hscode);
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

	/** Set Price.
		@param Price Price
	*/
	public void setPrice (BigDecimal Price)
	{
		set_Value (COLUMNNAME_Price, Price);
	}

	/** Get Price.
		@return Price
	  */
	public BigDecimal getPrice()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Price);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Ordered Quantity.
		@param QtyOrdered Ordered Quantity
	*/
	public void setQtyOrdered (BigDecimal QtyOrdered)
	{
		set_Value (COLUMNNAME_QtyOrdered, QtyOrdered);
	}

	/** Get Ordered Quantity.
		@return Ordered Quantity
	  */
	public BigDecimal getQtyOrdered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyOrdered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SKU.
		@param SKU Stock Keeping Unit
	*/
	public void setSKU (String SKU)
	{
		set_Value (COLUMNNAME_SKU, SKU);
	}

	/** Get SKU.
		@return Stock Keeping Unit
	  */
	public String getSKU()
	{
		return (String)get_Value(COLUMNNAME_SKU);
	}

	/** Set Proforma Invoice Line.
		@param T_LcPILine_ID Proforma Invoice Line
	*/
	public void setT_LcPILine_ID (int T_LcPILine_ID)
	{
		if (T_LcPILine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_LcPILine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_LcPILine_ID, Integer.valueOf(T_LcPILine_ID));
	}

	/** Get Proforma Invoice Line.
		@return Proforma Invoice Line	  */
	public int getT_LcPILine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LcPILine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_LcPILine_UU.
		@param T_LcPILine_UU T_LcPILine_UU
	*/
	public void setT_LcPILine_UU (String T_LcPILine_UU)
	{
		set_Value (COLUMNNAME_T_LcPILine_UU, T_LcPILine_UU);
	}

	/** Get T_LcPILine_UU.
		@return T_LcPILine_UU	  */
	public String getT_LcPILine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_LcPILine_UU);
	}

	public I_T_LetterOfCredit getT_LetterOfCredit() throws RuntimeException
	{
		return (I_T_LetterOfCredit)MTable.get(getCtx(), I_T_LetterOfCredit.Table_ID)
			.getPO(getT_LetterOfCredit_ID(), get_TrxName());
	}

	/** Set Letter Of Credit.
		@param T_LetterOfCredit_ID Letter Of Credit
	*/
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID)
	{
		if (T_LetterOfCredit_ID < 1)
			set_Value (COLUMNNAME_T_LetterOfCredit_ID, null);
		else
			set_Value (COLUMNNAME_T_LetterOfCredit_ID, Integer.valueOf(T_LetterOfCredit_ID));
	}

	/** Get Letter Of Credit.
		@return Letter Of Credit	  */
	public int getT_LetterOfCredit_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LetterOfCredit_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set tolerance.
		@param tolerance tolerance
	*/
	public void settolerance (BigDecimal tolerance)
	{
		set_Value (COLUMNNAME_tolerance, tolerance);
	}

	/** Get tolerance.
		@return tolerance	  */
	public BigDecimal gettolerance()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_tolerance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_ProformaInvoice getT_ProformaInvoice() throws RuntimeException
	{
		return (I_T_ProformaInvoice)MTable.get(getCtx(), I_T_ProformaInvoice.Table_ID)
			.getPO(getT_ProformaInvoice_ID(), get_TrxName());
	}

	/** Set Proforma Invoice.
		@param T_ProformaInvoice_ID Proforma Invoice
	*/
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1)
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, null);
		else
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/** Get Proforma Invoice.
		@return Proforma Invoice	  */
	public int getT_ProformaInvoice_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_ProformaInvoiceLine getT_ProformaInvoiceLine() throws RuntimeException
	{
		return (I_T_ProformaInvoiceLine)MTable.get(getCtx(), I_T_ProformaInvoiceLine.Table_ID)
			.getPO(getT_ProformaInvoiceLine_ID(), get_TrxName());
	}

	/** Set T_ProformaInvoiceLine.
		@param T_ProformaInvoiceLine_ID T_ProformaInvoiceLine
	*/
	public void setT_ProformaInvoiceLine_ID (int T_ProformaInvoiceLine_ID)
	{
		if (T_ProformaInvoiceLine_ID < 1)
			set_Value (COLUMNNAME_T_ProformaInvoiceLine_ID, null);
		else
			set_Value (COLUMNNAME_T_ProformaInvoiceLine_ID, Integer.valueOf(T_ProformaInvoiceLine_ID));
	}

	/** Get T_ProformaInvoiceLine.
		@return T_ProformaInvoiceLine	  */
	public int getT_ProformaInvoiceLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoiceLine_ID);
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