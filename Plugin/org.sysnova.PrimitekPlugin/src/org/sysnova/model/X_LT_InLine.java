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
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;

/** Generated Model for LT_InLine
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_InLine extends PO implements I_LT_InLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_InLine (Properties ctx, int LT_InLine_ID, String trxName)
    {
      super (ctx, LT_InLine_ID, trxName);
      /** if (LT_InLine_ID == 0)
        {
			setLT_InLine_ID (0);
			setM_Product_ID (0);
			setOrderNo (null);
			setSY_PP_BatchAssignment_ID (null);
        } */
    }

    /** Load Constructor */
    public X_LT_InLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_InLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 250)
		{
			log.warning("Length > 250 - truncated");
			Description = Description.substring(0, 250);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set LT_InLine.
		@param LT_InLine_ID LT_InLine	  */
	public void setLT_InLine_ID (int LT_InLine_ID)
	{
		if (LT_InLine_ID < 1)
			 throw new IllegalArgumentException ("LT_InLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_InLine_ID, Integer.valueOf(LT_InLine_ID));
	}

	/** Get LT_InLine.
		@return LT_InLine	  */
	public int getLT_InLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_InLine_ID);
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

	/** Set Order No.
		@param OrderNo 
		Order No
	  */
	public void setOrderNo (String OrderNo)
	{
		if (OrderNo == null)
			throw new IllegalArgumentException ("OrderNo is mandatory.");

		if (OrderNo.length() > 15)
		{
			log.warning("Length > 15 - truncated");
			OrderNo = OrderNo.substring(0, 15);
		}
		set_Value (COLUMNNAME_OrderNo, OrderNo);
	}

	/** Get Order No.
		@return Order No
	  */
	public String getOrderNo () 
	{
		return (String)get_Value(COLUMNNAME_OrderNo);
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

	/** Set SY_PP_BatchAssignment.
		@param SY_PP_BatchAssignment_ID SY_PP_BatchAssignment	  */
	public void setSY_PP_BatchAssignment_ID (String SY_PP_BatchAssignment_ID)
	{
		if (SY_PP_BatchAssignment_ID == null)
			throw new IllegalArgumentException ("SY_PP_BatchAssignment_ID is mandatory.");

		if (SY_PP_BatchAssignment_ID.length() > 11)
		{
			log.warning("Length > 11 - truncated");
			SY_PP_BatchAssignment_ID = SY_PP_BatchAssignment_ID.substring(0, 11);
		}
		set_Value (COLUMNNAME_SY_PP_BatchAssignment_ID, SY_PP_BatchAssignment_ID);
	}

	/** Get SY_PP_BatchAssignment.
		@return SY_PP_BatchAssignment	  */
	public String getSY_PP_BatchAssignment_ID () 
	{
		return (String)get_Value(COLUMNNAME_SY_PP_BatchAssignment_ID);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			Value = Value.substring(0, 22);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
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
	
	public org.eevolution.model.I_PP_Order getPP_Order() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_PP_Order.Table_Name);
        org.eevolution.model.I_PP_Order result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_PP_Order)constructor.newInstance(new Object[] {getCtx(), new Integer(getPP_Order_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Manufacturing Order.
		@param PP_Order_ID 
		Manufacturing Order
	  */
	public void setPP_Order_ID (int PP_Order_ID)
	{
		if (PP_Order_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_PP_Order_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_PP_Order_ID, Integer.valueOf(PP_Order_ID));
	}

	/** Get Manufacturing Order.
		@return Manufacturing Order
	  */
	public int getPP_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PP_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	//----Start Ayesha
	/** Set M_AttributeSetInstance_ID
	@param M_AttributeSetInstance_ID
  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 1)
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}
	
	/** Get M_AttributeSetInstance_ID
		@return M_AttributeSetInstance_ID
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	/*
	public I_T_PP_Order getT_PP_Order() throws RuntimeException
    {
		return (I_T_PP_Order)MTable.get(getCtx(), I_T_PP_Order.Table_Name)
			.getPO(getT_PP_Order_ID(), get_TrxName());	}
	*/
	/** Set T_PP_Order.
		@param T_PP_Order_ID T_PP_Order	  */
	public void setT_PP_Order_ID (int T_PP_Order_ID)
	{
		if (T_PP_Order_ID < 1) 
			set_Value (COLUMNNAME_T_PP_Order_ID, null);
		else 
			set_Value (COLUMNNAME_T_PP_Order_ID, Integer.valueOf(T_PP_Order_ID));
	}

	/** Get T_PP_Order.
		@return T_PP_Order	  */
	public int getT_PP_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_PP_Order_ID);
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
			set_Value (COLUMNNAME_M_ProductionBatch_ID, null);
		else
			set_Value (COLUMNNAME_M_ProductionBatch_ID, Integer.valueOf(M_ProductionBatch_ID));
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
	//----end Ayesha
	
}
