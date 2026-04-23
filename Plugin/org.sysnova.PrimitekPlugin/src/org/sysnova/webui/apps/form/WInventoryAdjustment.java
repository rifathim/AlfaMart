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

/**
 * 
 * @work- This form for Internal Use Inventory Entry
 * 
 * @author Shusmita
 * 
 * @Sysnova Information Systems Limited
 * 
 * @version v 1.0   Jun 27 , 2018
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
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
import org.sysnova.general.model.MInventoryExt;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MProductExt;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRequisitionLineExt;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WInventoryAdjustment extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	private Textbox descriptn = new Textbox();
	/** Product to create BOMs from */
	private MProduct m_product;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WInventoryAdjustment.class);
	/** List of all selectors */
	private ArrayList m_deleteList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();

	private Label Desc = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel allProductPanel = new Panel();
	private Label pic = new Label("Powered By: ");
	private int AD_Org_ID = 0;

	/** Other parameters */
	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("WInternalUseInventory"); // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */

	GridField m_gridField = null;

	private int M_Locator_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> shipmentQtyList = new ArrayList<Textbox>();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private WSearchEditor bpartnerSearch = null;
	private WSearchEditor mInOutSearch = null;
	private Listbox mInOutField = new Listbox();

	ArrayList productList = new ArrayList();

	ArrayList gross_productList = new ArrayList();

	private Textbox bpartnerSearchField = new Textbox();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label movementLabel = new Label("Movement No");
	// private WSearchEditor movementField = null;
	private Textbox movementField = new Textbox();

	private Label typeLabel = new Label("Movement based");
	private Checkbox typeField = new Checkbox();

	private Label prodLabel = new Label("Product");
	private Textbox prodField = new Textbox();

	private Label prodAvlLabel = new Label("Available Qty");
	private Label prodAvlField = new Label();

	private Label prodQtyLabel = new Label("Product Qty");
	private WNumberEditor prodQtyField = new WNumberEditor();

	private Label stripQtyLabel = new Label("Strip Order Qty");
	private WNumberEditor stripQtyField = new WNumberEditor();

	private Label stripQtyLabel1 = new Label("Strip Qty");
	private Label stripQtyField1 = new Label();

	private Label salesRepLabel = new Label("Sales Rep");
	// private WSearchEditor salesRepField=null;
	private Textbox salesRepField = new Textbox();

	private Checkbox allSelectField = new Checkbox();

	private Label docTypeLabel = new Label("Document Type");
	private Listbox docTypeField = new Listbox();

	private Label invnoLabel = new Label("Invoice No");
	private Textbox invnoField = new Textbox();

	int statusID = 0;
	boolean isSave = false;
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;
	private String description;
	HashMap m_discountMap = new HashMap();

	int old_productCategory_ID = 0;
	int m_C_BPartner_ID = 0;
	int m_M_Product_ID = 0;
	int ship_C_Order_ID = 0;
	int m_C_Order_ID = 0;
	int rmaIdGlobal = 0;

