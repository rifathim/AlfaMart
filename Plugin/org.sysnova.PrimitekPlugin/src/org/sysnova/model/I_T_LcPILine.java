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

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_LcPILine
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_T_LcPILine 
{

    /** TableName=T_LcPILine */
    public static final String Table_Name = "T_LcPILine";

    /** AD_Table_ID=1000097 */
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

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

    /** Column name C_Order_ID */
    public static final String COLUMNNAME_C_Order_ID = "C_Order_ID";

	/** Set Order.
	  * Order
	  */
	public void setC_Order_ID (int C_Order_ID);

	/** Get Order.
	  * Order
	  */
	public int getC_Order_ID();

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException;

    /** Column name C_OrderLine_ID */
    public static final String COLUMNNAME_C_OrderLine_ID = "C_OrderLine_ID";

	/** Set Sales Order Line.
	  * Sales Order Line
	  */
	public void setC_OrderLine_ID (int C_OrderLine_ID);

	/** Get Sales Order Line.
	  * Sales Order Line
	  */
	public int getC_OrderLine_ID();

	public org.compiere.model.I_C_OrderLine getC_OrderLine() throws RuntimeException;

    /** Column name Country_Of_Origin_ID */
    public static final String COLUMNNAME_Country_Of_Origin_ID = "Country_Of_Origin_ID";

	/** Set Country of origin 	  */
	public void setCountry_Of_Origin_ID (int Country_Of_Origin_ID);

	/** Get Country of origin 	  */
	public int getCountry_Of_Origin_ID();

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

    /** Column name FOBValue */
    public static final String COLUMNNAME_FOBValue = "FOBValue";

	/** Set FOBValue	  */
	public void setFOBValue (String FOBValue);

	/** Get FOBValue	  */
	public String getFOBValue();

    /** Column name FreightAmt */
    public static final String COLUMNNAME_FreightAmt = "FreightAmt";

	/** Set Freight Amount.
	  * Freight Amount 
	  */
	public void setFreightAmt (BigDecimal FreightAmt);

	/** Get Freight Amount.
	  * Freight Amount 
	  */
	public BigDecimal getFreightAmt();

    /** Column name hscode */
    public static final String COLUMNNAME_hscode = "hscode";

	/** Set hscode	  */
	public void sethscode (String hscode);

	/** Get hscode	  */
	public String gethscode();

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

    /** Column name Price */
    public static final String COLUMNNAME_Price = "Price";

	/** Set Price.
	  * Price
	  */
	public void setPrice (BigDecimal Price);

	/** Get Price.
	  * Price
	  */
	public BigDecimal getPrice();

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

    /** Column name SKU */
    public static final String COLUMNNAME_SKU = "SKU";

	/** Set SKU.
	  * Stock Keeping Unit
	  */
	public void setSKU (String SKU);

	/** Get SKU.
	  * Stock Keeping Unit
	  */
	public String getSKU();

    /** Column name T_LcPILine_ID */
    public static final String COLUMNNAME_T_LcPILine_ID = "T_LcPILine_ID";

	/** Set Proforma Invoice Line	  */
	public void setT_LcPILine_ID (int T_LcPILine_ID);

	/** Get Proforma Invoice Line	  */
	public int getT_LcPILine_ID();

    /** Column name T_LcPILine_UU */
    public static final String COLUMNNAME_T_LcPILine_UU = "T_LcPILine_UU";

	/** Set T_LcPILine_UU	  */
	public void setT_LcPILine_UU (String T_LcPILine_UU);

	/** Get T_LcPILine_UU	  */
	public String getT_LcPILine_UU();

    /** Column name T_LetterOfCredit_ID */
    public static final String COLUMNNAME_T_LetterOfCredit_ID = "T_LetterOfCredit_ID";

	/** Set Letter Of Credit	  */
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID);

	/** Get Letter Of Credit	  */
	public int getT_LetterOfCredit_ID();

	public I_T_LetterOfCredit getT_LetterOfCredit() throws RuntimeException;

    /** Column name tolerance */
    public static final String COLUMNNAME_tolerance = "tolerance";

	/** Set tolerance	  */
	public void settolerance (BigDecimal tolerance);

	/** Get tolerance	  */
	public BigDecimal gettolerance();

    /** Column name T_ProformaInvoice_ID */
    public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	/** Set Proforma Invoice	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID);

	/** Get Proforma Invoice	  */
	public int getT_ProformaInvoice_ID();

	public I_T_ProformaInvoice getT_ProformaInvoice() throws RuntimeException;

    /** Column name T_ProformaInvoiceLine_ID */
    public static final String COLUMNNAME_T_ProformaInvoiceLine_ID = "T_ProformaInvoiceLine_ID";

	/** Set T_ProformaInvoiceLine	  */
	public void setT_ProformaInvoiceLine_ID (int T_ProformaInvoiceLine_ID);

	/** Get T_ProformaInvoiceLine	  */
	public int getT_ProformaInvoiceLine_ID();

	public I_T_ProformaInvoiceLine getT_ProformaInvoiceLine() throws RuntimeException;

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
}
