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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_ReturnFormData
 *  @author iDempiere (generated) 
 *  @version Release 11
 */
@SuppressWarnings("all")
public interface I_T_ReturnFormData 
{

    /** TableName=T_ReturnFormData */
    public static final String Table_Name = "T_ReturnFormData";

    /** AD_Table_ID=1000000 */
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

    /** Column name Address */
    public static final String COLUMNNAME_Address = "Address";

	/** Set Address	  */
	public void setAddress (String Address);

	/** Get Address	  */
	public String getAddress();

    /** Column name AnyActivity */
    public static final String COLUMNNAME_AnyActivity = "AnyActivity";

	/** Set Any Activity.
	  * Match any value of the Activity segment
	  */
	public void setAnyActivity (boolean AnyActivity);

	/** Get Any Activity.
	  * Match any value of the Activity segment
	  */
	public boolean isAnyActivity();

    /** Column name BeginningBalance */
    public static final String COLUMNNAME_BeginningBalance = "BeginningBalance";

	/** Set Beginning Balance.
	  * Balance prior to any transactions
	  */
	public void setBeginningBalance (BigDecimal BeginningBalance);

	/** Get Beginning Balance.
	  * Balance prior to any transactions
	  */
	public BigDecimal getBeginningBalance();

    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;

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

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();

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

    /** Column name Designation */
    public static final String COLUMNNAME_Designation = "Designation";

	/** Set Designation	  */
	public void setDesignation (String Designation);

	/** Get Designation	  */
	public String getDesignation();

    /** Column name EMail */
    public static final String COLUMNNAME_EMail = "EMail";

	/** Set EMail Address.
	  * Electronic Mail Address
	  */
	public void setEMail (String EMail);

	/** Get EMail Address.
	  * Electronic Mail Address
	  */
	public String getEMail();

    /** Column name EconomicActivity */
    public static final String COLUMNNAME_EconomicActivity = "EconomicActivity";

	/** Set Economic Activity	  */
	public void setEconomicActivity (String EconomicActivity);

	/** Get Economic Activity	  */
	public String getEconomicActivity();

    /** Column name EndingBalance */
    public static final String COLUMNNAME_EndingBalance = "EndingBalance";

	/** Set Ending balance.
	  * Ending  or closing balance
	  */
	public void setEndingBalance (BigDecimal EndingBalance);

	/** Get Ending balance.
	  * Ending  or closing balance
	  */
	public BigDecimal getEndingBalance();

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

    /** Column name IsRefund */
    public static final String COLUMNNAME_IsRefund = "IsRefund";

	/** Set IsRefund	  */
	public void setIsRefund (boolean IsRefund);

	/** Get IsRefund	  */
	public boolean isRefund();

    /** Column name IsSubmitted */
    public static final String COLUMNNAME_IsSubmitted = "IsSubmitted";

	/** Set Is Submitted	  */
	public void setIsSubmitted (boolean IsSubmitted);

	/** Get Is Submitted	  */
	public boolean isSubmitted();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name Note10_VAT */
    public static final String COLUMNNAME_Note10_VAT = "Note10_VAT";

	/** Set Note10_VAT	  */
	public void setNote10_VAT (BigDecimal Note10_VAT);

	/** Get Note10_VAT	  */
	public BigDecimal getNote10_VAT();

    /** Column name Note10_Value */
    public static final String COLUMNNAME_Note10_Value = "Note10_Value";

	/** Set Note10_Value	  */
	public void setNote10_Value (BigDecimal Note10_Value);

	/** Get Note10_Value	  */
	public BigDecimal getNote10_Value();

    /** Column name Note11_VAT */
    public static final String COLUMNNAME_Note11_VAT = "Note11_VAT";

	/** Set Note11_VAT	  */
	public void setNote11_VAT (BigDecimal Note11_VAT);

	/** Get Note11_VAT	  */
	public BigDecimal getNote11_VAT();

    /** Column name Note11_Value */
    public static final String COLUMNNAME_Note11_Value = "Note11_Value";

	/** Set Note11_Value	  */
	public void setNote11_Value (BigDecimal Note11_Value);

	/** Get Note11_Value	  */
	public BigDecimal getNote11_Value();

    /** Column name Note12_VAT */
    public static final String COLUMNNAME_Note12_VAT = "Note12_VAT";

	/** Set Note12_VAT	  */
	public void setNote12_VAT (BigDecimal Note12_VAT);

	/** Get Note12_VAT	  */
	public BigDecimal getNote12_VAT();

    /** Column name Note12_Value */
    public static final String COLUMNNAME_Note12_Value = "Note12_Value";

	/** Set Note12_Value	  */
	public void setNote12_Value (BigDecimal Note12_Value);

	/** Get Note12_Value	  */
	public BigDecimal getNote12_Value();