//////////////////
	private Label RSLabel = new Label();
	int M_RMAType_ID = 0;
	int m_Movement_ID = 0;
	int m_product_id = 0;
	int AD_User_ID = 0;

	int type_id = 0;
	int c_doctype_id = 0;

	private Label refNoLabel = new Label("Reference No");
	private Textbox refNoField = new Textbox();

	private Label BPartnerLabel = new Label("Business Partner");
	private Listbox BPartnerField = new Listbox();

	private Button addProductbtn = new Button("Select Product");
	private ArrayList m_attributesetInsList = new ArrayList();

	int iou_doctype_ID = 0;
	/////////////////////////////////////////////////////////////
	private Label locationLabel = new Label("Location");
	// private Listbox locationField = new Listbox();
	private WTableDirEditor locationField = null;
	int location_ID = 0;
	/////////////////////////////////////////////////////////////
	private Checkbox isexcess = new Checkbox();
	private Checkbox isshort = new Checkbox();
	private Label reasonLabel = new Label("Cause of Adjustment*");
	private Listbox reasonField = new Listbox();
	int T_AdjustmentReason_ID = 0;
	/////////////////////////////////////////////////////////////
	private Label PRLabel = new Label("Requisition");
	private WTableDirEditor PRSearch = null;
	int M_Requisition_ID = 0;
	/////////////////////////////////////////////////////////////
	private ArrayList m_selectList = new ArrayList();
	private ArrayList m_avalQtyList = new ArrayList();
	ArrayList productIDList = new ArrayList();
	ArrayList newproductList = new ArrayList();
	/////////////////////////////////////////////////////////////

	public WInventoryAdjustment() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

			if (StatusID == 0) {
				String sms = "Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			} else {
				createSelectionPanel();
			}
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup chargeL = null;
	MLookup activitypp = null;
	MLookup functionpp = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		//
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		prodQtyField = new WNumberEditor("productQty", false, false, true, DisplayType.Quantity, "");
		prodQtyField.addValueChangeListener(this);

		stripQtyField = new WNumberEditor("stripQty", false, false, true, DisplayType.Quantity, "");
		stripQtyField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// 17 June 09
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			if (keyNamePair != null && keyNamePair.length == 2) {
				status_id = 2;
			} else {
				status_id = 1;
			}
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

		iou_doctype_ID = getDocType("Internal Use Inventory");

		AD_Column_ID = 1755; // 1402;
		String ValidationCode = " C_ElementValue.isactive ='Y' " + " and C_ElementValue.C_ElementValue_ID in ("
				+ getLocationSql() + ")" + "";// and M_Product.producttype in ('E','S') ";
		MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 9568, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "User2_ID", 137, false, ValidationCode);
		locationField = new WTableDirEditor("User2_ID", true, false, true, pp);
		locationField.addValueChangeListener(this);
		locationField.getComponent().addEventListener(Events.ON_CHANGING, this);
		locationField.getComponent().setAutocomplete(false);
		locationField.getComponent().setIconSclass("z-icon-search");

		String validationcode = " M_Requisition.Docstatus in   ('CO','CL') "
				+ " and exists (select 1 from C_doctype cd where cd.C_doctype_ID = M_Requisition.C_doctype_ID  and lower(name) like '%internal%' ) "
				+ " and exists ( "
				+ "select 1\n"
				+ "from\n"
				+ "(\n"
				+ "select \n"
				+ "	coalesce(mr.qty  ,0) reqQty\n"
				+ "	, coalesce((select sum(mi.qtyinternaluse) from m_inventoryline mi  where mi.m_requisitionline_ID =mr.m_requisitionline_ID\n"
				+ "	 and mi.qtyinternaluse > 0),0) iuQty, mr.M_requisition_ID\n"
				+ "from m_requisitionline mr \n"
				+ "where mr.m_requisition_id  = M_Requisition.M_Requisition_ID \n"
				+ " )reqdata1\n"
				+ " where coalesce(reqQty  ,0) - coalesce(iuQty  ,0) > 0"
				+ ")";
		MLookup RequisitionL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 11477 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Requisition_ID", 0 /* C_BPartner Customers */,
				false, validationcode);
		PRSearch = new WTableDirEditor("M_Requisition_ID", true, false, true, RequisitionL);
		PRSearch.addValueChangeListener(this);
		PRSearch.actionRefresh();
		PRSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		//

		chargeL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333, DisplayType.Table, Env.getLanguage(Env.getCtx()),
				"C_Charge_ID", 200, false, "");
		//
		AD_Column_ID = 3457; // 1402;
		ValidationCode = " C_Activity.isactive ='Y' " + " and C_Activity.C_Activity_ID in (" + getSegmentsql() + " "
				+ ")" + "";
		activitypp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3457, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_Activity_ID", 0, false, ValidationCode);
		//
		pp = null;
		AD_Column_ID = 9569; // 1402;
		ValidationCode = " C_ElementValue.isactive ='Y' " + " and C_ElementValue.C_ElementValue_ID in ("
				+ getfunctionsql() + ")" + "";
		functionpp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 9569 /* C_BankAccount_ID.C_SalesRegion_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "User1_ID", 134 /* C_BankAccount_ID Customers */,
				false, ValidationCode);

	} // dynParameter

	private int getDocType(String name) {
		int C_DocTypeTarget_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT C_Doctype_ID FROM " + " C_Doctype " + " WHERE name ='" + name + "' "
				+ " and docbasetype='MMI' and AD_Client_ID=" + AD_Client_ID; // ==========and M_WareHouse_ID=?
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, order.getM_Warehouse_ID());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_DocTypeTarget_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_DocTypeTarget_ID;
	}

	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label PNAME = new Label();
	private Label UOM = new Label();
	private Label AVLQTY = new Label();
	private Label ODRQTY = new Label();
	private Label CNL = new Label();
	// private Label packSize = new Label("Pack Size");
	private Label chargelabel = new Label("Charge");
	private Label loclabel = new Label("Locator");
	private Label dllabel = new Label("Delete");
	private Label attrlabel = new Label("Attribute");
	private Label newattrlabel = new Label("Attribute (-ve)");

	private void shipMentPanel() {
		//
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:99%;  position:absolute;  overflow:auto");
		m_deleteList.clear();
		shipmentQtyList.clear();
		count_prod = 0;

		data.clear();
		gross_productList.clear();
		m_deleteList.clear();
		m_attributesetInsList.clear();
		m_selectList.clear();
		m_avalQtyList.clear();
		productIDList.clear();
		rcount = 0;
		//
		SN.setValue("Line No");
		PVALUE.setValue("Code");
		PNAME.setValue("Product Name");
		UOM.setValue("UOM");
		ODRQTY.setValue("Issue Qty");
		CNL.setValue("Select");
		AVLQTY.setValue("Aval Qty");

		topRow = prows.newRow();

		allSelectField.setSelected(false);
		allSelectField.addActionListener(this);
		topRow.appendCellChild(allSelectField);
		dllabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(SN);
		SN.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(PVALUE, 2);
		PVALUE.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(PNAME, 3);
		PNAME.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(UOM, 1);
		UOM.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(loclabel, 2);
		loclabel.setStyle("font-weight:bold;color:blue");
		//topRow.appendCellChild(attrlabel, 2);
		attrlabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(AVLQTY, 1);
		AVLQTY.setStyle("font-weight:bold;color:blue");

		Label t = new Label("Segment");
		//topRow.appendCellChild(t, 2);
		//t.setStyle("font-weight:bold;color:blue");

		t = new Label("Cost Center");
		topRow.appendCellChild(t, 2);
		t.setStyle("font-weight:bold;color:blue");

		//topRow.appendCellChild(newattrlabel, 2);
		newattrlabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(chargelabel, 3);
		chargelabel.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(ODRQTY, 2);
		ODRQTY.setStyle("font-weight:bold;color:blue");
	}

	private void shipmentproductDisplay(Vector productLine) {
		int productId = (Integer) productLine.get(0);
		MProduct mp = new MProduct(Env.getCtx(), productId, null);
		int Locator_ID = (Integer) productLine.get(10);
		int attr_ID = (Integer) productLine.get(11);
		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);
		BigDecimal availableQty = getavalqty(productId, attr_ID, Locator_ID);
		
		productIDList.add(productId);
		//
		topRow = prows.newRow();
		//
		Checkbox cb = new Checkbox();
		cb.setImage("/images/Ok16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectList.add(cb);
		topRow.appendCellChild(cb, 1);

		String aa = "";
		aa = "" + rcount;
		topRow.appendCellChild(new Label(String.valueOf(aa)));

		MUOM mu = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);

		aa = mp.getValue();
		topRow.appendCellChild(new Label(String.valueOf(aa)), 2);

		aa = mp.getName();
		topRow.appendCellChild(new Label(aa), 3);

		aa = mu.getUOMSymbol();
		topRow.appendCellChild(new Label(aa), 1);

		MLocator loc = new MLocator(Env.getCtx(), Locator_ID, null);
		aa = "" + loc.getValue();
		topRow.appendCellChild(new Label(aa), 2);

		/*
		 * if (attr.getDescription() != null && !attr.getDescription().equals("null")) {
		 * aa = "" + attr.getDescription(); topRow.appendCellChild(new Label(aa), 2); }
		 * else { aa = ""; topRow.appendCellChild(new Label(aa), 2); }
		 */

		aa = "" + availableQty;
		Label t = new Label(aa);
		topRow.appendCellChild(new Label(aa), 1);
		m_avalQtyList.add(t);

		///////////////////////////////
		WTableDirEditor segField = (WTableDirEditor) productLine.get(12);
		topRow.appendCellChild(segField.getComponent(), 2);
		segField.setReadWrite(true);
		segField.actionRefresh();
		ZKUpdateUtil.setWidth(segField.getComponent(), "100%");

