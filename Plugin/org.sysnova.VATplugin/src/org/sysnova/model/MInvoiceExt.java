package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.event.IEventTopics;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.IReservationTracer;
import org.adempiere.util.IReservationTracerFactory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MClient;
import org.compiere.model.MClientInfo;
import org.compiere.model.MCostDetail;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInventoryLineMA;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProduct;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MStorageReservation;
import org.compiere.model.MTransaction;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.sysnova.callout.CreateMCostDetail;

public class MInvoiceExt extends MInvoice {

	private static final long serialVersionUID = 1L;

	public MInvoiceExt(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInvoiceExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/** Column name M_Warehouse_ID */
	public static final String COLUMNNAME_M_Warehouse_ID = "M_Warehouse_ID";

	/**
	 * Set Locator.
	 * 
	 * @param M_Warehouse_ID Warehouse Locator
	 */
	public void setM_Warehouse_ID(int M_Warehouse_ID) {
		if (M_Warehouse_ID < 1)
			set_Value(COLUMNNAME_M_Warehouse_ID, null);
		else
			set_Value(COLUMNNAME_M_Warehouse_ID, Integer.valueOf(M_Warehouse_ID));
	}

	/**
	 * Get Locator.
	 * 
	 * @return Warehouse Locator
	 */
	public int getM_Warehouse_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_Warehouse_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_VendorType = "VendorType";
	public static final String VendorType_Manufacturer = "M";

	public static final String VendorType_ProcurementProvider = "P";

	public static final String VendorType_ServiceProvider = "S";
	public static final String VendorType_Trader = "T";

	public void setVendorType(String VendorType) {

		set_Value(COLUMNNAME_VendorType, VendorType);
	}

	/**
	 * Get Payment Rule.
	 * 
	 * @return How you pay the invoice
	 */
	public String getVendorType() {
		return (String) get_Value(COLUMNNAME_VendorType);
	}

	public static final String COLUMNNAME_ChallanNo = "ChallanNo";

	public void setChallanNo(String ChallanNo) {

		set_Value(COLUMNNAME_ChallanNo, ChallanNo);
	}

	/**
	 * Get Payment Rule.
	 * 
	 * @return How you pay the invoice
	 */
	public String getChallanNo() {
		return (String) get_Value(COLUMNNAME_ChallanNo);
	}

	public static final String COLUMNNAME_ChallanDate = "ChallanDate";

	public void setChallanDate(Timestamp ChallanDate) {
		set_Value(COLUMNNAME_ChallanDate, ChallanDate);
	}
	//2024-12-09 added by shanzida
	public static final String COLUMNNAME_Note_Ref_Invoice_ID = "Note_Ref_Invoice_ID";

	public void setNote_Ref_Invoice_ID (int Note_Ref_Invoice_ID)
	{
		if (Note_Ref_Invoice_ID < 1)
			set_Value (COLUMNNAME_Note_Ref_Invoice_ID, null);
		else
			set_Value (COLUMNNAME_Note_Ref_Invoice_ID, Integer.valueOf(Note_Ref_Invoice_ID));
	}

	/**
	 * Get Note_Ref_Invoice_ID.
	 * 
	 * @return How you pay the invoice
	 */
	public int getNote_Ref_Invoice_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Note_Ref_Invoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//2024-12-24 added shanzida
	/** Column name LCNO */
    public static final String COLUMNNAME_LCNO= "LCNO";
	public void setLCNO (String LCNO)
	{
		set_Value (COLUMNNAME_LCNO, LCNO);
	}
	public String getLCNO()
	{
		return (String)get_Value(COLUMNNAME_LCNO);
	}
	
	public static final String COLUMNNAME_LCDate = "LCDate";

	public void setLCDate(Timestamp LCDate) {
		set_Value(COLUMNNAME_LCDate, LCDate);
	}
	/**
	 * Get Date LCDate.
	 * 
	 * @return Date printed on LCDate
	 */
	public Timestamp getLCDate() {
		return (Timestamp) get_Value(COLUMNNAME_LCDate);
	}
	
	public static final String COLUMNNAME_T_CustomsHouses_ID = "T_CustomsHouses_ID";

	public void setT_CustomsHouses_ID (int T_CustomsHouses_ID)
	{
		if (T_CustomsHouses_ID < 1)
			set_Value (COLUMNNAME_T_CustomsHouses_ID, null);
		else
			set_Value (COLUMNNAME_T_CustomsHouses_ID, Integer.valueOf(T_CustomsHouses_ID));
	}

	/**
	 * Get T_CustomsHouses_ID.
	 * 
	 * @return How you pay the invoice
	 */
	public int getT_CustomsHouses_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CustomsHouses_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	//2024-12-09 shanzida

	
	public static final String Deemed_Export = "Deemed Export";
	public static final String Direct_Export = "Direct Export";
	

	public String getTypesofExport() {
		return (String) get_Value(COLUMNNAME_TypesofExport);
	}

	public static final String COLUMNNAME_TypesofExport = "TypesofExport";

	public void setChallanDate(String TypesofExport) {
		set_Value(COLUMNNAME_TypesofExport, TypesofExport);
	}

	/**
	 * Get Date Invoiced.
	 * 
	 * @return Date printed on Invoice
	 */
	public Timestamp getChallanDate() {
		return (Timestamp) get_Value(COLUMNNAME_ChallanDate);
	}
	
	public static final String COLUMNNAME_IsDebitNote = "IsDebitNote";
	
	public void setIsDebitNote (boolean IsDebitNote)
	{
		set_ValueNoCheck (COLUMNNAME_IsDebitNote, Boolean.valueOf(IsDebitNote));
	}

	/** Get Sales Transaction.
		@return This is a Sales Transaction
	  */
	public boolean IsDebitNote()
	{
		Object oo = get_Value(COLUMNNAME_IsDebitNote);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public String dOC_AFTER_COMPLETE(MInvoice invoice, PO po) {
		
		MClientInfo m_clientInfo = MClientInfo.get(getCtx(), getAD_Client_ID(), po.get_TrxName());
		MAcctSchema as = new MAcctSchema(getCtx(), m_clientInfo.getC_AcctSchema1_ID(), get_TrxName());
		MInvoiceLine[] lines = invoice.getLines(true);
		for (int i = 0; i < lines.length; i++) {
			BigDecimal adjustedAmt=Env.ZERO; 
			MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), lines[i].get_ID(), po.get_TrxName());
			MProduct product = line.getProduct();
			Timestamp dateMPolicy = null;
			if (dateMPolicy == null)
				dateMPolicy = getDateInvoiced();
			dateMPolicy = Util.removeTime(dateMPolicy);
			String docbasetype=getDocBaseType();
			if ((docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0 || 
					docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APInvoice) == 0 )) {
				if ((line.getM_Product() != null //&& product.isStocked()
						&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)&&line.getQtyEntered().signum() != 0
						&& !MStorageOnHand.add(getCtx(), line.getM_Locator_ID(), line.getM_Product_ID(),
								line.getM_AttributeSetInstance_ID(), line.getQtyEntered(), dateMPolicy, po.get_TrxName())) {
					String lastError = CLogger.retrieveErrorString("");
					return "Cannot correct Inventory OnHand [" + line.getM_Product().getValue() + "] - " + lastError;
				}
				MTransaction mtrx = new MTransaction(getCtx(), line.getAD_Org_ID(), MTransaction.MOVEMENTTYPE_VendorReceipts,
						line.getM_Locator_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						line.getQtyEntered(), getDateInvoiced(), po.get_TrxName());
				if (!mtrx.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				MTransactionExt mtrxext = new MTransactionExt(getCtx(), mtrx.get_ID(), po.get_TrxName());
				mtrxext.setC_InvoiceLine_ID(line.get_ID());
				if (!mtrxext.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				CreateMCostDetail ccd=new CreateMCostDetail();
				String retValue=ccd.createInvoiceCostDetail(as, line, getDateInvoiced(),po.get_TrxName());
				if(retValue.compareTo("@OK@")!=0){
					return retValue;
				}
			}
			if ((docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARExportInvoice) == 0 || 
					docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARInvoice) == 0 )) {

				if(line.getM_Product() != null //&& product.isStocked()
						&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)
				{
					String MMPolicy = product.getMMPolicy();
					MStorageOnHand[] storages = MStorageOnHand.getWarehouse(getCtx(), getM_Warehouse_ID(), line.getM_Product_ID(), 0,
							null, MClient.MMPOLICY_FiFo.equals(MMPolicy), true, line.getM_Locator_ID(), get_TrxName(), false);
	
					BigDecimal qtyToDeliver = line.getQtyEntered().negate();
					boolean serial = product.isSerial();;
					for (MStorageOnHand storage: storages)
					{		
						int result = storage.getDateMaterialPolicy().compareTo(getDateInvoiced());
	//					Timestamp t1 = Timestamp.valueOf("2025-04-29 10:00:00");
	//					Timestamp t2 = Timestamp.valueOf("2025-04-29 12:00:00");
						//int result = t1.compareTo(t2);
						if (result > 0) { //t1 is before t2
						    continue;
						} 
						if (serial && storage.getM_AttributeSetInstance_ID() > 0)
						{
							MAttributeSetInstance asi = new MAttributeSetInstance(Env.getCtx(), storage.getM_AttributeSetInstance_ID(), get_TrxName());
							if (!Util.isEmpty(asi.getSerNo(), true))
								continue;
						}			
						if (storage.getQtyOnHand().compareTo(qtyToDeliver.negate()) >= 0)
						{
							if ((line.getM_Product() != null //&& product.isStocked()
									&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)&&line.getQtyEntered().signum() != 0
									&& !MStorageOnHand.add(getCtx(), line.getM_Locator_ID(), line.getM_Product_ID(),
											line.getM_AttributeSetInstance_ID(), qtyToDeliver, storage.getDateMaterialPolicy(), po.get_TrxName())) {
								String lastError = CLogger.retrieveErrorString("");
								return "Cannot correct Inventory OnHand [" +line.getM_Product().getValue()+"-"+ line.getM_Product().getName() + "] - " + lastError;
							}
							else {
								qtyToDeliver = Env.ZERO;
							}
						}
						else
						{	
							if ((line.getM_Product() != null //&& product.isStocked()
									&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)&&line.getQtyEntered().signum() != 0
									&& !MStorageOnHand.add(getCtx(), line.getM_Locator_ID(), line.getM_Product_ID(),
											line.getM_AttributeSetInstance_ID(), storage.getQtyOnHand().negate(), storage.getDateMaterialPolicy(), po.get_TrxName())) {
								String lastError = CLogger.retrieveErrorString("");
								return "Cannot correct Inventory OnHand [" + line.getM_Product().getValue() + "] - " + lastError;
							}
							qtyToDeliver = qtyToDeliver.subtract(storage.getQtyOnHand());	
						}
						if (qtyToDeliver.signum() == 0)
							break;
					}
					if(qtyToDeliver.signum()!=0) {
						return " insufficient inventory OnHand [" + line.getM_Product().getValue() + "] . Shortage: "+qtyToDeliver.negate();
					}
				}
				
//				if ((line.getM_Product() != null //&& product.isStocked()
//						&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)&&line.getQtyEntered().signum() != 0
//						&& !MStorageOnHand.add(getCtx(), line.getM_Locator_ID(), line.getM_Product_ID(),
//								line.getM_AttributeSetInstance_ID(), line.getQtyEntered().negate(), dateMPolicy, po.get_TrxName())) {
//					String lastError = CLogger.retrieveErrorString("");
//					return "Cannot correct Inventory OnHand [" + line.getM_Product().getValue() + "] - " + lastError;
//				}
				MTransaction mtrx = new MTransaction(getCtx(), line.getAD_Org_ID(), MTransaction.MOVEMENTTYPE_VendorReceipts,
						line.getM_Locator_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						line.getQtyEntered().negate(), getDateInvoiced(), po.get_TrxName());
				if (!mtrx.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				MTransactionExt mtrxext = new MTransactionExt(getCtx(), mtrx.get_ID(), po.get_TrxName());
				mtrxext.setC_InvoiceLine_ID(line.get_ID());
				if (!mtrxext.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				CreateMCostDetail ccd=new CreateMCostDetail();
				String retValue=ccd.createInvoiceCostDetail(as, line, getDateInvoiced(),po.get_TrxName());
				if(retValue.compareTo("@OK@")!=0){
					return retValue;
				}
			}
			if ((docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APCreditMemo) == 0) ||
					(docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARCreditMemo) == 0)) {
				BigDecimal QtyEntered=line.getQtyEntered();
				BigDecimal PriceEntered=line.getPriceEntered();
				MInvoiceLineExt lineOld = new MInvoiceLineExt(Env.getCtx(), line.getNoteRef_InvoiceLine_ID(), po.get_TrxName());
				BigDecimal QtyEnteredOld=lineOld.getQtyEntered();
				BigDecimal PriceEnteredOld=lineOld.getPriceEntered();
				if(QtyEntered.signum()==0) {
					adjustedAmt=PriceEntered;
				}
				else{
					adjustedAmt=QtyEntered.multiply(PriceEntered);
				}
				if(IsDebitNote() && !isSOTrx() || !IsDebitNote() && isSOTrx()) {
					
					QtyEntered=QtyEntered.negate();
					adjustedAmt=adjustedAmt.negate();
				}
				if ((line.getM_Product() != null //&& product.isStocked()
						&& product.getProductType().compareTo(MProduct.PRODUCTTYPE_Service)!=0)&&line.getQtyEntered().signum() != 0
						&& !MStorageOnHand.add(getCtx(), line.getM_Locator_ID(), line.getM_Product_ID(),
								line.getM_AttributeSetInstance_ID(), QtyEntered, dateMPolicy, po.get_TrxName())) {
					String lastError = CLogger.retrieveErrorString("");
					return "Cannot correct Inventory OnHand [" + line.getM_Product().getValue() + "] - " + lastError;
				}
				MTransaction mtrx = new MTransaction(getCtx(), line.getAD_Org_ID(), MTransaction.MOVEMENTTYPE_VendorReceipts,
						line.getM_Locator_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						QtyEntered, getDateInvoiced(), po.get_TrxName());
				if (!mtrx.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				MTransactionExt mtrxext = new MTransactionExt(getCtx(), mtrx.get_ID(), po.get_TrxName());
				mtrxext.setC_InvoiceLine_ID(line.get_ID());
				if (!mtrxext.save()) {
					return CLogger.retrieveErrorString(
							"Could not create Material Transaction [" + line.getM_Product().getValue() + "]");
				}
				CreateMCostDetail ccd=new CreateMCostDetail();
				String retValue=ccd.createAdjustedInvoiceCostDetail(as, line, QtyEntered,adjustedAmt,getDateInvoiced(),po.get_TrxName());
				if(retValue.compareTo("@OK@")!=0){
					return retValue;
				}
			}
			
			
			
		}
		return null;
	}

