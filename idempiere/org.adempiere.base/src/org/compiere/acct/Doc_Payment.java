/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.compiere.acct;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCharge;
import org.compiere.model.MClientInfo;
import org.compiere.model.MPayment;
import org.compiere.model.MSysConfig;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Post {@link MPayment} Documents.
 *  <pre>
 *  Table:              C_Payment (335)
 *  Document Types      ARP, APP
 *  </pre>
 *  @author Jorg Janke
 *  @version  $Id: Doc_Payment.java,v 1.3 2006/07/30 00:53:33 jjanke Exp $
 */
public class Doc_Payment extends Doc
{
	/**
	 *  Constructor
	 * 	@param as accounting schema
	 * 	@param rs record
	 * 	@param trxName trx
	 */
	public Doc_Payment (MAcctSchema as, ResultSet rs, String trxName)
	{
		super (as, MPayment.class, rs, null, trxName);
	}	//	Doc_Payment

	/**	Tender Type				*/
	private String		m_TenderType = null;
	/** Prepayment				*/
	private boolean		m_Prepayment = false;
	/** Bank Account			*/
	private int			m_C_BankAccount_ID = 0;

	/**
	 *  Load Specific Document Details
	 *  @return error message or null
	 */
	@Override
	protected String loadDocumentDetails ()
	{
		MPayment pay = (MPayment)getPO();
		setDateDoc(pay.getDateTrx());
		m_TenderType = pay.getTenderType();
		m_Prepayment = pay.isPrepayment();
		m_C_BankAccount_ID = pay.getC_BankAccount_ID();
		//	Amount
		setAmount(Doc.AMTTYPE_Gross, pay.getPayAmt());
		return null;
	}   //  loadDocumentDetails

	/**
	 *  Get Source Currency Balance - always zero
	 *  @return Zero (always balanced)
	 */
	@Override
	public BigDecimal getBalance()
	{
		BigDecimal retValue = Env.ZERO;
		return retValue;
	}   //  getBalance