    /** Column name Note13_VAT */
    public static final String COLUMNNAME_Note13_VAT = "Note13_VAT";

	/** Set Note13_VAT	  */
	public void setNote13_VAT (BigDecimal Note13_VAT);

	/** Get Note13_VAT	  */
	public BigDecimal getNote13_VAT();

    /** Column name Note13_Value */
    public static final String COLUMNNAME_Note13_Value = "Note13_Value";

	/** Set Note13_Value	  */
	public void setNote13_Value (BigDecimal Note13_Value);

	/** Get Note13_Value	  */
	public BigDecimal getNote13_Value();

    /** Column name Note14_VAT */
    public static final String COLUMNNAME_Note14_VAT = "Note14_VAT";

	/** Set Note14_VAT	  */
	public void setNote14_VAT (BigDecimal Note14_VAT);

	/** Get Note14_VAT	  */
	public BigDecimal getNote14_VAT();

    /** Column name Note14_Value */
    public static final String COLUMNNAME_Note14_Value = "Note14_Value";

	/** Set Note14_Value	  */
	public void setNote14_Value (BigDecimal Note14_Value);

	/** Get Note14_Value	  */
	public BigDecimal getNote14_Value();

    /** Column name Note15_VAT */
    public static final String COLUMNNAME_Note15_VAT = "Note15_VAT";

	/** Set Note15_VAT	  */
	public void setNote15_VAT (BigDecimal Note15_VAT);

	/** Get Note15_VAT	  */
	public BigDecimal getNote15_VAT();

    /** Column name Note15_Value */
    public static final String COLUMNNAME_Note15_Value = "Note15_Value";

	/** Set Note15_Value	  */
	public void setNote15_Value (BigDecimal Note15_Value);

	/** Get Note15_Value	  */
	public BigDecimal getNote15_Value();

    /** Column name Note16_VAT */
    public static final String COLUMNNAME_Note16_VAT = "Note16_VAT";

	/** Set Note16_VAT	  */
	public void setNote16_VAT (BigDecimal Note16_VAT);

	/** Get Note16_VAT	  */
	public BigDecimal getNote16_VAT();

    /** Column name Note16_Value */
    public static final String COLUMNNAME_Note16_Value = "Note16_Value";

	/** Set Note16_Value	  */
	public void setNote16_Value (BigDecimal Note16_Value);

	/** Get Note16_Value	  */
	public BigDecimal getNote16_Value();

    /** Column name Note17_VAT */
    public static final String COLUMNNAME_Note17_VAT = "Note17_VAT";

	/** Set Note17_VAT	  */
	public void setNote17_VAT (BigDecimal Note17_VAT);

	/** Get Note17_VAT	  */
	public BigDecimal getNote17_VAT();

    /** Column name Note17_Value */
    public static final String COLUMNNAME_Note17_Value = "Note17_Value";

	/** Set Note17_Value	  */
	public void setNote17_Value (BigDecimal Note17_Value);

	/** Get Note17_Value	  */
	public BigDecimal getNote17_Value();

    /** Column name Note18_VAT */
    public static final String COLUMNNAME_Note18_VAT = "Note18_VAT";

	/** Set Note18_VAT	  */
	public void setNote18_VAT (BigDecimal Note18_VAT);

	/** Get Note18_VAT	  */
	public BigDecimal getNote18_VAT();

    /** Column name Note18_Value */
    public static final String COLUMNNAME_Note18_Value = "Note18_Value";

	/** Set Note18_Value	  */
	public void setNote18_Value (BigDecimal Note18_Value);

	/** Get Note18_Value	  */
	public BigDecimal getNote18_Value();

    /** Column name Note19_VAT */
    public static final String COLUMNNAME_Note19_VAT = "Note19_VAT";

	/** Set Note19_VAT	  */
	public void setNote19_VAT (BigDecimal Note19_VAT);

	/** Get Note19_VAT	  */
	public BigDecimal getNote19_VAT();

    /** Column name Note19_Value */
    public static final String COLUMNNAME_Note19_Value = "Note19_Value";

	/** Set Note19_Value	  */
	public void setNote19_Value (BigDecimal Note19_Value);

	/** Get Note19_Value	  */
	public BigDecimal getNote19_Value();

    /** Column name Note1_SD */
    public static final String COLUMNNAME_Note1_SD = "Note1_SD";

	/** Set Note1_SD	  */
	public void setNote1_SD (BigDecimal Note1_SD);

	/** Get Note1_SD	  */
	public BigDecimal getNote1_SD();

    /** Column name Note1_VAT */
    public static final String COLUMNNAME_Note1_VAT = "Note1_VAT";

	/** Set Note1_VAT	  */
	public void setNote1_VAT (BigDecimal Note1_VAT);

	/** Get Note1_VAT	  */
	public BigDecimal getNote1_VAT();