	public String afterNew(MInvoiceExt invoice, PO po, String type) {
		Boolean PO_AFTER_CHANGE=false;
		Boolean PO_AFTER_NEW=false;
		if (po instanceof MInvoice && type.equals(IEventTopics.PO_AFTER_NEW))
		{
			PO_AFTER_NEW=true;
		}
		if (po instanceof MInvoice && type.equals(IEventTopics.PO_AFTER_CHANGE))
		{
			boolean challanNoChanged = po.is_ValueChanged(invoice.COLUMNNAME_ChallanNo);
			boolean challanDateChanged = po.is_ValueChanged(invoice.COLUMNNAME_ChallanDate);
			boolean Types_Of_Export = po.is_ValueChanged(invoice.COLUMNNAME_TypesofExport);
			if (challanNoChanged || challanDateChanged || Types_Of_Export) {
				PO_AFTER_CHANGE=true;
			}
		}
		String docbasetype=getDocBaseType();
		if ((PO_AFTER_CHANGE || PO_AFTER_NEW) && (docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0 || 
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APInvoice) == 0 || 
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APCreditMemo) == 0 || 
				docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARCreditMemo) == 0)) {
			String challanNo = invoice.getChallanNo();
			Timestamp challanDate = invoice.getChallanDate();
			if (challanNo == null && challanDate == null) {
				return null;
			} else if (challanNo != null && challanDate != null) {

			} else if (challanNo == null) {
				return "ChallanNo Mandatory!";
			} else if (invoice.getChallanDate() == null) {
				return "ChallanDate Mandatory!";
			}
			String Ends = null;
			String starts = null;
			String sql = " SELECT " + "    CASE " + "        WHEN EXTRACT(MONTH FROM CAST('" + invoice.getChallanDate()
					+ "' AS DATE)) >= 7 " + "        THEN CONCAT(EXTRACT(YEAR FROM CAST('" + invoice.getChallanDate()
					+ "' AS DATE)), '-07-01')  " + "        ELSE CONCAT(EXTRACT(YEAR FROM CAST('"
					+ invoice.getChallanDate() + "' AS DATE)) - 1, '-07-01')" + "    END AS starts ," + "    CASE "
					+ "        WHEN EXTRACT(MONTH FROM CAST('" + invoice.getChallanDate() + "' AS DATE)) <7 "
					+ "        THEN CONCAT(EXTRACT(YEAR FROM CAST('" + invoice.getChallanDate()
					+ "' AS DATE)), '-06-30')  " + "        ELSE CONCAT(EXTRACT(YEAR FROM CAST('"
					+ invoice.getChallanDate() + "' AS DATE)) + 1, '-06-30')" + "    END AS Ends";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, po.get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					starts = rs.getString(1);
					Ends = rs.getString(2);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			sql = "select docbasetype from c_invoice i join c_doctype l on (i.c_doctypetarget_id=l.c_doctype_id) where l.isactive ='Y' and c_invoice_id =?";
			//String docbasetype = DB.getSQLValueString(po.get_TrxName(), sql, getC_Invoice_ID());
			sql = "select count(*) from c_invoice " + " Where  C_BPartner_ID= " + invoice.getC_BPartner_ID()
					+ " and challandate between '" + starts + "' and '" + Ends + "'" + " and challanno ='" + challanNo
					+ "'" + " and isSOtrx ='N' and C_Invoice_ID!=" + invoice.get_ID();
			int count = DB.getSQLValue(po.get_TrxName(), sql);
			if (count > 0) {
				if (docbasetype.compareTo(MDocType.DOCBASETYPE_APInvoice) == 0 ||
						(docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APCreditMemo) == 0 || 
						docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_ARCreditMemo) == 0)	
						) {// local purchase
					return "This Challan Number is already been used for the period '" + starts + "' to '" + Ends
							+ "' for this supplier.";
				} else if (docbasetype.compareTo(MDocTypeExt.DOCBASETYPE_APLCInvoice) == 0) {// local purchase
					return "This Bill of Entry Number is already been used for the period '" + starts + "' to '" + Ends
							+ "' for this supplier.";
				}
			}

			
		}
		if (PO_AFTER_CHANGE) {
			return updateITCDate(invoice, po);
		}

		return null;
	}

	public String updateITCDate(MInvoiceExt invoice, PO po) {
		MInvoiceLine[] lines = invoice.getLines(true);
		for (int i = 0; i < lines.length; i++) {
			// MInvoiceLineExt line = (MInvoiceLineExt) lines[i];
			MInvoiceLineExt line = new MInvoiceLineExt(Env.getCtx(), lines[i].get_ID(), po.get_TrxName());
			if ((getDocBaseType().compareTo(MDocTypeExt.DOCBASETYPE_ARExportInvoice) == 0)) {
				if(getTypesofExport().compareTo(MInvoiceExt.Direct_Export)==0) {
					line.setNoteNo(1); // Direct_Export
				}
				else if(getTypesofExport().compareTo(MInvoiceExt.Deemed_Export)==0) {
					line.setNoteNo(2); // Deemed_Export
				}
			}
			
			
			
			if (getChallanDate() == null) {
				line.setITCDate(getDateInvoiced());
			} else {
				line.setITCDate(getChallanDate());
			}
			line.saveEx(po.get_TrxName());
		}

		return null;
	}
	
	
	
	/**
	 * ayesha
	 */
	public BigDecimal getPaidAmt ()
	{
		BigDecimal retValue = null;
		String sql = "select "
				+ "	sum(tp2.amount) "
				+ "from "
				+ "	t_paymentinovice  tp "
				+ "	join t_paymentinoviceline tp2 on (tp2.t_paymentinovice_id = tp.t_paymentinovice_id) "
				+ "where  "
				+ "	tp2.c_invoice_id = "+getC_Invoice_ID()+" and tp.docstatus in ('CO','CL')";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				retValue = rs.getBigDecimal(1);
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

		return retValue;
	}	//	getPayAmt
	
    /** Column name TotalVATAmt */
    public static final String COLUMNNAME_TotalVATAmt = "TotalVATAmt";

	/** Set Payment amount.
		@param TotalVATAmt Amount being paid
	*/
	public void setTotalVATAmt (BigDecimal TotalVATAmt)
	{
		set_Value (COLUMNNAME_TotalVATAmt, TotalVATAmt);
	}

	/** Get Payment amount.
		@return Amount being paid
	  */
	public BigDecimal getTotalVATAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalVATAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

}