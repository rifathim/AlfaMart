package org.sysnova.general.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Properties;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MDocType;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.process.DocAction;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MOrderExt extends MOrder{

	public MOrderExt(Properties ctx, int C_Order_ID, String trxName) {
		super(ctx, C_Order_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MOrderExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//
	
	  /** Column name paymentTerm_Description */
    public static final String COLUMNNAME_paymentTerm_Description = "paymentTerm_Description";
    public static final String COLUMNNAME_T_POPaymentTerm_ID = "T_POPaymentTerm_ID";

	
	/** Set paymentTerm_Description.
	@param paymentTerm_Description paymentTerm_Description
	*/
	public void setpaymentTerm_Description (String paymentTerm_Description)
	{
		set_Value (COLUMNNAME_paymentTerm_Description, paymentTerm_Description);
	}
	
	/** Get paymentTerm_Description.
		@return paymentTerm_Description	  */
	public String getpaymentTerm_Description()
	{
		return (String)get_Value(COLUMNNAME_paymentTerm_Description);
	}
	
	public I_T_POPaymentTerm getT_POPaymentTerm() throws RuntimeException
	{
		return (I_T_POPaymentTerm)MTable.get(getCtx(), I_T_POPaymentTerm.Table_ID)
			.getPO(getT_POPaymentTerm_ID(), get_TrxName());
	}

	/** Set T_POPaymentTerm.
		@param T_POPaymentTerm_ID T_POPaymentTerm
	*/
	public void setT_POPaymentTerm_ID (int T_POPaymentTerm_ID)
	{
		if (T_POPaymentTerm_ID < 1)
			set_Value (COLUMNNAME_T_POPaymentTerm_ID, null);
		else
			set_Value (COLUMNNAME_T_POPaymentTerm_ID, Integer.valueOf(T_POPaymentTerm_ID));
	}

	/** Get T_POPaymentTerm.
		@return T_POPaymentTerm	  */
	public int getT_POPaymentTerm_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_POPaymentTerm_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1)
			set_Value (COLUMNNAME_T_ProformaInvoice_ID,null);
		else
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}
 	public int getT_ProformaInvoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
 	//
 	public static final String COLUMNNAME_C_RfQResponse_ID = "C_RfQResponse_ID";
	public void setC_RfQResponse_ID (int C_RfQResponse_ID)
	{
		if (C_RfQResponse_ID < 1)
			set_ValueNoCheck (COLUMNNAME_C_RfQResponse_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_C_RfQResponse_ID, Integer.valueOf(C_RfQResponse_ID));
	}

	/** Get RfQ Response.
		@return Request for Quotation Response from a potential Vendor
	  */
	public int getC_RfQResponse_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_RfQResponse_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//
	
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
	
	public String DOC_BEFORE_COMPLETE(MOrderExt invoice, PO po) {
		
		HashMap prodMap=new HashMap();
		
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		CalculateTDSVDSPO at=new CalculateTDSVDSPO(getCtx(), getC_Order_ID(), get_TrxName());
		at.TDSVDS(false,getC_DocType().getName(),getC_Order_ID());
		MOrderLine[] oLines = getLines(true, null);
		for (int i = 0; i < oLines.length; i++)
		{
			MOrderLine oLine = oLines[i];
			MProduct product = oLine.getProduct();
			
			if(!isSOTrx()) {
				if(product != null && product.get_ID()>1){
					MOrderLineExt oLineex= new MOrderLineExt(getCtx(), oLine.get_ID(), get_TrxName());
					MProductExt prod= new MProductExt(getCtx(), oLine.getM_Product_ID(), get_TrxName());
					MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
					MAcctSchema as = acctschemas[0];
					String costingMethod = product.getCostingMethod(as);
					if (prod.IsRebate() && (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)
							|| MAcctSchema.COSTINGMETHOD_AveragePO.equals(costingMethod))) {
						oLineex.setPriceCost((oLineex.getPriceEntered().multiply(oLineex.getQtyEntered())).add(oLineex.getcalculatedVAT_Amt()).divide(oLineex.getQtyEntered(), getPrecision(), RoundingMode.HALF_UP));
						oLineex.setPriceActual((oLineex.getPriceEntered().multiply(oLineex.getQtyEntered())).add(oLineex.getcalculatedVAT_Amt()).divide(oLineex.getQtyEntered(), getPrecision(), RoundingMode.HALF_UP));
					}
					else {
						oLineex.setPriceCost(oLineex.getPriceEntered());
						oLineex.setPriceActual(oLineex.getPriceEntered());
					}
					if(!oLineex.save()) {
						m_processMsg = " not save Line No :"+oLine.getLine();
						return DocAction.STATUS_Invalid;
					}
					
					if (dt.getName().equals("L/C Purchase Order")) {
						if(prodMap.containsKey(product.get_ID())) {
							int preLine=(int)prodMap.get(product.get_ID());
							m_processMsg = "L/C Purchase Order does not allow double line of same Product. "
									+ "Line No:"+ preLine*10+" And Line No:"+(i+1)*10+". Product: "+product.getValue()+" - "+product.getName();
							return DocAction.STATUS_Invalid;
						}
						else {
							prodMap.put(product.get_ID(),(i+1));
						}
					}
				}
			}//  Rifat end on 04 Mar 2024
		}
		
		
		return null;
	}
	/*
	 * @Override public boolean calculateTaxTotal() { CalculateTDSVDSPO at=new
	 * CalculateTDSVDSPO(getCtx(), getC_Order_ID(), get_TrxName());
	 * at.TDSVDS(false,getC_DocType().getName(),getC_Order_ID()); return
	 * super.calculateTaxTotal(); }
	 */
	

}
