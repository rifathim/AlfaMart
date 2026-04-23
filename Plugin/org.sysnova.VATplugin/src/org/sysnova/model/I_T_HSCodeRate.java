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

/** Generated Interface for T_HSCodeRate
 *  @author iDempiere (generated) 
 *  @version Release 11
 */
public interface I_T_HSCodeRate 
{

    /** TableName=T_HSCodeRate */
    public static final String Table_Name = "T_HSCodeRate";

    /** AD_Table_ID=1000001 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set BIN.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get BIN.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name AdvanceIncomeTax */
    public static final String COLUMNNAME_AdvanceIncomeTax = "AdvanceIncomeTax";

	/** Set Advance Income Tax (AIT) %	  */
	public void setAdvanceIncomeTax (BigDecimal AdvanceIncomeTax);

	/** Get Advance Income Tax (AIT) %	  */
	public BigDecimal getAdvanceIncomeTax();

    /** Column name AdvanceTax */
    public static final String COLUMNNAME_AdvanceTax = "AdvanceTax";

	/** Set Advance Tax (AT) %	  */
	public void setAdvanceTax (BigDecimal AdvanceTax);

	/** Get Advance Tax (AT) %	  */
	public BigDecimal getAdvanceTax();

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

    /** Column name CustomsDuty */
    public static final String COLUMNNAME_CustomsDuty = "CustomsDuty";

	/** Set Customs Duty (CD) %	  */
	public void setCustomsDuty (BigDecimal CustomsDuty);

	/** Get Customs Duty (CD) %	  */
	public BigDecimal getCustomsDuty();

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

    /** Column name IsTariff */
    public static final String COLUMNNAME_IsTariff = "IsTariff";

	/** Set VAT IsTariff Rate	  */
	public void setIsTariff (boolean IsTariff);

	/** Get VAT IsTariff Rate	  */
	public boolean isTariff();

    /** Column name IsVDS */
    public static final String COLUMNNAME_IsVDS = "IsVDS";

	/** Set Is VDS	  */
	public void setIsVDS (boolean IsVDS);

	/** Get Is VDS	  */
	public boolean isVDS();

    /** Column name RegulatoryDuty */
    public static final String COLUMNNAME_RegulatoryDuty = "RegulatoryDuty";

	/** Set Regulatory Duty (RD) %	  */
	public void setRegulatoryDuty (BigDecimal RegulatoryDuty);

	/** Get Regulatory Duty (RD) %	  */
	public BigDecimal getRegulatoryDuty();

    /** Column name SRO_No */
    public static final String COLUMNNAME_SRO_No = "SRO_No";

	/** Set SRO No	  */
	public void setSRO_No (String SRO_No);

	/** Get SRO No	  */
	public String getSRO_No();

    /** Column name SupplementaryDuty */
    public static final String COLUMNNAME_SupplementaryDuty = "SupplementaryDuty";

	/** Set Supplementary Duty (SD) %	  */
	public void setSupplementaryDuty (BigDecimal SupplementaryDuty);

	/** Get Supplementary Duty (SD) %	  */
	public BigDecimal getSupplementaryDuty();

    /** Column name T_HSCodeRate_ID */
    public static final String COLUMNNAME_T_HSCodeRate_ID = "T_HSCodeRate_ID";

	/** Set HS Code Tariffs	  */
	public void setT_HSCodeRate_ID (int T_HSCodeRate_ID);

	/** Get HS Code Tariffs	  */
	public int getT_HSCodeRate_ID();

    /** Column name T_HSCodeRate_UU */
    public static final String COLUMNNAME_T_HSCodeRate_UU = "T_HSCodeRate_UU";

	/** Set T_HSCode_UU	  */
	public void setT_HSCodeRate_UU (String T_HSCodeRate_UU);

	/** Get T_HSCode_UU	  */
	public String getT_HSCodeRate_UU();

    /** Column name T_HSCode_ID */
    public static final String COLUMNNAME_T_HSCode_ID = "T_HSCode_ID";

	/** Set T_HSCode	  */
	public void setT_HSCode_ID (int T_HSCode_ID);

	/** Get T_HSCode	  */
	public int getT_HSCode_ID();

	public I_T_HSCode getT_HSCode() throws RuntimeException;

    /** Column name TotalTaxIncidence */
    public static final String COLUMNNAME_TotalTaxIncidence = "TotalTaxIncidence";

	/** Set Total Tax-Incidence (TTI) %	  */
	public void setTotalTaxIncidence (BigDecimal TotalTaxIncidence);

	/** Get Total Tax-Incidence (TTI) %	  */
	public BigDecimal getTotalTaxIncidence();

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

    /** Column name ValidFrom */
    public static final String COLUMNNAME_ValidFrom = "ValidFrom";

	/** Set Valid from.
	  * Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom);

	/** Get Valid from.
	  * Valid from including this date (first day)
	  */
	public Timestamp getValidFrom();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set HS Code.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get HS Code.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name ValueAddedTax */
    public static final String COLUMNNAME_ValueAddedTax = "ValueAddedTax";

	/** Set Value Added Tax (VAT)	  */
	public void setValueAddedTax (BigDecimal ValueAddedTax);

	/** Get Value Added Tax (VAT)	  */
	public BigDecimal getValueAddedTax();
}
