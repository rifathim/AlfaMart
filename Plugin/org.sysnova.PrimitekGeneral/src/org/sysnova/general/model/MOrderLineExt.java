package org.sysnova.general.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.util.DB;
import org.compiere.util.Env;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.IProductPricing;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.ProductNotOnPriceListException;
import org.adempiere.model.ITaxProvider;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MOrderLineExt extends MOrderLine {

	private static final long serialVersionUID = 1L;

	public MOrderLineExt(MOrder order) {
		super(order);
		// TODO Auto-generated constructor stub
	}

	public MOrderLineExt(Properties ctx, int C_OrderLine_ID, String trxName) {
		super(ctx, C_OrderLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MOrderLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
	//
	
	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		//
		setHeaderInfo(getParent());
		if(newRecord) {
			//Original qty saved
			setA_QTY_Original(getQtyEntered());
		}
		/**
		 * Rifat added 12 jun 2022
		 * TDS/VDS for Service/ product code
		 * Mail: Product, Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		if(!m_IsSOTrx){
			int TDSCount=0;
			int VDSCount=0;
			boolean TDSexempted=getTDSexempted();
			boolean TDSIncluding=getTDSIncluding();
			boolean TDSexcluding=getTDSexcluding();
			if(TDSIncluding){

				TDSCount++;
			}
			if(TDSexcluding){

				TDSCount++;
			}
			if(TDSCount==1){
				if (getM_Product_ID() != 0){
					boolean isTDS=findProductTDS(getM_Product_ID());
					if(!isTDS){
						MProduct m_prod =  MProduct.get (getCtx(), getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
								+ " Line: "+getLine()));
						return false;
					}
				}
			}
			if(TDSexempted){
				TDSCount++;
			}

			if(TDSCount==0){
				log.saveError("", Msg.translate(getCtx(), "TDS Not Selected"));
				return false;
			}
			else if(TDSCount>1){
				log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
				return false;
			}

			boolean VDSexcluding=getVDSexcluding();
			boolean VDSexempted=getVDSexempted();
			boolean VDSIncluding=getVDSIncluding();
			if(VDSexcluding){
				VDSCount++;
			}
			if(VDSIncluding){
				VDSCount++;
			}
			if(VDSCount==1){
				if (getM_Product_ID() != 0){
					String VatRate=getVATRate();
					BigDecimal vatrate=Env.ZERO;
					try {
						vatrate=new BigDecimal(""+VatRate);
					}catch (Exception e) {
						log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
						return false;
					}
				}
			}
			if(VDSexempted){
				VDSCount++;
			}
			if(VDSCount==0){
				log.saveError("", Msg.translate(getCtx(), "VDS Not Selected"));
				return false;
			}
			else if(VDSCount>1){
				log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
				return false;
			}
		}
		/*
		 * if(m_IsSOTrx){ setTDSexempted(true); setVDSexempted(true); }
		 */
		//Rifat end
		//
		return super.beforeSave(newRecord);		
	}

	//
	public static final String COLUMNNAME_M_RequisitionLine_ID = "M_RequisitionLine_ID";

	/**
	 * Set Requisition Line.
	 * 
	 * @param M_RequisitionLine_ID Material Requisition Line
	 */
	public void setM_RequisitionLine_ID(int M_RequisitionLine_ID) {
		if (M_RequisitionLine_ID < 1)
			set_Value(COLUMNNAME_M_RequisitionLine_ID, null);
		else
			set_Value(COLUMNNAME_M_RequisitionLine_ID, Integer.valueOf(M_RequisitionLine_ID));
	}

	/**
	 * Get Requisition Line.
	 * 
	 * @return Material Requisition Line
	 */
	public int getM_RequisitionLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_RequisitionLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_DateRequired = "DateRequired";

	/**
	 * Set Date Required.
	 * 
	 * @param DateRequired Date when required
	 */
	public void setDateRequired(Timestamp DateRequired) {
		set_Value(COLUMNNAME_DateRequired, DateRequired);
	}

	/**
	 * Get Date Required.
	 * 
	 * @return Date when required
	 */
	public Timestamp getDateRequired() {
		return (Timestamp) get_Value(COLUMNNAME_DateRequired);
	}

	//
	public static final String COLUMNNAME_T_ProformaInvoiceLine_ID = "T_ProformaInvoiceLine_ID";

	/**
	 * Set T_ProformaInvoiceLine.
	 * 
	 * @param T_ProformaInvoiceLine_ID T_ProformaInvoiceLine
	 */
	public void setT_ProformaInvoiceLine_ID(int T_ProformaInvoiceLine_ID) {
		if (T_ProformaInvoiceLine_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_ProformaInvoiceLine_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_ProformaInvoiceLine_ID, Integer.valueOf(T_ProformaInvoiceLine_ID));
	}

	/**
	 * Get T_ProformaInvoiceLine.
	 * 
	 * @return T_ProformaInvoiceLine
	 */
	public int getT_ProformaInvoiceLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_ProformaInvoiceLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	//

	public static final String COLUMNNAME_C_RfQResponse_ID = "C_RfQResponse_ID";

	public void setC_RfQResponse_ID(int C_RfQResponse_ID) {
		if (C_RfQResponse_ID < 1)
			set_ValueNoCheck(COLUMNNAME_C_RfQResponse_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_C_RfQResponse_ID, Integer.valueOf(C_RfQResponse_ID));
	}

	/**
	 * Get RfQ Response.
	 * 
	 * @return Request for Quotation Response from a potential Vendor
	 */
	public int getC_RfQResponse_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_RfQResponse_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_A_QTY_Original = "A_QTY_Original";
	public void setA_QTY_Original(BigDecimal A_QTY_Original) {
		set_Value(COLUMNNAME_A_QTY_Original, A_QTY_Original);
	}
	public BigDecimal getA_QTY_Original() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_A_QTY_Original);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//
	String errMsg = ""; //--2025-09-24 new
	public String getProcessMsg() {
		// TODO Auto-generated method stub
		return errMsg; //--2025-09-24 new
	}
	/**
	 * Rifat added 12 jun 2022
	 * TDS/VDS for Service/ product code
	 * Mail: Product, Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	/** Column name IsTariffRate */
    public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";

	/** Column name VATRate */
    public static final String COLUMNNAME_VATRate = "VATRate";

	public static final String COLUMNNAME_TDSexempted = "TDSexempted";
	/** Column name TDSIncluding */
    public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";
	
    public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";
	
    public static final String COLUMNNAME_VDSexempted = "VDSexempted";
	
    public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";
	
    public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";
    
    public static final String COLUMNNAME_TaxAmt = "TaxAmt";
	
	public void setVATRate (String VATRate)
	{

		set_Value (COLUMNNAME_VATRate, VATRate);
	}

	/** Get VAT Rate.
		@return VAT Rate	  */

	public String getVATRate ()
	{
		return (String)get_Value(COLUMNNAME_VATRate);
	}
	/** Set Is Tariff Rate.
		@param IsTariffRate Is Tariff Rate	  */
	public void setIsTariffRate (boolean IsTariffRate)
	{
		set_Value (COLUMNNAME_IsTariffRate, Boolean.valueOf(IsTariffRate));
	}

	/** Get Is Tariff Rate.
		@return Is Tariff Rate	  */

	public boolean isTariffRate ()
	{
		Object oo = get_Value(COLUMNNAME_IsTariffRate);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexempted (boolean TDSexempted)
	{
		set_ValueNoCheck (COLUMNNAME_TDSexempted, Boolean.valueOf(TDSexempted));
	}

	public boolean getTDSexempted ()
	{
		Object oo = get_Value(COLUMNNAME_TDSexempted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSIncluding (boolean TDSIncluding)
	{
		set_ValueNoCheck (COLUMNNAME_TDSIncluding, Boolean.valueOf(TDSIncluding));
	}

	public boolean getTDSIncluding ()
	{
		Object oo = get_Value(COLUMNNAME_TDSIncluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexcluding (boolean TDSexcluding)
	{
		set_ValueNoCheck (COLUMNNAME_TDSexcluding, Boolean.valueOf(TDSexcluding));
	}

	public boolean getTDSexcluding ()
	{
		Object oo = get_Value(COLUMNNAME_TDSexcluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexempted (boolean VDSexempted)
	{
		set_ValueNoCheck (COLUMNNAME_VDSexempted, Boolean.valueOf(VDSexempted));
	}

	public boolean getVDSexempted ()
	{
		Object oo = get_Value(COLUMNNAME_VDSexempted);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSIncluding (boolean VDSIncluding)
	{
		set_ValueNoCheck (COLUMNNAME_VDSIncluding, Boolean.valueOf(VDSIncluding));
	}

	public boolean getVDSIncluding ()
	{
		Object oo = get_Value(COLUMNNAME_VDSIncluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexcluding (boolean VDSexcluding)
	{
		set_ValueNoCheck (COLUMNNAME_VDSexcluding, Boolean.valueOf(VDSexcluding));
	}

	public boolean getVDSexcluding ()
	{
		Object oo = get_Value(COLUMNNAME_VDSexcluding);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	

	public static final String COLUMNNAME_calculatedVAT_Amt = "calculatedVAT_Amt";
	public void setcalculatedVAT_Amt(BigDecimal calculatedVAT_Amt) {
		set_Value(COLUMNNAME_calculatedVAT_Amt, calculatedVAT_Amt);
	}

	public BigDecimal getcalculatedVAT_Amt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_calculatedVAT_Amt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public static final String COLUMNNAME_VatAmt = "VatAmt";

	public void setVatAmt(BigDecimal VatAmt) {
		set_Value(COLUMNNAME_VatAmt, VatAmt);
	}

	public BigDecimal getVatAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_VatAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	public void setTaxAmt (BigDecimal TaxAmt)
	{
		set_Value (COLUMNNAME_TaxAmt, TaxAmt);
	}

	/** Get Tax Amount.
		@return Tax Amount for a document
	  */
	public BigDecimal getTaxAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	protected boolean findProductTDS(int M_Product_ID){

		boolean found=false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID=0;
		sql2.append(
				"select T_TDS_ID from t_tds_Product mp" +
				" where T_TDS_ID>1 and M_Product_ID="+M_Product_ID );
			try
			{
				PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
				ResultSet rs2 = pstmt2.executeQuery();
				if (rs2.next())
				{
					T_ProductTDS_ID=rs2.getInt(1);
				}
				rs2.close();
				pstmt2.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql2.toString(), e);
			}
			if(T_ProductTDS_ID>1){
				return true;
			}
		return found;
	}
	//Rifat End
	
	public static final String COLUMNNAME_SupplementaryDuty = "SupplementaryDuty";

	public BigDecimal getSupplementaryDuty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_SupplementaryDuty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	public void setSupplementaryDuty (BigDecimal SupplementaryDuty)
	{
		set_Value (COLUMNNAME_SupplementaryDuty, SupplementaryDuty);
	}
	
	public static final String COLUMNNAME_C_RfQLine_ID = "C_RfQLine_ID";
	public void setC_RfQLine_ID (int C_RfQLine_ID)
	{
		if (C_RfQLine_ID < 1)
			set_ValueNoCheck (COLUMNNAME_C_RfQLine_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_C_RfQLine_ID, Integer.valueOf(C_RfQLine_ID));
	}
 
	public int getC_RfQLine_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_RfQLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

}
