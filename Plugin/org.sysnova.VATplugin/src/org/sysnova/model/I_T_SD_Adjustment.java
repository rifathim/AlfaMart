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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_SD_Adjustment
 *  @author iDempiere (generated) 
 *  @version Release 11
 */
@SuppressWarnings("all")
public interface I_T_SD_Adjustment 
{

    /** TableName=T_SD_Adjustment */
    public static final String Table_Name = "T_SD_Adjustment";

    /** AD_Table_ID=1000028 */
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

	/** Set BIN.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get BIN.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name AdjustSDAmount */
    public static final String COLUMNNAME_AdjustSDAmount = "AdjustSDAmount";

	/** Set AdjustSDAmount	  */
	public void setAdjustSDAmount (BigDecimal AdjustSDAmount);

	/** Get AdjustSDAmount	  */
	public BigDecimal getAdjustSDAmount();

    /** Column name AdjustSDAmountInTaka */
    public static final String COLUMNNAME_AdjustSDAmountInTaka = "AdjustSDAmountInTaka";

	/** Set AdjustSDAmountInTaka	  */
	public void setAdjustSDAmountInTaka (String AdjustSDAmountInTaka);

	/** Get AdjustSDAmountInTaka	  */
	public String getAdjustSDAmountInTaka();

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

    /** Column name DateAcct */
    public static final String COLUMNNAME_DateAcct = "DateAcct";

	/** Set Account Date.
	  * Accounting Date
	  */
	public void setDateAcct (Timestamp DateAcct);

	/** Get Account Date.
	  * Accounting Date
	  */
	public Timestamp getDateAcct();

    /** Column name DateExport */
    public static final String COLUMNNAME_DateExport = "DateExport";

	/** Set Date Export	  */
	public void setDateExport (Timestamp DateExport);

	/** Get Date Export	  */
	public Timestamp getDateExport();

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

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name SupplementaryDutyAmt */
    public static final String COLUMNNAME_SupplementaryDutyAmt = "SupplementaryDutyAmt";

	/** Set SupplementaryDuty (SD) Amount	  */
	public void setSupplementaryDutyAmt (BigDecimal SupplementaryDutyAmt);

	/** Get SupplementaryDuty (SD) Amount	  */
	public BigDecimal getSupplementaryDutyAmt();

    /** Column name SupplementaryDutyAmtInTaka */
    public static final String COLUMNNAME_SupplementaryDutyAmtInTaka = "SupplementaryDutyAmtInTaka";

	/** Set SupplementaryDutyAmtInTaka	  */
	public void setSupplementaryDutyAmtInTaka (String SupplementaryDutyAmtInTaka);

	/** Get SupplementaryDutyAmtInTaka	  */
	public String getSupplementaryDutyAmtInTaka();

    /** Column name T_SD_Adjustment_ID */
    public static final String COLUMNNAME_T_SD_Adjustment_ID = "T_SD_Adjustment_ID";

	/** Set Application for adjustment of SD	  */
	public void setT_SD_Adjustment_ID (int T_SD_Adjustment_ID);

	/** Get Application for adjustment of SD	  */
	public int getT_SD_Adjustment_ID();

    /** Column name T_SD_Adjustment_UU */
    public static final String COLUMNNAME_T_SD_Adjustment_UU = "T_SD_Adjustment_UU";

	/** Set T_SD_Adjustment_UU	  */
	public void setT_SD_Adjustment_UU (String T_SD_Adjustment_UU);

	/** Get T_SD_Adjustment_UU	  */
	public String getT_SD_Adjustment_UU();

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
