package org.sysnova.general.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Properties;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.PO;
import org.compiere.process.DocAction;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MInvoiceExt extends MInvoice{

	private static final long serialVersionUID = 1L;

	public MInvoiceExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	
	//

	public MInvoiceExt(MInOut ship, Timestamp invoiceDate) {
		super(ship, invoiceDate);
	}

	public static final String COLUMNNAME_T_LetterOfCredit_ID = "T_LetterOfCredit_ID";

	public void setT_LetterOfCredit_ID(int T_LetterOfCredit_ID) {
		if (T_LetterOfCredit_ID < 1)
			set_Value(COLUMNNAME_T_LetterOfCredit_ID, null);
		else
			set_Value(COLUMNNAME_T_LetterOfCredit_ID, Integer.valueOf(T_LetterOfCredit_ID));
	}

	/**
	 * Get Letter Of Credit.
	 * 
	 * @return Letter Of Credit
	 */
	public int getT_LetterOfCredit_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_LetterOfCredit_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	public void setT_ProformaInvoice_ID(int T_ProformaInvoice_ID) {
		if (T_ProformaInvoice_ID < 1)
			set_Value(COLUMNNAME_T_ProformaInvoice_ID, null);
		else
			set_Value(COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/**
	 * Get Proforma Invoice.
	 * 
	 * @return Proforma Invoice
	 */
	public int getT_ProformaInvoice_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
	public static final String SUPPLIER_STATUS_Manufacturer = "M";
	/** Procurement provider = P */
	public static final String SUPPLIER_STATUS_ProcurementProvider = "P";
	/** Service provider = S */
	public static final String SUPPLIER_STATUS_ServiceProvider = "S";
	public static final String COLUMNNAME_Supplier_Status = "Supplier_Status";
	public void setSupplier_Status (String Supplier_Status)
	{

		set_Value (COLUMNNAME_Supplier_Status, Supplier_Status);
	}
	public String getSupplier_Status ()
	{
		return (String)get_Value(COLUMNNAME_Supplier_Status);
	}
	//
	
//	@Override
//	public boolean calculateTaxTotal()
//	{
//		CalculateTDSVDSInv at=new CalculateTDSVDSInv(getCtx(), getC_Invoice_ID(), get_TrxName());
//		at.TDSVDS(isReversal(),getC_DocType().getName());
//		return super.calculateTaxTotal();
//	}
	//2025-12-18
	@Override
	public boolean calculateTaxTotal()
	{
		CalculateTDSVDSInv at=new CalculateTDSVDSInv(getCtx(), getC_Invoice_ID(), get_TrxName());
		at.TDSVDS(isReversal(),getC_DocType().getName(),get_TrxName());
		
		super.calculateTaxTotal();
		setGrandTotal(getTotalLines());
		
		return true;
	}
	
	public String DOC_BEFORE_COMPLETE(MInvoiceExt invoice, PO po) {
		
		HashMap prodMap=new HashMap();
		
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		//MOrderLine[] oLines = getLines(true, null);
		MInvoiceLine[] oLines = getLines(false);
		for (int i = 0; i < oLines.length; i++)
		{
			MInvoiceLine oLine1 = oLines[i];
			MInvoiceLineExt oLine =new MInvoiceLineExt(getCtx(), oLine1.getC_InvoiceLine_ID(), get_TrxName());
			MProduct product = oLine.getProduct();
			
			if(!isSOTrx()) {
				MProduct m_prod = MProduct.get(getCtx(), product.get_ID());
				if(product != null && product.get_ID()>1){
				{
						int TDSCount = 0;
						int VDSCount = 0;
						boolean TDSexempted = oLine.getTDSexempted();
						boolean TDSIncluding = oLine.getTDSIncluding();
						boolean TDSexcluding = oLine.getTDSexcluding();
						if (TDSIncluding) {

							TDSCount++;
						}
						if (TDSexcluding) {

							TDSCount++;
						}
						if (TDSCount == 1) {
							if (product.get_ID() != 0) {
								boolean isTDS = oLine.findProductTDS(product.get_ID());
								if (!isTDS) {
									
									log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue() +"-" + m_prod.getName() + "." + " Line: " + oLine.getLine()));
									return DocAction.STATUS_Invalid;
								}
							}
						}
						if (TDSexempted) {
							TDSCount++;
						}

						if (TDSCount == 0) {
							log.saveError("", Msg.translate(getCtx(), "TDS Not Selected Product: " + m_prod.getValue() +"-" + m_prod.getName() + "." + " Line: " + oLine.getLine()));
							return DocAction.STATUS_Invalid;
						} else if (TDSCount > 1) {
							log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
							return DocAction.STATUS_Invalid;
						}

						boolean VDSexcluding = oLine.getVDSexcluding();
						boolean VDSexempted = oLine.getVDSexempted();
						boolean VDSIncluding = oLine.getVDSIncluding();
						if (VDSexcluding) {
							VDSCount++;
						}
						if (VDSIncluding) {
							VDSCount++;
						}
						if (VDSCount == 1) {
							if (product.get_ID() != 0) {
								String VatRate = oLine.getVATRate();
								BigDecimal vatrate = Env.ZERO;
								try {
									vatrate = new BigDecimal("" + VatRate);
								} catch (Exception e) {
									log.saveError("", Msg.translate(getCtx(), "VAT Rate Selected Product: " + m_prod.getValue() +"-" + m_prod.getName() + "." + " Line: " + oLine.getLine()));
									//log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
									return DocAction.STATUS_Invalid;
								}
							}
						}
						if (VDSexempted) {
							VDSCount++;
						}
						if (VDSCount == 0) {
							log.saveError("", Msg.translate(getCtx(), "VDS Not Selected. Product: " + m_prod.getValue() +"-" + m_prod.getName() + "." + " Line: " + oLine.getLine()));
							return DocAction.STATUS_Invalid;
						} else if (VDSCount > 1) {
							log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
							return DocAction.STATUS_Invalid;
						}
					}
				
				}
			}
			if(isSOTrx())
			{ 
				boolean VDSexempted = oLine.getVDSexempted();
				boolean TDSexempted = oLine.getTDSexempted();
				if (!TDSexempted) {
					log.saveError("", Msg.translate(getCtx(), "TDS must be exempted"));
					return DocAction.STATUS_Invalid;
				} else 
					if (!VDSexempted) {
						log.saveError("", Msg.translate(getCtx(), "VDS must be exempted"));
						return DocAction.STATUS_Invalid;
					}
				//setTDSexempted(true); 
				//setVDSexempted(true); 
			}//  Rifat end on 04 Mar 2024
		}
		
		
		return null;
	}
	
	public static final String COLUMNNAME_Isinvoicefinancing = "Isinvoicefinancing";
	
	public void setIsinvoicefinancing (boolean Isinvoicefinancing)
	{
		set_ValueNoCheck (COLUMNNAME_Isinvoicefinancing, Boolean.valueOf(Isinvoicefinancing));
	}
	public boolean Isinvoicefinancing () 
	{
		Object oo = get_Value(COLUMNNAME_Isinvoicefinancing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
}
