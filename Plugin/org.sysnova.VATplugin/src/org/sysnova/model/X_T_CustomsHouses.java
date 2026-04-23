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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_CustomsHouses
 *  @author iDempiere (generated)
 *  @version Release 11 - $Id$ */
@org.adempiere.base.Model(table="T_CustomsHouses")
public class X_T_CustomsHouses extends PO implements I_T_CustomsHouses, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250316L;

    /** Standard Constructor */
    public X_T_CustomsHouses (Properties ctx, int T_CustomsHouses_ID, String trxName)
    {
      super (ctx, T_CustomsHouses_ID, trxName);
      /** if (T_CustomsHouses_ID == 0)
        {
			setT_CustomsHouses_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CustomsHouses (Properties ctx, int T_CustomsHouses_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_CustomsHouses_ID, trxName, virtualColumns);
      /** if (T_CustomsHouses_ID == 0)
        {
			setT_CustomsHouses_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CustomsHouses (Properties ctx, String T_CustomsHouses_UU, String trxName)
    {
      super (ctx, T_CustomsHouses_UU, trxName);
      /** if (T_CustomsHouses_UU == null)
        {
			setT_CustomsHouses_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CustomsHouses (Properties ctx, String T_CustomsHouses_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_CustomsHouses_UU, trxName, virtualColumns);
      /** if (T_CustomsHouses_UU == null)
        {
			setT_CustomsHouses_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_CustomsHouses (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_CustomsHouses[")
        .append(get_ID()).append(",Name=").append(getName()).append("]");
      return sb.toString();
    }

	/** Set AC Code.
		@param AC_Code AC Code
	*/
	public void setAC_Code (String AC_Code)
	{
		set_Value (COLUMNNAME_AC_Code, AC_Code);
	}

	/** Get AC Code.
		@return AC Code	  */
	public String getAC_Code()
	{
		return (String)get_Value(COLUMNNAME_AC_Code);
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

	/** Set Customs Houses.
		@param T_CustomsHouses_ID Customs Houses
	*/
	public void setT_CustomsHouses_ID (int T_CustomsHouses_ID)
	{
		if (T_CustomsHouses_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_CustomsHouses_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_CustomsHouses_ID, Integer.valueOf(T_CustomsHouses_ID));
	}

	/** Get Customs Houses.
		@return Customs Houses	  */
	public int getT_CustomsHouses_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CustomsHouses_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_CustomsHouses_UU.
		@param T_CustomsHouses_UU T_CustomsHouses_UU
	*/
	public void setT_CustomsHouses_UU (String T_CustomsHouses_UU)
	{
		set_Value (COLUMNNAME_T_CustomsHouses_UU, T_CustomsHouses_UU);
	}

	/** Get T_CustomsHouses_UU.
		@return T_CustomsHouses_UU	  */
	public String getT_CustomsHouses_UU()
	{
		return (String)get_Value(COLUMNNAME_T_CustomsHouses_UU);
	}

	/** Set Code.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Code.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}