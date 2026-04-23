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
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LT_Receiving
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_Receiving 
{

    /** TableName=LT_Receiving */
    public static final String Table_Name = "LT_Receiving";

    /** AD_Table_ID=1000008 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name LT_Receiving_ID */
    public static final String COLUMNNAME_LT_Receiving_ID = "LT_Receiving_ID";

	/** Set LT_Receiving	  */
	public void setLT_Receiving_ID (int LT_Receiving_ID);

	/** Get LT_Receiving	  */
	public int getLT_Receiving_ID();

    /** Column name LT_SampleRegistration_ID */
    public static final String COLUMNNAME_LT_SampleRegistration_ID = "LT_SampleRegistration_ID";

	/** Set LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID);

	/** Get LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID();

	public I_LT_SampleRegistration getLT_SampleRegistration() throws Exception;

    /** Column name M_InOut_ID 
    public static final String COLUMNNAME_M_InOut_ID = "M_InOut_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  
	public void setM_InOut_ID (int M_InOut_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  
	public int getM_InOut_ID();
	*/
	//-_Ayesha 
	 /** Column name M_InOut_ID */
    public static final String COLUMNNAME_T_InOut_ID = "T_InOut_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  */
	public void setT_InOut_ID (int T_InOut_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  */
	public int getT_InOut_ID();

	 /** Column name M_InOut_ID */
    public static final String COLUMNNAME_M_AttributeSetInstance_ID = "M_AttributeSetInstance_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  */
	public int getM_AttributeSetInstance_ID();
	
	
	
	//-end Ayesha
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

	public I_M_Product getM_Product() throws Exception;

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

    /** Column name TransPort_ID */
    public static final String COLUMNNAME_TransPort_ID = "TransPort_ID";

	/** Set TransPort_ID.
	  * Truck no or burge name
	  */
	public void setTransPort_ID (String TransPort_ID);

	/** Get TransPort_ID.
	  * Truck no or burge name
	  */
	public String getTransPort_ID();
	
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
	
	//============Added by ayesha
    /** Column name DeliveryChallanNo */
    public static final String COLUMNNAME_DeliveryChallanNo = "DeliveryChallanNo";

	/** Set DeliveryChallanNo	  */
	public void setDeliveryChallanNo (String DeliveryChallanNo);

	/** Get DeliveryChallanNo	  */
	public String getDeliveryChallanNo();
	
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
	
	   /** Column name ActualRcvQty */
	public static final String COLUMNNAME_ActualRcvQty = "ActualRcvQty";

	/** Set Actual Receive Qty	  */
	public void setActualRcvQty (BigDecimal ActualRcvQty);

	/** Get Actual Receive Qty	  */
	public BigDecimal getActualRcvQty();
	
	/** Column name ReturnQty */
	public static final String COLUMNNAME_ReturnQty = "ReturnQty";

	/** Set Return Qty	  */
	public void setReturnQty (BigDecimal ReturnQty);

	/** Get Return Qty	  */
	public BigDecimal getReturnQty();
	
	/** Column name QtyReject */
	public static final String COLUMNNAME_QtyReject = "QtyReject";

	/** Set QtyReject  */
	public void setQtyReject (BigDecimal QtyReject);

	/** GetQtyReject	  */
	public BigDecimal getQtyReject();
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

	 /** Column name M_InOut_ID */
	public static final String COLUMNNAME_M_InOut_ID = "M_InOut_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  */
	public void setM_InOut_ID (int M_InOut_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  */
	public int getM_InOut_ID();
	
	//end 
	
    /** Column name No_Of_Sample */
    public static final String COLUMNNAME_No_Of_Sample = "No_Of_Sample";

	/** Set No_Of_Sample	  */
	public void setNo_Of_Sample (BigDecimal No_Of_Sample);

	/** Get No_Of_Sample	  */
	public BigDecimal getNo_Of_Sample();


    /** Column name SampleQty */
    public static final String COLUMNNAME_SampleQty = "SampleQty";

	/** Set Sample Quantity	  */
	public void setSampleQty (BigDecimal SampleQty);

	/** Get Sample Quantity	  */
	public BigDecimal getSampleQty();
	
}
