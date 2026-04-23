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

/** Generated Model for T_ProformaInvoice
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="T_ProformaInvoice")
public class X_T_ProformaInvoice extends PO implements I_T_ProformaInvoice, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220623L;

    /** Standard Constructor */
    public X_T_ProformaInvoice (Properties ctx, int T_ProformaInvoice_ID, String trxName)
    {
      super (ctx, T_ProformaInvoice_ID, trxName);
      /** if (T_ProformaInvoice_ID == 0)
        {
			setC_BPartner_ID (0);
			setPI_Date (new Timestamp( System.currentTimeMillis() ));
// @#Date@
			setPI_No (null);
			setT_ProformaInvoice_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_ProformaInvoice (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_ProformaInvoice[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Account No.
		@param AccountNo Account Number
	*/
	public void setAccountNo (String AccountNo)
	{
		set_Value (COLUMNNAME_AccountNo, AccountNo);
	}

	/** Get Account No.
		@return Account Number
	  */
	public String getAccountNo()
	{
		return (String)get_Value(COLUMNNAME_AccountNo);
	}

	/** Set BankDetails.
		@param BankDetails BankDetails
	*/
	public void setBankDetails (String BankDetails)
	{
		set_Value (COLUMNNAME_BankDetails, BankDetails);
	}

	/** Get BankDetails.
		@return BankDetails	  */
	public String getBankDetails()
	{
		return (String)get_Value(COLUMNNAME_BankDetails);
	}

	/** Set Beneficiary Name.
		@param BeneficiaryName Beneficiary Name
	*/
	public void setBeneficiaryName (String BeneficiaryName)
	{
		set_Value (COLUMNNAME_BeneficiaryName, BeneficiaryName);
	}

	/** Get Beneficiary Name.
		@return Beneficiary Name	  */
	public String getBeneficiaryName()
	{
		return (String)get_Value(COLUMNNAME_BeneficiaryName);
	}

	/** Set bin.
		@param bin bin
	*/
	public void setbin (String bin)
	{
		set_Value (COLUMNNAME_bin, bin);
	}

	/** Get bin.
		@return bin	  */
	public String getbin()
	{
		return (String)get_Value(COLUMNNAME_bin);
	}

	/** Set c_advbank_id.
		@param c_advbank_id c_advbank_id
	*/
	public void setc_advbank_id (String c_advbank_id)
	{
		set_Value (COLUMNNAME_c_advbank_id, c_advbank_id);
	}

	/** Get c_advbank_id.
		@return c_advbank_id	  */
	public String getc_advbank_id()
	{
		return (String)get_Value(COLUMNNAME_c_advbank_id);
	}

	public org.compiere.model.I_C_BankAccount getC_BankAccount() throws RuntimeException
	{
		return (org.compiere.model.I_C_BankAccount)MTable.get(getCtx(), org.compiere.model.I_C_BankAccount.Table_ID)
			.getPO(getC_BankAccount_ID(), get_TrxName());
	}

	/** Set Bank Account.
		@param C_BankAccount_ID Account at the Bank
	*/
	public void setC_BankAccount_ID (int C_BankAccount_ID)
	{
		if (C_BankAccount_ID < 1)
			set_Value (COLUMNNAME_C_BankAccount_ID, null);
		else
			set_Value (COLUMNNAME_C_BankAccount_ID, Integer.valueOf(C_BankAccount_ID));
	}

	/** Get Bank Account.
		@return Account at the Bank
	  */
	public int getC_BankAccount_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BankAccount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Bank getC_Bank() throws RuntimeException
	{
		return (org.compiere.model.I_C_Bank)MTable.get(getCtx(), org.compiere.model.I_C_Bank.Table_ID)
			.getPO(getC_Bank_ID(), get_TrxName());
	}

	/** Set Bank.
		@param C_Bank_ID Bank
	*/
	public void setC_Bank_ID (int C_Bank_ID)
	{
		if (C_Bank_ID < 1)
			set_Value (COLUMNNAME_C_Bank_ID, null);
		else
			set_Value (COLUMNNAME_C_Bank_ID, Integer.valueOf(C_Bank_ID));
	}

	/** Get Bank.
		@return Bank
	  */
	public int getC_Bank_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Bank_ID);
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

	public org.compiere.model.I_C_BPartner_Location getC_BPartner_Location() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner_Location)MTable.get(getCtx(), org.compiere.model.I_C_BPartner_Location.Table_ID)
			.getPO(getC_BPartner_Location_ID(), get_TrxName());
	}

	/** Set Partner Location.
		@param C_BPartner_Location_ID Identifies the (ship to) address for this Business Partner
	*/
	public void setC_BPartner_Location_ID (int C_BPartner_Location_ID)
	{
		if (C_BPartner_Location_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_Location_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_Location_ID, Integer.valueOf(C_BPartner_Location_ID));
	}

	/** Get Partner Location.
		@return Identifies the (ship to) address for this Business Partner
	  */
	public int getC_BPartner_Location_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException
	{
		return (org.compiere.model.I_C_Currency)MTable.get(getCtx(), org.compiere.model.I_C_Currency.Table_ID)
			.getPO(getC_Currency_ID(), get_TrxName());
	}

	/** Set Currency.
		@param C_Currency_ID The Currency for this record
	*/
	public void setC_Currency_ID (int C_Currency_ID)
	{
		if (C_Currency_ID < 1)
			set_Value (COLUMNNAME_C_Currency_ID, null);
		else
			set_Value (COLUMNNAME_C_Currency_ID, Integer.valueOf(C_Currency_ID));
	}

	/** Get Currency.
		@return The Currency for this record
	  */
	public int getC_Currency_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Currency_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
	{
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_ID)
			.getPO(getC_DocType_ID(), get_TrxName());
	}

	/** Set Document Type.
		@param C_DocType_ID Document type or rules
	*/
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0)
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/*
	public I_C_Location getC_Location() throws RuntimeException
	{
		return (I_C_Location)MTable.get(getCtx(), I_C_Location.Table_ID)
			.getPO(getC_Location_ID(), get_TrxName());
	}
	*/

	/** Set Address.
		@param C_Location_ID Location or Address
	*/
	public void setC_Location_ID (int C_Location_ID)
	{
		if (C_Location_ID < 1)
			set_Value (COLUMNNAME_C_Location_ID, null);
		else
			set_Value (COLUMNNAME_C_Location_ID, Integer.valueOf(C_Location_ID));
	}

	/** Get Address.
		@return Location or Address
	  */
	public int getC_Location_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ConfirmingBank.
		@param ConfirmingBank ConfirmingBank
	*/
	public void setConfirmingBank (String ConfirmingBank)
	{
		set_Value (COLUMNNAME_ConfirmingBank, ConfirmingBank);
	}

	/** Get ConfirmingBank.
		@return ConfirmingBank	  */
	public String getConfirmingBank()
	{
		return (String)get_Value(COLUMNNAME_ConfirmingBank);
	}

	/** Set Conversion Rate.
		@param ConversionRate Conversion Rate
	*/
	public void setConversionRate (BigDecimal ConversionRate)
	{
		set_Value (COLUMNNAME_ConversionRate, ConversionRate);
	}

	/** Get Conversion Rate.
		@return Conversion Rate	  */
	public BigDecimal getConversionRate()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ConversionRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException
	{
		return (org.compiere.model.I_C_Order)MTable.get(getCtx(), org.compiere.model.I_C_Order.Table_ID)
			.getPO(getC_Order_ID(), get_TrxName());
	}

	/** Set Order.
		@param C_Order_ID Order
	*/
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1)
			set_Value (COLUMNNAME_C_Order_ID, null);
		else
			set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Country of origin .
		@param Country_Of_Origin_ID Country of origin 
	*/
	public void setCountry_Of_Origin_ID (int Country_Of_Origin_ID)
	{
		if (Country_Of_Origin_ID < 1)
			set_Value (COLUMNNAME_Country_Of_Origin_ID, null);
		else
			set_Value (COLUMNNAME_Country_Of_Origin_ID, Integer.valueOf(Country_Of_Origin_ID));
	}

	/** Get Country of origin .
		@return Country of origin 	  */
	public int getCountry_Of_Origin_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Country_Of_Origin_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_PaymentTerm getC_PaymentTerm() throws RuntimeException
	{
		return (org.compiere.model.I_C_PaymentTerm)MTable.get(getCtx(), org.compiere.model.I_C_PaymentTerm.Table_ID)
			.getPO(getC_PaymentTerm_ID(), get_TrxName());
	}

	/** Set Payment Term.
		@param C_PaymentTerm_ID The terms of Payment (timing, discount)
	*/
	public void setC_PaymentTerm_ID (int C_PaymentTerm_ID)
	{
		if (C_PaymentTerm_ID < 1)
			set_Value (COLUMNNAME_C_PaymentTerm_ID, null);
		else
			set_Value (COLUMNNAME_C_PaymentTerm_ID, Integer.valueOf(C_PaymentTerm_ID));
	}

	/** Get Payment Term.
		@return The terms of Payment (timing, discount)
	  */
	public int getC_PaymentTerm_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_PaymentTerm_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Create PO.
		@param CreatePO Create Purchase Order
	*/
	public void setCreatePO (String CreatePO)
	{
		set_Value (COLUMNNAME_CreatePO, CreatePO);
	}

	/** Get Create PO.
		@return Create Purchase Order
	  */
	public String getCreatePO()
	{
		return (String)get_Value(COLUMNNAME_CreatePO);
	}

	public org.compiere.model.I_C_RfQ getC_RfQ() throws RuntimeException
	{
		return (org.compiere.model.I_C_RfQ)MTable.get(getCtx(), org.compiere.model.I_C_RfQ.Table_ID)
			.getPO(getC_RfQ_ID(), get_TrxName());
	}

	/** Set RfQ.
		@param C_RfQ_ID Request for Quotation
	*/
	public void setC_RfQ_ID (int C_RfQ_ID)
	{
		if (C_RfQ_ID < 1)
			set_Value (COLUMNNAME_C_RfQ_ID, null);
		else
			set_Value (COLUMNNAME_C_RfQ_ID, Integer.valueOf(C_RfQ_ID));
	}

	/** Get RfQ.
		@return Request for Quotation
	  */
	public int getC_RfQ_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_RfQ_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Date Ordered.
		@param DateOrdered Date of Order
	*/
	public void setDateOrdered (Timestamp DateOrdered)
	{
		set_Value (COLUMNNAME_DateOrdered, DateOrdered);
	}

	/** Get Date Ordered.
		@return Date of Order
	  */
	public Timestamp getDateOrdered()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateOrdered);
	}

	/** CFR - Cost and Freight = CFR */
	public static final String DELIVERYTERMS_CFR_CostAndFreight = "CFR";
	/** CIF - Cost, Insurance, Freight = CIF */
	public static final String DELIVERYTERMS_CIF_CostInsuranceFreight = "CIF";
	/** CIP - Carriage and Insurance Paid = CIP */
	public static final String DELIVERYTERMS_CIP_CarriageAndInsurancePaid = "CIP";
	/** CPT - Carriage Paid To = CPT */
	public static final String DELIVERYTERMS_CPT_CarriagePaidTo = "CPT";
	/** DAF - Delivered At Frontier = DAF */
	public static final String DELIVERYTERMS_DAF_DeliveredAtFrontier = "DAF";
	/** DAP - Delivered At Place = DAP */
	public static final String DELIVERYTERMS_DAP_DeliveredAtPlace = "DAP";
	/** DAT &#8211; Delivered at Terminal = DAT */
	public static final String DELIVERYTERMS_DATDeliveredAtTerminal = "DAT";
	/** DDP - Delivered Duty Paid = DDP */
	public static final String DELIVERYTERMS_DDP_DeliveredDutyPaid = "DDP";
	/** DDU - Delivered Duty Unpaid = DDU */
	public static final String DELIVERYTERMS_DDU_DeliveredDutyUnpaid = "DDU";
	/** DEQ - Delivered Ex Quay = DEQ */
	public static final String DELIVERYTERMS_DEQ_DeliveredExQuay = "DEQ";
	/** DES - Delivered Ex Ship = DES */
	public static final String DELIVERYTERMS_DES_DeliveredExShip = "DES";
	/** EXW - ExWorks = EXW */
	public static final String DELIVERYTERMS_EXW_ExWorks = "EXW";
	/** FAS - Free Alongside Ship = FAS */
	public static final String DELIVERYTERMS_FAS_FreeAlongsideShip = "FAS";
	/** FCA - Free Carrier = FCA */
	public static final String DELIVERYTERMS_FCA_FreeCarrier = "FCA";
	/** FOB - Free On Board = FOB */
	public static final String DELIVERYTERMS_FOB_FreeOnBoard = "FOB";
	/** Set deliveryterms.
		@param deliveryterms deliveryterms
	*/
	public void setdeliveryterms (String deliveryterms)
	{

		set_Value (COLUMNNAME_deliveryterms, deliveryterms);
	}

	/** Get deliveryterms.
		@return deliveryterms	  */
	public String getdeliveryterms()
	{
		return (String)get_Value(COLUMNNAME_deliveryterms);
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

	/** DocAction AD_Reference_ID=135 */
	public static final int DOCACTION_AD_Reference_ID=135;
	/** &lt;None&gt; = -- */
	public static final String DOCACTION_None = "--";
	/** Approve = AP */
	public static final String DOCACTION_Approve = "AP";
	/** Close = CL */
	public static final String DOCACTION_Close = "CL";
	/** Complete = CO */
	public static final String DOCACTION_Complete = "CO";
	/** Invalidate = IN */
	public static final String DOCACTION_Invalidate = "IN";
	/** Post = PO */
	public static final String DOCACTION_Post = "PO";
	/** Prepare = PR */
	public static final String DOCACTION_Prepare = "PR";
	/** Reverse - Accrual = RA */
	public static final String DOCACTION_Reverse_Accrual = "RA";
	/** Reverse - Correct = RC */
	public static final String DOCACTION_Reverse_Correct = "RC";
	/** Re-activate = RE */
	public static final String DOCACTION_Re_Activate = "RE";
	/** Reject = RJ */
	public static final String DOCACTION_Reject = "RJ";
	/** Void = VO */
	public static final String DOCACTION_Void = "VO";
	/** Wait Complete = WC */
	public static final String DOCACTION_WaitComplete = "WC";
	/** Unlock = XL */
	public static final String DOCACTION_Unlock = "XL";
	/** Set Document Action.
		@param DocAction The targeted status of the document
	*/
	public void setDocAction (String DocAction)
	{

		set_Value (COLUMNNAME_DocAction, DocAction);
	}

	/** Get Document Action.
		@return The targeted status of the document
	  */
	public String getDocAction()
	{
		return (String)get_Value(COLUMNNAME_DocAction);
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

	/** Set Document No.
		@param DocumentNo Document sequence number of the document
	*/
	public void setDocumentNo (String DocumentNo)
	{
		set_Value (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo()
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set exporterbank.
		@param exporterbank exporterbank
	*/
	public void setexporterbank (String exporterbank)
	{
		set_Value (COLUMNNAME_exporterbank, exporterbank);
	}

	/** Get exporterbank.
		@return exporterbank	  */
	public String getexporterbank()
	{
		return (String)get_Value(COLUMNNAME_exporterbank);
	}

	/** Set irc.
		@param irc irc
	*/
	public void setirc (String irc)
	{
		set_Value (COLUMNNAME_irc, irc);
	}

	/** Get irc.
		@return irc	  */
	public String getirc()
	{
		return (String)get_Value(COLUMNNAME_irc);
	}

	/** Set Approved.
		@param IsApproved Indicates if this document requires approval
	*/
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved()
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Latest Shipment Date.
		@param LatestShipmentDate Latest Shipment Date
	*/
	public void setLatestShipmentDate (Timestamp LatestShipmentDate)
	{
		set_Value (COLUMNNAME_LatestShipmentDate, LatestShipmentDate);
	}

	/** Get Latest Shipment Date.
		@return Latest Shipment Date	  */
	public Timestamp getLatestShipmentDate()
	{
		return (Timestamp)get_Value(COLUMNNAME_LatestShipmentDate);
	}

	/** Set lcapplicationrules.
		@param lcapplicationrules lcapplicationrules
	*/
	public void setlcapplicationrules (String lcapplicationrules)
	{
		set_Value (COLUMNNAME_lcapplicationrules, lcapplicationrules);
	}

	/** Get lcapplicationrules.
		@return lcapplicationrules	  */
	public String getlcapplicationrules()
	{
		return (String)get_Value(COLUMNNAME_lcapplicationrules);
	}

	/** Set lcstatus.
		@param lcstatus lcstatus
	*/
	public void setlcstatus (String lcstatus)
	{
		set_Value (COLUMNNAME_lcstatus, lcstatus);
	}

	/** Get lcstatus.
		@return lcstatus	  */
	public String getlcstatus()
	{
		return (String)get_Value(COLUMNNAME_lcstatus);
	}

	public org.compiere.model.I_M_PriceList getM_PriceList() throws RuntimeException
	{
		return (org.compiere.model.I_M_PriceList)MTable.get(getCtx(), org.compiere.model.I_M_PriceList.Table_ID)
			.getPO(getM_PriceList_ID(), get_TrxName());
	}

	/** Set Price List.
		@param M_PriceList_ID Unique identifier of a Price List
	*/
	public void setM_PriceList_ID (int M_PriceList_ID)
	{
		if (M_PriceList_ID < 1)
			set_Value (COLUMNNAME_M_PriceList_ID, null);
		else
			set_Value (COLUMNNAME_M_PriceList_ID, Integer.valueOf(M_PriceList_ID));
	}

	/** Get Price List.
		@return Unique identifier of a Price List
	  */
	public int getM_PriceList_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_PriceList_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Note.
		@param Note Optional additional user defined information
	*/
	public void setNote (String Note)
	{
		set_Value (COLUMNNAME_Note, Note);
	}

	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getNote()
	{
		return (String)get_Value(COLUMNNAME_Note);
	}

	/** Set OrderNo.
		@param OrderNo OrderNo
	*/
	public void setOrderNo (String OrderNo)
	{
		set_Value (COLUMNNAME_OrderNo, OrderNo);
	}

	/** Get OrderNo.
		@return OrderNo	  */
	public String getOrderNo()
	{
		return (String)get_Value(COLUMNNAME_OrderNo);
	}

	/** Prohibited = 1 */
	public static final String PARTIALSHIPMENT_Prohibited = "1";
	/** Allowed = 2 */
	public static final String PARTIALSHIPMENT_Allowed = "2";
	/** Set partialshipment.
		@param partialshipment partialshipment
	*/
	public void setpartialshipment (String partialshipment)
	{

		set_Value (COLUMNNAME_partialshipment, partialshipment);
	}

	/** Get partialshipment.
		@return partialshipment	  */
	public String getpartialshipment()
	{
		return (String)get_Value(COLUMNNAME_partialshipment);
	}

	/** Set Proforma Invoice Date.
		@param PI_Date Proforma Invoice Date
	*/
	public void setPI_Date (Timestamp PI_Date)
	{
		set_Value (COLUMNNAME_PI_Date, PI_Date);
	}

	/** Get Proforma Invoice Date.
		@return Proforma Invoice Date	  */
	public Timestamp getPI_Date()
	{
		return (Timestamp)get_Value(COLUMNNAME_PI_Date);
	}

	/** Set Proforma Invoice Number.
		@param PI_No Proforma Invoice Number
	*/
	public void setPI_No (String PI_No)
	{
		set_Value (COLUMNNAME_PI_No, PI_No);
	}

	/** Get Proforma Invoice Number.
		@return Proforma Invoice Number	  */
	public String getPI_No()
	{
		return (String)get_Value(COLUMNNAME_PI_No);
	}

	/** Set PI Validity.
		@param PIValidity PI Validity
	*/
	public void setPIValidity (Timestamp PIValidity)
	{
		set_Value (COLUMNNAME_PIValidity, PIValidity);
	}

	/** Get PI Validity.
		@return PI Validity	  */
	public Timestamp getPIValidity()
	{
		return (Timestamp)get_Value(COLUMNNAME_PIValidity);
	}

	/** Set Processed.
		@param Processed The document has been processed
	*/
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed()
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
		@param Processing Process Now
	*/
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing()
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

	/** Set Reference No.
		@param ReferenceNo Your customer or vendor number at the Business Partner&#039;s site
	*/
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	/** Get Reference No.
		@return Your customer or vendor number at the Business Partner&#039;s site
	  */
	public String getReferenceNo()
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}

	/** Set shipcondition.
		@param shipcondition shipcondition
	*/
	public void setshipcondition (String shipcondition)
	{
		set_Value (COLUMNNAME_shipcondition, shipcondition);
	}

	/** Get shipcondition.
		@return shipcondition	  */
	public String getshipcondition()
	{
		return (String)get_Value(COLUMNNAME_shipcondition);
	}

	/** Set shipmentfrom.
		@param shipmentfrom shipmentfrom
	*/
	public void setshipmentfrom (String shipmentfrom)
	{
		set_Value (COLUMNNAME_shipmentfrom, shipmentfrom);
	}

	/** Get shipmentfrom.
		@return shipmentfrom	  */
	public String getshipmentfrom()
	{
		return (String)get_Value(COLUMNNAME_shipmentfrom);
	}

	/** Set shipmentto.
		@param shipmentto shipmentto
	*/
	public void setshipmentto (String shipmentto)
	{
		set_Value (COLUMNNAME_shipmentto, shipmentto);
	}

	/** Get shipmentto.
		@return shipmentto	  */
	public String getshipmentto()
	{
		return (String)get_Value(COLUMNNAME_shipmentto);
	}

	/** Set Supplier Ref..
		@param SupplierRef Supplier Ref.
	*/
	public void setSupplierRef (String SupplierRef)
	{
		set_Value (COLUMNNAME_SupplierRef, SupplierRef);
	}

	/** Get Supplier Ref..
		@return Supplier Ref.	  */
	public String getSupplierRef()
	{
		return (String)get_Value(COLUMNNAME_SupplierRef);
	}

	/** Set Swift code.
		@param SwiftCode Swift Code or BIC
	*/
	public void setSwiftCode (String SwiftCode)
	{
		set_Value (COLUMNNAME_SwiftCode, SwiftCode);
	}

	/** Get Swift code.
		@return Swift Code or BIC
	  */
	public String getSwiftCode()
	{
		return (String)get_Value(COLUMNNAME_SwiftCode);
	}

	/** Prohibited = 1 */
	public static final String THIRDPRATYSHIPMENT_Prohibited = "1";
	/** Allowed = 2 */
	public static final String THIRDPRATYSHIPMENT_Allowed = "2";
	/** Set thirdpratyshipment.
		@param thirdpratyshipment thirdpratyshipment
	*/
	public void setthirdpratyshipment (String thirdpratyshipment)
	{

		set_Value (COLUMNNAME_thirdpratyshipment, thirdpratyshipment);
	}

	/** Get thirdpratyshipment.
		@return thirdpratyshipment	  */
	public String getthirdpratyshipment()
	{
		return (String)get_Value(COLUMNNAME_thirdpratyshipment);
	}

	/** Set tin.
		@param tin tin
	*/
	public void settin (String tin)
	{
		set_Value (COLUMNNAME_tin, tin);
	}

	/** Get tin.
		@return tin	  */
	public String gettin()
	{
		return (String)get_Value(COLUMNNAME_tin);
	}

	/** Set Proforma Invoice.
		@param T_ProformaInvoice_ID Proforma Invoice
	*/
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_ProformaInvoice_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/** Get Proforma Invoice.
		@return Proforma Invoice	  */
	public int getT_ProformaInvoice_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Prohibited = 1 */
	public static final String TRANSFERABLE_Prohibited = "1";
	/** Allowed = 2 */
	public static final String TRANSFERABLE_Allowed = "2";
	/** Set transferable.
		@param transferable transferable
	*/
	public void settransferable (String transferable)
	{

		set_Value (COLUMNNAME_transferable, transferable);
	}

	/** Get transferable.
		@return transferable	  */
	public String gettransferable()
	{
		return (String)get_Value(COLUMNNAME_transferable);
	}

	/** Prohibited = 1 */
	public static final String TRANSSHIPMENT_Prohibited = "1";
	/** Allowed = 2 */
	public static final String TRANSSHIPMENT_Allowed = "2";
	/** Set transshipment.
		@param transshipment transshipment
	*/
	public void settransshipment (String transshipment)
	{

		set_Value (COLUMNNAME_transshipment, transshipment);
	}

	/** Get transshipment.
		@return transshipment	  */
	public String gettransshipment()
	{
		return (String)get_Value(COLUMNNAME_transshipment);
	}

	public org.compiere.model.I_C_ElementValue getUser1() throws RuntimeException
	{
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_ID)
			.getPO(getUser1_ID(), get_TrxName());
	}

	/** Set User Element List 1.
		@param User1_ID User defined list element #1
	*/
	public void setUser1_ID (int User1_ID)
	{
		if (User1_ID < 1)
			set_Value (COLUMNNAME_User1_ID, null);
		else
			set_Value (COLUMNNAME_User1_ID, Integer.valueOf(User1_ID));
	}

	/** Get User Element List 1.
		@return User defined list element #1
	  */
	public int getUser1_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_User1_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException
	{
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_ID)
			.getPO(getUser2_ID(), get_TrxName());
	}

	/** Set User Element List 2.
		@param User2_ID User defined list element #2
	*/
	public void setUser2_ID (int User2_ID)
	{
		if (User2_ID < 1)
			set_Value (COLUMNNAME_User2_ID, null);
		else
			set_Value (COLUMNNAME_User2_ID, Integer.valueOf(User2_ID));
	}

	/** Get User Element List 2.
		@return User defined list element #2
	  */
	public int getUser2_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_User2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}