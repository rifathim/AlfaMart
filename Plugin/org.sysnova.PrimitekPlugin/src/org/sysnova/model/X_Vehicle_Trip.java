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

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for Vehicle_Trip
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="Vehicle_Trip")
public class X_Vehicle_Trip extends PO implements I_Vehicle_Trip, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250827L;

    /** Standard Constructor */
    public X_Vehicle_Trip (Properties ctx, int Vehicle_Trip_ID, String trxName)
    {
      super (ctx, Vehicle_Trip_ID, trxName);
      /** if (Vehicle_Trip_ID == 0)
        {
			setMobilOK (false);
// N
			setValue (null);
			setVehicle_Trip_ID (0);
			setisCashParty (false);
// N
			setisThirdParty (false);
// N
			setprocess (false);
// N
			settmpok (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_Vehicle_Trip (Properties ctx, int Vehicle_Trip_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, Vehicle_Trip_ID, trxName, virtualColumns);
      /** if (Vehicle_Trip_ID == 0)
        {
			setMobilOK (false);
// N
			setValue (null);
			setVehicle_Trip_ID (0);
			setisCashParty (false);
// N
			setisThirdParty (false);
// N
			setprocess (false);
// N
			settmpok (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_Vehicle_Trip (Properties ctx, String Vehicle_Trip_UU, String trxName)
    {
      super (ctx, Vehicle_Trip_UU, trxName);
      /** if (Vehicle_Trip_UU == null)
        {
			setMobilOK (false);
// N
			setValue (null);
			setVehicle_Trip_ID (0);
			setisCashParty (false);
// N
			setisThirdParty (false);
// N
			setprocess (false);
// N
			settmpok (false);
// N
        } */
    }

    /** Standard Constructor */
    public X_Vehicle_Trip (Properties ctx, String Vehicle_Trip_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, Vehicle_Trip_UU, trxName, virtualColumns);
      /** if (Vehicle_Trip_UU == null)
        {
			setMobilOK (false);
// N
			setValue (null);
			setVehicle_Trip_ID (0);
			setisCashParty (false);
// N
			setisThirdParty (false);
// N
			setprocess (false);
// N
			settmpok (false);
// N
        } */
    }

    /** Load Constructor */
    public X_Vehicle_Trip (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_Vehicle_Trip[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set ACFuel.
		@param ACFuel ACFuel
	*/
	public void setACFuel (BigDecimal ACFuel)
	{
		set_Value (COLUMNNAME_ACFuel, ACFuel);
	}

	/** Get ACFuel.
		@return ACFuel	  */
	public BigDecimal getACFuel()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ACFuel);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Amount.
		@param Amount Amount in a defined currency
	*/
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_BPartner getC_BP_FuelPumpParty() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BP_FuelPumpParty_ID(), get_TrxName());
	}

	/** Set Fuel Pump Party.
		@param C_BP_FuelPumpParty_ID Fuel Pump Party
	*/
	public void setC_BP_FuelPumpParty_ID (int C_BP_FuelPumpParty_ID)
	{
		if (C_BP_FuelPumpParty_ID < 1)
			set_Value (COLUMNNAME_C_BP_FuelPumpParty_ID, null);
		else
			set_Value (COLUMNNAME_C_BP_FuelPumpParty_ID, Integer.valueOf(C_BP_FuelPumpParty_ID));
	}

	/** Get Fuel Pump Party.
		@return Fuel Pump Party	  */
	public int getC_BP_FuelPumpParty_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_FuelPumpParty_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartnerCustomer() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartnerCustomer_ID(), get_TrxName());
	}

	/** Set C_BPartnerCustomer_ID.
		@param C_BPartnerCustomer_ID C_BPartnerCustomer_ID
	*/
	public void setC_BPartnerCustomer_ID (int C_BPartnerCustomer_ID)
	{
		if (C_BPartnerCustomer_ID < 1)
			set_Value (COLUMNNAME_C_BPartnerCustomer_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartnerCustomer_ID, Integer.valueOf(C_BPartnerCustomer_ID));
	}

	/** Get C_BPartnerCustomer_ID.
		@return C_BPartnerCustomer_ID	  */
	public int getC_BPartnerCustomer_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartnerCustomer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartnerHelper() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartnerHelper_ID(), get_TrxName());
	}

	/** Set C_BPartnerHelper_ID.
		@param C_BPartnerHelper_ID C_BPartnerHelper_ID
	*/
	public void setC_BPartnerHelper_ID (int C_BPartnerHelper_ID)
	{
		if (C_BPartnerHelper_ID < 1)
			set_Value (COLUMNNAME_C_BPartnerHelper_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartnerHelper_ID, Integer.valueOf(C_BPartnerHelper_ID));
	}

	/** Get C_BPartnerHelper_ID.
		@return C_BPartnerHelper_ID	  */
	public int getC_BPartnerHelper_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartnerHelper_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/** Set Business Partner.
		@param C_BPartner_ID Identifies a Business Partner
	*/
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Customer Name.
		@param CustomerName Customer Name
	*/
	public void setCustomerName (String CustomerName)
	{
		set_Value (COLUMNNAME_CustomerName, CustomerName);
	}

	/** Get Customer Name.
		@return Customer Name	  */
	public String getCustomerName()
	{
		return (String)get_Value(COLUMNNAME_CustomerName);
	}

	/** Set Date.
		@param Date1 Date when business is not conducted
	*/
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1()
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair()
    {
        return new KeyNamePair(get_ID(), String.valueOf(getDate1()));
    }

	/** Set Finish Date.
		@param DateFinish Finish or (planned) completion date
	*/
	public void setDateFinish (Timestamp DateFinish)
	{
		set_Value (COLUMNNAME_DateFinish, DateFinish);
	}

	/** Get Finish Date.
		@return Finish or (planned) completion date
	  */
	public Timestamp getDateFinish()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFinish);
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

	/** Set Distance Covered.
		@param DistanceCovered Distance Covered
	*/
	public void setDistanceCovered (BigDecimal DistanceCovered)
	{
		set_Value (COLUMNNAME_DistanceCovered, DistanceCovered);
	}

	/** Get Distance Covered.
		@return Distance Covered	  */
	public BigDecimal getDistanceCovered()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DistanceCovered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Distance Covered GPRS.
		@param DistanceCoveredGPRS Distance Covered GPRS
	*/
	public void setDistanceCoveredGPRS (BigDecimal DistanceCoveredGPRS)
	{
		set_Value (COLUMNNAME_DistanceCoveredGPRS, DistanceCoveredGPRS);
	}

	/** Get Distance Covered GPRS.
		@return Distance Covered GPRS	  */
	public BigDecimal getDistanceCoveredGPRS()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DistanceCoveredGPRS);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Set Document Status.
		@param DocStatus The current status of the document
	*/
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus()
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Driver Name.
		@param DriverName Driver Name
	*/
	public void setDriverName (String DriverName)
	{
		set_Value (COLUMNNAME_DriverName, DriverName);
	}

	/** Get Driver Name.
		@return Driver Name	  */
	public String getDriverName()
	{
		return (String)get_Value(COLUMNNAME_DriverName);
	}

	/** Set Duration.
		@param Duration Normal Duration in Duration Unit
	*/
	public void setDuration (BigDecimal Duration)
	{
		set_Value (COLUMNNAME_Duration, Duration);
	}

	/** Get Duration.
		@return Normal Duration in Duration Unit
	  */
	public BigDecimal getDuration()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Duration);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set End Location.
		@param EndLocation End Location
	*/
	public void setEndLocation (String EndLocation)
	{
		set_Value (COLUMNNAME_EndLocation, EndLocation);
	}

	/** Get End Location.
		@return End Location	  */
	public String getEndLocation()
	{
		return (String)get_Value(COLUMNNAME_EndLocation);
	}

	/** Set From Location.
		@param From_location_ID From Location
	*/
	public void setFrom_location_ID (int From_location_ID)
	{
		if (From_location_ID < 1)
			set_Value (COLUMNNAME_From_location_ID, null);
		else
			set_Value (COLUMNNAME_From_location_ID, Integer.valueOf(From_location_ID));
	}

	/** Get From Location.
		@return From Location	  */
	public int getFrom_location_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_From_location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Fuel Allocated.
		@param Fuel_Allocated Fuel Allocated
	*/
	public void setFuel_Allocated (BigDecimal Fuel_Allocated)
	{
		set_Value (COLUMNNAME_Fuel_Allocated, Fuel_Allocated);
	}

	/** Get Fuel Allocated.
		@return Fuel Allocated	  */
	public BigDecimal getFuel_Allocated()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Fuel_Allocated);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Fuel Required.
		@param Fuel_Required Fuel Required
	*/
	public void setFuel_Required (BigDecimal Fuel_Required)
	{
		set_Value (COLUMNNAME_Fuel_Required, Fuel_Required);
	}

	/** Get Fuel Required.
		@return Fuel Required	  */
	public BigDecimal getFuel_Required()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Fuel_Required);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Gate Pass No.
		@param GatePassNo Gate Pass No
	*/
	public void setGatePassNo (String GatePassNo)
	{
		set_Value (COLUMNNAME_GatePassNo, GatePassNo);
	}

	/** Get Gate Pass No.
		@return Gate Pass No	  */
	public String getGatePassNo()
	{
		return (String)get_Value(COLUMNNAME_GatePassNo);
	}

	/** Set Helper Name.
		@param HelperName Helper Name
	*/
	public void setHelperName (String HelperName)
	{
		set_Value (COLUMNNAME_HelperName, HelperName);
	}

	/** Get Helper Name.
		@return Helper Name	  */
	public String getHelperName()
	{
		return (String)get_Value(COLUMNNAME_HelperName);
	}

	public org.compiere.model.I_C_BPartner getInspectedBy() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getInspectedBy_ID(), get_TrxName());
	}

	/** Set Vehicle Inspected By.
		@param InspectedBy_ID Vehicle Inspected By
	*/
	public void setInspectedBy_ID (int InspectedBy_ID)
	{
		if (InspectedBy_ID < 1)
			set_Value (COLUMNNAME_InspectedBy_ID, null);
		else
			set_Value (COLUMNNAME_InspectedBy_ID, Integer.valueOf(InspectedBy_ID));
	}

	/** Get Vehicle Inspected By.
		@return Vehicle Inspected By	  */
	public int getInspectedBy_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_InspectedBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set MinEntry.
		@param MinEntry MinEntry
	*/
	public void setMinEntry (Timestamp MinEntry)
	{
		set_Value (COLUMNNAME_MinEntry, MinEntry);
	}

	/** Get MinEntry.
		@return MinEntry	  */
	public Timestamp getMinEntry()
	{
		return (Timestamp)get_Value(COLUMNNAME_MinEntry);
	}

	/** Set MobilOK.
		@param MobilOK MobilOK
	*/
	public void setMobilOK (boolean MobilOK)
	{
		set_Value (COLUMNNAME_MobilOK, Boolean.valueOf(MobilOK));
	}

	/** Get MobilOK.
		@return MobilOK	  */
	public boolean isMobilOK()
	{
		Object oo = get_Value(COLUMNNAME_MobilOK);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Quantity.
		@param Qty Quantity
	*/
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Start Location.
		@param StartLocation Start Location
	*/
	public void setStartLocation (String StartLocation)
	{
		set_Value (COLUMNNAME_StartLocation, StartLocation);
	}

	/** Get Start Location.
		@return Start Location	  */
	public String getStartLocation()
	{
		return (String)get_Value(COLUMNNAME_StartLocation);
	}

	/** Set StdDistance.
		@param StdDistance StdDistance
	*/
	public void setStdDistance (BigDecimal StdDistance)
	{
		set_Value (COLUMNNAME_StdDistance, StdDistance);
	}

	/** Get StdDistance.
		@return StdDistance	  */
	public BigDecimal getStdDistance()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_StdDistance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/*
	public I_T_LetterOfCredit getT_LetterOfCredit() throws RuntimeException
	{
		return (I_T_LetterOfCredit)MTable.get(getCtx(), I_T_LetterOfCredit.Table_ID)
			.getPO(getT_LetterOfCredit_ID(), get_TrxName());
	}
	*/

	/** Set Letter of Credit.
		@param T_LetterOfCredit_ID Letter of Credit
	*/
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID)
	{
		if (T_LetterOfCredit_ID < 1)
			set_Value (COLUMNNAME_T_LetterOfCredit_ID, null);
		else
			set_Value (COLUMNNAME_T_LetterOfCredit_ID, Integer.valueOf(T_LetterOfCredit_ID));
	}

	/** Get Letter of Credit.
		@return Letter of Credit	  */
	public int getT_LetterOfCredit_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LetterOfCredit_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set To Location.
		@param To_Location_ID To Location
	*/
	public void setTo_Location_ID (int To_Location_ID)
	{
		if (To_Location_ID < 1)
			set_Value (COLUMNNAME_To_Location_ID, null);
		else
			set_Value (COLUMNNAME_To_Location_ID, Integer.valueOf(To_Location_ID));
	}

	/** Get To Location.
		@return To Location	  */
	public int getTo_Location_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_To_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/*
	public I_Vehicle_Info getVehicle_Info() throws RuntimeException
	{
		return (I_Vehicle_Info)MTable.get(getCtx(), I_Vehicle_Info.Table_ID)
			.getPO(getVehicle_Info_ID(), get_TrxName());
	}
	*/

	/** Set Vehicle_Info_ID.
		@param Vehicle_Info_ID Vehicle_Info_ID
	*/
	public void setVehicle_Info_ID (int Vehicle_Info_ID)
	{
		if (Vehicle_Info_ID < 1)
			set_ValueNoCheck (COLUMNNAME_Vehicle_Info_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_Vehicle_Info_ID, Integer.valueOf(Vehicle_Info_ID));
	}

	/** Get Vehicle_Info_ID.
		@return Vehicle_Info_ID	  */
	public int getVehicle_Info_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Info_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vehicle Trip.
		@param Vehicle_Trip_ID Vehicle Trip
	*/
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID)
	{
		if (Vehicle_Trip_ID < 1)
			set_ValueNoCheck (COLUMNNAME_Vehicle_Trip_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_Vehicle_Trip_ID, Integer.valueOf(Vehicle_Trip_ID));
	}

	/** Get Vehicle Trip.
		@return Vehicle Trip	  */
	public int getVehicle_Trip_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Trip_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vehicle_Trip_UU.
		@param Vehicle_Trip_UU Vehicle_Trip_UU
	*/
	public void setVehicle_Trip_UU (String Vehicle_Trip_UU)
	{
		set_Value (COLUMNNAME_Vehicle_Trip_UU, Vehicle_Trip_UU);
	}

	/** Get Vehicle_Trip_UU.
		@return Vehicle_Trip_UU	  */
	public String getVehicle_Trip_UU()
	{
		return (String)get_Value(COLUMNNAME_Vehicle_Trip_UU);
	}

	/** Set Void It.
		@param VoidIt Void It
	*/
	public void setVoidIt (String VoidIt)
	{
		set_Value (COLUMNNAME_VoidIt, VoidIt);
	}

	/** Get Void It.
		@return Void It	  */
	public String getVoidIt()
	{
		return (String)get_Value(COLUMNNAME_VoidIt);
	}

	/** Set Damage Qty.
		@param dmgqty Damage Qty
	*/
	public void setdmgqty (BigDecimal dmgqty)
	{
		set_Value (COLUMNNAME_dmgqty, dmgqty);
	}

	/** Get Damage Qty.
		@return Damage Qty	  */
	public BigDecimal getdmgqty()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_dmgqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Damage Value.
		@param dmgvalue Damage Value
	*/
	public void setdmgvalue (String dmgvalue)
	{
		set_Value (COLUMNNAME_dmgvalue, dmgvalue);
	}

	/** Get Damage Value.
		@return Damage Value	  */
	public String getdmgvalue()
	{
		return (String)get_Value(COLUMNNAME_dmgvalue);
	}

	/** Set edesc.
		@param edesc edesc
	*/
	public void setedesc (String edesc)
	{
		set_Value (COLUMNNAME_edesc, edesc);
	}

	/** Get edesc.
		@return edesc	  */
	public String getedesc()
	{
		return (String)get_Value(COLUMNNAME_edesc);
	}

	/** Set efintnk.
		@param efintnk efintnk
	*/
	public void setefintnk (BigDecimal efintnk)
	{
		set_Value (COLUMNNAME_efintnk, efintnk);
	}

	/** Get efintnk.
		@return efintnk	  */
	public BigDecimal getefintnk()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_efintnk);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set eodmtr.
		@param eodmtr eodmtr
	*/
	public void seteodmtr (BigDecimal eodmtr)
	{
		set_Value (COLUMNNAME_eodmtr, eodmtr);
	}

	/** Get eodmtr.
		@return eodmtr	  */
	public BigDecimal geteodmtr()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_eodmtr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set fprchsd.
		@param fprchsd fprchsd
	*/
	public void setfprchsd (BigDecimal fprchsd)
	{
		set_Value (COLUMNNAME_fprchsd, fprchsd);
	}

	/** Get fprchsd.
		@return fprchsd	  */
	public BigDecimal getfprchsd()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fprchsd);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Cash Party.
		@param isCashParty Cash Party
	*/
	public void setisCashParty (boolean isCashParty)
	{
		set_Value (COLUMNNAME_isCashParty, Boolean.valueOf(isCashParty));
	}

	/** Get Cash Party.
		@return Cash Party	  */
	public boolean isCashParty()
	{
		Object oo = get_Value(COLUMNNAME_isCashParty);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Third Party.
		@param isThirdParty Third Party
	*/
	public void setisThirdParty (boolean isThirdParty)
	{
		set_Value (COLUMNNAME_isThirdParty, Boolean.valueOf(isThirdParty));
	}

	/** Get Third Party.
		@return Third Party	  */
	public boolean isThirdParty()
	{
		Object oo = get_Value(COLUMNNAME_isThirdParty);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set process.
		@param process process
	*/
	public void setprocess (boolean process)
	{
		set_Value (COLUMNNAME_process, Boolean.valueOf(process));
	}

	/** Get process.
		@return process	  */
	public boolean isprocess()
	{
		Object oo = get_Value(COLUMNNAME_process);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set sdesc.
		@param sdesc sdesc
	*/
	public void setsdesc (String sdesc)
	{
		set_Value (COLUMNNAME_sdesc, sdesc);
	}

	/** Get sdesc.
		@return sdesc	  */
	public String getsdesc()
	{
		return (String)get_Value(COLUMNNAME_sdesc);
	}

	/** Set sfintnk.
		@param sfintnk sfintnk
	*/
	public void setsfintnk (BigDecimal sfintnk)
	{
		set_Value (COLUMNNAME_sfintnk, sfintnk);
	}

	/** Get sfintnk.
		@return sfintnk	  */
	public BigDecimal getsfintnk()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sfintnk);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set sodmtr.
		@param sodmtr sodmtr
	*/
	public void setsodmtr (BigDecimal sodmtr)
	{
		set_Value (COLUMNNAME_sodmtr, sodmtr);
	}

	/** Get sodmtr.
		@return sodmtr	  */
	public BigDecimal getsodmtr()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sodmtr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set tmpok.
		@param tmpok tmpok
	*/
	public void settmpok (boolean tmpok)
	{
		set_Value (COLUMNNAME_tmpok, Boolean.valueOf(tmpok));
	}

	/** Get tmpok.
		@return tmpok	  */
	public boolean istmpok()
	{
		Object oo = get_Value(COLUMNNAME_tmpok);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set trip.
		@param trip trip
	*/
	public void settrip (BigDecimal trip)
	{
		set_Value (COLUMNNAME_trip, trip);
	}

	/** Get trip.
		@return trip	  */
	public BigDecimal gettrip()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_trip);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Major Damage = Major Damage */
	public static final String VEHINSP_MajorDamage = "Major Damage";
	/** Minor Damage = Minor Damage */
	public static final String VEHINSP_MinorDamage = "Minor Damage";
	/** Ok = Ok */
	public static final String VEHINSP_Ok = "Ok";
	/** Set vehinsp.
		@param vehinsp vehinsp
	*/
	public void setvehinsp (String vehinsp)
	{

		set_Value (COLUMNNAME_vehinsp, vehinsp);
	}

	/** Get vehinsp.
		@return vehinsp	  */
	public String getvehinsp()
	{
		return (String)get_Value(COLUMNNAME_vehinsp);
	}
}