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
/** Generated Model for T_TDSSlab
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_TDSSlab extends PO implements I_T_TDSSlab, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240819L;

    /** Standard Constructor */
    public X_T_TDSSlab (Properties ctx, int T_TDSSlab_ID, String trxName)
    {
      super (ctx, T_TDSSlab_ID, trxName);
      /** if (T_TDSSlab_ID == 0)
        {
			setRangeFrom (Env.ZERO);
			setT_TDS_ID (0);
			setT_TDSSlab_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_TDSSlab (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_TDSSlab[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Range From.
		@param RangeFrom Range From	  */
	public void setRangeFrom (BigDecimal RangeFrom)
	{
		set_Value (COLUMNNAME_RangeFrom, RangeFrom);
	}

	/** Get Range From.
		@return Range From	  */
	public BigDecimal getRangeFrom () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RangeFrom);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set T_TDSSlab.
		@param T_TDSSlab_ID T_TDSSlab	  */
	public void setT_TDSSlab_ID (int T_TDSSlab_ID)
	{
		if (T_TDSSlab_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_TDSSlab_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_TDSSlab_ID, Integer.valueOf(T_TDSSlab_ID));
	}

	/** Get T_TDSSlab.
		@return T_TDSSlab	  */
	public int getT_TDSSlab_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDSSlab_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}