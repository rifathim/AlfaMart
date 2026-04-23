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

import org.compiere.model.I_M_AttributeSetInstance;
import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for T_RequisitionLine
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="T_RequisitionLine")
public class X_T_RequisitionLine extends PO implements I_T_RequisitionLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240211L;

    /** Standard Constructor */
    public X_T_RequisitionLine (Properties ctx, int T_RequisitionLine_ID, String trxName)
    {
      super (ctx, T_RequisitionLine_ID, trxName);
      /** if (T_RequisitionLine_ID == 0)
        {
			setT_Requisition_ID (0);
			setT_RequisitionLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_RequisitionLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_RequisitionLine[")
        .append(get_ID()).append("]");
      return sb.toString();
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
	
	/** Set RequiredDate.
	@param RequiredDate RequiredDate
	*/
	public void setRequiredDate (Timestamp RequiredDate)
	{
		set_Value (COLUMNNAME_RequiredDate, RequiredDate);
	}
	
	/** Get RequiredDate.
		@return RequiredDate	  */
	public Timestamp getRequiredDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_RequiredDate);
	}
	
	/** Set CommitmentDate1.
	@param CommitmentDate1 CommitmentDate1
	*/
	public void setCommitmentDate1 (Timestamp CommitmentDate1)
	{
		set_Value (COLUMNNAME_CommitmentDate1, CommitmentDate1);
	}
	
	/** Get CommitmentDate1.
		@return CommitmentDate1	  */
	public Timestamp getCommitmentDate1()
	{
		return (Timestamp)get_Value(COLUMNNAME_CommitmentDate1);
	}
	
	/** Set CommitmentDate2.
	@param CommitmentDate2 CommitmentDate2
	*/
	public void setCommitmentDate2 (Timestamp CommitmentDate2)
	{
		set_Value (COLUMNNAME_CommitmentDate2, CommitmentDate2);
	}
	
	/** Get CommitmentDate2.
		@return CommitmentDate2	  */
	public Timestamp getCommitmentDate2()
	{
		return (Timestamp)get_Value(COLUMNNAME_CommitmentDate2);
	}
	
	/** Set CommitmentDate3.
	@param CommitmentDate3 CommitmentDate3
	*/
	public void setCommitmentDate3 (Timestamp CommitmentDate3)
	{
		set_Value (COLUMNNAME_CommitmentDate3, CommitmentDate3);
	}
	
	/** Get CommitmentDate3.
		@return CommitmentDate3	  */
	public Timestamp getCommitmentDate3()
	{
		return (Timestamp)get_Value(COLUMNNAME_CommitmentDate3);
	}

	public I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException
	{
		return (I_M_AttributeSetInstance)MTable.get(getCtx(), I_M_AttributeSetInstance.Table_ID)
			.getPO(getM_AttributeSetInstance_ID(), get_TrxName());
	}
	
	/** Set Movement Quantity.
	@param MovementQty Quantity of a product moved.
	*/
	public void setCommitmentQty (BigDecimal CommitmentQty)
	{
		set_ValueNoCheck (COLUMNNAME_CommitmentQty, CommitmentQty);
	}
	
	/** Get Commitment Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getCommitmentQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CommitmentQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Commitment Quantity.
	@param Commitment Quantity of a product moved.
	*/
	public void setCommitmentQty1 (BigDecimal CommitmentQty1)
	{
		set_ValueNoCheck (COLUMNNAME_CommitmentQty1, CommitmentQty1);
	}
	
	/** Get Commitment Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getCommitmentQty1()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CommitmentQty1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Movement Quantity.
	@param MovementQty Quantity of a product moved.
	*/
	public void setCommitmentQty2 (BigDecimal CommitmentQty2)
	{
		set_ValueNoCheck (COLUMNNAME_CommitmentQty2, CommitmentQty2);
	}
	
	/** Get Commitment Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getCommitmentQty2()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CommitmentQty2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Movement Quantity.
	@param MovementQty Quantity of a product moved.
	*/
	public void setCommitmentQty3 (BigDecimal CommitmentQty3)
	{
		set_ValueNoCheck (COLUMNNAME_CommitmentQty3, CommitmentQty3);
	}
	
	/** Get Commitment Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getCommitmentQty3()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CommitmentQty3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID Product Attribute Set Instance
	*/
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 0)
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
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

	/** Set Movement Quantity.
		@param MovementQty Quantity of a product moved.
	*/
	public void setMovementQty (BigDecimal MovementQty)
	{
		set_ValueNoCheck (COLUMNNAME_MovementQty, MovementQty);
	}

	/** Get Movement Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getMovementQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MovementQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public I_M_ProductionBatchLine getM_ProductionBatchLine() throws RuntimeException
	{
		return (I_M_ProductionBatchLine)MTable.get(getCtx(), I_M_ProductionBatchLine.Table_ID)
			.getPO(getM_ProductionBatchLine_ID(), get_TrxName());
	}

	/** Set Production Batch Line.
		@param M_ProductionBatchLine_ID Production Batch Line
	*/
	public void setM_ProductionBatchLine_ID (int M_ProductionBatchLine_ID)
	{
		if (M_ProductionBatchLine_ID < 1)
			set_Value (COLUMNNAME_M_ProductionBatchLine_ID, null);
		else
			set_Value (COLUMNNAME_M_ProductionBatchLine_ID, Integer.valueOf(M_ProductionBatchLine_ID));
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

	/** Set Delivered Quantity.
		@param QtyDelivered Delivered Quantity
	*/
	public void setQtyDelivered (BigDecimal QtyDelivered)
	{
		set_ValueNoCheck (COLUMNNAME_QtyDelivered, QtyDelivered);
	}

	/** Get Delivered Quantity.
		@return Delivered Quantity
	  */
	public BigDecimal getQtyDelivered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyDelivered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_Requisition getT_Requisition() throws RuntimeException
	{
		return (I_T_Requisition)MTable.get(getCtx(), I_T_Requisition.Table_ID)
			.getPO(getT_Requisition_ID(), get_TrxName());
	}

	/** Set T_Requisition.
		@param T_Requisition_ID T_Requisition
	*/
	public void setT_Requisition_ID (int T_Requisition_ID)
	{
		if (T_Requisition_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_Requisition_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_Requisition_ID, Integer.valueOf(T_Requisition_ID));
	}

	/** Get T_Requisition.
		@return T_Requisition	  */
	public int getT_Requisition_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Requisition_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_RequisitionLine.
		@param T_RequisitionLine_ID T_RequisitionLine
	*/
	public void setT_RequisitionLine_ID (int T_RequisitionLine_ID)
	{
		if (T_RequisitionLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_ID, Integer.valueOf(T_RequisitionLine_ID));
	}

	/** Get T_RequisitionLine.
		@return T_RequisitionLine	  */
	public int getT_RequisitionLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RequisitionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_RequisitionLine_UU.
		@param T_RequisitionLine_UU T_RequisitionLine_UU
	*/
	public void setT_RequisitionLine_UU (String T_RequisitionLine_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_UU, T_RequisitionLine_UU);
	}

	/** Get T_RequisitionLine_UU.
		@return T_RequisitionLine_UU	  */
	public String getT_RequisitionLine_UU()
	{
		return (String)get_Value(COLUMNNAME_T_RequisitionLine_UU);
	}
}