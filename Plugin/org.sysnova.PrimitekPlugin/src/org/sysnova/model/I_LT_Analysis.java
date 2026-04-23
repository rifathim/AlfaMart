/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LT_Analysis
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_Analysis 
{

    /** TableName=LT_Analysis */
    public static final String Table_Name = "LT_Analysis";

    /** AD_Table_ID=1000001 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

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

    /** Column name DateTo */
    public static final String COLUMNNAME_DateTo = "DateTo";

	/** Set Date To.
	  * End date of a date range
	  */
	public void setDateTo (Timestamp DateTo);

	/** Get Date To.
	  * End date of a date range
	  */
	public Timestamp getDateTo();

    /** Column name GuaranteeDate */
    public static final String COLUMNNAME_GuaranteeDate = "GuaranteeDate";

	/** Set Guarantee Date.
	  * Date when guarantee expires
	  */
	public void setGuaranteeDate (Timestamp GuaranteeDate);

	/** Get Guarantee Date.
	  * Date when guarantee expires
	  */
	public Timestamp getGuaranteeDate();

    /** Column name LT_Analysis_ID */
    public static final String COLUMNNAME_LT_Analysis_ID = "LT_Analysis_ID";

	/** Set LT_Analysis	  */
	public void setLT_Analysis_ID (int LT_Analysis_ID);

	/** Get LT_Analysis	  */
	public int getLT_Analysis_ID();

    /** Column name LT_labTest_ID */
    public static final String COLUMNNAME_LT_labTest_ID = "LT_labTest_ID";

	/** Set LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID);

	/** Get LT_labTest	  */
	public int getLT_labTest_ID();

	public I_LT_labTest getLT_labTest() throws Exception;

    /** Column name LT_SampleRegistration_ID */
    public static final String COLUMNNAME_LT_SampleRegistration_ID = "LT_SampleRegistration_ID";

	/** Set LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID);

	/** Get LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID();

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

    /** Column name Note */
    public static final String COLUMNNAME_Note = "Note";

	/** Set Note.
	  * Optional additional user defined information
	  */
	public void setNote (String Note);

	/** Get Note.
	  * Optional additional user defined information
	  */
	public String getNote();

    /** Column name potency */
    public static final String COLUMNNAME_potency = "potency";

	/** Set potency.
	  * potency
	  */
	public void setpotency (BigDecimal potency);

	/** Get potency.
	  * potency
	  */
	public BigDecimal getpotency();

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

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name Status */
    public static final String COLUMNNAME_Status = "Status";

	/** Set Status.
	  * Status of the currently running check
	  */
	public void setStatus (String Status);

	/** Get Status.
	  * Status of the currently running check
	  */
	public String getStatus();
	
	public static final String COLUMNNAME_retestDate = "retestDate";

	/** Set MFG Date.
	  * End date of a date range
	  */
	public void setretestDate (Timestamp retestDate);

	/** Get MFG Date.
	  * End date of a date range
	  */
	public Timestamp getretestDate();
	
	
	 /** Column name UUID */
   public static final String COLUMNNAME_UUID = "UUID";

	/** Set Immutable Universally Unique Identifier.
	  * Immutable Universally Unique Identifier
	  */
	public void setUUID (String UUID);

	/** Get Immutable Universally Unique Identifier.
	  * Immutable Universally Unique Identifier
	  */
	public String getUUID();
	
	
	//=====by ayesha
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
	
    /** Column name Editable */
    public static final String COLUMNNAME_Editable = "Editable";

	/** Set Editable	  */
	public void setEditable (boolean Editable);

	/** Get Editable	  */
	public boolean isEditable();
	//end
	/** Column name QtyReject */
	public static final String COLUMNNAME_QtyReject = "QtyReject";

	/** Set QtyReject  */
	public void setQtyReject (BigDecimal QtyReject);

	/** GetQtyReject	  */
	public BigDecimal getQtyReject();
	
	//end 
	
	/** Column name QtyPass */
	public static final String COLUMNNAME_QtyPass = "QtyPass";

	/** Set QtyPass  */
	public void setQtyPass (BigDecimal QtyPass);

	/** Get QtyPass	  */
	public BigDecimal getQtyPass();
	
	 /** Column name T_InOutLine_ID */
    public static final String COLUMNNAME_T_InOutLine_ID = "T_InOutLine_ID";

	/** Set Shipment/Receipt Line.
	  * Line on Shipment or Receipt document
	  */
	public void setT_InOutLine_ID (int T_InOutLine_ID);

	/** Get Shipment/Receipt Line.
	  * Line on Shipment or Receipt document
	  */
	public int getT_InOutLine_ID();
	
	/** Column name MovementQty */
    public static final String COLUMNNAME_MRNQty = "MRNQty";

	/** Set Movement Quantity.
	  * Quantity of a product moved.
	  */
	public void setMRNQty(BigDecimal MRNQty);

	/** Get Movement Quantity.
	  * Quantity of a product moved.
	  */
	public BigDecimal getMRNQty();
	
	   /** Column name MovementQty */
	public static final String COLUMNNAME_MovementQty = "MovementQty";

	/** Set Movement Quantity.
	  * Quantity of a product moved.
	  */
	public void setMovementQty (BigDecimal MovementQty);

	/** Get Movement Quantity.
	  * Quantity of a product moved.
	  */
	public BigDecimal getMovementQty();
	
	   /** Column name MRReceiveQty */
	public static final String COLUMNNAME_MRReceiveQty = "MRReceiveQty";

	/** Set MRReceiveQty
	  * Quantity of a product moved.
	  */
	public void setMRReceiveQty (BigDecimal MRReceiveQty);

	/** Get MRReceiveQty
	  * Quantity of a product moved.
	  */
	public BigDecimal getMRReceiveQty();
	
	public static final String COLUMNNAME_ConfirmBy_ID = "ConfirmBy_ID";
	public void setConfirmBy_ID (int ConfirmBy_ID);
	public int getConfirmBy_ID();
	
	 /** Column name M_InOutLine_ID */
    public static final String COLUMNNAME_M_InOutLine_ID = "M_InOutLine_ID";

	/** Set Shipment/Receipt Line.
	  * Line on Shipment or Receipt document
	  */
	public void setM_InOutLine_ID (int M_InOutLine_ID);

	/** Get Shipment/Receipt Line.
	  * Line on Shipment or Receipt document
	  */
	public int getM_InOutLine_ID();
	
	public static final String COLUMNNAME_ConfirmDate = "ConfirmDate";
	public void setConfirmDate (Timestamp ConfirmDate);
	public Timestamp getConfirmDate();
	
}
