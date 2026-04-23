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

/***********************************************************************
 * 																		*
 * @work- This form is for complete MR and create co move for nafcoo	*	
 * 								                                        *
 * 																		*
 * @author 	Rifatul Isalm										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      2015 jun 11									    *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.event.ValueChangeListener;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUOMConversion;
import org.compiere.model.MWarehouse;
import org.compiere.model.MYear;
import org.sysnova.model.X_LT_Analysis;
import org.sysnova.model.X_LT_Receiving;
import org.sysnova.model.X_LT_SampleRegistration;
import org.compiere.process.ProcessInfo;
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
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WQCMRCompletedandMove extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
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

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WQCMRCompletedandMove.class);
	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList FabricselectionList = new ArrayList();
	private ArrayList rejectionList = new ArrayList();

	/** List of all products */
	private ArrayList<KeyNamePair> m_productList = new ArrayList<KeyNamePair>();
	private ArrayList<Integer> deleteLineList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	// =======================Header Label & Field===============================

	private Label eventLabel = new Label("Event");
	private Listbox eventField = new Listbox();

	private Label designerLabel = new Label("Designer Name");
	private Listbox designerField = new Listbox();

	private Listbox productField = new Listbox();

	private Label designNoLabel = new Label("Design No ");
	Label designNoTBox = new Label();

	private Label qcstatusLabel = new Label("QC Status");
	Label qcstatusValue = new Label("");

	private Label productLabel = new Label("Product");
	Label productValue = new Label("");

	private Label qcNoLabel = new Label("QC No");
	Label qcNoValue = new Label("");

	private Label qrnQtyLabel = new Label("MRN Qty");// new Label("GRN Qty");
	Label qrnQtyValue = new Label();

	private Label issueDateLabel = new Label("Movement Date");
	private WDateEditor issueDateField = new WDateEditor();

	private Label descLabel = new Label("Move Note");
	private Textbox descField = new Textbox();

	// =======================End Header==========================================

	// ==============================Fabric
	// Details==================================

	private Label fabricLabel = new Label("Fabric Name");
	private Listbox fabricField = new Listbox();

	private Label locLabel = new Label("Locator To ");
	private Listbox locField = new Listbox();

	private Label whtoLabel = new Label("Warehouse To ");
	private Listbox whtoField = new Listbox();
	int whto_ID = 0;

	private Label avlQty = new Label("Available Qty ");
	private Label avlQtyField = new Label(" ");

	private Label isMainFabricLabel = new Label("isMainFabric");
	private Checkbox isMainFabricField = new Checkbox();

	private Label colorLabel = new Label("Color");
	private Listbox colorField = new Listbox();
	private Label colorLabelField = new Label("");

	private Label rawMaterialLabel = new Label("Raw Material ");
	private Label rawMaterialLabelField = new Label(" ");

	private Label parentCatLabel = new Label("Parent Category ");
	private Label parentCatLabelField = new Label(" ");

	private Label subCat1Label = new Label("Sub Category 1 ");
	private Label subCat1LabelField = new Label(" ");

	private Label qcWidthLabel = new Label("Width ");
	private Label qcWidthLabelField = new Label(" ");

	private Label qtyLabel = new Label("Quantity");
	private WNumberEditor qtyField = new WNumberEditor();

	private Label partLabel = new Label("Part Name");
	private Listbox partField = new Listbox();

	// =========================================Fabric=====================
	private Label orgLabel = new Label();

	private Groupbox grpHeaderSelectionPanel = new Groupbox();
	private Groupbox grpFabricSelectionPanel = new Groupbox();

	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();

	Grid parameterLayoutFabric = new Grid();
	Grid parameterLayoutPlan = new Grid();

	Panel allProductPanel = new Panel();
	private int AD_Org_ID = 0;
	private int m_Movement_ID = 0;
	int M_Product_ID = 0;

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("WDesignAssignment");
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */

	GridField m_gridField = null;

	HashMap hm = new HashMap();
	private String info = "";
	private Listbox locatorField = new Listbox();

	ArrayList addRecproduct = new ArrayList();

	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	private Label dateLabel = new Label("Confirm Date");
	private Label recdateLabel = new Label("Approximate Receive Date");
	private Button srcbtn = new Button();
	private Button voidbtn = new Button("Void");
	private WDateEditor dateField = new WDateEditor();
	private WDateEditor recdateField = new WDateEditor();
	private WDateEditor orderField = new WDateEditor();

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "versionNo 1.0";
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;
	private String description;
	private WSearchEditor bpartnerSearch = null;
	private WSearchEditor fabricSearch = null;

	/////////////////////////////////////////////////////////////

	private Date movementDate = new Date();
	private Button finfShipment = new Button();
	private ArrayList<WDateEditor> enterDateList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox> shiftList = new ArrayList<Listbox>();
	private ArrayList numberBox = new ArrayList();

	int T_Plan_ID = 0;
	Boolean isMainFabricExist = false;
	Boolean isDelete = false;
	String unitName = "";
	/*
	 * Hard code portion
	 */
	int kaykraft_Warehouse_GStorer_Locator_ID = 0;// Gstore
	int Designer_Warehouse_GStore_Locator_ID = 0;// Designer Warehouse-GStore
	int mAttributeSet_ID = 0;
	int mAttributeSetActive_ID = 0;
	int C_DocType_ID = 0;// Material Movement
	int MMR_C_DocType_ID = 0; // MM receipt
	int uom = 0;
	int M_AttributeSetRaw_ID = 0;
	// int rejectGstore_Locator_ID=0;

