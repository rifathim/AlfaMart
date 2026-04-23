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
package org.sysnova.fixedasset.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_Asset_Transfer_History
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_Asset_Transfer_History")
public class X_T_Asset_Transfer_History extends PO implements I_T_Asset_Transfer_History, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260409L;

    /** Standard Constructor */
    public X_T_Asset_Transfer_History (Properties ctx, int T_Asset_Transfer_History_ID, String trxName)
    {
      super (ctx, T_Asset_Transfer_History_ID, trxName);
      /** if (T_Asset_Transfer_History_ID == 0)
        {
			setA_Asset_ID (0);
			setT_Asset_Transfer_History_ID (0);
			setTransfer_Date (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_T_Asset_Transfer_History (Properties ctx, int T_Asset_Transfer_History_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Asset_Transfer_History_ID, trxName, virtualColumns);
      /** if (T_Asset_Transfer_History_ID == 0)
        {
			setA_Asset_ID (0);
			setT_Asset_Transfer_History_ID (0);
			setTransfer_Date (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_T_Asset_Transfer_History (Properties ctx, String T_Asset_Transfer_History_UU, String trxName)
    {
      super (ctx, T_Asset_Transfer_History_UU, trxName);
      /** if (T_Asset_Transfer_History_UU == null)
        {
			setA_Asset_ID (0);
			setT_Asset_Transfer_History_ID (0);
			setTransfer_Date (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Standard Constructor */
    public X_T_Asset_Transfer_History (Properties ctx, String T_Asset_Transfer_History_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_Asset_Transfer_History_UU, trxName, virtualColumns);
      /** if (T_Asset_Transfer_History_UU == null)
        {
			setA_Asset_ID (0);
			setT_Asset_Transfer_History_ID (0);
			setTransfer_Date (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Load Constructor */
    public X_T_Asset_Transfer_History (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_Asset_Transfer_History[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_A_Asset getA_Asset() throws RuntimeException
	{
		return (org.compiere.model.I_A_Asset)MTable.get(getCtx(), org.compiere.model.I_A_Asset.Table_ID)
			.getPO(getA_Asset_ID(), get_TrxName());
	}

	/** Set Asset.
		@param A_Asset_ID Asset used internally or by customers
	*/
	public void setA_Asset_ID (int A_Asset_ID)
	{
		if (A_Asset_ID < 1)
			set_Value (COLUMNNAME_A_Asset_ID, null);
		else
			set_Value (COLUMNNAME_A_Asset_ID, Integer.valueOf(A_Asset_ID));
	}

	/** Get Asset.
		@return Asset used internally or by customers
	  */
	public int getA_Asset_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_A_Asset_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_A_Asset_Transfer getA_Asset_Transfer() throws RuntimeException
	{
		return (org.compiere.model.I_A_Asset_Transfer)MTable.get(getCtx(), org.compiere.model.I_A_Asset_Transfer.Table_ID)
			.getPO(getA_Asset_Transfer_ID(), get_TrxName());
	}

	/** Set A_Asset_Transfer_ID.
		@param A_Asset_Transfer_ID A_Asset_Transfer_ID
	*/
	public void setA_Asset_Transfer_ID (int A_Asset_Transfer_ID)
	{
		if (A_Asset_Transfer_ID < 1)
			set_Value (COLUMNNAME_A_Asset_Transfer_ID, null);
		else
			set_Value (COLUMNNAME_A_Asset_Transfer_ID, Integer.valueOf(A_Asset_Transfer_ID));
	}

	/** Get A_Asset_Transfer_ID.
		@return A_Asset_Transfer_ID	  */
	public int getA_Asset_Transfer_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_A_Asset_Transfer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException
	{
		return (org.compiere.model.I_C_Activity)MTable.get(getCtx(), org.compiere.model.I_C_Activity.Table_ID)
			.getPO(getC_Activity_ID(), get_TrxName());
	}

	/** Set Cost Center.
		@param C_Activity_ID Business Activity
	*/
	public void setC_Activity_ID (int C_Activity_ID)
	{
		if (C_Activity_ID < 1)
			set_Value (COLUMNNAME_C_Activity_ID, null);
		else
			set_Value (COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/** Get Cost Center.
		@return Business Activity
	  */
	public int getC_Activity_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Employee)MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
			.getPO(getHR_Employee_ID(), get_TrxName());
	}

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee
	*/
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1)
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Inventory No.
		@param InventoryNo Inventory No
	*/
	public void setInventoryNo (String InventoryNo)
	{
		set_Value (COLUMNNAME_InventoryNo, InventoryNo);
	}

	/** Get Inventory No.
		@return Inventory No	  */
	public String getInventoryNo()
	{
		return (String)get_Value(COLUMNNAME_InventoryNo);
	}

	public org.compiere.model.I_M_RequisitionLine getM_RequisitionLine() throws RuntimeException
	{
		return (org.compiere.model.I_M_RequisitionLine)MTable.get(getCtx(), org.compiere.model.I_M_RequisitionLine.Table_ID)
			.getPO(getM_RequisitionLine_ID(), get_TrxName());
	}

	/** Set Requisition Line.
		@param M_RequisitionLine_ID Material Requisition Line
	*/
	public void setM_RequisitionLine_ID (int M_RequisitionLine_ID)
	{
		if (M_RequisitionLine_ID < 1)
			set_Value (COLUMNNAME_M_RequisitionLine_ID, null);
		else
			set_Value (COLUMNNAME_M_RequisitionLine_ID, Integer.valueOf(M_RequisitionLine_ID));
	}

	/** Get Requisition Line.
		@return Material Requisition Line
	  */
	public int getM_RequisitionLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_RequisitionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Organization Name.
		@param Organization_Name Organization Name
	*/
	public void setOrganization_Name (String Organization_Name)
	{
		set_Value (COLUMNNAME_Organization_Name, Organization_Name);
	}

	/** Get Organization Name.
		@return Organization Name	  */
	public String getOrganization_Name()
	{
		return (String)get_Value(COLUMNNAME_Organization_Name);
	}

	/** Set Asset Transfer History.
		@param T_Asset_Transfer_History_ID Asset Transfer History
	*/
	public void setT_Asset_Transfer_History_ID (int T_Asset_Transfer_History_ID)
	{
		if (T_Asset_Transfer_History_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_Asset_Transfer_History_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_Asset_Transfer_History_ID, Integer.valueOf(T_Asset_Transfer_History_ID));
	}

	/** Get Asset Transfer History.
		@return Asset Transfer History	  */
	public int getT_Asset_Transfer_History_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Asset_Transfer_History_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Asset_Transfer_History_UU.
		@param T_Asset_Transfer_History_UU T_Asset_Transfer_History_UU
	*/
	public void setT_Asset_Transfer_History_UU (String T_Asset_Transfer_History_UU)
	{
		set_Value (COLUMNNAME_T_Asset_Transfer_History_UU, T_Asset_Transfer_History_UU);
	}

	/** Get T_Asset_Transfer_History_UU.
		@return T_Asset_Transfer_History_UU	  */
	public String getT_Asset_Transfer_History_UU()
	{
		return (String)get_Value(COLUMNNAME_T_Asset_Transfer_History_UU);
	}

	/** Set Transfer Costcenter.
		@param Transfer_Costcenter Transfer Costcenter
	*/
	public void setTransfer_Costcenter (String Transfer_Costcenter)
	{
		set_Value (COLUMNNAME_Transfer_Costcenter, Transfer_Costcenter);
	}

	/** Get Transfer Costcenter.
		@return Transfer Costcenter	  */
	public String getTransfer_Costcenter()
	{
		return (String)get_Value(COLUMNNAME_Transfer_Costcenter);
	}

	/** Set Transfer Date.
		@param Transfer_Date Transfer Date
	*/
	public void setTransfer_Date (Timestamp Transfer_Date)
	{
		set_Value (COLUMNNAME_Transfer_Date, Transfer_Date);
	}

	/** Get Transfer Date.
		@return Transfer Date	  */
	public Timestamp getTransfer_Date()
	{
		return (Timestamp)get_Value(COLUMNNAME_Transfer_Date);
	}

	/** Set Transfer Org_ID.
		@param Transfer_Org_ID Transfer Org_ID
	*/
	public void setTransfer_Org_ID (int Transfer_Org_ID)
	{
		if (Transfer_Org_ID < 1)
			set_Value (COLUMNNAME_Transfer_Org_ID, null);
		else
			set_Value (COLUMNNAME_Transfer_Org_ID, Integer.valueOf(Transfer_Org_ID));
	}

	/** Get Transfer Org_ID.
		@return Transfer Org_ID	  */
	public int getTransfer_Org_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Transfer_Org_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Transfer Person.
		@param Transfer_Person Transfer Person
	*/
	public void setTransfer_Person (String Transfer_Person)
	{
		set_Value (COLUMNNAME_Transfer_Person, Transfer_Person);
	}

	/** Get Transfer Person.
		@return Transfer Person	  */
	public String getTransfer_Person()
	{
		return (String)get_Value(COLUMNNAME_Transfer_Person);
	}
}