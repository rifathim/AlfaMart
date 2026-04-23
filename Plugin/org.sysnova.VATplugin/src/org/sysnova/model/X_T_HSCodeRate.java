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

/** Generated Model for T_HSCodeRate
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_HSCodeRate")
public class X_T_HSCodeRate extends PO implements I_T_HSCodeRate, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241105L;

    /** Standard Constructor */
    public X_T_HSCodeRate (Properties ctx, int T_HSCodeRate_ID, String trxName)
    {
      super (ctx, T_HSCodeRate_ID, trxName);
      /** if (T_HSCodeRate_ID == 0)
        {
			setIsTariff (false);
// N
			setIsVDS (false);
// N
			setT_HSCodeRate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HSCodeRate (Properties ctx, int T_HSCodeRate_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HSCodeRate_ID, trxName, virtualColumns);
      /** if (T_HSCodeRate_ID == 0)
        {
			setIsTariff (false);
// N
			setIsVDS (false);
// N
			setT_HSCodeRate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HSCodeRate (Properties ctx, String T_HSCodeRate_UU, String trxName)
    {
      super (ctx, T_HSCodeRate_UU, trxName);
      /** if (T_HSCodeRate_UU == null)
        {
			setIsTariff (false);
// N
			setIsVDS (false);
// N
			setT_HSCodeRate_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HSCodeRate (Properties ctx, String T_HSCodeRate_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HSCodeRate_UU, trxName, virtualColumns);
      /** if (T_HSCodeRate_UU == null)
        {
			setIsTariff (false);
// N
			setIsVDS (false);
// N
			setT_HSCodeRate_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HSCodeRate (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HSCodeRate[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Advance Income Tax (AIT) %.
		@param AdvanceIncomeTax Advance Income Tax (AIT) %
	*/
	public void setAdvanceIncomeTax (BigDecimal AdvanceIncomeTax)
	{
		set_Value (COLUMNNAME_AdvanceIncomeTax, AdvanceIncomeTax);
	}

	/** Get Advance Income Tax (AIT) %.
		@return Advance Income Tax (AIT) %	  */
	public BigDecimal getAdvanceIncomeTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceIncomeTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Advance Tax (AT) %.
		@param AdvanceTax Advance Tax (AT) %
	*/
	public void setAdvanceTax (BigDecimal AdvanceTax)
	{
		set_Value (COLUMNNAME_AdvanceTax, AdvanceTax);
	}

	/** Get Advance Tax (AT) %.
		@return Advance Tax (AT) %	  */
	public BigDecimal getAdvanceTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdvanceTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Customs Duty (CD) %.
		@param CustomsDuty Customs Duty (CD) %
	*/
	public void setCustomsDuty (BigDecimal CustomsDuty)
	{
		set_Value (COLUMNNAME_CustomsDuty, CustomsDuty);
	}

	/** Get Customs Duty (CD) %.
		@return Customs Duty (CD) %	  */
	public BigDecimal getCustomsDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CustomsDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set VAT IsTariff Rate.
		@param IsTariff VAT IsTariff Rate
	*/
	public void setIsTariff (boolean IsTariff)
	{
		set_Value (COLUMNNAME_IsTariff, Boolean.valueOf(IsTariff));
	}

	/** Get VAT IsTariff Rate.
		@return VAT IsTariff Rate	  */
	public boolean isTariff()
	{
		Object oo = get_Value(COLUMNNAME_IsTariff);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Is VDS.
		@param IsVDS Is VDS
	*/
	public void setIsVDS (boolean IsVDS)
	{
		set_Value (COLUMNNAME_IsVDS, Boolean.valueOf(IsVDS));
	}

	/** Get Is VDS.
		@return Is VDS	  */
	public boolean isVDS()
	{
		Object oo = get_Value(COLUMNNAME_IsVDS);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Regulatory Duty (RD) %.
		@param RegulatoryDuty Regulatory Duty (RD) %
	*/
	public void setRegulatoryDuty (BigDecimal RegulatoryDuty)
	{
		set_Value (COLUMNNAME_RegulatoryDuty, RegulatoryDuty);
	}

	/** Get Regulatory Duty (RD) %.
		@return Regulatory Duty (RD) %	  */
	public BigDecimal getRegulatoryDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RegulatoryDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SRO No.
		@param SRO_No SRO No
	*/
	public void setSRO_No (String SRO_No)
	{
		set_Value (COLUMNNAME_SRO_No, SRO_No);
	}

	/** Get SRO No.
		@return SRO No	  */
	public String getSRO_No()
	{
		return (String)get_Value(COLUMNNAME_SRO_No);
	}

	/** Set Supplementary Duty (SD) %.
		@param SupplementaryDuty Supplementary Duty (SD) %
	*/
	public void setSupplementaryDuty (BigDecimal SupplementaryDuty)
	{
		set_Value (COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
	}

	/** Get Supplementary Duty (SD) %.
		@return Supplementary Duty (SD) %	  */
	public BigDecimal getSupplementaryDuty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SupplementaryDuty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set HS Code Tariffs.
		@param T_HSCodeRate_ID HS Code Tariffs
	*/
	public void setT_HSCodeRate_ID (int T_HSCodeRate_ID)
	{
		if (T_HSCodeRate_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HSCodeRate_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HSCodeRate_ID, Integer.valueOf(T_HSCodeRate_ID));
	}

	/** Get HS Code Tariffs.
		@return HS Code Tariffs	  */
	public int getT_HSCodeRate_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HSCodeRate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HSCode_UU.
		@param T_HSCodeRate_UU T_HSCode_UU
	*/
	public void setT_HSCodeRate_UU (String T_HSCodeRate_UU)
	{
		set_Value (COLUMNNAME_T_HSCodeRate_UU, T_HSCodeRate_UU);
	}

	/** Get T_HSCode_UU.
		@return T_HSCode_UU	  */
	public String getT_HSCodeRate_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HSCodeRate_UU);
	}

	public I_T_HSCode getT_HSCode() throws RuntimeException
	{
		return (I_T_HSCode)MTable.get(getCtx(), I_T_HSCode.Table_ID)
			.getPO(getT_HSCode_ID(), get_TrxName());
	}

	/** Set T_HSCode.
		@param T_HSCode_ID T_HSCode
	*/
	public void setT_HSCode_ID (int T_HSCode_ID)
	{
		if (T_HSCode_ID < 1)
			set_Value (COLUMNNAME_T_HSCode_ID, null);
		else
			set_Value (COLUMNNAME_T_HSCode_ID, Integer.valueOf(T_HSCode_ID));
	}

	/** Get T_HSCode.
		@return T_HSCode	  */
	public int getT_HSCode_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HSCode_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Total Tax-Incidence (TTI) %.
		@param TotalTaxIncidence Total Tax-Incidence (TTI) %
	*/
	public void setTotalTaxIncidence (BigDecimal TotalTaxIncidence)
	{
		set_Value (COLUMNNAME_TotalTaxIncidence, TotalTaxIncidence);
	}

	/** Get Total Tax-Incidence (TTI) %.
		@return Total Tax-Incidence (TTI) %	  */
	public BigDecimal getTotalTaxIncidence()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalTaxIncidence);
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

	/** Set HS Code.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get HS Code.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Value Added Tax (VAT).
		@param ValueAddedTax Value Added Tax (VAT)
	*/
	public void setValueAddedTax (BigDecimal ValueAddedTax)
	{
		set_Value (COLUMNNAME_ValueAddedTax, ValueAddedTax);
	}

	/** Get Value Added Tax (VAT).
		@return Value Added Tax (VAT)	  */
	public BigDecimal getValueAddedTax()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ValueAddedTax);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}