    /** Column name Note1_Value */
    public static final String COLUMNNAME_Note1_Value = "Note1_Value";

	/** Set Note1_Value	  */
	public void setNote1_Value (BigDecimal Note1_Value);

	/** Get Note1_Value	  */
	public BigDecimal getNote1_Value();

    /** Column name Note20_VAT */
    public static final String COLUMNNAME_Note20_VAT = "Note20_VAT";

	/** Set Note20_VAT	  */
	public void setNote20_VAT (BigDecimal Note20_VAT);

	/** Get Note20_VAT	  */
	public BigDecimal getNote20_VAT();

    /** Column name Note20_Value */
    public static final String COLUMNNAME_Note20_Value = "Note20_Value";

	/** Set Note20_Value	  */
	public void setNote20_Value (BigDecimal Note20_Value);

	/** Get Note20_Value	  */
	public BigDecimal getNote20_Value();

    /** Column name Note21_VAT */
    public static final String COLUMNNAME_Note21_VAT = "Note21_VAT";

	/** Set Note21_VAT	  */
	public void setNote21_VAT (BigDecimal Note21_VAT);

	/** Get Note21_VAT	  */
	public BigDecimal getNote21_VAT();

    /** Column name Note21_Value */
    public static final String COLUMNNAME_Note21_Value = "Note21_Value";

	/** Set Note21_Value	  */
	public void setNote21_Value (BigDecimal Note21_Value);

	/** Get Note21_Value	  */
	public BigDecimal getNote21_Value();

    /** Column name Note22_VAT */
    public static final String COLUMNNAME_Note22_VAT = "Note22_VAT";

	/** Set Note22_VAT	  */
	public void setNote22_VAT (BigDecimal Note22_VAT);

	/** Get Note22_VAT	  */
	public BigDecimal getNote22_VAT();

    /** Column name Note22_Value */
    public static final String COLUMNNAME_Note22_Value = "Note22_Value";

	/** Set Note22_Value	  */
	public void setNote22_Value (BigDecimal Note22_Value);

	/** Get Note22_Value	  */
	public BigDecimal getNote22_Value();

    /** Column name Note23_VAT */
    public static final String COLUMNNAME_Note23_VAT = "Note23_VAT";

	/** Set Note23_VAT	  */
	public void setNote23_VAT (BigDecimal Note23_VAT);

	/** Get Note23_VAT	  */
	public BigDecimal getNote23_VAT();

    /** Column name Note23_Value */
    public static final String COLUMNNAME_Note23_Value = "Note23_Value";

	/** Set Note23_Value	  */
	public void setNote23_Value (BigDecimal Note23_Value);

	/** Get Note23_Value	  */
	public BigDecimal getNote23_Value();

    /** Column name Note24_VAT */
    public static final String COLUMNNAME_Note24_VAT = "Note24_VAT";

	/** Set Note24_VAT	  */
	public void setNote24_VAT (BigDecimal Note24_VAT);

	/** Get Note24_VAT	  */
	public BigDecimal getNote24_VAT();

    /** Column name Note25_VAT */
    public static final String COLUMNNAME_Note25_VAT = "Note25_VAT";

	/** Set Note25_VAT	  */
	public void setNote25_VAT (BigDecimal Note25_VAT);

	/** Get Note25_VAT	  */
	public BigDecimal getNote25_VAT();

    /** Column name Note26_VAT */
    public static final String COLUMNNAME_Note26_VAT = "Note26_VAT";

	/** Set Note26_VAT	  */
	public void setNote26_VAT (BigDecimal Note26_VAT);

	/** Get Note26_VAT	  */
	public BigDecimal getNote26_VAT();

    /** Column name Note27_VAT */
    public static final String COLUMNNAME_Note27_VAT = "Note27_VAT";

	/** Set Note27_VAT	  */
	public void setNote27_VAT (BigDecimal Note27_VAT);

	/** Get Note27_VAT	  */
	public BigDecimal getNote27_VAT();

    /** Column name Note28_VAT */
    public static final String COLUMNNAME_Note28_VAT = "Note28_VAT";

	/** Set Note28_VAT	  */
	public void setNote28_VAT (BigDecimal Note28_VAT);

	/** Get Note28_VAT	  */
	public BigDecimal getNote28_VAT();

    /** Column name Note29_VAT */
    public static final String COLUMNNAME_Note29_VAT = "Note29_VAT";

	/** Set Note29_VAT	  */
	public void setNote29_VAT (BigDecimal Note29_VAT);

	/** Get Note29_VAT	  */
	public BigDecimal getNote29_VAT();

    /** Column name Note2_SD */
    public static final String COLUMNNAME_Note2_SD = "Note2_SD";

	/** Set Note2_SD	  */
	public void setNote2_SD (BigDecimal Note2_SD);

