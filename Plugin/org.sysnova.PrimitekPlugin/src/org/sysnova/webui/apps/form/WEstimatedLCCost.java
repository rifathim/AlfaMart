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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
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
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBankStatement;
import org.compiere.model.MBankStatementLine;
import org.compiere.model.MCharge;
import org.compiere.model.MClient;
import org.compiere.model.MConversionRate;
import org.compiere.model.MCostElement;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInOut;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLandedCost;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRefList;
import org.compiere.model.MInvoice;
//import org.compiere.model.MTInv;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLandedCost;
import org.compiere.model.MRole;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.X_C_ElementValue;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.model.MOrderLandedCostExt;
import org.sysnova.model.X_T_LetterOfCredit;
import org.compiere.model.MBPartner;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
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

public class WEstimatedLCCost extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WEstimatedLCCost.class);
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

	Label dateInvoicedLabel = new Label("Invoice Date");
	private WDateEditor dateInvoicedField = new WDateEditor("dateInvoiced", true, false, true, null);

	private Label orgLabel = new Label("Organization"); // Organization
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label BPartnerLabel = new Label("Business Partner");
//	private Listbox BPartnerField = new Listbox();
	// 10-11-2020
	private Label currencyLabel = new Label("Currency");
	private Listbox currencyField = new Listbox();
	int c_currency_id = 0;

	// 09-11-2020
	private Label docTypeLabel = new Label("Document Type");
	private Listbox docTypeField = new Listbox();
	int c_doctype_id = 0;

	private Label stpriceLabel = new Label("Value");
	private WNumberEditor stpriceField = new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice = new BigDecimal(0.0);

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

	Label datePayLabel = new Label("Payment Date");
	private WDateEditor datePayField = new WDateEditor("datePay", true, false, true, null);

	private Label bankAccLabel = new Label("Account");
	private Listbox bankAccField = new Listbox();
	int C_Bank_Account_ID = 0;

	int ad_ref_List_ID = 0;
	private Label instrumentLabel = new Label("Mode"); // Instr Type
	private Listbox instrumentField = new Listbox();

	int C_Charge_ID = 0;
	private Label chargeLabel = new Label("Charge");
	// private Listbox chargeField = new Listbox();
	ArrayList m_chargeList = new ArrayList();
	ArrayList m_vehicleList = new ArrayList();
	ArrayList m_locationList = new ArrayList();
	ArrayList m_deptList = new ArrayList();

	int Bank_C_Doctype_ID = 0;

	private Label LoanListLabel = new Label("Loan No");
	private Listbox LoanListField = new Listbox();
	int SY_Loan_ID = 0;
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	private Textbox descriptiont = new Textbox();

	private Label isProvisionLabel = new Label("Provision"); // Is Provision
	private Checkbox isProvisionfield = new Checkbox();

	private Label addressLabel = new Label("Address");
	private Label addressField = new Label();

	private Label LoanTypeListLabel = new Label("Loan Type");
	private Listbox LoanTypeListField = new Listbox();
	int T_LoanType_ID = 0;

	private Label SubLoanTypeListLabel = new Label("Sub Loan Type");
	private Listbox SubLoanTypeListField = new Listbox();
	int T_LoanSubType_ID = 0;

	private Label BranchLabel = new Label("Branch");
	private Label BranchNameLabel = new Label("");

	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	int C_BP_Group_ID = 0;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;

	int DD_Vehicle_ID = 0;
	private Label vehicleLabel = new Label("Vehicle");
	private Listbox vehicleField = new Listbox();

	int User2_ID = 0;
	private Label LocationLabel = new Label("Location");
	private Listbox LocationField = new Listbox();

	DecimalFormat df = new DecimalFormat("#,###.##");
	WTableDirEditor chargeField = null;
	private WTableDirEditor bpartnerSearch = null;
	private Label isCreditLabel = new Label("Is Credit");
	private Checkbox isCreditField = new Checkbox();
	ArrayList m_entryList = new ArrayList();
	ArrayList m_iscreditList = new ArrayList();
	ArrayList m_crList = new ArrayList();
	ArrayList m_drList = new ArrayList();
	
	private Label LCRefLabel = new Label("LC");
	private Listbox LCRefField = new Listbox();
	int LCRef_ID=0;
	
	private Label LCRetirementLabel = new Label("Retirement");
	private Checkbox LCRetirementField = new Checkbox();
			
	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID=0;
	
	private Label functionLabel = new Label("Department");
	private Listbox functionField =  new Listbox();
	int function_ID=0;
	
	private Label costDistLabel = new Label("Cost Distribution");
	private Listbox costDistField =  new Listbox();
	String costdist ="";
	int costDist_ref_ID=0;
	
	private Label ParentCostElementLabel = new Label("Parent Cost Element");
	private Listbox ParentCostElementField =  new Listbox();
	int Parentm_costelement_ID =0;
	
	private Label  CostElementLabel = new Label("Sub Cost Element");
	private Listbox CostElementField =  new Listbox();
	int  m_costelement_ID =0;
	
	private Label ReceiptLabel = new Label("Receipt");
	private Listbox ReceiptField =  new Listbox();
	int m_inout_ID =0;
	
	private Button addLintbtn= new Button("ADD");
	
	ArrayList m_segmentList = new ArrayList();
	ArrayList functionList = new ArrayList();
	ArrayList costdistList = new ArrayList();
	ArrayList costelementList = new ArrayList();
	ArrayList receiptList = new ArrayList();
	
	Panel productListPanel1 = new Panel();
	
	
	private Label chargeLabel1 = new Label("Charge");
	WTableDirEditor chargeField1 = null;
	
	private Label stpriceLabel1 = new Label("Value");
	private WNumberEditor stpriceField1 = new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	
	private Button addLintbtn1= new Button("ADD");
	
	private Label IsReceiptLabel = new Label("Is Receipt");
	private Checkbox IsReceiptField = new Checkbox();
	// end
	private Label POLabel = new Label("Purchase Order No");
	private WTableDirEditor POSearch = null;
	private int C_Order_ID = 0;
	//

	public WEstimatedLCCost() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			grpSelectionPanel.setStyle("height:16%;width:100%;top:0%; left:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
						
			Caption caption = new Caption("List");
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:65%;overflow:auto;position:absolute;width:99%;top:16%;");		
			form.appendChild(grpSelectProd);

			grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:99%;top:82%;");
			form.appendChild(grpTotal);
 
			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			
			if(isProvisionfield.isSelected()) {
 			}else {
 			}
			
			//showAllElementData();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	GeneralQueryCode gq = null;
	int AD_Column_ID = 0;
	int ref_ID = 0;
	KeyNamePair[] costDistKeyNamePair = null;
	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		gq = new GeneralQueryCode();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		 
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);

		MLookup chargeL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_Charge_ID", 200, false, "");
		chargeField = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
		chargeField.addValueChangeListener(this);
		chargeField.actionRefresh();
		
		chargeField1 = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
		chargeField1.addValueChangeListener(this);
		chargeField1.actionRefresh();

		Env.setContext(Env.getCtx(), form.getWindowNo(), "C_BP_Group_ID", 0);
		String validationcode = " C_BPartner.isActive='Y' "
				//+ " and C_BPartner.C_BP_Group_ID = @C_BP_Group_ID@ "
				+ "";
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0 /* 200175 C_BPartner Vendors */,
				false, validationcode);
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);
		//
		AD_Column_ID = gq.getColumnID("C_Order","C_Order_ID"); 
		validationcode = " C_Order.isActive='Y' and C_Order.IsSotrx = 'N' and C_Order.Docstatus not in ('CO','CL') "
				+ " and exists ( select 1 from c_doctype cd where cd.C_doctype_ID =C_Order.C_doctype_ID and lower(name) like '%foreign%' )"; // only foreign doc
 		MLookup  poL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID  ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_Order_ID", 0  ,
				false, validationcode);
		POSearch= new WTableDirEditor("C_Order_ID", true, false, true,poL);
		POSearch.addValueChangeListener(this);
		POSearch.actionRefresh();
		POSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		costDistKeyNamePair = getcostDist(); 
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
	Row crow1 = null;
	private void createSelectionPanel() {
		Caption caption = new Caption("Invoice");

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
 		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");

		row1.appendCellChild(orgLabel, 2);
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
  		orgField.setValue(AD_Org_ID);
		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgFieldLabel.setValue(org.getName());
 		row1.appendCellChild(orgField.getComponent(),3);
		orgField.setReadWrite(false);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		//
		row1.appendCellChild(POLabel, 2);
		POLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(POSearch.getComponent(),3);
		ZKUpdateUtil.setWidth(POSearch.getComponent(), "100%");
		//
		row1.appendCellChild(ParentCostElementLabel,2);
		ParentCostElementLabel.setStyle("font-weight:bold"); 
		ParentCostElementField.setRows(1);
		ParentCostElementField.setMold("select"); 
		ParentCostElementField.setName("type"); 
		KeyNamePair[] ListKeyNamePair2 = getParentCostElement(); 
		ZKUpdateUtil.setWidth(ParentCostElementField, "100%");
		for (int i = 0; i < ListKeyNamePair2.length; i++) {			 
			ParentCostElementField.appendItem(ListKeyNamePair2[i].getName(), ListKeyNamePair2[i]); 
		} 
		ParentCostElementField.setEnabled(true);
		ParentCostElementField.addActionListener(this); 
		row1.appendCellChild(ParentCostElementField,3);
		//
		row1.appendCellChild(CostElementLabel,2);
		CostElementLabel.setStyle("font-weight:bold"); 
		CostElementField.setRows(1);
		CostElementField.setMold("select"); 
		CostElementField.setName("type"); 
		ListKeyNamePair2 = getCostElement(Parentm_costelement_ID); 
		ZKUpdateUtil.setWidth(CostElementField, "100%");
		for (int i = 0; i < ListKeyNamePair2.length; i++) {
			 
			CostElementField.appendItem(ListKeyNamePair2[i].getName(), ListKeyNamePair2[i]); 
		} 
		CostElementField.setEnabled(true);
		CostElementField.addActionListener(this); 
		row1.appendCellChild(CostElementField,3);
		//
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
						
		//row1.appendCellChild(costDistLabel,2);
		costDistLabel.setStyle("font-weight:bold"); 
		costDistField.setRows(1);
		costDistField.setMold("select"); 
		costDistField.setName("type"); 
		
		ZKUpdateUtil.setWidth(costDistField, "100%");
		for (int i = 0; i < costDistKeyNamePair.length; i++) {
			 
			costDistField.appendItem(costDistKeyNamePair[i].getName(), costDistKeyNamePair[i]); 
		} 
		costDistField.setEnabled(true);
		costDistField.addActionListener(this); 
		//row1.appendCellChild(costDistField,3);
		//	
		Label Desc = new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold");
		row1.appendCellChild(Desc, 1);
		descriptiont.setMultiline(true);
		row1.appendCellChild(descriptiont, 14);
		descriptiont.setStyle("width:100%;height:100%;left:3%");
				
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
		getPriceLists();
		// M_PriceList_Version();
		 
	}

	private KeyNamePair[] getMR() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "  select distinct(m.M_InOut_ID), m.documentno "
				+ "from  M_InOut m  "
				+ " where  m.docstatus in ('CO', 'CL')  and m.isactive ='Y' "
				+ " and m.AD_Client_ID ="+AD_Client_ID
				+" and m.C_Order_ID in ("
				+ " select C_Order_ID from T_LetterOfCredit where T_LetterOfCredit_ID = "+LCRef_ID
				+ ")"
				+ " order by m.documentno ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getCostElement(int parentm_costelement_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq= "";
		if(parentm_costelement_ID > 0) {
			extq = extq+ " and lst.m_costelement_parent_id = "+parentm_costelement_ID+" ";
		}
		
		String sql = "SELECT lst.M_CostElement_ID,lst.name "
				+ " FROM M_CostElement lst"
				+ " WHERE  lst.isActive='Y' and AD_Client_ID="+AD_Client_ID
				+ " and not exists (select 1 from M_CostElement mce where mce.m_costelement_parent_id = lst.M_CostElement_ID) "
				+ " and lst.IsExclude ='N' "	
				+extq
				+ " order by lst.name "
				;	
					
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getParentCostElement() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT lst.M_CostElement_ID,lst.name "
				+ " FROM M_CostElement lst"
				+ " WHERE  lst.isActive='Y' and AD_Client_ID="+AD_Client_ID
				+ " and exists (select 1 from M_CostElement mce where mce.m_costelement_parent_id = lst.M_CostElement_ID)  "
				+ " and lst.IsExclude ='N' "
				+ " order by lst.name "
				;	
					
		return DB.getKeyNamePairs(sql, true);
	}

	
	private KeyNamePair[] getcostDist() {
		
		String sql = "SELECT lst.AD_Ref_List_ID,lst.name "
				+ " FROM AD_Ref_List lst"
				+ " join AD_Reference ref on(ref.AD_Reference_ID = lst.AD_Reference_ID) "
				+ " WHERE  lst.isActive='Y' "
				+ " and ref.name ='C_LandedCost Distribution' "
				+ " and lst.value in ('C','Q') "
				+ "order by  lst.name"
				;	
					
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getLocation() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}

	private KeyNamePair[] getDepartment() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_ElementValue_ID,c.name " + " from C_ElementValue c " + " where  c.ad_client_id="
				+ AD_Client_ID + " and isActive= 'Y' " + " AND IsSummary='N' "
				+ " AND C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element "
				+ " ase WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + " )" + " order by c.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	/**
	 * Get Array of getBPartners
	 * 
	 * @return BPartners
	 */
	private KeyNamePair[] getBPartners(String orgId) {
		String extq = "";
		if (C_BP_Group_ID > 0) {
			extq = extq + " and C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}

		String sql = "" + "SELECT C_BPartner_ID,Name  FROM  C_BPartner  " + "WHERE  isActive='Y' " + extq // and
																											// AD_Org_ID="+orgId
				+ " ORDER BY Name";
		//// System.out.println("sql"+sql);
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

	/*
	 * private KeyNamePair[] getLoanList() { int
	 * AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	 * 
	 * String sql = "" +"SELECT SY_Loan_ID,name  FROM  SY_Loan  " +
	 * " WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
	 * +" and AD_Org_ID = "+AD_Org_ID +" ORDER BY name"; //and isSoPriceList='N'
	 * 
	 * return DB.getKeyNamePairs(sql, true); }
	 */
	private KeyNamePair[] getLoanList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";
		if (T_LoanSubType_ID > 0) {
			extq = extq + " and T_LoanSubType_ID = " + T_LoanSubType_ID + " ";
		}
		String sql = "" + "SELECT SY_Loan_ID,name  FROM  SY_Loan  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " and T_LoanType_ID = " + T_LoanType_ID + extq + " and AD_Org_ID = " + AD_Org_ID
				+ " ORDER BY name"; // and isSoPriceList='N'

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getLoanTypeList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT T_LoanType_ID ,name  FROM  T_LoanType  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " ORDER BY name"; // and isSoPriceList='N'

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getLoanSubTypeList(int LoanType_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT T_LoanSubType_ID ,name  FROM  T_LoanSubType  "
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID + " and T_LoanType_ID = " + LoanType_ID
				+ " ORDER BY name"; // and isSoPriceList='N'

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
		
		if(source == POSearch) {
			C_Order_ID = 0;
			if (value != null) {
				C_Order_ID = Integer.parseInt(("" + value));
			}
			
			//show all element of system
			showAllElementData();
			//
		}
		addtotal();
	}

	private void showAllElementData() {
		getAllElementList();
		addReqList();
		
		for (int i =0; i<allElementList.size(); i++) {
			Vector line = (Vector) allElementList.get(i);			
			addDisplay(i, line);
		}		 		
	}

	ArrayList allElementList = new ArrayList();
	MOrderLandedCostExt lccost = null;
	private void getAllElementList() {
 		allElementList.clear();
 		lccost = null;
		String extq ="";
		if(Parentm_costelement_ID > 0) {
			extq = extq +" and mc.m_costelement_parent_id = "+Parentm_costelement_ID+" ";
		}
		if(m_costelement_ID > 0) {
			extq = extq +" and mc.m_costelement_ID = "+m_costelement_ID+" ";
		}
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "";
		try {
			sql = "select \n"
					+ "	mc.m_costelement_id , mc.name, mc.m_costelement_parent_id\n"
					+ "	, coalesce((select mc2.name from m_costelement mc2 where mc2.m_costelement_id = mc.m_costelement_parent_id),'') parentName\n"
					+ " ,coalesce ( (select coalesce(colc.C_OrderLandedCost_ID,0) from  C_OrderLandedCost colc where colc.C_Order_ID = "+C_Order_ID+" and colc.M_CostElement_ID = mc.m_costelement_id ),0)"
							+ " as C_OrderLandedCost_ID \n"
					+ " from m_costelement mc \n"
					+ " where  mc.ad_client_id = "+AD_Client_ID+"\n"
					+ "		and mc.isactive ='Y' "
					+ " and mc.name not in ('Average PO', 'Standard Costing' ) "
					+ " and mc.IsExclude ='N' "
					+ extq
					+ " ";

			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				lccost = null;
				Vector ln = new Vector();
				ln.add(rs.getInt(1)); // 0 m_costelement_id
				ln.add(rs.getString(2)); // 1 m_costelement name 
				ln.add(rs.getInt(3)); //2 m_costelement parent ID 
				ln.add(rs.getString(4)); //3 m_costelement parent name 
				lineDesc = new Textbox();
				ln.add(lineDesc); //4
				if(rs.getInt(5) > 0) {
					lccost = new MOrderLandedCostExt(Env.getCtx(), rs.getInt(5)  , get_TrxName());
				}
				costDistlistfield = new Listbox();
				addcostelementdata();
				ln.add(costDistlistfield); //5
				amtField  = new WNumberEditor("Amt", false, false, true, DisplayType.Amount, Msg.translate(Env.getCtx(), "Amt"));
				ln.add(amtField); //6
				ln.add(rs.getInt(5)); //7 C_OrderLandedCost_ID
				allElementList.add(ln);
				
				if(rs.getInt(5) > 0)
					amtField.setValue(lccost.getCost());
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e2) {
			log.log(Level.SEVERE, sql.toString(), e2);
		}		
	}

	private void addcostelementdata() {
		costDistlistfield.setStyle("font-weight:bold"); 
		costDistlistfield.setRows(1);
		costDistlistfield.setMold("select"); 
		costDistlistfield.setName("type"); 
		for (int i = 0; i < costDistKeyNamePair.length; i++) {		 
			costDistlistfield.appendItem(costDistKeyNamePair[i].getName(), costDistKeyNamePair[i]); 
			
			if(lccost != null && costDistKeyNamePair[i].getKey() > 0 && lccost.getLandedCostDistribution().toLowerCase() != null) {
				MRefList ref = new MRefList(Env.getCtx(), costDistKeyNamePair[i].getKey(), null);
				if (ref.getValue().toLowerCase().equals(lccost.getLandedCostDistribution().toLowerCase())) {
					costDistlistfield.setSelectedIndex(i);					
				}
			}
		}		
	}

	private void addtotal() {
		BigDecimal totalAmt = Env.ZERO;
		
		for (int i =0; i<allElementList.size(); i++) {									
			Vector line = (Vector) allElementList.get(i);						 
			WNumberEditor amtField  = (WNumberEditor) line.get(6);
			
			if( amtField.getValue() != null) {
				BigDecimal lprice = (BigDecimal) amtField.getValue();
				totalAmt= totalAmt.add(lprice);	
			}
					
		}
		TotalField.setValue(df.format(totalAmt));				
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == costDistField) 
		{
			costDist_ref_ID=0;
			ListItem listPeriod = costDistField.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				costDist_ref_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}
			
			showAllElementData();
		}
		else if(source == ParentCostElementField) 
		{
			Parentm_costelement_ID=0;
			ListItem listPeriod = ParentCostElementField.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				Parentm_costelement_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}	
			
			m_costelement_ID = 0;
			CostElementField.removeAllItems();
			KeyNamePair[] ListKeyNamePair2 = getCostElement(Parentm_costelement_ID); 
			ZKUpdateUtil.setWidth(CostElementField, "100%");
			for (int i = 0; i < ListKeyNamePair2.length; i++) {				 
				CostElementField.appendItem(ListKeyNamePair2[i].getName(), ListKeyNamePair2[i]); 
			} 
						
			showAllElementData();
		}
		else if(source == CostElementField) 
		{
			m_costelement_ID=0;
			ListItem listPeriod = CostElementField.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				m_costelement_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}	
			showAllElementData();
		}
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	public void addReqList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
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
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);
		
		t=new Label("Organization");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Purchase Order No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);

		t = new Label("Parent Cost Element");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Sub Cost Element");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Description");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Cost Distribution");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		// 01-11-2020
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");

		EmpListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);

		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		t = new Label();
		TotalRow.appendCellChild(TotalLabel.rightAlign(),13);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);				
		TotalField.setStyle("font-weight: bold");
	}

	Textbox lineDesc = new Textbox();
	Listbox costDistlistfield = new Listbox();
	WNumberEditor amtField  =  null;
	private void addDisplay(int sl, Vector line) {
		 
		String elementName = ""+line.get(1);
		String parentelementName = ""+line.get(3);
		
		productRow = productRows.newRow();

		if (sl % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		m_selectionList.add(db);
		productRow.appendCellChild(db, 1);

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		
		Label t= new Label(""+org.getName() );
		productRow.appendCellChild(t,2);
		
		t= new Label("");
		if(C_Order_ID > 0) {
			MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, null);	
			t= new Label(""+ordr.getDocumentNo() );
		}		
		productRow.appendCellChild(t,2);
		
		t= new Label(""+parentelementName );
		productRow.appendCellChild(t,2);
		
		t= new Label(""+elementName );
		productRow.appendCellChild(t,2);
		
		lineDesc = (Textbox) line.get(4);
		lineDesc.setMultiline(true);
		productRow.appendCellChild(lineDesc,2);
		
		costDistlistfield = (Listbox) line.get(5);
		productRow.appendCellChild(costDistlistfield,2);
		costDistlistfield.addActionListener(this);
		ZKUpdateUtil.setWidth(costDistlistfield, "100%");
		
		amtField  = (WNumberEditor) line.get(6);
		productRow.appendCellChild(amtField.getComponent(),2);
		amtField.addValueChangeListener(this);	
		ZKUpdateUtil.setWidth(amtField.getComponent(), "100%");
	}

	private void isCheck()
	{

		if (AD_Org_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}
		
		if(C_Order_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Purchase Order No.");
			return;
		}
		
		totalCrAmt= Env.ZERO;
		totalDrAmt= Env.ZERO;
		
		String req_ids = "";
		String givenMovementList_msg = "<b><font size=1>Confirm Estimation.</font></b><br>";
		givenMovementList_msg = givenMovementList_msg + "<br>" 
				+ "<table border='1'>" + "<tr>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Cost Element</font></td>"
				+ "<td BGCOLOR='#33ccff'><font size=1>Cost Distribution</font></td>"
				+ "<td BGCOLOR='#33ccff'><font size=1>Amount</font></td>"
				+ "</tr>";
		
		BigDecimal totalAmt = Env.ZERO;
		BigDecimal totalfAmt = Env.ZERO;
		BigDecimal price = Env.ZERO;
		String costDist = "";
		boolean isAtleastOneSelected = false;
		
		for (int i =0; i<allElementList.size(); i++) {
			
			if(!isSelectionSelected(m_selectionList.get(i)))
				continue;
			
			isAtleastOneSelected =true;
			price = Env.ZERO;
			costDist = "";
			
			Vector line = (Vector) allElementList.get(i);						 
			String elementName = ""+line.get(1);
			String parentelementName = ""+line.get(3);		
			costDistlistfield = (Listbox) line.get(5);
 			amtField  = (WNumberEditor) line.get(6);
 			price = (BigDecimal) amtField.getValue();
 					
 			ListItem listPeriod = costDistlistfield.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				costDist= levelFieldKeyNamePair.getName();
 			}
			
			totalAmt = totalAmt.add(price);
			givenMovementList_msg = givenMovementList_msg + "" 
					+ "<tr>" + "<td><font size=-2>" + elementName + "</font></td>" 
					+ "<td><font size=-2>" + costDist+ "</font></td>"
					+ "<td><font size=-2>" + price+ "</font></td>"
					+ "</tr" + ">";
		}
				 
		givenMovementList_msg = givenMovementList_msg + "" + "<tr>" 
				+ "<td><font size=-2>Total</font></td>" 
				+ "<td><font size=-2></font></td>" 
				+ "<td><font size=-2>"+ totalAmt.setScale(2, BigDecimal.ROUND_HALF_UP) + "</font></td>" 
				+ "</tr" + ">";
		givenMovementList_msg = givenMovementList_msg + "</table>";
		givenMovementList_msg = givenMovementList_msg + "<table>";
		
		if(!isAtleastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record found for estimation.");
			return;
		}
				
		 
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
		// TODO Auto-generated method stub

		Boolean IsCommit = true;
		info = "";

		try {
			trx = Trx.get(Trx.createTrxName("WCreateInvoiceForm"), true);
			System.out.println("WCreateInvoiceForm.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
						
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				
				MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
				MClient c = MClient.get(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
				MAcctSchema as = c.getAcctSchema();
				int company_currency_ID = as.getC_Currency_ID();
				int po_currency_ID = ordr.getC_Currency_ID();
				BigDecimal convertedAmt = Env.ZERO;
				BigDecimal enteredAmt =  Env.ZERO;
				BigDecimal totalAmt = Env.ZERO;
				BigDecimal totalfAmt = Env.ZERO;
				BigDecimal lprice = Env.ZERO;
				String lcostDist = "";
				String lineDesc = "";
				Textbox lineDescbox = null;
				int lcostDist_ref_ID = 0;
				int lm_costelement_ID = 0;
				
				for (int i =0; i<allElementList.size(); i++) {
					if(!isSelectionSelected(m_selectionList.get(i)))
						continue;
					
 					lprice = Env.ZERO;
					lcostDist = "";
					lcostDist_ref_ID = 0;
					lm_costelement_ID = 0;
					
					Vector line = (Vector) allElementList.get(i);						 
					String elementName = ""+line.get(1);
					String parentelementName = ""+line.get(3);		
					Listbox costDistlistfield = (Listbox) line.get(5);
					WNumberEditor amtField  = (WNumberEditor) line.get(6);
		 			lprice = (BigDecimal) amtField.getValue();
		 			lineDescbox = ( Textbox) line.get(4);
		 			if(lineDescbox.getValue() != null)
		 				lineDesc = lineDescbox.getValue() ;
		 			
		 			ListItem listPeriod = costDistlistfield.getSelectedItem();
					Object levelFieldValue =null;
					KeyNamePair levelFieldKeyNamePair = null;
					if (listPeriod != null)
					{				
						levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
						lcostDist_ref_ID = levelFieldKeyNamePair.getKey() ;
		 			}
					lm_costelement_ID = ( Integer) line.get(0);
					
					totalAmt = totalAmt.add(lprice);
					 
					//
					int C_OrderLandedCost_ID = (Integer) line.get(7); //7 C_OrderLandedCost_ID
					//
					MOrderLandedCostExt lccost = new MOrderLandedCostExt(Env.getCtx(), C_OrderLandedCost_ID , get_TrxName());
					lccost.setAD_Org_ID(AD_Org_ID);
					lccost.setC_Order_ID(C_Order_ID);
					lccost.setM_CostElement_ID(lm_costelement_ID);
					
					if(lcostDist_ref_ID > 0) {
						MRefList ref = new MRefList(Env.getCtx(), lcostDist_ref_ID, get_TrxName());
						lccost.setLandedCostDistribution(ref.getValue());
					}
					
					lccost.setDescription(lineDesc);
					lccost.setCost(lprice);
					convertedAmt = Env.ZERO;
					enteredAmt = lprice ; 
					
					if ( po_currency_ID != company_currency_ID) { // BDT -> PO currency
						convertedAmt = MConversionRate.convert(Env.getCtx(), enteredAmt, company_currency_ID,
								po_currency_ID, ordr.getDateOrdered(), ordr.getC_ConversionType_ID(),
								ordr.getAD_Client_ID(), ordr.getAD_Org_ID());
						lccost.setAmt(convertedAmt);
					}else {
						lccost.setAmt(enteredAmt);
					}
					
					if(!lccost.save()) {
						IsCommit = false;
						info = "Estimation not saved for "+elementName+" ";
					}					
					//
				}
				
				//
				
				if(IsCommit) {
					info  =" Estimation saved for Order - "+ordr.getDocumentNo();
				}
				
				//IsCommit
				if (IsCommit == true) {
					trx.commit();
					FDialog.info(m_WindowNo, form, "Message", info);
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
		
	}

	private void clearAll() {

		c_doctype_id = 0;
		C_BPartner_ID = 0;
		m_priceList_ID = 0;
		// productSearch.setValue(null);
		dateInvoicedField.setValue(null);
		priceListField.setValue(null);
		// BPartnerField.setValue(null);
		bpartnerSearch.setValue(null);
		qtyField.setValue(Env.ONE);
		avlQtyField.setValue("");
		
		stpriceField.setValue(null);
		datePayField.setValue(null);
		
		descriptiont.setValue("");
		
		isProvisionfield.setSelected(true);
		
		addReqList();
		totalAmt = Env.ZERO;
		TotalField.setValue("");
		addressField.setValue("");
		
		User2_ID = 0;
		LocationField.setValue(null);
		
		//User2_ID = 0;
		//DepartmentField.setValue(null);
		addtotal();
		
		C_Order_ID = 0;
		POSearch.setValue(null);
				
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
		String extq = "";
		if (ad_ref_List_ID > 0) {
			MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
			if (ref.getName().toLowerCase().equals("cash")) {
				extq = extq + " and b.isCash ='Y' ";
			} else {
				extq = extq + " and b.isCash ='N' ";
			}
		}
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,"
				// + " b.name||'-'||accountno as bankAcc"
				+ " ba.name  as bankAcc" + "  from C_BankAccount ba " + " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id=" + AD_Client_ID + " and ba.AD_Org_ID=" + AD_Org_ID
				// + " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ extq + " order by bankAcc ";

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

	private KeyNamePair[] getVehicle() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.DD_Vehicle_ID,c.name " + " from DD_Vehicle c "
		// + " JOIN C_ChargeType ct ON (ct.C_ChargeType_ID = c.C_ChargeType_ID) "
				+ " where "// lower(ct.name) like '%advance%' "
				// + " and "
				+ "c.ad_client_id=" + AD_Client_ID + " order by c.name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private int getDocType_ID(String name) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT C_DocType_ID " + " FROM C_DocType WHERE name = '" + name + "' " + " and ad_client_id= "
				+ AD_Client_ID + " and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				docType_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return docType_ID;
	}

	private int getSalesPricelistID(String name) {
		int pricelist_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " SELECT M_PriceList_ID FROM M_PriceList " + " WHERE name = '" + name + "' " + "AND AD_Client_ID ="
				+ AD_Client_ID + " and isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				pricelist_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return pricelist_ID;
	}

	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);

	}
		
	private KeyNamePair[] getLCRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.T_LetterOfCredit_ID,c.lcno "
				+ " from T_LetterOfCredit c "
				+ " where  c.ad_client_id=" + AD_Client_ID
			//	+" and docstatus in ('CO','CL') "
				+ " and isActive='Y' "
			//	+ " and c.LCRetired ='N' "
				+ " order by c.lcno ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getfunction()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID="+AD_Client_ID+")"
						+ " order by name ";	;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType

	
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment "
				+ "where isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_Activity_ID in( select C_Activity_ID  "
					+ "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID 
					+ " and ad_org_ID = "+AD_Org_ID
					+" ) ";
		}
		
		
		
		String sql = "" + "SELECT C_Activity_ID,name "
				+ " FROM  C_Activity  " 
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID 
				+" and (AD_Org_ID = " + AD_Org_ID+" or AD_Org_ID=0)"
				+ extq	
				+ " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}
	
	// end
}
