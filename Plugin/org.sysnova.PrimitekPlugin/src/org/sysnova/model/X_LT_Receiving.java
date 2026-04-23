/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for LT_Receiving
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Receiving extends PO implements I_LT_Receiving, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Receiving (Properties ctx, int LT_Receiving_ID, String trxName)
    {
      super (ctx, LT_Receiving_ID, trxName);
      /** if (LT_Receiving_ID == 0)
        {
			setLT_Receiving_ID (0);
			setM_InOut_ID (0);
			setM_Product_ID (0);
        } */
    }

    /** Load Constructor */
    public X_LT_Receiving (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Receiving[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set LT_Receiving.
		@param LT_Receiving_ID LT_Receiving	  */
	public void setLT_Receiving_ID (int LT_Receiving_ID)
	{
		if (LT_Receiving_ID < 1)
			 throw new IllegalArgumentException ("LT_Receiving_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Receiving_ID, Integer.valueOf(LT_Receiving_ID));
	}

	/** Get LT_Receiving.
		@return LT_Receiving	  */
	public int getLT_Receiving_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Receiving_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_LT_SampleRegistration getLT_SampleRegistration() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_LT_SampleRegistration.Table_Name);
        I_LT_SampleRegistration result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_LT_SampleRegistration)constructor.newInstance(new Object[] {getCtx(), new Integer(getLT_SampleRegistration_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1) 
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, null);
		else 
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, Integer.valueOf(LT_SampleRegistration_ID));
	}

	/** Get LT_SampleRegistration.
		@return LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_SampleRegistration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Shipment/Receipt.
		@param M_InOut_ID 
		Material Shipment Document
	  
	public void setM_InOut_ID (int M_InOut_ID)
	{
		if (M_InOut_ID < 1)
			 throw new IllegalArgumentException ("M_InOut_ID is mandatory.");
		set_Value (COLUMNNAME_M_InOut_ID, Integer.valueOf(M_InOut_ID));
	}

	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  
	public int getM_InOut_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InOut_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	*/
	
	//---------------Ayesha for tmp table 
	/** Set Shipment/Receipt.
	@param T_InOut_ID 
	Material Shipment Document
  */
	public void setT_InOut_ID (int T_InOut_ID)
	{
		if (T_InOut_ID < 1)
			 throw new IllegalArgumentException ("T_InOut_ID is mandatory.");
		set_Value (COLUMNNAME_T_InOut_ID, Integer.valueOf(T_InOut_ID));
	}
	
	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  */
	public int getT_InOut_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_InOut_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set Shipment/Receipt.
	@param T_InOut_ID 
	Material Shipment Document
  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 1)
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}
	
	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
//----end Ayesha

	public I_M_Product getM_Product() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Product.Table_Name);
        I_M_Product result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Product)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Product_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1)
			 throw new IllegalArgumentException ("M_Product_ID is mandatory.");
		set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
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

	/** Set TransPort_ID.
		@param TransPort_ID 
		Truck no or burge name
	  */
	public void setTransPort_ID (String TransPort_ID)
	{

		if (TransPort_ID != null && TransPort_ID.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			TransPort_ID = TransPort_ID.substring(0, 22);
		}
		set_Value (COLUMNNAME_TransPort_ID, TransPort_ID);
	}

	/** Get TransPort_ID.
		@return Truck no or burge name
	  */
	public String getTransPort_ID () 
	{
		return (String)get_Value(COLUMNNAME_TransPort_ID);
	}
	/** Set Immutable Universally Unique Identifier.
	@param UUID 
	Immutable Universally Unique Identifier
  */
	public void setUUID (String UUID)
	{
		set_Value (COLUMNNAME_UUID, UUID);
	}
	
	/** Get Immutable Universally Unique Identifier.
		@return Immutable Universally Unique Identifier
	  */
	public String getUUID () 
	{
		return (String)get_Value(COLUMNNAME_UUID);
	}
	
	//============Added by ayesha
	/** Set DeliveryChallanNo.
	@param DeliveryChallanNo DeliveryChallanNo	  */
	public void setDeliveryChallanNo (String DeliveryChallanNo)
	{
		set_Value (COLUMNNAME_DeliveryChallanNo, DeliveryChallanNo);
	}
	
	/** Get DeliveryChallanNo.
		@return DeliveryChallanNo	  */
	public String getDeliveryChallanNo () 
	{
		return (String)get_Value(COLUMNNAME_DeliveryChallanNo);
	}

	/** Set Shipment/Receipt Line.
	@param T_InOutLine_ID 
	Line on Shipment or Receipt document
  */
	public void setT_InOutLine_ID (int T_InOutLine_ID)
	{
		if (T_InOutLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_InOutLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_InOutLine_ID, Integer.valueOf(T_InOutLine_ID));
	}
	
	/** Get Shipment/Receipt Line.
		@return Line on Shipment or Receipt document
	  */
	public int getT_InOutLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_InOutLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set Actual Receive Qty.
	@param ActualRcvQty Actual Receive Qty	  */
