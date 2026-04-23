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

/** Generated Model for T_IOCLine
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_IOCLine")
public class X_T_IOCLine extends PO implements I_T_IOCLine, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241106L;

    /** Standard Constructor */
    public X_T_IOCLine (Properties ctx, int T_IOCLine_ID, String trxName)
    {
      super (ctx, T_IOCLine_ID, trxName);
      /** if (T_IOCLine_ID == 0)
        {
			setT_IOCLine_ID (0);
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOCLine (Properties ctx, int T_IOCLine_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_IOCLine_ID, trxName, virtualColumns);
      /** if (T_IOCLine_ID == 0)
        {
			setT_IOCLine_ID (0);
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOCLine (Properties ctx, String T_IOCLine_UU, String trxName)
    {
      super (ctx, T_IOCLine_UU, trxName);
      /** if (T_IOCLine_UU == null)
        {
			setT_IOCLine_ID (0);
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_IOCLine (Properties ctx, String T_IOCLine_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_IOCLine_UU, trxName, virtualColumns);
      /** if (T_IOCLine_UU == null)
        {
			setT_IOCLine_ID (0);
			setT_IOC_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_IOCLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_IOCLine[")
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

	/** Consumption = C */
	public static final String IOCLINETYPE_Consumption = "C";
	/** Value Addition Expenses = V */
	public static final String IOCLINETYPE_ValueAdditionExpenses = "V";
	/** Set IOCLIneType.
		@param IOCLIneType IOCLIneType
	*/
	public void setIOCLIneType (String IOCLIneType)
	{

		set_Value (COLUMNNAME_IOCLIneType, IOCLIneType);
	}

	/** Get IOCLIneType.
		@return IOCLIneType	  */
	public String getIOCLIneType()
	{
		return (String)get_Value(COLUMNNAME_IOCLIneType);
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

	/** Set Percent.
		@param Percent Percentage
	*/
	public void setPercent (BigDecimal Percent)
	{
		set_Value (COLUMNNAME_Percent, Percent);
	}

	/** Get Percent.
		@return Percentage
	  */
	public BigDecimal getPercent()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Unit Price.
		@param PriceActual Actual Price 
	*/
	public void setPriceActual (BigDecimal PriceActual)
	{
		set_Value (COLUMNNAME_PriceActual, PriceActual);
	}

	/** Get Unit Price.
		@return Actual Price 
	  */
	public BigDecimal getPriceActual()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PriceActual);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Price.
		@param PriceEntered Price Entered - the price based on the selected/base UoM
	*/
	public void setPriceEntered (BigDecimal PriceEntered)
	{
		set_Value (COLUMNNAME_PriceEntered, PriceEntered);
	}

	/** Get Price.
		@return Price Entered - the price based on the selected/base UoM
	  */
	public BigDecimal getPriceEntered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PriceEntered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set QtyWastage.
		@param QtyWastage QtyWastage
	*/
	public void setQtyWastage (BigDecimal QtyWastage)
	{
		set_Value (COLUMNNAME_QtyWastage, QtyWastage);
	}

	/** Get QtyWastage.
		@return QtyWastage	  */
	public BigDecimal getQtyWastage()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyWastage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_IOCLine.
		@param T_IOCLine_ID T_IOCLine
	*/
	public void setT_IOCLine_ID (int T_IOCLine_ID)
	{
		if (T_IOCLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_IOCLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_IOCLine_ID, Integer.valueOf(T_IOCLine_ID));
	}

	/** Get T_IOCLine.
		@return T_IOCLine	  */
	public int getT_IOCLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_IOCLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_IOCLine_UU.
		@param T_IOCLine_UU T_IOCLine_UU
	*/
	public void setT_IOCLine_UU (String T_IOCLine_UU)
	{
		set_Value (COLUMNNAME_T_IOCLine_UU, T_IOCLine_UU);
	}

	/** Get T_IOCLine_UU.
		@return T_IOCLine_UU	  */
	public String getT_IOCLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_IOCLine_UU);
	}

	public I_T_IOC getT_IOC() throws RuntimeException
	{
		return (I_T_IOC)MTable.get(getCtx(), I_T_IOC.Table_ID)
			.getPO(getT_IOC_ID(), get_TrxName());
	}

	/** Set T_IOC.
		@param T_IOC_ID T_IOC
	*/
	public void setT_IOC_ID (int T_IOC_ID)
	{
		if (T_IOC_ID < 1)
			set_Value (COLUMNNAME_T_IOC_ID, null);
		else
			set_Value (COLUMNNAME_T_IOC_ID, Integer.valueOf(T_IOC_ID));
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

	/** Set Total Quantity.
		@param TotalQty Total Quantity
	*/
	public void setTotalQty (BigDecimal TotalQty)
	{
		set_Value (COLUMNNAME_TotalQty, TotalQty);
	}

	/** Get Total Quantity.
		@return Total Quantity
	  */
	public BigDecimal getTotalQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalQty);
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

}