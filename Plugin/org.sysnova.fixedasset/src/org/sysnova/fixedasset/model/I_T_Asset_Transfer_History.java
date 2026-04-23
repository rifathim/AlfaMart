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
package org.sysnova.fixedasset.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_Asset_Transfer_History
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_Asset_Transfer_History 
{

    /** TableName=T_Asset_Transfer_History */
    public static final String Table_Name = "T_Asset_Transfer_History";

    /** AD_Table_ID=1000170 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name A_Asset_ID */
    public static final String COLUMNNAME_A_Asset_ID = "A_Asset_ID";

	/** Set Asset.
	  * Asset used internally or by customers
	  */
	public void setA_Asset_ID (int A_Asset_ID);

	/** Get Asset.
	  * Asset used internally or by customers
	  */
	public int getA_Asset_ID();

	public org.compiere.model.I_A_Asset getA_Asset() throws RuntimeException;

    /** Column name A_Asset_Transfer_ID */
    public static final String COLUMNNAME_A_Asset_Transfer_ID = "A_Asset_Transfer_ID";

	/** Set A_Asset_Transfer_ID	  */
	public void setA_Asset_Transfer_ID (int A_Asset_Transfer_ID);

	/** Get A_Asset_Transfer_ID	  */
	public int getA_Asset_Transfer_ID();

	public org.compiere.model.I_A_Asset_Transfer getA_Asset_Transfer() throws RuntimeException;

    /** Column name C_Activity_ID */
    public static final String COLUMNNAME_C_Activity_ID = "C_Activity_ID";

	/** Set Cost Center.
	  * Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID);

	/** Get Cost Center.
	  * Business Activity
	  */
	public int getC_Activity_ID();

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException;

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException;

    /** Column name InventoryNo */
    public static final String COLUMNNAME_InventoryNo = "InventoryNo";

	/** Set Inventory No	  */
	public void setInventoryNo (String InventoryNo);

	/** Get Inventory No	  */
	public String getInventoryNo();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name M_RequisitionLine_ID */
    public static final String COLUMNNAME_M_RequisitionLine_ID = "M_RequisitionLine_ID";

	/** Set Requisition Line.
	  * Material Requisition Line
	  */
	public void setM_RequisitionLine_ID (int M_RequisitionLine_ID);

	/** Get Requisition Line.
	  * Material Requisition Line
	  */
	public int getM_RequisitionLine_ID();

	public org.compiere.model.I_M_RequisitionLine getM_RequisitionLine() throws RuntimeException;

    /** Column name Organization_Name */
    public static final String COLUMNNAME_Organization_Name = "Organization_Name";

	/** Set Organization Name	  */
	public void setOrganization_Name (String Organization_Name);

	/** Get Organization Name	  */
	public String getOrganization_Name();

    /** Column name T_Asset_Transfer_History_ID */
    public static final String COLUMNNAME_T_Asset_Transfer_History_ID = "T_Asset_Transfer_History_ID";

	/** Set Asset Transfer History	  */
	public void setT_Asset_Transfer_History_ID (int T_Asset_Transfer_History_ID);

	/** Get Asset Transfer History	  */
	public int getT_Asset_Transfer_History_ID();

    /** Column name T_Asset_Transfer_History_UU */
    public static final String COLUMNNAME_T_Asset_Transfer_History_UU = "T_Asset_Transfer_History_UU";

	/** Set T_Asset_Transfer_History_UU	  */
	public void setT_Asset_Transfer_History_UU (String T_Asset_Transfer_History_UU);

	/** Get T_Asset_Transfer_History_UU	  */
	public String getT_Asset_Transfer_History_UU();

    /** Column name Transfer_Costcenter */
    public static final String COLUMNNAME_Transfer_Costcenter = "Transfer_Costcenter";

	/** Set Transfer Costcenter	  */
	public void setTransfer_Costcenter (String Transfer_Costcenter);

	/** Get Transfer Costcenter	  */
	public String getTransfer_Costcenter();

    /** Column name Transfer_Date */
    public static final String COLUMNNAME_Transfer_Date = "Transfer_Date";

	/** Set Transfer Date	  */
	public void setTransfer_Date (Timestamp Transfer_Date);

	/** Get Transfer Date	  */
	public Timestamp getTransfer_Date();

    /** Column name Transfer_Org_ID */
    public static final String COLUMNNAME_Transfer_Org_ID = "Transfer_Org_ID";

	/** Set Transfer Org_ID	  */
	public void setTransfer_Org_ID (int Transfer_Org_ID);

	/** Get Transfer Org_ID	  */
	public int getTransfer_Org_ID();

    /** Column name Transfer_Person */
    public static final String COLUMNNAME_Transfer_Person = "Transfer_Person";

	/** Set Transfer Person	  */
	public void setTransfer_Person (String Transfer_Person);

	/** Get Transfer Person	  */
	public String getTransfer_Person();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();
}