	/** Get Note2_SD	  */
	public BigDecimal getNote2_SD();

    /** Column name Note2_VAT */
    public static final String COLUMNNAME_Note2_VAT = "Note2_VAT";

	/** Set Note2_VAT	  */
	public void setNote2_VAT (BigDecimal Note2_VAT);

	/** Get Note2_VAT	  */
	public BigDecimal getNote2_VAT();

    /** Column name Note2_Value */
    public static final String COLUMNNAME_Note2_Value = "Note2_Value";

	/** Set Note2_Value	  */
	public void setNote2_Value (BigDecimal Note2_Value);

	/** Get Note2_Value	  */
	public BigDecimal getNote2_Value();

    /** Column name Note30_VAT */
    public static final String COLUMNNAME_Note30_VAT = "Note30_VAT";

	/** Set Note30_VAT	  */
	public void setNote30_VAT (BigDecimal Note30_VAT);

	/** Get Note30_VAT	  */
	public BigDecimal getNote30_VAT();

    /** Column name Note31_VAT */
    public static final String COLUMNNAME_Note31_VAT = "Note31_VAT";

	/** Set Note31_VAT	  */
	public void setNote31_VAT (BigDecimal Note31_VAT);

	/** Get Note31_VAT	  */
	public BigDecimal getNote31_VAT();

    /** Column name Note32_VAT */
    public static final String COLUMNNAME_Note32_VAT = "Note32_VAT";

	/** Set Note32_VAT	  */
	public void setNote32_VAT (BigDecimal Note32_VAT);

	/** Get Note32_VAT	  */
	public BigDecimal getNote32_VAT();

    /** Column name Note33_VAT */
    public static final String COLUMNNAME_Note33_VAT = "Note33_VAT";

	/** Set Note33_VAT	  */
	public void setNote33_VAT (BigDecimal Note33_VAT);

	/** Get Note33_VAT	  */
	public BigDecimal getNote33_VAT();

    /** Column name Note34_Amount */
    public static final String COLUMNNAME_Note34_Amount = "Note34_Amount";

	/** Set Note34_Amount	  */
	public void setNote34_Amount (BigDecimal Note34_Amount);

	/** Get Note34_Amount	  */
	public BigDecimal getNote34_Amount();

    /** Column name Note35_Amount */
    public static final String COLUMNNAME_Note35_Amount = "Note35_Amount";

	/** Set Note35_Amount	  */
	public void setNote35_Amount (BigDecimal Note35_Amount);

	/** Get Note35_Amount	  */
	public BigDecimal getNote35_Amount();

    /** Column name Note36_Amount */
    public static final String COLUMNNAME_Note36_Amount = "Note36_Amount";

	/** Set Note36_Amount	  */
	public void setNote36_Amount (BigDecimal Note36_Amount);

	/** Get Note36_Amount	  */
	public BigDecimal getNote36_Amount();

    /** Column name Note37_Amount */
    public static final String COLUMNNAME_Note37_Amount = "Note37_Amount";

	/** Set Note37_Amount	  */
	public void setNote37_Amount (BigDecimal Note37_Amount);

	/** Get Note37_Amount	  */
	public BigDecimal getNote37_Amount();

    /** Column name Note38_Amount */
    public static final String COLUMNNAME_Note38_Amount = "Note38_Amount";

	/** Set Note38_Amount	  */
	public void setNote38_Amount (BigDecimal Note38_Amount);

	/** Get Note38_Amount	  */
	public BigDecimal getNote38_Amount();

    /** Column name Note39_Amount */
    public static final String COLUMNNAME_Note39_Amount = "Note39_Amount";

	/** Set Note39_Amount	  */
	public void setNote39_Amount (BigDecimal Note39_Amount);

	/** Get Note39_Amount	  */
	public BigDecimal getNote39_Amount();

    /** Column name Note3_SD */
    public static final String COLUMNNAME_Note3_SD = "Note3_SD";

	/** Set Note3_SD	  */
	public void setNote3_SD (BigDecimal Note3_SD);

	/** Get Note3_SD	  */
	public BigDecimal getNote3_SD();

    /** Column name Note3_VAT */
    public static final String COLUMNNAME_Note3_VAT = "Note3_VAT";

	/** Set Note3_VAT	  */
	public void setNote3_VAT (BigDecimal Note3_VAT);

	/** Get Note3_VAT	  */
	public BigDecimal getNote3_VAT();

    /** Column name Note3_Value */
    public static final String COLUMNNAME_Note3_Value = "Note3_Value";

	/** Set Note3_Value	  */
	public void setNote3_Value (BigDecimal Note3_Value);

	/** Get Note3_Value	  */
	public BigDecimal getNote3_Value();

