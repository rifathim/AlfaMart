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
import org.compiere.util.KeyNamePair;
import org.compiere.model.*;

/** Generated Interface for T_OtherNoteAdjustments
 *  @author iDempiere (generated) 
 *  @version Release 11
 */
public interface I_T_OtherNoteAdjustments 
{

    /** TableName=T_OtherNoteAdjustments */
    public static final String Table_Name = "T_OtherNoteAdjustments";

    /** AD_Table_ID=1000027 */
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

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

    /** Column name ChallanNo */
    public static final String COLUMNNAME_ChallanNo = "ChallanNo";

	/** Set Challan No	  */
	public void setChallanNo (String ChallanNo);

	/** Get Challan No	  */
	public String getChallanNo();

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

    /** Column name Date1 */
    public static final String COLUMNNAME_Date1 = "Date1";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDate1();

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

    /** Column name NoteNo */
    public static final String COLUMNNAME_NoteNo = "NoteNo";

	/** Set 9.1 Note	  */
	public void setNoteNo (int NoteNo);

	/** Get 9.1 Note	  */
	public int getNoteNo();

    /** Column name SupplementaryDutyAmt */
    public static final String COLUMNNAME_SupplementaryDutyAmt = "SupplementaryDutyAmt";

	/** Set SupplementaryDuty (SD) Amount	  */
	public void setSupplementaryDutyAmt (BigDecimal SupplementaryDutyAmt);

	/** Get SupplementaryDuty (SD) Amount	  */
	public BigDecimal getSupplementaryDutyAmt();

    /** Column name T_Note_Adjustment_ID */
    public static final String COLUMNNAME_T_Note_Adjustment_ID = "T_Note_Adjustment_ID";

	/** Set Monthend Note Adjustment Process	  */
	public void setT_Note_Adjustment_ID (int T_Note_Adjustment_ID);

	/** Get Monthend Note Adjustment Process	  */
	public int getT_Note_Adjustment_ID();

	public I_T_Note_Adjustment getT_Note_Adjustment() throws RuntimeException;

    /** Column name T_OtherNoteAdjustments_ID */
    public static final String COLUMNNAME_T_OtherNoteAdjustments_ID = "T_OtherNoteAdjustments_ID";

	/** Set Any Other Adjustments	  */
	public void setT_OtherNoteAdjustments_ID (int T_OtherNoteAdjustments_ID);

	/** Get Any Other Adjustments	  */
	public int getT_OtherNoteAdjustments_ID();

    /** Column name T_OtherNoteAdjustments_UU */
    public static final String COLUMNNAME_T_OtherNoteAdjustments_UU = "T_OtherNoteAdjustments_UU";

	/** Set T_OtherNoteAdjustments_UU	  */
	public void setT_OtherNoteAdjustments_UU (String T_OtherNoteAdjustments_UU);

	/** Get T_OtherNoteAdjustments_UU	  */
	public String getT_OtherNoteAdjustments_UU();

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

    /** Column name VATAmt */
    public static final String COLUMNNAME_VATAmt = "VATAmt";

	/** Set Value Added Tax Amount	  */
	public void setVATAmt (BigDecimal VATAmt);

	/** Get Value Added Tax Amount	  */
	public BigDecimal getVATAmt();
}
