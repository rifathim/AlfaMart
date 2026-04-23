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

/** Generated Model for T_IOC
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_IOC")
public class X_T_IOC extends PO implements I_T_IOC, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241106L;

    /** Standard Constructor */
    public X_T_IOC (Properties ctx, int T_IOC_ID, String trxName)
    {
      super (ctx, T_IOC_ID, trxName);
      /** if (T_IOC_ID == 0)
        {
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOC (Properties ctx, int T_IOC_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_IOC_ID, trxName, virtualColumns);
      /** if (T_IOC_ID == 0)
        {
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOC (Properties ctx, String T_IOC_UU, String trxName)
    {
      super (ctx, T_IOC_UU, trxName);
      /** if (T_IOC_UU == null)
        {
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOC (Properties ctx, String T_IOC_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_IOC_UU, trxName, virtualColumns);
      /** if (T_IOC_UU == null)
        {
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_IOC (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_IOC[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	public I_T_HSCode getCustomsTariffNumber() throws RuntimeException
	{
		return (I_T_HSCode)MTable.get(getCtx(), I_T_HSCode.Table_ID)
			.getPO(getCustomsTariffNumber_ID(), get_TrxName());
	}

	/** Set HS / Service Code.
		@param CustomsTariffNumber_ID Customs Tariff Number, usually the HS-Code
	*/
	public void setCustomsTariffNumber_ID (int CustomsTariffNumber_ID)
	{
		if (CustomsTariffNumber_ID < 1)
			set_Value (COLUMNNAME_CustomsTariffNumber_ID, null);
		else
			set_Value (COLUMNNAME_CustomsTariffNumber_ID, Integer.valueOf(CustomsTariffNumber_ID));
	}

	/** Get HS / Service Code.
		@return Customs Tariff Number, usually the HS-Code
	  */
	public int getCustomsTariffNumber_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CustomsTariffNumber_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	public org.eevolution.model.I_PP_Product_BOM getPP_Product_BOM() throws RuntimeException
	{
		return (org.eevolution.model.I_PP_Product_BOM)MTable.get(getCtx(), org.eevolution.model.I_PP_Product_BOM.Table_ID)
			.getPO(getPP_Product_BOM_ID(), get_TrxName());
	}

	/** Set BOM &amp; Formula.
		@param PP_Product_BOM_ID BOM &amp; Formula
	*/
	public void setPP_Product_BOM_ID (int PP_Product_BOM_ID)
	{
		if (PP_Product_BOM_ID < 1)
			set_Value (COLUMNNAME_PP_Product_BOM_ID, null);
		else
			set_Value (COLUMNNAME_PP_Product_BOM_ID, Integer.valueOf(PP_Product_BOM_ID));
	}

	/** Get BOM &amp; Formula.
		@return BOM &amp; Formula
	  */
	public int getPP_Product_BOM_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PP_Product_BOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_IOC.
		@param T_IOC_ID T_IOC
	*/
	public void setT_IOC_ID (int T_IOC_ID)
	{
		if (T_IOC_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_IOC_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_IOC_ID, Integer.valueOf(T_IOC_ID));
	}

	/** Get T_IOC.
		@return T_IOC	  */
	public int getT_IOC_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_IOC_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_IOC_UU.
		@param T_IOC_UU T_IOC_UU
	*/
	public void setT_IOC_UU (String T_IOC_UU)
	{
		set_Value (COLUMNNAME_T_IOC_UU, T_IOC_UU);
	}

	/** Get T_IOC_UU.
		@return T_IOC_UU	  */
	public String getT_IOC_UU()
	{
		return (String)get_Value(COLUMNNAME_T_IOC_UU);
	}

	/** Set Total Amount.
		@param TotalAmt Total Amount
	*/
	public void setTotalAmt (BigDecimal TotalAmt)
	{
		set_Value (COLUMNNAME_TotalAmt, TotalAmt);
	}

	/** Get Total Amount.
		@return Total Amount
	  */
	public BigDecimal getTotalAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Valid from.
		@param ValidFrom Valid from including this date (first day)
	*/
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom()
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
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
	

	/** Set First Sale.
		@param FirstSale Date of First Sale
	*/
	public void setFirstSale (Timestamp FirstSale)
	{
		set_Value (COLUMNNAME_FirstSale, FirstSale);
	}

	/** Get First Sale.
		@return Date of First Sale
	  */
	public Timestamp getFirstSale()
	{
		return (Timestamp)get_Value(COLUMNNAME_FirstSale);
	}	

	/** Set Total Price.
		@param TotalPrice Total Price
	*/
	public void setTotalPrice (BigDecimal TotalPrice)
	{
		set_Value (COLUMNNAME_TotalPrice, TotalPrice);
	}

	/** Get Total Price.
		@return Total Price	  */
	public BigDecimal getTotalPrice()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalPrice);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Total Price.
	@param TotalConsPrice Total Price
	*/
	public void setTotalConsPrice (BigDecimal TotalConsPrice)
	{
		set_Value (COLUMNNAME_TotalConsPrice, TotalConsPrice);
	}
	
	/** Get Total Price.
		@return Total Price	  */
	public BigDecimal getTotalConsPrice()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalConsPrice);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

}