    /** Column name Note40_Amount */
    public static final String COLUMNNAME_Note40_Amount = "Note40_Amount";

	/** Set Note40_Amount	  */
	public void setNote40_Amount (BigDecimal Note40_Amount);

	/** Get Note40_Amount	  */
	public BigDecimal getNote40_Amount();

    /** Column name Note41_Amount */
    public static final String COLUMNNAME_Note41_Amount = "Note41_Amount";

	/** Set Note41_Amount	  */
	public void setNote41_Amount (BigDecimal Note41_Amount);

	/** Get Note41_Amount	  */
	public BigDecimal getNote41_Amount();

    /** Column name Note42_Amount */
    public static final String COLUMNNAME_Note42_Amount = "Note42_Amount";

	/** Set Note42_Amount	  */
	public void setNote42_Amount (BigDecimal Note42_Amount);

	/** Get Note42_Amount	  */
	public BigDecimal getNote42_Amount();

    /** Column name Note43_Amount */
    public static final String COLUMNNAME_Note43_Amount = "Note43_Amount";

	/** Set Note43_Amount	  */
	public void setNote43_Amount (BigDecimal Note43_Amount);

	/** Get Note43_Amount	  */
	public BigDecimal getNote43_Amount();

    /** Column name Note44_Amount */
    public static final String COLUMNNAME_Note44_Amount = "Note44_Amount";

	/** Set Note44_Amount	  */
	public void setNote44_Amount (BigDecimal Note44_Amount);

	/** Get Note44_Amount	  */
	public BigDecimal getNote44_Amount();

    /** Column name Note45_Amount */
    public static final String COLUMNNAME_Note45_Amount = "Note45_Amount";

	/** Set Note45_Amount	  */
	public void setNote45_Amount (BigDecimal Note45_Amount);

	/** Get Note45_Amount	  */
	public BigDecimal getNote45_Amount();

    /** Column name Note46_Amount */
    public static final String COLUMNNAME_Note46_Amount = "Note46_Amount";

	/** Set Note46_Amount	  */
	public void setNote46_Amount (BigDecimal Note46_Amount);

	/** Get Note46_Amount	  */
	public BigDecimal getNote46_Amount();

    /** Column name Note47_Amount */
    public static final String COLUMNNAME_Note47_Amount = "Note47_Amount";

	/** Set Note47_Amount	  */
	public void setNote47_Amount (BigDecimal Note47_Amount);

	/** Get Note47_Amount	  */
	public BigDecimal getNote47_Amount();

    /** Column name Note48_Amount */
    public static final String COLUMNNAME_Note48_Amount = "Note48_Amount";

	/** Set Note48_Amount	  */
	public void setNote48_Amount (BigDecimal Note48_Amount);

	/** Get Note48_Amount	  */
	public BigDecimal getNote48_Amount();

    /** Column name Note49_Amount */
    public static final String COLUMNNAME_Note49_Amount = "Note49_Amount";

	/** Set Note49_Amount	  */
	public void setNote49_Amount (BigDecimal Note49_Amount);

	/** Get Note49_Amount	  */
	public BigDecimal getNote49_Amount();

    /** Column name Note4_SD */
    public static final String COLUMNNAME_Note4_SD = "Note4_SD";

	/** Set Note4_SD	  */
	public void setNote4_SD (BigDecimal Note4_SD);

	/** Get Note4_SD	  */
	public BigDecimal getNote4_SD();

    /** Column name Note4_VAT */
    public static final String COLUMNNAME_Note4_VAT = "Note4_VAT";

	/** Set Note4_VAT	  */
	public void setNote4_VAT (BigDecimal Note4_VAT);

	/** Get Note4_VAT	  */
	public BigDecimal getNote4_VAT();

    /** Column name Note4_Value */
    public static final String COLUMNNAME_Note4_Value = "Note4_Value";

	/** Set Note4_Value	  */
	public void setNote4_Value (BigDecimal Note4_Value);

	/** Get Note4_Value	  */
	public BigDecimal getNote4_Value();

    /** Column name Note50_Amount */
    public static final String COLUMNNAME_Note50_Amount = "Note50_Amount";

	/** Set Note50_Amount	  */
	public void setNote50_Amount (BigDecimal Note50_Amount);

	/** Get Note50_Amount	  */
	public BigDecimal getNote50_Amount();

    /** Column name Note51_Amount */
    public static final String COLUMNNAME_Note51_Amount = "Note51_Amount";

	/** Set Note51_Amount	  */
	public void setNote51_Amount (BigDecimal Note51_Amount);

	/** Get Note51_Amount	  */
	public BigDecimal getNote51_Amount();

    /** Column name Note52_Amount */
    public static final String COLUMNNAME_Note52_Amount = "Note52_Amount";

	/** Set Note52_Amount	  */
	public void setNote52_Amount (BigDecimal Note52_Amount);

