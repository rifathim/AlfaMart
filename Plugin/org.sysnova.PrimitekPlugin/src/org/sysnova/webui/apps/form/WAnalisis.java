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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.util.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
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
//import org.adempiere.webui.event.ValueChangeEvent;
//import org.adempiere.webui.event.ValueChangeListener;
//Changed by Ayesha@08/04/2020
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.PO;
import org.sysnova.model.X_M_ProductionBatch;
//import org.compiere.model.X_T_PP_Order;
import org.sysnova.model.X_LT_Analysis;
import org.sysnova.model.X_LT_AnalysisLine;
import org.sysnova.model.X_LT_InLine;
import org.sysnova.model.X_LT_Receiving;
import org.sysnova.model.X_LT_SampleRegistration;
import org.sysnova.model.X_LT_labTest;
import org.compiere.process.ProcessInfo;
//import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
//import org.libero.model.MPPOrder;
//import org.eevolution.model.MPPOrder;
//import org.eevolution.model.X_SY_PP_BatchAssignment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Decimalbox;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WAnalisis extends CustomViewFormFactory implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAnalisis.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBoxList = new ArrayList();
	private ArrayList limitBoxList = new ArrayList();

	private ArrayList bpList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset = new ArrayList();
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

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grptotalPanel = new Groupbox();

	// //////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;

	// /////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "Wanalysis"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	GridField m_gridField = null;
	// ////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int productCategory_ID = 0;
	private int locatorTo_ID = 0;

	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	private Listbox wareHouseField = new Listbox();

	ArrayList productList = new ArrayList();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Grid productLayout1 = new Grid();
	Rows productRows1 = productLayout1.newRows();

	Row productRow = null;
	Row productRow1 = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel productListPanel1 = new Panel();
	int ad_warehouse_id = 0;

	// ============================ Header Part ============================
	private Label sampleNOlbl = new Label();
	private Textbox sampleNoTextBox = new Textbox();

	private Label mfgateLabel = new Label();
	private WDateEditor mgfdateFieldvalue = new WDateEditor();

	private Label testStartDateLabel = new Label("Analysis Date"); // Test Start Date
	private WDateEditor testStartDatevalue = new WDateEditor();

	private Label moveWarehouseLabel = new Label();
	private Listbox moveWarehouseField = new Listbox();

	private Label qcProdlbl = new Label(" Product Name");// Material Name ");
	private Label qcProdructValue = new Label("--");

	private Label qcuomlbl = new Label("UOM");// nits of measurement");
	private Label qcuomValue = new Label("--");

	private Label qcRecordlbl = new Label(" Q/C Record No ");
	private Label qcRecordValue = new Label("--");

	private Label qcSampleqtylbl = new Label(" Sample Quantity");
	private Label qcSampleqtyValue = new Label("--");

	private Label testName = new Label(" Test Name");
	private Label testNamevalue = new Label("--");

	private Label gRN_No = new Label(" GRN No ");// new Label(" GRN No "); //--Ayesha
	private Label gRN_Value = new Label();
	private Label sampledatelbl = new Label("Sampling Date");
	private Label sampledatevalue = new Label("--");
	private Label sampledQtylbl = new Label(" No of Sample");
	private Label sampleQtyvalue = new Label("--");
	private Label desValueLabel = new Label();
	private Textbox description = new Textbox();
	private Label totLabel = new Label();
	private Label totValueLabel = new Label();
	private Label potencyLabel = new Label("Potency");
	WNumberEditor potencyNumberEditor = new WNumberEditor();
	private Label expDateLabel = new Label("Expiry Date");
	private WDateEditor expDatevalue = new WDateEditor();
	private Label testEndDateLabel = new Label("Test End Date");
	private WDateEditor testEndDatevalue = new WDateEditor();
	private Label statusLabel = new Label("Status");
	private Listbox statusField = new Listbox();
	ArrayList testPropertyList = new ArrayList();
	ArrayList actualQtylist = new ArrayList();
	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 2.1 2010/12/23";
	int anlysis_ID = 0;
	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	int orgID = 0; // 11 Aug 09
	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List = new ArrayList();
	Label productLabel = new Label("Product:");
	int old_productCategory_ID = 0;
	DecimalFormat df = new DecimalFormat();
	private Label reTestDateLabel = new Label("Retest Date");
	private WDateEditor reTestDatevalue = new WDateEditor();
	private Label testByLabel = new Label("Analyzed By");
	private Label testByvalue = new Label();
	// ---Ayesha
	private Label Attributevalue = new Label("Lot No");
	private Label AttributeField = new Label();
	private Listbox sampleRegno = new Listbox();//
	private Button completebtn = new Button("Complete Analysis");
	// private Button voidbtn = new Button("Indent Order Void");
	// =============class search option========
	private int M_Product_Class1_ID = 0;
	private Label classLabel = new Label("Product Class");
	private Listbox classField = new Listbox();
	private Label MRNQtylbl = new Label(" GRN Qty");
	private Label MRNQtyvalue = new Label("--");
	private Label supplierLabel = new Label("Supplier Name");
	private Label supplierField = new Label();
	private Label QtyPasslbl = new Label(" Pass Qty");
	private Decimalbox QtyPassValue = new Decimalbox();
	BigDecimal prevPassQty = Env.ZERO;
	// ///////////////////////////////////////////////////////////

	public WAnalisis() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			createSelectionPanel();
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
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();

		if (numberBoxList != null)
			numberBoxList.clear();

		if (limitBoxList != null)
			limitBoxList.clear();

		if (bpList != null)
			bpList.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (grptotalPanel != null)
			grptotalPanel.getChildren().clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
 
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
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
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
 		mfgateLabel.setText("MFG Date");
 		sampleNOlbl.setText("QC Ref. No");// "QC Ref. No");
		totLabel.setText(Msg.getMsg(Env.getCtx(), "PO Total"));
		totValueLabel.setText(Msg.getMsg(Env.getCtx(), ""));
		desValueLabel.setText(Msg.getMsg(Env.getCtx(), ""));

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("QC Details");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		
		orgLabel.setValue("Organization");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgField.setValue(AD_Org_ID);
		orgField.setReadWrite(false);
		orgLabel.setStyle("font-weight: bold");
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		KeyNamePair[] SampleKeyNamePair = getSampleNo();
		sampleRegno.setRows(1);
		sampleRegno.setMold("select");
		for (int i = 0; i < SampleKeyNamePair.length; i++) {
			sampleRegno.appendItem(SampleKeyNamePair[i].getName(), SampleKeyNamePair[i]);
		}
		sampleRegno.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(sampleNOlbl, 1);
		row1.appendCellChild(sampleRegno, 3);// sampleNoTextBox,1);
	
		sampleNoTextBox.addEventListener(Events.ON_CHANGE, this);
		sampleNOlbl.setStyle("font-weight: bold");
		ZKUpdateUtil.setWidth(sampleRegno, "100%");

		row1.appendCellChild(gRN_No, 1);
		gRN_No.setStyle("font-weight: bold");
		row1.appendCellChild(gRN_Value, 3);
		gRN_Value.setStyle("color: blue");

		row1.appendCellChild(supplierLabel, 1);
		row1.appendCellChild(supplierField, 3);
		supplierLabel.setStyle("font-weight: bold");

		row1 = rows.newRow();

		row1.appendCellChild(qcProdlbl, 1);
		row1.appendCellChild(qcProdructValue, 3);
		// qcProdructValue.setStyle("font-weight:bold;font-size: 13px");
		qcProdlbl.setStyle("font-weight: bold");

		row1.appendCellChild(qcuomlbl, 1);
		row1.appendCellChild(qcuomValue, 3);
		// qcuomValue.setStyle("font-size: 13px");
		qcuomlbl.setStyle("font-weight: bold");

		// --Ayesha
		row1.appendCellChild(Attributevalue, 1);
		row1.appendCellChild(AttributeField, 3);
		// AttributeField.setStyle("font-weight:bold;font-size: 13px");
		Attributevalue.setStyle("font-weight: bold");

		row1.appendCellChild(MRNQtylbl, 1);
		row1.appendCellChild(MRNQtyvalue, 3);
		MRNQtylbl.setStyle("font-weight: bold");
		// end

		// row1.setSpans("1,1,1,1,1,3,1,2");
		row1 = rows.newRow();

		row1.appendCellChild(sampledatelbl, 1);
		row1.appendCellChild(sampledatevalue, 3);
		sampledatelbl.setStyle("font-weight: bold");

		row1.appendCellChild(testName, 1);
		row1.appendCellChild(testNamevalue, 3);
		// testNamevalue.setStyle("font-size: 13px");
		testName.setStyle("font-weight: bold");

		// row1=rows.newRow();

		row1.appendCellChild(sampledQtylbl, 1);
		row1.appendCellChild(sampleQtyvalue, 3);
		sampledQtylbl.setStyle("font-weight: bold");

		row1.appendCellChild(qcSampleqtylbl, 1);
		row1.appendCellChild(qcSampleqtyValue, 3);
		qcSampleqtylbl.setStyle("font-weight: bold");

		// row1.setSpans("1,1,1,1,1,3,1,2");
		row1 = rows.newRow();

		row1.appendCellChild(mfgateLabel, 1);
		row1.appendCellChild(mgfdateFieldvalue.getComponent(), 3);
		mgfdateFieldvalue.setReadWrite(false);
		mfgateLabel.setStyle("font-weight: bold");
		
		row1.appendCellChild(expDateLabel, 1);
		row1.appendCellChild(expDatevalue.getComponent(), 3);
		expDateLabel.setStyle("font-weight: bold");

		row1.appendCellChild(reTestDateLabel, 1);
		row1.appendCellChild(reTestDatevalue.getComponent(), 3);
		reTestDateLabel.setStyle("font-weight: bold");

		Label Desc = new Label();
		Desc.setValue("Remarks");
		Desc.setStyle("font-weight: bold");
		row1.appendCellChild(Desc, 1);
		description.setMultiline(true);
		row1.appendCellChild(description, 3);
		description.setStyle("width:100%;height:100%;left:0%");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		Grid parameterLayout3 = new Grid();
		parameterLayout3.setHeight("100%");
		parameterPanel.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();

		// mainLayout
		confirmPanel.setEnabled("Ok", true);

		completebtn.setStyle("height: 33px; position:absolute ;right:50%; font-weight:bold");
		completebtn.setImage(ThemeManager.getThemeResource("images/Process24.png"));
		completebtn.setVisible(true);
		completebtn.setEnabled(true);
		completebtn.addEventListener(Events.ON_CLICK, this);
		confirmPanel.appendChild(completebtn);
	} // createSelectionPanel

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  IsActive='Y' and AD_Org_ID="
				+ orgId + " ORDER BY Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		numberBoxList.clear();
		limitBoxList.clear();
		bpList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto");// background:#ccffff;
		form.appendChild(grpSelectionPanel);

		grpSelectProd.setStyle("height:40%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		grptotalPanel.setStyle("height:20%; top:76%; width:58%;  position:absolute;  overflow:auto");
		form.appendChild(grptotalPanel);

		confirmPanel.setStyle("height:30px; width:25%;position:absolute; right:8.5%;top:92.5%; overflow:auto");

		// confirmPanel.setStyle("height:30px; width:12.5%;position:absolute;
		// right:10.5%;top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				// addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	private void clearPanel() {
		sampleNoTextBox.setValue("");
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		testPropertyList.clear();

		gRN_Value.setValue("");
		sampledatevalue.setValue("");
		qcRecordValue.setValue("");
		sampleQtyvalue.setValue("");
		qcSampleqtyValue.setValue("");
		mgfdateFieldvalue.setReadWrite(true);
		testStartDatevalue.setReadWrite(true);
		mgfdateFieldvalue.setVisible(true);
		expDatevalue.setVisible(true);
		MRNQtyvalue.setValue("");
		supplierField.setValue("");
		qcProdructValue.setValue("");
		qcuomValue.setValue("");
		testNamevalue.setValue("");
		AttributeField.setValue("");

	}

	public void addProductLinesAnalisis(int lt_labTest_ID) {

		Vector productLine1 = (Vector) testanalisisList.get(0);
		String yesno = "" + productLine1.get(11);

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}
		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		testPropertyList.clear();
		productColRow = productRows.newRow();

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);

		t = new Label("Name");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Test Parameters");// ARAMETERS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Specifications");// SPECIFICATIONS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Results");// RESULTS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Limit");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Analyst Name");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Results"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		testPropertyList = getTestProperty(lt_labTest_ID);

		testEndDatevalue.setReadWrite(true);
		expDatevalue.setReadWrite(true);

		Caption title1 = new Caption(Msg.getMsg(Env.getCtx(), "Summary"));
		grptotalPanel.getChildren().clear();
		grptotalPanel.appendChild(title1);

		grptotalPanel.appendChild(productListPanel1);
		productListPanel1.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel1.appendChild(productLayout1);

		productRow1 = productRows1.newRow();
		// productRow1.appendChild(expDateLabel);
		// productRow1.appendChild(expDatevalue.getComponent());
		productRow1.appendChild(testStartDateLabel);
		productRow1.appendChild(testStartDatevalue.getComponent());
		testStartDatevalue.setReadWrite(false);

		// productRow1.appendChild(potencyLabel);
		// productRow1.appendChild(potencyNumberEditor.getComponent());

		productRow1.appendChild(QtyPasslbl);
		productRow1.appendChild(QtyPassValue);
		QtyPassValue.addEventListener(Events.ON_CHANGE, this);

		productRow1 = productRows1.newRow();
		// productRow1.appendChild(testEndDateLabel);
		// productRow1.appendChild(testEndDatevalue.getComponent());
		productRow1.appendChild(testByLabel);
		productRow1.appendChild(testByvalue);
		int testBy_ID = Env.getAD_User_ID(Env.getCtx());
		if (testBy_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), testBy_ID, null);
			// dd= new java.sql.Timestamp(aa.getTime());
			testByvalue.setValue(usr.getName());
		}

		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("time");
		KeyNamePair[] timePair = null;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add(new KeyNamePair(-1, ""));
		list1.add(new KeyNamePair(1, "Passed"));
		list1.add(new KeyNamePair(2, "Reject"));
		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
		list1.toArray(retValue1);
		timePair = retValue1;
		for (int i = 0; i < timePair.length; i++) {
			statusField.appendItem(timePair[i].getName(), timePair[i]);
		}
		statusField.setEnabled(false);
		int ok = 1;
		if (yesno != null) {

			if (yesno.compareTo("P") == 0) {
				statusField.setSelectedIndex(1);
				statusField.setEnabled(false);
			} else if (yesno.compareTo("R") == 0) {
				statusField.setSelectedIndex(2);
				statusField.setEnabled(false);
			} else {
				ok = 0;
			}
		}
		if (ok == 1) {
			testEndDatevalue.setReadWrite(false);
			expDatevalue.setReadWrite(false);
			confirmPanel.setEnabled("Ok", false);
		}
		LT_analysis_ID = 0;
		if (testPropertyList != null && testPropertyList.size() > 0) {

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < testPropertyList.size(); i++) {
				Vector productLine = (Vector) testPropertyList.get(i);
				addDisplayanalisis(productLine, ok);
			}
		}
		// productRow1.appendChild(statusLabel);
		// productRow1.appendChild(statusField);

	} // addBOMLines

	// =====================Added by Shusmita on 2019-09-19 for getting mfg date and
	// exp date for raw material
	private void getExpAndMfgDate(int inout_ID, int prod_ID, int m_attributesetinstance_id, boolean istemp,
			int line_ID) {

		String sql = "";

		if (istemp) {
			sql = " Select  (case when  split_part(attr.description,'_',4) is not null  and split_part(attr.description,'_',4) != '' then split_part(attr.description,'_',4) "
					+ " else split_part(attr.description,'_',3) end) as exp_date  "
					+ ",(case when  split_part(attr.description,'_',2) is not null "
					+ " and split_part(attr.description,'_',2) != '' then split_part(attr.description,'_',2) end) as mfg_date "
					+ " ,attr.guaranteedate as expiry_date" + " from T_InOut io "
					+ " join T_InOutLine iol on (io.T_InOut_ID = iol.T_InOut_ID)"
					+ " join M_AttributesetInstance attr on (attr.M_AttributesetInstance_ID = iol.M_AttributesetInstance_ID) "
					+ " where io.T_InOut_ID=" + inout_ID + " and iol.M_Product_ID = " + prod_ID
					+ " and iol.m_attributesetinstance_id= " + m_attributesetinstance_id;
			;

		} else {
			
			sql = " Select  (case when  split_part(attr.description,'_',3) is not null  "
					+ "and split_part(attr.description,'_',3) != '' then split_part(attr.description,'_',3) end ) as exp_date  "
					+ ",(case when  split_part(attr.description,'_',2) is not null "
					+ " and split_part(attr.description,'_',2) != '' then split_part(attr.description,'_',2) end) as mfg_date "
					+ " ,attr.guaranteedate as expiry_date" + " from m_InOut io "
					+ " join m_InOutLine iol on (io.m_InOut_ID = iol.m_InOut_ID)"
					+ " join M_AttributesetInstance attr on (attr.M_AttributesetInstance_ID = iol.M_AttributesetInstance_ID) "
					+ " where io.m_InOut_ID=" + inout_ID + " " + " and iol.m_InOutLine_ID = " + line_ID
					+ "and iol.M_Product_ID = " + prod_ID + " and iol.m_attributesetinstance_id= "
					+ m_attributesetinstance_id;
			;

		}
		// -----end Ayesha
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				
				try {
					if (rs.getString(1) != null && !rs.getString(1).equals("")) {
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd"); // MM/dd/yyyy
						Date date = rs.getDate(1);
						// formatter.parse(rs.getString(3)); //rs.getDate(1); //
						Timestamp dd = new java.sql.Timestamp(date.getTime());
						expDatevalue.setValue(dd);
					}
					if (rs.getString(2) != null && !rs.getString(2).equals("")) {
						SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
						Date date = rs.getDate(2);// formatter.parse(rs.getString(2)); //rs.getDate(2); //
						Timestamp dd = new java.sql.Timestamp(date.getTime());
						mgfdateFieldvalue.setValue(dd);
					}

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	int LT_SampleRegistration_ID = 0;
	int lt_labTest_ID = 0;
	ArrayList testanalisisList = new ArrayList();

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		// if(source == sampleNoTextBox){

		if (source == sampleRegno) {

			String LT_SampleRegistration = "";
			ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
			KeyNamePair sampleFieldKeyNamePair = null;
			Object sampleFieldvalue = null;

			if (sampleFieldLIST != null) {
				sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
				sampleFieldvalue = sampleFieldKeyNamePair.getKey();

				LT_SampleRegistration = sampleFieldKeyNamePair.getName();

				if (LT_SampleRegistration.contains("_")) {
					LT_SampleRegistration = LT_SampleRegistration.split("_")[1];
				}

			}

			confirmPanel.setEnabled("Ok", false);
			m_selectionList.clear();
			testanalisisList.clear();
			numberBoxList.clear();
			bpList.clear();
			statusField.removeAllItems();
			boolean error = false;
			testPropertyList.clear();
			testanalisisList.clear();
			mgfdateFieldvalue.setValue(null);
			testStartDatevalue.setValue(null);
			expDatevalue.setValue(null);
			testEndDatevalue.setValue(null);
			MRNQtyvalue.setValue("");
			mgfdateFieldvalue.setReadWrite(false);
			testStartDatevalue.setReadWrite(false);
			// String LT_SampleRegistration=sampleNoTextBox.getValue();
			lt_labTest_ID = 0;
			LT_SampleRegistration_ID = 0;
			potencyNumberEditor.setValue(null);
			potencyNumberEditor.setReadWrite(false);
			description.setValue(null);
			LT_SampleRegistration_ID = getbatchID(LT_SampleRegistration);
			if (LT_SampleRegistration_ID > 1) {
				testanalisisList = getAnalisisdetails(LT_SampleRegistration);
				if (testanalisisList.size() > 0) {

					Vector productLine = (Vector) testanalisisList.get(0);
					int M_Product_ID = ((Integer) productLine.get(5)).intValue();
					String testtype = "" + productLine.get(2);

					MProduct mProduct = new MProduct(Env.getCtx(), M_Product_ID, null);
					lt_labTest_ID = ((Integer) productLine.get(4)).intValue();

					if (lt_labTest_ID < 1) {
						error = false;
						FDialog.error(m_WindowNo, form, "Error", "Test not define for this product. Name: "
								+ mProduct.getValue() + "-" + mProduct.getName());
						clearPanel();
						return;
					} else {
						
						X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(),
								LT_SampleRegistration_ID, null);
						int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
						if (sampletype.compareTo("1") == 0) {
							X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);

							// ---Ayesha
							// int m_InOut_ID=LT_Receiving.getM_InOut_ID();
							BigDecimal MRNqty = Env.ZERO;
							MBPartner bp = null;
							int InOut_ID = 0;
							boolean istemp = false;
							if (LT_Receiving.getT_InOut_ID() > 0) {
							
							} else {
								InOut_ID = LT_Receiving.getM_InOut_ID();
								int InOutLine_ID = LT_Receiving.getM_InOutLine_ID();
								MInOut mInOut = new MInOut(Env.getCtx(), InOut_ID, null);
								MRNqty = LT_Receiving.getMRNQty();
								gRN_Value.setValue("" + mInOut.getDocumentNo());
								bp = new MBPartner(Env.getCtx(), mInOut.getC_BPartner_ID(), null);
							}
							gRN_No.setValue("GRN No");// ("GRN No"); //--Ayesha
							MAttributeSetInstance ins = new MAttributeSetInstance(Env.getCtx(),
									LT_Receiving.getM_AttributeSetInstance_ID(), null);
							AttributeField.setValue(ins.getDescription());
							mgfdateFieldvalue.setReadWrite(true);
							expDatevalue.setReadWrite(true);
							mgfdateFieldvalue.setVisible(true);
							expDatevalue.setVisible(true);
							MRNQtyvalue.setValue(MRNqty + "");

							// bp = new MBPartner(Env.getCtx(),mInOut.getC_BPartner_ID(),null);
							supplierField.setValue("" + bp.getName());
							QtyPassValue.setReadonly(true);

							BigDecimal passQty = (BigDecimal) productLine.get(18);
							QtyPassValue.setValue("" + passQty);
							prevPassQty = Env.ZERO;
							prevPassQty = passQty;
							// getExpAndMfgDate(m_InOut_ID,M_Product_ID); //===========Added by Shusmita on
							// 2019-09-19
							getExpAndMfgDate(InOut_ID, M_Product_ID, LT_Receiving.getM_AttributeSetInstance_ID(),
									istemp, LT_Receiving.getM_InOutLine_ID()); // --Ayesha

							sampleQtyvalue.setValue("" + LT_Receiving.getNo_Of_Sample());
							qcSampleqtyValue.setValue("" + LT_Receiving.getSampleQty());
						}
						if (sampletype.compareTo("2") == 0) {
							X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
							

							/// mgfdateFieldvalue.setReadWrite(false);
							mgfdateFieldvalue.setVisible(false);
							// expDatevalue.setReadWrite(false);
							expDatevalue.setVisible(false);
							// ====Ayesha
							MAttributeSetInstance ins = new MAttributeSetInstance(Env.getCtx(),
									LT_InLine.getM_AttributeSetInstance_ID(), null);
							AttributeField.setValue(ins.getDescription());
							QtyPassValue.setReadonly(true);

							gRN_No.setValue("Production Order Batch");// Batch No| Order No");
							X_M_ProductionBatch batch = new X_M_ProductionBatch(Env.getCtx(),
									LT_InLine.getM_ProductionBatch_ID(), null);
							gRN_Value.setValue("" + batch.getDocumentNo());
							AttributeField.setValue(batch.getBatchDocumentNo());
							MRNQtyvalue.setValue("" + batch.getTargetQty());
							MRNQtylbl.setValue("Target Quantity");
							Attributevalue.setValue("Batch No");

							// end
						}

						X_LT_labTest LT_labTest = new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);

						qcProdructValue.setValue("" + mProduct.getValue() + "-" + mProduct.getName());
						qcuomValue.setValue("" + mProduct.getUOMSymbol());
						testNamevalue.setValue("" + LT_labTest.getName());

						SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
						String aa2 = "" + dateFormat.format(samreg.getDate1());
						sampledatevalue.setValue("" + aa2);

						qcRecordValue.setValue("" + samreg.getDocumentNo());
					// ================Added by Shusmita on 2019-09-17
						if (samreg.getC_UOM_ID() > 0) {
							MUOM uom = new MUOM(Env.getCtx(), samreg.getC_UOM_ID(), null);
							qcSampleqtyValue.setValue("" + samreg.getSampleQty() + " " + uom.getUOMSymbol());
						}
						// ================End by Shusmita on 2019-09-17

						testStartDatevalue.setReadWrite(true);

						Timestamp dd = null;
						Date aa = (Date) productLine.get(12);
						if (aa != null) {
							dd = new java.sql.Timestamp(aa.getTime());
							mgfdateFieldvalue.setValue(dd);
						}
						aa = (Date) productLine.get(6);
						if (aa != null) {
							dd = new java.sql.Timestamp(aa.getTime());
							testStartDatevalue.setValue(dd);
						}
						aa = (Date) productLine.get(9);
						if (aa != null) {
							dd = new java.sql.Timestamp(aa.getTime());
							expDatevalue.setValue(dd);
						}
						aa = (Date) productLine.get(7);
						if (aa != null) {
							dd = new java.sql.Timestamp(aa.getTime());
							testEndDatevalue.setValue(dd);
						}
						// ===============Added by Shusmita on 2019-09-18
						aa = (Date) productLine.get(16);
						if (aa != null) {
							dd = new java.sql.Timestamp(aa.getTime());
							reTestDatevalue.setValue(dd);
						}

						int testBy_ID = (Integer) productLine.get(17);
						if (testBy_ID > 0) {
							MUser usr = new MUser(Env.getCtx(), testBy_ID, null);
							// dd= new java.sql.Timestamp(aa.getTime());
							testByvalue.setValue(usr.getName());
						}
						// ===========+End
						description.setValue("" + productLine.get(13));
						// addProductLines(LT_Receiving.getM_Product_ID());

						String yesno = "" + productLine.get(11);
						if (yesno != null)
							confirmPanel.setEnabled("Ok", false);
						addProductLinesAnalisis(lt_labTest_ID);

					}

				} else {
					if (sampletype.compareTo("1") == 0) {
						mgfdateFieldvalue.setReadWrite(true);
						expDatevalue.setReadWrite(true);
						gRN_No.setValue("GRN No");// ("GRN No");//--Ayesha
						X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(),
								LT_SampleRegistration_ID, null);
						int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
						X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
						MProduct mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
						QtyPassValue.setReadonly(false);

						lt_labTest_ID = getlabTestID(LT_Receiving.getM_Product_ID());
						if (lt_labTest_ID < 1) {
							error = false;
							FDialog.error(m_WindowNo, form, "Error", "Test not define for this product. Name: "
									+ mProduct.getValue() + "-" + mProduct.getName());
							clearPanel();
							return;
						} else {
							
							X_LT_labTest LT_labTest = new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);

							qcProdructValue.setValue("" + mProduct.getValue() + "-" + mProduct.getName());
							qcuomValue.setValue("" + mProduct.getUOMSymbol());
							testNamevalue.setValue("" + LT_labTest.getName());
							// ===========Ayesha
							MAttributeSetInstance ins = new MAttributeSetInstance(Env.getCtx(),
									LT_Receiving.getM_AttributeSetInstance_ID(), null);
							AttributeField.setValue(ins.getDescription());

							// System.out.println(""+LT_Receiving.getM_InOut_ID());
							// int m_InOut_ID=LT_Receiving.getM_InOut_ID();
							// BigDecimal MRNqty = Env.ZERO;
							MBPartner bp = null;
							int InOut_ID = 0;
							boolean istemp = false;
							if (LT_Receiving.getT_InOut_ID() > 0) {
								
							} else {
								System.out.println("" + LT_Receiving.getM_InOut_ID());
								InOut_ID = LT_Receiving.getM_InOut_ID();

								MInOut mInOut = new MInOut(Env.getCtx(), InOut_ID, null);
								
								gRN_Value.setValue("" + mInOut.getDocumentNo());
								bp = new MBPartner(Env.getCtx(), mInOut.getC_BPartner_ID(), null);
							}
							getExpAndMfgDate(InOut_ID, LT_Receiving.getM_Product_ID(),
									LT_Receiving.getM_AttributeSetInstance_ID(), istemp,
									LT_Receiving.getM_InOutLine_ID()); // -----------end
							BigDecimal MRNqty = LT_Receiving.getMRNQty();
							SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
							String aa2 = "" + dateFormat.format(samreg.getDate1());
							sampledatevalue.setValue("" + aa2);
							qcRecordValue.setValue("" + samreg.getDocumentNo());
							mgfdateFieldvalue.setReadWrite(true);
							testStartDatevalue.setReadWrite(true);
							sampleQtyvalue.setValue("" + LT_Receiving.getNo_Of_Sample());
							qcSampleqtyValue.setValue("" + LT_Receiving.getSampleQty());
							mgfdateFieldvalue.setVisible(true);
							expDatevalue.setVisible(true);
							MRNQtyvalue.setValue(MRNqty + "");
							// MBPartner bp = new MBPartner(Env.getCtx(),mInOut.getC_BPartner_ID(),null);
							supplierField.setValue("" + bp.getName());
							QtyPassValue.setValue(Env.ZERO);
							addProductLines(LT_Receiving.getM_Product_ID());
							confirmPanel.setEnabled("Ok", true);

							sampleQtyvalue.setValue("" + LT_Receiving.getNo_Of_Sample());
							qcSampleqtyValue.setValue("" + LT_Receiving.getSampleQty());
						}
					} else if (sampletype.compareTo("2") == 0) {
						X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(),
								LT_SampleRegistration_ID, null);
						int lT_inline_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
						X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_inline_ID, null);
						MProduct mProduct = new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
						lt_labTest_ID = getlabTestID(LT_InLine.getM_Product_ID());
						
						mgfdateFieldvalue.setVisible(false);
						// expDatevalue.setReadWrite(false);
						expDatevalue.setVisible(false);
						// ====Bring from Rifat bhaia's code on 2019-10-29
						LT_InLine.getOrderNo();
						// ========End

						// ====Ayesha
						MAttributeSetInstance ins = new MAttributeSetInstance(Env.getCtx(),
								LT_InLine.getM_AttributeSetInstance_ID(), null);
						AttributeField.setValue(ins.getDescription());
						QtyPassValue.setReadonly(true);

						gRN_No.setValue("Production Order Batch");// Batch No| Order No");
						X_M_ProductionBatch batch = new X_M_ProductionBatch(Env.getCtx(),
								LT_InLine.getM_ProductionBatch_ID(), null);
						gRN_Value.setValue("" + batch.getDocumentNo());
						AttributeField.setValue(batch.getBatchDocumentNo());
						MRNQtyvalue.setValue("" + batch.getTargetQty());
						MRNQtylbl.setValue("Target Quantity");
						Attributevalue.setValue("Batch No");
						// end

						if (lt_labTest_ID < 1) {
							error = false;
							FDialog.error(m_WindowNo, form, "Error", "Test not define for this product. Name: "
									+ mProduct.getValue() + "-" + mProduct.getName());
							clearPanel();
							return;
						} else {
							
							X_LT_labTest LT_labTest = new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);

							// ====Bring from Rifat bhaia's code on 2019-10-29
							/*String sql = "select mfgDate,GuaranteeDate from SY_PP_BatchAssignment"
									+ " where SY_PP_BatchAssignment_ID=( select SY_PP_BatchAssignment_ID"
									+ " from pp_Order where documentNo='" + LT_InLine.getOrderNo() + "')";
							try {
								PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
								ResultSet rs = pstmt.executeQuery();
								while (rs.next()) {

									Date aa = (Date) rs.getDate(1);
									Timestamp dd = null;
									try {
										dd = new java.sql.Timestamp(aa.getTime());
										mgfdateFieldvalue.setValue(dd);
									} catch (Exception e2) {
										// TODO: handle exception
									}

									Date aa1 = (Date) rs.getDate(2);
									Timestamp dd1 = null;
									try {
										dd1 = new java.sql.Timestamp(aa1.getTime());
										expDatevalue.setValue(dd1);
									} catch (Exception e2) {
										// TODO: handle exception
									}

								}
								rs.close();
								pstmt.close();
							} catch (SQLException e1) {
								log.log(Level.SEVERE, sql.toString(), e1);
							}*/
							// ========End

							qcProdructValue.setValue("" + mProduct.getValue() + "-" + mProduct.getName());
							qcuomValue.setValue("" + mProduct.getUOMSymbol());
							testNamevalue.setValue("" + LT_labTest.getName());

							// gRN_Value.setValue(""+LT_InLine.getSY_PP_BatchAssignment_ID()+"|"+LT_InLine.getOrderNo());
							SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
							String aa2 = "" + dateFormat.format(samreg.getDate1());
							sampledatevalue.setValue("" + aa2);
							// sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
							// qcSampleqtyValue.setValue(""+samreg.getSampleQty());
							qcRecordValue.setValue("" + samreg.getDocumentNo());
							// mgfdateFieldvalue.setReadWrite(true);
							testStartDatevalue.setReadWrite(true);

							addProductLines(LT_InLine.getM_Product_ID());
							confirmPanel.setEnabled("Ok", true);
						}
					} else {
						error = true;
						FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
						clearPanel();
						return;
					}
				}
			} else {
				error = true;
				FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
				clearPanel();
				return;
			}
		}
		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();

				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();
					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();
							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			// //////////////////////////////my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
			// =================
		else if (source == classField) {
			M_Product_Class1_ID = 0;
			ListItem sampleFieldLIST = classField.getSelectedItem();
			KeyNamePair sampleFieldKeyNamePair = null;
			Object sampleFieldvalue = null;

			if (sampleFieldLIST != null) {
				sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
				sampleFieldvalue = sampleFieldKeyNamePair.getKey();

				M_Product_Class1_ID = Integer.valueOf(sampleFieldvalue + "").intValue();
			}

			confirmPanel.setEnabled("Ok", false);
			m_selectionList.clear();
			testanalisisList.clear();
			numberBoxList.clear();
			bpList.clear();
			statusField.removeAllItems();
			boolean error = false;
			testPropertyList.clear();
			testanalisisList.clear();
			mgfdateFieldvalue.setValue(null);
			testStartDatevalue.setValue(null);
			expDatevalue.setValue(null);
			testEndDatevalue.setValue(null);

			mgfdateFieldvalue.setReadWrite(false);
			testStartDatevalue.setReadWrite(false);
			lt_labTest_ID = 0;
			LT_SampleRegistration_ID = 0;
			potencyNumberEditor.setValue(null);
			potencyNumberEditor.setReadWrite(false);
			description.setValue(null);

			qcProdructValue.setValue("");
			qcuomValue.setValue("");
			testNamevalue.setValue("");
			sampledatevalue.setValue("");
			qcRecordValue.setValue("");
			sampleQtyvalue.setValue("");
			qcSampleqtyValue.setValue("");
			gRN_Value.setValue("");
			AttributeField.setValue("");
			sampleRegno.removeAllItems();
			KeyNamePair[] SampleKeyNamePair = getSampleNo();
			for (int i = 0; i < SampleKeyNamePair.length; i++) {
				sampleRegno.appendItem(SampleKeyNamePair[i].getName(), SampleKeyNamePair[i]);
			}
			clearPanel();

		} else if (source == QtyPassValue) {

			if (MRNQtyvalue.getValue() == null || MRNQtyvalue.getValue().equals("null")
					|| MRNQtyvalue.getValue().isEmpty()) {
				QtyPassValue.setValue(Env.ZERO.setScale(0));
				FDialog.error(m_WindowNo, form, "Error", "GRN Qty not found.");
				return;
			}
			System.out.println("test:" + MRNQtyvalue.getValue());

			BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
			BigDecimal enteredQty = (BigDecimal) QtyPassValue.getValue();

			if (enteredQty.compareTo(MRNQty) == 1) {
				QtyPassValue.setValue(Env.ZERO.setScale(0));
				FDialog.error(m_WindowNo, form, "Error", "Please Enter  Valid Pass Qty.");
				return;
			}
		}
		// =====complete analysis
		else if (source == completebtn) {
			String batchNO = "";
			// batchNO = (String) sampleNoTextBox.getValue();
			String LT_SampleRegistration = "";
			ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
			KeyNamePair sampleFieldKeyNamePair = null;
			Object sampleFieldvalue = null;

			if (sampleFieldLIST != null) {
				sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
				sampleFieldvalue = sampleFieldKeyNamePair.getKey();

				batchNO = sampleFieldKeyNamePair.getName();

				if (batchNO.contains("_")) {
					batchNO = batchNO.split("_")[1];
				}

			}

			System.out.println(batchNO.length());
			if (batchNO.length() < 1) {
				FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
				return;
			}

			ListItem listitemTimeField = statusField.getSelectedItem();
			int syatus_ID = 0;
			Object timeFieldvalue = null;
			KeyNamePair timeFieldKeyNamePair = null;
			if (listitemTimeField != null) {
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue = timeFieldKeyNamePair.getKey();
				syatus_ID = Integer.valueOf(timeFieldvalue + "").intValue();
			}
			X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
			int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
			MProduct mProduct = null;
			if (sampletype.compareTo("1") == 0) {
				X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
				mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
			}
			if (sampletype.compareTo("2") == 0) {
				X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
				mProduct = new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
			}

			BigDecimal potencyamt = Env.ZERO;
			BigDecimal result = Env.ZERO;

			Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
			Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
			Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
			Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
			if (testStartDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Analysis Date Date not found.");
				return;
			}
			// --Ayesha as rakib vhai said
			if (sampletype.compareTo("1") == 0) {
				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}
			}
			// end
			if (syatus_ID > 0) {

				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}

				if (expDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Expire Date not found.");
					return;
				}			
			}
			try {
				// WNumberEditor potency=(WNumberEditor)potencyNumberEditor.getValue();
				potencyamt = (BigDecimal) potencyNumberEditor.getValue();
				if (potencyamt.compareTo(Env.ZERO) == -1) {
					FDialog.error(m_WindowNo, form, "Error", "Potency should be grater then zero.");
					return;
				}
			} catch (Exception e3) {
				System.out.println();
				// TODO: handle exception
			}

			if (testanalisisList.size() > 0) {
				
				boolean isselected = false;

				for (int i = 0; i < testPropertyList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isselected = true;
						Vector productLine = (Vector) testPropertyList.get(i);
						String testtype = "" + productLine.get(2);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							if (result == null) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							BigDecimal minval = (BigDecimal) productLine.get(4);
							BigDecimal maxval = new BigDecimal("" + productLine.get(5));

							if (result.compareTo(maxval) == 1 || result.compareTo(minval) == -1) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {

													} else {
														return;
													}
												}
											});
								} catch (Exception e6) {
									// TODO: handle exception
								}
							}
						}
						if (testtype.compareTo("B") == 0) {
							Listbox timeField = new Listbox();
							timeField = (Listbox) numberBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval < 1) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							if (labstd.compareTo("Y") == 0) {
								if (resultval != 1) {
									if (syatus_ID == 1) {
										FDialog.error(m_WindowNo, form, "Error",
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + "<br> So Status Passed not corrcet.");
										return;
									}
									
									try {
										FDialog.ask(m_WindowNo, form,
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + " <br> press OK if continued!",
												new Callback<Boolean>() {

													@Override
													public void onCallback(Boolean result) {
														if (result) {
														} else {
															return;
														}
													}
												});
									} catch (Exception e3) {
										// TODO: handle exception
									}
								}
							}
							if (labstd.compareTo("N") == 0) {
								if (resultval != 2) {
									if (syatus_ID == 1) {
										FDialog.error(m_WindowNo, form, "Error",
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + "<br> So Status Passed not corrcet.");
										return;
									}
									
									try {
										FDialog.ask(m_WindowNo, form,
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + " <br> press OK if continued!",
												new Callback<Boolean>() {

													@Override
													public void onCallback(Boolean result) {
														if (result) {

														} else {
															return;
														}
													}
												});
									} catch (Exception e5) {
										// TODO: handle exception
									}
								}
							}
						}
						if (testtype.compareTo("C") == 0) {
							Textbox des = new Textbox();
							des = (Textbox) numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							if (val != null) {
								if (val.length() < 2) {
									FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
									return;
								}
							} else {
								FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
								return;
							}
						}

						if (testtype.compareTo("L") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							if (result == null) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							BigDecimal maxval = new BigDecimal("" + productLine.get(5));

							if (result.compareTo(maxval) == 1) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								/*
								 * boolean ask = FDialog.ask(m_WindowNo, form,
								 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
								 * " <br> press OK if continued!"); if (!ask) { return; }
								 */
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {
													} else {
														return;
													}
												}
											});
								} catch (Exception e4) {
									// TODO: handle exception
								}

							}
							Listbox timeField = new Listbox();
							timeField = (Listbox) limitBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval < 1) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result limit. Test Name: " + lab);
								return;
							}
						}

						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						if (bpval < 1) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Tester Name. Test Name: " + lab);
							return;
						}

					}
				}
				if (!isselected) {
					// FDialog.error(m_WindowNo,form,"Error","<font color=red face=verdana> select
					// at least one record. ");
					// return;
				}
				if (syatus_ID > 0) {

					String givenMovementList_msg = "<b><font size=3.5>Remaining TEST PARAMETERS. <br>If continued press Yes...</font></b>";
					givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
							+ "<td BGCOLOR='#FFA07A'><font size=2>TEST PARAMETERS</font></td>"
							+ "<td BGCOLOR='#FFA07A' colspan=2><font size=2>" + "SPECIFICATIONS" + "</font></td>"
							+ "</tr>";
					Boolean isenter = false;
					for (int i = 0; i < testPropertyList.size(); i++) {
						Vector productLine = (Vector) testPropertyList.get(i);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							if (bpval == -1) {
								isenter = true;
								givenMovementList_msg = givenMovementList_msg
										// + "<table border='1'>"
										+ "<tr>" + "<td BGCOLOR='#339999'><font size=3>" + lab + "</font></td>"
										+ "<td BGCOLOR='#339999'><font size=3>" + labstd + "</font></td>" + "</tr>";
							}
						}
					}
					if (isenter) {
						/*
						 * boolean ask = FDialog.ask(m_WindowNo, form, ""+givenMovementList_msg); if
						 * (!ask) { return; }
						 */
						try {
							FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
									} else {
										return;
									}
								}
							});
						} catch (Exception e7) {
							// TODO: handle exception
						}

					}
				}

			} else {

				boolean isselected = false;

				for (int i = 0; i < testPropertyList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isselected = true;
						Vector productLine = (Vector) testPropertyList.get(i);
						String testtype = "" + productLine.get(2);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							if (result == null) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							BigDecimal minval = (BigDecimal) productLine.get(4);
							BigDecimal maxval = new BigDecimal("" + productLine.get(5));

							if (result.compareTo(maxval) == 1 || result.compareTo(minval) == -1) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								/*
								 * boolean ask = FDialog.ask(m_WindowNo, form,
								 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
								 * " <br> press OK if continued!"); if (!ask) { return; }
								 */
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {

													} else {
														return;
													}
												}
											});
								} catch (Exception e6) {
									// TODO: handle exception
								}
							}
						}
						if (testtype.compareTo("B") == 0) {
							Listbox timeField = new Listbox();
							timeField = (Listbox) numberBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval < 1) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							if (labstd.compareTo("Y") == 0) {
								if (resultval != 1) {
									if (syatus_ID == 1) {
										FDialog.error(m_WindowNo, form, "Error",
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + "<br> So Status Passed not corrcet.");
										return;
									}
									/*
									 * boolean ask = FDialog.ask(m_WindowNo, form,
									 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
									 * " <br> press OK if continued!"); if (!ask) { return; }
									 */
									try {
										FDialog.ask(m_WindowNo, form,
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + " <br> press OK if continued!",
												new Callback<Boolean>() {

													@Override
													public void onCallback(Boolean result) {
														if (result) {
														} else {
															return;
														}
													}
												});
									} catch (Exception e3) {
										// TODO: handle exception
									}
								}
							}
							if (labstd.compareTo("N") == 0) {
								if (resultval != 2) {
									if (syatus_ID == 1) {
										FDialog.error(m_WindowNo, form, "Error",
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + "<br> So Status Passed not corrcet.");
										return;
									}
									/*
									 * boolean ask = FDialog.ask(m_WindowNo, form,
									 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
									 * " <br> press OK if continued!"); if (!ask) { return; }
									 */
									try {
										FDialog.ask(m_WindowNo, form,
												"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "
														+ lab + "" + " <br> press OK if continued!",
												new Callback<Boolean>() {

													@Override
													public void onCallback(Boolean result) {
														if (result) {

														} else {
															return;
														}
													}
												});
									} catch (Exception e5) {
										// TODO: handle exception
									}
								}
							}
						}
						if (testtype.compareTo("C") == 0) {
							Textbox des = new Textbox();
							des = (Textbox) numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							if (val != null) {
								if (val.length() < 2) {
									FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
									return;
								}
							} else {
								FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
								return;
							}
						}

						if (testtype.compareTo("L") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							if (result == null) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
								return;
							}
							BigDecimal maxval = new BigDecimal("" + productLine.get(5));

							if (result.compareTo(maxval) == 1) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								/*
								 * boolean ask = FDialog.ask(m_WindowNo, form,
								 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
								 * " <br> press OK if continued!"); if (!ask) { return; }
								 */
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {
													} else {
														return;
													}
												}
											});
								} catch (Exception e4) {
									// TODO: handle exception
								}

							}
							Listbox timeField = new Listbox();
							timeField = (Listbox) limitBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval < 1) {
								FDialog.error(m_WindowNo, form, "Error", "Enter test result limit. Test Name: " + lab);
								return;
							}
						}

						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						if (bpval < 1) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Tester Name. Test Name: " + lab);
							return;
						}

					}
				}
				if (!isselected) {
					FDialog.error(m_WindowNo, form, "Error",
							"<font color=red face=verdana> select at least one record. ");
					return;
				}
				if (syatus_ID > 0) {

					String givenMovementList_msg = "<b><font size=3.5>Remaining TEST PARAMETERS. <br>If continued press Yes...</font></b>";
					givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
							+ "<td BGCOLOR='#FFA07A'><font size=2>TEST PARAMETERS</font></td>"
							+ "<td BGCOLOR='#FFA07A' colspan=2><font size=2>" + "SPECIFICATIONS" + "</font></td>"
							+ "</tr>";
					Boolean isenter = false;
					for (int i = 0; i < testPropertyList.size(); i++) {
						Vector productLine = (Vector) testPropertyList.get(i);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							if (bpval == -1) {
								isenter = true;
								givenMovementList_msg = givenMovementList_msg
										// + "<table border='1'>"
										+ "<tr>" + "<td BGCOLOR='#339999'><font size=3>" + lab + "</font></td>"
										+ "<td BGCOLOR='#339999'><font size=3>" + labstd + "</font></td>" + "</tr>";
							}
						}
					}
					if (isenter) {
						/*
						 * boolean ask = FDialog.ask(m_WindowNo, form, ""+givenMovementList_msg); if
						 * (!ask) { return; }
						 */
						try {
							FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
									} else {
										return;
									}
								}
							});
						} catch (Exception e7) {
							// TODO: handle exception
						}

					}
				}
			}

			if (sampletype.compareTo("1") == 0) {

				BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
				if (MRNQty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "GRN Qty not found");
					return;
				}

				BigDecimal passQty = (BigDecimal) QtyPassValue.getValue();
				if (passQty != null && passQty.compareTo(Env.ZERO) < 0) {
					FDialog.error(m_WindowNo, form, "Error", "Pass Qty not found.");
					return;
				}
			}

			try {
				FDialog.ask(m_WindowNo, form, "Are you want to Complete QC Test Result. <br> QC Ref NO " + batchNO,
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										completeAnalysis();
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
								}
							}
						});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		}
		// ==========

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			analysis_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				// createMainPanel();
				// enableOK();
			}
		}
	} // actionPerformed

	String sampletype = "";

	private int getbatchID(String LT_SampleRegistration) {
		int batchID = 0;
		sampletype = "";
		// ==============Changed by Shusmita on 2019-09-17 " QCRecordNO =
		// '"+LT_SampleRegistration+"'";
		String sql = " Select LT_SampleRegistration_ID,sampletype from LT_SampleRegistration where processed='Y' and " +
		// " QCRecordNO = '"+LT_SampleRegistration+"'";
		// //LTLT_SampleRegistration_ID="+LT_SampleRegistration+"";
				" DocumentNo = '" + LT_SampleRegistration + "'"; // LTLT_SampleRegistration_ID="+LT_SampleRegistration+"";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				batchID = rs.getInt(1);
				sampletype = rs.getString(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return batchID;
	}

	private ArrayList getAnalisisdetails(String LT_SampleRegistration) {

		ArrayList data1 = new ArrayList();
		String sql = " select AL.LT_Test_Property_ID,tp.name,tp.LT_Test_Property_type,"
				+ " case when tp.LT_Test_Property_type='B' then al.boolean"
				+ " when tp.LT_Test_Property_type='C' then al.testresult"
				+ " when tp.LT_Test_Property_type='L' then al.testresult"
				+ " when tp.LT_Test_Property_type='P' then  CAST(al.numberpercent AS varchar(20))"
				+ " when tp.LT_Test_Property_type='N' then CAST(al.numberpercent AS varchar(20)) end as stand ,"
				+ " a.LT_labTest_ID,a.m_product_ID,a.date1,a.dateto,a.potency,a.guaranteedate,LT_Tester_ID"
				+ ",status,MFGDate,COALESCE(note,' '),al.lt_analysis_ID,al.lt_analysisLine_ID,a.retestDate,a.createdBy "
				+ ", coalesce(a.QtyPass,0) " + " from LT_SampleRegistration s "
				+ " join lt_analysis a on(a.LT_SampleRegistration_ID=s.LT_SampleRegistration_ID)"
				+ " left join lt_analysisLine al on(a.lt_analysis_ID=al.lt_analysis_ID and al.isactive='Y')"
				+ " left join LT_Test_Property tp on (tp.LT_Test_Property_ID=al.LT_Test_Property_ID)"
				+ " where s.DocumentNo = '" + LT_SampleRegistration + "'"; // s.LT_SampleRegistration_ID="+LT_SampleRegistration;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getInt(5));
				line.add(rs.getInt(6));
				line.add(rs.getDate(7));
				line.add(rs.getDate(8));
				line.add(rs.getInt(9));
				line.add(rs.getDate(10));
				line.add(rs.getInt(11));
				line.add(rs.getString(12));
				line.add(rs.getDate(13));
				line.add(rs.getString(14));
				line.add(rs.getInt(15));
				line.add(rs.getInt(16));
				line.add(rs.getDate(17)); // =============Added by Shusmita on 2019-09-17
				line.add(rs.getInt(18)); // =============Added by Shusmita on 2019-09-17
				line.add(rs.getBigDecimal(19)); // =============Added by Ayesha for passQty
				data1.add(line);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data1;
	}

	private int getlabTestID(int M_Product_ID) {
		int lt_labTest_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " " + " Select l.lt_labTest_ID from M_Product m"
				+ " join lt_labTest l on (l.lt_labTest_ID=m.lt_labTest_ID)" + " where l.AD_Client_ID=" + AD_Client_ID
				+ " and m.M_Product_ID=" + M_Product_ID + "";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				lt_labTest_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return lt_labTest_ID;
	}

	public void addProductLines(int m_Product_ID) {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}
		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		testPropertyList.clear();
		limitBoxList.clear();

		productColRow = productRows.newRow();

		Label t = new Label("Select");// ELECT");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);

		t = new Label("Name");// AME");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Test Parameters");// EST PARAMETERS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Specifications");// PECIFICATIONS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Results");// ESULTS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Limit");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		t = new Label("Analyst Name");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Results"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		testPropertyList = getTestPropertyforProduct(m_Product_ID);

		if (testPropertyList != null && testPropertyList.size() > 0) {

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < testPropertyList.size(); i++) {
				Vector productLine = (Vector) testPropertyList.get(i);
				addDisplay(productLine, i);
			}
		}

		Caption title1 = new Caption(Msg.getMsg(Env.getCtx(), "Summary"));
		grptotalPanel.getChildren().clear();
		grptotalPanel.appendChild(title1);

		grptotalPanel.appendChild(productListPanel1);
		productListPanel1.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel1.appendChild(productLayout1);

		productRow1 = productRows1.newRow();
		// productRow1.appendChild(expDateLabel);
		// productRow1.appendChild(expDatevalue.getComponent());

		productRow1.appendChild(testStartDateLabel);
		productRow1.appendChild(testStartDatevalue.getComponent());
		testStartDateLabel.setStyle("font-weight: bold");

		productRow1.appendChild(QtyPasslbl);
		productRow1.appendChild(QtyPassValue);
		QtyPassValue.addEventListener(Events.ON_CHANGE, this);
		QtyPasslbl.setStyle("font-weight: bold");
		// productRow1.appendChild(potencyLabel);
		// productRow1.appendChild(potencyNumberEditor.getComponent());

		productRow1 = productRows1.newRow();
		// productRow1.appendChild(testEndDateLabel);
		// productRow1.appendChild(testEndDatevalue.getComponent());
		productRow1.appendChild(testByLabel);
		productRow1.appendChild(testByvalue);
		int testBy_ID = Env.getAD_User_ID(Env.getCtx());
		if (testBy_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), testBy_ID, null);
			// dd= new java.sql.Timestamp(aa.getTime());
			testByvalue.setValue(usr.getName());
		}
		testByLabel.setStyle("font-weight: bold");

		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("time");
		KeyNamePair[] timePair = null;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add(new KeyNamePair(-1, ""));
		list1.add(new KeyNamePair(1, "Passed"));
		list1.add(new KeyNamePair(2, "Reject"));
		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
		list1.toArray(retValue1);
		timePair = retValue1;
		for (int i = 0; i < timePair.length; i++) {
			statusField.appendItem(timePair[i].getName(), timePair[i]);
		}
		statusField.setEnabled(false);
		statusLabel.setStyle("font-weight: bold");

		// productRow1.appendChild(statusLabel);
		// productRow1.appendChild(statusField);

	} // addBOMLines

	private ArrayList getTestPropertyforProduct(int m_product_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" Select tp.LT_Test_Property_ID,tp.name,tp.LT_Test_Property_type,"
				+ "case when tp.LT_Test_Property_type='B' then ll.boolean when tp.LT_Test_Property_type='C' then ll.standard"
				+ " when tp.LT_Test_Property_type='P' then ll.minvalue||' to '||ll.maxvalue"
				+ " when tp.LT_Test_Property_type='N'then ll.minvalue||' to '||ll.maxvalue"
				+ " when tp.LT_Test_Property_type = 'L' then ll.maxvalue || '  ' || ll.limitoperator "// @Added by
																										// Ayesha
				+ " end as stand," + "  ll.minvalue,ll.maxvalue ,ll.name " + " from m_product p"
				+ " join lt_labtest l on (p.lt_labtest_ID=l.lt_labtest_ID)"
				+ " join lt_labtestline ll on (ll.lt_labtest_ID=l.lt_labtest_ID)"
				+ " join LT_Test_Property tp on (tp.LT_Test_Property_ID=ll.LT_Test_Property_ID)"
				+ " where tp.isactive='Y' AND tp.AD_Client_ID=" + AD_Client_ID + " and l.lt_labtest_ID=" + lt_labTest_ID
				+ " and p.m_product_ID=" + m_product_ID + " order by tp.LT_Test_Property_type");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
				line.add(rs.getString(7));
				data.add(line);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;
	}

	private ArrayList getTestProperty(int lt_labTest_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" Select tp.LT_Test_Property_ID,tp.name,tp.LT_Test_Property_type,"
				+ "case when tp.LT_Test_Property_type='B' then ll.boolean when tp.LT_Test_Property_type='C' then ll.standard"
				+ " when tp.LT_Test_Property_type='P' then ll.minvalue||' to '||ll.maxvalue"
				+ " when tp.LT_Test_Property_type='L' then ll.maxvalue||' '||ll.limitoperator "
				+ " when tp.LT_Test_Property_type='N'then ll.minvalue||' to '||ll.maxvalue end as stand,ll.minvalue,ll.maxvalue, ll.name"
				+ " from lt_labtest l" + " join lt_labtestline ll on (ll.lt_labtest_ID=l.lt_labtest_ID)"
				+ " join LT_Test_Property tp on (tp.LT_Test_Property_ID=ll.LT_Test_Property_ID)"
				+ " where tp.isactive='Y' AND tp.AD_Client_ID=" + AD_Client_ID + " and l.lt_labtest_ID=" + lt_labTest_ID
				+ " order by tp.LT_Test_Property_type");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
				line.add(rs.getString(7));// name
				data.add(line);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;
	}

	private void addDisplay(Vector productLine, int c) {

		productRow = productRows.newRow();
	
		Checkbox cb = new Checkbox();
		boolean selected = true;
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		String name = "" + productLine.get(6);
		Label nlabel = new Label(name);
		nlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(nlabel, 2);

		String lab = "" + productLine.get(1);
		Label prodlabel = new Label(lab);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel, 2);

		String lab1 = "" + productLine.get(3);
		Label prodlabel1 = new Label(lab1);
		prodlabel1.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel1, 2);

		String testtype = "" + productLine.get(2);

		if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
			WNumberEditor actualQty = new WNumberEditor();
			numberBoxList.add(actualQty);
			productRow.appendCellChild(actualQty.getComponent(), 2);
			actualQty.setReadWrite(false);
		}
		if (testtype.compareTo("B") == 0) {
			Listbox timeField = new Listbox();
			timeField.setRows(1);
			timeField.setMold("select");
			timeField.setName("time");
			KeyNamePair[] timePair = null;
			ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
			list1.add(new KeyNamePair(-1, "-Select-"));
			list1.add(new KeyNamePair(1, "Yes"));
			list1.add(new KeyNamePair(2, "No"));
			KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
			list1.toArray(retValue1);
			timePair = retValue1;
			for (int i = 0; i < timePair.length; i++) {
				timeField.appendItem(timePair[i].getName(), timePair[i]);
			}
			productRow.appendCellChild(timeField, 2);
			numberBoxList.add(timeField);
			timeField.setEnabled(false);

		}
		if (testtype.compareTo("C") == 0) {
			Textbox des = new Textbox();
			des.setMultiline(true);
			des.setStyle("width:200px;height:20px;left:0%");
			numberBoxList.add(des);
			productRow.appendCellChild(des, 2);
			des.setReadonly(true);
		}
		if (testtype.compareTo("L") == 0) {

			WNumberEditor actualQty = new WNumberEditor();
			numberBoxList.add(actualQty);
			productRow.appendCellChild(actualQty.getComponent(), 2);
			actualQty.setReadWrite(false);

		}

		Listbox limitField = new Listbox();
		limitField.setRows(1);
		limitField.setMold("select");
		limitField.setName("limit");
		KeyNamePair[] timePair = null;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add(new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, ">"));
		list1.add(new KeyNamePair(2, ">="));
		list1.add(new KeyNamePair(3, "<"));
		list1.add(new KeyNamePair(4, "<="));
		list1.add(new KeyNamePair(5, "="));
		list1.add(new KeyNamePair(6, "!="));
		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
		list1.toArray(retValue1);
		timePair = retValue1;
		for (int i = 0; i < timePair.length; i++) {
			limitField.appendItem(timePair[i].getName(), timePair[i]);
		}
		productRow.appendCellChild(limitField, 2);
		limitBoxList.add(limitField);
		limitField.setEnabled(false);

		Listbox endLocField1 = new Listbox();
		KeyNamePair[] endLocKeyNamePair = getBP();
		endLocField1.setRows(1);
		endLocField1.setMold("select");

		for (int i = 0; i < endLocKeyNamePair.length; i++) {
			endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
		}
		bpList.add(endLocField1);
		endLocField1.setEnabled(false);
		productRow.appendCellChild(endLocField1, 2);

	} // addDisplay

	int LT_analysis_ID = 0;

	private void addDisplayanalisis(Vector productLine, int c) {

		productRow = productRows.newRow();

		// if(c%2==0)
		// productRow.setStyle("background:#FF99CC");
		// else
		// productRow.setStyle("background:#99CC99");
		int found = -1;
		int lt_Test_Property_ID = ((Integer) productLine.get(0)).intValue();
		for (int i = 0; i < testanalisisList.size(); i++) {
			Vector productLine1 = (Vector) testanalisisList.get(i);
			int LT_Test_Property_ID = ((Integer) productLine1.get(0)).intValue();
			if (LT_Test_Property_ID == lt_Test_Property_ID) {
				found = i;
				LT_analysis_ID = ((Integer) productLine1.get(14)).intValue();
				int LT_analysisline_ID = ((Integer) productLine1.get(15)).intValue();
				// productLine.add(6, LT_analysisline_ID);
				productLine.add(7, LT_analysisline_ID);
			}
		}

		Checkbox cb = new Checkbox();
		boolean selected = true;
		if (c == 0)
			cb.setEnabled(true);
		else {
			cb.setEnabled(false);
		}
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		String name = "" + productLine.get(6);
		Label nlabel = new Label(name);
		nlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(nlabel, 2);

		String lab = "" + productLine.get(1);
		Label prodlabel = new Label(lab);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel, 2);

		String lab1 = "" + productLine.get(3);
		Label prodlabel1 = new Label(lab1);
		prodlabel1.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel1, 2);

		String testtype = "" + productLine.get(2);

		if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
			WNumberEditor actualQty = new WNumberEditor();
			if (found > -1) {
				Vector productLine1 = (Vector) testanalisisList.get(found);
				actualQty.setValue("" + productLine1.get(3));
			}
			numberBoxList.add(actualQty);
			productRow.appendCellChild(actualQty.getComponent(), 2);
			actualQty.setReadWrite(false);
		}
		if (testtype.compareTo("B") == 0) {
			Listbox timeField = new Listbox();
			timeField.setRows(1);
			timeField.setMold("select");
			timeField.setName("time");
			KeyNamePair[] timePair = null;
			ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
			list1.add(new KeyNamePair(-1, "-Select-"));
			list1.add(new KeyNamePair(1, "Yes"));
			list1.add(new KeyNamePair(2, "No"));
			KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
			list1.toArray(retValue1);
			timePair = retValue1;
			for (int i = 0; i < timePair.length; i++) {
				timeField.appendItem(timePair[i].getName(), timePair[i]);
			}
			if (found > -1) {
				Vector productLine1 = (Vector) testanalisisList.get(found);
				String val = (String) productLine1.get(3);
				if (val != null)
					if (val.compareTo("Y") == 0) {
						timeField.setSelectedIndex(1);
					}
				if (val.compareTo("N") == 0) {
					timeField.setSelectedIndex(2);
				}
			}

			productRow.appendCellChild(timeField, 2);
			numberBoxList.add(timeField);
			timeField.setEnabled(false);

		}
		if (testtype.compareTo("C") == 0) {
			Textbox des = new Textbox();
			des.setMultiline(true);
			des.setStyle("width:200px;height:20px;left:0%");
			numberBoxList.add(des);
			productRow.appendCellChild(des, 2);
			des.setReadonly(true);
			if (found > -1) {
				Vector productLine1 = (Vector) testanalisisList.get(found);
				String val = (String) productLine1.get(3);
				des.setValue(val);
			}
		}
		if (testtype.compareTo("L") == 0) {

			WNumberEditor actualQty = new WNumberEditor();
			numberBoxList.add(actualQty);
			productRow.appendCellChild(actualQty.getComponent(), 2);
			actualQty.setReadWrite(false);

			if (found > -1) {
				Vector productLine1 = (Vector) testanalisisList.get(found);
				String val = (String) productLine1.get(3);

				if (val != null) {
					actualQty.setValue(val.split(";")[0]);

				}
			}

		}

		Listbox limitField = new Listbox();
		limitField.setRows(1);
		limitField.setMold("select");
		limitField.setName("limit");
		KeyNamePair[] timePair = null;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add(new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, ">"));
		list1.add(new KeyNamePair(2, ">="));
		list1.add(new KeyNamePair(3, "<"));
		list1.add(new KeyNamePair(4, "<="));
		list1.add(new KeyNamePair(5, "="));
		list1.add(new KeyNamePair(6, "!="));
		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
		list1.toArray(retValue1);
		timePair = retValue1;
		for (int i = 0; i < timePair.length; i++) {
			limitField.appendItem(timePair[i].getName(), timePair[i]);
		}
		productRow.appendCellChild(limitField, 2);
		limitBoxList.add(limitField);
		limitField.setEnabled(false);

		if (testtype.compareTo("L") == 0) {
			if (found > -1) {
				Vector productLine1 = (Vector) testanalisisList.get(found);
				String val = (String) productLine1.get(3);
				// actualQty.setValue(val.split(";")[0]);
				if (val != null) {
					String limit = val.split(";")[1];

					if (limit.compareTo(">") == 0) {
						limitField.setSelectedIndex(1);
					}
					if (limit.compareTo(">=") == 0) {
						limitField.setSelectedIndex(2);
					}
					if (limit.compareTo("<") == 0) {
						limitField.setSelectedIndex(3);
					}
					if (limit.compareTo("<=") == 0) {
						limitField.setSelectedIndex(4);
					}
					if (limit.compareTo("=") == 0) {
						limitField.setSelectedIndex(5);
					}
					if (limit.compareTo("!=") == 0) {
						limitField.setSelectedIndex(6);
					}
				}
			}
		}

		Listbox endLocField1 = new Listbox();
		KeyNamePair[] endLocKeyNamePair = getBP();
		endLocField1.setRows(1);
		endLocField1.setMold("select");
		int select = 0;
		int lt_Tester_ID = 0;
		if (found > -1) {
			Vector productLine1 = (Vector) testanalisisList.get(found);
			lt_Tester_ID = ((Integer) productLine1.get(10)).intValue();
		}
		for (int i = 0; i < endLocKeyNamePair.length; i++) {
			endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
			if (endLocKeyNamePair[i].getKey() != -1) {
				int Id = endLocKeyNamePair[i].getKey();
				if (Id == lt_Tester_ID) {
					select = i;
				}
			}

		}
		if (found > -1) {
			endLocField1.setSelectedIndex(select);
		}
		bpList.add(endLocField1);
		endLocField1.setEnabled(false);
		productRow.appendCellChild(endLocField1, 2);

	} // addDisplay

	private KeyNamePair[] getBP() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " select lt.lt_tester_ID,bp.name " + "	from lt_tester lt "
				+ "join c_bpartner bp on(lt.c_bpartner_ID = bp.c_bpartner_ID)"
				+ " where lt.isactive='Y' AND lt.AD_Client_ID=" + AD_Client_ID + " order by bp.name ";

		/*
		 * +" select lt_tester_ID,name " +
		 * "	from lt_tester where isactive='Y' AND AD_Client_ID=" +AD_Client_ID+
		 * " order by name ";
		 */

		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);

	} // getEmployee

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void analysis_isCheck() {
		try {

			// String batchNO = "";
			// batchNO = (String) sampleNoTextBox.getValue();

			String batchNO = "";
			// batchNO = (String) sampleNoTextBox.getValue();
			String LT_SampleRegistration = "";
			ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
			KeyNamePair sampleFieldKeyNamePair = null;
			Object sampleFieldvalue = null;

			if (sampleFieldLIST != null) {
				sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
				sampleFieldvalue = sampleFieldKeyNamePair.getKey();

				batchNO = sampleFieldKeyNamePair.getName();

				if (batchNO.contains("_")) {
					batchNO = batchNO.split("_")[1];
				}
			}

			System.out.println(batchNO.length());
			if (batchNO.length() < 1) {
				FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
				return;
			}
			ListItem listitemTimeField = statusField.getSelectedItem();
			int syatus_ID = 0;
			Object timeFieldvalue = null;
			KeyNamePair timeFieldKeyNamePair = null;
			if (listitemTimeField != null) {
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue = timeFieldKeyNamePair.getKey();
				syatus_ID = Integer.valueOf(timeFieldvalue + "").intValue();
			}
			X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
			int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
			MProduct mProduct = null;
			if (sampletype.compareTo("1") == 0) {
				X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
				mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
			}
			if (sampletype.compareTo("2") == 0) {
				X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
				mProduct = new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
			}

			BigDecimal potencyamt = Env.ZERO;
			BigDecimal result = Env.ZERO;

			Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
			Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
			Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
			Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
			if (testStartDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Analysis Date Date not found.");
				return;
			}
			// --Ayesha as rakib vhai said
			if (sampletype.compareTo("1") == 0) {
				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}
			}
			// end
			if (syatus_ID > 0) {

				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}

				if (expDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Expire Date not found.");
					return;
				}

				/*
				 * if(testendDateTrx==null){ FDialog.error(m_WindowNo, this,
				 * "Error","Test Start Date not found."); return; }
				 */
				/*
				 * try{ String Classification=mProduct.getClassification();
				 * if(mProduct.getClassification().compareTo("Active")==0){
				 * potencyamt=(BigDecimal) potencyNumberEditor.getValue();
				 * if(potencyamt.compareTo(Env.ZERO)!=1){ FDialog.error(m_WindowNo, form,
				 * "Error","Potency should be grater then zero."); return; } } } catch
				 * (Exception e11) { FDialog.error(m_WindowNo, form,
				 * "Error","Product Classification not found."); return; }
				 */
			}
			try {
				// WNumberEditor potency=(WNumberEditor)potencyNumberEditor.getValue();
				potencyamt = (BigDecimal) potencyNumberEditor.getValue();
				if (potencyamt.compareTo(Env.ZERO) == -1) {
					FDialog.error(m_WindowNo, form, "Error", "Potency should be grater then zero.");
					return;
				}
			} catch (Exception e) {
				System.out.println();
				// TODO: handle exception
			}

			boolean isselected = false;
			for (int i = 0; i < testPropertyList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isselected = true;
					Vector productLine = (Vector) testPropertyList.get(i);
					String testtype = "" + productLine.get(2);
					String lab = "" + productLine.get(1);
					String labstd = "" + productLine.get(3);
					if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
						WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
						result = (BigDecimal) movQty.getValue();
						if (result == null) {
							FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
							return;
						}
						BigDecimal minval = (BigDecimal) productLine.get(4);
						BigDecimal maxval = new BigDecimal("" + productLine.get(5));

						if (result.compareTo(maxval) == 1 || result.compareTo(minval) == -1) {
							if (syatus_ID == 1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab + ""
												+ "<br> So Status Passed not corrcet.");
								return;
							}
							/*
							 * boolean ask = FDialog.ask(m_WindowNo, form,
							 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
							 * " <br> press OK if continued!"); if (!ask) { return; }
							 */
							try {
								FDialog.ask(m_WindowNo, form,
										"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab + ""
												+ " <br> press OK if continued!",
										new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {

												} else {
													return;
												}
											}
										});
							} catch (Exception e) {
								// TODO: handle exception
							}
						}
					}
					if (testtype.compareTo("B") == 0) {
						Listbox timeField = new Listbox();
						timeField = (Listbox) numberBoxList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int resultval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						if (resultval < 1) {
							FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
							return;
						}
						if (labstd.compareTo("Y") == 0) {
							if (resultval != 1) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								/*
								 * boolean ask = FDialog.ask(m_WindowNo, form,
								 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
								 * " <br> press OK if continued!"); if (!ask) { return; }
								 */
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {
													} else {
														return;
													}
												}
											});
								} catch (Exception e) {
									// TODO: handle exception
								}
							}
						}
						if (labstd.compareTo("N") == 0) {
							if (resultval != 2) {
								if (syatus_ID == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + "<br> So Status Passed not corrcet.");
									return;
								}
								/*
								 * boolean ask = FDialog.ask(m_WindowNo, form,
								 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
								 * " <br> press OK if continued!"); if (!ask) { return; }
								 */
								try {
									FDialog.ask(m_WindowNo, form,
											"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab
													+ "" + " <br> press OK if continued!",
											new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {

													} else {
														return;
													}
												}
											});
								} catch (Exception e) {
									// TODO: handle exception
								}
							}
						}
					}
					if (testtype.compareTo("C") == 0) {
						Textbox des = new Textbox();
						des = (Textbox) numberBoxList.get(i);
						String val = "";
						val = (String) des.getValue();
						if (val != null) {
							if (val.length() < 2) {
								FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
								return;
							}
						} else {
							FDialog.error(m_WindowNo, form, "Error", "enter test result. Test Name: " + lab);
							return;
						}
					}

					if (testtype.compareTo("L") == 0) {
						WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
						result = (BigDecimal) movQty.getValue();
						if (result == null) {
							FDialog.error(m_WindowNo, form, "Error", "Enter test result. Test Name: " + lab);
							return;
						}
						BigDecimal maxval = new BigDecimal("" + productLine.get(5));

						if (result.compareTo(maxval) == 1) {
							if (syatus_ID == 1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab + ""
												+ "<br> So Status Passed not corrcet.");
								return;
							}
							/*
							 * boolean ask = FDialog.ask(m_WindowNo, form,
							 * "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
							 * " <br> press OK if continued!"); if (!ask) { return; }
							 */
							try {
								FDialog.ask(m_WindowNo, form,
										"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: " + lab + ""
												+ " <br> press OK if continued!",
										new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {
												} else {
													return;
												}
											}
										});
							} catch (Exception e) {
								// TODO: handle exception
							}

						}
						Listbox timeField = new Listbox();
						timeField = (Listbox) limitBoxList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int resultval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						if (resultval < 1) {
							FDialog.error(m_WindowNo, form, "Error", "Enter test result limit. Test Name: " + lab);
							return;
						}
					}

					Listbox timeField = new Listbox();
					timeField = (Listbox) bpList.get(i);

					ListItem listitemTimeField1 = timeField.getSelectedItem();
					int bpval = 0;
					Object timeFieldvalue1 = null;
					KeyNamePair timeFieldKeyNamePair1 = null;
					if (listitemTimeField1 != null) {
						timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
						timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
						bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
					}
					if (bpval < 1) {
						FDialog.error(m_WindowNo, form, "Error", "Enter Tester Name. Test Name: " + lab);
						return;
					}

				}
			}
			if (!isselected) {
				FDialog.error(m_WindowNo, form, "Error", "<font color=red face=verdana> select at least one record. ");
				return;
			}
			if (syatus_ID > 0) {

				String givenMovementList_msg = "<b><font size=3.5>Remaining TEST PARAMETERS. <br>If continued press Yes...</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
						+ "<td BGCOLOR='#FFA07A'><font size=2>TEST PARAMETERS</font></td>"
						+ "<td BGCOLOR='#FFA07A' colspan=2><font size=2>" + "SPECIFICATIONS" + "</font></td>" + "</tr>";
				Boolean isenter = false;
				for (int i = 0; i < testPropertyList.size(); i++) {
					Vector productLine = (Vector) testPropertyList.get(i);
					String lab = "" + productLine.get(1);
					String labstd = "" + productLine.get(3);
					Listbox timeField = new Listbox();
					timeField = (Listbox) bpList.get(i);

					ListItem listitemTimeField1 = timeField.getSelectedItem();
					int bpval = 0;
					Object timeFieldvalue1 = null;
					KeyNamePair timeFieldKeyNamePair1 = null;
					if (listitemTimeField1 != null) {
						timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
						timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
						bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						if (bpval == -1) {
							isenter = true;
							givenMovementList_msg = givenMovementList_msg
									// + "<table border='1'>"
									+ "<tr>" + "<td BGCOLOR='#339999'><font size=3>" + lab + "</font></td>"
									+ "<td BGCOLOR='#339999'><font size=3>" + labstd + "</font></td>" + "</tr>";
						}
					}
				}
				if (isenter) {
					/*
					 * boolean ask = FDialog.ask(m_WindowNo, form, ""+givenMovementList_msg); if
					 * (!ask) { return; }
					 */
					try {
						FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
								} else {
									return;
								}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}

				}
			}

			if (sampletype.compareTo("1") == 0) {

				BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
				if (MRNQty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "GRN Qty not found");
					return;
				}

				BigDecimal passQty = (BigDecimal) QtyPassValue.getValue();
				if (passQty.compareTo(Env.ZERO) < 0) {
					FDialog.error(m_WindowNo, form, "Error", "Pass Qty not found.");
					return;
				}
			}

			/*
			 * boolean ask = FDialog.ask(m_WindowNo, form,
			 * "Are you want to save QC Test Result. <br> QC Ref NO "+batchNO); if (ask) {
			 * cmd_saveanalysisagain();
			 * 
			 * }
			 */
			try {
				FDialog.ask(m_WindowNo, form, "Are you want to save QC Test Result. <br> QC Ref NO " + batchNO,
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										cmd_saveanalysisagain();
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
								}
							}
						});
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}

	}

	private void cmd_saveanalysisagain() throws Exception {

		String batchNO = "";
		// batchNO = (String) sampleNoTextBox.getValue();
		String LT_SampleRegistration = "";
		ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
		KeyNamePair sampleFieldKeyNamePair = null;
		Object sampleFieldvalue = null;

		if (sampleFieldLIST != null) {
			sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
			sampleFieldvalue = sampleFieldKeyNamePair.getKey();

			batchNO = sampleFieldKeyNamePair.getName();
			if (batchNO.contains("_")) {
				batchNO = batchNO.split("_")[1];
			}
		}

		System.out.println(batchNO.length());
		if (batchNO.length() < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
			return;
		}
		ListItem statusFieldlist = statusField.getSelectedItem();
		int syatus_ID = 0;
		Object ststusvalue = null;
		KeyNamePair ststusFieldKeyNamePair = null;
		if (statusFieldlist != null) {
			ststusFieldKeyNamePair = (KeyNamePair) statusFieldlist.getValue();
			ststusvalue = ststusFieldKeyNamePair.getKey();
			syatus_ID = Integer.valueOf(ststusvalue + "").intValue();
		}
		X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
		MProduct mProduct = null;
		if (sampletype.compareTo("1") == 0) {
			X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
			mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
		}
		if (sampletype.compareTo("2") == 0) {
			X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
			mProduct = new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
		}
		lt_labTest_ID = getlabTestID(mProduct.get_ID());
		BigDecimal potencyamt = Env.ZERO;
		BigDecimal result = Env.ZERO;

		Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
		Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
		if (syatus_ID > 0) {

			if (sampletype.compareTo("1") == 0) {
				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}
				if (expDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Expire Date not found.");
					return;
				}
			}

			if (testStartDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Analysis Date not found.");
				return;
			}

			/*
			 * if(expDateTrx==null){ FDialog.error(m_WindowNo, form,
			 * "Error","Expire Date not found."); return; }
			 */

			/*
			 * if(testendDateTrx==null){ FDialog.error(m_WindowNo, this,
			 * "Error","Test Start Date not found."); return; }
			 */
			/*
			 * try{ String Classification=mProduct.getClassification();
			 * if(mProduct.getClassification().compareTo("Active")==0){
			 * potencyamt=(BigDecimal) potencyNumberEditor.getValue();
			 * if(potencyamt.compareTo(Env.ZERO)==-1){ FDialog.error(m_WindowNo, form,
			 * "Error","Potency should be grater then zero."); return; } } } catch
			 * (Exception e11) { FDialog.error(m_WindowNo, form,
			 * "Error","Product Classification not found."); return; }
			 */
		}
		try {
			potencyamt = (BigDecimal) potencyNumberEditor.getValue();
		} catch (Exception e) {
			potencyamt = Env.ZERO;
			// TODO: handle exception
		}

		MMovement mMovement = null;
		X_LT_Analysis anlysis = null;
		X_LT_AnalysisLine anlysisLine = null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		anlysis_ID = 0;
		Boolean iscommit = true;
		iscommit = true;
		info = "";
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName("WAnalisis"), true);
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

				anlysis = new X_LT_Analysis(Env.getCtx(), LT_analysis_ID, get_TrxName());

				if (LT_analysis_ID <= 0) {// for complete option by Ayesha
					String descriptn = (String) description.getValue();
					anlysis.setmfgDate(mfgDateTrx);
					anlysis.setDate1(testStartDateTrx);
					anlysis.setGuaranteeDate(expDateTrx);
					anlysis.setDateTo(testendDateTrx);
					anlysis.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
					anlysis.setM_Product_ID(mProduct.get_ID());
					anlysis.setLT_labTest_ID(lt_labTest_ID);
					anlysis.setpotency(potencyamt);
					anlysis.setNote(descriptn);
					anlysis.setAD_Org_ID(AD_Org_ID);
					if (reTestDatevalue.getValue() != null) {
						Timestamp reTestDateTrx = (Timestamp) reTestDatevalue.getValue();
						anlysis.setretestDate(reTestDateTrx);
					}

					boolean isSavemMovement = anlysis.save();
					if (!isSavemMovement) {
						iscommit = false;
						info = info + " anlysis not save.";
					} else {
						anlysis_ID = anlysis.get_ID();
					}
				} else {
					anlysis_ID = anlysis.get_ID();
				}
				info = info + " Analysis No: " + anlysis_ID;

				for (int i = 0; i < testPropertyList.size() && iscommit == true && anlysis_ID > 0; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {

						Vector productLine = (Vector) testPropertyList.get(i);
						int lt_testproperty_ID = ((Integer) productLine.get(0)).intValue();
						int anlysisLine_ID = 0;
						try {
							// anlysisLine_ID = ((Integer) productLine.get(6)).intValue();
							anlysisLine_ID = ((Integer) productLine.get(7)).intValue();
						} catch (Exception e) {
							// TODO: handle exception
						}
						anlysisLine = new X_LT_AnalysisLine(Env.getCtx(), anlysisLine_ID, get_TrxName());
						anlysisLine.setLT_labTest_ID(lt_labTest_ID);
						anlysisLine.setAD_Org_ID(AD_Org_ID);
						anlysisLine.setLT_Analysis_ID(anlysis_ID);

						anlysisLine.setLT_Test_Property_ID(lt_testproperty_ID);

						String testtype = "" + productLine.get(2);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							anlysisLine.setnumberpercent(result);
						}
						if (testtype.compareTo("B") == 0) {
							Listbox timeField = new Listbox();
							timeField = (Listbox) numberBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval == 2) {
								anlysisLine.setBoolean("N");
							} else {
								anlysisLine.setBoolean("Y");
							}

						}
						if (testtype.compareTo("C") == 0) {
							Textbox des = new Textbox();
							des = (Textbox) numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							anlysisLine.setTestResult(val);
						}

						// ========Added by shusmita====
						if (testtype.compareTo("L") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();

							Listbox timeField = new Listbox();
							timeField = (Listbox) limitBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							String resultval = "";
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getName();
								resultval = timeFieldvalue1.toString();
							}
							anlysisLine.setTestResult(result + ";" + resultval);

						}

						// ==========End

						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						anlysisLine.setLT_Tester_ID(bpval);
						if (syatus_ID > 0) {
							anlysisLine.setProcessed(true);

						}

						boolean isSavemMovementLine = anlysisLine.save();
						if (!isSavemMovementLine) {
							iscommit = false;
							info = info + "anlysisLine not saved";
						}

					}
				}

				// ========================if passqty entered
				if (sampletype.compareTo("1") == 0 && iscommit && anlysis_ID > 0) {
					X_LT_SampleRegistration samreg2 = new X_LT_SampleRegistration(Env.getCtx(),
							LT_SampleRegistration_ID, null);
					int lT_Receiving_ID = Integer.valueOf(samreg2.getLT_SampleRegistrationLine_ID().intValue());

					X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_Receiving_ID, null);
					int T_InOutLine_ID = LT_Receiving.getT_InOutLine_ID();

					if (T_InOutLine_ID > 0) {

					} else {

						int M_InOutLine_ID = LT_Receiving.getM_InOutLine_ID();
						MInOutLine Mline = new MInOutLine(Env.getCtx(), M_InOutLine_ID, get_TrxName());
						BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
						BigDecimal passQty = (BigDecimal) QtyPassValue.getValue();
						anlysis.setM_InOutLine_ID(M_InOutLine_ID);
						anlysis.setMRNQty(MRNQty);
						anlysis.setQtyPass(passQty);
						BigDecimal QtyReject = MRNQty.subtract(passQty);
						anlysis.setQtyReject(QtyReject);
						anlysis.setMovementQty(Mline.getMovementQty());

						if (passQty.compareTo(Mline.getMovementQty()) == 1) {
							iscommit = false;
							info = " Pass qty greater than movement qty.";
						}
					}
				}

				// start processes
				if (iscommit == true) {
					if (syatus_ID > 0) {
						if (syatus_ID == 1)
							anlysis.setStatus("P");
						else
							anlysis.setStatus("R");
						anlysis.setProcessed(true);
					}
					boolean isSavemMovement1 = anlysis.save();
					if (!isSavemMovement1) {
						iscommit = false;
						info = " anlysis not save.";
					}
				}

				if (iscommit == true) {
					trx.commit();
					prevPassQty = Env.ZERO;
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
					}

					String in = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					isSave = true;
					/*
					 * boolean ask1=FDialog.ask(m_WindowNo, form, in); if(ask1) {
					 * //printReport(mMovement.getDocumentNo()); }
					 */
					try {
						FDialog.ask(m_WindowNo, form, in, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
								}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());

			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			FDialog.info(m_WindowNo, form, info);
			System.out.println("Role backed ");
			info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			// return;

		} finally {
			if (trx != null)
				trx.close();
			// FDialog.info(m_WindowNo, form, "info", info);
		}

	}

	private void cmd_saveforanalysis() throws Exception {

		String batchNO = "";
		batchNO = (String) sampleNoTextBox.getValue();
		System.out.println(batchNO.length());
		if (batchNO.length() < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
			return;
		}
		ListItem statusFieldlist = statusField.getSelectedItem();
		int syatus_ID = 0;
		Object ststusvalue = null;
		KeyNamePair ststusFieldKeyNamePair = null;
		if (statusFieldlist != null) {
			ststusFieldKeyNamePair = (KeyNamePair) statusFieldlist.getValue();
			ststusvalue = ststusFieldKeyNamePair.getKey();
			syatus_ID = Integer.valueOf(ststusvalue + "").intValue();
		}
		X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
		X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
		MProduct mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
		lt_labTest_ID = getlabTestID(LT_Receiving.getM_Product_ID());
		BigDecimal potencyamt = Env.ZERO;
		BigDecimal result = Env.ZERO;

		Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
		Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
		if (syatus_ID > 0) {

			if (mfgDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
				return;
			}

			if (testStartDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Analysis Date Date not found.");
				return;
			}

			if (expDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Test Start Date not found.");
				return;
			}

			if (testendDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Test Start Date not found.");
				return;
			}
			/*
			 * try{ String Classification=mProduct.getClassification();
			 * if(mProduct.getClassification().compareTo("Active")==0){
			 * potencyamt=(BigDecimal) potencyNumberEditor.getValue();
			 * if(potencyamt.compareTo(Env.ZERO)!=1){ FDialog.error(m_WindowNo, form,
			 * "Error","Potency should be grater then zero."); return; } } } catch
			 * (Exception e11) { FDialog.error(m_WindowNo, form,
			 * "Error","Product Classification not found."); return; }
			 */

		}

		try {
			potencyamt = (BigDecimal) potencyNumberEditor.getValue();
		} catch (Exception e) {
			potencyamt = Env.ZERO;
			// TODO: handle exception
		}

		MMovement mMovement = null;
		X_LT_Analysis anlysis = null;
		X_LT_AnalysisLine anlysisLine = null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		Savepoint sp1 = null;
		anlysis_ID = 0;
		Boolean iscommit = true;
		iscommit = true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("sp1");
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				anlysis = new X_LT_Analysis(Env.getCtx(), 0, get_TrxName());

				String descriptn = (String) description.getValue();
				anlysis.setmfgDate(mfgDateTrx);
				anlysis.setDate1(testStartDateTrx);
				anlysis.setGuaranteeDate(expDateTrx);
				anlysis.setDateTo(testendDateTrx);
				anlysis.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
				anlysis.setM_Product_ID(LT_Receiving.getM_Product_ID());
				anlysis.setLT_labTest_ID(lt_labTest_ID);
				anlysis.setpotency(potencyamt);
				anlysis.setNote(descriptn);
				anlysis.setAD_Org_ID(AD_Org_ID);

				boolean isSavemMovement = anlysis.save();
				if (!isSavemMovement) {
					iscommit = false;
					info = " anlysis not save.";
				} else {
					anlysis_ID = anlysis.get_ID();
				}
				info = info + " Analysis No: " + anlysis_ID;

				for (int i = 0; i < testPropertyList.size() && iscommit == true; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {

						anlysisLine = new X_LT_AnalysisLine(Env.getCtx(), 0, get_TrxName());
						anlysisLine.setLT_labTest_ID(lt_labTest_ID);
						anlysisLine.setAD_Org_ID(AD_Org_ID);
						anlysisLine.setLT_Analysis_ID(anlysis_ID);
						Vector productLine = (Vector) testPropertyList.get(i);
						int lt_testproperty_ID = ((Integer) productLine.get(0)).intValue();
						anlysisLine.setLT_Test_Property_ID(lt_testproperty_ID);

						String testtype = "" + productLine.get(2);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							anlysisLine.setnumberpercent(result);
						}
						if (testtype.compareTo("B") == 0) {
							Listbox timeField = new Listbox();
							timeField = (Listbox) numberBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval == 2) {
								anlysisLine.setBoolean("N");
							} else {
								anlysisLine.setBoolean("Y");
							}

						}
						if (testtype.compareTo("C") == 0) {
							Textbox des = new Textbox();
							des = (Textbox) numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							anlysisLine.setTestResult(val);
						}

						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						anlysisLine.setLT_Tester_ID(bpval);
						if (syatus_ID > 0) {
							anlysisLine.setProcessed(true);

						}

						boolean isSavemMovementLine = anlysisLine.save();
						if (!isSavemMovementLine) {
							iscommit = false;
							info = info + "anlysisLine not saved";
						}

					}
				}

				// start processes
				if (iscommit == true) {
					if (syatus_ID > 0) {
						if (syatus_ID == 1)
							anlysis.setStatus("P");
						else
							anlysis.setStatus("R");
						anlysis.setProcessed(true);
					}
					boolean isSavemMovement1 = anlysis.save();
					if (!isSavemMovement1) {
						iscommit = false;
						info = " anlysis not save.";
					}
				}

				if (iscommit == true) {
					trx.getConnection().commit();
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
					}
					String in = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					isSave = true;
					/*
					 * boolean ask1=FDialog.ask(m_WindowNo, form, in); if(ask1) {
					 * //printReport(mMovement.getDocumentNo()); }
					 */
					try {
						FDialog.ask(m_WindowNo, form, in, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {

								}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());

			if (sp1 != null) {
				System.out.println("Role backing ");
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.info(m_WindowNo, form, info);
				System.out.println("Role backed ");
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
			FDialog.info(m_WindowNo, form, "info", info);
		}

	}

	ArrayList data = new ArrayList();

	private BigDecimal getAvailableQty(int M_Product_ID) {

		data.clear();
		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		BigDecimal avlblQty = Env.ZERO;
		String sql = " Select S.M_Attributesetinstance_ID,sum(qtyonhand),split_part(attr.description,'_',2) as potency,loc.M_Locator_ID"
				+ " from 	M_StorageOnhand s " + " join M_Product p on (s.M_Product_ID=p.M_Product_ID) "
				+ " join m_Attributesetinstance attr on (attr.M_Attributesetinstance_ID=s.M_Attributesetinstance_ID) "
				+ " join M_Locator loc on (s.M_Locator_ID=loc.M_Locator_ID) "
				+ " join M_Warehouse wh on (wh.M_Warehouse_ID=loc.M_Warehouse_ID) " + " where 	s.M_Product_ID="
				+ M_Product_ID + " and loc.M_Warehouse_ID = " + M_Warehouse_ID + " and qtyonhand > 0 AND s.AD_Org_ID="
				+ AD_Org_ID
				+ " group by s.M_Attributesetinstance_ID,attr.description,attr.guaranteedate,loc.M_Locator_ID "
				+ " order by attr.guaranteedate ";
		try {
			System.out.println(sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				avlblQty = avlblQty.add(rs.getBigDecimal(2));
				if (rs.getString(3) == null)
					line.add("0");
				else
					line.add(rs.getString(3));
				line.add(rs.getInt(4));
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlblQty;
	}

	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);

				Vector productLine = (Vector) testPropertyList.get(i);
				String testtype = "" + productLine.get(2);

				if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
					WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
					movQty.setReadWrite(selected);
				}
				if (testtype.compareTo("B") == 0) {
					Listbox timeField = new Listbox();
					timeField = (Listbox) numberBoxList.get(i);
					timeField.setEnabled(selected);

				}
				if (testtype.compareTo("C") == 0) {
					Textbox des = new Textbox();
					des = (Textbox) numberBoxList.get(i);
					des.setReadonly(!selected);
				}
				if (testtype.compareTo("L") == 0) {
					WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
					movQty.setReadWrite(selected);

					Listbox timeField = new Listbox();
					timeField = (Listbox) limitBoxList.get(i);
					timeField.setEnabled(selected);
				}

				Listbox endLocField1 = (Listbox) bpList.get(i);
				endLocField1.setEnabled(selected);
				return;

			}
		} //
			// log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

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
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	String mMovemenDocumentNo = "";

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
			}
		}
	} // vetoableChange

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
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * Muntasim 21 Dec 09
	 */
	public void clearSelection() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
	}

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
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	public int toLocator_ID() {
		//
		int loc_ID = 0;
		String sql = "select l.m_locator_ID from m_warehouse w join m_locator l on (l.m_warehouse_ID=w.m_warehouse_ID) where w.name='WIP WH' and l.value='GStore'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				loc_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return loc_ID;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printChallan() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='ResinIssueReport' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocumentNo");
			para.setP_String(mMovemenDocumentNo);
			para.setInfo(mMovemenDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		// ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		// pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

	private KeyNamePair[] getSampleNo() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";

		if (M_Product_Class1_ID > 0) {
			extq = extq + " and mp.M_Product_Class1_ID= " + M_Product_Class1_ID + " ";
		}
		/*
		 * String sql = "select distinct s.LT_SampleRegistration_ID ,s.DocumentNo" +
		 * " from LT_SampleRegistration s " +
		 * " left join lt_receiving r on(s.LT_SampleRegistration_ID = r.LT_SampleRegistration_ID) "
		 * +
		 * " left join lt_InLine i on(s.LT_SampleRegistration_ID = i.LT_SampleRegistration_ID) "
		 * +
		 * " left join m_product mp on( mp.m_product_ID =   r.m_product_ID or mp.m_product_ID =   i.m_product_ID )"
		 * + " where s.processed='Y' and " +
		 * " s.LT_SampleRegistration_ID not in( select LT_SampleRegistration_ID from lt_analysis "
		 * + " where (docstatus='CO' or status is not null) )" +
		 * " and s.DocumentNo is not null "+extq + " order by s.DocumentNo " ;
		 */
		String sql = " select LT_SampleRegistration_ID , DocumentNo from" + "("
				+ " (Select  distinct s.LT_SampleRegistration_ID  "
				+ " ,case when QCRecordNO is not null then  QCRecordNO||'_'||s.DocumentNo else  s.DocumentNo end DocumentNo "
				+ " from LT_SampleRegistration s "
				+ " join lt_receiving r on(s.LT_SampleRegistration_ID = r.LT_SampleRegistration_ID)   "
				+ " join m_product mp on( mp.m_product_ID = r.m_product_ID  ) " + " where s.processed='Y'  "
				+ " and  s.LT_SampleRegistration_ID not in( select coalesce(LT_SampleRegistration_ID,0) from lt_analysis  "
				+ " where (docstatus='CO' or status is not null) ) " + " and s.DocumentNo is not null "
				+ " and s.AD_Org_ID = " + AD_Org_ID + " and s.AD_Client_ID=   " + AD_Client_ID + " and r.MRNQty >0 " +
				/*
				 * "and " + " (r.t_inout_ID in (select t.t_inout_ID from t_inout t where " +
				 * "Exists(select * from t_inoutLine where  t_inout_ID= t.t_inout_ID)) " +
				 * " or r.m_inout_ID in (select m.m_inout_ID from m_inout m where \n" +
				 * "		Exists(select * from m_inoutLine where  m_inout_ID= m.m_inout_ID)) "
				 * + ")" +
				 */
				extq + // "order by s.DocumentNo ) " +
				" )" + " Union " + " (Select distinct s.LT_SampleRegistration_ID "
				+ "  ,case when QCRecordNO is not null then  QCRecordNO||'_'||s.DocumentNo else  s.DocumentNo end DocumentNo   "
				+ " from LT_SampleRegistration s "
				+ " join lt_InLine i on(s.LT_SampleRegistration_ID = i.LT_SampleRegistration_ID)  "
				+ " join m_product mp on(  mp.m_product_ID = i.m_product_ID ) "
				+ " where s.processed='Y' and s.AD_Client_ID=   " + AD_Client_ID
				+ " and  s.LT_SampleRegistration_ID not in( select  coalesce(LT_SampleRegistration_ID,0) from lt_analysis  "
				+ " where (docstatus='CO' or status is not null) ) " + " and s.AD_Org_ID = " + AD_Org_ID
				+ " and s.DocumentNo is not null   " + extq +
				// "order by s.DocumentNo"
				")" + "  ) as p order by DocumentNo " + " ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getProductClass() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "select distinct s.M_Product_Class1_ID ,s.Name" + " from M_Product_Class1 s "
				+ " where s.isActive='Y' " + " order by s.Name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private void completeAnalysis() {
		String batchNO = "";
		// batchNO = (String) sampleNoTextBox.getValue();
		String LT_SampleRegistration = "";
		ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
		KeyNamePair sampleFieldKeyNamePair = null;
		Object sampleFieldvalue = null;

		if (sampleFieldLIST != null) {
			sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
			sampleFieldvalue = sampleFieldKeyNamePair.getKey();

			batchNO = sampleFieldKeyNamePair.getName();

			if (batchNO.contains("_")) {
				batchNO = batchNO.split("_")[1];
			}
		}

		System.out.println(batchNO.length());
		if (batchNO.length() < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Please Enter A Valid QC Ref NO.");
			return;
		}
		ListItem statusFieldlist = statusField.getSelectedItem();
		int syatus_ID = 0;
		Object ststusvalue = null;
		KeyNamePair ststusFieldKeyNamePair = null;
		if (statusFieldlist != null) {
			ststusFieldKeyNamePair = (KeyNamePair) statusFieldlist.getValue();
			ststusvalue = ststusFieldKeyNamePair.getKey();
			syatus_ID = Integer.valueOf(ststusvalue + "").intValue();
		}
		X_LT_SampleRegistration samreg = new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		int lT_receiving_ID = Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
		MProduct mProduct = null;
		if (sampletype.compareTo("1") == 0) {
			X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
			mProduct = new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
		}
		if (sampletype.compareTo("2") == 0) {
			X_LT_InLine LT_InLine = new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
			mProduct = new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
		}

		if (sampletype.compareTo("1") == 0) {
			BigDecimal passQty = (BigDecimal) QtyPassValue.getValue();
			if (passQty != null && passQty.compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error", "Pass Qty not found.");
				return;
			}
		}
		lt_labTest_ID = getlabTestID(mProduct.get_ID());
		BigDecimal potencyamt = Env.ZERO;
		BigDecimal result = Env.ZERO;

		Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
		Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
		if (syatus_ID > 0) {

			if (sampletype.compareTo("1") == 0) {
				if (mfgDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Mfg Date not found.");
					return;
				}
				if (expDateTrx == null) {
					FDialog.error(m_WindowNo, form, "Error", "Expire Date not found.");
					return;
				}
			}

			if (testStartDateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Analysis Date not found.");
				return;
			}

			/*
			 * if(expDateTrx==null){ FDialog.error(m_WindowNo, form,
			 * "Error","Expire Date not found."); return; }
			 */

			/*
			 * if(testendDateTrx==null){ FDialog.error(m_WindowNo, this,
			 * "Error","Test Start Date not found."); return; }
			 */
			/*
			 * try{ String Classification=mProduct.getClassification();
			 * if(mProduct.getClassification().compareTo("Active")==0){
			 * potencyamt=(BigDecimal) potencyNumberEditor.getValue();
			 * if(potencyamt.compareTo(Env.ZERO)==-1){ FDialog.error(m_WindowNo, form,
			 * "Error","Potency should be grater then zero."); return; } } } catch
			 * (Exception e11) { FDialog.error(m_WindowNo, form,
			 * "Error","Product Classification not found."); return; }
			 */
		}
		try {
			potencyamt = (BigDecimal) potencyNumberEditor.getValue();
		} catch (Exception e) {
			potencyamt = Env.ZERO;
			// TODO: handle exception
		}

		MMovement mMovement = null;
		X_LT_Analysis anlysis = null;
		X_LT_AnalysisLine anlysisLine = null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		Savepoint sp1 = null;
		anlysis_ID = 0;
		Boolean iscommit = true;
		iscommit = true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("sp1");
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				anlysis = new X_LT_Analysis(Env.getCtx(), LT_analysis_ID, get_TrxName());

				if (LT_analysis_ID <= 0) {
					String descriptn = (String) description.getValue();
					anlysis.setmfgDate(mfgDateTrx);
					anlysis.setDate1(testStartDateTrx);
					anlysis.setGuaranteeDate(expDateTrx);
					anlysis.setDateTo(testendDateTrx);
					anlysis.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
					anlysis.setM_Product_ID(mProduct.get_ID());
					anlysis.setLT_labTest_ID(lt_labTest_ID);
					anlysis.setpotency(potencyamt);
					anlysis.setNote(descriptn);
					anlysis.setAD_Org_ID(AD_Org_ID);

					boolean isSavemMovement = anlysis.save();
					if (!isSavemMovement) {
						iscommit = false;
						info = " anlysis not save.";
					} else {
						anlysis_ID = anlysis.get_ID();
					}

				} else {
					anlysis_ID = anlysis.get_ID();
				}

				info = info + " Analysis No: " + anlysis_ID;

				for (int i = 0; i < testPropertyList.size() && iscommit == true && anlysis_ID > 0; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {

						Vector productLine = (Vector) testPropertyList.get(i);
						int lt_testproperty_ID = ((Integer) productLine.get(0)).intValue();
						int anlysisLine_ID = 0;
						try {
							// anlysisLine_ID = ((Integer) productLine.get(6)).intValue();
							anlysisLine_ID = ((Integer) productLine.get(7)).intValue();
						} catch (Exception e) {
							// TODO: handle exception
						}
						anlysisLine = new X_LT_AnalysisLine(Env.getCtx(), anlysisLine_ID, get_TrxName());
						anlysisLine.setLT_labTest_ID(lt_labTest_ID);
						anlysisLine.setAD_Org_ID(AD_Org_ID);
						anlysisLine.setLT_Analysis_ID(anlysis_ID);

						anlysisLine.setLT_Test_Property_ID(lt_testproperty_ID);

						String testtype = "" + productLine.get(2);
						String lab = "" + productLine.get(1);
						String labstd = "" + productLine.get(3);
						if (testtype.compareTo("P") == 0 || testtype.compareTo("N") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();
							anlysisLine.setnumberpercent(result);
						}
						if (testtype.compareTo("B") == 0) {
							Listbox timeField = new Listbox();
							timeField = (Listbox) numberBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval = 0;
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
								resultval = Integer.valueOf(timeFieldvalue1 + "").intValue();
							}
							if (resultval == 2) {
								anlysisLine.setBoolean("N");
							} else {
								anlysisLine.setBoolean("Y");
							}

						}
						if (testtype.compareTo("C") == 0) {
							Textbox des = new Textbox();
							des = (Textbox) numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							anlysisLine.setTestResult(val);
						}

						// ========Added by shusmita====
						if (testtype.compareTo("L") == 0) {
							WNumberEditor movQty = (WNumberEditor) numberBoxList.get(i);
							result = (BigDecimal) movQty.getValue();

							Listbox timeField = new Listbox();
							timeField = (Listbox) limitBoxList.get(i);

							ListItem listitemTimeField1 = timeField.getSelectedItem();
							String resultval = "";
							Object timeFieldvalue1 = null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if (listitemTimeField1 != null) {
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1 = timeFieldKeyNamePair1.getName();
								resultval = timeFieldvalue1.toString();
							}
							anlysisLine.setTestResult(result + ";" + resultval);

						}

						// ==========End

						Listbox timeField = new Listbox();
						timeField = (Listbox) bpList.get(i);

						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval = 0;
						Object timeFieldvalue1 = null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if (listitemTimeField1 != null) {
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1 = timeFieldKeyNamePair1.getKey();
							bpval = Integer.valueOf(timeFieldvalue1 + "").intValue();
						}
						anlysisLine.setLT_Tester_ID(bpval);
						if (syatus_ID > 0) {
							anlysisLine.setProcessed(true);

						}

						boolean isSavemMovementLine = anlysisLine.save();
						if (!isSavemMovementLine) {
							iscommit = false;
							info = info + "anlysisLine not saved";
						}

					}
				}

				// ========================if passqty entered
				BigDecimal PassQty = (BigDecimal) QtyPassValue.getValue();
				if (sampletype.compareTo("1") == 0 && PassQty != null && PassQty.compareTo(Env.ZERO) == 1 && iscommit
						&& anlysis_ID > 0) {
					X_LT_SampleRegistration samreg2 = new X_LT_SampleRegistration(Env.getCtx(),
							LT_SampleRegistration_ID, null);
					int lT_Receiving_ID = Integer.valueOf(samreg2.getLT_SampleRegistrationLine_ID().intValue());
					X_LT_Receiving LT_Receiving = new X_LT_Receiving(Env.getCtx(), lT_Receiving_ID, null);
					int T_InOutLine_ID = LT_Receiving.getT_InOutLine_ID();

					if (T_InOutLine_ID > 0) {
						/*
						 * X_T_InOutLine tline = new X_T_InOutLine(Env.getCtx(), T_InOutLine_ID,
						 * get_TrxName()); BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
						 * BigDecimal passQty = ( BigDecimal)QtyPassValue.getValue();
						 * anlysis.setT_InOutLine_ID(T_InOutLine_ID); anlysis.setMRNQty(MRNQty);
						 * anlysis.setQtyPass(passQty); BigDecimal QtyReject = MRNQty.subtract(passQty);
						 * anlysis.setQtyReject(QtyReject);
						 * anlysis.setMovementQty(tline.getMovementQty());
						 * 
						 * //if(syatus_ID==1) { if(prevPassQty.compareTo(Env.ZERO)==1 &&
						 * prevPassQty.compareTo(passQty) != 0) {
						 * tline.setActualRcvQty(tline.getActualRcvQty().subtract(prevPassQty)); if
						 * (!tline.save()) { iscommit=false; info = " T_InOutLine not Updated."; }
						 * BigDecimal ActualRcvQty = tline.getActualRcvQty().add(passQty);
						 * tline.setActualRcvQty(ActualRcvQty); } else
						 * if(prevPassQty.compareTo(Env.ZERO)==0) { BigDecimal ActualRcvQty =
						 * tline.getActualRcvQty().add(passQty); tline.setActualRcvQty(ActualRcvQty); }
						 * 
						 * if(tline.getActualRcvQty().compareTo(tline.getMovementQty())==1) {
						 * iscommit=false; info =
						 * " T_InOutLine not Updated.Rcv Qty greater than MovementQty";
						 * 
						 * }
						 * 
						 * //} tline.setQtyReject(QtyReject);
						 * 
						 * if(
						 * (tline.getActualRcvQty().add(tline.getQtyReject().add(tline.getReturnQty())))
						 * .compareTo(tline.getMovementQty()) != 0 ) { iscommit=false; info =
						 * " T_InOutLine not Updated.Rcv Qty greater than MovementQty";
						 * 
						 * }
						 * 
						 * if (!tline.save()) { iscommit=false; info = " T_InOutLine not Updated."; }
						 */
					} else {

						int M_InOutLine_ID = LT_Receiving.getM_InOutLine_ID();
						MInOutLine Mline = new MInOutLine(Env.getCtx(), M_InOutLine_ID, get_TrxName());
						BigDecimal MRNQty = new BigDecimal(MRNQtyvalue.getValue());
						BigDecimal passQty = (BigDecimal) QtyPassValue.getValue();
						anlysis.setM_InOutLine_ID(M_InOutLine_ID);
						anlysis.setMRNQty(MRNQty);
						anlysis.setQtyPass(passQty);
						BigDecimal QtyReject = MRNQty.subtract(passQty);
						anlysis.setQtyReject(QtyReject);
						anlysis.setMovementQty(Mline.getMovementQty());

						if (passQty.compareTo(Mline.getMovementQty()) == 1) {
							iscommit = false;
							info = " Pass qty greater than movement qty.";
						}
					}
				}

				// start processes
				if (iscommit == true) {
					if (syatus_ID > 0) {
						if (syatus_ID == 1)
							anlysis.setStatus("P");
						else
							anlysis.setStatus("R");
						anlysis.setProcessed(true);
					}
					boolean isSavemMovement1 = anlysis.save();
					if (!isSavemMovement1) {
						iscommit = false;
						info = " anlysis not save.";
					}
				}

				// --set status
				if (iscommit == true) {

					anlysis.setDocStatus(anlysis.DOCSTATUS_Completed);
					boolean isSavemMovement = anlysis.save();
					if (!isSavemMovement) {
						iscommit = false;
						info = " anlysis not completed.";
					}
				}

				if (iscommit == true) {
					trx.getConnection().commit();
					prevPassQty = Env.ZERO;
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
					}
					String in = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					isSave = true;
					/*
					 * boolean ask1=FDialog.ask(m_WindowNo, form, in); if(ask1) {
					 * //printReport(mMovement.getDocumentNo()); }
					 */
					// ==============for mail
					// sendmailQCConfirmation(anlysis,mProduct.getName(),samreg.getDocumentNo());
					// end

					try {
						FDialog.ask(m_WindowNo, form, in, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
								}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());

			if (sp1 != null) {
				System.out.println("Role backing ");
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.info(m_WindowNo, form, info);
				System.out.println("Role backed ");
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
			// FDialog.info(m_WindowNo, form, "info", info);
		}

	}

	private void sendmailQCConfirmation(X_LT_Analysis anlysis, String PV, String qcno) {

		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ArrayList userList = new ArrayList();

		int user_id = 0;
		int mailText_ID = 0;
		// PO m_po= null;
		String sql = " select usr.emailto_ID " + " from t_userassignmentproduction usr "
				+ " join t_requesttype req on(usr.t_requesttype_ID = req.t_requesttype_ID) "
				+ " where req.requestlist ='LA' and usr.emailto_ID>0 " + "  and usr.isActive ='Y'   ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				user_id = rs.getInt(1);
				userList.add(user_id);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// ===============send mail
		PO m_po = (PO) anlysis;

		for (int i = 0; i < userList.size(); i++) {
			int mail_user_To_ID = (Integer) userList.get(i);
			MUser to = new MUser(Env.getCtx(), mail_user_To_ID, get_TrxName());
			if (to.isNotificationEMail()) {
				MClient client = MClient.get(Env.getCtx(), AD_Client_ID);
				if (mailText_ID == 0)
					mailText_ID = getMailTemplate("QC Confirmation", client.getAD_Client_ID());
				if (mailText_ID > 0) {

					MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
					mailtext.setPO(m_po);
					String subject = mailtext.getMailHeader();
					String message = mailtext.getMailText(true);

					if (anlysis != null && qcno != null && PV != null) {
						Env.setContext(Env.getCtx(), "#QCNO", qcno);
						Env.setContext(Env.getCtx(), "#Product", PV);

					}
					message = Env.parseVariable(message, m_po, to.get_TrxName(), true);
					Env.setContext(Env.getCtx(), "#QCNO", "");
					Env.setContext(Env.getCtx(), "#Product", "");
					// ========================================
					message = message + "\n-----\n";
					String tomail = to.getEMail();
					boolean isSendEmail = client.sendEMail(tomail, subject, message, null);
				}
			}
		}
	}

	public int getMailTemplate(String name, int client_ID) {
		int mailtext_id = 0;

		String sql = " Select R_MailText_ID " + " from  R_MailText " + " where 	AD_Client_ID=" + client_ID
				+ " and lower(name) = '" + name.toLowerCase() + "'" + " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return mailtext_id;
	}

}
