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
import org.compiere.util.KeyNamePair;

/** Generated Model for M_ProductionBatchLine
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="M_ProductionBatchLine")
public class X_M_ProductionBatchLine extends PO implements I_M_ProductionBatchLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240121L;

    /** Standard Constructor */
    public X_M_ProductionBatchLine (Properties ctx, int M_ProductionBatchLine_ID, String trxName)
    {
      super (ctx, M_ProductionBatchLine_ID, trxName);
      /** if (M_ProductionBatchLine_ID == 0)
        {
			setLine (0);
// @SQL=SELECT NVL(MAX(Line),0)+10 AS DefaultValue FROM M_ProductionPlan WHERE M_Production_ID=@M_Production_ID@
			setM_Locator_ID (0);
// @M_Locator_ID@
			setM_Product_ID (0);
			setM_ProductionBatch_ID (0);
			setM_ProductionBatchLine_ID (0);
			setProcessed (false);
// N
			setProductionQty (Env.ZERO);
        } */
    }

    /** Load Constructor */
    public X_M_ProductionBatchLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_M_ProductionBatchLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Actual Batch Size.
		@param ActualBatchSize Actual Batch Size
	*/
	public void setActualBatchSize (BigDecimal ActualBatchSize)
	{
		set_Value (COLUMNNAME_ActualBatchSize, ActualBatchSize);
	}

	/** Get Actual Batch Size.
		@return Actual Batch Size	  */
	public BigDecimal getActualBatchSize()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ActualBatchSize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Assign Date.
		@param assignDate Assign Date
	*/
	public void setassignDate (Timestamp assignDate)
	{
		set_Value (COLUMNNAME_assignDate, assignDate);
	}

	/** Get Assign Date.
		@return Assign Date	  */
	public Timestamp getassignDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_assignDate);
	}

	/** Set BarcodeSeqNo.
		@param BarcodeSeqNo BarcodeSeqNo
	*/
	public void setBarcodeSeqNo (String BarcodeSeqNo)
	{
		set_Value (COLUMNNAME_BarcodeSeqNo, BarcodeSeqNo);
	}

	/** Get BarcodeSeqNo.
		@return BarcodeSeqNo
	  */
	public String getBarcodeSeqNo()
	{
		return (String)get_Value(COLUMNNAME_BarcodeSeqNo);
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

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Expiry Date.
		@param expirydate Expiry Date
	*/
	public void setexpirydate (Timestamp expirydate)
	{
		set_Value (COLUMNNAME_expirydate, expirydate);
	}

	/** Get Expiry Date.
		@return Expiry Date	  */
	public Timestamp getexpirydate()
	{
		return (Timestamp)get_Value(COLUMNNAME_expirydate);
	}

	public org.compiere.model.I_C_Period getExpiry_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getExpiry_Period_ID(), get_TrxName());
	}

	/** Set Expiry Period.
		@param Expiry_Period_ID Expiry Period
	*/
	public void setExpiry_Period_ID (int Expiry_Period_ID)
	{
		if (Expiry_Period_ID < 1)
			set_Value (COLUMNNAME_Expiry_Period_ID, null);
		else
			set_Value (COLUMNNAME_Expiry_Period_ID, Integer.valueOf(Expiry_Period_ID));
	}

	/** Get Expiry Period.
		@return Expiry Period	  */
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

	/** Set Expiry Year.
		@param Expiry_year_ID Expiry Year
	*/
	public void setExpiry_year_ID (int Expiry_year_ID)
	{
		if (Expiry_year_ID < 1)
			set_Value (COLUMNNAME_Expiry_year_ID, null);
		else
			set_Value (COLUMNNAME_Expiry_year_ID, Integer.valueOf(Expiry_year_ID));
	}

	/** Get Expiry Year.
		@return Expiry Year	  */
	public int getExpiry_year_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Expiry_year_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Complete.
		@param IsComplete It is complete
	*/
	public void setIsComplete (boolean IsComplete)
	{
		set_Value (COLUMNNAME_IsComplete, Boolean.valueOf(IsComplete));
	}

	/** Get Complete.
		@return It is complete
	  */
	public boolean isComplete()
	{
		Object oo = get_Value(COLUMNNAME_IsComplete);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Line No.
		@param Line Unique line for this document
	*/
	public void setLine (int Line)
	{
		set_Value (COLUMNNAME_Line, Integer.valueOf(Line));
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public int getLine()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Line);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), String.valueOf(getLine()));
    }

	/** Set Mfg Date.
		@param mfgDate End date of a date range
	*/
	public void setmfgDate (Timestamp mfgDate)
	{
		set_Value (COLUMNNAME_mfgDate, mfgDate);
	}

	/** Get Mfg Date.
		@return End date of a date range
	  */
	public Timestamp getmfgDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_mfgDate);
	}

	public org.compiere.model.I_C_Period getMFG_Period() throws RuntimeException
	{
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_ID)
			.getPO(getMFG_Period_ID(), get_TrxName());
	}

	/** Set Mfg Period.
		@param MFG_Period_ID Mfg Period
	*/
	public void setMFG_Period_ID (int MFG_Period_ID)
	{
		if (MFG_Period_ID < 1)
			set_Value (COLUMNNAME_MFG_Period_ID, null);
		else
			set_Value (COLUMNNAME_MFG_Period_ID, Integer.valueOf(MFG_Period_ID));
	}

	/** Get Mfg Period.
		@return Mfg Period	  */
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

	/** Set Mfg Year.
		@param mfg_year_ID Mfg Year
	*/
	public void setmfg_year_ID (int mfg_year_ID)
	{
		if (mfg_year_ID < 1)
			set_Value (COLUMNNAME_mfg_year_ID, null);
		else
			set_Value (COLUMNNAME_mfg_year_ID, Integer.valueOf(mfg_year_ID));
	}

	/** Get Mfg Year.
		@return Mfg Year	  */
	public int getmfg_year_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_mfg_year_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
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
			set_Value (COLUMNNAME_M_Product_ID, null);
		else
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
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

	public I_M_ProductionBatch getM_ProductionBatch() throws RuntimeException
	{
		return (I_M_ProductionBatch)MTable.get(getCtx(), I_M_ProductionBatch.Table_ID)
			.getPO(getM_ProductionBatch_ID(), get_TrxName());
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

	/** Set Production Batch Line.
		@param M_ProductionBatchLine_ID Production Batch Line
	*/
	public void setM_ProductionBatchLine_ID (int M_ProductionBatchLine_ID)
	{
		if (M_ProductionBatchLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_M_ProductionBatchLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_M_ProductionBatchLine_ID, Integer.valueOf(M_ProductionBatchLine_ID));
	}

	/** Get Production Batch Line.
		@return Production Batch Line	  */
	public int getM_ProductionBatchLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_ProductionBatchLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_ProductionBatchLine_UU.
		@param M_ProductionBatchLine_UU M_ProductionBatchLine_UU
	*/
	public void setM_ProductionBatchLine_UU (String M_ProductionBatchLine_UU)
	{
		set_Value (COLUMNNAME_M_ProductionBatchLine_UU, M_ProductionBatchLine_UU);
	}

	/** Get M_ProductionBatchLine_UU.
		@return M_ProductionBatchLine_UU	  */
	public String getM_ProductionBatchLine_UU()
	{
		return (String)get_Value(COLUMNNAME_M_ProductionBatchLine_UU);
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

	/** Set Production Quantity.
		@param ProductionQty Quantity of products to produce
	*/
	public void setProductionQty (BigDecimal ProductionQty)
	{
		set_Value (COLUMNNAME_ProductionQty, ProductionQty);
	}

	/** Get Production Quantity.
		@return Quantity of products to produce
	  */
	public BigDecimal getProductionQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductionQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Ordered Quantity.
		@param QtyOrdered Ordered Quantity
	*/
	public void setQtyOrdered (BigDecimal QtyOrdered)
	{
		set_Value (COLUMNNAME_QtyOrdered, QtyOrdered);
	}

	/** Get Ordered Quantity.
		@return Ordered Quantity
	  */
	public BigDecimal getQtyOrdered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyOrdered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}