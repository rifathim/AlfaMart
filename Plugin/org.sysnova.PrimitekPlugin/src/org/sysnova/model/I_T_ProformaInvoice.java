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

/** Generated Interface for T_ProformaInvoice
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_T_ProformaInvoice 
{

    /** TableName=T_ProformaInvoice */
    public static final String Table_Name = "T_ProformaInvoice";

    /** AD_Table_ID=1000017 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AccountNo */
    public static final String COLUMNNAME_AccountNo = "AccountNo";

	/** Set Account No.
	  * Account Number
	  */
	public void setAccountNo (String AccountNo);

	/** Get Account No.
	  * Account Number
	  */
	public String getAccountNo();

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

    /** Column name BankDetails */
    public static final String COLUMNNAME_BankDetails = "BankDetails";

	/** Set BankDetails	  */
	public void setBankDetails (String BankDetails);

	/** Get BankDetails	  */
	public String getBankDetails();

    /** Column name BeneficiaryName */
    public static final String COLUMNNAME_BeneficiaryName = "BeneficiaryName";

	/** Set Beneficiary Name	  */
	public void setBeneficiaryName (String BeneficiaryName);

	/** Get Beneficiary Name	  */
	public String getBeneficiaryName();

    /** Column name bin */
    public static final String COLUMNNAME_bin = "bin";

	/** Set bin	  */
	public void setbin (String bin);

	/** Get bin	  */
	public String getbin();

    /** Column name c_advbank_id */
    public static final String COLUMNNAME_c_advbank_id = "c_advbank_id";

	/** Set c_advbank_id	  */
	public void setc_advbank_id (String c_advbank_id);

	/** Get c_advbank_id	  */
	public String getc_advbank_id();

    /** Column name C_BankAccount_ID */
    public static final String COLUMNNAME_C_BankAccount_ID = "C_BankAccount_ID";

	/** Set Bank Account.
	  * Account at the Bank
	  */
	public void setC_BankAccount_ID (int C_BankAccount_ID);

	/** Get Bank Account.
	  * Account at the Bank
	  */
	public int getC_BankAccount_ID();

	public org.compiere.model.I_C_BankAccount getC_BankAccount() throws RuntimeException;

    /** Column name C_Bank_ID */
    public static final String COLUMNNAME_C_Bank_ID = "C_Bank_ID";

	/** Set Bank.
	  * Bank
	  */
	public void setC_Bank_ID (int C_Bank_ID);

	/** Get Bank.
	  * Bank
	  */
	public int getC_Bank_ID();

	public org.compiere.model.I_C_Bank getC_Bank() throws RuntimeException;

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

    /** Column name C_BPartner_Location_ID */
    public static final String COLUMNNAME_C_BPartner_Location_ID = "C_BPartner_Location_ID";

	/** Set Partner Location.
	  * Identifies the (ship to) address for this Business Partner
	  */
	public void setC_BPartner_Location_ID (int C_BPartner_Location_ID);

	/** Get Partner Location.
	  * Identifies the (ship to) address for this Business Partner
	  */
	public int getC_BPartner_Location_ID();

	public org.compiere.model.I_C_BPartner_Location getC_BPartner_Location() throws RuntimeException;

    /** Column name C_Currency_ID */
    public static final String COLUMNNAME_C_Currency_ID = "C_Currency_ID";

	/** Set Currency.
	  * The Currency for this record
	  */
	public void setC_Currency_ID (int C_Currency_ID);

	/** Get Currency.
	  * The Currency for this record
	  */
	public int getC_Currency_ID();

	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException;

    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException;

    /** Column name C_Location_ID */
    public static final String COLUMNNAME_C_Location_ID = "C_Location_ID";

	/** Set Address.
	  * Location or Address
	  */
	public void setC_Location_ID (int C_Location_ID);

	/** Get Address.
	  * Location or Address
	  */
	public int getC_Location_ID();

