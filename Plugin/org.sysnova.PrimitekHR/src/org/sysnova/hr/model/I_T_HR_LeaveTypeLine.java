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

/** Generated Interface for T_HR_LeaveTypeLine
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_HR_LeaveTypeLine 
{

    /** TableName=T_HR_LeaveTypeLine */
    public static final String Table_Name = "T_HR_LeaveTypeLine";

    /** AD_Table_ID=1000117 */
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

    /** Column name EmploymentStatus */
    public static final String COLUMNNAME_EmploymentStatus = "EmploymentStatus";

	/** Set Employment Status	  */
	public void setEmploymentStatus (String EmploymentStatus);

	/** Get Employment Status	  */
	public String getEmploymentStatus();

    /** Column name Frequency */
    public static final String COLUMNNAME_Frequency = "Frequency";

	/** Set Frequency.
	  * Frequency of events
	  */
	public void setFrequency (int Frequency);

	/** Get Frequency.
	  * Frequency of events
	  */
	public int getFrequency();

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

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

    /** Column name LeaveFrequencyType */
    public static final String COLUMNNAME_LeaveFrequencyType = "LeaveFrequencyType";

	/** Set Leave Frequency Type.
	  * Frequency of event
	  */
	public void setLeaveFrequencyType (String LeaveFrequencyType);

	/** Get Leave Frequency Type.
	  * Frequency of event
	  */
	public String getLeaveFrequencyType();

    /** Column name LeavePaymentType */
    public static final String COLUMNNAME_LeavePaymentType = "LeavePaymentType";

	/** Set Leave Payment Type.
	  * Frequency of event
	  */
	public void setLeavePaymentType (String LeavePaymentType);

	/** Get Leave Payment Type.
	  * Frequency of event
	  */
	public String getLeavePaymentType();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();

    /** Column name T_HR_LeaveTypeLine_ID */
    public static final String COLUMNNAME_T_HR_LeaveTypeLine_ID = "T_HR_LeaveTypeLine_ID";

	/** Set T_HR_LeaveTypeLine	  */
	public void setT_HR_LeaveTypeLine_ID (int T_HR_LeaveTypeLine_ID);

	/** Get T_HR_LeaveTypeLine	  */
	public int getT_HR_LeaveTypeLine_ID();

    /** Column name T_HR_LeaveTypeLine_UU */
    public static final String COLUMNNAME_T_HR_LeaveTypeLine_UU = "T_HR_LeaveTypeLine_UU";

	/** Set T_HR_LeaveTypeLine_UU	  */
	public void setT_HR_LeaveTypeLine_UU (String T_HR_LeaveTypeLine_UU);

	/** Get T_HR_LeaveTypeLine_UU	  */
	public String getT_HR_LeaveTypeLine_UU();

    /** Column name T_HR_LeaveType_ID */
    public static final String COLUMNNAME_T_HR_LeaveType_ID = "T_HR_LeaveType_ID";

	/** Set T_HR_LeaveType	  */
	public void setT_HR_LeaveType_ID (int T_HR_LeaveType_ID);

	/** Get T_HR_LeaveType	  */
	public int getT_HR_LeaveType_ID();

	public I_T_HR_LeaveType getT_HR_LeaveType() throws RuntimeException;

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

    /** Column name User2_ID */
    public static final String COLUMNNAME_User2_ID = "User2_ID";

	/** Set User Element List 2.
	  * User defined list element #2
	  */
	public void setUser2_ID (int User2_ID);

	/** Get User Element List 2.
	  * User defined list element #2
	  */
	public int getUser2_ID();

	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException;

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name isProrated */
    public static final String COLUMNNAME_isProrated = "isProrated";

	/** Set isProrated	  */
	public void setisProrated (boolean isProrated);

	/** Get isProrated	  */
	public boolean isProrated();
}