public void setActualRcvQty (BigDecimal ActualRcvQty)
{
	set_Value (COLUMNNAME_ActualRcvQty, ActualRcvQty);
}

/** Get Actual Receive Qty.
	@return Actual Receive Qty	  */
public BigDecimal getActualRcvQty () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ActualRcvQty);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

	/** Set Return Qty.
	@param ReturnQty Return Qty	  */
	public void setReturnQty (BigDecimal ReturnQty)
	{
		set_Value (COLUMNNAME_ReturnQty, ReturnQty);
	}
	
	/** Get Return Qty.
		@return Return Qty	  */
	public BigDecimal getReturnQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ReturnQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}	
	/** Set QtyReject.
	@param QtyReject	  */
	public void setQtyReject (BigDecimal QtyReject)
	{
		set_Value (COLUMNNAME_QtyReject, QtyReject);
	}
	
	public BigDecimal getQtyReject () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyReject);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}	
	/** Set Movement Quantity.
	@param MovementQty 
	Quantity of a product moved.
  */
	public void setMovementQty (BigDecimal MovementQty)
	{
		set_Value (COLUMNNAME_MovementQty, MovementQty);
	}
	
	/** Get Movement Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getMovementQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MovementQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	/** Set Movement Quantity.
	@param MovementQty 
	Quantity of a product moved.
  */
	public void setMRNQty (BigDecimal MRNQty)
	{
		set_Value (COLUMNNAME_MRNQty, MRNQty);
	}
	
	/** Get Movement Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getMRNQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MRNQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}	
	
	/** Set Shipment/Receipt Line.
	@param M_InOutLine_ID 
	Line on Shipment or Receipt document
  */
	public void setM_InOutLine_ID (int M_InOutLine_ID)
	{
		if (M_InOutLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_InOutLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_InOutLine_ID, Integer.valueOf(M_InOutLine_ID));
	}
	
	/** Get Shipment/Receipt Line.
		@return Line on Shipment or Receipt document
	  */
	public int getM_InOutLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InOutLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Shipment/Receipt.
	@param M_InOut_ID 
	Material Shipment Document
  */
	public void setM_InOut_ID (int M_InOut_ID)
	{
		if (M_InOut_ID < 1)
			 throw new IllegalArgumentException ("M_InOut_ID is mandatory.");
		set_Value (COLUMNNAME_M_InOut_ID, Integer.valueOf(M_InOut_ID));
	}
	
	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  */
	public int getM_InOut_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InOut_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set Sample Quantity.
		@param SampleQty Sample Quantity	  */
	public void setSampleQty (BigDecimal SampleQty)
	{
		set_Value (COLUMNNAME_SampleQty, SampleQty);
	}

	/** Get Sample Quantity.
		@return Sample Quantity	  */
	public BigDecimal getSampleQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SampleQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	/** Set No_Of_Sample.
		@param No_Of_Sample No_Of_Sample	  */
	public void setNo_Of_Sample (BigDecimal No_Of_Sample)
	{
		if (No_Of_Sample == null)
			throw new IllegalArgumentException ("No_Of_Sample is mandatory.");
		set_Value (COLUMNNAME_No_Of_Sample, No_Of_Sample);
	}

	/** Get No_Of_Sample.
		@return No_Of_Sample	  */
	public BigDecimal getNo_Of_Sample () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_No_Of_Sample);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}
