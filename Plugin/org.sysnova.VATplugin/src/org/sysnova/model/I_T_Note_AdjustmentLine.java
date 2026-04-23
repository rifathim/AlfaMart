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

/** Generated Interface for T_Note_AdjustmentLine
 *  @author iDempiere (generated) 
 *  @version Release 11
 */
public interface I_T_Note_AdjustmentLine 
{

    /** TableName=T_Note_AdjustmentLine */
    public static final String Table_Name = "T_Note_AdjustmentLine";

    /** AD_Table_ID=1000026 */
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

    /** Column name NoteNo */
    public static final String COLUMNNAME_NoteNo = "NoteNo";

	/** Set 9.1 Note	  */
	public void setNoteNo (int NoteNo);

	/** Get 9.1 Note	  */
	public int getNoteNo();

    /** Column name T_Note_AdjustmentLine_ID */
    public static final String COLUMNNAME_T_Note_AdjustmentLine_ID = "T_Note_AdjustmentLine_ID";

	/** Set Monthend Note Adjustment Process Line	  */
	public void setT_Note_AdjustmentLine_ID (int T_Note_AdjustmentLine_ID);

	/** Get Monthend Note Adjustment Process Line	  */
	public int getT_Note_AdjustmentLine_ID();

    /** Column name T_Note_AdjustmentLine_UU */
    public static final String COLUMNNAME_T_Note_AdjustmentLine_UU = "T_Note_AdjustmentLine_UU";

	/** Set T_Note_AdjustmentLine_UU	  */
	public void setT_Note_AdjustmentLine_UU (String T_Note_AdjustmentLine_UU);

	/** Get T_Note_AdjustmentLine_UU	  */
	public String getT_Note_AdjustmentLine_UU();

    /** Column name T_Note_Adjustment_ID */
    public static final String COLUMNNAME_T_Note_Adjustment_ID = "T_Note_Adjustment_ID";

	/** Set Monthend Note Adjustment Process	  */
	public void setT_Note_Adjustment_ID (int T_Note_Adjustment_ID);

	/** Get Monthend Note Adjustment Process	  */
	public int getT_Note_Adjustment_ID();

	public I_T_Note_Adjustment getT_Note_Adjustment() throws RuntimeException;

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
