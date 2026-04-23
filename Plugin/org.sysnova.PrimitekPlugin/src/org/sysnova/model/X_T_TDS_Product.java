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

/** Generated Model for T_TDS_Product
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_TDS_Product")
public class X_T_TDS_Product extends PO implements I_T_TDS_Product, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260107L;

    /** Standard Constructor */
    public X_T_TDS_Product (Properties ctx, int T_TDS_Product_ID, String trxName)
    {
      super (ctx, T_TDS_Product_ID, trxName);
      /** if (T_TDS_Product_ID == 0)
        {
			setM_Product_ID (0);
			setT_TDS_ID (0);
			setT_TDS_Product_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_TDS_Product (Properties ctx, int T_TDS_Product_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_TDS_Product_ID, trxName, virtualColumns);
      /** if (T_TDS_Product_ID == 0)
        {
			setM_Product_ID (0);
			setT_TDS_ID (0);
			setT_TDS_Product_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_TDS_Product (Properties ctx, String T_TDS_Product_UU, String trxName)
    {
      super (ctx, T_TDS_Product_UU, trxName);
      /** if (T_TDS_Product_UU == null)
        {
			setM_Product_ID (0);
			setT_TDS_ID (0);
			setT_TDS_Product_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_TDS_Product (Properties ctx, String T_TDS_Product_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_TDS_Product_UU, trxName, virtualColumns);
      /** if (T_TDS_Product_UU == null)
        {
			setM_Product_ID (0);
			setT_TDS_ID (0);
			setT_TDS_Product_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_TDS_Product (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_TDS_Product[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set T_TDS.
		@param T_TDS_ID T_TDS
	*/
	public void setT_TDS_ID (int T_TDS_ID)
	{
		if (T_TDS_ID < 1)
			set_Value (COLUMNNAME_T_TDS_ID, null);
		else
			set_Value (COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}

	/** Get T_TDS.
		@return T_TDS	  */
	public int getT_TDS_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_TDS_Product.
		@param T_TDS_Product_ID T_TDS_Product
	*/
	public void setT_TDS_Product_ID (int T_TDS_Product_ID)
	{
		if (T_TDS_Product_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_TDS_Product_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_TDS_Product_ID, Integer.valueOf(T_TDS_Product_ID));
	}

	/** Get T_TDS_Product.
		@return T_TDS_Product	  */
	public int getT_TDS_Product_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set t_tds_Product_UU.
		@param t_tds_Product_UU t_tds_Product_UU
	*/
	public void sett_tds_Product_UU (String t_tds_Product_UU)
	{
		set_Value (COLUMNNAME_t_tds_Product_UU, t_tds_Product_UU);
	}

	/** Get t_tds_Product_UU.
		@return t_tds_Product_UU	  */
	public String gett_tds_Product_UU()
	{
		return (String)get_Value(COLUMNNAME_t_tds_Product_UU);
	}
}