//	public I_C_Location getC_Location() throws RuntimeException;

    /** Column name ConfirmingBank */
    public static final String COLUMNNAME_ConfirmingBank = "ConfirmingBank";

	/** Set ConfirmingBank	  */
	public void setConfirmingBank (String ConfirmingBank);

	/** Get ConfirmingBank	  */
	public String getConfirmingBank();

    /** Column name ConversionRate */
    public static final String COLUMNNAME_ConversionRate = "ConversionRate";

	/** Set Conversion Rate	  */
	public void setConversionRate (BigDecimal ConversionRate);

	/** Get Conversion Rate	  */
	public BigDecimal getConversionRate();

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

    /** Column name Country_Of_Origin_ID */
    public static final String COLUMNNAME_Country_Of_Origin_ID = "Country_Of_Origin_ID";

	/** Set Country of origin 	  */
	public void setCountry_Of_Origin_ID (int Country_Of_Origin_ID);

	/** Get Country of origin 	  */
	public int getCountry_Of_Origin_ID();

    /** Column name C_PaymentTerm_ID */
    public static final String COLUMNNAME_C_PaymentTerm_ID = "C_PaymentTerm_ID";

	/** Set Payment Term.
	  * The terms of Payment (timing, discount)
	  */
	public void setC_PaymentTerm_ID (int C_PaymentTerm_ID);

	/** Get Payment Term.
	  * The terms of Payment (timing, discount)
	  */
	public int getC_PaymentTerm_ID();

	public org.compiere.model.I_C_PaymentTerm getC_PaymentTerm() throws RuntimeException;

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

    /** Column name CreatePO */
    public static final String COLUMNNAME_CreatePO = "CreatePO";

	/** Set Create PO.
	  * Create Purchase Order
	  */
	public void setCreatePO (String CreatePO);

	/** Get Create PO.
	  * Create Purchase Order
	  */
	public String getCreatePO();

    /** Column name C_RfQ_ID */
    public static final String COLUMNNAME_C_RfQ_ID = "C_RfQ_ID";

	/** Set RfQ.
	  * Request for Quotation
	  */
	public void setC_RfQ_ID (int C_RfQ_ID);

	/** Get RfQ.
	  * Request for Quotation
	  */
	public int getC_RfQ_ID();

	public org.compiere.model.I_C_RfQ getC_RfQ() throws RuntimeException;

    /** Column name DateOrdered */
    public static final String COLUMNNAME_DateOrdered = "DateOrdered";

	/** Set Date Ordered.
	  * Date of Order
	  */
	public void setDateOrdered (Timestamp DateOrdered);

	/** Get Date Ordered.
	  * Date of Order
	  */
	public Timestamp getDateOrdered();

    /** Column name deliveryterms */
    public static final String COLUMNNAME_deliveryterms = "deliveryterms";

	/** Set deliveryterms	  */
	public void setdeliveryterms (String deliveryterms);

	/** Get deliveryterms	  */
	public String getdeliveryterms();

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

    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();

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

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

    /** Column name exporterbank */
    public static final String COLUMNNAME_exporterbank = "exporterbank";

	/** Set exporterbank	  */
	public void setexporterbank (String exporterbank);

	/** Get exporterbank	  */
	public String getexporterbank();

    /** Column name irc */
    public static final String COLUMNNAME_irc = "irc";

	/** Set irc	  */
	public void setirc (String irc);

	/** Get irc	  */
	public String getirc();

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

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name LatestShipmentDate */
    public static final String COLUMNNAME_LatestShipmentDate = "LatestShipmentDate";

	/** Set Latest Shipment Date	  */
	public void setLatestShipmentDate (Timestamp LatestShipmentDate);

	/** Get Latest Shipment Date	  */
	public Timestamp getLatestShipmentDate();

    /** Column name lcapplicationrules */
    public static final String COLUMNNAME_lcapplicationrules = "lcapplicationrules";

	/** Set lcapplicationrules	  */
	public void setlcapplicationrules (String lcapplicationrules);

	/** Get lcapplicationrules	  */
	public String getlcapplicationrules();

    /** Column name lcstatus */
    public static final String COLUMNNAME_lcstatus = "lcstatus";

	/** Set lcstatus	  */
	public void setlcstatus (String lcstatus);

	/** Get lcstatus	  */
	public String getlcstatus();

    /** Column name M_PriceList_ID */
    public static final String COLUMNNAME_M_PriceList_ID = "M_PriceList_ID";

	/** Set Price List.
	  * Unique identifier of a Price List
	  */
	public void setM_PriceList_ID (int M_PriceList_ID);

	/** Get Price List.
	  * Unique identifier of a Price List
	  */
	public int getM_PriceList_ID();

	public org.compiere.model.I_M_PriceList getM_PriceList() throws RuntimeException;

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

    /** Column name OrderNo */
    public static final String COLUMNNAME_OrderNo = "OrderNo";

	/** Set OrderNo	  */
	public void setOrderNo (String OrderNo);

	/** Get OrderNo	  */
	public String getOrderNo();

    /** Column name partialshipment */
    public static final String COLUMNNAME_partialshipment = "partialshipment";

	/** Set partialshipment	  */
	public void setpartialshipment (String partialshipment);

	/** Get partialshipment	  */
	public String getpartialshipment();

    /** Column name PI_Date */
    public static final String COLUMNNAME_PI_Date = "PI_Date";

	/** Set Proforma Invoice Date	  */
	public void setPI_Date (Timestamp PI_Date);

	/** Get Proforma Invoice Date	  */
	public Timestamp getPI_Date();

    /** Column name PI_No */
    public static final String COLUMNNAME_PI_No = "PI_No";

	/** Set Proforma Invoice Number	  */
	public void setPI_No (String PI_No);

	/** Get Proforma Invoice Number	  */
	public String getPI_No();

    /** Column name PIValidity */
    public static final String COLUMNNAME_PIValidity = "PIValidity";

	/** Set PI Validity	  */
	public void setPIValidity (Timestamp PIValidity);

	/** Get PI Validity	  */
	public Timestamp getPIValidity();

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

    /** Column name ReferenceNo */
    public static final String COLUMNNAME_ReferenceNo = "ReferenceNo";

	/** Set Reference No.
	  * Your customer or vendor number at the Business Partner&#039;
s site
	  */
	public void setReferenceNo (String ReferenceNo);

	/** Get Reference No.
	  * Your customer or vendor number at the Business Partner&#039;
s site
	  */
	public String getReferenceNo();

    /** Column name shipcondition */
    public static final String COLUMNNAME_shipcondition = "shipcondition";

	/** Set shipcondition	  */
	public void setshipcondition (String shipcondition);

	/** Get shipcondition	  */
	public String getshipcondition();

    /** Column name shipmentfrom */
    public static final String COLUMNNAME_shipmentfrom = "shipmentfrom";

	/** Set shipmentfrom	  */
	public void setshipmentfrom (String shipmentfrom);

	/** Get shipmentfrom	  */
	public String getshipmentfrom();

    /** Column name shipmentto */
    public static final String COLUMNNAME_shipmentto = "shipmentto";

	/** Set shipmentto	  */
	public void setshipmentto (String shipmentto);

	/** Get shipmentto	  */
	public String getshipmentto();

    /** Column name SupplierRef */
    public static final String COLUMNNAME_SupplierRef = "SupplierRef";

	/** Set Supplier Ref.	  */
	public void setSupplierRef (String SupplierRef);

	/** Get Supplier Ref.	  */
	public String getSupplierRef();

    /** Column name SwiftCode */
    public static final String COLUMNNAME_SwiftCode = "SwiftCode";

	/** Set Swift code.
	  * Swift Code or BIC
	  */
	public void setSwiftCode (String SwiftCode);

	/** Get Swift code.
	  * Swift Code or BIC
	  */
	public String getSwiftCode();

    /** Column name thirdpratyshipment */
    public static final String COLUMNNAME_thirdpratyshipment = "thirdpratyshipment";

	/** Set thirdpratyshipment	  */
	public void setthirdpratyshipment (String thirdpratyshipment);

	/** Get thirdpratyshipment	  */
	public String getthirdpratyshipment();

    /** Column name tin */
    public static final String COLUMNNAME_tin = "tin";

	/** Set tin	  */
	public void settin (String tin);

	/** Get tin	  */
	public String gettin();

    /** Column name T_ProformaInvoice_ID */
    public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	/** Set Proforma Invoice	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID);

	/** Get Proforma Invoice	  */
	public int getT_ProformaInvoice_ID();

    /** Column name transferable */
    public static final String COLUMNNAME_transferable = "transferable";

	/** Set transferable	  */
	public void settransferable (String transferable);

	/** Get transferable	  */
	public String gettransferable();

    /** Column name transshipment */
    public static final String COLUMNNAME_transshipment = "transshipment";

	/** Set transshipment	  */
	public void settransshipment (String transshipment);

	/** Get transshipment	  */
	public String gettransshipment();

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

    /** Column name User1_ID */
    public static final String COLUMNNAME_User1_ID = "User1_ID";

	/** Set User Element List 1.
	  * User defined list element #1
	  */
	public void setUser1_ID (int User1_ID);

	/** Get User Element List 1.
	  * User defined list element #1
	  */
	public int getUser1_ID();

	public org.compiere.model.I_C_ElementValue getUser1() throws RuntimeException;

    /** Column name User2_ID */
    public static final String COLUMNNAME_User2_ID = "User2_ID";

	/** Set User Element List 2.
	  * User defined list element #2
	  */
	public void setUser2_ID (int User2_ID);

	/** Get User Element List 2.
	  * User defined list element #2
	  */
	public int getUser2_ID();

	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException;
}
