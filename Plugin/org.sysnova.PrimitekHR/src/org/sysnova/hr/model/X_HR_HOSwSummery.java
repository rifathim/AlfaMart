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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_HOSwSummery
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="HR_HOSwSummery")
public class X_HR_HOSwSummery extends PO implements I_HR_HOSwSummery, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250729L;

    /** Standard Constructor */
    public X_HR_HOSwSummery (Properties ctx, int HR_HOSwSummery_ID, String trxName)
    {
      super (ctx, HR_HOSwSummery_ID, trxName);
      /** if (HR_HOSwSummery_ID == 0)
        {
			setHR_HOSwSummery_ID (0);
			setIsApproved (false);
// N
			setIsSentForApproval (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_HR_HOSwSummery (Properties ctx, int HR_HOSwSummery_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_HOSwSummery_ID, trxName, virtualColumns);
      /** if (HR_HOSwSummery_ID == 0)
        {
			setHR_HOSwSummery_ID (0);
			setIsApproved (false);
// N
			setIsSentForApproval (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_HR_HOSwSummery (Properties ctx, String HR_HOSwSummery_UU, String trxName)
    {
      super (ctx, HR_HOSwSummery_UU, trxName);
      /** if (HR_HOSwSummery_UU == null)
        {
			setHR_HOSwSummery_ID (0);
			setIsApproved (false);
// N
			setIsSentForApproval (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_HR_HOSwSummery (Properties ctx, String HR_HOSwSummery_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_HOSwSummery_UU, trxName, virtualColumns);
      /** if (HR_HOSwSummery_UU == null)
        {
			setHR_HOSwSummery_ID (0);
			setIsApproved (false);
// N
			setIsSentForApproval (false);
// N
        } */
    }

    /** Load Constructor */
    public X_HR_HOSwSummery (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_HR_HOSwSummery[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Card_No.
		@param Card_No Card_No
	*/
	public void setCard_No (String Card_No)
	{
		set_Value (COLUMNNAME_Card_No, Card_No);
	}

	/** Get Card_No.
		@return Card_No	  */
	public String getCard_No()
	{
		return (String)get_Value(COLUMNNAME_Card_No);
	}

	/** Set Date From.
		@param DateFrom Starting date for a range
	*/
	public void setDateFrom (Timestamp DateFrom)
	{
		set_Value (COLUMNNAME_DateFrom, DateFrom);
	}

	/** Get Date From.
		@return Starting date for a range
	  */
	public Timestamp getDateFrom()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFrom);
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

	/** Set Dept.
		@param Dept Dept
	*/
	public void setDept (String Dept)
	{
		set_Value (COLUMNNAME_Dept, Dept);
	}

	/** Get Dept.
		@return Dept	  */
	public String getDept()
	{
		return (String)get_Value(COLUMNNAME_Dept);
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

	/** Set HR_HOSwSummery.
		@param HR_HOSwSummery_ID HR_HOSwSummery
	*/
	public void setHR_HOSwSummery_ID (int HR_HOSwSummery_ID)
	{
		if (HR_HOSwSummery_ID < 1)
			set_ValueNoCheck (COLUMNNAME_HR_HOSwSummery_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_HR_HOSwSummery_ID, Integer.valueOf(HR_HOSwSummery_ID));
	}

	/** Get HR_HOSwSummery.
		@return HR_HOSwSummery	  */
	public int getHR_HOSwSummery_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_HOSwSummery_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_HOSwSummery_UU.
		@param HR_HOSwSummery_UU HR_HOSwSummery_UU
	*/
	public void setHR_HOSwSummery_UU (String HR_HOSwSummery_UU)
	{
		set_Value (COLUMNNAME_HR_HOSwSummery_UU, HR_HOSwSummery_UU);
	}

	/** Get HR_HOSwSummery_UU.
		@return HR_HOSwSummery_UU	  */
	public String getHR_HOSwSummery_UU()
	{
		return (String)get_Value(COLUMNNAME_HR_HOSwSummery_UU);
	}

	/** Set Approved.
		@param IsApproved Indicates if this document requires approval
	*/
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved()
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Sent For Approval.
		@param IsSentForApproval Sent For Approval
	*/
	public void setIsSentForApproval (boolean IsSentForApproval)
	{
		set_Value (COLUMNNAME_IsSentForApproval, Boolean.valueOf(IsSentForApproval));
	}

	/** Get Sent For Approval.
		@return Sent For Approval	  */
	public boolean isSentForApproval()
	{
		Object oo = get_Value(COLUMNNAME_IsSentForApproval);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Late.
		@param Late Late
	*/
	public void setLate (String Late)
	{
		set_Value (COLUMNNAME_Late, Late);
	}

	/** Get Late.
		@return Late	  */
	public String getLate()
	{
		return (String)get_Value(COLUMNNAME_Late);
	}

	/** Set MaxEntry.
		@param MaxEntry MaxEntry
	*/
	public void setMaxEntry (Timestamp MaxEntry)
	{
		set_Value (COLUMNNAME_MaxEntry, MaxEntry);
	}

	/** Get MaxEntry.
		@return MaxEntry	  */
	public Timestamp getMaxEntry()
	{
		return (Timestamp)get_Value(COLUMNNAME_MaxEntry);
	}

	/** Set MinEntry.
		@param MinEntry MinEntry
	*/
	public void setMinEntry (Timestamp MinEntry)
	{
		set_Value (COLUMNNAME_MinEntry, MinEntry);
	}

	/** Get MinEntry.
		@return MinEntry	  */
	public Timestamp getMinEntry()
	{
		return (Timestamp)get_Value(COLUMNNAME_MinEntry);
	}

	/** Set OldMaxEntry.
		@param OldMaxEntry OldMaxEntry
	*/
	public void setOldMaxEntry (Timestamp OldMaxEntry)
	{
		set_Value (COLUMNNAME_OldMaxEntry, OldMaxEntry);
	}

	/** Get OldMaxEntry.
		@return OldMaxEntry	  */
	public Timestamp getOldMaxEntry()
	{
		return (Timestamp)get_Value(COLUMNNAME_OldMaxEntry);
	}

	/** Set OldMinEntry.
		@param OldMinEntry OldMinEntry
	*/
	public void setOldMinEntry (Timestamp OldMinEntry)
	{
		set_Value (COLUMNNAME_OldMinEntry, OldMinEntry);
	}

	/** Get OldMinEntry.
		@return OldMinEntry	  */
	public Timestamp getOldMinEntry()
	{
		return (Timestamp)get_Value(COLUMNNAME_OldMinEntry);
	}

	/** Set Point.
		@param Point Point
	*/
	public void setPoint (BigDecimal Point)
	{
		set_Value (COLUMNNAME_Point, Point);
	}

	/** Get Point.
		@return Point	  */
	public BigDecimal getPoint()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Point);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Reason.
		@param Reason Reason
	*/
	public void setReason (String Reason)
	{
		set_Value (COLUMNNAME_Reason, Reason);
	}

	/** Get Reason.
		@return Reason	  */
	public String getReason()
	{
		return (String)get_Value(COLUMNNAME_Reason);
	}

	/** Set Remarks.
		@param Remarks Remarks
	*/
	public void setRemarks (String Remarks)
	{
		set_Value (COLUMNNAME_Remarks, Remarks);
	}

	/** Get Remarks.
		@return Remarks	  */
	public String getRemarks()
	{
		return (String)get_Value(COLUMNNAME_Remarks);
	}

	public org.compiere.model.I_AD_User getSupervisor() throws RuntimeException
	{
		return (org.compiere.model.I_AD_User)MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_ID)
			.getPO(getSupervisor_ID(), get_TrxName());
	}

	/** Set Supervisor.
		@param Supervisor_ID Supervisor for this user/organization - used for escalation and approval
	*/
	public void setSupervisor_ID (int Supervisor_ID)
	{
		if (Supervisor_ID < 1)
			set_Value (COLUMNNAME_Supervisor_ID, null);
		else
			set_Value (COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/** Get Supervisor.
		@return Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Work_No.
		@param Work_No Work_No
	*/
	public void setWork_No (String Work_No)
	{
		set_Value (COLUMNNAME_Work_No, Work_No);
	}

	/** Get Work_No.
		@return Work_No	  */
	public String getWork_No()
	{
		return (String)get_Value(COLUMNNAME_Work_No);
	}
}