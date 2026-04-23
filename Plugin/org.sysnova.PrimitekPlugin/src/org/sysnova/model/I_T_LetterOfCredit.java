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

/** Generated Interface for T_LetterOfCredit
 *  @author iDempiere (generated) 
 *  @version Release 9
 */
public interface I_T_LetterOfCredit 
{

    /** TableName=T_LetterOfCredit */
    public static final String Table_Name = "T_LetterOfCredit";

    /** AD_Table_ID=1000095 */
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

    /** Column name AdvisingBankName */
    public static final String COLUMNNAME_AdvisingBankName = "AdvisingBankName";

	/** Set Advising Bank Name	  */
	public void setAdvisingBankName (String AdvisingBankName);

	/** Get Advising Bank Name	  */
	public String getAdvisingBankName();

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

    /** Column name ConfirmingBank */
    public static final String COLUMNNAME_ConfirmingBank = "ConfirmingBank";

	/** Set ConfirmingBank	  */
	public void setConfirmingBank (String ConfirmingBank);

	/** Get ConfirmingBank	  */
	public String getConfirmingBank();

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

    /** Column name DateAcct */
    public static final String COLUMNNAME_DateAcct = "DateAcct";

	/** Set Account Date.
	  * Accounting Date
	  */
	public void setDateAcct (Timestamp DateAcct);

	/** Get Account Date.
	  * Accounting Date
	  */
	public Timestamp getDateAcct();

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

    /** Column name expirydate */
    public static final String COLUMNNAME_expirydate = "expirydate";

	/** Set expirydate	  */
	public void setexpirydate (Timestamp expirydate);

	/** Get expirydate	  */
	public Timestamp getexpirydate();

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

    /** Column name IsSOTrx */
    public static final String COLUMNNAME_IsSOTrx = "IsSOTrx";

	/** Set Sales Transaction.
	  * This is a Sales Transaction
	  */
	public void setIsSOTrx (boolean IsSOTrx);

	/** Get Sales Transaction.
	  * This is a Sales Transaction
	  */
	public boolean isSOTrx();

    /** Column name lcno */
    public static final String COLUMNNAME_lcno = "lcno";

	/** Set lcno	  */
	public void setlcno (String lcno);

	/** Get lcno	  */
	public String getlcno();

    /** Column name LCReceiverBank */
    public static final String COLUMNNAME_LCReceiverBank = "LCReceiverBank";

	/** Set LC Receiver Bank	  */
	public void setLCReceiverBank (String LCReceiverBank);

	/** Get LC Receiver Bank	  */
	public String getLCReceiverBank();

    /** Column name LCSenderAccount */
    public static final String COLUMNNAME_LCSenderAccount = "LCSenderAccount";

	/** Set LC Sender Account	  */
	public void setLCSenderAccount (String LCSenderAccount);

	/** Get LC Sender Account	  */
	public String getLCSenderAccount();

    /** Column name Lctype */
    public static final String COLUMNNAME_Lctype = "Lctype";

	/** Set Lc Type	  */
	public void setLctype (String Lctype);

	/** Get Lc Type	  */
	public String getLctype();

    /** Column name LcValue */
    public static final String COLUMNNAME_LcValue = "LcValue";

	/** Set LcValue.
	  * LC Value
	  */
	public void setLcValue (BigDecimal LcValue);

	/** Get LcValue.
	  * LC Value
	  */
	public BigDecimal getLcValue();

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

    /** Column name T_LetterOfCredit_ID */
    public static final String COLUMNNAME_T_LetterOfCredit_ID = "T_LetterOfCredit_ID";

	/** Set Letter Of Credit	  */
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID);

	/** Get Letter Of Credit	  */
	public int getT_LetterOfCredit_ID();

    /** Column name T_LetterOfCredit_UU */
    public static final String COLUMNNAME_T_LetterOfCredit_UU = "T_LetterOfCredit_UU";

	/** Set T_LetterOfCredit_UU	  */
	public void setT_LetterOfCredit_UU (String T_LetterOfCredit_UU);

	/** Get T_LetterOfCredit_UU	  */
	public String getT_LetterOfCredit_UU();

    /** Column name T_ProformaInvoice_ID */
    public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	/** Set Proforma Invoice	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID);

	/** Get Proforma Invoice	  */
	public int getT_ProformaInvoice_ID();

	public I_T_ProformaInvoice getT_ProformaInvoice() throws RuntimeException;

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
	
	//===========by ayesha

    /** Column name LCRetired */
    public static final String COLUMNNAME_LCRetired = "LCRetired";

	/** Set Sales Transaction.
	  * This is a Sales Transaction
	  */
	public void setLCRetired (boolean LCRetired);

	/** Get Sales Transaction.
	  * This is a Sales Transaction
	  */
	public boolean LCRetired();
	//end
}
