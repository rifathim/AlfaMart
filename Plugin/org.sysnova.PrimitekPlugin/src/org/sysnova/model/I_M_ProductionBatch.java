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

/** Generated Interface for M_ProductionBatch
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_M_ProductionBatch 
{

    /** TableName=M_ProductionBatch */
    public static final String Table_Name = "M_ProductionBatch";

    /** AD_Table_ID=1000094 */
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

    /** Column name batch_type */
    public static final String COLUMNNAME_batch_type = "batch_type";

	/** Set Batch Type	  */
	public void setbatch_type (String batch_type);

	/** Get Batch Type	  */
	public String getbatch_type();

    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException;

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

    /** Column name CreateProduction */
    public static final String COLUMNNAME_CreateProduction = "CreateProduction";

	/** Set Create Production	  */
	public void setCreateProduction (String CreateProduction);

	/** Get Create Production	  */
	public String getCreateProduction();

    /** Column name C_UOM_ID */
    public static final String COLUMNNAME_C_UOM_ID = "C_UOM_ID";

	/** Set UOM.
	  * Unit of Measure
	  */
	public void setC_UOM_ID (int C_UOM_ID);

	/** Get UOM.
	  * Unit of Measure
	  */
	public int getC_UOM_ID();

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException;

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

    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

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

    /** Column name MovementDate */
    public static final String COLUMNNAME_MovementDate = "MovementDate";

	/** Set Movement Date.
	  * Date a product was moved in or out of inventory
	  */
	public void setMovementDate (Timestamp MovementDate);

	/** Get Movement Date.
	  * Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate();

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

    /** Column name M_ProductionBatch_UU */
    public static final String COLUMNNAME_M_ProductionBatch_UU = "M_ProductionBatch_UU";

	/** Set M_ProductionBatch_UU	  */
	public void setM_ProductionBatch_UU (String M_ProductionBatch_UU);

	/** Get M_ProductionBatch_UU	  */
	public String getM_ProductionBatch_UU();

    /** Column name QtyCompleted */
    public static final String COLUMNNAME_QtyCompleted = "QtyCompleted";

	/** Set Qty Completed	  */
	public void setQtyCompleted (BigDecimal QtyCompleted);

	/** Get Qty Completed	  */
	public BigDecimal getQtyCompleted();

    /** Column name TargetQty */
    public static final String COLUMNNAME_TargetQty = "TargetQty";

	/** Set Target Quantity.
	  * Target Movement Quantity
	  */
	public void setTargetQty (BigDecimal TargetQty);

	/** Get Target Quantity.
	  * Target Movement Quantity
	  */
	public BigDecimal getTargetQty();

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
	
    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;
	

    /** Column name ActualBatchSize */
    public static final String COLUMNNAME_ActualBatchSize = "ActualBatchSize";

	/** Set Qty Completed	  */
	public void setActualBatchSize (BigDecimal ActualBatchSize);

	/** Get Qty Completed	  */
	public BigDecimal getActualBatchSize();
	

    /** Column name StdBatchSize */
    public static final String COLUMNNAME_StdBatchSize = "StdBatchSize";

	/** Set Qty Completed	  */
	public void setStdBatchSize (BigDecimal StdBatchSize);

	/** Get Qty Completed	  */
	public BigDecimal getStdBatchSize();
	
	//===========
	

    /** Column name assignDate */
    public static final String COLUMNNAME_assignDate = "assignDate";

	/** Set Assign Date	  */
	public void setassignDate (Timestamp assignDate);

	/** Get Assign Date	  */
	public Timestamp getassignDate();
	

    /** Column name mfgDate */
    public static final String COLUMNNAME_mfgDate = "mfgDate";

	/** Set MFG Date.
	  * End date of a date range
	  */
	public void setmfgDate (Timestamp mfgDate);

	/** Get MFG Date.
	  * End date of a date range
	  */
	public Timestamp getmfgDate();
	

    /** Column name expirydate */
    public static final String COLUMNNAME_expirydate = "expirydate";

	/** Set expirydate	  */
	public void setexpirydate (Timestamp expirydate);

	/** Get expirydate	  */
	public Timestamp getexpirydate();
	

    /** Column name Expiry_Period_ID */
    public static final String COLUMNNAME_Expiry_Period_ID = "Expiry_Period_ID";

	/** Set Expiry_Period_ID	  */
	public void setExpiry_Period_ID (int Expiry_Period_ID);

	/** Get Expiry_Period_ID	  */
	public int getExpiry_Period_ID();

	public org.compiere.model.I_C_Period getExpiry_Period() throws RuntimeException;

    /** Column name Expiry_year_ID */
    public static final String COLUMNNAME_Expiry_year_ID = "Expiry_year_ID";

	/** Set Expiry_year_ID	  */
	public void setExpiry_year_ID (int Expiry_year_ID);

	/** Get Expiry_year_ID	  */
	public int getExpiry_year_ID();

	public org.compiere.model.I_C_Year getExpiry_year() throws RuntimeException;



    /** Column name MFG_Period_ID */
    public static final String COLUMNNAME_MFG_Period_ID = "MFG_Period_ID";

	/** Set MFG_Period_ID	  */
	public void setMFG_Period_ID (int MFG_Period_ID);

	/** Get MFG_Period_ID	  */
	public int getMFG_Period_ID();

	public org.compiere.model.I_C_Period getMFG_Period() throws RuntimeException;

    /** Column name mfg_year_ID */
    public static final String COLUMNNAME_mfg_year_ID = "mfg_year_ID";

	/** Set mfg_year_ID	  */
	public void setmfg_year_ID (int mfg_year_ID);

	/** Get mfg_year_ID	  */
	public int getmfg_year_ID();

	public org.compiere.model.I_C_Year getmfg_year() throws RuntimeException;
	

    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();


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
	//end

}