//		WTableDirEditor funcField = (WTableDirEditor) productLine.get(13);
//		topRow.appendCellChild(funcField.getComponent(), 2);
//		funcField.setReadWrite(true);
//		funcField.actionRefresh();
//		ZKUpdateUtil.setWidth(funcField.getComponent(), "100%");
		///////////////////////////////

		GridFieldVO vo_1 = new GridFieldVO(Env.getCtx(), m_WindowNo, 0, 0, 0, false);
		GridField gf_1 = new GridField(vo_1);
		GridTab m_mTab_1 = null;
		WPAttributeEditor1 productAttribute_1 = new WPAttributeEditor1(m_mTab_1, gf_1, 0, 0, 0);
		productAttribute_1.setValue(null);
		productAttribute_1.setM_Product_ID(0);
		productAttribute_1.setM_Product_ID(productId);
		m_attributesetInsList.add(productAttribute_1);
		aa = "";
//		if (mp.getM_AttributeSet_ID() > 0) {
//			topRow.appendCellChild(productAttribute_1.getComponent(), 2);
//		} else {
//			topRow.appendCellChild(new Label(aa), 2);
//		}

		WTableDirEditor chargeField = (WTableDirEditor) productLine.get(8);
		topRow.appendCellChild(chargeField.getComponent(), 3);
		chargeField.setReadWrite(true);
		chargeField.actionRefresh();
		ZKUpdateUtil.setWidth(chargeField.getComponent(), "100%");

		WNumberEditor qtyfield = (WNumberEditor) productLine.get(5);
		topRow.appendCellChild(qtyfield.getComponent(), 2);

		//
		Checkbox db = new Checkbox();
		db.setImage("/images/Ok16.png");
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		m_deleteList.add(db);
		// topRow.appendCellChild(db);
		//
	}

	// ============================For Gross Return=======================
	int count_prod = 0;
	// ==================+++End

	private BigDecimal getavalqty(int prodID, int attribute_id, int locator_id) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal aval_qty = Env.ZERO;

		sql = new StringBuffer("");
		sql.append("SELECT  sum(s.qtyonhand) AS avlQty" + "   FROM M_StorageOnHand s   " + "WHERE "
				+ " s.M_Locator_ID = " + locator_id + " AND  s.M_Product_ID =" + prodID
				+ " AND s.M_AttributesetInstance_ID = " + attribute_id);

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					aval_qty = rs.getBigDecimal(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}

		return aval_qty;
	}

	private int findShipment() {
		
		shipMentPanel();

		rcount = 0;
		for (int i = 0; i < productList.size(); i++) {
			Vector line = (Vector) productList.get(i);
			rcount = (i + 1);
			shipmentproductDisplay(line);
		}
		return 1;
	}

	public ArrayList getProductFromMovement() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT M_MovementLine_ID " + " from M_MovementLine ml " + " where  ml.M_Movement_ID = "
				+ m_Movement_ID + "  and ml.isActive='Y' " + " order by ml.line");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;
	}

	public int getWarehouse() {

		StringBuffer sql = new StringBuffer("");
		int warehouse_ID = 0;

		sql = new StringBuffer("");
		sql.append(" SELECT distinct loc.M_Warehouse_ID " + " from M_MovementLine ml "
				+ " join M_Locator loc on (loc.M_Locator_ID=ml.M_LocatorTo_ID)" + " where  ml.M_Movement_ID = "
				+ m_Movement_ID + "  and ml.isActive='Y' ");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				warehouse_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return warehouse_ID;
	}

	Rows prows = productgrid.newRows();
	Row topRow = null;
	private int rcount = 1;

	/*
	 * productEntryPanel For entry product name
	 * 
	 */
	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("Customer");

		RSLabel.setValue("Shipment No");
		dateLabel.setText("Date");

		isexcess.setLabel("Excess(+ve)");
		isshort.setLabel("Short(-ve)");

		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		orgLabel.setStyle("font-weight:bold");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		// M_Warehouse_ID
		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(wareHouseLabel, 1);
		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		ad_warehouse_id = M_Warehouse_ID;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);

			if (wareHouseKeyNamePair[i].getKey() == ad_warehouse_id) {
				wareHouseField.setSelectedIndex(i);
			}
		}
		wareHouseField.setWidth("200px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");

		// Date
		dateLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		KeyNamePair[] docTypeKeyNamePair = getDocType();
		docTypeField.setRows(1);
		docTypeField.setMold("select");

		for (int i = 0; i < docTypeKeyNamePair.length; i++) {
			docTypeField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);

			if (docTypeKeyNamePair[i].getKey() > 0 && docTypeKeyNamePair[i].getKey() == iou_doctype_ID
					&& c_doctype_id <= 0) {

				c_doctype_id = docTypeKeyNamePair[i].getKey();
				docTypeField.setSelectedIndex(i);
			}
		}
		docTypeLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(docTypeLabel, 1);
		row1.appendCellChild(docTypeField, 2);
		docTypeField.setEnabled(false);
		ZKUpdateUtil.setWidth(docTypeField, "100%");

		row1 = rows.newRow();

		refNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(refNoLabel, 1);
		row1.appendCellChild(refNoField, 2);
		ZKUpdateUtil.setWidth(refNoField, "100%");

		// BP
		/*
		 * KeyNamePair[] BPartnerKeyNamePair = getBPartners("" + AD_Org_ID);
		 * BPartnerField.setRows(1); BPartnerField.setMold("select");
		 * BPartnerField.setName("selectionBPartner");
		 * 
		 * for (int i = 0; i < BPartnerKeyNamePair.length; i++) {
		 * BPartnerField.appendItem(BPartnerKeyNamePair[i].getName(),
		 * BPartnerKeyNamePair[i]); } row1.appendCellChild(BPartnerLabel, 1);
		 * BPartnerLabel.setStyle("font-weight:bold");
		 * row1.appendCellChild(BPartnerField, 2); BPartnerField.setWidth("200px");
		 * BPartnerField.addEventListener(Events.ON_SELECT, this);
		 * ZKUpdateUtil.setWidth(BPartnerField, "100%");
		 */

		// locatorField
		KeyNamePair[] locatorKeyNamePair = getLocators("" + ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			// 22 March 10
			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
				if (locatorKeyNamePair[i].getKey() != -1 && M_Locator_ID <= 0) {
					M_Locator_ID = locatorKeyNamePair[i].getKey();
				}
			}
		}
		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
			locatorField.setSelectedIndex(1);
		}
		// locatorField.setEnabled(false);
		locatorLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		docTypeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(locatorField, "100%");