	/**
	 *  Create Facts (the accounting logic) for
	 *  ARP, APP.
	 *  <pre>
	 *  ARP
	 *      BankInTransit   DR
	 *      UnallocatedCash         CR
	 *      or Charge/C_Prepayment
	 *  APP
	 *      PaymentSelect   DR
	 *      or Charge/V_Prepayment
	 *      BankInTransit           CR
	 *  CashBankTransfer
	 *      -
	 *  </pre>
	 *  @param as accounting schema
	 *  @return Fact
	 */
	@Override
	public ArrayList<Fact> createFacts (MAcctSchema as)
	{
		//  create Fact Header
		Fact fact = new Fact(this, as, Fact.POST_Actual);
		//	Cash Transfer
		if ("X".equals(m_TenderType) && !MSysConfig.getBooleanValue(MSysConfig.CASH_AS_PAYMENT, true , getAD_Client_ID()))
		{
			ArrayList<Fact> facts = new ArrayList<Fact>();
			facts.add(fact);
			return facts;
		}

		int AD_Org_ID = getBank_Org_ID();		//	Bank Account Org
		if (getDocumentType().equals(DOCTYPE_ARReceipt))
		{
			//	Asset
			FactLine fl = fact.createLine(null, getAccount(Doc.ACCTTYPE_BankInTransit, as),
				getC_Currency_ID(), getAmount(), null);
			if (fl != null && AD_Org_ID != 0)
				fl.setAD_Org_ID(AD_Org_ID);
			//
			MAccount acct = null;
			if (getC_Charge_ID() != 0)
				acct = MCharge.getAccount(getC_Charge_ID(), as);
			else if (m_Prepayment)
				acct = getAccount(Doc.ACCTTYPE_C_Prepayment, as);
			else
				acct = getAccount(Doc.ACCTTYPE_UnallocatedCash, as);
			
			//12march2026@Ayesha for seperate card, cash.....
			MPayment pay = (MPayment)getPO();
			BigDecimal cashAmount = pay.get_ColumnIndex("CashAmount") >= 0 ? (BigDecimal)pay.get_Value("CashAmount") : Env.ZERO;
			BigDecimal cardAmount = pay.get_ColumnIndex("CardAmount") >= 0 ? (BigDecimal)pay.get_Value("CardAmount") : Env.ZERO;
			BigDecimal voucherAmount = pay.get_ColumnIndex("VoucherAmount") >= 0 ? (BigDecimal)pay.get_Value("VoucherAmount") : Env.ZERO;
			BigDecimal walletAmount = pay.get_ColumnIndex("WalletAmount") >= 0 ? (BigDecimal)pay.get_Value("WalletAmount") : Env.ZERO;
			BigDecimal mobileBankingAmount = pay.get_ColumnIndex("MobileBankingAmount") >= 0 ? (BigDecimal)pay.get_Value("MobileBankingAmount") : Env.ZERO;
			BigDecimal onlineAmount = pay.get_ColumnIndex("OnlineAmount") >= 0 ? (BigDecimal)pay.get_Value("OnlineAmount") : Env.ZERO;
			//
			if(cashAmount.signum() != 0 || cardAmount.signum() != 0 || voucherAmount.signum() != 0 
					|| walletAmount.signum() != 0 || mobileBankingAmount.signum() != 0 || onlineAmount.signum() != 0 
					) {
				int acct_ID;
				acct = null;
				if (cashAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"CashReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, cashAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
				if (cardAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"CardReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, cardAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
				if (voucherAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"VoucherReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, voucherAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
				if (walletAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"WalletReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, walletAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
				if (mobileBankingAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"MobileBankingReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, mobileBankingAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
				if (onlineAmount.signum() != 0) {
					acct_ID = getC_ValidCombinationMove(as, getTrxName(), "C_AcctSchema_Default",
							"OnlinePaymentReceipt_Acct", "C_AcctSchema", as.get_ID());
					acct = MAccount.get(as.getCtx(), acct_ID);
					
					fl = fact.createLine(null, acct,
							getC_Currency_ID(), null, onlineAmount);
					if (fl != null && AD_Org_ID != 0
							&& getC_Charge_ID() == 0)		//	don't overwrite charge
							fl.setAD_Org_ID(AD_Org_ID);
				}
			}else {//end Ayesha 
			//
				fl = fact.createLine(null, acct,
					getC_Currency_ID(), null, getAmount());
				if (fl != null && AD_Org_ID != 0
						&& getC_Charge_ID() == 0)		//	don't overwrite charge
						fl.setAD_Org_ID(AD_Org_ID);
			}			
		}
		//  APP
		else if (getDocumentType().equals(DOCTYPE_APPayment))
		{
			MAccount acct = null;
			if (getC_Charge_ID() != 0)
				acct = MCharge.getAccount(getC_Charge_ID(), as);
			else if (m_Prepayment)
				acct = getAccount(Doc.ACCTTYPE_V_Prepayment, as);
			else
				acct = getAccount(Doc.ACCTTYPE_PaymentSelect, as);
			FactLine fl = fact.createLine(null, acct,
				getC_Currency_ID(), getAmount(), null);
			if (fl != null && AD_Org_ID != 0
				&& getC_Charge_ID() == 0)		//	don't overwrite charge
				fl.setAD_Org_ID(AD_Org_ID);

			//	Asset
			fl = fact.createLine(null, getAccount(Doc.ACCTTYPE_BankInTransit, as),
				getC_Currency_ID(), null, getAmount());
			if (fl != null && AD_Org_ID != 0)
				fl.setAD_Org_ID(AD_Org_ID);
		}
		else
		{
			p_Error = "DocumentType unknown: " + getDocumentType();
			log.log(Level.SEVERE, p_Error);
			fact = null;
		}
		//
		ArrayList<Fact> facts = new ArrayList<Fact>();
		facts.add(fact);
		return facts;
	}   //  createFact

	/**
	 * 	Get AD_Org_ID from Bank Account
	 * 	@return AD_Org_ID or 0
	 */
	private int getBank_Org_ID ()
	{
		if (m_C_BankAccount_ID == 0)
			return 0;
		//
		MBankAccount ba = MBankAccount.get(getCtx(), m_C_BankAccount_ID);
		return ba.getAD_Org_ID();
	}	//	getBank_Org_ID

	@Override
	public BigDecimal getCurrencyRate() {
		if (getC_Currency_ID() == getAcctSchema().getC_Currency_ID())
			return null;
		
		MPayment pay = (MPayment)getPO();
		int baseCurrencyId = MClientInfo.get(getCtx(), pay.getAD_Client_ID()).getC_Currency_ID();
		if (baseCurrencyId != getAcctSchema().getC_Currency_ID())
			return null;
		
		if (pay.isOverrideCurrencyRate()) {
			return pay.getCurrencyRate();
		} else {
			return null;
		}		
	}	
	
	@Override
	public boolean isConvertible (MAcctSchema acctSchema) {
		MPayment pay = (MPayment)getPO();
		if (pay.getC_Currency_ID() != acctSchema.getC_Currency_ID()) {
			int baseCurrencyId = MClientInfo.get(getCtx(), pay.getAD_Client_ID()).getC_Currency_ID();
			if (baseCurrencyId == acctSchema.getC_Currency_ID() && pay.isOverrideCurrencyRate()) {
				return true;
			}
		}
		
		return super.isConvertible(acctSchema);
	}
	
	/*
	 * ayesha @12Mar2026@
	 */	
	private int getC_ValidCombinationMove(MAcctSchema as, String trxName, String tableName, String columnName,String matchColumn, int matchColumn_ID) {
		int rec_Acct=0;
		String sql = " SELECT "+columnName+" FROM  "+tableName+" WHERE  "+matchColumn+"_ID=? AND C_AcctSchema_ID=? AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			pstmt.setInt (1, matchColumn_ID);
			pstmt.setInt (2, as.getC_AcctSchema_ID());
			pstmt.setInt (3, as.getAD_Client_ID());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				rec_Acct=rs.getInt(1);			
			}
		}
		catch (SQLException e)
		{
			throw new DBException(e, sql);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}		
		return rec_Acct;
	}
}   //  Doc_Payment
