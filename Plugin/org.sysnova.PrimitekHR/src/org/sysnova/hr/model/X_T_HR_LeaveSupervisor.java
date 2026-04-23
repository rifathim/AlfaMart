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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_HR_LeaveSupervisor
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_LeaveSupervisor")
public class X_T_HR_LeaveSupervisor extends PO implements I_T_HR_LeaveSupervisor, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250904L;

    /** Standard Constructor */
    public X_T_HR_LeaveSupervisor (Properties ctx, int T_HR_LeaveSupervisor_ID, String trxName)
    {
      super (ctx, T_HR_LeaveSupervisor_ID, trxName);
      /** if (T_HR_LeaveSupervisor_ID == 0)
        {
			setT_HR_LeaveSupervisor_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveSupervisor (Properties ctx, int T_HR_LeaveSupervisor_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveSupervisor_ID, trxName, virtualColumns);
      /** if (T_HR_LeaveSupervisor_ID == 0)
        {
			setT_HR_LeaveSupervisor_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveSupervisor (Properties ctx, String T_HR_LeaveSupervisor_UU, String trxName)
    {
      super (ctx, T_HR_LeaveSupervisor_UU, trxName);
      /** if (T_HR_LeaveSupervisor_UU == null)
        {
			setT_HR_LeaveSupervisor_ID (0);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_LeaveSupervisor (Properties ctx, String T_HR_LeaveSupervisor_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_LeaveSupervisor_UU, trxName, virtualColumns);
      /** if (T_HR_LeaveSupervisor_UU == null)
        {
			setT_HR_LeaveSupervisor_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_HR_LeaveSupervisor (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_HR_LeaveSupervisor[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_BPartner getC_BPartnerSR() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartnerSR_ID(), get_TrxName());
	}

	/** Set BPartner (Agent).
		@param C_BPartnerSR_ID Business Partner (Agent or Sales Rep)
	*/
	public void setC_BPartnerSR_ID (int C_BPartnerSR_ID)
	{
		if (C_BPartnerSR_ID < 1)
			set_Value (COLUMNNAME_C_BPartnerSR_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartnerSR_ID, Integer.valueOf(C_BPartnerSR_ID));
	}

	/** Get BPartner (Agent).
		@return Business Partner (Agent or Sales Rep)
	  */
	public int getC_BPartnerSR_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartnerSR_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/** Set Business Partner.
		@param C_BPartner_ID Identifies a Business Partner
	*/
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Finish Date.
		@param DateFinish Finish or (planned) completion date
	*/
	public void setDateFinish (Timestamp DateFinish)
	{
		set_Value (COLUMNNAME_DateFinish, DateFinish);
	}

	/** Get Finish Date.
		@return Finish or (planned) completion date
	  */
	public Timestamp getDateFinish()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFinish);
	}

	/** Set Date Start.
		@param DateStart Date Start for this Order
	*/
	public void setDateStart (Timestamp DateStart)
	{
		set_Value (COLUMNNAME_DateStart, DateStart);
	}

	/** Get Date Start.
		@return Date Start for this Order
	  */
	public Timestamp getDateStart()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateStart);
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

	/** Set T_HR_LeaveSupervisor.
		@param T_HR_LeaveSupervisor_ID T_HR_LeaveSupervisor
	*/
	public void setT_HR_LeaveSupervisor_ID (int T_HR_LeaveSupervisor_ID)
	{
		if (T_HR_LeaveSupervisor_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveSupervisor_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_LeaveSupervisor_ID, Integer.valueOf(T_HR_LeaveSupervisor_ID));
	}

	/** Get T_HR_LeaveSupervisor.
		@return T_HR_LeaveSupervisor	  */
	public int getT_HR_LeaveSupervisor_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_LeaveSupervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_LeaveSupervisor_UU.
		@param T_HR_LeaveSupervisor_UU T_HR_LeaveSupervisor_UU
	*/
	public void setT_HR_LeaveSupervisor_UU (String T_HR_LeaveSupervisor_UU)
	{
		set_Value (COLUMNNAME_T_HR_LeaveSupervisor_UU, T_HR_LeaveSupervisor_UU);
	}

	/** Get T_HR_LeaveSupervisor_UU.
		@return T_HR_LeaveSupervisor_UU	  */
	public String getT_HR_LeaveSupervisor_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_LeaveSupervisor_UU);
	}
}