//		row1.appendCellChild(locationLabel, 1);
//		locationLabel.setStyle("font-weight:bold");
//		row1.appendCellChild(locationField.getComponent(), 2);
//		ZKUpdateUtil.setWidth(locationField.getComponent(), "100%");
//
//		Grid parameterLayout2 = new Grid(); // GridFactory.newGridLayout();
//		parameterLayout2.setHeight("100%");
//
//		// grpSelectionPanel.appendChild(parameterLayout2);
//		// rows = parameterLayout2.newRows();
//
//		row1 = rows.newRow();
//		//
//		PRLabel.setStyle("font-weight:bold; ");
//		row1.appendCellChild(PRLabel, 1);
//		row1.appendCellChild(PRSearch.getComponent(), 2);
//		ZKUpdateUtil.setHflex(PRSearch.getComponent(), "true");
//		//
//		KeyNamePair[] reasonKeyNamePair = getreasons();
//		reasonField.setRows(1);
//		reasonField.setMold("select");
//		reasonField.setName("selectionreason");
//		for (int i = 0; i < reasonKeyNamePair.length; i++) {
//			reasonField.appendItem(reasonKeyNamePair[i].getName(), reasonKeyNamePair[i]);
//		}
//		row1.appendCellChild(reasonLabel, 1);
//		reasonLabel.setStyle("font-weight:bold;color: #FB2C36");
//		row1.appendCellChild(reasonField, 2);
//		reasonField.setWidth("200px");
//		reasonField.addEventListener(Events.ON_SELECT, this);
//		ZKUpdateUtil.setWidth(reasonField, "100%");
		//

		row1.appendCellChild(new Label(), 1);

		row1.appendCellChild(addProductbtn, 2);
		addProductbtn.setStyle("font-weight:bold; color: green ");
		addProductbtn.addActionListener(this);
		ZKUpdateUtil.setWidth(addProductbtn, "100%");

		// row1.appendCellChild(t, 1);
		row1.appendCellChild(isexcess, 1);
		isexcess.addActionListener(this);
		isexcess.setStyle("font-weight:bold;color: #FB2C36");

		row1.appendCellChild(isshort, 2);
		isshort.addActionListener(this);
		isshort.setStyle("font-weight:bold;color: #FB2C36");

		row1 = rows.newRow();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold");
		row1.appendCellChild(Desc, 1);
		row1.appendCellChild(descriptn, 11);
		descriptn.setStyle("width:100%;height:40px");
		descriptn.setMultiline(true);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private KeyNamePair[] getreasons() {

		String sql = "" + "SELECT T_AdjustmentReason_ID,Name" + "  FROM  T_AdjustmentReason  " + "WHERE  isActive='Y'  "
				+ " ORDER BY Name";

		return DB.getKeyNamePairs(sql, true);

	}

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ "  and isintransit ='N'  " + " ORDER BY name";// 17 June 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  "
				+ "WHERE  isActive='Y' and lower(value) not like '%replacement%' and M_Warehouse_ID=" + wareHouseId
				+ " ORDER BY Value"; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  "
				+ " WHERE  isActive='Y' and docbasetype='MMI' and AD_Client_ID=" + AD_Client_ID + " ORDER BY name"; // 17
																													// June
																													// 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	// getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private Groupbox pictur = new Groupbox();
	private Label sysnova = new Label("sysnova");

	private void createMainPanel() {

		log.config(": " + m_product);
		form.getChildren().clear();

		m_deleteList.clear();//
		m_selectList.clear();

		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		productList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);

		grpSelectProd.setStyle("height:60%; width:99%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		pictur.setStyle(
				"height:5%; width:25%;top:90.5%; position:absolute; background: #ccffff;left:2.5%; overflow:auto");
		pic.setStyle(" width:100%; position:absolute;top:20%;font-size: 12px");
		pictur.appendChild(pic);

		sysnova.setStyle(" width:100%; position:absolute;top:10%; left:43%;  font-size: 18px");
		pictur.appendChild(sysnova);

		confirmPanel.setStyle("height:30px; width:12.5%; top:92%; position:absolute; right:2%;overflow:auto");

		form.appendChild(confirmPanel);
		// form.setBorder("normal");

		Grid parameterLayout1 = new Grid(); // GridFactory.newGridLayout();
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		// confirmPanel.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		Rows rows = parameterLayout1.newRows();
		Row row1 = rows.newRow();
		// Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		// grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				// addProductLines(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		// Toggle Qty Enabled
		if (source instanceof Checkbox) {
			confirmPanel.setEnabled("Ok", true);
			cmd_selectionShipment(source);

		} // JCheckBox or JRadioButton
		else if (source == isexcess) {
			if (isSelectionSelected(isshort)) {
				FDialog.error(m_WindowNo, form, "Error", "Short field already selected");
				return;
			}
		} else if (source == isshort) {
			if (isSelectionSelected(isexcess)) {
				FDialog.error(m_WindowNo, form, "Error", "Excess field already selected");
				return;
			}
		} else if (source == docTypeField) {
			c_doctype_id = 0;
			ListItem listitemType = docTypeField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				c_doctype_id = Integer.valueOf(typeFieldvalue + "").intValue();
			}
		} else if (source == reasonField) {
			T_AdjustmentReason_ID = 0;
			ListItem listitemType = reasonField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				T_AdjustmentReason_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}
		} else if (source == addProductbtn) {

			if (ad_warehouse_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Warehouse not found");
				return;
			}
			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Locator not found");
				return;
			}

			WIUIAddProductList ss = new WIUIAddProductList(m_WindowNo, ad_warehouse_id, M_Locator_ID,productIDList );
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					if (ss.getList().size() > 0) {
						ArrayList newdata = (ArrayList) ss.getList();						
						newproductList = newdata;
					}
					 showNewProductList();
				}			
			});

		} else if (source == wareHouseField) {
			ad_warehouse_id = 0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
				locatorField.removeAllItems();
				M_Locator_ID = 0;
				if (ad_warehouse_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouse_id);

					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
			// =========================
			updateQty();

		} else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			//
			updateQty();
			//
		} else if (source == BPartnerField) {
			m_C_BPartner_ID = 0;
			ListItem listitemType = BPartnerField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;

			if (listitemType != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemType.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				m_C_BPartner_ID = Integer.valueOf(typeFieldvalue + "").intValue();
			}

		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (productList.size() != 0) {
				rMA__isCheck();
			} else {
				FDialog.error(m_WindowNo, form, "Error", "No Product line found.");
				return;
			}

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	private void showNewProductList() {	
		
		if(productList.size() <= 0) {
			shipMentPanel();
		}
 		for (int i = 0; i < newproductList.size(); i++) {
			Vector line = (Vector) newproductList.get(i);
			rcount = (rcount + 1);
			shipmentproductDisplay(line);
		}
 		productList.addAll(newproductList);
 		newproductList.clear();		
	}
	
	private void updateQty() {
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			int productId = (Integer) productLine.get(0);
			int Locator_ID = (Integer) productLine.get(10);
			int attr_ID = (Integer) productLine.get(11);
			BigDecimal availableQty = getavalqty(productId, attr_ID, Locator_ID);

			Label t = (Label) m_avalQtyList.get(i);
			t.setValue("" + availableQty.setScale(2, BigDecimal.ROUND_HALF_EVEN));
		}
	}

	private void rMA__isCheck() {

		try {

			if (ad_warehouse_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Warehouse not found");
				return;
			}

			Timestamp DateTrx = (Timestamp) dateField.getValue();
			if (DateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Please Select Date");
				return;
			}
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			if (c_doctype_id <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Document Type");
				return;
			}

			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Locator not found");
				return;
			}
			//
//			if (T_AdjustmentReason_ID <= 0) {
//				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select 'Cause of Adjustment'");
//				return;
//			}
			//
			if (!isexcess.isSelected() && !isshort.isSelected()) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Excess or Short");
				return;
			}

			if (isexcess.isSelected()) {
				if (isshort.isSelected()) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Excess or Short");
					return;
				}
			}
			if (isshort.isSelected()) {
				if (isexcess.isSelected()) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Excess or Short");
					return;
				}
			}

			String givenMovementList_msg = "<br><br><br><b><b><font size=1>Confirm Return Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "<td colspan=5 ><font size=1>Product</font></td>";
			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Available Qty</font></td>"
					+ "<td><font size=1>Internal Use Qty</font></td>" + "</tr>";

			String productName = "";

			// validations
			boolean isAtLeastOneSelected = false;

			HashMap storageMap = new HashMap();

			for (int i = 0; i < productList.size(); i++) {
				if (!isSelectionSelected(m_selectList.get(i)))
					continue;
				isAtLeastOneSelected = true;
				String key = "";
				Vector productLine = (Vector) productList.get(i);
				rcount = (i + 1);

				int productId = (Integer) productLine.get(0);
				MProduct mp = new MProduct(Env.getCtx(), productId, null);
				int Locator_ID = (Integer) productLine.get(10);
				int attr_ID = (Integer) productLine.get(11);
				MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);
				
 				WTableDirEditor chargeField = (WTableDirEditor) productLine.get(8);
				WNumberEditor qtyfield = (WNumberEditor) productLine.get(5);
				BigDecimal issueQty = (BigDecimal) qtyfield.getValue();
				BigDecimal availableQty = getavalqty(productId, attr_ID, Locator_ID);
				
				key = "" + productId + "_" + attr_ID + "_" + Locator_ID;

				if (issueQty == null) {

					FDialog.error(m_WindowNo, form, "Error",
							"Please enter Issue Qty for product: " + mp.getValue() + "-" + mp.getName());
					return;
				}

				// =====positive qty
				if (isshort.isSelected()) { // issueQty.signum() > 0
					if (storageMap.containsKey(key)) {

						BigDecimal prevIssueQty = (BigDecimal) storageMap.get(key);
						BigDecimal newQty = prevIssueQty.add(issueQty);
						storageMap.put(key, newQty);

					} else {
						storageMap.put(key, issueQty);

					}
				}
				// =====negative qty
				else {

					if (mp.getM_AttributeSet_ID() > 0) {

						WPAttributeEditor1 m_attributesetInsfield = (WPAttributeEditor1) m_attributesetInsList.get(i);
						int M_AttributeSetInstance_ID = 0;
						if (m_attributesetInsfield.getValue() != null) {
							M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsfield.getValue() + "")
									.intValue();
						}
						if (M_AttributeSetInstance_ID <= 0) {

							FDialog.error(m_WindowNo, form, "Error",
									"Please select Attribute (-ve) for product: " + mp.getValue() + "-" + mp.getName());
							return;
						}
					}
				}
				// ==============
				int c_ID = 0;
				try {
					c_ID = Integer.valueOf(chargeField.getValue() + "").intValue();
				} catch (Exception e) {
					c_ID = 0;
				}
				if (c_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please select charge for product: " + mp.getValue() + "-" + mp.getName());
					return;
				}
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7' colspan=5><font size=-2>"
						+ mp.getValue() + " - " +  mp.getName() + "</font></td>"
						+ "<td BGCOLOR='#4E9258'><font size=-2></font>" + availableQty + "</td>"
						+ "<td BGCOLOR='#66FFCC'><font size=-2>" + issueQty + "</font></td>" + "</tr>";

			}
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Select at least 1 Product.");
				return;
			}
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table> </br>";

			// ======inventory check
			Set entries = storageMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();

				String key = "" + entry.getKey();
				String line[] = key.split("_");

				int productID = Integer.valueOf(line[0] + "").intValue();
				int attrID = Integer.valueOf(line[1] + "").intValue();
				int locID = Integer.valueOf(line[2] + "").intValue();

				BigDecimal avlqty = getavalqty(productID, attrID, locID);

				BigDecimal issueqty = (BigDecimal) entry.getValue();

				if (issueqty.compareTo(avlqty) == 1) {
					MProduct mp = new MProduct(Env.getCtx(), productID, null);

					FDialog.error(m_WindowNo, form, "Error",
							"Inventory not available for product: " + " " + mp.getValue() + "-" + mp.getName()
									+ "\n Available  Qty: " + avlqty + "\n Issue Qty: " + issueqty);
					return;
				}
			}

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							rMA_Save();
						} else {
							isEntered = false;// 29 July 09
							return;
						}

					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	int DocType_ID = 0;
	Boolean isCommit = true;

	private void rMA_Save() {

		try {
			// get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			// Locator
			Object locatorFieldvalue = null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID = 0;
			String locatorName_from = "";
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				locatorName_from = locatorFieldKeyNamePair.getName();
			}
			if (locatorFieldvalue != null) {
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			// WareHouse
			Object wareHouseFieldvalue = null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if (wareHouse_listitem != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse_listitem.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
			}
			if (wareHouseFieldvalue != null) {
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			MBPartner mBPartner = null;
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			int priceList_ID = 0;

			boolean isSalesOrderCreated = false;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			try {
				boolean isAtLeastOneSelected = false;
				String description = "";

				BigDecimal grandTotal = Env.ZERO;
				String m_attributesetInsFromId_str = "";
				String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
				BigDecimal salesQty = Env.ZERO;

				isCommit = true;
				info = "";

				int charge_id = getCharge();

				if (productList != null) {
					trx = null;
					trx = Trx.get(Trx.createTrxName(trxName), true);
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

					String internalUseDocNo_str = "";

					MInventoryExt mInventory = new MInventoryExt(Env.getCtx(), 0, get_TrxName());
					mInventory.setAD_Org_ID(AD_Org_ID);
					mInventory.setC_BPartner_ID(m_C_BPartner_ID);
					mInventory.setM_Warehouse_ID(M_Warehouse_ID);
					mInventory.setMovementDate(DateTrx);
					mInventory.setC_DocType_ID(c_doctype_id);
					mInventory.setDocAction(mInventory.DOCACTION_Complete);
					mInventory.setIsApproved(true);
					mInventory.setDescription(descriptn.getValue());
					mInventory.setProcessed(false);

					// ==== reference no
					if (refNoField.getValue() != null && !refNoField.getValue().equals("null"))
						mInventory.setReferenceNo(refNoField.getValue());
					//

					mInventory.setUser2_ID(location_ID);

					if (T_AdjustmentReason_ID > 0)
						mInventory.setT_AdjustmentReason_ID(T_AdjustmentReason_ID);
					if (M_Requisition_ID > 0)
						mInventory.setM_Requisition_ID(M_Requisition_ID);
					//
					boolean isSaveSO = mInventory.save();
					int mInventory_ID = mInventory.get_ID();

					if (!isSaveSO) {
						info = info + "\n<font color=red size=3>Internal Use Not Saved .";
						isCommit = false;
					} else {
						String sms = "";
						isSalesOrderCreated = true;
						mInventory_ID = mInventory.get_ID();
						internalUseDocNo_str = mInventory.getDocumentNo();
						info = "Internal Use: " + internalUseDocNo_str;

					}
					if (isSalesOrderCreated && isCommit == true) {

						int LineNo = 10;

						for (int i = 0; i < productList.size() && isCommit == true; i++) {

							if (!isSelectionSelected(m_selectList.get(i)))
								continue;
							
							Vector productLine = (Vector) productList.get(i);
							rcount = (i + 1);

							int productId = 0;
							BigDecimal availableQty = (BigDecimal) productLine.get(9);
							productId = (Integer) productLine.get(0);
							MProduct mp = new MProduct(Env.getCtx(), productId, null);
							int Locator_ID = (Integer) productLine.get(10);
							int attr_ID = (Integer) productLine.get(11);
							MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);
							WTableDirEditor chargeField = (WTableDirEditor) productLine.get(8);
							WNumberEditor qtyfield = (WNumberEditor) productLine.get(5);
							BigDecimal issueQty = (BigDecimal) qtyfield.getValue();
							charge_id = Integer.valueOf(chargeField.getValue() + "").intValue();

							////////////////////////////
							WTableDirEditor segmentField = (WTableDirEditor) productLine.get(12);
							int seg_ID = 0;
							if (segmentField.getValue() != null)
								seg_ID = Integer.valueOf(segmentField.getValue() + "").intValue();

							int func_ID = 0;
							WTableDirEditor funcField = (WTableDirEditor) productLine.get(13);
							if (funcField.getValue() != null)
								func_ID = Integer.valueOf(funcField.getValue() + "").intValue();
							/////////////////////////////

							int reqline_ID = 0;
							if (productLine.get(14) != null)
								reqline_ID = (Integer) productLine.get(14);

							MInventoryLineExt mInventoryLine = null;
							mInventoryLine = new MInventoryLineExt(Env.getCtx(), 0, get_TrxName());
							boolean isSave_mInventoryLine = false;

							mInventoryLine.setM_Inventory_ID(mInventory_ID);
							mInventoryLine.setInventoryType("C");
							mInventoryLine.setAD_Org_ID(AD_Org_ID);
							mInventoryLine.setM_Product_ID(productId);

							if (isexcess.isSelected()) {
								mInventoryLine.setQtyInternalUse(issueQty.negate());
								mInventoryLine.setM_AttributeSetInstance_ID(attr_ID);
							} else {
								mInventoryLine.setQtyInternalUse(issueQty);
								if (mp.getM_AttributeSet_ID() > 0) {

									WPAttributeEditor1 m_attributesetInsfield = (WPAttributeEditor1) m_attributesetInsList
											.get(i);
									int M_AttributeSetInstance_ID = 0;
									if (m_attributesetInsfield.getValue() != null) {
										M_AttributeSetInstance_ID = Integer
												.valueOf(m_attributesetInsfield.getValue() + "").intValue();
									}
									if (M_AttributeSetInstance_ID <= 0) {
										info = info
												+ "\n<font color=red size=3>Internal Use Not Saved . Attribute not found";
										isCommit = false;
									}
									mInventoryLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								} else {
									mInventoryLine.setM_AttributeSetInstance_ID(0);
								}
							}

							mInventoryLine.setLine(LineNo);
							mInventoryLine.setM_Locator_ID(Locator_ID);
							mInventoryLine.setC_Charge_ID(charge_id);
							mInventoryLine.setDescription("Doc : " + internalUseDocNo_str);
							mInventoryLine.setProcessed(false);

							////////////////////////////
							if (seg_ID > 0)
								mInventoryLine.setC_Activity_ID(seg_ID);
							if (func_ID > 0)
								mInventoryLine.setUser1_ID(func_ID);
							
							if(reqline_ID > 0) {
								mInventoryLine.setM_RequisitionLine_ID(reqline_ID);
							}
							////////////////////////////

							isSave_mInventoryLine = mInventoryLine.save();

							if (!isSave_mInventoryLine) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Internal Use Line Not Saved .Product : "
										+ mp.getValue() + " \n";
							} else {
								LineNo += 10;
							}
						}

						if (mInventory_ID > 0 && isCommit != false) {
							mInventory.setDocAction(mInventory.DOCACTION_Complete);
							boolean isProcessed = false;
							isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
							if (!isProcessed) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Internal Use :"
										+ mInventory.getDocumentNo() + " Not Saved & Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							} else {
								if (!mInventory.save()) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internal Use :"
											+ mInventory.getDocumentNo() + " Not Saved & Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";

								} else {
									info = "Internal Use No : " + internalUseDocNo_str + "\n";
								}
							}
						}
					}
				}

				if (isCommit) {
					trx.commit();
					FDialog.info(m_WindowNo, form, " " + info);
					clearAll();
				} else {
					try {
						trx.rollback();
						FDialog.error(m_WindowNo, form, "Rolled Back. " + info);
					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
				}
			} catch (Exception ex) {
				isSave = false;
				System.out.println("Excep" + ex.getMessage());

				System.out.println("Role backing ");
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, form, "Internal Use not saved" + info);
				System.out.println("Role backed ");

			} finally {
				if (trx != null) {
					trx.close();
					trx = null;
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private int getInvoice(String docNo) {

		int C_Invoice_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Invoice_ID from C_Invoice where documentno='" + docNo + "' and ad_client_ID="
				+ AD_Client_ID + " and docstatus in ('CO','CL') ";

		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt1.executeQuery();
			while (rs.next()) {
				C_Invoice_ID = rs.getInt(1);
			}
			rs.close();
			pstmt1.close();
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return C_Invoice_ID;
	}

	private int getCharge() {

		int C_Charge_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Charge_ID from C_Charge where ad_client_ID=" + AD_Client_ID
				+ " and name = (Select name from C_DocType where C_DocType_ID=" + c_doctype_id + ") ";

		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt1.executeQuery();
			while (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}
			rs.close();
			pstmt1.close();
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return C_Charge_ID;
	}

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int M_Locator_ID, BigDecimal internalUseQty,
			int attribute_id) {

		ArrayList attributeData = new ArrayList();

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal totalQty = Env.ZERO;

		/*
		 * if(m_Movement_ID > 0){ sql.append(
		 * "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID,sum(s.qtyonhand)  AS QtyAvailable  "
		 * + " FROM  M_Storage s " +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " WHERE s.AD_Org_ID= " +AD_Org_ID + " AND s.AD_Client_ID= " +AD_Client_ID +
		 * " AND s.M_Product_ID =" +m_pro_ID + " AND s.M_Locator_ID=" +M_Locator_ID +
		 * " and s.qtyonhand > 0 "+
		 * " and asi.M_AttributeSetInstance_ID = "+attribute_id+
		 * " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate " +
		 * " order by asi.guaranteedate"); } else{
		 */
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID,sum(s.qtyonhand)  AS QtyAvailable  "
				+ " FROM  M_Storage s "
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " AND s.M_Locator_ID=" + M_Locator_ID + " and s.qtyonhand > 0 "
				+ " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ " order by asi.guaranteedate");

		// }

		// System.out.println("getProductinfo
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getBigDecimal(2)).compareTo(Env.ZERO) == 1) {
					totalQty = totalQty.add(rs.getBigDecimal(2));
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
					attributeData.add(line);
				}
			}
			if (internalUseQty.compareTo(totalQty) == 1) {
				attributeData.clear();
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return attributeData;
	}

	private void clearAll() {

		createMainPanel();
		productList.clear();
		gross_productList.clear();
		data.clear();

		m_Movement_ID = 0;
		m_C_BPartner_ID = 0;
		AD_User_ID = 0;
		m_product_id = 0;
		movementField.setValue(null);
		bpartnerSearch.setValue(null);
		bpartnerSearchField.setValue(null);
		confirmPanel.setEnabled("Ok", true);
		descriptn.setValue("");
		salesRepField.setValue(null);

		PRSearch.setValue(null);
		PRSearch.actionRefresh();
		M_Requisition_ID = 0;
		
		findShipment();
		
		

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
				&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selectionShipment(Object source) {

		if (source == allSelectField) {
			for (int i = 0; i < productList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectList.get(i);
				cb.setSelected(isSelectionSelected(source));
			}
		}
		//
		if (m_deleteList.contains(source)) {
			int loc = m_deleteList.indexOf(source);
			Checkbox db = (Checkbox) m_deleteList.get(loc);

			try {
				FDialog.ask(m_WindowNo, form, "Do you want to delete? ", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							productList.remove(loc);
							findShipment();
						} else {
							db.setSelected(false);
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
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

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object value1 = e.getNewValue();
		Object source = e.getSource();

		if (source == locationField) {
			location_ID = 0;
			if (value != null) {
				location_ID = ((Integer) value).intValue();
			}
		}

		if (((String) name).equals("M_Requisition_ID")) {
			M_Requisition_ID = 0;
			if (value != null) {
				M_Requisition_ID = ((Integer) value).intValue();
			}

			//
			getRequisitionLine();
		}

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			int StatusID = getStatusID();
			if (StatusID != 2) {
				KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
				wareHouseField.removeAllItems();
				locatorField.removeAllItems();
				dispose();
				for (int i = 0; i < keyNamePair.length; i++) {
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
			}
		}
		if (("" + name).equals("M_Locator_ID")) {
			M_Locator_ID = 0;
			if (value != null)
				M_Locator_ID = Integer.parseInt(("" + value));
		}

		if (name.equals("productQty")) {
			if (value != null) {
				BigDecimal qty = (BigDecimal) value;

				BigDecimal avalQty = new BigDecimal(prodAvlField.getValue());
				if (qty.compareTo(avalQty) > 0) {
					FDialog.error(m_WindowNo, form, "Error", "Qty must be less than or equal to available qty.");
					return;
				}
				stripQtyField.setValue(null);
				stripQtyField.getComponent().getDecimalbox().setFocus(true);

			} else {
				prodQtyField.setValue(null);
			}
		}

		confirmPanel.setEnabled("Ok", true);
	} // vetoableChange

	private void getRequisitionLine() {

		productList.clear();
		ArrayList newdata = new ArrayList();
		//
		if (M_Requisition_ID > 0) {
			
			ArrayList linelist = new ArrayList ();
			Vector rline = new Vector ();
			
			String sql  = "  select m_requisitionline_ID, coalesce(coalesce(reqQty  ,0) - coalesce(iuQty  ,0),0) remainQty \n"
					+ "from\n"
					+ "(\n"
					+ "select \n"
					+ "	coalesce(mr.qty  ,0) reqQty\n"
					+ "	, coalesce((select sum(mi.qtyinternaluse) from m_inventoryline mi  where mi.m_requisitionline_ID =mr.m_requisitionline_ID\n"
					+ "	 and mi.qtyinternaluse > 0),0) iuQty, mr.m_requisitionline_ID\n"
					+ "from m_requisitionline mr \n"
					+ "where mr.m_requisition_id  = "+M_Requisition_ID+" \n"
					+ " )reqdata1\n"
					+ " where coalesce(reqQty  ,0) - coalesce(iuQty  ,0) > 0"
					+ "";
			
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
			    pstmt = DB.prepareStatement (sql, get_TrxName());
			    rs = pstmt.executeQuery();
			    while (rs.next()) {
			    	rline.add(rs.getInt(1));
			    	rline.add(rs.getBigDecimal(2));
			    	linelist.add(rline);
			    }
			} // try
			catch (SQLException ex)
			{
			    throw new DBException(ex);
			}
			finally {
			    DB.close(rs, pstmt);
			    rs = null; pstmt = null;
			}
			
			MRequisitionExt req = new MRequisitionExt(Env.getCtx(), M_Requisition_ID, null);
 			for (int i =0;i< linelist.size() ; i++) {
 				
 				Vector reqline = (Vector) linelist.get(i);
 				int m_requisitionline_ID = (Integer) reqline.get(0);
 				BigDecimal remainQty = (BigDecimal) reqline.get(1);
				MRequisitionLineExt rln = new MRequisitionLineExt(Env.getCtx(), m_requisitionline_ID, null);

				//
				WNumberEditor orderqtybox = new WNumberEditor("qty", false, false, true, DisplayType.Quantity, "");
				orderqtybox.setValue(remainQty);
				//
				WTableDirEditor chargeField = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
				chargeField.addValueChangeListener(this);
				chargeField.setReadWrite(false);
				//
				WTableDirEditor activityField1 = new WTableDirEditor("C_Activity_ID(", true, false, true, activitypp);
				activityField1.addValueChangeListener(this);
				activityField1.setValue(rln.getC_Activity_ID());
				//
				WTableDirEditor functionField = new WTableDirEditor("User1_ID", true, false, true, functionpp);
				functionField.addValueChangeListener(this);
				functionField.setValue(rln.getUser1_ID());
				//

				Vector line = new Vector();
				line.add(rln.getM_Product_ID());
				line.add(rln.getM_Product().getValue());
				line.add(rln.getM_Product().getName());
				line.add(rln.getM_Product().getC_UOM().getUOMSymbol());
				line.add(Env.ZERO);
				line.add(orderqtybox);
				line.add(rln.getM_Product().getC_UOM().getName());
				line.add(rln.getM_Product().getC_UOM_ID()); // =--7
				line.add(chargeField); // ==8
				line.add(getavailableQty(rln.getM_Product_ID(), ad_warehouse_id)); // ==9
				line.add(M_Locator_ID); // ==10
				line.add(0); // ==11
				line.add(activityField1); // 12
				line.add(functionField); // 13
				//
				line.add(m_requisitionline_ID); // 14
				newdata.add(line);
			}
			//
			productList.addAll(newdata);
			findShipment();
		}
	}

	private BigDecimal getavailableQty(int m_pro_ID, int warehouse_ID) {

		StringBuffer sql = new StringBuffer("");
		MProductExt product1 = new MProductExt(Env.getCtx(), m_pro_ID, null);
		String esql = "";
		if (product1.getM_AttributeSet_ID() > 0) {
			esql = esql + " and s.M_AttributeSetInstance_ID > 0 ";
		}

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable "
				+ " FROM M_Storageonhand s join M_Locator ml on (s.m_locator_id=ml.M_Locator_ID) "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND ml.M_Warehouse_ID = " + warehouse_ID + esql + "");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;

	}

	private void clearDataPanelandshowData() {
		// TODO Auto-generated method stub

	}

	/*
	 * Display Grand total
	 * 
	 */

	private GridWindow m_mWindow = null;

	private Boolean controlPB = true;
	/**************************************************************************
	 * for find product all info
	 * 
	 * @param AD_Org_ID
	 * @param M_Locator_ID
	 * @return
	 */
	// productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);

	ArrayList data = new ArrayList();

	BigDecimal totPrice = Env.ZERO;

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/*
	 * 
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * 
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 *
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * 
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	public void printShipment() {

	}

	/*
	 * Get description
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * set description
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	/*
	 * 
	 * Print the rma
	 */
	public void printRMA() {
		if (m_C_Order_ID != 0) {
			ReportCtl.startDocumentPrint(ReportEngine.ORDER, m_C_Order_ID, false);
		}
	}

	/**
	 * Get Array of getBPartners
	 * 
	 * @return BPartners
	 */
	private KeyNamePair[] getBPartners(String orgId) {
		String sql = "" + "SELECT C_BPartner_ID,Name  FROM  C_BPartner  " + "WHERE  isActive='Y' " // and
																									// AD_Org_ID="+orgId
				+ " ORDER BY Name";
		//// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getBPartners

	//////////////////////

	private String getSegmentsql() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment " + "where isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_Activity_ID in( select C_Activity_ID  " + "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "" + "SELECT C_Activity_ID " + " FROM  C_Activity  " + " WHERE  isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " and (AD_Org_ID = " + AD_Org_ID + " or AD_Org_ID=0)" + extq + " ORDER BY name";

		return sql;
	}

	private String getWareHousesSql(int aD_Org_ID) {

		boolean isaccess = false;
		String sql1 = "select m_warehouse_id from " + "T_ADwarehouse where  isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + aD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and M_Warehouse_ID in( select M_Warehouse_ID  " + "      from  T_ADWarehouse where "
					+ " isactive ='Y' and  AD_User_ID =    " + AD_User_ID + " and ad_org_ID = " + AD_Org_ID + ") ";
		}

		String sql = "" + "SELECT M_Warehouse_ID   FROM  M_Warehouse  " + "WHERE  isActive='Y' and AD_Org_ID="
				+ aD_Org_ID + extq + " ORDER BY Name";// 17 June 09
		//// System.out.println("sql"+sql);
		return sql;

	}

	private String getLocationSql() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where " + "isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_ElementValue_ID in( select User2_ID  " + "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + ") " + extq;

		return sql;

	}

	private String m_trxName = null;

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx
		//

	private String getfunctionsql() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User1_ID from T_Function where " + "isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_ElementValue_ID in( select User1_ID  " + "      from  T_Function where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID=" + AD_Client_ID + ")" + extq + " ";

		return sql;

	}
}