	/** Get Note52_Amount	  */
	public BigDecimal getNote52_Amount();

    /** Column name Note53_Amount */
    public static final String COLUMNNAME_Note53_Amount = "Note53_Amount";

	/** Set Note53_Amount	  */
	public void setNote53_Amount (BigDecimal Note53_Amount);

	/** Get Note53_Amount	  */
	public BigDecimal getNote53_Amount();

    /** Column name Note54_Amount */
    public static final String COLUMNNAME_Note54_Amount = "Note54_Amount";

	/** Set Note54_Amount	  */
	public void setNote54_Amount (BigDecimal Note54_Amount);

	/** Get Note54_Amount	  */
	public BigDecimal getNote54_Amount();

    /** Column name Note55_Amount */
    public static final String COLUMNNAME_Note55_Amount = "Note55_Amount";

	/** Set Note55_Amount	  */
	public void setNote55_Amount (BigDecimal Note55_Amount);

	/** Get Note55_Amount	  */
	public BigDecimal getNote55_Amount();

    /** Column name Note56_Amount */
    public static final String COLUMNNAME_Note56_Amount = "Note56_Amount";

	/** Set Note56_Amount	  */
	public void setNote56_Amount (BigDecimal Note56_Amount);

	/** Get Note56_Amount	  */
	public BigDecimal getNote56_Amount();

    /** Column name Note57_Amount */
    public static final String COLUMNNAME_Note57_Amount = "Note57_Amount";

	/** Set Note57_Amount	  */
	public void setNote57_Amount (BigDecimal Note57_Amount);

	/** Get Note57_Amount	  */
	public BigDecimal getNote57_Amount();

    /** Column name Note58_AccountCode */
    public static final String COLUMNNAME_Note58_AccountCode = "Note58_AccountCode";

	/** Set Note58_AccountCode	  */
	public void setNote58_AccountCode (String Note58_AccountCode);

	/** Get Note58_AccountCode	  */
	public String getNote58_AccountCode();

    /** Column name Note58_Amount */
    public static final String COLUMNNAME_Note58_Amount = "Note58_Amount";

	/** Set Note58_Amount	  */
	public void setNote58_Amount (BigDecimal Note58_Amount);

	/** Get Note58_Amount	  */
	public BigDecimal getNote58_Amount();

    /** Column name Note59_AccountCode */
    public static final String COLUMNNAME_Note59_AccountCode = "Note59_AccountCode";

	/** Set Note59_AccountCode	  */
	public void setNote59_AccountCode (String Note59_AccountCode);

	/** Get Note59_AccountCode	  */
	public String getNote59_AccountCode();

    /** Column name Note59_Amount */
    public static final String COLUMNNAME_Note59_Amount = "Note59_Amount";

	/** Set Note59_Amount	  */
	public void setNote59_Amount (BigDecimal Note59_Amount);

	/** Get Note59_Amount	  */
	public BigDecimal getNote59_Amount();

    /** Column name Note5_SD */
    public static final String COLUMNNAME_Note5_SD = "Note5_SD";

	/** Set Note5_SD	  */
	public void setNote5_SD (BigDecimal Note5_SD);

	/** Get Note5_SD	  */
	public BigDecimal getNote5_SD();

    /** Column name Note5_VAT */
    public static final String COLUMNNAME_Note5_VAT = "Note5_VAT";

	/** Set Note5_VAT	  */
	public void setNote5_VAT (BigDecimal Note5_VAT);

	/** Get Note5_VAT	  */
	public BigDecimal getNote5_VAT();

    /** Column name Note5_Value */
    public static final String COLUMNNAME_Note5_Value = "Note5_Value";

	/** Set Note5_Value	  */
	public void setNote5_Value (BigDecimal Note5_Value);

	/** Get Note5_Value	  */
	public BigDecimal getNote5_Value();

    /** Column name Note60_AccountCode */
    public static final String COLUMNNAME_Note60_AccountCode = "Note60_AccountCode";

	/** Set Note60_AccountCode	  */
	public void setNote60_AccountCode (String Note60_AccountCode);

	/** Get Note60_AccountCode	  */
	public String getNote60_AccountCode();

    /** Column name Note60_Amount */
    public static final String COLUMNNAME_Note60_Amount = "Note60_Amount";

	/** Set Note60_Amount	  */
	public void setNote60_Amount (BigDecimal Note60_Amount);

	/** Get Note60_Amount	  */
	public BigDecimal getNote60_Amount();

    /** Column name Note61_AccountCode */
    public static final String COLUMNNAME_Note61_AccountCode = "Note61_AccountCode";

	/** Set Note61_AccountCode	  */
	public void setNote61_AccountCode (String Note61_AccountCode);

	/** Get Note61_AccountCode	  */
	public String getNote61_AccountCode();

