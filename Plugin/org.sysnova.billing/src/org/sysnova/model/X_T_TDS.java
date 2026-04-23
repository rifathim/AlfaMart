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
import org.compiere.util.Env;
import org.compiere.model.*;
/** Generated Model for T_TDS
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_TDS extends PO implements I_T_TDS, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240819L;

    /** Standard Constructor */
    public X_T_TDS (Properties ctx, int T_TDS_ID, String trxName)
    {
      super (ctx, T_TDS_ID, trxName);
      /** if (T_TDS_ID == 0)
        {
			setLaw (null);
			setName (null);
			setT_TDS_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Load Constructor */
    public X_T_TDS (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_TDS[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Invoice Financing Amt.
		@param invoicefinancingAmt Invoice Financing Amt	  */
	public void setinvoicefinancingAmt (BigDecimal invoicefinancingAmt)
	{
		set_Value (COLUMNNAME_invoicefinancingAmt, invoicefinancingAmt);
	}

	/** Get Invoice Financing Amt.
		@return Invoice Financing Amt	  */
	public BigDecimal getinvoicefinancingAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_invoicefinancingAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Is Invoice Financing.
		@param Isinvoicefinancing 
		Is Invoice Financing
	  */
	public void setIsinvoicefinancing (boolean Isinvoicefinancing)
	{
		set_Value (COLUMNNAME_Isinvoicefinancing, Boolean.valueOf(Isinvoicefinancing));
	}

	/** Get Is Invoice Financing.
		@return Is Invoice Financing
	  */
	public boolean isinvoicefinancing () 
	{
		Object oo = get_Value(COLUMNNAME_Isinvoicefinancing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Law.
		@param Law 
		Alphanumeric identifier of the entity
	  */
	public void setLaw (String Law)
	{
		set_Value (COLUMNNAME_Law, Law);
	}

	/** Get Law.
		@return Alphanumeric identifier of the entity
	  */
	public String getLaw () 
	{
		return (String)get_Value(COLUMNNAME_Law);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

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

	/** Set Valid from.
		@param ValidFrom 
		Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
	}
}