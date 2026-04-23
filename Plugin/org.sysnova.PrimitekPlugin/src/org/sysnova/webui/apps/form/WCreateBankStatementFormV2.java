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

/************************************************************************
 * 																		*
 * @work- This form is for creating summary invoice .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shanzida Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-11-2020								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBankStatement;
import org.compiere.model.MBankStatementLine;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRefList;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MRole;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MBPartner;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.model.MBankStatementExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

/*********************
 * 23 sept 2021 Payment And Bank Statement With Invoice
 * 
 * @author Ayesha
 */

public class WCreateBankStatementFormV2 extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCreateBankStatementFormV2.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[] BPList;
	Row LeaveColRow = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	private ArrayList m_selectionList = new ArrayList();

	ArrayList m_reqUOMList = new ArrayList();
	ArrayList m_reqProdList = new ArrayList();
	ArrayList m_reqQtyList = new ArrayList();
	ArrayList m_reqPriceList = new ArrayList();
	ArrayList m_orderLineList = new ArrayList();
	ArrayList amountList = new ArrayList();

	private String info = "";

	Trx trx = null;
	private WDateEditor dateField = new WDateEditor();

	// Label dateDocLabel=new Label("Requisition Date");
	// private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false,
	// true,null);

	Label dateInvoicedLabel = new Label("Invoiced Date");
	private WDateEditor dateInvoicedField = new WDateEditor("dateInvoiced", true, false, true, null);

	private Label orgLabel = new Label("Organization");
	private WEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label BPartnerLabel = new Label("Business Partner");
	private Listbox BPartnerField = new Listbox();
	// 10-11-2020
	private Label currencyLabel = new Label("Currency");
	private Listbox currencyField = new Listbox();
	int c_currency_id = 0;

	// 09-11-2020
	private Label docTypeLabel = new Label("Document Type");
	private Listbox docTypeField = new Listbox();
	int c_doctype_id = 0;

	private Label categoryTypeLabel = new Label("Category");
	private Listbox categoryTypeField = new Listbox();
	int M_Product_Category_ID = 0;

	private Label orderNoLabel = new Label("Order No");
	private WSearchEditor orderNoSearch = null;
	int C_Order_ID = 0;
	int C_Tax_ID = 0;

	private Label billNoLabel = new Label("Under Shipment");
	private Listbox billNoField = new Listbox();
	int t_inv_id = 0;

	private Label proformaInvLabel = new Label("Proforma Invoice");
	private Listbox proformaInvField = new Listbox();
	int T_PROFORMAINVOICE_ID = 0;

	private Label stpriceLabel = new Label("Price");
	private WNumberEditor stpriceField = new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice = new BigDecimal(0.0);

	// 09-11-2020

	private Label uomLabel = new Label("UOM");
	private Listbox uomField = new Listbox();
	int C_UOM_ID = 0;

	private Label prodLabel = new Label("Product");
	private Listbox productField = new Listbox();
	// private WSearchEditor productSearch = null;
	int M_Product_ID = 0;

	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField = new Listbox();
	int M_PriceList_ID = 0;

	private Label qtyLabel = new Label("Qty");
	private WNumberEditor qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");

	private int AD_Org_ID = 0;
	int C_BPartner_ID = 0;
	int m_priceList_ID = 0;
	int AD_Client_ID = 0;
	// int M_PriceList_Version_ID=0;

	// ================== ================

	private Label avlQtyLabel = new Label("Available Qty");
	private Label avlQtyField = new Label();

	// ===================by ayesha
	private Label paydocTypeLabel = new Label("Payment Document Type");
	private Listbox paydocTypeField = new Listbox();
	int pay_c_doctype_id = 0;

	Label datePayLabel = new Label("Statement Date*");
	private WDateEditor datePayField = new WDateEditor("datePay", true, false, true, null);

	private Label bankAccLabel = new Label("Bank/Cash*");
	private Listbox bankAccField = new Listbox();
	int C_Bank_Account_ID = 0;

	int ad_ref_List_ID = 0;
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();

	int C_Charge_ID = 0;
	private Label chargeLabel = new Label("Charge");
	private Listbox chargeField = new Listbox();

	int Bank_C_Doctype_ID = 0;
	private Button createLinesfrom = new Button();
	String selectedIDList = "";
	ArrayList savelist = new ArrayList();
	private ArrayList pAmtList = new ArrayList();
	private ArrayList cAmtList = new ArrayList();
	private ArrayList tAmtList = new ArrayList();

	private Label loginUserLabel = new Label("User");
	private Label loginUserNameLabel = new Label("");

	private Label BBLabel = new Label("Beginning Balance");
	private Label BeginningBalanceLabel = new Label("");

	private Label SDLabel = new Label("Statement Difference");
	private Label StatementDifferenceLabel = new Label("");

	private Label EBLabel = new Label("Ending Balance");
	private Label EndingBalanceLabel = new Label("");

	private Label BranchLabel = new Label("Branch");
	private Label BranchNameLabel = new Label("");

	int loginUser_ID = 0;
	BigDecimal statementDiffAmount = Env.ZERO;
	BigDecimal beginAmount = Env.ZERO;
	BigDecimal endAmount = Env.ZERO;

	DecimalFormat df = new DecimalFormat("#,###.##");

	Timestamp datetrx = null;
	// end

	//
	HashMap bankWiseMap = new HashMap();
	//

	public WCreateBankStatementFormV2() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			if (AD_Org_ID == 0) {
				String sms = "Don't Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			}

			createSelectionPanel();
			form.appendChild(grpSelectionPanel);

			Caption caption = new Caption("List");
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:55%;overflow:auto;position:absolute;width:99%");
			form.appendChild(grpSelectProd);

			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// 10-11-2020 c_order added by shanzida
		int AD_Column_ID = 2161;
		MLookup lookupOrder = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		orderNoSearch = new WSearchEditor("C_Order_ID", true, false, true, lookupOrder);
		orderNoSearch.addValueChangeListener(this);

		datePayField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		selectedIDList = "";
		df.setMinimumFractionDigits(2);

	}

	// getPriceList added by shanzida 29-10-2020
	int p_M_PriceList_ID = 0;

	private void getPriceLists() {

		p_M_PriceList_ID = 0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append("select * from  M_PriceList where  isActive='Y' and ad_client_id=" + AD_Client_ID);

		// System.out.println("getProductinfo
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				p_M_PriceList_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

	}

	// 12-11-2020
	private int getTaxLists(int AD_Org_ID) {

		int C_Tax_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MDocType dt = new MDocType(Env.getCtx(), c_doctype_id, null);
		String isSalesTax = "Y";
		if (dt.getDocBaseType().equals("API"))
			isSalesTax = "N";

		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("Select C_Tax_ID,name,rate from  C_Tax" + " where  issalestax='" + isSalesTax + "'"
				+ " AND AD_Client_ID=" + AD_Client_ID + " AND isActive='Y' AND AD_Org_ID = " + AD_Org_ID
				+ " order by C_Tax_ID");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Tax_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return C_Tax_ID;
	}

	private BigDecimal getPrice(int prod_id) {

		BigDecimal price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int pid = 0;
		String pval = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp dateinvoice = (Timestamp) dateInvoicedField.getValue();

		String sqlExt1 = "";

		sql = new StringBuffer("");

		sql.append(
				"select p.M_Product_ID,p.Value as pValue,mp.pricestd as pricelist,mp.pricelimit as pricelimit from M_ProductPrice mp "
						+ " INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where" + " p.M_Product_ID ="
						+ prod_id
						+ " AND  M_PriceList_Version_ID =(SELECT distinct M_PriceList_Version_ID from M_PriceList_Version where ad_client_id="
						+ AD_Client_ID + " and M_priceList_ID = " + p_M_PriceList_ID + " and validfrom = "
						+ "(Select max(validfrom) from M_PriceList_Version where isActive='Y' and M_priceList_ID = "
						+ p_M_PriceList_ID + " and validfrom <= (SELECT TO_TIMESTAMP('" + dateinvoice
						+ "', 'YY-MM-DD HH24:MI:SS.FF') FROM DUAL)))");

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				conf = true;
				pid = rs.getInt(1);
				pval = rs.getString(2);
				price = rs.getBigDecimal(3);
				if (pid != 0) {

					price = rs.getBigDecimal(3);
				}
			}

			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return price;
	}