//----Ayesha
	ArrayList tInOutLines = new ArrayList();
	private Label LotLabel = new Label("Lot No.");
	// private Listbox LotField = new Listbox();
	private Label LotField = new Label();

	// private Listbox ProductField = new Listbox();

	String m_no = "";
	private Label invLabel = new Label("Under Shipment Document");
	private Listbox invField = new Listbox();
	int T_Inv_ID = 0;
	int C_Order_ID = 0;
	int m_locator_form_ID = 0;
	private Label locfromLabel = new Label("Locator From ");
	private Label locfromField = new Label();
	private Label mv = new Label("Is Move");
	private Checkbox isMove = new Checkbox();
	private Listbox sampleRegno = new Listbox();//
	private Label supplierLabel = new Label("Supplier Name");
	private Label supplierField = new Label();
	private Label samplelineNOlbl = new Label("MRN Line");// new Label("GRN No"); //---Ayesha
	private Listbox sampleRegLineno = new Listbox();//
	private Label ProductFieldvalue = new Label();
	// int m_T_InOutLine_ID = 0;
	int m_M_InOutLine_ID = 0;
	int m_lt_analysis_ID = 0;

	///////////////// End Hard code portion
	private WTableDirEditor orgField;

	private Label qcpassdateLabel = new Label("QC Pass Date");
	private Label qcpassQtyLabel = new Label("QC Pass Qty");
	private Label avalQtyLabel = new Label("Available Qty");

	private WDateEditor qcpassdateField = new WDateEditor();
	private Label qcpassQtyField = new Label("");
	private WNumberEditor avalQtyField = new WNumberEditor("avalQty", false, false, true, DisplayType.Quantity, "");

	private Label mrnDateLabel = new Label("MRN Date");
	private WDateEditor mrnDateField = new WDateEditor();
	///////////////////////////////////////

	public WQCMRCompletedandMove() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			if (StatusID == 0) {
				String sms = "Don't Login with * Organization";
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

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int MP_AD_Column_ID = 3620; // M_Product_ID
		MLookup lookupMP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, MP_AD_Column_ID, DisplayType.Search);
		fabricSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupMP);
		fabricSearch.addValueChangeListener(this);

		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		issueDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		// Quantity
		qtyField = new WNumberEditor("Number", false, false, true, DisplayType.Quantity, "");
		qtyField.addValueChangeListener(this);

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
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09
	} // dynParameter

	ArrayList data = new ArrayList();
	ArrayList data1 = new ArrayList();
	ArrayList data2 = new ArrayList();
	String documentno = "";

	/**************************************************************************
	 * Create Selection Panel
	 */
	private Label sampleNOlbl = new Label("MRN No");// new Label("GRN No"); //---Ayesha
	// private Textbox sampleNoTextBox = new Textbox();

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpHeaderSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		KeyNamePair[] keyNamePair = null;

		// Event
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgLabel.setStyle("font-weight:bold;");
		orgField.setValue(AD_Org_ID);
		orgField.setReadWrite(false);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		row1.appendCellChild(issueDateLabel, 1);
		row1.appendCellChild(issueDateField.getComponent(), 2);
		issueDateLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(sampleNOlbl, 1);
		/*
		 * row1.appendCellChild(sampleNoTextBox,2); sampleNoTextBox.
		 * setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold;color:blue"
		 * ); sampleNoTextBox.addEventListener(Events.ON_CHANGE,this);
		 */
		KeyNamePair[] SampleKeyNamePair = getSampleMRNNo();
		sampleRegno.setRows(1);
		sampleRegno.setMold("select");
		// sampleRegno.setWidth("200px");

		for (int i = 0; i < SampleKeyNamePair.length; i++) {
			sampleRegno.appendItem(SampleKeyNamePair[i].getName(), SampleKeyNamePair[i]);
		}
		sampleRegno.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(sampleRegno, 2);
		sampleNOlbl.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(sampleRegno, "100%");

		row1.appendCellChild(mrnDateLabel, 1);
		row1.appendCellChild(mrnDateField.getComponent(), 1);
		mrnDateLabel.setStyle("font-weight:bold;");
		mrnDateField.setReadWrite(false);
		// mrnDateField.setValue(value);

		row1.appendCellChild(supplierLabel, 1);
		row1.appendCellChild(supplierField, 2);
		supplierField.setStyle("font-weight:"); // bold;color:blue");
		supplierLabel.setStyle("font-weight:bold;");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");

		row1.appendCellChild(samplelineNOlbl, 1);
		/*
		 * row1.appendCellChild(sampleNoTextBox,2); sampleNoTextBox.
		 * setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold;color:blue"
		 * ); sampleNoTextBox.addEventListener(Events.ON_CHANGE,this);
		 */

		KeyNamePair[] SampleLineKeyNamePair = getSampleMRNLineNo(m_INout_ID);
		sampleRegLineno.setRows(1);
		sampleRegLineno.setMold("select");
		// sampleRegLineno.setWidth("200px");

		for (int i = 0; i < SampleLineKeyNamePair.length; i++) {
			sampleRegLineno.appendItem(SampleLineKeyNamePair[i].getName(), SampleLineKeyNamePair[i]);
		}
		sampleRegLineno.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(sampleRegLineno, 3);
		samplelineNOlbl.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(sampleRegLineno, "100%");

		row1.appendCellChild(productLabel, 1);
		// row1.appendCellChild(ProductField,4);//productValue);
		row1.appendCellChild(ProductFieldvalue, 2);
		// ProductField.setWidth("300px");
		// ProductField.addEventListener(Events.ON_SELECT, this);
		productLabel.setStyle("font-weight:bold;");

		// --Ayesha
		row1.appendCellChild(LotLabel, 1);
		row1.appendCellChild(LotField, 4);
		// LotField.addEventListener(Events.ON_SELECT, this);
		LotLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(qrnQtyLabel, 1);
		row1.appendCellChild(qrnQtyValue, 2);
		qrnQtyValue.setValue("");
		qrnQtyLabel.setStyle("font-weight:bold;");
		// qrnQtyValue.setStyle("font-weight:bold;width:285;text-align:right");
		// qrnQtyValue.setStyle("align:right");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		row1.appendCellChild(qcNoLabel, 1);
		row1.appendCellChild(qcNoValue, 3);
		qcNoValue.setValue("");
		qcNoValue.setStyle("font-weight:bold;");// width:285;text-align:right");
		qcNoLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(qcstatusLabel, 1);
		row1.appendCellChild(qcstatusValue, 2);
		qcstatusValue.setStyle("font-weight:bold;");
		qcstatusLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(qcpassdateLabel, 1);
		row1.appendCellChild(qcpassdateField.getComponent(), 2);
		qcpassdateLabel.setStyle("font-weight:bold;");
		qcpassdateField.setReadWrite(false);

		row1.appendCellChild(qcpassQtyLabel, 1);
		row1.appendCellChild(qcpassQtyField, 1);
		qcpassQtyLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(avalQtyLabel, 1);
		row1.appendCellChild(avalQtyField.getComponent(), 2);
		avalQtyLabel.setStyle("font-weight:bold;");
		avalQtyField.setReadWrite(false);

		// row1.appendCellChild(mv, 1);
		// row1.appendCellChild(isMove, 2);
		isMove.addActionListener(this);
		isMove.setSelected(true);
		isMove.setEnabled(false);

		// Description
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");
		descLabel.setValue("Description");
		descField = new Textbox();
		descField.setValue("");
		// descField.setWidth("250px");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		descField.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(descField, 11);
		descLabel.setStyle("font-weight:bold;");
		grpHeaderSelectionPanel.appendChild(parameterPanel);

		// Grid parameterLayout1 = new Grid();
		grpFabricSelectionPanel.appendChild(parameterLayoutFabric);
		parameterLayoutFabric.setVisible(false);
		rows = parameterLayoutFabric.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #f9ebea");

		// locfromField.setRows(1);
		// locfromField.setMold("select");
		row1.appendCellChild(locfromLabel, 1);
		row1.appendCellChild(locfromField, 2);
		locfromField.setStyle("width:180px");
		locfromLabel.setStyle("font-weight:bold;");
		// locfromField.setEnabled(false);

		whtoField.setRows(1);
		whtoField.setMold("select");
		row1.appendCellChild(whtoLabel, 1);
		row1.appendCellChild(whtoField, 2);
		// locField.setStyle("width:180px");
		ZKUpdateUtil.setWidth(whtoField, "100%");
		whtoField.addEventListener(Events.ON_SELECT, this);
		whtoLabel.setStyle("font-weight:bold;");

		locField.setRows(1);
		locField.setMold("select");
		row1.appendCellChild(locLabel, 1);
		row1.appendCellChild(locField, 3);
		ZKUpdateUtil.setWidth(locField, "100%");
		locField.addEventListener(Events.ON_SELECT, this);

		if (isSelectionSelected(isMove)) {
			locField.setEnabled(true);
		} else {
			locField.setEnabled(false);
		}
		locLabel.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(locField, "100%");

		row1.appendCellChild(qtyLabel, 1);
		row1.appendCellChild(qtyField.getComponent(), 2);
		qtyField.addValueChangeListener(this);
		qtyLabel.setStyle("font-weight:bold;");

		// addFabricDisplay();

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	int m_Warehouse_ID = 0;

	private KeyNamePair[] getloc() {

		String sql = "Select m_Locator_ID,Value||' ( Aisle= '||x||' , Level= '||y||' , Bin= '||z||' )' from m_Locator WHERE  IsActive='Y'"
				+ " AND M_Warehouse_ID=" + whto_ID + "" + " " + " And m_Locator_ID != " + m_locator_form_ID + " "
				+ "ORDER BY Value,x,y,z";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	private KeyNamePair[] getwhto() {

		String sql = "Select M_Warehouse_ID,name from M_Warehouse WHERE  IsActive='Y' and isintransit ='N' " +
		// " AND M_Warehouse_ID=" + m_Warehouse_ID + "" +
				" And AD_org_ID = " + AD_Org_ID + " ORDER BY name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	private Label bpLbl = new Label("Service Provider");
	private Label amtLbl = new Label("Service Charge");
	private Label whLbl = new Label("Service Section");
	BigDecimal grandTotal = Env.ZERO;
	String dd1 = "";

	private Grid productgrid = new Grid();
	Row topRow = null;
	Rows prows = productgrid.newRows();

	private Grid productRejectgrid = new Grid();
	Row topRejectRow = null;
	Rows pRejectrows = productRejectgrid.newRows();

	private Label Fabric = new Label();
	private Label ODRQTY = new Label();
	private Label isMain = new Label();
	private Label selectLabel = new Label();
	private Label prodtupe = new Label();
	private Label event = new Label();
	private Label UOM = new Label();
	private Label width = new Label();
	private Label AVLQTY = new Label();
	private Label colorname = new Label();
	private Label rawMaterial = new Label();
	private Label parentCategory = new Label();
	private Label subCategory = new Label();
	private Label rate = new Label();

	private void addFabricPanel() {

		selectLabel.setValue("Delete");
		Fabric.setValue("Locator to");
		rawMaterial.setValue("Quantity");
		Label prod = new Label("Product");
		Label attribute = new Label("AttributeSetInstance");
		Label Status = new Label("Status");
		Label locfrom = new Label("Locator From");

		topRow = prows.newRow();
		topRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		topRow.appendCellChild(selectLabel, 1);
		selectLabel.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(locfrom, 1);
		locfrom.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(Fabric, 1);
		Fabric.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(prod, 1);
		prod.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(attribute, 1);
		attribute.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(Status, 1);
		Status.setStyle("font-weight: bold;color:#2F4F4F");

		topRow.appendCellChild(rawMaterial, 1);
		rawMaterial.setStyle("font-weight: bold;color:#2F4F4F");

	}

	private void loctorEnterPanel() {
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		m_selectionList.clear();
		Caption title1 = new Caption("Locator Details");
		title1.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title1);
		allProductPanel.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:48%; width:99%;  position:absolute;  overflow:auto");
		grpSelectProd.appendChild(allProductPanel);
		addFabricPanel();
		if (FabricselectionList != null) {
			for (int i = 0; i < FabricselectionList.size(); i++) {
				Vector productLine = (Vector) FabricselectionList.get(i);

				int prod_ID = (Integer) productLine.get(0);
				BigDecimal qty = (BigDecimal) productLine.get(1);
				int M_product_ID = Integer.valueOf(productLine.get(3) + "").intValue();
				MProduct prod = new MProduct(Env.getCtx(), M_product_ID, null);
				int m_attr_ID = Integer.valueOf(productLine.get(4) + "").intValue();
				MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), m_attr_ID, null);
				String status = productLine.get(5) + "";

				topRow = prows.newRow();

				if (i % 2 == 0)
					topRow.setStyle("border-width:0.1px;background:#F0F8FF");
				else
					topRow.setStyle("border-width:0.1px;background: #F5F5F5");

				Checkbox cb = new Checkbox();
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				topRow.appendCellChild(cb, 1);
				m_selectionList.add(cb);

				String loc = String.valueOf(productLine.get(2));
				topRow.appendCellChild(new Label(locfromField.getValue()), 1);
				topRow.appendCellChild(new Label(loc), 1);
				topRow.appendCellChild(new Label(prod.getValue() + "-" + prod.getName()), 1);
				topRow.appendCellChild(new Label(attr.getDescription()), 1);
				topRow.appendCellChild(new Label(status), 1);
				topRow.appendCellChild(new Label("" + qty), 1);
				// topRow.appendChild("");
				// topRow.appendChild(new Label(prod));

			}

		}

	}

	int lT_receiving_ID = 0;
	String m_status = "";
	int m_Product_ID = 0;