    /** Column name Note61_Amount */
    public static final String COLUMNNAME_Note61_Amount = "Note61_Amount";

	/** Set Note61_Amount	  */
	public void setNote61_Amount (BigDecimal Note61_Amount);

	/** Get Note61_Amount	  */
	public BigDecimal getNote61_Amount();

    /** Column name Note62_AccountCode */
    public static final String COLUMNNAME_Note62_AccountCode = "Note62_AccountCode";

	/** Set Note62_AccountCode	  */
	public void setNote62_AccountCode (String Note62_AccountCode);

	/** Get Note62_AccountCode	  */
	public String getNote62_AccountCode();

    /** Column name Note62_Amount */
    public static final String COLUMNNAME_Note62_Amount = "Note62_Amount";

	/** Set Note62_Amount	  */
	public void setNote62_Amount (BigDecimal Note62_Amount);

	/** Get Note62_Amount	  */
	public BigDecimal getNote62_Amount();

    /** Column name Note63_AccountCode */
    public static final String COLUMNNAME_Note63_AccountCode = "Note63_AccountCode";

	/** Set Note63_AccountCode	  */
	public void setNote63_AccountCode (String Note63_AccountCode);

	/** Get Note63_AccountCode	  */
	public String getNote63_AccountCode();

    /** Column name Note63_Amount */
    public static final String COLUMNNAME_Note63_Amount = "Note63_Amount";

	/** Set Note63_Amount	  */
	public void setNote63_Amount (BigDecimal Note63_Amount);

	/** Get Note63_Amount	  */
	public BigDecimal getNote63_Amount();

    /** Column name Note64_AccountCode */
    public static final String COLUMNNAME_Note64_AccountCode = "Note64_AccountCode";

	/** Set Note64_AccountCode	  */
	public void setNote64_AccountCode (String Note64_AccountCode);

	/** Get Note64_AccountCode	  */
	public String getNote64_AccountCode();

    /** Column name Note64_Amount */
    public static final String COLUMNNAME_Note64_Amount = "Note64_Amount";

	/** Set Note64_Amount	  */
	public void setNote64_Amount (BigDecimal Note64_Amount);

	/** Get Note64_Amount	  */
	public BigDecimal getNote64_Amount();

    /** Column name Note65_Amount */
    public static final String COLUMNNAME_Note65_Amount = "Note65_Amount";

	/** Set Note65_Amount	  */
	public void setNote65_Amount (BigDecimal Note65_Amount);

	/** Get Note65_Amount	  */
	public BigDecimal getNote65_Amount();

    /** Column name Note66_Amount */
    public static final String COLUMNNAME_Note66_Amount = "Note66_Amount";

	/** Set Note66_Amount	  */
	public void setNote66_Amount (BigDecimal Note66_Amount);

	/** Get Note66_Amount	  */
	public BigDecimal getNote66_Amount();

    /** Column name Note67_Amount */
    public static final String COLUMNNAME_Note67_Amount = "Note67_Amount";

	/** Set Note67_Amount	  */
	public void setNote67_Amount (BigDecimal Note67_Amount);

	/** Get Note67_Amount	  */
	public BigDecimal getNote67_Amount();

    /** Column name Note68_Amount */
    public static final String COLUMNNAME_Note68_Amount = "Note68_Amount";

	/** Set Note68_Amount	  */
	public void setNote68_Amount (BigDecimal Note68_Amount);

	/** Get Note68_Amount	  */
	public BigDecimal getNote68_Amount();

    /** Column name Note6_SD */
    public static final String COLUMNNAME_Note6_SD = "Note6_SD";

	/** Set Note6_SD	  */
	public void setNote6_SD (BigDecimal Note6_SD);

	/** Get Note6_SD	  */
	public BigDecimal getNote6_SD();

    /** Column name Note6_VAT */
    public static final String COLUMNNAME_Note6_VAT = "Note6_VAT";

	/** Set Note6_VAT	  */
	public void setNote6_VAT (BigDecimal Note6_VAT);

	/** Get Note6_VAT	  */
	public BigDecimal getNote6_VAT();

    /** Column name Note6_Value */
    public static final String COLUMNNAME_Note6_Value = "Note6_Value";

	/** Set Note6_Value	  */
	public void setNote6_Value (BigDecimal Note6_Value);

	/** Get Note6_Value	  */
	public BigDecimal getNote6_Value();

    /** Column name Note7_SD */
    public static final String COLUMNNAME_Note7_SD = "Note7_SD";

	/** Set Note7_SD	  */
	public void setNote7_SD (BigDecimal Note7_SD);

	/** Get Note7_SD	  */
	public BigDecimal getNote7_SD();

    /** Column name Note7_VAT */
    public static final String COLUMNNAME_Note7_VAT = "Note7_VAT";

