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

/** Generated Model for T_Note_AdjustmentLine
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_Note_AdjustmentLine")
public class X_T_Note_AdjustmentLine extends PO implements I_T_Note_AdjustmentLine, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20241223L;

    /** Standard Constructor */
    public X_T_Note_AdjustmentLine (Properties ctx, int T_Note_AdjustmentLine_ID, String trxName)
    {
      super (ctx, T_Note_AdjustmentLine_ID, trxName);
      /** if (T_Note_AdjustmentLine_ID == 0)
        {
			setT_Note_AdjustmentLine_ID (0);
			setT_Note_Adjustment_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_AdjustmentLine (Properties ctx, int T_Note_AdjustmentLine_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Note_AdjustmentLine_ID, trxName, virtualColumns);
      /** if (T_Note_AdjustmentLine_ID == 0)
        {
			setT_Note_AdjustmentLine_ID (0);
			setT_Note_Adjustment_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_AdjustmentLine (Properties ctx, String T_Note_AdjustmentLine_UU, String trxName)
    {
      super (ctx, T_Note_AdjustmentLine_UU, trxName);
      /** if (T_Note_AdjustmentLine_UU == null)
        {
			setT_Note_AdjustmentLine_ID (0);
			setT_Note_Adjustment_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_Note_AdjustmentLine (Properties ctx, String T_Note_AdjustmentLine_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Note_AdjustmentLine_UU, trxName, virtualColumns);
      /** if (T_Note_AdjustmentLine_UU == null)
        {
			setT_Note_AdjustmentLine_ID (0);
			setT_Note_Adjustment_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Note_AdjustmentLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_Note_AdjustmentLine[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount Amount in a defined currency
	*/
	public void setAmount (BigDecimal Amount)
	{
		set_ValueNoCheck (COLUMNNAME_Amount, Amount);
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

	/** Set 9.1 Note.
		@param NoteNo 9.1 Note
	*/
	public void setNoteNo (int NoteNo)
	{
		set_Value (COLUMNNAME_NoteNo, Integer.valueOf(NoteNo));
	}

	/** Get 9.1 Note.
		@return 9.1 Note	  */
	public int getNoteNo()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NoteNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Monthend Note Adjustment Process Line.
		@param T_Note_AdjustmentLine_ID Monthend Note Adjustment Process Line
	*/
	public void setT_Note_AdjustmentLine_ID (int T_Note_AdjustmentLine_ID)
	{
		if (T_Note_AdjustmentLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_Note_AdjustmentLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_Note_AdjustmentLine_ID, Integer.valueOf(T_Note_AdjustmentLine_ID));
	}

	/** Get Monthend Note Adjustment Process Line.
		@return Monthend Note Adjustment Process Line	  */
	public int getT_Note_AdjustmentLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Note_AdjustmentLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Note_AdjustmentLine_UU.
		@param T_Note_AdjustmentLine_UU T_Note_AdjustmentLine_UU
	*/
	public void setT_Note_AdjustmentLine_UU (String T_Note_AdjustmentLine_UU)
	{
		set_Value (COLUMNNAME_T_Note_AdjustmentLine_UU, T_Note_AdjustmentLine_UU);
	}

	/** Get T_Note_AdjustmentLine_UU.
		@return T_Note_AdjustmentLine_UU	  */
	public String getT_Note_AdjustmentLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_Note_AdjustmentLine_UU);
	}

	public I_T_Note_Adjustment getT_Note_Adjustment() throws RuntimeException
	{
		return (I_T_Note_Adjustment)MTable.get(getCtx(), I_T_Note_Adjustment.Table_ID)
			.getPO(getT_Note_Adjustment_ID(), get_TrxName());
	}

	/** Set Monthend Note Adjustment Process.
		@param T_Note_Adjustment_ID Monthend Note Adjustment Process
	*/
	public void setT_Note_Adjustment_ID (int T_Note_Adjustment_ID)
	{
		if (T_Note_Adjustment_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_Note_Adjustment_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_Note_Adjustment_ID, Integer.valueOf(T_Note_Adjustment_ID));
	}

	/** Get Monthend Note Adjustment Process.
		@return Monthend Note Adjustment Process	  */
	public int getT_Note_Adjustment_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Note_Adjustment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}