//end 01-11-2020 getPrice(int prod_id) add by shanzida

	private void createSelectionPanel() {
		// Caption caption = new Caption("Invoice");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		// row1.setSpans("1,3,1,1,1,1");
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold");
		// row1.appendChild(orgField.getComponent());
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgFieldLabel.setValue(org.getName());
		row1.appendCellChild(orgFieldLabel, 2);

		loginUserLabel.setStyle("font-weight:bold");
		if (AD_User_ID == 0) {
			loginUserNameLabel.setValue("System");
		}
		if (AD_User_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);
			loginUserNameLabel.setValue("" + usr.getName());
		}
		row1.appendCellChild(loginUserLabel, 1);
		row1.appendCellChild(loginUserNameLabel, 2);

		datePayLabel.setStyle("font-weight: bold");
		row1.appendCellChild(datePayLabel, 1);
		row1.appendCellChild(datePayField.getComponent(), 2);

		createLinesfrom.setLabel("Create Lines From");
		row1.appendCellChild(createLinesfrom, 2);
		createLinesfrom.addActionListener(this);

		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
		getPriceLists();

		datetrx = null;
	}

	/**
	 * Get Array of getBPartners
	 * 
	 * @return BPartners
	 */
	private KeyNamePair[] getBPartners(String orgId) {
		String sql = "" + "SELECT C_BPartner_ID,Name  FROM  C_BPartner  " + "WHERE  isActive='Y' " // and //
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getBPartners

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + "and docbasetype in ('API','ARI') ORDER BY name";

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	// 10-11-2020 product category
	private KeyNamePair[] getCategoryType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "select m_product_category_id,name from m_product_category where ad_client_id=" + AD_Client_ID
				+ "and isactive='Y' order by name"; // 17 June 09

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getProduct(int m_product_category_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select 	distinct M_Product_ID,value||'-'||name as prodname " + " from M_Product mp "
				+ " Where mp.isActive='Y' and m_product_category_id=" + m_product_category_id + " and mp.ad_client_id="
				+ AD_Client_ID + " order by prodname ";

		return DB.getKeyNamePairs(sql, true);
	}

	// under shipment document no
	private KeyNamePair[] getBillNo(int C_Order_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "select tv.t_inv_id,tv.blno from t_inv tv join t_lc lc on (tv.t_lc_id=lc.t_lc_id)"
				+ " where tv.ad_client_id=" + AD_Client_ID + " and lc.isactive='Y' and lc.c_order_id=" + C_Order_ID
				+ " order by tv.blno";

		return DB.getKeyNamePairs(sql, true);
	}

	// Proforma Invoice
	private KeyNamePair[] getProformaInv(int C_BPartner_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// int C_Order_ID=Env.getC_Order_ID(Env.getCtx());//mm
		String sql = "" + "select T_PROFORMAINVOICE_ID,pi_no from T_PROFORMAINVOICE where ad_client_id=" + AD_Client_ID
				+ "and isactive='Y' and C_BPartner_ID=" + C_BPartner_ID + "order by pi_no";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getCurrency() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = ""
				+ "select c_currency_id,iso_code from c_currency where isactive='Y' and iso_code in ('BDT','EUR','USD')"
				+ "order by iso_code";

		return DB.getKeyNamePairs(sql, true);
	}

	// 10-11-220
	private KeyNamePair[] getPriceList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT M_PriceList_ID,name  FROM  M_PriceList  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " ORDER BY name"; // and isSoPriceList='N'

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getPriorityList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT AD_Ref_List_ID,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";

		return DB.getKeyNamePairs(sql, true);

	}

	private KeyNamePair[] getUOM(int M_Product_ID) {
		String sql = " Select C_UOM_ID,UOMSymbol from C_UOM where" + " ( " + " EXISTS ( "
		/* UOM is a default UOM and no product selected */
				+ " SELECT * FROM C_UOM uu WHERE C_UOM.C_UOM_ID=uu.C_UOM_ID AND IsActive ='Y' AND IsDefault='Y' AND "
				+ M_Product_ID + "=0) " + " OR EXISTS ( "
				/* UOM is the products UOM */
				+ " SELECT * FROM M_Product p WHERE C_UOM.C_UOM_ID=p.C_UOM_ID AND p.M_Product_ID=" + M_Product_ID + ") "
				+ " OR EXISTS ( "
				/*
				 * For the products UOM there is a conversion that is explicitly bound to the
				 * product
				 */
				+ " SELECT * FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND p.M_PRODUCT_ID=c.M_Product_ID AND c.IsActive ='Y' ) "
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID=" + M_Product_ID + " ) " + " OR EXISTS ( "
				/*
				 * For the products UOM there is a conversion that is not bound to any product
				 * explicitly
				 */
				+ " SELECT * "
				+ " FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND c.M_Product_ID IS NULL AND c.IsActive ='Y' )"
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID=" + M_Product_ID + ")"
				+ ") order by UOMSymbol ";
		return DB.getKeyNamePairs(sql, true);

	} // getDiscountCategory

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
			}

		} else if (((String) name).equals("payAmt")) {
			// ===================
			if (pAmtList.contains(source)) {
				int loc = pAmtList.indexOf(source);
				BigDecimal statementAmount = Env.ZERO;

				if (value != null) {
					statementAmount = (BigDecimal) value;
				}
				//
 				BigDecimal transactionAmt = Env.ZERO;
				WNumberEditor chargeAmtfield = (WNumberEditor) cAmtList.get(loc);
				WNumberEditor transactionamtfield = (WNumberEditor) tAmtList.get(loc);
				if (transactionamtfield.getValue() != null) {
					transactionAmt = (BigDecimal) transactionamtfield.getValue();
				}
				/*
				if (chargeAmtfield.getValue() != null) {
					chargeAmt = (BigDecimal) chargeAmtfield.getValue();
				}
				*/
				//
				BigDecimal chargeAmt  = statementAmount.subtract(transactionAmt);
				chargeAmtfield.setValue(chargeAmt);
				//
				//BigDecimal transactionAmt = statementAmount.add(chargeAmt.negate());				
				//transactionamtfield.setValue(transactionAmt);
			}
		} else if (cAmtList.contains(source)) {
			int loc = cAmtList.indexOf(source);
			WNumberEditor chargeAmtfield = (WNumberEditor) cAmtList.get(loc);
			//
			BigDecimal chargeAmt = Env.ZERO;
			if (chargeAmtfield.getValue() != null) {
				chargeAmt = (BigDecimal) chargeAmtfield.getValue();
			}
			//
			BigDecimal statementAmount = Env.ZERO;
			WNumberEditor statementAmtfield = (WNumberEditor) pAmtList.get(loc);
			if (statementAmtfield.getValue() != null) {
				statementAmount = (BigDecimal) statementAmtfield.getValue();
			}
			//
			BigDecimal transactionAmt = statementAmount.add(chargeAmt.negate());
			WNumberEditor transactionamtfield = (WNumberEditor) tAmtList.get(loc);
			transactionamtfield.setValue(transactionAmt);
			//
		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == createLinesfrom) {

			if (C_Bank_Account_ID <= 0) {

				// FDialog.error(m_WindowNo, form, "Error", "Please Select Bank.");
				// return;
			}
			if (savelist.size() == 1) {

				// FDialog.error(m_WindowNo, form, "Error", "Record Already Exist. ");
				// return;
			}

			Timestamp fileterdate = (Timestamp) datePayField.getValue();
			if (fileterdate == null) {
				FDialog.error(m_WindowNo, form, "Error", "Select Statement Date");
				return;
			}

			WCreateLinesFromPaymentV2 ss = new WCreateLinesFromPaymentV2(m_WindowNo, C_Bank_Account_ID, selectedIDList,
					datetrx, fileterdate, AD_Org_ID);

			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {

					if (ss.getList() != null && ss.getList().size() > 0) {
						for (int i = 0; i < ss.getList().size(); i++) {
							Vector line = (Vector) ss.getList().get(i);
							savelist.add(line);
						}

						// ==========show entry
						addReqList();
						for (int j = 0; j < savelist.size(); j++) {
							Vector pline = (Vector) savelist.get(j);
							addDisplayPayment(j, pline);

							KeyNamePair pp = (KeyNamePair) pline.get(2);
							selectedIDList = selectedIDList + pp.getKey() + ",";

							if (datetrx == null) {
								WDateEditor datefield = (WDateEditor) pline.get(1);
								Timestamp date = (Timestamp) datefield.getValue();
								datetrx = date;
							}
						}
						// StatementDifferenceLabel.setValue(""+df.format(statementDiffAmount));
						// endAmount= beginAmount.add(statementDiffAmount);
						// EndingBalanceLabel.setValue(""+df.format(endAmount));
						// ===================
					}
					System.out.println(selectedIDList);
				}
			});
		} else if (source == bankAccField) {

			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_Bank_Account_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_Bank_Account_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			clearAllBank();

			if (C_Bank_Account_ID > 0) {
				MBankAccount ba = MBankAccount.get(Env.getCtx(), C_Bank_Account_ID);
				if (ba.getBBAN() != null) {
					BranchNameLabel.setValue("" + ba.getBBAN());
				} else {
					BranchNameLabel.setValue("");
				}
				beginAmount = ba.getCurrentBalance();
				endAmount = beginAmount.add(statementDiffAmount);
				BeginningBalanceLabel.setValue("" + df.format(beginAmount));
				EndingBalanceLabel.setValue("" + df.format(endAmount));
			}
		}
		// end
		else if (source == uomField) {

		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	private int getAPPayID() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int c_doc_ID = 0;
		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + "and docbasetype in ('APP') ORDER BY name";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_doc_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return c_doc_ID;

	}

	private int getARPayID() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int c_doc_ID = 0;
		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + "and docbasetype in ('ARR') ORDER BY name";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				c_doc_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return c_doc_ID;

	}

	public void addReqList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}

		if (m_reqUOMList.size() != 0) {
			m_reqUOMList.clear();
		}
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		m_orderLineList.clear();
		m_reqProdList.clear();
		m_reqUOMList.clear();
		m_reqQtyList.clear();
		m_reqPriceList.clear();

		pAmtList.clear();
		cAmtList.clear();
		tAmtList.clear();

		statementDiffAmount = Env.ZERO;
		selectedIDList = "";

		bankWiseMap.clear();

		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t);

		t = new Label("Payment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Statement Line Date");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Payment Amount");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t,2);

		t = new Label("Statement Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Transaction Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Charge");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 3);

		t = new Label("Charge Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		// 01-11-2020
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");
		EmpListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);
	}

	private void addDisplayPayment(int sl, Vector line) {
		KeyNamePair pp = (KeyNamePair) line.get(2);
		KeyNamePair cc = (KeyNamePair) line.get(3);
		BigDecimal ConvAmt = (BigDecimal) line.get(5);
		String bp = line.get(6) + "";

		WDateEditor datefield = (WDateEditor) line.get(1);
		Timestamp date = (Timestamp) datefield.getValue();

		WNumberEditor statementAmtfield = (WNumberEditor) line.get(4);
		BigDecimal PayAmt = (BigDecimal) statementAmtfield.getValue();

		BigDecimal mainPayAmt = (BigDecimal) line.get(11);

		// Listbox chargefield= (Listbox)line.get(7);
		WTableDirEditor chargeField = (WTableDirEditor) line.get(7);
		WNumberEditor transactionAmtfield = (WNumberEditor) line.get(8);
		WNumberEditor cAmtfield = (WNumberEditor) line.get(9);

		int C_Payment_ID = (Integer) pp.getKey();
		MPayment payment = new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());

		productRow = productRows.newRow();

		if (sl % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		/*
		 * Checkbox cb = new Checkbox(); cb.setSelected(false); cb.setEnabled(true);
		 */
		Checkbox cb = (Checkbox) line.get(10);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb);

		String aa = "";

		aa = "" + pp.getName();
		productRow.appendCellChild(new Label(aa), 2);

		if (bp != null && !bp.equals("null") && !bp.isEmpty())
			aa = "" + bp;
		else
			aa = "";
		productRow.appendCellChild(new Label(aa), 2);

		//
		if (payment.getC_BankAccount_ID() > 0) {
			MBankAccount acct = new MBankAccount(Env.getCtx(), payment.getC_BankAccount_ID(), null);
			aa = "" + acct.getBank().getName() + " (" + acct.get_ValueAsString("Name") + ")";
		} else
			aa = "";
		productRow.appendCellChild(new Label(aa), 2);

		// aa=""+date;
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		String text = dateFormat.format(date);
		aa = text;
		productRow.appendCellChild(new Label(aa), 2);

		productRow.appendCellChild(statementAmtfield.getComponent(), 2);
		statementAmtfield.addValueChangeListener(this);
		pAmtList.add(statementAmtfield);

		transactionAmtfield.setValue(PayAmt);
		productRow.appendCellChild(transactionAmtfield.getComponent(), 2);
		transactionAmtfield.setReadWrite(false);
		tAmtList.add(transactionAmtfield);

		chargeField.addValueChangeListener(this);
		chargeField.setReadWrite(true);
		productRow.appendCellChild(chargeField.getComponent(), 3);

		productRow.appendCellChild(cAmtfield.getComponent(), 2);
		cAmtfield.setReadWrite(false);
		cAmtfield.addValueChangeListener(this);
		cAmtList.add(cAmtfield);

	}

	private void isCheck() {
		Bank_C_Doctype_ID = 0;
		if (datePayField.getValue() == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Statement Date.");
			return;
		}
		if (C_Bank_Account_ID <= 0) {
			// FDialog.error(m_WindowNo, form, "Error", "Please Select Bank.");
			// return;
		}

		Bank_C_Doctype_ID = getBankDoctype_ID();
		if (Bank_C_Doctype_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "bank Doctype not found.");
			return;
		}

		if (AD_Org_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Select Org.");
			return;
		}
		// HEAD OFFICE
		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		if (!org.getName().toLowerCase().equals("head office")) {
			FDialog.error(m_WindowNo, form, "Error", "Org should be HEAD OFFICE");
			return;
		}

		String givenMovementList_msg = "<b><font size=1>Confirm Bank Statement.</font></b>";
		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Payment</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Bank Acount</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Business Partner</font></td>"
				+ "<td BGCOLOR='#33ccff'><font size=1>Statement Line Date</font></td>"
				+ "<td BGCOLOR='#33ccff'><font size=1>Statement amount</font></td>" + "</tr>";

		Timestamp datetrx = null;
		boolean isselected = false;

		bankWiseMap.clear();

		for (int i = 0; i < m_selectionList.size(); i++) {

			if (isSelectionSelected(m_selectionList.get(i))) {
				isselected = true;
				Vector line = (Vector) savelist.get(i);
				KeyNamePair pp = (KeyNamePair) line.get(2);
				KeyNamePair cc = (KeyNamePair) line.get(3);
				BigDecimal ConvAmt = (BigDecimal) line.get(5);
				String bp = line.get(6) + "";
				WDateEditor datefield = (WDateEditor) line.get(1);
				Timestamp date = (Timestamp) datefield.getValue();
				int C_Payment_ID = (Integer) pp.getKey();
				MPayment payment = new MPayment(Env.getCtx(), C_Payment_ID, null);

				if (datetrx == null) {
					datetrx = date;
				} else {
					if (!datetrx.equals(date)) {
						// FDialog.error(m_WindowNo, form, "Error", "Please Select Payment of Same
						// Date.");
						// return;
					}
				}

				WNumberEditor PayAmtfield = (WNumberEditor) line.get(4);
				BigDecimal statementAmt = (BigDecimal) PayAmtfield.getValue();

				WTableDirEditor chargefield = (WTableDirEditor) line.get(7);
				WNumberEditor transactionAmtfield = (WNumberEditor) line.get(8);
				WNumberEditor chargeAmtfield = (WNumberEditor) line.get(9);

				BigDecimal chargeAmt = Env.ZERO;

				if (chargeAmtfield.getValue() != null) {
					chargeAmt = (BigDecimal) chargeAmtfield.getValue();
					if (chargeAmt.signum() != 0) {
						try {
							if (chargefield.getValue().equals("null")) {

								FDialog.error(m_WindowNo, form, "Error",
										"Please select charge; Payment: " + payment.getDocumentNo());
								return;
							}
						} catch (Exception e) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please select charge; Payment: " + payment.getDocumentNo());
							return;
						}

						int c_ID = Integer.valueOf(chargefield.getValue() + "").intValue();
						if (c_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please select charge; Payment: " + payment.getDocumentNo());
							return;
						}
					}
				}
				//
				BigDecimal transactionAmt = Env.ZERO;
				if (transactionAmtfield.getValue() != null) {
					transactionAmt = (BigDecimal) chargeAmtfield.getValue();
				}

				if (payment.getC_DocType().equals("AP Payment")) {
					if (statementAmt.signum() > 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"" + "Statement Amount should be negative for AP Payment: " + payment.getDocumentNo());
						return;
					}

					if (chargeAmt.signum() > 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"" + "Charge Amount should be negative for AP Payment: " + payment.getDocumentNo());
						return;
					}

					if (transactionAmt.signum() > 0) {
						FDialog.error(m_WindowNo, form, "Error", ""
								+ "Transaction Amount should be negative for AP Payment: " + payment.getDocumentNo());
						return;
					}
				}
				//

				DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
				String date_text = dateFormat.format(date);

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>" + pp.getName()
						+ "</font></td>" + "<td><font size=-2>" + bp + "</font></td>" + "<td><font size=-2>"
						+ payment.getC_BankAccount().getName() + "</font></td>" + "<td><font size=-2>" + date_text
						+ "</font></td>" + "<td><font size=-2>" + statementAmt + "</font></td>" + "</tr>";

				//
				line.add(isSelectionSelected(m_selectionList));
				//
				if (payment.getC_BankAccount_ID() > 0) {
					if (bankWiseMap.containsKey(payment.getC_BankAccount_ID())) {
						ArrayList pline = (ArrayList) bankWiseMap.get(payment.getC_BankAccount_ID());
						pline.add(line);
						bankWiseMap.put(payment.getC_BankAccount_ID(), pline);
					} else {
						ArrayList pline = new ArrayList();
						pline.add(line);
						bankWiseMap.put(payment.getC_BankAccount_ID(), pline);
					}
				}
				//
			}
		}
		if (!isselected) {
			FDialog.error(m_WindowNo, form, "Error", "No record selected.");
			return;
		}

		givenMovementList_msg = givenMovementList_msg + "</table>";
		givenMovementList_msg = givenMovementList_msg + "<table>";

		try {
			FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							// TODO: handle exception
						}
					}
				}
			});
		} catch (Exception e1) {
			// TODO: handle exception
		}
	}

	private int getBankDoctype_ID() {

		int doc_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT C_DocType_ID FROM C_DocType WHERE C_DocType.DocBaseType = 'CMB' " + "AND AD_Client_ID ="
				+ AD_Client_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				doc_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return doc_ID;

	}

	private void cmd_save() {

		info = "";
		Timestamp statementDate = (Timestamp) datePayField.getValue();
		boolean isCommit = true;
		Savepoint sp1 = null;

		try {
			trx = Trx.get(Trx.createTrxName("WCreateBankStatementFormV2"), true);
			System.out.println("WCreateBankStatementFormV2.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//

				C_Bank_Account_ID = 0;
				Set entries = bankWiseMap.entrySet();
				Iterator it = entries.iterator();
				while (it.hasNext()) {
					Map.Entry entry = (Map.Entry) it.next();
					C_Bank_Account_ID = (Integer) entry.getKey();
					ArrayList payList = (ArrayList) entry.getValue();
					//
					int line = 0;

					MBankStatementExt from = new MBankStatementExt(Env.getCtx(), 0, get_TrxName());
					from.setStatementDate(statementDate); // @Date@
					from.setDocAction(from.DOCACTION_Complete); // CO
					from.setDocStatus(from.DOCSTATUS_Drafted); // DR
					from.setC_DocType_ID(Bank_C_Doctype_ID);
					from.setBeginningBalance(Env.ZERO);
					from.setStatementDifference(Env.ZERO);
					from.setEndingBalance(Env.ZERO);
					from.setIsApproved(false); // N
					from.setIsManual(true); // Y
					from.setPosted(false); // N
					from.setProcessed(false);
					from.setC_BankAccount_ID(C_Bank_Account_ID);
					from.setName(from.getStatementDate().toString());
					from.setDateAcct(statementDate);

					if (!from.save()) {
						isCommit = false;
						info = info + "Bank Statment not saved;";

					} else {

						for (int i = 0; i < payList.size() && isCommit; i++) {

							Vector pline = (Vector) payList.get(i);

							KeyNamePair pp = (KeyNamePair) pline.get(2);
							int C_Payment_ID = (Integer) pp.getKey();
							KeyNamePair cc = (KeyNamePair) pline.get(3);
							BigDecimal ConvAmt = (BigDecimal) pline.get(5);
							String bp = pline.get(6) + "";
							WDateEditor datefield = (WDateEditor) pline.get(1);
							Timestamp date = (Timestamp) datefield.getValue();
							WTableDirEditor chargefield = (WTableDirEditor) pline.get(7);

							WNumberEditor PayAmtfield = (WNumberEditor) pline.get(4);
							BigDecimal statementAmt = (BigDecimal) PayAmtfield.getValue();
							//
							WNumberEditor chargeAmtfield = (WNumberEditor) pline.get(9);
							BigDecimal chargeAmt = Env.ZERO;
							if (chargeAmtfield.getValue() != null) {
								chargeAmt = (BigDecimal) chargeAmtfield.getValue();
							}
							//
							WNumberEditor transactionAmtfield = (WNumberEditor) pline.get(8);
							BigDecimal transactionAmt = Env.ZERO;
							if (transactionAmtfield.getValue() != null) {
								transactionAmt = (BigDecimal) transactionAmtfield.getValue();
							}

							/*
							 * checking other bankstatement line in Trx
							 */
							MPayment pay = new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());

							String sql = "Select coalesce(C_Payment_ID,0) " + "	from C_BankStatementLine"
									+ "	 where C_Payment_ID = " + C_Payment_ID + " and C_BankStatement_ID != "
									+ from.get_ID();
							int exist_rec_ID = DB.getSQLValue(get_TrxName(), sql);
							if (exist_rec_ID > 0) {
								isCommit = false;
								info = info + " Payment: " + pay.getDocumentNo() + " already used by Another User.\n";
							}

							// end

							if (isCommit) {
								MBankStatementLine toLine = new MBankStatementLine(from);
								toLine.setPayment(pay);
								toLine.setStmtAmt(statementAmt);
								toLine.setTrxAmt(transactionAmt);
								if (chargefield.getValue() != null) {
									int c_ID = Integer.valueOf(chargefield.getValue() + "").intValue();
									toLine.setChargeAmt(chargeAmt);
									toLine.setC_Charge_ID(c_ID);
								}
								//
								if (!toLine.save()) {
									isCommit = false;
									info = info + "Bank Statment Line not saved;";
								} else {
									line++;
								}
							}
						}
					}

					// ====complete
					if (isCommit && from != null && line > 0) {

						boolean isprocessed = from.processIt(from.DOCACTION_Complete);

						if (isprocessed == false) {
							isCommit = false;
							info = info + "Bank Statment not completed; " + from.getProcessMsg() + "\n";

						} else {
							if (!from.save()) {
								isCommit = false;
								info = info + "Bank Statment not completed; " + from.getProcessMsg() + "\n";

							} else {
								// cnt++;
								info = info + "\nBank Statement: " + from.getDocumentNo();
							}
						}
					}

					//
				}

				C_Bank_Account_ID = 0;

				/////////////////////////////////////////////////////////////////////////////////////////////////

				// isCommit
				if (isCommit == true) {
					trx.commit();
					// info = "Save Successfully. Invoice No : "+invNo;
					FDialog.info(m_WindowNo, form, "Message", info);
					// SessionManager.getAppDesktop().closeActiveWindow();
					clearAll();
				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + " Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	/*
	 * private int getSupervisor_ID(){ int supervisor_ID=0; String sql =
	 * "SELECT supervisor_ID FROM T_DocWiseSupervisor " +
	 * " WHERE AD_User_ID= "+AD_User_ID + " AND C_Doctype_ID="+c_doctype_id; try {
	 * PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
	 * ResultSet rs = pstmt.executeQuery(); while (rs.next()) {
	 * supervisor_ID=rs.getInt(1); } rs.close(); pstmt.close(); } catch
	 * (SQLException e) { log.log(Level.SEVERE, sql.toString(), e); }
	 * 
	 * return supervisor_ID; }
	 */

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Requisition' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_Process_ID;
	}

	private int getAD_WorkFlow_ID() {
		int AD_WorkFlow_ID = 0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Requisition' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_WorkFlow_ID;
	}

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {

				int loc = m_selectionList.indexOf(source);
				WNumberEditor pamtfield = (WNumberEditor) pAmtList.get(loc);
				pamtfield.setReadWrite(true);

				WNumberEditor camtfield = (WNumberEditor) cAmtList.get(loc);
				camtfield.setReadWrite(true);
			}
			statementDiffAmount = Env.ZERO;
			for (int j = 0; j < savelist.size(); j++) {
				if (isSelectionSelected(m_selectionList.get(j))) {
					Vector pline = (Vector) savelist.get(j);
					WNumberEditor PayAmtfield = (WNumberEditor) pline.get(4);
					BigDecimal PayAmt = (BigDecimal) PayAmtfield.getValue();
					statementDiffAmount = statementDiffAmount.add(PayAmt);
				}
			}
			StatementDifferenceLabel.setValue("" + df.format(statementDiffAmount));
			endAmount = beginAmount.add(statementDiffAmount);
			EndingBalanceLabel.setValue("" + df.format(endAmount));
		}
	}

	private void clearAll() {
		// datePayField.setValue(null);
		C_Bank_Account_ID = 0;
		bankAccField.setValue(null);
		savelist.clear();
		selectedIDList = "";
		BeginningBalanceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		StatementDifferenceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		EndingBalanceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		beginAmount = Env.ZERO;
		statementDiffAmount = Env.ZERO;
		endAmount = Env.ZERO;
		BranchNameLabel.setValue("");
		addReqList();

	}

	private void clearAllBank() {

		savelist.clear();
		selectedIDList = "";
		BeginningBalanceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		StatementDifferenceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		EndingBalanceLabel.setValue("" + Env.ZERO.setScale(2, BigDecimal.ROUND_HALF_UP));
		beginAmount = Env.ZERO;
		statementDiffAmount = Env.ZERO;
		endAmount = Env.ZERO;
		BranchNameLabel.setValue("");
		addReqList();

	}

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	private String m_trxName = null;

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	// ======by ayesha

	private KeyNamePair[] getBankAcc() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,"
				// + " b.name||'-'||accountno as bankAcc "
				+ " ba.name  as bankAcc" + " from C_BankAccount ba " + " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id=" + AD_Client_ID + " and ba.AD_Org_ID=" + AD_Org_ID
				+ " and ba.isactive ='Y' and b.isactive ='Y' "
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getPayDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + "and docbasetype in ('APP','ARR') ORDER BY name";

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}

	private KeyNamePair[] getRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' ";
		// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
		// + " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getCharge() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_Charge_ID,c.name " + " from C_Charge c "
		// + " JOIN C_ChargeType ct ON (ct.C_ChargeType_ID = c.C_ChargeType_ID) "
				+ " where "// lower(ct.name) like '%advance%' "
				// + " and "
				+ "c.ad_client_id=" + AD_Client_ID + " order by c.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	// end
}
