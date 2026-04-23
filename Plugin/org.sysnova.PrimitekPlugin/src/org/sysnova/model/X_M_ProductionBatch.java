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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for M_ProductionBatch
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="M_ProductionBatch")
public class X_M_ProductionBatch extends PO implements I_M_ProductionBatch, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220707L;

    /** Standard Constructor */
    public X_M_ProductionBatch (Properties ctx, int M_ProductionBatch_ID, String trxName)
    {
      super (ctx, M_ProductionBatch_ID, trxName);
      /** if (M_ProductionBatch_ID == 0)
        {
			setbatch_type (null);
			setC_DocType_ID (0);
			setM_Locator_ID (0);
			setM_Product_ID (0);
			setM_ProductionBatch_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_M_ProductionBatch (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_M_ProductionBatch[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Batch Document No.
		@param BatchDocumentNo Document Number of the Batch
	*/
	public void setBatchDocumentNo (String BatchDocumentNo)
	{
		set_Value (COLUMNNAME_BatchDocumentNo, BatchDocumentNo);
	}

	/** Get Batch Document No.
		@return Document Number of the Batch
	  */
	public String getBatchDocumentNo()
	{
		return (String)get_Value(COLUMNNAME_BatchDocumentNo);
	}

	/** Semi Finished Goods = 1 */
	public static final String BATCH_TYPE_SemiFinishedGoods = "1";
	/** Finished Goods = 2 */
	public static final String BATCH_TYPE_FinishedGoods = "2";
	/** UnPack Finished Goods = 3 */
	public static final String BATCH_TYPE_UnPackFinishedGoods = "3";
	/** Set Batch Type.
		@param batch_type Batch Type
	*/
	public void setbatch_type (String batch_type)
	{

		set_Value (COLUMNNAME_batch_type, batch_type);
	}

	/** Get Batch Type.
		@return Batch Type	  */
	public String getbatch_type()
	{
		return (String)get_Value(COLUMNNAME_batch_type);
	}

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
	{
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_ID)
			.getPO(getC_DocType_ID(), get_TrxName());
	}

	/** Set Document Type.
		@param C_DocType_ID Document type or rules
	*/
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0)
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Create Production.
		@param CreateProduction Create Production
	*/
	public void setCreateProduction (String CreateProduction)
	{
		set_Value (COLUMNNAME_CreateProduction, CreateProduction);
	}

	/** Get Create Production.
		@return Create Production	  */
	public String getCreateProduction()
	{
		return (String)get_Value(COLUMNNAME_CreateProduction);
	}

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
	{
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_ID)
			.getPO(getC_UOM_ID(), get_TrxName());
	}

	/** Set UOM.
		@param C_UOM_ID Unit of Measure
	*/
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1)
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_ValueNoCheck (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Set Document Status.
		@param DocStatus The current status of the document
	*/
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus()
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Document No.
		@param DocumentNo Document sequence number of the document
	*/
	public void setDocumentNo (String DocumentNo)
	{
		set_ValueNoCheck (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo()
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	public I_M_Locator getM_Locator() throws RuntimeException
	{
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_ID)
			.getPO(getM_Locator_ID(), get_TrxName());
	}

	/** Set Locator.
		@param M_Locator_ID Warehouse Locator
	*/
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1)
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Movement Date.
		@param MovementDate Date a product was moved in or out of inventory
	*/
	public void setMovementDate (Timestamp MovementDate)
	{
		set_ValueNoCheck (COLUMNNAME_MovementDate, MovementDate);
	}

	/** Get Movement Date.
		@return Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_MovementDate);
	}

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
	{
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_ID)
			.getPO(getM_Product_ID(), get_TrxName());
	}

	/** Set Product.
		@param M_Product_ID Product, Service, Item
	*/
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1)
			set_ValueNoCheck (COLUMNNAME_M_Product_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_ProductionBatch.
		@param M_ProductionBatch_ID M_ProductionBatch
	*/
	public void setM_ProductionBatch_ID (int M_ProductionBatch_ID)
	{
		if (M_ProductionBatch_ID < 1)
			set_ValueNoCheck (COLUMNNAME_M_ProductionBatch_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_M_ProductionBatch_ID, Integer.valueOf(M_ProductionBatch_ID));
	}

	/** Get M_ProductionBatch.
		@return M_ProductionBatch	  */
	public int getM_ProductionBatch_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_ProductionBatch_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_ProductionBatch_UU.
		@param M_ProductionBatch_UU M_ProductionBatch_UU
	*/
	public void setM_ProductionBatch_UU (String M_ProductionBatch_UU)
	{
		set_Value (COLUMNNAME_M_ProductionBatch_UU, M_ProductionBatch_UU);
	}

	/** Get M_ProductionBatch_UU.
		@return M_ProductionBatch_UU	  */
	public String getM_ProductionBatch_UU()
	{
		return (String)get_Value(COLUMNNAME_M_ProductionBatch_UU);
	}

	/** Set Qty Completed.
		@param QtyCompleted Qty Completed
	*/
	public void setQtyCompleted (BigDecimal QtyCompleted)
	{
		set_Value (COLUMNNAME_QtyCompleted, QtyCompleted);
	}

	/** Get Qty Completed.
		@return Qty Completed	  */
	public BigDecimal getQtyCompleted()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyCompleted);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Target Quantity.
		@param TargetQty Target Movement Quantity
	*/
	public void setTargetQty (BigDecimal TargetQty)
	{
		set_Value (COLUMNNAME_TargetQty, TargetQty);
	}

	/** Get Target Quantity.
		@return Target Movement Quantity
	  */
	public BigDecimal getTargetQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TargetQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
	
	//=====
	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getC_Period_ID(), get_TrxName());
	}

	/** Set Period.
		@param C_Period_ID Period of the Calendar
	*/
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1)
			set_Value (COLUMNNAME_C_Period_ID, null);
		else
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set Qty Completed.
		@param ActualBatchSize Qty Completed
	*/
	public void setActualBatchSize (BigDecimal ActualBatchSize)
	{
		set_Value (COLUMNNAME_ActualBatchSize, ActualBatchSize);
	}

	/** Get Qty Completed.
		@return Qty Completed	  */
	public BigDecimal getActualBatchSize()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ActualBatchSize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set Qty Completed.
		@param StdBatchSize Qty Completed
	*/
	public void setStdBatchSize (BigDecimal StdBatchSize)
	{
		set_Value (COLUMNNAME_StdBatchSize, StdBatchSize);
	}

	/** Get Qty Completed.
		@return Qty Completed	  */
	public BigDecimal getStdBatchSize()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_StdBatchSize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
	
	//====================

	/** Set Assign Date.
		@param assignDate Assign Date	  */
	public void setassignDate (Timestamp assignDate)
	{
		set_Value (COLUMNNAME_assignDate, assignDate);
	}

	/** Get Assign Date.
		@return Assign Date	  */
	public Timestamp getassignDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_assignDate);
	}
	

	/** Set MFG Date.
		@param mfgDate 
		End date of a date range
	  */
	public void setmfgDate (Timestamp mfgDate)
	{
		set_Value (COLUMNNAME_mfgDate, mfgDate);
	}

	/** Get MFG Date.
		@return End date of a date range
	  */
	public Timestamp getmfgDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_mfgDate);
	}
	

	/** Set expirydate.
		@param expirydate expirydate
	*/
	public void setexpirydate (Timestamp expirydate)
	{
		set_Value (COLUMNNAME_expirydate, expirydate);
	}

	/** Get expirydate.
		@return expirydate	  */
	public Timestamp getexpirydate()
	{
		return (Timestamp)get_Value(COLUMNNAME_expirydate);
	}
	
	
	public org.compiere.model.I_C_Period getExpiry_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getExpiry_Period_ID(), get_TrxName());
	}

	/** Set Expiry_Period_ID.
		@param Expiry_Period_ID Expiry_Period_ID
	*/
	public void setExpiry_Period_ID (int Expiry_Period_ID)
	{
		if (Expiry_Period_ID < 1)
			set_Value (COLUMNNAME_Expiry_Period_ID, null);
		else
			set_Value (COLUMNNAME_Expiry_Period_ID, Integer.valueOf(Expiry_Period_ID));
	}

	/** Get Expiry_Period_ID.
		@return Expiry_Period_ID	  */
	public int getExpiry_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Expiry_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Year getExpiry_year() throws RuntimeException
	{
		return (org.compiere.model.I_C_Year)MTable.get(getCtx(), org.compiere.model.I_C_Year.Table_ID)
			.getPO(getExpiry_year_ID(), get_TrxName());
	}

	/** Set Expiry_year_ID.
		@param Expiry_year_ID Expiry_year_ID
	*/
	public void setExpiry_year_ID (int Expiry_year_ID)
	{
		if (Expiry_year_ID < 1)
			set_Value (COLUMNNAME_Expiry_year_ID, null);
		else
			set_Value (COLUMNNAME_Expiry_year_ID, Integer.valueOf(Expiry_year_ID));
	}

	/** Get Expiry_year_ID.
		@return Expiry_year_ID	  */
	public int getExpiry_year_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Expiry_year_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	public org.compiere.model.I_C_Period getMFG_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getMFG_Period_ID(), get_TrxName());
	}

	/** Set MFG_Period_ID.
		@param MFG_Period_ID MFG_Period_ID
	*/
	public void setMFG_Period_ID (int MFG_Period_ID)
	{
		if (MFG_Period_ID < 1)
			set_Value (COLUMNNAME_MFG_Period_ID, null);
		else
			set_Value (COLUMNNAME_MFG_Period_ID, Integer.valueOf(MFG_Period_ID));
	}

	/** Get MFG_Period_ID.
		@return MFG_Period_ID	  */
	public int getMFG_Period_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MFG_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Year getmfg_year() throws RuntimeException
	{
		return (org.compiere.model.I_C_Year)MTable.get(getCtx(), org.compiere.model.I_C_Year.Table_ID)
			.getPO(getmfg_year_ID(), get_TrxName());
	}

	/** Set mfg_year_ID.
		@param mfg_year_ID mfg_year_ID
	*/
	public void setmfg_year_ID (int mfg_year_ID)
	{
		if (mfg_year_ID < 1)
			set_Value (COLUMNNAME_mfg_year_ID, null);
		else
			set_Value (COLUMNNAME_mfg_year_ID, Integer.valueOf(mfg_year_ID));
	}

	/** Get mfg_year_ID.
		@return mfg_year_ID	  */
	public int getmfg_year_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_mfg_year_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** DocAction AD_Reference_ID=135 */
	public static final int DOCACTION_AD_Reference_ID=135;
	/** &lt;None&gt; = -- */
	public static final String DOCACTION_None = "--";
	/** Approve = AP */
	public static final String DOCACTION_Approve = "AP";
	/** Close = CL */
	public static final String DOCACTION_Close = "CL";
	/** Complete = CO */
	public static final String DOCACTION_Complete = "CO";
	/** Invalidate = IN */
	public static final String DOCACTION_Invalidate = "IN";
	/** Post = PO */
	public static final String DOCACTION_Post = "PO";
	/** Prepare = PR */
	public static final String DOCACTION_Prepare = "PR";
	/** Reverse - Accrual = RA */
	public static final String DOCACTION_Reverse_Accrual = "RA";
	/** Reverse - Correct = RC */
	public static final String DOCACTION_Reverse_Correct = "RC";
	/** Re-activate = RE */
	public static final String DOCACTION_Re_Activate = "RE";
	/** Reject = RJ */
	public static final String DOCACTION_Reject = "RJ";
	/** Void = VO */
	public static final String DOCACTION_Void = "VO";
	/** Wait Complete = WC */
	public static final String DOCACTION_WaitComplete = "WC";
	/** Unlock = XL */
	public static final String DOCACTION_Unlock = "XL";
	/** Set Document Action.
		@param DocAction The targeted status of the document
	*/
	public void setDocAction (String DocAction)
	{

		set_Value (COLUMNNAME_DocAction, DocAction);
	}

	/** Get Document Action.
		@return The targeted status of the document
	  */
	public String getDocAction()
	{
		return (String)get_Value(COLUMNNAME_DocAction);
	}


	/** Set Processed.
		@param Processed The document has been processed
	*/
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed()
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Set Approved.
	@param IsApproved Indicates if this document requires approval
	*/
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}
	
	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved()
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	//=====================
}