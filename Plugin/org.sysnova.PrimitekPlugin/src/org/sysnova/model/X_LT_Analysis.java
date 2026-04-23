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
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for LT_Analysis
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Analysis extends PO implements I_LT_Analysis, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Analysis (Properties ctx, int LT_Analysis_ID, String trxName)
    {
      super (ctx, LT_Analysis_ID, trxName);
      /** if (LT_Analysis_ID == 0)
        {
			setDate1 (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setLT_Analysis_ID (0);
			setLT_labTest_ID (0);
			setLT_SampleRegistration_ID (0);
        } */
    }

    /** Load Constructor */
    public X_LT_Analysis (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Analysis[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		if (Date1 == null)
			throw new IllegalArgumentException ("Date1 is mandatory.");
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
	}

	/** Set Guarantee Date.
		@param GuaranteeDate 
		Date when guarantee expires
	  */
	public void setGuaranteeDate (Timestamp GuaranteeDate)
	{
		set_Value (COLUMNNAME_GuaranteeDate, GuaranteeDate);
	}

	/** Get Guarantee Date.
		@return Date when guarantee expires
	  */
	public Timestamp getGuaranteeDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_GuaranteeDate);
	}

	/** Set LT_Analysis.
		@param LT_Analysis_ID LT_Analysis	  */
	public void setLT_Analysis_ID (int LT_Analysis_ID)
	{
		if (LT_Analysis_ID < 1)
			 throw new IllegalArgumentException ("LT_Analysis_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Analysis_ID, Integer.valueOf(LT_Analysis_ID));
	}

	/** Get LT_Analysis.
		@return LT_Analysis	  */
	public int getLT_Analysis_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Analysis_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_LT_labTest getLT_labTest() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_LT_labTest.Table_Name);
        I_LT_labTest result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_LT_labTest)constructor.newInstance(new Object[] {getCtx(), new Integer(getLT_labTest_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set LT_labTest.
		@param LT_labTest_ID LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID)
	{
		if (LT_labTest_ID < 1)
			 throw new IllegalArgumentException ("LT_labTest_ID is mandatory.");
		set_Value (COLUMNNAME_LT_labTest_ID, Integer.valueOf(LT_labTest_ID));
	}

	/** Get LT_labTest.
		@return LT_labTest	  */
	public int getLT_labTest_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_labTest_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1)
			 throw new IllegalArgumentException ("LT_SampleRegistration_ID is mandatory.");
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

	/** M_Product_ID AD_Reference_ID=1000002 */
	public static final int M_PRODUCT_ID_AD_Reference_ID=1000002;
	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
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
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Note.
		@param Note 
		Optional additional user defined information
	  */
	public void setNote (String Note)
	{

		if (Note != null && Note.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Note = Note.substring(0, 255);
		}
		set_Value (COLUMNNAME_Note, Note);
	}

	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getNote () 
	{
		return (String)get_Value(COLUMNNAME_Note);
	}

	/** Set potency.
		@param potency 
		potency
	  */
	public void setpotency (BigDecimal potency)
	{
		set_Value (COLUMNNAME_potency, potency);
	}

	/** Get potency.
		@return potency
	  */
	public BigDecimal getpotency () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_potency);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Status AD_Reference_ID=1000011 */
	public static final int STATUS_AD_Reference_ID=1000011;
	/** Passed = P */
	public static final String STATUS_Passed = "P";
	/** Reject = R */
	public static final String STATUS_Reject = "R";
	/** Set Status.
		@param Status 
		Status of the currently running check
	  */
	public void setStatus (String Status)
	{

		if (Status == null || Status.equals("P") || Status.equals("R")); else throw new IllegalArgumentException ("Status Invalid value - " + Status + " - Reference_ID=1000011 - P - R");
		if (Status != null && Status.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Status = Status.substring(0, 10);
		}
		set_Value (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Status of the currently running check
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}
	
	/** Set MFG Date.
	@param mfgDate 
	End date of a date range
  */
	public void setretestDate (Timestamp retestDate)
	{
		set_Value (COLUMNNAME_retestDate, retestDate);
	}
	
	/** Get MFG Date.
		@return End date of a date range
	  */
	public Timestamp getretestDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_retestDate);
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
	
	//===by ayesha
	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Set Document Status.
		@param DocStatus 
		The current status of the document
	  */
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}
	
	/** Set Editable.
	@param Editable Editable	  */
	public void setEditable (boolean Editable)
	{
		set_Value (COLUMNNAME_Editable, Boolean.valueOf(Editable));
	}
	
	/** Get Editable.
		@return Editable	  */
	public boolean isEditable () 
	{
		Object oo = get_Value(COLUMNNAME_Editable);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	//end
	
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

	@Override
	public void setQtyPass(BigDecimal QtyPass) {
		set_Value (COLUMNNAME_QtyPass, QtyPass);
	}

	@Override
	public BigDecimal getQtyPass() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyPass);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	@Override
	public void setMRReceiveQty(BigDecimal MRReceiveQty) {
		set_Value (COLUMNNAME_MRReceiveQty, MRReceiveQty);		
	}

	@Override
	public BigDecimal getMRReceiveQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MRReceiveQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setConfirmBy_ID(int ConfirmBy_ID) {
		if (ConfirmBy_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_ConfirmBy_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_ConfirmBy_ID, Integer.valueOf(ConfirmBy_ID));
		
	}

	@Override
	public int getConfirmBy_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_ConfirmBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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
	
	public void setConfirmDate (Timestamp ConfirmDate)
	{
		set_Value (COLUMNNAME_ConfirmDate, ConfirmDate);
	}
	
	public Timestamp getConfirmDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ConfirmDate);
	}
	//end 
}
