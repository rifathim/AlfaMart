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

import org.compiere.model.I_M_Locator;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_ProductionBatchLine
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_M_ProductionBatchLine 
{

    /** TableName=M_ProductionBatchLine */
    public static final String Table_Name = "M_ProductionBatchLine";

    /** AD_Table_ID=1000097 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name ActualBatchSize */
    public static final String COLUMNNAME_ActualBatchSize = "ActualBatchSize";

	/** Set Actual Batch Size	  */
	public void setActualBatchSize (BigDecimal ActualBatchSize);

	/** Get Actual Batch Size	  */
	public BigDecimal getActualBatchSize();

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

    /** Column name assignDate */
    public static final String COLUMNNAME_assignDate = "assignDate";

	/** Set Assign Date	  */
	public void setassignDate (Timestamp assignDate);

	/** Get Assign Date	  */
	public Timestamp getassignDate();

    /** Column name BarcodeSeqNo */
    public static final String COLUMNNAME_BarcodeSeqNo = "BarcodeSeqNo";

	/** Set BarcodeSeqNo.
	  * BarcodeSeqNo
	  */
	public void setBarcodeSeqNo (String BarcodeSeqNo);

	/** Get BarcodeSeqNo.
	  * BarcodeSeqNo
	  */
	public String getBarcodeSeqNo();

    /** Column name BatchDocumentNo */
    public static final String COLUMNNAME_BatchDocumentNo = "BatchDocumentNo";

	/** Set Batch Document No.
	  * Document Number of the Batch
	  */
	public void setBatchDocumentNo (String BatchDocumentNo);

	/** Get Batch Document No.
	  * Document Number of the Batch
	  */
	public String getBatchDocumentNo();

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

    /** Column name expirydate */
    public static final String COLUMNNAME_expirydate = "expirydate";

	/** Set Expiry Date	  */
	public void setexpirydate (Timestamp expirydate);

	/** Get Expiry Date	  */
	public Timestamp getexpirydate();

    /** Column name Expiry_Period_ID */
    public static final String COLUMNNAME_Expiry_Period_ID = "Expiry_Period_ID";

	/** Set Expiry Period	  */
	public void setExpiry_Period_ID (int Expiry_Period_ID);

	/** Get Expiry Period	  */
	public int getExpiry_Period_ID();

	public org.compiere.model.I_C_Period getExpiry_Period() throws RuntimeException;

    /** Column name Expiry_year_ID */
    public static final String COLUMNNAME_Expiry_year_ID = "Expiry_year_ID";

	/** Set Expiry Year	  */
	public void setExpiry_year_ID (int Expiry_year_ID);

	/** Get Expiry Year	  */
	public int getExpiry_year_ID();

	public org.compiere.model.I_C_Year getExpiry_year() throws RuntimeException;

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

    /** Column name IsComplete */
    public static final String COLUMNNAME_IsComplete = "IsComplete";

	/** Set Complete.
	  * It is complete
	  */
	public void setIsComplete (boolean IsComplete);

	/** Get Complete.
	  * It is complete
	  */
	public boolean isComplete();

    /** Column name Line */
    public static final String COLUMNNAME_Line = "Line";

	/** Set Line No.
	  * Unique line for this document
	  */
	public void setLine (int Line);

	/** Get Line No.
	  * Unique line for this document
	  */
	public int getLine();

    /** Column name mfgDate */
    public static final String COLUMNNAME_mfgDate = "mfgDate";

	/** Set Mfg Date.
	  * End date of a date range
	  */
	public void setmfgDate (Timestamp mfgDate);

	/** Get Mfg Date.
	  * End date of a date range
	  */
	public Timestamp getmfgDate();

    /** Column name MFG_Period_ID */
    public static final String COLUMNNAME_MFG_Period_ID = "MFG_Period_ID";

	/** Set Mfg Period	  */
	public void setMFG_Period_ID (int MFG_Period_ID);

	/** Get Mfg Period	  */
	public int getMFG_Period_ID();

	public org.compiere.model.I_C_Period getMFG_Period() throws RuntimeException;

    /** Column name mfg_year_ID */
    public static final String COLUMNNAME_mfg_year_ID = "mfg_year_ID";

	/** Set Mfg Year	  */
	public void setmfg_year_ID (int mfg_year_ID);

	/** Get Mfg Year	  */
	public int getmfg_year_ID();

	public org.compiere.model.I_C_Year getmfg_year() throws RuntimeException;

    /** Column name M_Locator_ID */
    public static final String COLUMNNAME_M_Locator_ID = "M_Locator_ID";

	/** Set Locator.
	  * Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID);

	/** Get Locator.
	  * Warehouse Locator
	  */
	public int getM_Locator_ID();

	public I_M_Locator getM_Locator() throws RuntimeException;

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException;

    /** Column name M_ProductionBatch_ID */
    public static final String COLUMNNAME_M_ProductionBatch_ID = "M_ProductionBatch_ID";

	/** Set M_ProductionBatch	  */
	public void setM_ProductionBatch_ID (int M_ProductionBatch_ID);

	/** Get M_ProductionBatch	  */
	public int getM_ProductionBatch_ID();

	public I_M_ProductionBatch getM_ProductionBatch() throws RuntimeException;

    /** Column name M_ProductionBatchLine_ID */
    public static final String COLUMNNAME_M_ProductionBatchLine_ID = "M_ProductionBatchLine_ID";

	/** Set Production Batch Line	  */
	public void setM_ProductionBatchLine_ID (int M_ProductionBatchLine_ID);

	/** Get Production Batch Line	  */
	public int getM_ProductionBatchLine_ID();

    /** Column name M_ProductionBatchLine_UU */
    public static final String COLUMNNAME_M_ProductionBatchLine_UU = "M_ProductionBatchLine_UU";

	/** Set M_ProductionBatchLine_UU	  */
	public void setM_ProductionBatchLine_UU (String M_ProductionBatchLine_UU);

	/** Get M_ProductionBatchLine_UU	  */
	public String getM_ProductionBatchLine_UU();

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

    /** Column name ProductionQty */
    public static final String COLUMNNAME_ProductionQty = "ProductionQty";

	/** Set Production Quantity.
	  * Quantity of products to produce
	  */
	public void setProductionQty (BigDecimal ProductionQty);

	/** Get Production Quantity.
	  * Quantity of products to produce
	  */
	public BigDecimal getProductionQty();

    /** Column name QtyOrdered */
    public static final String COLUMNNAME_QtyOrdered = "QtyOrdered";

	/** Set Ordered Quantity.
	  * Ordered Quantity
	  */
	public void setQtyOrdered (BigDecimal QtyOrdered);

	/** Get Ordered Quantity.
	  * Ordered Quantity
	  */
	public BigDecimal getQtyOrdered();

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
