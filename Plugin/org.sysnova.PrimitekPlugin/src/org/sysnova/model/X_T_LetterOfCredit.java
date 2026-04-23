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

/** Generated Model for T_LetterOfCredit
 *  @author iDempiere (generated) 
 *  @version Release 9 - $Id$ */
@org.adempiere.base.Model(table="T_LetterOfCredit")
public class X_T_LetterOfCredit extends PO implements I_T_LetterOfCredit, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220623L;

    /** Standard Constructor */
    public X_T_LetterOfCredit (Properties ctx, int T_LetterOfCredit_ID, String trxName)
    {
      super (ctx, T_LetterOfCredit_ID, trxName);
      /** if (T_LetterOfCredit_ID == 0)
        {
			setT_LetterOfCredit_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_LetterOfCredit (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_T_LetterOfCredit[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Advising Bank Name.
		@param AdvisingBankName Advising Bank Name
	*/
	public void setAdvisingBankName (String AdvisingBankName)
	{
		set_Value (COLUMNNAME_AdvisingBankName, AdvisingBankName);
	}

	/** Get Advising Bank Name.
		@return Advising Bank Name	  */
	public String getAdvisingBankName()
	{
		return (String)get_Value(COLUMNNAME_AdvisingBankName);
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

	/** Set Account Date.
		@param DateAcct Accounting Date
	*/
	public void setDateAcct (Timestamp DateAcct)
	{
		set_Value (COLUMNNAME_DateAcct, DateAcct);
	}

	/** Get Account Date.
		@return Accounting Date
	  */
	public Timestamp getDateAcct()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateAcct);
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

	/** Set expirydate.
		@param expirydate expirydate
	*/
	public void setexpirydate (Timestamp expirydate)
	{
		set_Value (COLUMNNAME_expirydate, expirydate);
	}

	/** Get expirydate.
		@return expirydate	  */
	public Timestamp getexpirydate()
	{
		return (Timestamp)get_Value(COLUMNNAME_expirydate);
	}

	/** Set Sales Transaction.
		@param IsSOTrx This is a Sales Transaction
	*/
	public void setIsSOTrx (boolean IsSOTrx)
	{
		set_Value (COLUMNNAME_IsSOTrx, Boolean.valueOf(IsSOTrx));
	}

	/** Get Sales Transaction.
		@return This is a Sales Transaction
	  */
	public boolean isSOTrx()
	{
		Object oo = get_Value(COLUMNNAME_IsSOTrx);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set lcno.
		@param lcno lcno
	*/
	public void setlcno (String lcno)
	{
		set_Value (COLUMNNAME_lcno, lcno);
	}

	/** Get lcno.
		@return lcno	  */
	public String getlcno()
	{
		return (String)get_Value(COLUMNNAME_lcno);
	}

	/** Set LC Receiver Bank.
		@param LCReceiverBank LC Receiver Bank
	*/
	public void setLCReceiverBank (String LCReceiverBank)
	{
		set_Value (COLUMNNAME_LCReceiverBank, LCReceiverBank);
	}

	/** Get LC Receiver Bank.
		@return LC Receiver Bank	  */
	public String getLCReceiverBank()
	{
		return (String)get_Value(COLUMNNAME_LCReceiverBank);
	}

	/** Set LC Sender Account.
		@param LCSenderAccount LC Sender Account
	*/
	public void setLCSenderAccount (String LCSenderAccount)
	{
		set_Value (COLUMNNAME_LCSenderAccount, LCSenderAccount);
	}

	/** Get LC Sender Account.
		@return LC Sender Account	  */
	public String getLCSenderAccount()
	{
		return (String)get_Value(COLUMNNAME_LCSenderAccount);
	}

	/** Back To Back (L/C) = B */
	public static final String LCTYPE_BackToBackLC = "B";
	/** Master (L/C) = M */
	public static final String LCTYPE_MasterLC = "M";
	/** Set Lc Type.
		@param Lctype Lc Type
	*/
	public void setLctype (String Lctype)
	{

		set_Value (COLUMNNAME_Lctype, Lctype);
	}

	/** Get Lc Type.
		@return Lc Type	  */
	public String getLctype()
	{
		return (String)get_Value(COLUMNNAME_Lctype);
	}

	/** Set LcValue.
		@param LcValue LC Value
	*/
	public void setLcValue (BigDecimal LcValue)
	{
		set_Value (COLUMNNAME_LcValue, LcValue);
	}

	/** Get LcValue.
		@return LC Value
	  */
	public BigDecimal getLcValue()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LcValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Letter Of Credit.
		@param T_LetterOfCredit_ID Letter Of Credit
	*/
	public void setT_LetterOfCredit_ID (int T_LetterOfCredit_ID)
	{
		if (T_LetterOfCredit_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_LetterOfCredit_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_LetterOfCredit_ID, Integer.valueOf(T_LetterOfCredit_ID));
	}

	/** Get Letter Of Credit.
		@return Letter Of Credit	  */
	public int getT_LetterOfCredit_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LetterOfCredit_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_LetterOfCredit_UU.
		@param T_LetterOfCredit_UU T_LetterOfCredit_UU
	*/
	public void setT_LetterOfCredit_UU (String T_LetterOfCredit_UU)
	{
		set_Value (COLUMNNAME_T_LetterOfCredit_UU, T_LetterOfCredit_UU);
	}

	/** Get T_LetterOfCredit_UU.
		@return T_LetterOfCredit_UU	  */
	public String getT_LetterOfCredit_UU()
	{
		return (String)get_Value(COLUMNNAME_T_LetterOfCredit_UU);
	}

	public I_T_ProformaInvoice getT_ProformaInvoice() throws RuntimeException
	{
		return (I_T_ProformaInvoice)MTable.get(getCtx(), I_T_ProformaInvoice.Table_ID)
			.getPO(getT_ProformaInvoice_ID(), get_TrxName());
	}

	/** Set Proforma Invoice.
		@param T_ProformaInvoice_ID Proforma Invoice
	*/
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1)
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, null);
		else
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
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
	
	//=============by ayesha

	/** Set Sales Transaction.
		@param LCRetired This is a Sales Transaction
	*/
	public void setLCRetired (boolean LCRetired)
	{
		set_ValueNoCheck (COLUMNNAME_LCRetired, Boolean.valueOf(LCRetired));
	}

	/** Get Sales Transaction.
		@return This is a Sales Transaction
	  */
	public boolean LCRetired()
	{
		Object oo = get_Value(COLUMNNAME_LCRetired);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	//end
}