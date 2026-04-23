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
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_HOSwSummery
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_HR_HOSwSummery 
{

    /** TableName=HR_HOSwSummery */
    public static final String Table_Name = "HR_HOSwSummery";

    /** AD_Table_ID=1000111 */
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

    /** Column name Card_No */
    public static final String COLUMNNAME_Card_No = "Card_No";

	/** Set Card_No	  */
	public void setCard_No (String Card_No);

	/** Get Card_No	  */
	public String getCard_No();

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

    /** Column name DateFrom */
    public static final String COLUMNNAME_DateFrom = "DateFrom";

	/** Set Date From.
	  * Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom);

	/** Get Date From.
	  * Starting date for a range
	  */
	public Timestamp getDateFrom();

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();

    /** Column name Dept */
    public static final String COLUMNNAME_Dept = "Dept";

	/** Set Dept	  */
	public void setDept (String Dept);

	/** Get Dept	  */
	public String getDept();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name HR_HOSwSummery_ID */
    public static final String COLUMNNAME_HR_HOSwSummery_ID = "HR_HOSwSummery_ID";

	/** Set HR_HOSwSummery	  */
	public void setHR_HOSwSummery_ID (int HR_HOSwSummery_ID);

	/** Get HR_HOSwSummery	  */
	public int getHR_HOSwSummery_ID();

    /** Column name HR_HOSwSummery_UU */
    public static final String COLUMNNAME_HR_HOSwSummery_UU = "HR_HOSwSummery_UU";

	/** Set HR_HOSwSummery_UU	  */
	public void setHR_HOSwSummery_UU (String HR_HOSwSummery_UU);

	/** Get HR_HOSwSummery_UU	  */
	public String getHR_HOSwSummery_UU();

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

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name IsSentForApproval */
    public static final String COLUMNNAME_IsSentForApproval = "IsSentForApproval";

	/** Set Sent For Approval	  */
	public void setIsSentForApproval (boolean IsSentForApproval);

	/** Get Sent For Approval	  */
	public boolean isSentForApproval();

    /** Column name Late */
    public static final String COLUMNNAME_Late = "Late";

	/** Set Late	  */
	public void setLate (String Late);

	/** Get Late	  */
	public String getLate();

    /** Column name MaxEntry */
    public static final String COLUMNNAME_MaxEntry = "MaxEntry";

	/** Set MaxEntry	  */
	public void setMaxEntry (Timestamp MaxEntry);

	/** Get MaxEntry	  */
	public Timestamp getMaxEntry();

    /** Column name MinEntry */
    public static final String COLUMNNAME_MinEntry = "MinEntry";

	/** Set MinEntry	  */
	public void setMinEntry (Timestamp MinEntry);

	/** Get MinEntry	  */
	public Timestamp getMinEntry();

    /** Column name OldMaxEntry */
    public static final String COLUMNNAME_OldMaxEntry = "OldMaxEntry";

	/** Set OldMaxEntry	  */
	public void setOldMaxEntry (Timestamp OldMaxEntry);

	/** Get OldMaxEntry	  */
	public Timestamp getOldMaxEntry();

    /** Column name OldMinEntry */
    public static final String COLUMNNAME_OldMinEntry = "OldMinEntry";

	/** Set OldMinEntry	  */
	public void setOldMinEntry (Timestamp OldMinEntry);

	/** Get OldMinEntry	  */
	public Timestamp getOldMinEntry();

    /** Column name Point */
    public static final String COLUMNNAME_Point = "Point";

	/** Set Point	  */
	public void setPoint (BigDecimal Point);

	/** Get Point	  */
	public BigDecimal getPoint();

    /** Column name Reason */
    public static final String COLUMNNAME_Reason = "Reason";

	/** Set Reason	  */
	public void setReason (String Reason);

	/** Get Reason	  */
	public String getReason();

    /** Column name Remarks */
    public static final String COLUMNNAME_Remarks = "Remarks";

	/** Set Remarks	  */
	public void setRemarks (String Remarks);

	/** Get Remarks	  */
	public String getRemarks();

    /** Column name Supervisor_ID */
    public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	/** Set Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID);

	/** Get Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID();

	public org.compiere.model.I_AD_User getSupervisor() throws RuntimeException;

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

    /** Column name Work_No */
    public static final String COLUMNNAME_Work_No = "Work_No";

	/** Set Work_No	  */
	public void setWork_No (String Work_No);

	/** Get Work_No	  */
	public String getWork_No();
}
