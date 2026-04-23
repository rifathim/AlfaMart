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
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_ReturnFormData
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_ReturnFormData")
public class X_T_ReturnFormData extends PO implements I_T_ReturnFormData, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250115L;

    /** Standard Constructor */
    public X_T_ReturnFormData (Properties ctx, int T_ReturnFormData_ID, String trxName)
    {
      super (ctx, T_ReturnFormData_ID, trxName);
      /** if (T_ReturnFormData_ID == 0)
        {
			setAnyActivity (false);
// N
			setIsRefund (false);
// N
			setIsSubmitted (false);
// N
			setT_ReturnFormData_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_ReturnFormData (Properties ctx, int T_ReturnFormData_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_ReturnFormData_ID, trxName, virtualColumns);
      /** if (T_ReturnFormData_ID == 0)
        {
			setAnyActivity (false);
// N
			setIsRefund (false);
// N
			setIsSubmitted (false);
// N
			setT_ReturnFormData_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_ReturnFormData (Properties ctx, String T_ReturnFormData_UU, String trxName)
    {
      super (ctx, T_ReturnFormData_UU, trxName);
      /** if (T_ReturnFormData_UU == null)
        {
			setAnyActivity (false);
// N
			setIsRefund (false);
// N
			setIsSubmitted (false);
// N
			setT_ReturnFormData_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_ReturnFormData (Properties ctx, String T_ReturnFormData_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_ReturnFormData_UU, trxName, virtualColumns);
      /** if (T_ReturnFormData_UU == null)
        {
			setAnyActivity (false);
// N
			setIsRefund (false);
// N
			setIsSubmitted (false);
// N
			setT_ReturnFormData_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ReturnFormData (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_ReturnFormData[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set Address.
		@param Address Address
	*/
	public void setAddress (String Address)
	{
		set_Value (COLUMNNAME_Address, Address);
	}

	/** Get Address.
		@return Address	  */
	public String getAddress()
	{
		return (String)get_Value(COLUMNNAME_Address);
	}

	/** Set Any Activity.
		@param AnyActivity Match any value of the Activity segment
	*/
	public void setAnyActivity (boolean AnyActivity)
	{
		set_Value (COLUMNNAME_AnyActivity, Boolean.valueOf(AnyActivity));
	}

	/** Get Any Activity.
		@return Match any value of the Activity segment
	  */
	public boolean isAnyActivity()
	{
		Object oo = get_Value(COLUMNNAME_AnyActivity);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Beginning Balance.
		@param BeginningBalance Balance prior to any transactions
	*/
	public void setBeginningBalance (BigDecimal BeginningBalance)
	{
		set_Value (COLUMNNAME_BeginningBalance, BeginningBalance);
	}

	/** Get Beginning Balance.
		@return Balance prior to any transactions
	  */
	public BigDecimal getBeginningBalance()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BeginningBalance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getC_Period_ID(), get_TrxName());
	}

	/** Set Period.
		@param C_Period_ID Period of the Calendar
	*/
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1)
			set_Value (COLUMNNAME_C_Period_ID, null);
		else
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	/** Set Designation.
		@param Designation Designation
	*/
	public void setDesignation (String Designation)
	{
		set_Value (COLUMNNAME_Designation, Designation);
	}

	/** Get Designation.
		@return Designation	  */
	public String getDesignation()
	{
		return (String)get_Value(COLUMNNAME_Designation);
	}

	/** Set EMail Address.
		@param EMail Electronic Mail Address
	*/
	public void setEMail (String EMail)
	{
		set_Value (COLUMNNAME_EMail, EMail);
	}

	/** Get EMail Address.
		@return Electronic Mail Address
	  */
	public String getEMail()
	{
		return (String)get_Value(COLUMNNAME_EMail);
	}

	/** Set Economic Activity.
		@param EconomicActivity Economic Activity
	*/
	public void setEconomicActivity (String EconomicActivity)
	{
		set_Value (COLUMNNAME_EconomicActivity, EconomicActivity);
	}

	/** Get Economic Activity.
		@return Economic Activity	  */
	public String getEconomicActivity()
	{
		return (String)get_Value(COLUMNNAME_EconomicActivity);
	}

	/** Set Ending balance.
		@param EndingBalance Ending  or closing balance
	*/
	public void setEndingBalance (BigDecimal EndingBalance)
	{
		set_Value (COLUMNNAME_EndingBalance, EndingBalance);
	}

	/** Get Ending balance.
		@return Ending  or closing balance
	  */
	public BigDecimal getEndingBalance()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EndingBalance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set IsRefund.
		@param IsRefund IsRefund
	*/
	public void setIsRefund (boolean IsRefund)
	{
		set_Value (COLUMNNAME_IsRefund, Boolean.valueOf(IsRefund));
	}

	/** Get IsRefund.
		@return IsRefund	  */
	public boolean isRefund()
	{
		Object oo = get_Value(COLUMNNAME_IsRefund);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Is Submitted.
		@param IsSubmitted Is Submitted
	*/
	public void setIsSubmitted (boolean IsSubmitted)
	{
		set_Value (COLUMNNAME_IsSubmitted, Boolean.valueOf(IsSubmitted));
	}

	/** Get Is Submitted.
		@return Is Submitted	  */
	public boolean isSubmitted()
	{
		Object oo = get_Value(COLUMNNAME_IsSubmitted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Name.
		@param Name Alphanumeric identifier of the entity
	*/
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName()
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Set Note10_VAT.
		@param Note10_VAT Note10_VAT
	*/
	public void setNote10_VAT (BigDecimal Note10_VAT)
	{
		set_Value (COLUMNNAME_Note10_VAT, Note10_VAT);
	}

	/** Get Note10_VAT.
		@return Note10_VAT	  */
	public BigDecimal getNote10_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note10_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note10_Value.
		@param Note10_Value Note10_Value
	*/
	public void setNote10_Value (BigDecimal Note10_Value)
	{
		set_Value (COLUMNNAME_Note10_Value, Note10_Value);
	}

	/** Get Note10_Value.
		@return Note10_Value	  */
	public BigDecimal getNote10_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note10_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note11_VAT.
		@param Note11_VAT Note11_VAT
	*/
	public void setNote11_VAT (BigDecimal Note11_VAT)
	{
		set_Value (COLUMNNAME_Note11_VAT, Note11_VAT);
	}

	/** Get Note11_VAT.
		@return Note11_VAT	  */
	public BigDecimal getNote11_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note11_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note11_Value.
		@param Note11_Value Note11_Value
	*/
	public void setNote11_Value (BigDecimal Note11_Value)
	{
		set_Value (COLUMNNAME_Note11_Value, Note11_Value);
	}

	/** Get Note11_Value.
		@return Note11_Value	  */
	public BigDecimal getNote11_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note11_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note12_VAT.
		@param Note12_VAT Note12_VAT
	*/
	public void setNote12_VAT (BigDecimal Note12_VAT)
	{
		set_Value (COLUMNNAME_Note12_VAT, Note12_VAT);
	}

	/** Get Note12_VAT.
		@return Note12_VAT	  */
	public BigDecimal getNote12_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note12_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note12_Value.
		@param Note12_Value Note12_Value
	*/
	public void setNote12_Value (BigDecimal Note12_Value)
	{
		set_Value (COLUMNNAME_Note12_Value, Note12_Value);
	}

	/** Get Note12_Value.
		@return Note12_Value	  */
	public BigDecimal getNote12_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note12_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note13_VAT.
		@param Note13_VAT Note13_VAT
	*/
	public void setNote13_VAT (BigDecimal Note13_VAT)
	{
		set_Value (COLUMNNAME_Note13_VAT, Note13_VAT);
	}

	/** Get Note13_VAT.
		@return Note13_VAT	  */
	public BigDecimal getNote13_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note13_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note13_Value.
		@param Note13_Value Note13_Value
	*/
	public void setNote13_Value (BigDecimal Note13_Value)
	{
		set_Value (COLUMNNAME_Note13_Value, Note13_Value);
	}

	/** Get Note13_Value.
		@return Note13_Value	  */
	public BigDecimal getNote13_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note13_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note14_VAT.
		@param Note14_VAT Note14_VAT
	*/
	public void setNote14_VAT (BigDecimal Note14_VAT)
	{
		set_Value (COLUMNNAME_Note14_VAT, Note14_VAT);
	}

	/** Get Note14_VAT.
		@return Note14_VAT	  */
	public BigDecimal getNote14_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note14_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note14_Value.
		@param Note14_Value Note14_Value
	*/
	public void setNote14_Value (BigDecimal Note14_Value)
	{
		set_Value (COLUMNNAME_Note14_Value, Note14_Value);
	}

	/** Get Note14_Value.
		@return Note14_Value	  */
	public BigDecimal getNote14_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note14_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note15_VAT.
		@param Note15_VAT Note15_VAT
	*/
	public void setNote15_VAT (BigDecimal Note15_VAT)
	{
		set_Value (COLUMNNAME_Note15_VAT, Note15_VAT);
	}

	/** Get Note15_VAT.
		@return Note15_VAT	  */
	public BigDecimal getNote15_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note15_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note15_Value.
		@param Note15_Value Note15_Value
	*/
	public void setNote15_Value (BigDecimal Note15_Value)
	{
		set_Value (COLUMNNAME_Note15_Value, Note15_Value);
	}

	/** Get Note15_Value.
		@return Note15_Value	  */
	public BigDecimal getNote15_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note15_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note16_VAT.
		@param Note16_VAT Note16_VAT
	*/
	public void setNote16_VAT (BigDecimal Note16_VAT)
	{
		set_Value (COLUMNNAME_Note16_VAT, Note16_VAT);
	}

	/** Get Note16_VAT.
		@return Note16_VAT	  */
	public BigDecimal getNote16_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note16_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note16_Value.
		@param Note16_Value Note16_Value
	*/
	public void setNote16_Value (BigDecimal Note16_Value)
	{
		set_Value (COLUMNNAME_Note16_Value, Note16_Value);
	}

	/** Get Note16_Value.
		@return Note16_Value	  */
	public BigDecimal getNote16_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note16_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note17_VAT.
		@param Note17_VAT Note17_VAT
	*/
	public void setNote17_VAT (BigDecimal Note17_VAT)
	{
		set_Value (COLUMNNAME_Note17_VAT, Note17_VAT);
	}

	/** Get Note17_VAT.
		@return Note17_VAT	  */
	public BigDecimal getNote17_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note17_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note17_Value.
		@param Note17_Value Note17_Value
	*/
	public void setNote17_Value (BigDecimal Note17_Value)
	{
		set_Value (COLUMNNAME_Note17_Value, Note17_Value);
	}

	/** Get Note17_Value.
		@return Note17_Value	  */
	public BigDecimal getNote17_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note17_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note18_VAT.
		@param Note18_VAT Note18_VAT
	*/
	public void setNote18_VAT (BigDecimal Note18_VAT)
	{
		set_Value (COLUMNNAME_Note18_VAT, Note18_VAT);
	}

	/** Get Note18_VAT.
		@return Note18_VAT	  */
	public BigDecimal getNote18_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note18_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note18_Value.
		@param Note18_Value Note18_Value
	*/
	public void setNote18_Value (BigDecimal Note18_Value)
	{
		set_Value (COLUMNNAME_Note18_Value, Note18_Value);
	}

	/** Get Note18_Value.
		@return Note18_Value	  */
	public BigDecimal getNote18_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note18_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note19_VAT.
		@param Note19_VAT Note19_VAT
	*/
	public void setNote19_VAT (BigDecimal Note19_VAT)
	{
		set_Value (COLUMNNAME_Note19_VAT, Note19_VAT);
	}

	/** Get Note19_VAT.
		@return Note19_VAT	  */
	public BigDecimal getNote19_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note19_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note19_Value.
		@param Note19_Value Note19_Value
	*/
	public void setNote19_Value (BigDecimal Note19_Value)
	{
		set_Value (COLUMNNAME_Note19_Value, Note19_Value);
	}

	/** Get Note19_Value.
		@return Note19_Value	  */
	public BigDecimal getNote19_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note19_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note1_SD.
		@param Note1_SD Note1_SD
	*/
	public void setNote1_SD (BigDecimal Note1_SD)
	{
		set_Value (COLUMNNAME_Note1_SD, Note1_SD);
	}

	/** Get Note1_SD.
		@return Note1_SD	  */
	public BigDecimal getNote1_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note1_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note1_VAT.
		@param Note1_VAT Note1_VAT
	*/
	public void setNote1_VAT (BigDecimal Note1_VAT)
	{
		set_Value (COLUMNNAME_Note1_VAT, Note1_VAT);
	}

	/** Get Note1_VAT.
		@return Note1_VAT	  */
	public BigDecimal getNote1_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note1_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note1_Value.
		@param Note1_Value Note1_Value
	*/
	public void setNote1_Value (BigDecimal Note1_Value)
	{
		set_Value (COLUMNNAME_Note1_Value, Note1_Value);
	}

	/** Get Note1_Value.
		@return Note1_Value	  */
	public BigDecimal getNote1_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note1_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note20_VAT.
		@param Note20_VAT Note20_VAT
	*/
	public void setNote20_VAT (BigDecimal Note20_VAT)
	{
		set_Value (COLUMNNAME_Note20_VAT, Note20_VAT);
	}

	/** Get Note20_VAT.
		@return Note20_VAT	  */
	public BigDecimal getNote20_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note20_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note20_Value.
		@param Note20_Value Note20_Value
	*/
	public void setNote20_Value (BigDecimal Note20_Value)
	{
		set_Value (COLUMNNAME_Note20_Value, Note20_Value);
	}

	/** Get Note20_Value.
		@return Note20_Value	  */
	public BigDecimal getNote20_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note20_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note21_VAT.
		@param Note21_VAT Note21_VAT
	*/
	public void setNote21_VAT (BigDecimal Note21_VAT)
	{
		set_Value (COLUMNNAME_Note21_VAT, Note21_VAT);
	}

	/** Get Note21_VAT.
		@return Note21_VAT	  */
	public BigDecimal getNote21_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note21_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note21_Value.
		@param Note21_Value Note21_Value
	*/
	public void setNote21_Value (BigDecimal Note21_Value)
	{
		set_Value (COLUMNNAME_Note21_Value, Note21_Value);
	}

	/** Get Note21_Value.
		@return Note21_Value	  */
	public BigDecimal getNote21_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note21_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note22_VAT.
		@param Note22_VAT Note22_VAT
	*/
	public void setNote22_VAT (BigDecimal Note22_VAT)
	{
		set_Value (COLUMNNAME_Note22_VAT, Note22_VAT);
	}

	/** Get Note22_VAT.
		@return Note22_VAT	  */
	public BigDecimal getNote22_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note22_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note22_Value.
		@param Note22_Value Note22_Value
	*/
	public void setNote22_Value (BigDecimal Note22_Value)
	{
		set_Value (COLUMNNAME_Note22_Value, Note22_Value);
	}

	/** Get Note22_Value.
		@return Note22_Value	  */
	public BigDecimal getNote22_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note22_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note23_VAT.
		@param Note23_VAT Note23_VAT
	*/
	public void setNote23_VAT (BigDecimal Note23_VAT)
	{
		set_Value (COLUMNNAME_Note23_VAT, Note23_VAT);
	}

	/** Get Note23_VAT.
		@return Note23_VAT	  */
	public BigDecimal getNote23_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note23_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note23_Value.
		@param Note23_Value Note23_Value
	*/
	public void setNote23_Value (BigDecimal Note23_Value)
	{
		set_Value (COLUMNNAME_Note23_Value, Note23_Value);
	}

	/** Get Note23_Value.
		@return Note23_Value	  */
	public BigDecimal getNote23_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note23_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note24_VAT.
		@param Note24_VAT Note24_VAT
	*/
	public void setNote24_VAT (BigDecimal Note24_VAT)
	{
		set_Value (COLUMNNAME_Note24_VAT, Note24_VAT);
	}

	/** Get Note24_VAT.
		@return Note24_VAT	  */
	public BigDecimal getNote24_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note24_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note25_VAT.
		@param Note25_VAT Note25_VAT
	*/
	public void setNote25_VAT (BigDecimal Note25_VAT)
	{
		set_Value (COLUMNNAME_Note25_VAT, Note25_VAT);
	}

	/** Get Note25_VAT.
		@return Note25_VAT	  */
	public BigDecimal getNote25_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note25_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note26_VAT.
		@param Note26_VAT Note26_VAT
	*/
	public void setNote26_VAT (BigDecimal Note26_VAT)
	{
		set_Value (COLUMNNAME_Note26_VAT, Note26_VAT);
	}

	/** Get Note26_VAT.
		@return Note26_VAT	  */
	public BigDecimal getNote26_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note26_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note27_VAT.
		@param Note27_VAT Note27_VAT
	*/
	public void setNote27_VAT (BigDecimal Note27_VAT)
	{
		set_Value (COLUMNNAME_Note27_VAT, Note27_VAT);
	}

	/** Get Note27_VAT.
		@return Note27_VAT	  */
	public BigDecimal getNote27_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note27_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note28_VAT.
		@param Note28_VAT Note28_VAT
	*/
	public void setNote28_VAT (BigDecimal Note28_VAT)
	{
		set_Value (COLUMNNAME_Note28_VAT, Note28_VAT);
	}

	/** Get Note28_VAT.
		@return Note28_VAT	  */
	public BigDecimal getNote28_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note28_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note29_VAT.
		@param Note29_VAT Note29_VAT
	*/
	public void setNote29_VAT (BigDecimal Note29_VAT)
	{
		set_Value (COLUMNNAME_Note29_VAT, Note29_VAT);
	}

	/** Get Note29_VAT.
		@return Note29_VAT	  */
	public BigDecimal getNote29_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note29_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note2_SD.
		@param Note2_SD Note2_SD
	*/
	public void setNote2_SD (BigDecimal Note2_SD)
	{
		set_Value (COLUMNNAME_Note2_SD, Note2_SD);
	}

	/** Get Note2_SD.
		@return Note2_SD	  */
	public BigDecimal getNote2_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note2_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note2_VAT.
		@param Note2_VAT Note2_VAT
	*/
	public void setNote2_VAT (BigDecimal Note2_VAT)
	{
		set_Value (COLUMNNAME_Note2_VAT, Note2_VAT);
	}

	/** Get Note2_VAT.
		@return Note2_VAT	  */
	public BigDecimal getNote2_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note2_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note2_Value.
		@param Note2_Value Note2_Value
	*/
	public void setNote2_Value (BigDecimal Note2_Value)
	{
		set_Value (COLUMNNAME_Note2_Value, Note2_Value);
	}

	/** Get Note2_Value.
		@return Note2_Value	  */
	public BigDecimal getNote2_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note2_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note30_VAT.
		@param Note30_VAT Note30_VAT
	*/
	public void setNote30_VAT (BigDecimal Note30_VAT)
	{
		set_Value (COLUMNNAME_Note30_VAT, Note30_VAT);
	}

	/** Get Note30_VAT.
		@return Note30_VAT	  */
	public BigDecimal getNote30_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note30_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note31_VAT.
		@param Note31_VAT Note31_VAT
	*/
	public void setNote31_VAT (BigDecimal Note31_VAT)
	{
		set_Value (COLUMNNAME_Note31_VAT, Note31_VAT);
	}

	/** Get Note31_VAT.
		@return Note31_VAT	  */
	public BigDecimal getNote31_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note31_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note32_VAT.
		@param Note32_VAT Note32_VAT
	*/
	public void setNote32_VAT (BigDecimal Note32_VAT)
	{
		set_Value (COLUMNNAME_Note32_VAT, Note32_VAT);
	}

	/** Get Note32_VAT.
		@return Note32_VAT	  */
	public BigDecimal getNote32_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note32_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note33_VAT.
		@param Note33_VAT Note33_VAT
	*/
	public void setNote33_VAT (BigDecimal Note33_VAT)
	{
		set_Value (COLUMNNAME_Note33_VAT, Note33_VAT);
	}

	/** Get Note33_VAT.
		@return Note33_VAT	  */
	public BigDecimal getNote33_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note33_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note34_Amount.
		@param Note34_Amount Note34_Amount
	*/
	public void setNote34_Amount (BigDecimal Note34_Amount)
	{
		set_Value (COLUMNNAME_Note34_Amount, Note34_Amount);
	}

	/** Get Note34_Amount.
		@return Note34_Amount	  */
	public BigDecimal getNote34_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note34_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note35_Amount.
		@param Note35_Amount Note35_Amount
	*/
	public void setNote35_Amount (BigDecimal Note35_Amount)
	{
		set_Value (COLUMNNAME_Note35_Amount, Note35_Amount);
	}

	/** Get Note35_Amount.
		@return Note35_Amount	  */
	public BigDecimal getNote35_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note35_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note36_Amount.
		@param Note36_Amount Note36_Amount
	*/
	public void setNote36_Amount (BigDecimal Note36_Amount)
	{
		set_Value (COLUMNNAME_Note36_Amount, Note36_Amount);
	}

	/** Get Note36_Amount.
		@return Note36_Amount	  */
	public BigDecimal getNote36_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note36_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note37_Amount.
		@param Note37_Amount Note37_Amount
	*/
	public void setNote37_Amount (BigDecimal Note37_Amount)
	{
		set_Value (COLUMNNAME_Note37_Amount, Note37_Amount);
	}

	/** Get Note37_Amount.
		@return Note37_Amount	  */
	public BigDecimal getNote37_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note37_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note38_Amount.
		@param Note38_Amount Note38_Amount
	*/
	public void setNote38_Amount (BigDecimal Note38_Amount)
	{
		set_Value (COLUMNNAME_Note38_Amount, Note38_Amount);
	}

	/** Get Note38_Amount.
		@return Note38_Amount	  */
	public BigDecimal getNote38_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note38_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note39_Amount.
		@param Note39_Amount Note39_Amount
	*/
	public void setNote39_Amount (BigDecimal Note39_Amount)
	{
		set_Value (COLUMNNAME_Note39_Amount, Note39_Amount);
	}

	/** Get Note39_Amount.
		@return Note39_Amount	  */
	public BigDecimal getNote39_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note39_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note3_SD.
		@param Note3_SD Note3_SD
	*/
	public void setNote3_SD (BigDecimal Note3_SD)
	{
		set_Value (COLUMNNAME_Note3_SD, Note3_SD);
	}

	/** Get Note3_SD.
		@return Note3_SD	  */
	public BigDecimal getNote3_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note3_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note3_VAT.
		@param Note3_VAT Note3_VAT
	*/
	public void setNote3_VAT (BigDecimal Note3_VAT)
	{
		set_Value (COLUMNNAME_Note3_VAT, Note3_VAT);
	}

	/** Get Note3_VAT.
		@return Note3_VAT	  */
	public BigDecimal getNote3_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note3_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note3_Value.
		@param Note3_Value Note3_Value
	*/
	public void setNote3_Value (BigDecimal Note3_Value)
	{
		set_Value (COLUMNNAME_Note3_Value, Note3_Value);
	}

	/** Get Note3_Value.
		@return Note3_Value	  */
	public BigDecimal getNote3_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note3_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note40_Amount.
		@param Note40_Amount Note40_Amount
	*/
	public void setNote40_Amount (BigDecimal Note40_Amount)
	{
		set_Value (COLUMNNAME_Note40_Amount, Note40_Amount);
	}

	/** Get Note40_Amount.
		@return Note40_Amount	  */
	public BigDecimal getNote40_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note40_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note41_Amount.
		@param Note41_Amount Note41_Amount
	*/
	public void setNote41_Amount (BigDecimal Note41_Amount)
	{
		set_Value (COLUMNNAME_Note41_Amount, Note41_Amount);
	}

	/** Get Note41_Amount.
		@return Note41_Amount	  */
	public BigDecimal getNote41_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note41_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note42_Amount.
		@param Note42_Amount Note42_Amount
	*/
	public void setNote42_Amount (BigDecimal Note42_Amount)
	{
		set_Value (COLUMNNAME_Note42_Amount, Note42_Amount);
	}

	/** Get Note42_Amount.
		@return Note42_Amount	  */
	public BigDecimal getNote42_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note42_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note43_Amount.
		@param Note43_Amount Note43_Amount
	*/
	public void setNote43_Amount (BigDecimal Note43_Amount)
	{
		set_Value (COLUMNNAME_Note43_Amount, Note43_Amount);
	}

	/** Get Note43_Amount.
		@return Note43_Amount	  */
	public BigDecimal getNote43_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note43_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note44_Amount.
		@param Note44_Amount Note44_Amount
	*/
	public void setNote44_Amount (BigDecimal Note44_Amount)
	{
		set_Value (COLUMNNAME_Note44_Amount, Note44_Amount);
	}

	/** Get Note44_Amount.
		@return Note44_Amount	  */
	public BigDecimal getNote44_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note44_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note45_Amount.
		@param Note45_Amount Note45_Amount
	*/
	public void setNote45_Amount (BigDecimal Note45_Amount)
	{
		set_Value (COLUMNNAME_Note45_Amount, Note45_Amount);
	}

	/** Get Note45_Amount.
		@return Note45_Amount	  */
	public BigDecimal getNote45_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note45_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note46_Amount.
		@param Note46_Amount Note46_Amount
	*/
	public void setNote46_Amount (BigDecimal Note46_Amount)
	{
		set_Value (COLUMNNAME_Note46_Amount, Note46_Amount);
	}

	/** Get Note46_Amount.
		@return Note46_Amount	  */
	public BigDecimal getNote46_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note46_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note47_Amount.
		@param Note47_Amount Note47_Amount
	*/
	public void setNote47_Amount (BigDecimal Note47_Amount)
	{
		set_Value (COLUMNNAME_Note47_Amount, Note47_Amount);
	}

	/** Get Note47_Amount.
		@return Note47_Amount	  */
	public BigDecimal getNote47_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note47_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note48_Amount.
		@param Note48_Amount Note48_Amount
	*/
	public void setNote48_Amount (BigDecimal Note48_Amount)
	{
		set_Value (COLUMNNAME_Note48_Amount, Note48_Amount);
	}

	/** Get Note48_Amount.
		@return Note48_Amount	  */
	public BigDecimal getNote48_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note48_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note49_Amount.
		@param Note49_Amount Note49_Amount
	*/
	public void setNote49_Amount (BigDecimal Note49_Amount)
	{
		set_Value (COLUMNNAME_Note49_Amount, Note49_Amount);
	}

	/** Get Note49_Amount.
		@return Note49_Amount	  */
	public BigDecimal getNote49_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note49_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note4_SD.
		@param Note4_SD Note4_SD
	*/
	public void setNote4_SD (BigDecimal Note4_SD)
	{
		set_Value (COLUMNNAME_Note4_SD, Note4_SD);
	}

	/** Get Note4_SD.
		@return Note4_SD	  */
	public BigDecimal getNote4_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note4_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note4_VAT.
		@param Note4_VAT Note4_VAT
	*/
	public void setNote4_VAT (BigDecimal Note4_VAT)
	{
		set_Value (COLUMNNAME_Note4_VAT, Note4_VAT);
	}

	/** Get Note4_VAT.
		@return Note4_VAT	  */
	public BigDecimal getNote4_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note4_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note4_Value.
		@param Note4_Value Note4_Value
	*/
	public void setNote4_Value (BigDecimal Note4_Value)
	{
		set_Value (COLUMNNAME_Note4_Value, Note4_Value);
	}

	/** Get Note4_Value.
		@return Note4_Value	  */
	public BigDecimal getNote4_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note4_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note50_Amount.
		@param Note50_Amount Note50_Amount
	*/
	public void setNote50_Amount (BigDecimal Note50_Amount)
	{
		set_Value (COLUMNNAME_Note50_Amount, Note50_Amount);
	}

	/** Get Note50_Amount.
		@return Note50_Amount	  */
	public BigDecimal getNote50_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note50_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note51_Amount.
		@param Note51_Amount Note51_Amount
	*/
	public void setNote51_Amount (BigDecimal Note51_Amount)
	{
		set_Value (COLUMNNAME_Note51_Amount, Note51_Amount);
	}

	/** Get Note51_Amount.
		@return Note51_Amount	  */
	public BigDecimal getNote51_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note51_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note52_Amount.
		@param Note52_Amount Note52_Amount
	*/
	public void setNote52_Amount (BigDecimal Note52_Amount)
	{
		set_Value (COLUMNNAME_Note52_Amount, Note52_Amount);
	}

	/** Get Note52_Amount.
		@return Note52_Amount	  */
	public BigDecimal getNote52_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note52_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note53_Amount.
		@param Note53_Amount Note53_Amount
	*/
	public void setNote53_Amount (BigDecimal Note53_Amount)
	{
		set_Value (COLUMNNAME_Note53_Amount, Note53_Amount);
	}

	/** Get Note53_Amount.
		@return Note53_Amount	  */
	public BigDecimal getNote53_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note53_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note54_Amount.
		@param Note54_Amount Note54_Amount
	*/
	public void setNote54_Amount (BigDecimal Note54_Amount)
	{
		set_Value (COLUMNNAME_Note54_Amount, Note54_Amount);
	}

	/** Get Note54_Amount.
		@return Note54_Amount	  */
	public BigDecimal getNote54_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note54_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note55_Amount.
		@param Note55_Amount Note55_Amount
	*/
	public void setNote55_Amount (BigDecimal Note55_Amount)
	{
		set_Value (COLUMNNAME_Note55_Amount, Note55_Amount);
	}

	/** Get Note55_Amount.
		@return Note55_Amount	  */
	public BigDecimal getNote55_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note55_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note56_Amount.
		@param Note56_Amount Note56_Amount
	*/
	public void setNote56_Amount (BigDecimal Note56_Amount)
	{
		set_Value (COLUMNNAME_Note56_Amount, Note56_Amount);
	}

	/** Get Note56_Amount.
		@return Note56_Amount	  */
	public BigDecimal getNote56_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note56_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note57_Amount.
		@param Note57_Amount Note57_Amount
	*/
	public void setNote57_Amount (BigDecimal Note57_Amount)
	{
		set_Value (COLUMNNAME_Note57_Amount, Note57_Amount);
	}

	/** Get Note57_Amount.
		@return Note57_Amount	  */
	public BigDecimal getNote57_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note57_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note58_AccountCode.
		@param Note58_AccountCode Note58_AccountCode
	*/
	public void setNote58_AccountCode (String Note58_AccountCode)
	{
		set_Value (COLUMNNAME_Note58_AccountCode, Note58_AccountCode);
	}

	/** Get Note58_AccountCode.
		@return Note58_AccountCode	  */
	public String getNote58_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note58_AccountCode);
	}

	/** Set Note58_Amount.
		@param Note58_Amount Note58_Amount
	*/
	public void setNote58_Amount (BigDecimal Note58_Amount)
	{
		set_Value (COLUMNNAME_Note58_Amount, Note58_Amount);
	}

	/** Get Note58_Amount.
		@return Note58_Amount	  */
	public BigDecimal getNote58_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note58_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note59_AccountCode.
		@param Note59_AccountCode Note59_AccountCode
	*/
	public void setNote59_AccountCode (String Note59_AccountCode)
	{
		set_Value (COLUMNNAME_Note59_AccountCode, Note59_AccountCode);
	}

	/** Get Note59_AccountCode.
		@return Note59_AccountCode	  */
	public String getNote59_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note59_AccountCode);
	}

	/** Set Note59_Amount.
		@param Note59_Amount Note59_Amount
	*/
	public void setNote59_Amount (BigDecimal Note59_Amount)
	{
		set_Value (COLUMNNAME_Note59_Amount, Note59_Amount);
	}

	/** Get Note59_Amount.
		@return Note59_Amount	  */
	public BigDecimal getNote59_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note59_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note5_SD.
		@param Note5_SD Note5_SD
	*/
	public void setNote5_SD (BigDecimal Note5_SD)
	{
		set_Value (COLUMNNAME_Note5_SD, Note5_SD);
	}

	/** Get Note5_SD.
		@return Note5_SD	  */
	public BigDecimal getNote5_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note5_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note5_VAT.
		@param Note5_VAT Note5_VAT
	*/
	public void setNote5_VAT (BigDecimal Note5_VAT)
	{
		set_Value (COLUMNNAME_Note5_VAT, Note5_VAT);
	}

	/** Get Note5_VAT.
		@return Note5_VAT	  */
	public BigDecimal getNote5_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note5_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note5_Value.
		@param Note5_Value Note5_Value
	*/
	public void setNote5_Value (BigDecimal Note5_Value)
	{
		set_Value (COLUMNNAME_Note5_Value, Note5_Value);
	}

	/** Get Note5_Value.
		@return Note5_Value	  */
	public BigDecimal getNote5_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note5_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note60_AccountCode.
		@param Note60_AccountCode Note60_AccountCode
	*/
	public void setNote60_AccountCode (String Note60_AccountCode)
	{
		set_Value (COLUMNNAME_Note60_AccountCode, Note60_AccountCode);
	}

	/** Get Note60_AccountCode.
		@return Note60_AccountCode	  */
	public String getNote60_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note60_AccountCode);
	}

	/** Set Note60_Amount.
		@param Note60_Amount Note60_Amount
	*/
	public void setNote60_Amount (BigDecimal Note60_Amount)
	{
		set_Value (COLUMNNAME_Note60_Amount, Note60_Amount);
	}

	/** Get Note60_Amount.
		@return Note60_Amount	  */
	public BigDecimal getNote60_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note60_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note61_AccountCode.
		@param Note61_AccountCode Note61_AccountCode
	*/
	public void setNote61_AccountCode (String Note61_AccountCode)
	{
		set_Value (COLUMNNAME_Note61_AccountCode, Note61_AccountCode);
	}

	/** Get Note61_AccountCode.
		@return Note61_AccountCode	  */
	public String getNote61_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note61_AccountCode);
	}

	/** Set Note61_Amount.
		@param Note61_Amount Note61_Amount
	*/
	public void setNote61_Amount (BigDecimal Note61_Amount)
	{
		set_Value (COLUMNNAME_Note61_Amount, Note61_Amount);
	}

	/** Get Note61_Amount.
		@return Note61_Amount	  */
	public BigDecimal getNote61_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note61_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note62_AccountCode.
		@param Note62_AccountCode Note62_AccountCode
	*/
	public void setNote62_AccountCode (String Note62_AccountCode)
	{
		set_Value (COLUMNNAME_Note62_AccountCode, Note62_AccountCode);
	}

	/** Get Note62_AccountCode.
		@return Note62_AccountCode	  */
	public String getNote62_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note62_AccountCode);
	}

	/** Set Note62_Amount.
		@param Note62_Amount Note62_Amount
	*/
	public void setNote62_Amount (BigDecimal Note62_Amount)
	{
		set_Value (COLUMNNAME_Note62_Amount, Note62_Amount);
	}

	/** Get Note62_Amount.
		@return Note62_Amount	  */
	public BigDecimal getNote62_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note62_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note63_AccountCode.
		@param Note63_AccountCode Note63_AccountCode
	*/
	public void setNote63_AccountCode (String Note63_AccountCode)
	{
		set_Value (COLUMNNAME_Note63_AccountCode, Note63_AccountCode);
	}

	/** Get Note63_AccountCode.
		@return Note63_AccountCode	  */
	public String getNote63_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note63_AccountCode);
	}

	/** Set Note63_Amount.
		@param Note63_Amount Note63_Amount
	*/
	public void setNote63_Amount (BigDecimal Note63_Amount)
	{
		set_Value (COLUMNNAME_Note63_Amount, Note63_Amount);
	}

	/** Get Note63_Amount.
		@return Note63_Amount	  */
	public BigDecimal getNote63_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note63_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note64_AccountCode.
		@param Note64_AccountCode Note64_AccountCode
	*/
	public void setNote64_AccountCode (String Note64_AccountCode)
	{
		set_Value (COLUMNNAME_Note64_AccountCode, Note64_AccountCode);
	}

	/** Get Note64_AccountCode.
		@return Note64_AccountCode	  */
	public String getNote64_AccountCode()
	{
		return (String)get_Value(COLUMNNAME_Note64_AccountCode);
	}

	/** Set Note64_Amount.
		@param Note64_Amount Note64_Amount
	*/
	public void setNote64_Amount (BigDecimal Note64_Amount)
	{
		set_Value (COLUMNNAME_Note64_Amount, Note64_Amount);
	}

	/** Get Note64_Amount.
		@return Note64_Amount	  */
	public BigDecimal getNote64_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note64_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note65_Amount.
		@param Note65_Amount Note65_Amount
	*/
	public void setNote65_Amount (BigDecimal Note65_Amount)
	{
		set_Value (COLUMNNAME_Note65_Amount, Note65_Amount);
	}

	/** Get Note65_Amount.
		@return Note65_Amount	  */
	public BigDecimal getNote65_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note65_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note66_Amount.
		@param Note66_Amount Note66_Amount
	*/
	public void setNote66_Amount (BigDecimal Note66_Amount)
	{
		set_Value (COLUMNNAME_Note66_Amount, Note66_Amount);
	}

	/** Get Note66_Amount.
		@return Note66_Amount	  */
	public BigDecimal getNote66_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note66_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note67_Amount.
		@param Note67_Amount Note67_Amount
	*/
	public void setNote67_Amount (BigDecimal Note67_Amount)
	{
		set_Value (COLUMNNAME_Note67_Amount, Note67_Amount);
	}

	/** Get Note67_Amount.
		@return Note67_Amount	  */
	public BigDecimal getNote67_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note67_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note68_Amount.
		@param Note68_Amount Note68_Amount
	*/
	public void setNote68_Amount (BigDecimal Note68_Amount)
	{
		set_Value (COLUMNNAME_Note68_Amount, Note68_Amount);
	}

	/** Get Note68_Amount.
		@return Note68_Amount	  */
	public BigDecimal getNote68_Amount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note68_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note6_SD.
		@param Note6_SD Note6_SD
	*/
	public void setNote6_SD (BigDecimal Note6_SD)
	{
		set_Value (COLUMNNAME_Note6_SD, Note6_SD);
	}

	/** Get Note6_SD.
		@return Note6_SD	  */
	public BigDecimal getNote6_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note6_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note6_VAT.
		@param Note6_VAT Note6_VAT
	*/
	public void setNote6_VAT (BigDecimal Note6_VAT)
	{
		set_Value (COLUMNNAME_Note6_VAT, Note6_VAT);
	}

	/** Get Note6_VAT.
		@return Note6_VAT	  */
	public BigDecimal getNote6_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note6_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note6_Value.
		@param Note6_Value Note6_Value
	*/
	public void setNote6_Value (BigDecimal Note6_Value)
	{
		set_Value (COLUMNNAME_Note6_Value, Note6_Value);
	}

	/** Get Note6_Value.
		@return Note6_Value	  */
	public BigDecimal getNote6_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note6_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note7_SD.
		@param Note7_SD Note7_SD
	*/
	public void setNote7_SD (BigDecimal Note7_SD)
	{
		set_Value (COLUMNNAME_Note7_SD, Note7_SD);
	}

	/** Get Note7_SD.
		@return Note7_SD	  */
	public BigDecimal getNote7_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note7_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note7_VAT.
		@param Note7_VAT Note7_VAT
	*/
	public void setNote7_VAT (BigDecimal Note7_VAT)
	{
		set_Value (COLUMNNAME_Note7_VAT, Note7_VAT);
	}

	/** Get Note7_VAT.
		@return Note7_VAT	  */
	public BigDecimal getNote7_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note7_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note7_Value.
		@param Note7_Value Note7_Value
	*/
	public void setNote7_Value (BigDecimal Note7_Value)
	{
		set_Value (COLUMNNAME_Note7_Value, Note7_Value);
	}

	/** Get Note7_Value.
		@return Note7_Value	  */
	public BigDecimal getNote7_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note7_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note8_SD.
		@param Note8_SD Note8_SD
	*/
	public void setNote8_SD (BigDecimal Note8_SD)
	{
		set_Value (COLUMNNAME_Note8_SD, Note8_SD);
	}

	/** Get Note8_SD.
		@return Note8_SD	  */
	public BigDecimal getNote8_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note8_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note8_VAT.
		@param Note8_VAT Note8_VAT
	*/
	public void setNote8_VAT (BigDecimal Note8_VAT)
	{
		set_Value (COLUMNNAME_Note8_VAT, Note8_VAT);
	}

	/** Get Note8_VAT.
		@return Note8_VAT	  */
	public BigDecimal getNote8_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note8_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note8_Value.
		@param Note8_Value Note8_Value
	*/
	public void setNote8_Value (BigDecimal Note8_Value)
	{
		set_Value (COLUMNNAME_Note8_Value, Note8_Value);
	}

	/** Get Note8_Value.
		@return Note8_Value	  */
	public BigDecimal getNote8_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note8_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note9_SD.
		@param Note9_SD Note9_SD
	*/
	public void setNote9_SD (BigDecimal Note9_SD)
	{
		set_Value (COLUMNNAME_Note9_SD, Note9_SD);
	}

	/** Get Note9_SD.
		@return Note9_SD	  */
	public BigDecimal getNote9_SD()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note9_SD);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note9_VAT.
		@param Note9_VAT Note9_VAT
	*/
	public void setNote9_VAT (BigDecimal Note9_VAT)
	{
		set_Value (COLUMNNAME_Note9_VAT, Note9_VAT);
	}

	/** Get Note9_VAT.
		@return Note9_VAT	  */
	public BigDecimal getNote9_VAT()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note9_VAT);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Note9_Value.
		@param Note9_Value Note9_Value
	*/
	public void setNote9_Value (BigDecimal Note9_Value)
	{
		set_Value (COLUMNNAME_Note9_Value, Note9_Value);
	}

	/** Get Note9_Value.
		@return Note9_Value	  */
	public BigDecimal getNote9_Value()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Note9_Value);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Ext. Reference.
		@param POReference Transaction Reference Number (Sales Order, Purchase Order) of your Business Partner
	*/
	public void setPOReference (String POReference)
	{
		set_Value (COLUMNNAME_POReference, POReference);
	}

	/** Get Ext. Reference.
		@return Transaction Reference Number (Sales Order, Purchase Order) of your Business Partner
	  */
	public String getPOReference()
	{
		return (String)get_Value(COLUMNNAME_POReference);
	}

	/** Set Phone.
		@param Phone Identifies a telephone number
	*/
	public void setPhone (String Phone)
	{
		set_Value (COLUMNNAME_Phone, Phone);
	}

	/** Get Phone.
		@return Identifies a telephone number
	  */
	public String getPhone()
	{
		return (String)get_Value(COLUMNNAME_Phone);
	}

	/** Set Reference.
		@param Reference Reference for this record
	*/
	public void setReference (String Reference)
	{
		set_Value (COLUMNNAME_Reference, Reference);
	}

	/** Get Reference.
		@return Reference for this record
	  */
	public String getReference()
	{
		return (String)get_Value(COLUMNNAME_Reference);
	}

	/** Amended Return ( Section 66 ) = AR */
	public static final String RETURNTYPE_AmendedReturnSection66 = "AR";
	/** Full or Additional or Alternative Return ( Section 67 ) = FR */
	public static final String RETURNTYPE_FullOrAdditionalOrAlternativeReturnSection67 = "FR";
	/** Late Return ( Section 65 ) = LR */
	public static final String RETURNTYPE_LateReturnSection65 = "LR";
	/** Main/Original Return ( Section 64 ) = MR */
	public static final String RETURNTYPE_MainOriginalReturnSection64 = "MR";
	/** Set ReturnType.
		@param ReturnType ReturnType
	*/
	public void setReturnType (String ReturnType)
	{

		set_Value (COLUMNNAME_ReturnType, ReturnType);
	}

	/** Get ReturnType.
		@return ReturnType	  */
	public String getReturnType()
	{
		return (String)get_Value(COLUMNNAME_ReturnType);
	}

	/** Set Return Form Data.
		@param T_ReturnFormData_ID Return Form Data
	*/
	public void setT_ReturnFormData_ID (int T_ReturnFormData_ID)
	{
		if (T_ReturnFormData_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_ReturnFormData_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_ReturnFormData_ID, Integer.valueOf(T_ReturnFormData_ID));
	}

	/** Get Return Form Data.
		@return Return Form Data	  */
	public int getT_ReturnFormData_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ReturnFormData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ReturnFormData_UU.
		@param T_ReturnFormData_UU T_ReturnFormData_UU
	*/
	public void setT_ReturnFormData_UU (String T_ReturnFormData_UU)
	{
		set_Value (COLUMNNAME_T_ReturnFormData_UU, T_ReturnFormData_UU);
	}

	/** Get T_ReturnFormData_UU.
		@return T_ReturnFormData_UU	  */
	public String getT_ReturnFormData_UU()
	{
		return (String)get_Value(COLUMNNAME_T_ReturnFormData_UU);
	}

	/** Set BIN / NID.
		@param TaxID Tax Identification
	*/
	public void setTaxID (String TaxID)
	{
		set_Value (COLUMNNAME_TaxID, TaxID);
	}

	/** Get BIN / NID.
		@return Tax Identification
	  */
	public String getTaxID()
	{
		return (String)get_Value(COLUMNNAME_TaxID);
	}

	/** Set Taxpayer.
		@param Taxpayer Taxpayer
	*/
	public void setTaxpayer (String Taxpayer)
	{
		set_Value (COLUMNNAME_Taxpayer, Taxpayer);
	}

	/** Get Taxpayer.
		@return Taxpayer	  */
	public String getTaxpayer()
	{
		return (String)get_Value(COLUMNNAME_Taxpayer);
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