	/** Set Note7_VAT	  */
	public void setNote7_VAT (BigDecimal Note7_VAT);

	/** Get Note7_VAT	  */
	public BigDecimal getNote7_VAT();

    /** Column name Note7_Value */
    public static final String COLUMNNAME_Note7_Value = "Note7_Value";

	/** Set Note7_Value	  */
	public void setNote7_Value (BigDecimal Note7_Value);

	/** Get Note7_Value	  */
	public BigDecimal getNote7_Value();

    /** Column name Note8_SD */
    public static final String COLUMNNAME_Note8_SD = "Note8_SD";

	/** Set Note8_SD	  */
	public void setNote8_SD (BigDecimal Note8_SD);

	/** Get Note8_SD	  */
	public BigDecimal getNote8_SD();

    /** Column name Note8_VAT */
    public static final String COLUMNNAME_Note8_VAT = "Note8_VAT";

	/** Set Note8_VAT	  */
	public void setNote8_VAT (BigDecimal Note8_VAT);

	/** Get Note8_VAT	  */
	public BigDecimal getNote8_VAT();

    /** Column name Note8_Value */
    public static final String COLUMNNAME_Note8_Value = "Note8_Value";

	/** Set Note8_Value	  */
	public void setNote8_Value (BigDecimal Note8_Value);

	/** Get Note8_Value	  */
	public BigDecimal getNote8_Value();

    /** Column name Note9_SD */
    public static final String COLUMNNAME_Note9_SD = "Note9_SD";

	/** Set Note9_SD	  */
	public void setNote9_SD (BigDecimal Note9_SD);

	/** Get Note9_SD	  */
	public BigDecimal getNote9_SD();

    /** Column name Note9_VAT */
    public static final String COLUMNNAME_Note9_VAT = "Note9_VAT";

	/** Set Note9_VAT	  */
	public void setNote9_VAT (BigDecimal Note9_VAT);

	/** Get Note9_VAT	  */
	public BigDecimal getNote9_VAT();

    /** Column name Note9_Value */
    public static final String COLUMNNAME_Note9_Value = "Note9_Value";

	/** Set Note9_Value	  */
	public void setNote9_Value (BigDecimal Note9_Value);

	/** Get Note9_Value	  */
	public BigDecimal getNote9_Value();

    /** Column name POReference */
    public static final String COLUMNNAME_POReference = "POReference";

	/** Set Ext. Reference.
	  * Transaction Reference Number (Sales Order, Purchase Order) of your Business Partner
	  */
	public void setPOReference (String POReference);

	/** Get Ext. Reference.
	  * Transaction Reference Number (Sales Order, Purchase Order) of your Business Partner
	  */
	public String getPOReference();

    /** Column name Phone */
    public static final String COLUMNNAME_Phone = "Phone";

	/** Set Phone.
	  * Identifies a telephone number
	  */
	public void setPhone (String Phone);

	/** Get Phone.
	  * Identifies a telephone number
	  */
	public String getPhone();

    /** Column name Reference */
    public static final String COLUMNNAME_Reference = "Reference";

	/** Set Reference.
	  * Reference for this record
	  */
	public void setReference (String Reference);

	/** Get Reference.
	  * Reference for this record
	  */
	public String getReference();

    /** Column name ReturnType */
    public static final String COLUMNNAME_ReturnType = "ReturnType";

	/** Set ReturnType	  */
	public void setReturnType (String ReturnType);

	/** Get ReturnType	  */
	public String getReturnType();

    /** Column name T_ReturnFormData_ID */
    public static final String COLUMNNAME_T_ReturnFormData_ID = "T_ReturnFormData_ID";

	/** Set Return Form Data	  */
	public void setT_ReturnFormData_ID (int T_ReturnFormData_ID);

	/** Get Return Form Data	  */
	public int getT_ReturnFormData_ID();

    /** Column name T_ReturnFormData_UU */
    public static final String COLUMNNAME_T_ReturnFormData_UU = "T_ReturnFormData_UU";

	/** Set T_ReturnFormData_UU	  */
	public void setT_ReturnFormData_UU (String T_ReturnFormData_UU);

	/** Get T_ReturnFormData_UU	  */
	public String getT_ReturnFormData_UU();

    /** Column name TaxID */
    public static final String COLUMNNAME_TaxID = "TaxID";

	/** Set BIN / NID.
	  * Tax Identification
	  */
	public void setTaxID (String TaxID);

	/** Get BIN / NID.
	  * Tax Identification
	  */
	public String getTaxID();

    /** Column name Taxpayer */
    public static final String COLUMNNAME_Taxpayer = "Taxpayer";

	/** Set Taxpayer	  */
	public void setTaxpayer (String Taxpayer);

	/** Get Taxpayer	  */
	public String getTaxpayer();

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
