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

/** Generated Model for T_SD_Adjustment
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_SD_Adjustment")
public class X_T_SD_Adjustment extends PO implements I_T_SD_Adjustment, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250127L;

    /** Standard Constructor */
    public X_T_SD_Adjustment (Properties ctx, int T_SD_Adjustment_ID, String trxName)
    {
      super (ctx, T_SD_Adjustment_ID, trxName);
      /** if (T_SD_Adjustment_ID == 0)
        {
			setDateAcct (new Timestamp( System.currentTimeMillis() ));
			setProcessed (false);
// N
			setT_SD_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_Adjustment (Properties ctx, int T_SD_Adjustment_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_SD_Adjustment_ID, trxName, virtualColumns);
      /** if (T_SD_Adjustment_ID == 0)
        {
			setDateAcct (new Timestamp( System.currentTimeMillis() ));
			setProcessed (false);
// N
			setT_SD_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_Adjustment (Properties ctx, String T_SD_Adjustment_UU, String trxName)
    {
      super (ctx, T_SD_Adjustment_UU, trxName);
      /** if (T_SD_Adjustment_UU == null)
        {
			setDateAcct (new Timestamp( System.currentTimeMillis() ));
			setProcessed (false);
// N
			setT_SD_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_SD_Adjustment (Properties ctx, String T_SD_Adjustment_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_SD_Adjustment_UU, trxName, virtualColumns);
      /** if (T_SD_Adjustment_UU == null)
        {
			setDateAcct (new Timestamp( System.currentTimeMillis() ));
			setProcessed (false);
// N
			setT_SD_Adjustment_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_SD_Adjustment (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_SD_Adjustment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AdjustSDAmount.
		@param AdjustSDAmount AdjustSDAmount
	*/
	public void setAdjustSDAmount (BigDecimal AdjustSDAmount)
	{
		set_Value (COLUMNNAME_AdjustSDAmount, AdjustSDAmount);
	}

	/** Get AdjustSDAmount.
		@return AdjustSDAmount	  */
	public BigDecimal getAdjustSDAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdjustSDAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set AdjustSDAmountInTaka.
		@param AdjustSDAmountInTaka AdjustSDAmountInTaka
	*/
	public void setAdjustSDAmountInTaka (String AdjustSDAmountInTaka)
	{
		set_Value (COLUMNNAME_AdjustSDAmountInTaka, AdjustSDAmountInTaka);
	}

	/** Get AdjustSDAmountInTaka.
		@return AdjustSDAmountInTaka	  */
	public String getAdjustSDAmountInTaka()
	{
		return (String)get_Value(COLUMNNAME_AdjustSDAmountInTaka);
	}

	/** Set Account Date.
		@param DateAcct Accounting Date
	*/
	public void setDateAcct (Timestamp DateAcct)
	{
		set_Value (COLUMNNAME_DateAcct, DateAcct);
	}

	/** Get Account Date.
		@return Accounting Date
	  */
	public Timestamp getDateAcct()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateAcct);
	}

	/** Set Date Export.
		@param DateExport Date Export
	*/
	public void setDateExport (Timestamp DateExport)
	{
		set_Value (COLUMNNAME_DateExport, DateExport);
	}

	/** Get Date Export.
		@return Date Export	  */
	public Timestamp getDateExport()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateExport);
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

	/** Set Processed.
		@param Processed The document has been processed
	*/
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed()
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now
	*/
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing()
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set SupplementaryDuty (SD) Amount.
		@param SupplementaryDutyAmt SupplementaryDuty (SD) Amount
	*/
	public void setSupplementaryDutyAmt (BigDecimal SupplementaryDutyAmt)
	{
		set_Value (COLUMNNAME_SupplementaryDutyAmt, SupplementaryDutyAmt);
	}

	/** Get SupplementaryDuty (SD) Amount.
		@return SupplementaryDuty (SD) Amount	  */
	public BigDecimal getSupplementaryDutyAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SupplementaryDutyAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SupplementaryDutyAmtInTaka.
		@param SupplementaryDutyAmtInTaka SupplementaryDutyAmtInTaka
	*/
	public void setSupplementaryDutyAmtInTaka (String SupplementaryDutyAmtInTaka)
	{
		set_Value (COLUMNNAME_SupplementaryDutyAmtInTaka, SupplementaryDutyAmtInTaka);
	}

	/** Get SupplementaryDutyAmtInTaka.
		@return SupplementaryDutyAmtInTaka	  */
	public String getSupplementaryDutyAmtInTaka()
	{
		return (String)get_Value(COLUMNNAME_SupplementaryDutyAmtInTaka);
	}

	/** Set Application for adjustment of SD.
		@param T_SD_Adjustment_ID Application for adjustment of SD
	*/
	public void setT_SD_Adjustment_ID (int T_SD_Adjustment_ID)
	{
		if (T_SD_Adjustment_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_SD_Adjustment_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_SD_Adjustment_ID, Integer.valueOf(T_SD_Adjustment_ID));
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

	/** Set T_SD_Adjustment_UU.
		@param T_SD_Adjustment_UU T_SD_Adjustment_UU
	*/
	public void setT_SD_Adjustment_UU (String T_SD_Adjustment_UU)
	{
		set_Value (COLUMNNAME_T_SD_Adjustment_UU, T_SD_Adjustment_UU);
	}

	/** Get T_SD_Adjustment_UU.
		@return T_SD_Adjustment_UU	  */
	public String getT_SD_Adjustment_UU()
	{
		return (String)get_Value(COLUMNNAME_T_SD_Adjustment_UU);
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