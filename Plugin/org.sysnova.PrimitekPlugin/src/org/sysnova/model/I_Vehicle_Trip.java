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

/** Generated Interface for Vehicle_Trip
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
public interface I_Vehicle_Trip 
{

    /** TableName=Vehicle_Trip */
    public static final String Table_Name = "Vehicle_Trip";

    /** AD_Table_ID=1000133 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name ACFuel */
    public static final String COLUMNNAME_ACFuel = "ACFuel";

	/** Set ACFuel	  */
	public void setACFuel (BigDecimal ACFuel);

	/** Get ACFuel	  */
	public BigDecimal getACFuel();

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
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

    /** Column name C_BP_FuelPumpParty_ID */
    public static final String COLUMNNAME_C_BP_FuelPumpParty_ID = "C_BP_FuelPumpParty_ID";

	/** Set Fuel Pump Party	  */
	public void setC_BP_FuelPumpParty_ID (int C_BP_FuelPumpParty_ID);

	/** Get Fuel Pump Party	  */
	public int getC_BP_FuelPumpParty_ID();

	public org.compiere.model.I_C_BPartner getC_BP_FuelPumpParty() throws RuntimeException;

    /** Column name C_BPartnerCustomer_ID */
    public static final String COLUMNNAME_C_BPartnerCustomer_ID = "C_BPartnerCustomer_ID";

	/** Set C_BPartnerCustomer_ID	  */
	public void setC_BPartnerCustomer_ID (int C_BPartnerCustomer_ID);

	/** Get C_BPartnerCustomer_ID	  */
	public int getC_BPartnerCustomer_ID();

	public org.compiere.model.I_C_BPartner getC_BPartnerCustomer() throws RuntimeException;

    /** Column name C_BPartnerHelper_ID */
    public static final String COLUMNNAME_C_BPartnerHelper_ID = "C_BPartnerHelper_ID";

	/** Set C_BPartnerHelper_ID	  */
	public void setC_BPartnerHelper_ID (int C_BPartnerHelper_ID);

	/** Get C_BPartnerHelper_ID	  */
	public int getC_BPartnerHelper_ID();

	public org.compiere.model.I_C_BPartner getC_BPartnerHelper() throws RuntimeException;

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner.
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner.
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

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

    /** Column name CustomerName */
    public static final String COLUMNNAME_CustomerName = "CustomerName";

	/** Set Customer Name	  */
	public void setCustomerName (String CustomerName);

	/** Get Customer Name	  */
	public String getCustomerName();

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

    /** Column name DateFinish */
    public static final String COLUMNNAME_DateFinish = "DateFinish";

	/** Set Finish Date.
	  * Finish or (planned) completion date
	  */
	public void setDateFinish (Timestamp DateFinish);

	/** Get Finish Date.
	  * Finish or (planned) completion date
	  */
	public Timestamp getDateFinish();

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

    /** Column name DistanceCovered */
    public static final String COLUMNNAME_DistanceCovered = "DistanceCovered";

	/** Set Distance Covered	  */
	public void setDistanceCovered (BigDecimal DistanceCovered);

	/** Get Distance Covered	  */
	public BigDecimal getDistanceCovered();

    /** Column name DistanceCoveredGPRS */
    public static final String COLUMNNAME_DistanceCoveredGPRS = "DistanceCoveredGPRS";

	/** Set Distance Covered GPRS	  */
	public void setDistanceCoveredGPRS (BigDecimal DistanceCoveredGPRS);

	/** Get Distance Covered GPRS	  */
	public BigDecimal getDistanceCoveredGPRS();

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

    /** Column name DriverName */
    public static final String COLUMNNAME_DriverName = "DriverName";

	/** Set Driver Name	  */
	public void setDriverName (String DriverName);

	/** Get Driver Name	  */
	public String getDriverName();

    /** Column name Duration */
    public static final String COLUMNNAME_Duration = "Duration";

	/** Set Duration.
	  * Normal Duration in Duration Unit
	  */
	public void setDuration (BigDecimal Duration);

	/** Get Duration.
	  * Normal Duration in Duration Unit
	  */
	public BigDecimal getDuration();

    /** Column name EndLocation */
    public static final String COLUMNNAME_EndLocation = "EndLocation";

	/** Set End Location	  */
	public void setEndLocation (String EndLocation);

	/** Get End Location	  */
	public String getEndLocation();

    /** Column name From_location_ID */
    public static final String COLUMNNAME_From_location_ID = "From_location_ID";

	/** Set From Location	  */
	public void setFrom_location_ID (int From_location_ID);

	/** Get From Location	  */
	public int getFrom_location_ID();

    /** Column name Fuel_Allocated */
    public static final String COLUMNNAME_Fuel_Allocated = "Fuel_Allocated";

	/** Set Fuel Allocated	  */
	public void setFuel_Allocated (BigDecimal Fuel_Allocated);

	/** Get Fuel Allocated	  */
	public BigDecimal getFuel_Allocated();

    /** Column name Fuel_Required */
    public static final String COLUMNNAME_Fuel_Required = "Fuel_Required";

	/** Set Fuel Required	  */
	public void setFuel_Required (BigDecimal Fuel_Required);

	/** Get Fuel Required	  */
	public BigDecimal getFuel_Required();

    /** Column name GatePassNo */
    public static final String COLUMNNAME_GatePassNo = "GatePassNo";

	/** Set Gate Pass No	  */
	public void setGatePassNo (String GatePassNo);

	/** Get Gate Pass No	  */
	public String getGatePassNo();

    /** Column name HelperName */
    public static final String COLUMNNAME_HelperName = "HelperName";

	/** Set Helper Name	  */
	public void setHelperName (String HelperName);

	/** Get Helper Name	  */
	public String getHelperName();

    /** Column name InspectedBy_ID */
    public static final String COLUMNNAME_InspectedBy_ID = "InspectedBy_ID";

	/** Set Vehicle Inspected By	  */
	public void setInspectedBy_ID (int InspectedBy_ID);

	/** Get Vehicle Inspected By	  */
	public int getInspectedBy_ID();

	public org.compiere.model.I_C_BPartner getInspectedBy() throws RuntimeException;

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

    /** Column name MinEntry */
    public static final String COLUMNNAME_MinEntry = "MinEntry";

	/** Set MinEntry	  */
	public void setMinEntry (Timestamp MinEntry);

	/** Get MinEntry	  */
	public Timestamp getMinEntry();

    /** Column name MobilOK */
    public static final String COLUMNNAME_MobilOK = "MobilOK";

	/** Set MobilOK	  */
	public void setMobilOK (boolean MobilOK);

	/** Get MobilOK	  */
	public boolean isMobilOK();

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();

    /** Column name StartLocation */
    public static final String COLUMNNAME_StartLocation = "StartLocation";

	/** Set Start Location	  */
	public void setStartLocation (String StartLocation);

	/** Get Start Location	  */
	public String getStartLocation();

    /** Column name StdDistance */
    public static final String COLUMNNAME_StdDistance = "StdDistance";

	/** Set StdDistance	  */
	public void setStdDistance (BigDecimal StdDistance);

	/** Get StdDistance	  */
	public BigDecimal getStdDistance();

    /** Column name T_LetterOfCredit_ID */
    public static final String COLUMNNAME_T_LetterOfCredit_ID = "T_LetterOfCredit_ID";

	/** Set Letter of Credit	  */
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID);

	/** Get Letter of Credit	  */
	public int getT_LetterOfCredit_ID();

	//public I_T_LetterOfCredit getT_LetterOfCredit() throws RuntimeException;

    /** Column name To_Location_ID */
    public static final String COLUMNNAME_To_Location_ID = "To_Location_ID";

	/** Set To Location	  */
	public void setTo_Location_ID (int To_Location_ID);

	/** Get To Location	  */
	public int getTo_Location_ID();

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

    /** Column name Vehicle_Info_ID */
    public static final String COLUMNNAME_Vehicle_Info_ID = "Vehicle_Info_ID";

	/** Set Vehicle_Info_ID	  */
	public void setVehicle_Info_ID (int Vehicle_Info_ID);

	/** Get Vehicle_Info_ID	  */
	public int getVehicle_Info_ID();

	//public I_Vehicle_Info getVehicle_Info() throws RuntimeException;

    /** Column name Vehicle_Trip_ID */
    public static final String COLUMNNAME_Vehicle_Trip_ID = "Vehicle_Trip_ID";

	/** Set Vehicle Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID);

	/** Get Vehicle Trip	  */
	public int getVehicle_Trip_ID();

    /** Column name Vehicle_Trip_UU */
    public static final String COLUMNNAME_Vehicle_Trip_UU = "Vehicle_Trip_UU";

	/** Set Vehicle_Trip_UU	  */
	public void setVehicle_Trip_UU (String Vehicle_Trip_UU);

	/** Get Vehicle_Trip_UU	  */
	public String getVehicle_Trip_UU();

    /** Column name VoidIt */
    public static final String COLUMNNAME_VoidIt = "VoidIt";

	/** Set Void It	  */
	public void setVoidIt (String VoidIt);

	/** Get Void It	  */
	public String getVoidIt();

    /** Column name dmgqty */
    public static final String COLUMNNAME_dmgqty = "dmgqty";

	/** Set Damage Qty	  */
	public void setdmgqty (BigDecimal dmgqty);

	/** Get Damage Qty	  */
	public BigDecimal getdmgqty();

    /** Column name dmgvalue */
    public static final String COLUMNNAME_dmgvalue = "dmgvalue";

	/** Set Damage Value	  */
	public void setdmgvalue (String dmgvalue);

	/** Get Damage Value	  */
	public String getdmgvalue();

    /** Column name edesc */
    public static final String COLUMNNAME_edesc = "edesc";

	/** Set edesc	  */
	public void setedesc (String edesc);

	/** Get edesc	  */
	public String getedesc();

    /** Column name efintnk */
    public static final String COLUMNNAME_efintnk = "efintnk";

	/** Set efintnk	  */
	public void setefintnk (BigDecimal efintnk);

	/** Get efintnk	  */
	public BigDecimal getefintnk();

    /** Column name eodmtr */
    public static final String COLUMNNAME_eodmtr = "eodmtr";

	/** Set eodmtr	  */
	public void seteodmtr (BigDecimal eodmtr);

	/** Get eodmtr	  */
	public BigDecimal geteodmtr();

    /** Column name fprchsd */
    public static final String COLUMNNAME_fprchsd = "fprchsd";

	/** Set fprchsd	  */
	public void setfprchsd (BigDecimal fprchsd);

	/** Get fprchsd	  */
	public BigDecimal getfprchsd();

    /** Column name isCashParty */
    public static final String COLUMNNAME_isCashParty = "isCashParty";

	/** Set Cash Party	  */
	public void setisCashParty (boolean isCashParty);

	/** Get Cash Party	  */
	public boolean isCashParty();

    /** Column name isThirdParty */
    public static final String COLUMNNAME_isThirdParty = "isThirdParty";

	/** Set Third Party	  */
	public void setisThirdParty (boolean isThirdParty);

	/** Get Third Party	  */
	public boolean isThirdParty();

    /** Column name process */
    public static final String COLUMNNAME_process = "process";

	/** Set process	  */
	public void setprocess (boolean process);

	/** Get process	  */
	public boolean isprocess();

    /** Column name sdesc */
    public static final String COLUMNNAME_sdesc = "sdesc";

	/** Set sdesc	  */
	public void setsdesc (String sdesc);

	/** Get sdesc	  */
	public String getsdesc();

    /** Column name sfintnk */
    public static final String COLUMNNAME_sfintnk = "sfintnk";

	/** Set sfintnk	  */
	public void setsfintnk (BigDecimal sfintnk);

	/** Get sfintnk	  */
	public BigDecimal getsfintnk();

    /** Column name sodmtr */
    public static final String COLUMNNAME_sodmtr = "sodmtr";

	/** Set sodmtr	  */
	public void setsodmtr (BigDecimal sodmtr);

	/** Get sodmtr	  */
	public BigDecimal getsodmtr();

    /** Column name tmpok */
    public static final String COLUMNNAME_tmpok = "tmpok";

	/** Set tmpok	  */
	public void settmpok (boolean tmpok);

	/** Get tmpok	  */
	public boolean istmpok();

    /** Column name trip */
    public static final String COLUMNNAME_trip = "trip";

	/** Set trip	  */
	public void settrip (BigDecimal trip);

	/** Get trip	  */
	public BigDecimal gettrip();

    /** Column name vehinsp */
    public static final String COLUMNNAME_vehinsp = "vehinsp";

	/** Set vehinsp	  */
	public void setvehinsp (String vehinsp);

	/** Get vehinsp	  */
	public String getvehinsp();
}
