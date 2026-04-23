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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LT_Retest_History
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_LT_Retest_History 
{

    /** TableName=LT_Retest_History */
    public static final String Table_Name = "LT_Retest_History";

    /** AD_Table_ID=1000145 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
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

    /** Column name LT_Analysis_ID */
    public static final String COLUMNNAME_LT_Analysis_ID = "LT_Analysis_ID";

	/** Set LT_Analysis	  */
	public void setLT_Analysis_ID (int LT_Analysis_ID);

	/** Get LT_Analysis	  */
	public int getLT_Analysis_ID();

	public I_LT_Analysis getLT_Analysis() throws RuntimeException;

    /** Column name LT_Retest_History_ID */
    public static final String COLUMNNAME_LT_Retest_History_ID = "LT_Retest_History_ID";

	/** Set Retest History	  */
	public void setLT_Retest_History_ID (int LT_Retest_History_ID);

	/** Get Retest History	  */
	public int getLT_Retest_History_ID();

    /** Column name LT_Retest_History_UU */
    public static final String COLUMNNAME_LT_Retest_History_UU = "LT_Retest_History_UU";

	/** Set LT_Retest_History_UU	  */
	public void setLT_Retest_History_UU (String LT_Retest_History_UU);

	/** Get LT_Retest_History_UU	  */
	public String getLT_Retest_History_UU();

    /** Column name LT_Retest_ID */
    public static final String COLUMNNAME_LT_Retest_ID = "LT_Retest_ID";

	/** Set Retest	  */
	public void setLT_Retest_ID (int LT_Retest_ID);

	/** Get Retest	  */
	public int getLT_Retest_ID();

	public I_LT_Retest getLT_Retest() throws RuntimeException;

    /** Column name LT_SampleRegistration_ID */
    public static final String COLUMNNAME_LT_SampleRegistration_ID = "LT_SampleRegistration_ID";

	/** Set LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID);

	/** Get LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID();

	public I_LT_SampleRegistration getLT_SampleRegistration() throws RuntimeException;

    /** Column name retestDate */
    public static final String COLUMNNAME_retestDate = "retestDate";

	/** Set retestDate	  */
	public void setretestDate (Timestamp retestDate);

	/** Get retestDate	  */
	public Timestamp getretestDate();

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
}