//	ArrayList <Integer> m_productList = new ArrayList();
	int m_lt_sampleregistration_ID = 0;
	int m_display_sampleregistration_ID = 0;
	int m_INout_ID = 0;
	// --Ayesha
	// int t_INout_ID=0;
	int m_attributesetinstance_ID = 0;
	// --Ayesha
	BigDecimal potency = Env.ZERO;
	Timestamp guaranteedate = null;

	private void getAnalysisResult(String grnNO) {

		potency = Env.ZERO;
		guaranteedate = null;
		// -Ayesha
		// m_INout_ID=0;
		m_INout_ID = 0;
		m_attributesetinstance_ID = 0;
		lT_receiving_ID = 0;
		// -Ayesha
		m_status = "";
		m_Product_ID = 0;
		m_lt_sampleregistration_ID = 0;
		String sql = null;
		m_display_sampleregistration_ID = 0;
		m_productList.clear();
		m_productList.add(new KeyNamePair(-1, ""));

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// ----------Ayesha for temp table
		/*
		 * sql =
		 * " select r.LT_receiving_ID,a.status,r.m_product_ID,l.lt_sampleregistration_ID,m.m_Inout_ID,a.potency,a.guaranteedate from m_Inout m"
		 * + " left join LT_receiving r on(m.m_Inout_ID=r.m_Inout_ID) " +
		 * " join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID)"
		 * +
		 * " left join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID)"
		 * + " where m.AD_Client_ID="+AD_Client_ID+ " And  m.documentNo='"+grnNO+
		 * "' and m.docstatus='DR' " + " AND m.AD_Org_ID=" +AD_Org_ID+
		 * "order by a.status ";
		 * 
		 * 
		 * sql =
		 * " select r.LT_receiving_ID,a.status,r.m_product_ID,l.lt_sampleregistration_ID,m.t_Inout_ID,a.potency,a.guaranteedate , r.m_attributesetinstance_id "
		 * //---Added r.m_attributesetinstance_id by Ayesha + " from t_Inout m" +
		 * " left join LT_receiving r on(m.t_Inout_ID=r.t_Inout_ID) " +
		 * " join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID)"
		 * +
		 * " left join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID)"
		 * + " where m.AD_Client_ID="+AD_Client_ID+ " And  m.documentNo='"+grnNO+
		 * "' and m.docstatus='DR' " + " AND m.AD_Org_ID=" +AD_Org_ID+
		 * "order by a.status ";
		 */
		sql = " select distinct(r.m_product_ID),m.M_Inout_ID " // ---Added r.m_attributesetinstance_id by Ayesha
				+ " from  t_inoutline tl " + "	join t_Inout m on(tl.t_inout_id = m.t_inout_id)"
				+ "  join LT_receiving r on(m.t_Inout_ID=r.t_Inout_ID and r.M_product_ID = tl.M_Product_ID "
				+ " and (tl.m_attributesetinstance_ID = r.m_attributesetinstance_ID or r.m_attributesetinstance_ID is null)) "
				+ " join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID)"
				+ "  join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID)"
				+ " where m.AD_Client_ID=" + AD_Client_ID + " And  m.documentNo='" + grnNO + "' and m.docstatus='DR' "
				+ " AND m.AD_Org_ID=" + AD_Org_ID + // "AND a.status = 'P' ";
				" and a.status ='P' "
				+ " and tl.t_inoutline_id not in(select coalesce(t_inoutline_id,0) from m_inoutline mi "
				+ "where t_inoutline_id>0)" + "";
		// --end
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// lT_receiving_ID=rs.getInt(1);
				// m_status=rs.getString(2);
				// m_Product_ID=rs.getInt(1);

				int Product_ID = rs.getInt(1);
				MProduct mp = new MProduct(Env.getCtx(), Product_ID, null);
				m_productList.add(new KeyNamePair(rs.getInt(1), mp.getValue() + "-" + mp.getName()));

				// m_lt_sampleregistration_ID=rs.getInt(4);
				// m_INout_ID=rs.getInt(5);
				// t_INout_ID = rs.getInt(2);
				// potency=rs.getBigDecimal(6);
				// guaranteedate=rs.getTimestamp(7);
				// m_attributesetinstance_ID= rs.getInt(8);// sample receiving attribute
				/*
				 * try{ if(m_status.compareTo("P")!=0){ if(m_status.compareTo("R")!=0) {
				 * m_display_sampleregistration_ID=m_lt_sampleregistration_ID; } } }catch
				 * (Exception e1) { m_display_sampleregistration_ID=m_lt_sampleregistration_ID;
				 * }
				 */

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

	}

	int T_Order_Trx_ID = 0;

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {

		form.getChildren().clear();

		m_selectionList.clear();//
		isleftmulSelection = false;
		isrightmulSelection = false;
		m_productList.clear();
		FabricselectionList.clear();
		rejectionList.clear();

		// grpHeaderSelectionPanel.appendChild(title);
		grpHeaderSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto");// background:#ccffff;
		form.appendChild(grpHeaderSelectionPanel);
		form.setTooltiptext("www.sysnova.com");

		grpFabricSelectionPanel.setStyle("width:100%;overflow:auto");
		form.appendChild(grpFabricSelectionPanel);

		grpSelectProd.setStyle("height:50%; width:100%;overflow:auto");
		form.appendChild(grpSelectProd);

		FabricselectionList.clear();
		rejectionList.clear();

		confirmPanel.setStyle("height:20%;width:90%;left:0%");
		form.appendChild(confirmPanel);
		// this.setBorder("normal");
		Grid parameterLayout1 = GridFactory.newGridLayout();
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		confirmPanel.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		Rows rows = parameterLayout1.newRows();
		Row row1 = rows.newRow();
		grpSelectProd.getChildren().clear();
		// grpSelectProd1.getChildren().clear();
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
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
	int C_Year_ID = 0;
	int T_Event_ID = 0;
	int C_BPartner_ID = 0;
	int T_FabricColor_ID = 0;
	int M_AttributeSet_Instance_ID = 0;
	int m_Locator_ID = 0;
	int M_Product_Category_ID = 0;
	int M_WareHouse_ID = 0;
	String locName = "";
	String MoveDocument = "";
	String StyleName = "";
	String year = "";
	int C_Invoice_ID = 0;
	int invoiceComplete = 0;
	Grid parameterLayout2;
	Grid parameterLayout3;
	BigDecimal avlQtyNow = Env.ZERO;

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();
		// if(source == sampleNoTextBox){
		if (source == sampleRegno) {

			String grnNO = "";
			m_INout_ID = 0;
			ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
			KeyNamePair sampleFieldKeyNamePair = null;
			Object sampleFieldvalue = null;

			if (sampleFieldLIST != null) {
				sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
				sampleFieldvalue = sampleFieldKeyNamePair.getKey();
				grnNO = sampleFieldKeyNamePair.getName();
				m_INout_ID = Integer.valueOf(sampleFieldKeyNamePair.getKey() + "");
			}
			mrnDateField.setValue(null);
			supplierField.setValue("");
			avlQtyNow = Env.ZERO;
			FabricselectionList.clear();
			rejectionList.clear();
			grpSelectProd.getChildren().clear();
			if (prows != null)
				prows.getChildren().clear();
			if (topRow != null)
				topRow.getChildren().clear();
			m_selectionList.clear();
			parameterLayoutPlan.setVisible(false);
			parameterLayoutFabric.setVisible(false);

			m_locator_form_ID = 0;
			qrnQtyValue.setValue("");
			qtyField.setValue(null);
			qcNoValue.setValue("");
			qcstatusValue.setValue("");
			ProductFieldvalue.setValue("");
			LotField.setValue("");

			sampleRegLineno.removeAllItems();
			whtoField.removeAllItems();
			whto_ID = 0;
			locField.removeAllItems();
			m_Locator_ID = 0;
			locName = "";
			qcpassdateField.setValue(null);
			qcpassQtyField.setValue("");
			avalQtyField.setValue(null);

			// String grnNO=sampleNoTextBox.getValue();
			m_no = grnNO;
			// getAnalysisResult(grnNO);
			if (m_INout_ID > 0) {
				MInOut tinOut = new MInOut(Env.getCtx(), m_INout_ID, null);
				C_Order_ID = tinOut.getC_Order_ID();
				mrnDateField.setValue(tinOut.getMovementDate());
				MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, null);
				supplierField.setValue(ordr.getC_BPartner().getName());
				MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt != null && dt.getName().equals("L/C Purchase Order")) {
					// invLabel.setVisible(true);
					// invField.setVisible(true);
					invField.removeAllItems();
					KeyNamePair[] invKeyNamePair = getInvID(C_Order_ID);
					for (int i = 0; i < invKeyNamePair.length; i++) {
						invField.appendItem(invKeyNamePair[i].getName(), invKeyNamePair[i]);
					}
				}
				getfromloc(m_INout_ID);
				if (m_locator_form_ID > 0) {
					MLocator loc = new MLocator(Env.getCtx(), m_locator_form_ID, get_TrxName());
					locfromField.setValue(loc.getValue());
				}
				/*
				 * qrnQtyValue.setValue(""); qtyField.setValue(null); qcNoValue.setValue("");
				 * qcstatusValue.setValue("");
				 */

				// ProductField.removeAllItems();
				// LotField.removeAllItems();

				KeyNamePair[] SampleLineKeyNamePair = getSampleMRNLineNo(m_INout_ID);
				for (int i = 0; i < SampleLineKeyNamePair.length; i++) {
					sampleRegLineno.appendItem(SampleLineKeyNamePair[i].getName(), SampleLineKeyNamePair[i]);
				}

				whto_ID = 0;
				KeyNamePair[] whtoKeyNamePair = getwhto();
				whtoField.setRows(1);
				whtoField.setMold("select");
				for (int i = 0; i < whtoKeyNamePair.length; i++) {
					whtoField.appendItem(whtoKeyNamePair[i].getName(), whtoKeyNamePair[i]);
				}

				/*
				 * KeyNamePair[] locKeyNamePair = getloc(); locField.setRows(1);
				 * locField.setMold("select"); for (int i = 0; i < locKeyNamePair.length; i++) {
				 * locField.appendItem(locKeyNamePair[i].getName(), locKeyNamePair[i]); }
				 */

				// ========================
				if (tinOut != null) {
				}
			}
			// =========================

			// if (locKeyNamePair != null && locKeyNamePair.length > 1) {
			// locField.setSelectedIndex(0);
			// }

			// if(lT_receiving_ID>1){
			// if(m_productList>1){
			/*
			 * if(m_productList.size()>1){
			 * 
			 * //----- X_T_InOut tinOut=new X_T_InOut(Env.getCtx(),t_INout_ID,null);
			 * C_Order_ID = tinOut.getC_Order_ID() ; MOrder ordr=new
			 * MOrder(Env.getCtx(),C_Order_ID,null);
			 * supplierField.setValue(ordr.getC_BPartner().getName()); MDocType dt =
			 * MDocType.get(Env.getCtx(), ordr.getC_DocType_ID()); if
			 * (dt.getName().equals("L/C Purchase Order")) { invLabel.setVisible(true);
			 * invField.setVisible(true); invField.removeAllItems(); KeyNamePair[]
			 * invKeyNamePair = getInvID(C_Order_ID); for (int i = 0; i <
			 * invKeyNamePair.length; i++) {
			 * invField.appendItem(invKeyNamePair[i].getName(), invKeyNamePair[i]); } }
			 * 
			 * getfromloc(t_INout_ID); if(m_locator_form_ID>0) { MLocator loc = new
			 * MLocator(Env.getCtx(), m_locator_form_ID, get_TrxName());
			 * locfromField.setValue(loc.getValue()); } qrnQtyValue.setValue("");
			 * qtyField.setValue(null); qcNoValue.setValue(""); qcstatusValue.setValue("");
			 * 
			 * ProductField.removeAllItems(); LotField.removeAllItems();
			 * 
			 * KeyNamePair[] retValue = new KeyNamePair[m_productList.size()];
			 * m_productList.toArray(retValue);
			 * 
			 * ProductField.setRows(1); ProductField.setMold("select");
			 * 
			 * for (int i = 0; i < retValue.length; i++) {
			 * ProductField.appendItem(retValue[i].getName(),retValue[i]); } if (retValue !=
			 * null && retValue.length > 1) { ProductField.setSelectedIndex(0);
			 * ProductField.setVisible(true); }
			 * 
			 */

			// MProduct mp=new MProduct(Env.getCtx(),m_Product_ID,null);
			// productValue.setValue(""+mp.getValue()+"-"+mp.getName());

			/*
			 * LotField.removeAllItems(); KeyNamePair[] AttrKeyNamePair =
			 * getAttributeList(t_INout_ID,m_Product_ID);
			 * 
			 * LotField.setRows(1); LotField.setMold("select");
			 * 
			 * for (int i = 0; i < AttrKeyNamePair.length; i++) {
			 * LotField.appendItem(AttrKeyNamePair[i].getName(),AttrKeyNamePair[i]); } if
			 * (AttrKeyNamePair != null && AttrKeyNamePair.length > 1) {
			 * LotField.setSelectedIndex(0); LotField.setVisible(true); }
			 */

			/*
			 * ListItem lotFieldLIST = LotField.getSelectedItem(); KeyNamePair
			 * lotFieldKeyNamePair = null; Object lotFieldvalue=null;
			 * //m_attributesetinstance_ID=0; qtyField.setValue(null); if (lotFieldLIST !=
			 * null) { lotFieldKeyNamePair = (KeyNamePair)lotFieldLIST.getValue();
			 * lotFieldvalue= lotFieldKeyNamePair.getKey();
			 * //m_attributesetinstance_ID=Integer.valueOf( lotFieldvalue+"").intValue(); }
			 * 
			 * if(AttrKeyNamePair.length <=1) { getInformationSM_withOutLot(grnNO);
			 * 
			 * if(lT_receiving_ID>1){
			 * 
			 * MInOut minOut=new MInOut(Env.getCtx(),m_INout_ID,null); MInOutLine[]
			 * mInOutLines = minOut.getLines(false); for (int i = 0; i < mInOutLines.length;
			 * i++){ MInOutLine mInOutLine = mInOutLines[i];
			 * if(mInOutLine.getM_Product_ID()==m_Product_ID) { //MProduct mp=new
			 * MProduct(Env.getCtx(),m_Product_ID,null);
			 * qrnQtyValue.setValue(""+mInOutLine.getQtyEntered());
			 * productValue.setValue(""+mp.getValue()+"-"+mp.getName());
			 * avlQtyNow=mInOutLine.getQtyEntered(); qtyField.setValue(null); } }
			 * if(m_display_sampleregistration_ID!=0){
			 * qcstatusValue.setValue("Not Completed");
			 * qcNoValue.setValue(""+m_display_sampleregistration_ID);
			 * FDialog.error(m_WindowNo, this,
			 * "Error","Analysis not completed for this GNR No. QC No: "
			 * +m_display_sampleregistration_ID); return; } if(m_status.compareTo("R")==0)
			 * qcstatusValue.setValue("Reject"); if(m_status.compareTo("P")==0){
			 * qcstatusValue.setValue("Passed"); parameterLayoutPlan.setVisible(true);
			 * parameterLayoutFabric.setVisible(true);
			 * 
			 * }
			 * 
			 * qcNoValue.setValue(""+m_lt_sampleregistration_ID); locField.removeAllItems();
			 * KeyNamePair[] locKeyNamePair = getloc(); locField.setRows(1);
			 * locField.setMold("select");
			 * 
			 * for (int i = 0; i < locKeyNamePair.length; i++) {
			 * locField.appendItem(locKeyNamePair[i].getName(),locKeyNamePair[i]); } if
			 * (locKeyNamePair != null && locKeyNamePair.length > 1) {
			 * locField.setSelectedIndex(0); }
			 * 
			 * //loctorEnterPanel(); } else{ FDialog.error(m_WindowNo, this,
			 * "Error","No SamleRegistration Found for this GRN and for this Organization."
			 * + ""); return; }
			 * 
			 * }
			 */

			/*
			 * //---Ayesha //MInOut minOut=new MInOut(Env.getCtx(),m_INout_ID,null);
			 * //MInOutLine[] mInOutLines = minOut.getLines(false); //X_T_InOut minOut=new
			 * X_T_InOut(Env.getCtx(),t_INout_ID,null); ArrayList mInOutLines =
			 * getLines(t_INout_ID);
			 * 
			 * //for (int i = 0; i < mInOutLines.length; i++){ for (int i = 0; i <
			 * mInOutLines.size(); i++){ //MInOutLine mInOutLine = mInOutLines[i]; Vector
			 * mInOutLine = (Vector) mInOutLines.get(i); int M_Product_ID =
			 * Integer.valueOf(mInOutLine.get(0)+"").intValue(); int attributesetinstance_id
			 * = Integer.valueOf(mInOutLine.get(1)+"").intValue(); BigDecimal QtyEntered =
			 * new BigDecimal(mInOutLine.get(2)+"");
			 * //if(mInOutLine.getM_Product_ID()==m_Product_ID ) if( (M_Product_ID
			 * ==m_Product_ID) && ( attributesetinstance_id == m_attributesetinstance_ID) )
			 * { MProduct mp=new MProduct(Env.getCtx(),m_Product_ID,null);
			 * qrnQtyValue.setValue(""+QtyEntered);//mInOutLine.getQtyEntered());
			 * productValue.setValue(""+mp.getValue()+"-"+mp.getName());
			 * avlQtyNow=QtyEntered;//mInOutLine.getQtyEntered(); qtyField.setValue(null); }
			 * //--end } if(m_display_sampleregistration_ID!=0){
			 * qcstatusValue.setValue("Not Completed");
			 * qcNoValue.setValue(""+m_display_sampleregistration_ID);
			 * FDialog.error(m_WindowNo, this,
			 * "Error","Analysis not completed for this GNR No. QC No: "
			 * +m_display_sampleregistration_ID); return; } if(m_status.compareTo("R")==0)
			 * qcstatusValue.setValue("Reject"); if(m_status.compareTo("P")==0){
			 * qcstatusValue.setValue("Passed"); parameterLayoutPlan.setVisible(true);
			 * parameterLayoutFabric.setVisible(true); //--LotField }
			 * 
			 * qcNoValue.setValue(""+m_lt_sampleregistration_ID); locField.removeAllItems();
			 * KeyNamePair[] locKeyNamePair = getloc(); locField.setRows(1);
			 * locField.setMold("select");
			 * 
			 * for (int i = 0; i < locKeyNamePair.length; i++) {
			 * locField.appendItem(locKeyNamePair[i].getName(),locKeyNamePair[i]); } if
			 * (locKeyNamePair != null && locKeyNamePair.length > 1) {
			 * locField.setSelectedIndex(0); }
			 */

			// loctorEnterPanel();
			/*
			 * } else{
			 * 
			 * ProductField.removeAllItems(); LotField.removeAllItems();
			 * 
			 * 
			 * FDialog.error(m_WindowNo, form,
			 * "Error","Product not found for this GRN and for this Organization." + "");
			 * return; }
			 */

		}
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source instanceof Checkbox) {
			// confirmPanel.setEnabled("Ok", true);
			cmd_Selection(source);

		} // JCheckBox or JRadioButton

		else if (source == whtoField) {
			whto_ID = 0;
			ListItem locFieldLIST = whtoField.getSelectedItem();
			KeyNamePair locFieldKeyNamePair = null;
			Object locFieldvalue = null;

			if (locFieldLIST != null) {
				locFieldKeyNamePair = (KeyNamePair) locFieldLIST.getValue();
				locFieldvalue = locFieldKeyNamePair.getKey();
				whto_ID = Integer.valueOf(locFieldvalue + "").intValue();

			}
			m_Locator_ID = 0;
			locName = "";
			locField.removeAllItems();
			KeyNamePair[] locKeyNamePair = getloc();
			locField.setRows(1);
			locField.setMold("select");
			for (int i = 0; i < locKeyNamePair.length; i++) {
				locField.appendItem(locKeyNamePair[i].getName(), locKeyNamePair[i]);
			}
		}

		else if (source == locField) {
			ListItem locFieldLIST = locField.getSelectedItem();
			KeyNamePair locFieldKeyNamePair = null;
			Object locFieldvalue = null;
			m_Locator_ID = 0;
			locName = "";
			qtyField.setValue(null);
			if (locFieldLIST != null) {
				locFieldKeyNamePair = (KeyNamePair) locFieldLIST.getValue();
				locFieldvalue = locFieldKeyNamePair.getKey();
				m_Locator_ID = Integer.valueOf(locFieldvalue + "").intValue();
				locName = locFieldKeyNamePair.getName();
			}
			if (m_Locator_ID > 1) {
				qtyField.setReadWrite(true);
			}
		} else if (source == sampleRegLineno) {
			ListItem linelist = sampleRegLineno.getSelectedItem();
			KeyNamePair lineFieldKeyNamePair = null;
			Object lineFieldvalue = null;
			m_M_InOutLine_ID = 0;
			qtyField.setValue(null);
			if (linelist != null) {
				lineFieldKeyNamePair = (KeyNamePair) linelist.getValue();
				lineFieldvalue = lineFieldKeyNamePair.getKey();
				m_M_InOutLine_ID = Integer.valueOf(lineFieldvalue + "").intValue();
			}
			avalQtyField.setValue(null);
			if (m_M_InOutLine_ID > 0) {
				m_lt_analysis_ID = 0;
				MInOutLine line = new MInOutLine(Env.getCtx(), m_M_InOutLine_ID, null);

				int LT_Analysis_ID = 0;
				String sql = "  select a.LT_Analysis_ID " + " from  LT_Analysis a "
						+ " join M_InOutLine tl on(tl.M_InOutLine_ID = a.M_InOutLine_ID) "
						+ " join M_InOut t on(t.M_InOut_ID = tl.M_InOut_ID) "
						+ " join M_Product mp on(mp.M_Product_ID = tl.M_Product_ID) "
						+ " where ( MRReceiveQty<=0 or MRReceiveQty is null) "
						// + " (QtyPass-MRReceiveQty) > 0"
						+ " and QtyPass > 0  " + " and a.M_InOutLine_ID = " + m_M_InOutLine_ID;

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						LT_Analysis_ID = rs.getInt(1);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e2) {
					log.log(Level.SEVERE, sql.toString(), e2);
				}

				if (LT_Analysis_ID > 0) {
					m_lt_analysis_ID = LT_Analysis_ID;
					X_LT_Analysis analysis = new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID, null);
					X_LT_SampleRegistration sr = new X_LT_SampleRegistration(Env.getCtx(),
							analysis.getLT_SampleRegistration_ID(), null);
					m_status = analysis.getStatus();
					if (m_status.compareTo("P") == 0) {
						qcstatusValue.setValue("Passed");
					}
					// qcstatusValue.setValue(analysis.getStatus());
					qcNoValue.setValue(sr.getDocumentNo());
					qrnQtyValue.setValue(analysis.getQtyPass() + "");

					qcpassQtyField.setValue(analysis.getQtyPass() + "");

					if (analysis.getConfirmDate() != null) {
						qcpassdateField.setValue(analysis.getConfirmDate());
					} else {
						qcpassdateField.setValue(analysis.getDate1());
					}

					BigDecimal avQty = getavailableQty(line.getM_Product_ID(), line.getM_Locator_ID(),
							line.getM_AttributeSetInstance_ID());
					avalQtyField.setValue(avQty);

					parameterLayoutPlan.setVisible(true);
					parameterLayoutFabric.setVisible(true);

					/*
					 * locField.removeAllItems(); KeyNamePair[] locKeyNamePair = getloc();
					 * locField.setRows(1); locField.setMold("select");
					 * 
					 * for (int i = 0; i < locKeyNamePair.length; i++) {
					 * locField.appendItem(locKeyNamePair[i].getName(), locKeyNamePair[i]); } if
					 * (locKeyNamePair != null && locKeyNamePair.length > 1) {
					 * locField.setSelectedIndex(0); }
					 */
				}
				MProduct mp = new MProduct(Env.getCtx(), line.getM_Product_ID(), null);
				ProductFieldvalue.setValue(mp.getValue() + "-" + mp.getName());
				m_Product_ID = line.getM_Product_ID();
				MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
						line.getM_AttributeSetInstance_ID(), null);
				LotField.setValue(attr.getDescription());
				m_attributesetinstance_ID = line.getM_AttributeSetInstance_ID();

			} else {

				qcstatusValue.setValue("");
				qcNoValue.setValue("");
				qrnQtyValue.setValue("");
				ProductFieldvalue.setValue("");
				LotField.setValue("");
				m_Product_ID = 0;
				m_attributesetinstance_ID = 0;
				m_lt_analysis_ID = 0;

				avalQtyField.setValue(null);
				qcpassdateField.setValue(null);
				qcpassQtyField.setValue("");
			}

		}
		/*
		 * else if (source == LotField) {
		 * 
		 * ListItem lotFieldLIST = LotField.getSelectedItem(); KeyNamePair
		 * lotFieldKeyNamePair = null; Object lotFieldvalue=null;
		 * m_attributesetinstance_ID=0; qtyField.setValue(null); if (lotFieldLIST !=
		 * null) { lotFieldKeyNamePair = (KeyNamePair)lotFieldLIST.getValue();
		 * lotFieldvalue= lotFieldKeyNamePair.getKey();
		 * m_attributesetinstance_ID=Integer.valueOf( lotFieldvalue+"").intValue(); }
		 * 
		 * if(m_attributesetinstance_ID >1) { getInformationSM(t_INout_ID,
		 * m_attributesetinstance_ID);
		 * 
		 * if(lT_receiving_ID>1){ ArrayList mInOutLines = getLines(t_INout_ID);
		 * 
		 * //for (int i = 0; i < mInOutLines.length; i++){ for (int i = 0; i <
		 * mInOutLines.size(); i++){ //MInOutLine mInOutLine = mInOutLines[i]; Vector
		 * mInOutLine = (Vector) mInOutLines.get(i); int M_Product_ID =
		 * Integer.valueOf(mInOutLine.get(0)+"").intValue(); int attributesetinstance_id
		 * = Integer.valueOf(mInOutLine.get(1)+"").intValue(); BigDecimal QtyEntered =
		 * new BigDecimal(mInOutLine.get(2)+"");
		 * //if(mInOutLine.getM_Product_ID()==m_Product_ID ) if( (M_Product_ID
		 * ==m_Product_ID) && ( attributesetinstance_id == m_attributesetinstance_ID) )
		 * { MProduct mp=new MProduct(Env.getCtx(),m_Product_ID,null);
		 * qrnQtyValue.setValue(""+QtyEntered);//mInOutLine.getQtyEntered());
		 * productValue.setValue(""+mp.getValue()+"-"+mp.getName());
		 * //if(m_status.compareTo("R")==0)
		 * //avlQtyNow=QtyEntered;//mInOutLine.getQtyEntered(); qtyField.setValue(null);
		 * } //--end } if(m_display_sampleregistration_ID!=0){
		 * qcstatusValue.setValue("Not Completed");
		 * qcNoValue.setValue(""+m_display_sampleregistration_ID);
		 * FDialog.error(m_WindowNo, form,
		 * "Error","Analysis not completed for this GNR No. QC No: "
		 * +m_display_sampleregistration_ID); return; } if(m_status.compareTo("R")==0) {
		 * qcstatusValue.setValue("Reject"); parameterLayoutPlan.setVisible(true);
		 * parameterLayoutFabric.setVisible(true); } if(m_status.compareTo("P")==0){
		 * qcstatusValue.setValue("Passed"); parameterLayoutPlan.setVisible(true);
		 * parameterLayoutFabric.setVisible(true); //--LotField }
		 * 
		 * qcNoValue.setValue(""+m_lt_sampleregistration_ID); locField.removeAllItems();
		 * KeyNamePair[] locKeyNamePair = getloc(); locField.setRows(1);
		 * locField.setMold("select");
		 * 
		 * for (int i = 0; i < locKeyNamePair.length; i++) {
		 * locField.appendItem(locKeyNamePair[i].getName(),locKeyNamePair[i]); } if
		 * (locKeyNamePair != null && locKeyNamePair.length > 1) {
		 * locField.setSelectedIndex(0); } } else{ FDialog.error(m_WindowNo, form,
		 * "Error","No SamleRegistration Found for this GRN and for this Organization."
		 * + ""); return; } }else { //--clear all }
		 * 
		 * }
		 */
		/*
		 * else if(source==ProductField) { LotField.removeAllItems();
		 * qrnQtyValue.setValue(""); qtyField.setValue(null); qcNoValue.setValue("");
		 * qcstatusValue.setValue("");
		 * 
		 * ListItem ProductFieldLIST = ProductField.getSelectedItem(); KeyNamePair
		 * ProductFieldKeyNamePair = null; Object ProductFieldvalue=null;
		 * m_attributesetinstance_ID=0; qtyField.setValue(null); if (ProductFieldLIST !=
		 * null) { ProductFieldKeyNamePair = (KeyNamePair)ProductFieldLIST.getValue();
		 * ProductFieldvalue= ProductFieldKeyNamePair.getKey();
		 * m_Product_ID=Integer.valueOf( ProductFieldvalue+"").intValue(); }
		 * 
		 * if(m_Product_ID>1) { LotField.removeAllItems(); KeyNamePair[] AttrKeyNamePair
		 * = getAttributeList(t_INout_ID,m_Product_ID);
		 * 
		 * LotField.setRows(1); LotField.setMold("select");
		 * 
		 * for (int i = 0; i < AttrKeyNamePair.length; i++) {
		 * LotField.appendItem(AttrKeyNamePair[i].getName(),AttrKeyNamePair[i]); } if
		 * (AttrKeyNamePair != null && AttrKeyNamePair.length > 1) {
		 * LotField.setSelectedIndex(0); LotField.setVisible(true); } MProduct mp=new
		 * MProduct(Env.getCtx(),m_Product_ID,null); // if(AttrKeyNamePair.length <=1) {
		 * 
		 * //===========================rechecking String sql =
		 * "SELECT coalesce(M_AttributesetInstance_ID,0) " + "  FROM T_InOutLine" +
		 * "  where  M_Product_ID="+m_Product_ID+"" + " AND T_InOut_ID ="+t_INout_ID;
		 * //+ " and ad_client_ID = "; int M_AttributesetInstance_ID
		 * =DB.getSQLValue(get_TrxName(), sql);
		 * 
		 * if(M_AttributesetInstance_ID >0) { FDialog.error(m_WindowNo, form,
		 * "Error","Temporary line have Attrbutesetinstance_ID, not found in Receving entry. Product: ["
		 * +mp.getValue()+"]");// "+m_display_sampleregistration_ID); return; }
		 * 
		 * //=======================
		 * 
		 * getInformationSM_withOutLot(m_no);
		 * 
		 * if(lT_receiving_ID>1){ //MProduct mp=new
		 * MProduct(Env.getCtx(),m_Product_ID,null); MInOut minOut=new
		 * MInOut(Env.getCtx(),m_INout_ID,null); MInOutLine[] mInOutLines =
		 * minOut.getLines(false); for (int i = 0; i < mInOutLines.length; i++){
		 * MInOutLine mInOutLine = mInOutLines[i];
		 * if(mInOutLine.getM_Product_ID()==m_Product_ID) { //MProduct mp=new
		 * MProduct(Env.getCtx(),m_Product_ID,null);
		 * qrnQtyValue.setValue(""+mInOutLine.getQtyEntered());
		 * productValue.setValue(""+mp.getValue()+"-"+mp.getName());
		 * //avlQtyNow=mInOutLine.getQtyEntered(); qtyField.setValue(null); } }
		 * if(m_display_sampleregistration_ID!=0){
		 * qcstatusValue.setValue("Not Completed");
		 * qcNoValue.setValue(""+m_display_sampleregistration_ID);
		 * FDialog.error(m_WindowNo, form,
		 * "Error","Analysis not completed for this GNR No. QC No: "
		 * +m_display_sampleregistration_ID); return; } if(m_status.compareTo("R")==0) {
		 * qcstatusValue.setValue("Reject"); // parameterLayoutPlan.setVisible(true);
		 * parameterLayoutFabric.setVisible(true); } // if(m_status.compareTo("P")==0){
		 * qcstatusValue.setValue("Passed"); parameterLayoutPlan.setVisible(true);
		 * parameterLayoutFabric.setVisible(true);
		 * 
		 * }
		 * 
		 * qcNoValue.setValue(""+m_lt_sampleregistration_ID); locField.removeAllItems();
		 * KeyNamePair[] locKeyNamePair = getloc(); locField.setRows(1);
		 * locField.setMold("select");
		 * 
		 * for (int i = 0; i < locKeyNamePair.length; i++) {
		 * locField.appendItem(locKeyNamePair[i].getName(),locKeyNamePair[i]); } if
		 * (locKeyNamePair != null && locKeyNamePair.length > 1) {
		 * locField.setSelectedIndex(0); }
		 * 
		 * //loctorEnterPanel(); } else{ FDialog.error(m_WindowNo, form,
		 * "Error","No SamleRegistration Found for this GRN Product and for this Organization."
		 * + ""); return; } // } }
		 * 
		 * }
		 */
		else if (source == invField) {
			ListItem listPeriod = invField.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				T_Inv_ID = 0;
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				T_Inv_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
		}
		// end

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			// if(m_status.compareTo("P")==0)
			if (FabricselectionList.size() > 0)
				move_IsCheck();
			else {
				FDialog.error(m_WindowNo, form, "Error", "No Record Found.");
				return;
			}
			/*
			 * else{ rejectmove_IsCheck(); }
			 */
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			/*
			 * boolean ask = FDialog.ask(m_WindowNo, form, "Confirm to Cancle"); if(ask)
			 * SessionManager.getAppDesktop().closeActiveWindow();
			 */
			try {
				FDialog.ask(m_WindowNo, form, "Confirm to Cancle", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							SessionManager.getAppDesktop().closeActiveWindow();
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	}

	private void getfromloc(int t_inout_ID) {

		String sql = " select distinct m_locator_id from M_InOutLine line join M_inout inout on(inout.M_inout_ID = line.M_inout_ID) "
				+ " where inout.M_inout_ID= " + t_inout_ID;
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("from loc=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {

				m_locator_form_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getInformationSM_withOutLot(String grnNO) {

		potency = Env.ZERO;
		guaranteedate = null;
		m_INout_ID = 0;
		lT_receiving_ID = 0;
		m_status = "";
		m_Product_ID = 0;
		m_lt_sampleregistration_ID = 0;
		String sql = null;
		m_display_sampleregistration_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = " select r.LT_receiving_ID,a.status,r.m_product_ID,l.lt_sampleregistration_ID,m.m_Inout_ID,a.potency,a.guaranteedate from m_Inout m"
				+ " left join LT_receiving r on(m.m_Inout_ID=r.m_Inout_ID) "
				+ " join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID)"
				+ " left join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID)"
				+ " where m.AD_Client_ID=" + AD_Client_ID + " And  m.documentNo='" + grnNO + "' and m.docstatus='DR' "
				+ " AND m.AD_Org_ID=" + AD_Org_ID + "order by a.status ";

		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				lT_receiving_ID = rs.getInt(1);
				m_status = rs.getString(2);
				m_Product_ID = rs.getInt(3);
				m_lt_sampleregistration_ID = rs.getInt(4);
				m_INout_ID = rs.getInt(5);
				potency = rs.getBigDecimal(6);
				guaranteedate = rs.getTimestamp(7);
				try {
					if (m_status.compareTo("P") != 0) {
						if (m_status.compareTo("R") != 0) {
							m_display_sampleregistration_ID = m_lt_sampleregistration_ID;
						}
					}
				} catch (Exception e1) {
					m_display_sampleregistration_ID = m_lt_sampleregistration_ID;
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getInformationSM(int t_INout_ID, int m_attributesetinstance_ID) {

		potency = Env.ZERO;
		guaranteedate = null;
		lT_receiving_ID = 0;
		m_status = "";
		m_lt_sampleregistration_ID = 0;
		String sql = null;
		m_display_sampleregistration_ID = 0;

		sql = "  select r.LT_receiving_ID,a.status,r.m_product_ID,l.lt_sampleregistration_ID,a.potency,a.guaranteedate"
				+ " from " + " LT_receiving  r "
				+ " join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID) "
				+ " join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID) "
				+ " where r.t_inout_id = " + t_INout_ID + " and r.m_attributesetinstance_ID= "
				+ m_attributesetinstance_ID;

		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				lT_receiving_ID = rs.getInt(1);
				m_status = rs.getString(2);

				m_lt_sampleregistration_ID = rs.getInt(4);
				potency = rs.getBigDecimal(5);
				guaranteedate = rs.getTimestamp(6);
				try {
					if (m_status.compareTo("P") != 0) {
						if (m_status.compareTo("R") != 0) {
							m_display_sampleregistration_ID = m_lt_sampleregistration_ID;
						}
					}
				} catch (Exception e1) {
					m_display_sampleregistration_ID = m_lt_sampleregistration_ID;
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private KeyNamePair[] getAttributeList(int t_INout_ID, int m_Product_ID) {

		String sql = " select  coalesce(r.m_attributesetinstance_ID,0),  att.description from " + "  LT_receiving r "
				+ "  join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID) "
				+ "  join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID)"
				+ "  join t_inout tinout on(r.t_InOut_ID = tinout.t_InOut_ID)"
				+ "  join M_AttributeSetInstance att on(att.M_AttributeSetInstance_ID= r.m_attributesetinstance_ID)"
				+ " where tinout.t_InOut_ID= " + t_INout_ID + " and r.m_product_id = " + m_Product_ID + // " and
																										// a.status =
																										// 'P' "+
				" and  r.m_attributesetinstance_ID not in( " + " select  coalesce(ml.m_attributesetinstance_ID,0) from "
				+ " m_InOut m  " + " join m_InOutLine ml on(m.m_InOut_ID = ml.m_InOut_ID) "
				+ " join t_InOutLine tl on (ml.t_InOutLine_ID = tl.t_InOutLine_ID) "
				+ " join t_InOut t on( t.t_InOut_ID = tl.t_InOut_ID) " + " where t.t_InOut_ID= " + t_INout_ID
				+ " and ml.m_product_id = " + m_Product_ID + "  and  m.docstatus ='CO' " + " )";

		return DB.getKeyNamePairs(sql, true);

	}

	private boolean isIntegerValue(BigDecimal bd) {
		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
	}

	private void rejectmove_IsCheck() {

		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return;
		}
		MProduct mp = new MProduct(Env.getCtx(), m_Product_ID, null);
		try {
			if (mp.getAttributeSet().get_ID() < 1) {
				FDialog.error(m_WindowNo, form, "Error", "Product Attributeset not valid.");
				return;
			}
		} catch (Exception e) {
			FDialog.error(m_WindowNo, form, "Error", "Product AttributeSet not found");
			return;
		}
		if (mp.getAttributeSet().get_ID() != M_AttributeSetRaw_ID) {
			M_AttributeSetRaw_ID = 0;
		}

		String givenMovementList_msg = "<b><font size=1>Confirm Order.</font></b>";

		givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
				+ "<td BGCOLOR='#FFA07A'><font size=1>LOCATOR NAME</font></td>"
				+ "<td BGCOLOR='#FFA07A' colspan=2><font size=1>" + "QUANTIRY" + "</font></td>" + "</tr>";

		// MLocator lo=new MLocator(Env.getCtx(),rejectGstore_Locator_ID,get_TrxName());
		givenMovementList_msg = givenMovementList_msg
				// + "<table border='1'>"
				+ "<tr>"
				// + "<td BGCOLOR='#339999'><font size=1>"+lo.getValue()+"</font></td>"
				+ "<td BGCOLOR='#339999'><font size=1>" + avlQtyNow + "</font></td>" + "</tr>";

		if (M_AttributeSetRaw_ID > 0) {

		}
		// else if (mAttributeSetActive_ID>0){

		// }
		else {
			// FDialog.error(m_WindowNo, form, "Error","Attribute Set not founf for thos GRN
			// Product.");
			// return;
		}
		givenMovementList_msg = givenMovementList_msg + "</table><table>";

		try {
			FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						// rejectmove_Save();
					}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	MOrder porder = null;

	private void move_IsCheck() {

		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return;
		}

		// ===============added by Ayesha, lc changes of priyanka apu @21/09/2020
		MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, null);
		MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
		if (dt.getName().equals("L/C Purchase Order")) {
			if (T_Inv_ID <= 0) {
				// FDialog.error(m_WindowNo, form, "FillMandatory",
				/// " Under Shipment Document For Lc MR. Please contact With Commercial
				// Department.");
				// isEntered = false;
				// return;

			}

		}
		// ==== end Ayesha

		MProduct mp = new MProduct(Env.getCtx(), m_Product_ID, null);
		try {
			if (mp.getAttributeSet().get_ID() < 1) {
				FDialog.error(m_WindowNo, form, "Error", "Product Attributeset not valid.");
				return;
			}
		} catch (Exception e) {
			FDialog.error(m_WindowNo, form, "Error", "Product AttributeSet not found");
			return;
		}
		if (mp.getAttributeSet().get_ID() != M_AttributeSetRaw_ID) {
			M_AttributeSetRaw_ID = 0;
		}
		String givenMovementList_msg = "";// "<b><font size=1>Confirm Order.</font></b>";

		if (isSelectionSelected(isMove)) {
			givenMovementList_msg = givenMovementList_msg + "<b><font size=1>Confirm Receive and Move.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#FFA07A'><font size=1>LOCATOR NAME</font></td>"
					+ "<td BGCOLOR='#FFA07A' colspan=2><font size=1>" + "QUANTIRY" + "</font></td>" + "</tr>";
		} else {
			givenMovementList_msg = givenMovementList_msg + "<b><font size=1>Confirm Receive</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#FFA07A'><font size=1>LOCATOR NAME</font></td>"
					+ "<td BGCOLOR='#FFA07A' colspan=2><font size=1>" + "QUANTITY" + "</font></td>" + "</tr>";
		}

		// -----------Ayesha

		BigDecimal totalQty = Env.ZERO;
		for (int i = 0; i < FabricselectionList.size(); i++) {
			Vector productLine = (Vector) FabricselectionList.get(i);
			BigDecimal qqty = (BigDecimal) productLine.get(1);
			String loc = String.valueOf(productLine.get(2));
			totalQty = totalQty.add(qqty);
			int loc_id = (Integer) productLine.get(0);

			if (isSelectionSelected(isMove)) {
				if (loc_id <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Locator not found, IsMove selected!");
					return;
				}
			}

			if (isSelectionSelected(isMove)) {
				givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#339999'><font size=1>" + loc
						+ "</font></td>" + "<td BGCOLOR='#339999'><font size=1>" + qqty + "</font></td>" + "</tr>";
			} else {
				givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#339999'><font size=1>"
						+ locfromField.getValue() + "</font></td>" + "<td BGCOLOR='#339999'><font size=1>" + qqty
						+ "</font></td>" + "</tr>";

			}

			int MAttributeSetInstance_To_ID = Integer.valueOf(productLine.get(4) + "").intValue();// ats.get_ID();
			int m_product_id = Integer.valueOf(productLine.get(3) + "").intValue();
			int M_inoutLine_ID = Integer.valueOf(productLine.get(7) + "").intValue();
			MInOutLine InOutLine = new MInOutLine(Env.getCtx(), M_inoutLine_ID, get_TrxName());
			int M_Locator_ID = InOutLine.getM_Locator_ID();
			BigDecimal avalQty = getavailableQty(m_product_id, M_Locator_ID, MAttributeSetInstance_To_ID);

			if (qqty.compareTo(avalQty) == 1) {
				FDialog.error(m_WindowNo, form, "Error", " GRN Qty not available in selected locator.");
				return;
			}

		}
		// available qty
		avlQtyNow = Env.ZERO;
		for (int j = 0; j < FabricselectionList.size(); j++) {
			Vector productLine = (Vector) FabricselectionList.get(j);
			BigDecimal QtyEntered = (BigDecimal) productLine.get(1);
			avlQtyNow = avlQtyNow.add(QtyEntered);
		}

		if (avlQtyNow.compareTo(totalQty) != 0) {
			FDialog.error(m_WindowNo, form, "Error", "Entered Quantity must be equal to GRN Qty.");
			return;
		}

		if (M_AttributeSetRaw_ID > 0) {

		}
		// else if (mAttributeSetActive_ID>0){

		// }
		else {
			// FDialog.error(m_WindowNo, form, "Error","Attribute Set not founf for thos GRN
			// Product.");
			// return;
		}
		givenMovementList_msg = givenMovementList_msg + "</table><table>";

		// end

		/*
		 * boolean ask = FDialog.ask(m_WindowNo, form, givenMovementList_msg); if(ask){
		 * Move_Save(); }
		 */
		try {
			FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						Move_Save();
					}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private void Move_Save() {

		Boolean isCommit = true;
		String info = "";
		MMovement mMovement = null;
		MInOut mInOut = null;
		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered = false;
			return;
		}
		MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, null);
		MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
		if (dt.getName().equals("L/C Purchase Order")) {
			if (T_Inv_ID <= 0) {
				// FDialog.error(m_WindowNo, form, "FillMandatory",
				// " Under Shipment Document For Lc MR. Please contact With Commercial
				// Department.");
				// isEntered = false;
				// return;

			}

		}

		int m_M_Locator_ID = 0;
		MOrder porder = null;
		// String grnNO=sampleNoTextBox.getValue();
		String grnNO = "";
		ListItem sampleFieldLIST = sampleRegno.getSelectedItem();
		KeyNamePair sampleFieldKeyNamePair = null;
		Object sampleFieldvalue = null;

		if (sampleFieldLIST != null) {
			sampleFieldKeyNamePair = (KeyNamePair) sampleFieldLIST.getValue();
			sampleFieldvalue = sampleFieldKeyNamePair.getKey();

			grnNO = sampleFieldKeyNamePair.getName();
		}

		try {
			MAttributeSetInstance ats = null;
			M_AttributeSetInstance_ID = 0;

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

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				String code = "";
				String dsno = "";
				int M_Movement_ID = 0;
				Timestamp issueDate = (Timestamp) issueDateField.getValue();
				MInOut minOut = new MInOut(Env.getCtx(), m_INout_ID, get_TrxName());
				porder = new MOrder(Env.getCtx(), minOut.getC_Order_ID(), get_TrxName());

				// ===========================cREATE mOVEMENT==========================
				if (isSelectionSelected(isMove)) {
					if ((isCommit == true)) {
						String descriptn = (String) descField.getValue();

						mMovement = new MMovement(Env.getCtx(), 0, get_TrxName());
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setDescription("Move Against Receipt:" + minOut.getDocumentNo() + ";" + "M_InOut_ID:"
								+ minOut.getM_InOut_ID());
						Timestamp now = new Timestamp(System.currentTimeMillis());
						mMovement.setMovementDate(issueDate);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);

						mMovement.setUser1_ID(porder.getUser1_ID());
						mMovement.setUser2_ID(porder.getUser2_ID());

						boolean isSavemMovement = mMovement.save();
						if (!isSavemMovement) {
							isCommit = false;
							info = info + "Can not create Movement. " + mMovement.getProcessMsg();
						} else {
							M_Movement_ID = mMovement.get_ID();
						}

						// ================================MoveLIne=====================
						boolean isSavemMovementLine = false;
						HashMap hm1 = new HashMap();
						if (M_Movement_ID > 0 && (isCommit == true)) {

							for (int ii = 0; ii < FabricselectionList.size(); ii++) {
								Vector productLine = (Vector) FabricselectionList.get(ii);
								int loc_id = (Integer) productLine.get(0);
								BigDecimal lineQty = (BigDecimal) productLine.get(1);
								int MAttributeSetInstance_To_ID = Integer.valueOf(productLine.get(4) + "").intValue();// ats.get_ID();
								int m_product_id = Integer.valueOf(productLine.get(3) + "").intValue();
								String status = productLine.get(5) + "";
								int M_inoutLine_ID = Integer.valueOf(productLine.get(7) + "").intValue();
								MInOutLine InOutLine = new MInOutLine(Env.getCtx(), M_inoutLine_ID, get_TrxName());
								int M_Locator_ID = InOutLine.getM_Locator_ID();
								m_M_Locator_ID = M_Locator_ID;
								int LT_Analysis_ID = Integer.valueOf(productLine.get(8) + "").intValue();
								X_LT_Analysis analysis = new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID, get_TrxName());

								MMovementLine mMovementLine = new MMovementLine(mMovement);
								mMovementLine.setM_Product_ID(m_product_id);
								mMovementLine.setDescription("GRN Move Status: " + status);
								mMovementLine.setM_Locator_ID(m_M_Locator_ID);
								mMovementLine.setM_AttributeSetInstance_ID(MAttributeSetInstance_To_ID);
								mMovementLine.setM_LocatorTo_ID(loc_id);
								mMovementLine.setM_AttributeSetInstanceTo_ID(MAttributeSetInstance_To_ID);
								mMovementLine.setMovementQty(lineQty);
								mMovementLine.setAD_Org_ID(AD_Org_ID);
								mMovementLine.setTargetQty(Env.ZERO);
								mMovementLine.setConfirmedQty(Env.ZERO);
								isSavemMovementLine = mMovementLine.save();
								if (!isSavemMovementLine) {
									isCommit = false;
									info = info + "Can not create MovementLine";
								} else {
									analysis.setMRReceiveQty(lineQty);
									if (!analysis.save()) {
										isCommit = false;
										info = info + "<br>" + "\n<font color=red size=3>Error : Analysis not updated ";
									}
								}
							}
						}
					}
					if (mMovement != null) {
						if (isCommit) {

							boolean isProcessed = false;
							isProcessed = mMovement.processIt(mMovement.DOCACTION_Complete);
							if (isProcessed == false) {
								isCommit = false;
								info = info + "mMovement not completeIt. " + mMovement.getProcessMsg() + "\n";
							} else {
								// mMovement.save();
								if (!mMovement.save()) {
									isCommit = false;
									info = info + "mMovement not completeIt. " + mMovement.getProcessMsg() + "\n";
								} else {
									info = info + "Movement Document No: " + mMovement.getDocumentNo();
								}
							}

						} else {
							info = "Error :Movement Not Saved";
							isCommit = false;
						}
					}
					if (mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed)) {

					} else {
						info = "Error :Movement Not Saved";
						isCommit = false;
					}

				}

				if (isCommit == true) {
					trx.commit();

					isSave = true;
					String in = "<font color=blue face=verdana></font><br><font size=2 face=verdana>" + info + "</n>";

					FDialog.info(m_WindowNo, form, in);
					clearAll();

				} else {
					System.out.println("Roll backing ");
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					String in = "<font color=red face=verdana>Transaction has been rollbacked</font><br><font size=2 face=verdana>"
							+ info;
					isSave = true;
					FDialog.info(m_WindowNo, form, in);
				}
			}

			else {
				try {
					trx.rollback();
				} catch (Exception e1) {
					String in = "<font color=red face=verdana>Transaction is not actived.</font><br><font size=2 face=verdana>"
							+ info;
					isSave = true;
					FDialog.info(m_WindowNo, form, in);
				}
			}
		}

		catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			info = info + e.getMessage();

			System.out.println("Roll backing ");
			try {
				trx.rollback();
				SessionManager.getAppDesktop().closeActiveWindow();

			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			FDialog.info(m_WindowNo, form, info);
			System.out.println("Roll backed ");
			info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			FDialog.info(m_WindowNo, form, info);
		} finally {
			if (trx != null)
				trx.close();
		}
	}

	private String m_trxName = null;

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

	/**
	 * release M_Storage() reserved Qty
	 */
	/*
	 * private void clearAll(){ createMainPanel(); enterDateList.clear();
	 * shiftList.clear(); m_selectionList.clear(); isleftmulSelection=false;
	 * isrightmulSelection=false; confirmPanel.setEnabled("Ok", true); }
	 */
	private void clearAll() {
		supplierField.setValue("");
		avlQtyNow = Env.ZERO;
		FabricselectionList.clear();
		rejectionList.clear();
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		m_selectionList.clear();
		parameterLayoutPlan.setVisible(false);
		parameterLayoutFabric.setVisible(false);
		invField.removeAllItems();
		// t_INout_ID=0;
		m_M_InOutLine_ID = 0;
		m_lt_analysis_ID = 0;
		sampleRegno.removeAllItems();
		KeyNamePair[] SampleKeyNamePair = getSampleMRNNo();
		for (int i = 0; i < SampleKeyNamePair.length; i++) {
			sampleRegno.appendItem(SampleKeyNamePair[i].getName(), SampleKeyNamePair[i]);
		}
		mrnDateField.setValue(null);
		sampleRegLineno.removeAllItems();
		KeyNamePair[] SampleLineKeyNamePair = getSampleMRNLineNo(m_INout_ID);
		for (int i = 0; i < SampleLineKeyNamePair.length; i++) {
			sampleRegLineno.appendItem(SampleLineKeyNamePair[i].getName(), SampleLineKeyNamePair[i]);
		}
		qrnQtyValue.setValue("");
		qtyField.setValue(null);
		qcNoValue.setValue("");
		qcstatusValue.setValue("");
		// ProductField.removeAllItems();
		// LotField.removeAllItems();
		ProductFieldvalue.setValue("");
		LotField.setValue("");
		m_locator_form_ID = 0;
		m_INout_ID = 0;
		m_Product_ID = 0;
		m_attributesetinstance_ID = 0;

		qcpassdateField.setValue(null);
		qcpassQtyField.setValue("");
		avalQtyField.setValue(null);
	}

	boolean IsSOTrx = false;
	String MovementType = "";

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

	private void cmd_Selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				if (selected) {
					Vector productLine = (Vector) FabricselectionList.get(i);
					BigDecimal qty = (BigDecimal) productLine.get(1);
					String loc = String.valueOf(productLine.get(2));
					/*
					 * boolean ask = FDialog.ask(m_WindowNo, form,
					 * "Do You Want to Delete.<br> Locator Name: "+loc+"<br> Quantity "+qty);
					 * if(ask){ int prod_id=(Integer)productLine.get(0); m_selectionList.remove(i);
					 * FabricselectionList.remove(i); // // qty = new
					 * BigDecimal(qrnQtyValue.getValue()); // avlQtyNow= avlQtyNow.subtract(qty);
					 * loctorEnterPanel();
					 * 
					 * //avlQtyNow=avlQtyNow.add(qty); qtyField.setValue(null); } else{ Checkbox
					 * cb=(Checkbox)m_selectionList.get(i); cb.setSelected(false); }
					 */
					int location = i;
					try {
						FDialog.ask(m_WindowNo, form,
								"Do You Want to Delete.<br> Locator Name: " + loc + "<br> Quantity " + qty,
								new Callback<Boolean>() {

									@Override
									public void onCallback(Boolean result) {
										if (result) {
											int prod_id = (Integer) productLine.get(0);
											m_selectionList.remove(location);
											FabricselectionList.remove(location);
											//
											// qty = new BigDecimal(qrnQtyValue.getValue());
											// avlQtyNow= avlQtyNow.subtract(qty);
											loctorEnterPanel();

											// avlQtyNow=avlQtyNow.add(qty);
											qtyField.setValue(null);
										} else {
											Checkbox cb = (Checkbox) m_selectionList.get(location);
											cb.setSelected(false);
										}
									}
								});
					} catch (Exception e) {
						// TODO: handle exception
					}

				}
				return;
			}
		}

		if (source == isMove) {
			if (isSelectionSelected(isMove)) {
				locField.setEnabled(true);
				// isMove.setEnabled(false);
			} else {
				locField.setEnabled(false);
			}
		}
	}

	boolean isleftmulSelection = false;
	boolean isrightmulSelection = false;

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

	private int getBarcode_Num = 0;
	BigDecimal prodenterQty = Env.ZERO;
	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int m_C_BPartner_ID = 0;
	BigDecimal invoiceAmt = Env.ZERO;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		// if (value != null)
		{

			if (name.equals("Number")) {
				System.out.println(qtyField.getValue());
				if (value != null) {
					if (((BigDecimal) qtyField.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.info(m_WindowNo, form, "Quantity can not be zero or negative ");
						qtyField.setValue(null);
						return;
					}
					// ---
					MInOutLine mline = new MInOutLine(Env.getCtx(), m_M_InOutLine_ID, null);
					BigDecimal qty = new BigDecimal(qrnQtyValue.getValue());
					BigDecimal avQty = getavailableQty(mline.getM_Product_ID(), mline.getM_Locator_ID(),
							mline.getM_AttributeSetInstance_ID());
					// X_LT_Analysis analysis = new X_LT_Analysis(Env.getCtx(), m_lt_analysis_ID,
					// null);
					BigDecimal qtypass = new BigDecimal(qcpassQtyField.getValue());

					if (((BigDecimal) qtyField.getValue()).compareTo(qtypass) == 1) {
						FDialog.info(m_WindowNo, form, "Entered Quantity must be less than or equal to Pass Qty ");
						qtyField.setValue(null);
						return;
					}

					if (((BigDecimal) qtyField.getValue()).compareTo(avQty) == 1) {
						FDialog.info(m_WindowNo, form, "Entered Quantity must be less than or equal to Available Qty ");
						qtyField.setValue(null);
						return;
					}

					/*
					 * // BigDecimal iuiqty =
					 * getIUIQty(m_M_InOutLine_ID,m_Product_ID,m_attributesetinstance_ID); //
					 * BigDecimal aqty= qty.subtract(iuiqty); if (((BigDecimal)
					 * qtyField.getValue()).compareTo(aqty) != 0) { FDialog.info(m_WindowNo, form,
					 * "MRN Qty: "+qty+"\nIUI Qty: "+iuiqty + "\nEntered Quantity must be equal to "
					 * + "Qty: "+aqty); qtyField.setValue(null); return; }
					 */

					allProductPanel.setVisible(true);
					boolean isFound = false;
					for (int j = 0; j < FabricselectionList.size(); j++) {

						Vector productLine = (Vector) FabricselectionList.get(j);
						int m_M_product_ID = Integer.valueOf(productLine.get(3) + "").intValue();
						int m_m_attributesetinstance_ID = Integer.valueOf(productLine.get(4) + "").intValue();

						if ((m_M_product_ID == m_Product_ID)
								&& (m_attributesetinstance_ID == m_m_attributesetinstance_ID)) {
							isFound = true;
							break;
						}

					}
					if (isFound == false) {
						Vector<Object> line = new Vector<Object>();
						line.add(m_Locator_ID);
						line.add((BigDecimal) qtyField.getValue());
						line.add(locName);
						line.add(m_Product_ID);
						line.add(m_attributesetinstance_ID);
						line.add(m_status);
						line.add(m_INout_ID);
						line.add(m_M_InOutLine_ID);
						line.add(m_lt_analysis_ID);
						FabricselectionList.add(line);
					} else {
						FDialog.info(m_WindowNo, form, "Already this lot exists");
						qtyField.setValue(null);
						return;
					}
					// productPartDisplayPanel();
					loctorEnterPanel();
					BigDecimal aa = (BigDecimal) qtyField.getValue();
					///

					// avlQtyNow= avlQtyNow.add(qty);
					// avlQtyNow=avlQtyNow.subtract(aa);
					qtyField.setValue(null);
					// locField.setSelectedIndex(0);

				}
				confirmPanel.setEnabled("Ok", true);
			}
		}
	} //
	/*
	 * Display Grand total
	 * 
	 */

	private BigDecimal getIUIQty(int m_M_InOutLine_ID, int m_Product_ID, int m_attributesetinstance_ID) {

		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(il.qtyinternaluse) ,0) AS QtyIUI " + "FROM M_inventoryLine il"
				+ " join M_inventory inv on(il.M_inventory_ID= inv.M_inventory_ID) "
				+ " join lt_sampleregistration sr on (sr.M_inventory_ID= inv.M_inventory_ID)"
				+ " join lt_receiving r on(r.lt_sampleregistration_ID=sr.lt_sampleregistration_ID)  "
				+ " WHERE r.M_Product_ID =" + m_Product_ID + " AND r.M_InOutLine_ID= " + m_M_InOutLine_ID
				+ " AND r.M_attributesetinstance_ID = " + m_attributesetinstance_ID
				+ " and inv.docstatus in('CO','CL') " + "");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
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

	private GridWindow m_mWindow = null;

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

	private String isPeriodOpen() // throws Exception
	{
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) issueDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/*
	 * 
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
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

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printKKOrderPrint(String DocumentNo) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='kk Order print'";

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
		if (m_Name == null) {
			FDialog.info(m_WindowNo, form, "No Report Found with Name of ShipmentFormatNew. Print Manually.");
			return false;
		}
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
			para.setP_String(DocumentNo);
			para.setInfo(DocumentNo);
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
		// ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		/// pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

	// ---------------Ayesha
	private ArrayList getLines(int t_INout_ID) {

		ArrayList data = new ArrayList();

		String sql = " select m_product_id, m_attributesetinstance_id , qtyentered ,t_inoutline_id , c_orderline_id, description, c_uom_id,m_locator_id  "
				+ " from t_inoutline  " + " where t_inout_id = " + t_INout_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));// m_product_id
				line.add(rs.getInt(2));// m_attributesetinstance_id
				line.add(rs.getBigDecimal(3)); // qtyentered
				line.add(rs.getInt(4));// t_inoutline_id
				line.add(rs.getInt(5));// c_orderline_id
				line.add(rs.getString(6));// description
				line.add(rs.getInt(7));// c_uom_id
				line.add(rs.getInt(8));// m_locator_id
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return null;
		}

		return data;
	}

	/**
	 * Get Array of under shipment doc
	 * 
	 * @return t_inv
	 */
	private KeyNamePair[] getInvID(int C_Order_ID) {
		String sql = ""
				+ " select T_Inv_ID,blno from T_Inv join T_Lc on(T_Lc.T_Lc_ID=T_Inv.T_Lc_ID) where T_Inv.Processed='Y' "
				+ " AND T_Lc.issotrx='N' " + "  AND  T_Lc.C_Order_ID=" + C_Order_ID + " ORDER BY blno";
		;// 17 June 09

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getSampleMRNNo() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		/*
		 * String sql = " select distinct(t_inout_ID), documentno " +
		 * " from (	Select t.t_inout_ID ,t.documentno,sum(tl.qtyentered),(Coalesce(sum(tl.qtyentered),0)-Coalesce(sum(ml.qtyentered),0)) as remainqty  "
		 * + "	  from t_inoutline tl 	 " +
		 * "	  join t_inout t on (t.t_inout_ID=tl.t_inout_ID )	 " +
		 * "	  left join m_inoutline ml on(ml.t_inoutline_id= tl.t_inoutline_id) " +
		 * "	  left join m_inout m on(m.m_inout_ID =ml .m_inout_ID) " +
		 * "	  join LT_receiving r on(t.t_Inout_ID=r.t_Inout_ID and r.M_product_ID = tl.M_Product_ID"
		 * +
		 * "  and (tl.m_attributesetinstance_ID = r.m_attributesetinstance_ID or r.m_attributesetinstance_ID is null) )  "
		 * +
		 * "	  join lt_sampleregistration l on(l.lt_sampleregistration_ID=r.lt_sampleregistration_ID) "
		 * +
		 * "	  join LT_Analysis a on(r.lt_sampleregistration_ID=a.lt_sampleregistration_ID) "
		 * + "	  where  l.processed ='Y' " + " and a.status ='P' " +//a.status is not
		 * null " + " and tl.t_inoutline_id not in( " +
		 * "  	   	       	      select coalesce(ttl.t_inoutline_ID,0) from t_inoutline ttl  "
		 * +
		 * "  	   	       	      join C_OrderLine ol on(ol.C_OrderLine_ID = ttl.C_OrderLine_ID) "
		 * + "  	   	       	      where (ol.qtyordered-ol.qtydelivered)=0) "+
		 * "	  group by t.t_inout_ID ,t.documentno) as p where remainqty>0 " +
		 * " order by documentno ";
		 */
		String sql = "  select distinct(m.M_InOut_ID), m.documentno from  " + " LT_Analysis a "
				+ " join M_InOutLine ml on(ml.M_InOutLine_ID = a.M_InOutLine_ID) "
				+ " join M_InOut m on(m.M_InOut_ID = ml.M_InOut_ID) "
				+ " where ( MRReceiveQty<=0 or MRReceiveQty is null)"
				// + " (QtyPass-MRReceiveQty) > 0 "
				+ " and QtyPass > 0 " + " and a.status='P' " + " and m.docstatus='CO' " + " order by m.documentno ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getSampleMRNLineNo(int M_InOut_ID) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "  select distinct(tl.M_InOutLine_ID), tl.line||'-'||mp.name " + " from  LT_Analysis a "
				+ " join M_InOutLine tl on(tl.M_InOutLine_ID = a.M_InOutLine_ID) "
				+ " join M_InOut t on(t.M_InOut_ID = tl.M_InOut_ID) "
				+ " join M_Product mp on(mp.M_Product_ID = tl.M_Product_ID) "
				+ " where ( MRReceiveQty<=0 or MRReceiveQty is null) "
				// + "(QtyPass-MRReceiveQty) > 0"
				+ " and QtyPass > 0  and a.status='P' " + " and t.M_InOut_ID = " + M_InOut_ID;

		return DB.getKeyNamePairs(sql, true);
	}

	private int getDocType_ID(String Name) {

		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		sql.append("SELECT C_DocType_ID FROM C_DocType WHERE name = '" + Name + "' and isActive='Y' "
				+ " and AD_Client_ID =" + AD_Client_ID);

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

	private BigDecimal getavailableQty(int m_pro_ID, int loc_ID, int attr_ID) {

		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable " + "FROM M_StorageOnhand s  "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id= " + loc_ID
				+ " AND s.M_attributesetinstance_ID = " + attr_ID + "");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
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
}
