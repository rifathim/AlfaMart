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
package org.sysnova.hr.model;

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_Holiday
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_Holiday")
public class X_T_HR_Holiday extends PO implements I_T_HR_Holiday, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250810L;

    /** Standard Constructor */
    public X_T_HR_Holiday (Properties ctx, int T_HR_Holiday_ID, String trxName)
    {
      super (ctx, T_HR_Holiday_ID, trxName);
      /** if (T_HR_Holiday_ID == 0)
        {
			setT_HR_Holiday_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Holiday (Properties ctx, int T_HR_Holiday_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Holiday_ID, trxName, virtualColumns);
      /** if (T_HR_Holiday_ID == 0)
        {
			setT_HR_Holiday_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Holiday (Properties ctx, String T_HR_Holiday_UU, String trxName)
    {
      super (ctx, T_HR_Holiday_UU, trxName);
      /** if (T_HR_Holiday_UU == null)
        {
			setT_HR_Holiday_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_Holiday (Properties ctx, String T_HR_Holiday_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_Holiday_UU, trxName, virtualColumns);
      /** if (T_HR_Holiday_UU == null)
        {
			setT_HR_Holiday_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Holiday (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_Holiday[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Year getC_Year() throws RuntimeException
	{
		return (org.compiere.model.I_C_Year)MTable.get(getCtx(), org.compiere.model.I_C_Year.Table_ID)
			.getPO(getC_Year_ID(), get_TrxName());
	}

	/** Set Year.
		@param C_Year_ID Calendar Year
	*/
	public void setC_Year_ID (int C_Year_ID)
	{
		if (C_Year_ID < 1)
			set_Value (COLUMNNAME_C_Year_ID, null);
		else
			set_Value (COLUMNNAME_C_Year_ID, Integer.valueOf(C_Year_ID));
	}

	/** Get Year.
		@return Calendar Year
	  */
	public int getC_Year_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Year_ID);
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

	/** Set Comment/Help.
		@param Help Comment or Hint
	*/
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp()
	{
		return (String)get_Value(COLUMNNAME_Help);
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

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set T_HR_Holiday.
		@param T_HR_Holiday_ID T_HR_Holiday
	*/
	public void setT_HR_Holiday_ID (int T_HR_Holiday_ID)
	{
		if (T_HR_Holiday_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_Holiday_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_Holiday_ID, Integer.valueOf(T_HR_Holiday_ID));
	}

	/** Get T_HR_Holiday.
		@return T_HR_Holiday	  */
	public int getT_HR_Holiday_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Holiday_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_Holiday_UU.
		@param T_HR_Holiday_UU T_HR_Holiday_UU
	*/
	public void setT_HR_Holiday_UU (String T_HR_Holiday_UU)
	{
		set_Value (COLUMNNAME_T_HR_Holiday_UU, T_HR_Holiday_UU);
	}

	/** Get T_HR_Holiday_UU.
		@return T_HR_Holiday_UU	  */
	public String getT_HR_Holiday_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_Holiday_UU);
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