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
 * @work- This form is for creating MR of Purchase Order.		    	*	
 * 																		*
 * @author Shusmita Nahid											    *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       Dec 23 , 2014									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.sysnova.general.webui.apps.form.WAttachmentExt;
import org.sysnova.model.MAttachmentExt;
import org.sysnova.model.MInOutExt;
import org.sysnova.model.MInOutLineExt;
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.general.model.MInvoiceLineExt;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.model.MOrderLineExt;
import org.sysnova.model.MProductExt;
//import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.editor.WPAttributeEditor2;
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
//import org.apache.ecs.xhtml.label;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MClient;
import org.compiere.model.MConversionType;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
//import org.sysnova.model.X_T_InOut;
//import org.sysnova.model.X_T_InOutLine;

import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MTax;
import org.compiere.model.MUOM;
import org.compiere.model.MUOMConversion;
import org.compiere.model.MUser;
import org.compiere.model.MUserMail;
import org.compiere.model.MWarehouse;
import org.compiere.model.PO;
import org.compiere.model.X_M_InOutLine;
import org.compiere.process.ProcessInfo;
//simport org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.EMail;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Decimalbox;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WQCGoodsRcvMR extends CustomViewFormFactory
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

	private static CLogger log = CLogger.getCLogger(WQCGoodsRcvMR.class);
	private ArrayList m_selectionList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label orgLabel = new Label();
	private WEditor orgField;

	private Label orderNoLabel = new Label("PO No");// Purchase Order No
	private Listbox orderNoField = new Listbox(); // ===blocked by Shusmita on
	int order_ID = 0;
	// ===End

	private Label orderByLabel = new Label("Order By");
	private Label orderByField = new Label("");

	private Label orderDateLabel = new Label("PO Date");// Order Date
	private WDateEditor orderDateField = new WDateEditor();

	private Label supplierLabel = new Label("Supplier");// Name
	private Label supplierField = new Label();

	private Label deliveryDateLabel = new Label("Date Promised");
	private WDateEditor deliveryDateField = new WDateEditor();

	private Label mrDocNoLabel = new Label("Order Ref."); // Reference
	private Label mrDocNoField = new Label();

	private Label cardNoLabel = new Label("Card Number");
	private Label cardNoField = new Label();

	private Label confirmDateLabel = new Label("GRN Date");// GRN Date //GRN
	private WDateEditor confirmDateField = new WDateEditor();

	private Label proLabel = new Label(" Product");
	private Listbox proField = new Listbox();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox BtnGroupbox = new Groupbox();
	private Groupbox grpProductPanel = new Groupbox();

	Panel allProductPanel = new Panel();
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Button completeBtn = null;

	private int AD_Org_ID = 0;
	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("MatRecDR");

	private String info = "";
	private Listbox locatorField = new Listbox();

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "versionNo 1.0";
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;
	int t_inout_ID = 0;
	int record_ID = 0;
	String docNo = "";

	private ArrayList numberBox = new ArrayList();
	private ArrayList qcPassedQtyList = new ArrayList();
	private ArrayList widthList = new ArrayList();
	private ArrayList m_attributesetInsList = new ArrayList();
	private ArrayList<Integer> m_attributesetList = new ArrayList<Integer>();
	private ArrayList packSizeBox = new ArrayList();
	private ArrayList packQtyBox = new ArrayList();

	ArrayList orderLine_List = new ArrayList();

	MOrderLine[] poLine_List = null;
	MOrderLine[] poLine_List_1 = null;

	int C_DocType_ID = 0;// Material Receipt
	int Active_Material_M_AttributeSet_ID = 0;

	GridFieldVO vo_1 = new GridFieldVO(Env.getCtx(), m_WindowNo, 0, 0, 0, false);
	GridField gf_1 = new GridField(vo_1);
	private GridTab m_mTab_1 = null;
//	WPAttributeEditor2 productAttribute_1 = new WPAttributeEditor2(m_mTab_1, gf_1, 0, 0, 0);

	WNumberEditor qty_1 = new WNumberEditor("qty_1", false, false, true, DisplayType.Quantity, "");
	WNumberEditor qty_2 = new WNumberEditor("qty_2", false, false, true, DisplayType.Quantity, "");

	WNumberEditor qty_3 = new WNumberEditor("qty_3", false, false, true, DisplayType.Quantity, "");

	int num = 1;
	int C_OrderLine_ID = 0;
	private Label SupplierNoLabel = new Label("Supplier Ref. No");
	private Textbox SupplierNoField = new Textbox();

	/////////////////////////////////////////////////////////////
	Label VatChallanLabel = new Label("VAT Challan No");
	Label DeliveryChallanLabel = new Label("Delivery Challan No");

	Label VatChallanDateLabel = new Label("VAT Challan Date");
	Label DeliveryChallanDateLabel = new Label("Delivery Challan Date");

	private Textbox VatChallanNoBox = new Textbox();
	private Textbox DeliveryChallanNoBox = new Textbox();

	private WDateEditor VatChallandateField = new WDateEditor();
	private WDateEditor DeliveryChallandateField = new WDateEditor();

	Label POpriceLabel = new Label("Unit Price");
	Label VatValueLabel = new Label("VAT Amount");

	private Textbox POpriceBox = new Textbox();
	private ArrayList rateBoxList = new ArrayList();
	private ArrayList VatValueBoxList = new ArrayList();

	private Button relode = new Button();

	String emailMsg = "";
	///////////////////////////////////////////////////////////
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();
	private Label locatorLabel = new Label("Locator");

	private int quarantineWH_ID = 0;
	private int mainStoreWH_ID = 0;
	boolean isQC = false;
	int T_Inv_ID = 0;
	private Label invLabel = new Label("Under Shipment No");
	private Listbox invField = new Listbox();
	private int M_Locator_ID = 0;
	private int M_WareHouse_ID = 0;
	private boolean istemp = false;
	// end

	// =======
	private MAttachmentExt m_attachment = null;
	int tempRecord_ID = 0;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();

	private Label searchDocTypeLabel = new Label("GRN Document");
	private Listbox searchDocTypeField = new Listbox();
	//
 
	ArrayList additionalDataList = new ArrayList();

	public WQCGoodsRcvMR() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			if (StatusID == 0) {
				String sms = "Don't Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;
			} else {
				createSelectionPanel();
			}
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	String errorinfo = "";

	private int getQuarantineWH(int aD_Org_ID) {
		int wh_ID = 0;
		String sql = " Select M_Warehouse_ID " + "		from M_Warehouse "
				+ "		where name like 'Quarantine%' and isActive ='Y' " + "		and AD_Org_ID = " + aD_Org_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				wh_ID = rs.getInt(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return wh_ID;
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		// M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int AD_Column_ID = 2161; // COrder.C_Order_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Search,
				Env.getLanguage(Env.getCtx()), "C_Order_ID", 0, false,
				"C_Order.docStatus IN ('CO') and C_Order.isSotrx='N'");
		// (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		// orderNoField = new WSearchEditor("C_Order_ID", true, false, true, lookupBP);
		// orderNoField.addValueChangeListener(this);

		/*
		 * (Env.getCtx(),m_WindowNo,AD_Column_ID,DisplayType.Search,
		 * Env.getLanguage(Env.getCtx()),"C_Order_ID",0, false,
		 * "C_Order.docStatus IN ('CO') and C_Order.isSotrx='N'");
		 */
		// mrDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// confirmDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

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

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

		quarantineWH_ID = getWH(AD_Org_ID, "Quality Control");
	} // dynParameter

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {

		form.getChildren().clear();

		m_selectionList.clear();
		numberBox.clear();
		rateBoxList.clear();
		VatValueBoxList.clear();
		orderLine_List.clear();
		additionalDataList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto;height:22%;");// background:#ccffff;
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");

		grpProductPanel.setStyle("height:13%;width:100%; left:0%; overflow:auto; position:absolute; top:27.5%"); // background:#FAF0E6;
		//form.appendChild(grpProductPanel);

		grpSelectProd.setStyle("height:68%; width:100%;  position:absolute;  overflow:auto;top:22%");// background:#F5FFFA;
		form.appendChild(grpSelectProd);

		BtnGroupbox.setStyle("height:20%;width:150px;position:absolute; left:1%; top:88.5%; overflow:auto;border: none");

		completeBtn = new Button("Store Receive");
		completeBtn.setTooltiptext("Press for completing the MR.");
		completeBtn.setEnabled(false);
		completeBtn.setVisible(false);
		completeBtn.addEventListener(Events.ON_CLICK, this);
		completeBtn.setStyle("height: 35px; width:150px;font-size:14px;font-weight:bold;color:#380000");
		BtnGroupbox.appendChild(completeBtn);

		confirmPanel.setStyle("height:15%;width:20%;position:absolute; left:78%; top:92%; overflow:auto");
		form.appendChild(confirmPanel);

		grpSelectProd.getChildren().clear();
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) { // && M_Locator_ID > 0
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	private Grid productgrid = new Grid();
	Rows prows = productgrid.newRows();
	Row topRow = null;

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		orgLabel.setValue("Organization");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		orgField.setValue(AD_Org_ID);
		orgField.setReadWrite(false);
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");

		

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setName("selectionWarehouse");
		wareHouseField.setWidth("98%");
		int login_whID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			/*if (wareHouseKeyNamePair[i].getKey() == login_whID) {
				wareHouseField.setSelectedIndex(i);
				M_WareHouse_ID = login_whID;
			}*/
			wareHouseField.setSelectedIndex(i);
			M_WareHouse_ID = wareHouseKeyNamePair[i].getKey();
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");

		KeyNamePair[] locatorKeyNamePair = getLocators("" + M_WareHouse_ID);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			if(i==1) {
				locatorField.setSelectedIndex(i);
				M_Locator_ID=locatorKeyNamePair[i].getKey();
			}
			
		}
		locatorLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
		row1.appendCellChild(orderNoLabel, 1);
		orderNoField.setStyle("font-weight:bold;color: #FB2C36");// color:blue");
		orderNoField.addEventListener(Events.ON_CHANGE, this);
		orderNoField.addActionListener(this);
		orderNoField.setRows(1);
		orderNoField.setMold("select");
		KeyNamePair[] orderNoFieldKeyNamePair = getOrder();
		for (int i = 0; i < orderNoFieldKeyNamePair.length; i++) {
			orderNoField.appendItem(orderNoFieldKeyNamePair[i].getName(), orderNoFieldKeyNamePair[i]);
		}
		ZKUpdateUtil.setWidth(orderNoField, "100%");
		orderNoLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(orderNoField, 2);

		row1.appendCellChild(orderDateLabel, 1);
		row1.appendCellChild(orderDateField.getComponent(), 2);
		orderDateField.setReadWrite(false);
		orderDateLabel.setStyle("font-weight:bold");

		mrDocNoField.setStyle("font-weight: bold;");
		mrDocNoLabel.setStyle("font-weight:bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");

		row1.appendCellChild(deliveryDateLabel, 1);
		row1.appendCellChild(deliveryDateField.getComponent(), 2);
		deliveryDateField.setReadWrite(false);
		deliveryDateLabel.setStyle("font-weight:bold");

		row1.appendCellChild(supplierLabel, 1);
		row1.appendCellChild(supplierField, 2);
		supplierField.setStyle("font-weight:");
		supplierLabel.setStyle("font-weight:bold");

		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");

		KeyNamePair[] searchByFieldKeyNamePair = getDocType();

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++) {
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);

			if (searchByFieldKeyNamePair != null && C_DocType_ID == 0 && searchByFieldKeyNamePair.length == 2) {
				if (searchByFieldKeyNamePair[i].getKey() != -1) {
					C_DocType_ID = searchByFieldKeyNamePair[i].getKey();
					searchDocTypeField.setSelectedIndex(i);
				}
			}
		}
		searchDocTypeField.addActionListener(this);
		ZKUpdateUtil.setWidth(searchDocTypeField, "100%");
		searchDocTypeLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(searchDocTypeLabel, 1);
		row1.appendCellChild(searchDocTypeField, 2);

		row1.appendCellChild(confirmDateLabel, 1);
		row1.appendCellChild(confirmDateField.getComponent(), 2);
		confirmDateField.setReadWrite(true);
		confirmDateLabel.setStyle("font-weight:bold;color: #FB2C36");

		invField.setRows(1);
		invField.setMold("select");
		invField.setWidth("130px");
		invField.addEventListener(Events.ON_SELECT, this);
		invField.setVisible(false);
		invField.setStyle("font-weight:bold;font-size: 15px");
		invLabel.setStyle("font-weight:bold");

		row1.appendCellChild(SupplierNoLabel, 1);
		row1.appendCellChild(SupplierNoField, 2);
		SupplierNoLabel.setStyle("font-weight:bold");
		ZKUpdateUtil.setWidth(SupplierNoField, "100%");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		row1.appendCellChild(VatChallanLabel, 1);
		row1.appendCellChild(VatChallanNoBox, 3);
		VatChallanLabel.setStyle("font-weight:bold;");
		VatChallanNoBox.setWidth("150px");
		ZKUpdateUtil.setWidth(VatChallanNoBox, "100%");

		row1.appendCellChild(VatChallanDateLabel, 1);
		row1.appendCellChild(VatChallandateField.getComponent(), 3);
		VatChallanDateLabel.setStyle("font-weight:bold;");

		row1.appendCellChild(DeliveryChallanLabel, 1);
		row1.appendCellChild(DeliveryChallanNoBox, 3);
		DeliveryChallanLabel.setStyle("font-weight:bold;");
		DeliveryChallanNoBox.setWidth("150px");
		ZKUpdateUtil.setWidth(DeliveryChallanNoBox, "100%");

		row1.appendCellChild(DeliveryChallanDateLabel, 1);
		row1.appendCellChild(DeliveryChallandateField.getComponent(), 2);
		DeliveryChallanDateLabel.setStyle("font-weight:bold;");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px; background:#F0F8FF");
		Label Desc = new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold");
		row1.appendCellChild(Desc, 1);
		descriptiont.setMultiline(true);
		row1.appendCellChild(descriptiont, 11);
		descriptiont.setStyle("width:100%;height:100%;left:3%");

		relode.setLabel("Reload");
		relode.addActionListener(this);
		relode.setStyle("color: green;font-weight:bold");
		row1.appendCellChild(relode, 1);

		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: green");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.addEventListener(Events.ON_CLICK, this);
		ZKUpdateUtil.setWidth(bFile, "100%");
		row1.appendCellChild(bFile, 2);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private Textbox descriptiont = new Textbox();

	private int getOrderNumber(String poNumber, int order_ID) {
		String sql = null;
		int C_Order_ID = 0;
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = " Select po.C_Order_ID,(bp.value||' - '||bp.name) as supplier,usr.name as orderBy,cast(po.dateordered as Date),cast(po.datepromised as Date)"
				+ "		,po.poreference " + " from 	C_Order po "
				+ " join C_BPartner bp on (bp.C_BPartner_ID=po.C_BPartner_ID) "
				+ " join AD_User usr on (usr.AD_User_ID=po.createdBy) " + " where po.AD_Org_ID=" + AD_Org_ID
				+ " AND docstatus='CO' and po.issotrx='N' "
				// + " and documentno='" + poNumber + "' "
				+ " and C_order_ID = " + order_ID + " and po.AD_Client_ID=" + AD_Client_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Order_ID = rs.getInt(1);
				supplierField.setValue(rs.getString(2));
				orderByField.setValue(rs.getString(3));
				orderDateField.setValue(rs.getTimestamp(4));// rs.getDate(4));//.toString());
				deliveryDateField.setValue(rs.getTimestamp(5));/// getDate(5).toString());
				mrDocNoField.setValue(rs.getString(6));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_Order_ID;
	}

	private GridTab m_mTab = null;

	private int getMRInfo(MOrderLine poline, int ln, BigDecimal vatValue) {
		try {
			if (poline.getM_Product_ID() < 1) {
				return 0;
			}
		} catch (Exception e) {
			return 0;
		}

		topRow = prows.newRow();

		BigDecimal qtyentered = Env.ZERO;
		String sql = null;
		boolean isenable = true;
		t_inout_ID = 0;
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MProduct mp = new MProduct(Env.getCtx(), poline.getM_Product_ID(), null);

		boolean isMR = false;

		sql = " Select (Coalesce (sum(ml.qtyentered),0)) as reqty from C_Orderline cl"
				+ " join m_inoutline ml on (ml.C_Orderline_ID=cl.C_Orderline_ID)"
				+ " join m_inout m on (m.m_inout_ID=ml.m_inout_ID )"
				+ " join M_Product p on (p.M_Product_ID=cl.M_Product_ID)" + " where cl.AD_Client_ID=" + AD_Client_ID
				+ " and cl.C_Orderline_ID=" + poline.get_ID() + " and  m.docstatus IN ('DR','CO')" + " ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				qtyentered = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);

		topRow.appendCellChild(cb, 1);
		topRow.appendCellChild(new Label("" + ln * 10), 1);
		topRow.appendCellChild(new Label(mp.getValue()), 1);
		topRow.appendCellChild(new Label(mp.getName()), 3);

		topRow.appendCellChild(new Label("" + mp.getUOMSymbol()), 1);

		orderLine_List.add(poline.getC_OrderLine_ID());

		GridFieldVO vo = new GridFieldVO(Env.getCtx(), m_WindowNo, 0, 0, 0, false);
		GridField gf = new GridField(vo);

		WPAttributeEditor2 productAttribute_1 = new WPAttributeEditor2(m_mTab_1, gf_1, 0, 0, 0);
		productAttribute_1.setValue(null);
		productAttribute_1.setM_Product_ID(0);
		productAttribute_1.setM_Product_ID(poline.getM_Product_ID());
		Object m_attributesetInsValue1 = (Object) (productAttribute_1).getValue();
		int M_AttributeSetInstance_ID = 0;
		if (m_attributesetInsValue1 != null) {
			M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
			m_attributesetList.add(M_AttributeSetInstance_ID);
		} else {
			m_attributesetList.add(0);
		}

		m_attributesetInsList.add(productAttribute_1);
		//topRow.appendCellChild(productAttribute_1.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAttribute_1.getComponent(), "100%");

		// ==================
		Textbox ratebox = new Textbox();
		ratebox.addEventListener(Events.ON_CHANGE, this);
		ratebox.setWidth("80px");

		Textbox vatamount = new Textbox();
		vatamount.setValue(vatValue + "");
		vatamount.setReadonly(true);
		vatamount.setWidth("80px");
		VatValueBoxList.add(vatamount);// vatValue);
		// ================
		MOrderLineExt  oline= new MOrderLineExt(Env.getCtx(), poline.get_ID(), null);
		topRow.appendCellChild(new Label("" + oline.getVATRate()));
		
		topRow.appendCellChild(new Label("" + oline.getcalculatedVAT_Amt().abs()));
		
		topRow.appendCellChild(new Label("" + poline.getQtyOrdered().setScale(2, BigDecimal.ROUND_HALF_UP)), 1);
		MUOM uom = new MUOM(Env.getCtx(), poline.getC_UOM_ID(), null);

		topRow.appendCellChild(new Label("" + qtyentered), 1);

		WNumberEditor movQty = new WNumberEditor("mrQty", false, false, true, DisplayType.Quantity, "");
		topRow.appendCellChild(movQty.getComponent(), 1);
		movQty.addValueChangeListener(this);
		numberBox.add(movQty);
		ZKUpdateUtil.setWidth(movQty.getComponent(), "100%");

		Textbox packSizefield = new Textbox();
		//topRow.appendCellChild(packSizefield, 1);
		ZKUpdateUtil.setWidth(packSizefield, "100%");

		WNumberEditor packQtyField = new WNumberEditor("packQtyField", false, false, true, DisplayType.Number, "");
		//topRow.appendCellChild(packQtyField.getComponent(), 1);
		ZKUpdateUtil.setWidth(packQtyField.getComponent(), "100%");

		WNumberEditor challanQtyField = new WNumberEditor("challanQtyField", false, false, true, DisplayType.Number, "");
		//topRow.appendCellChild(challanQtyField.getComponent(), 1);
		ZKUpdateUtil.setWidth(challanQtyField.getComponent(), "100%");
		
		Vector aline = new Vector();
		aline.add(packSizefield);
		aline.add(packQtyField);
		aline.add(challanQtyField);
		additionalDataList.add(aline);

		if(poline.getQtyOrdered().subtract(poline.getQtyDelivered()).compareTo(Env.ZERO) <=  0 ) {
			cb.setEnabled(false);
			movQty.setReadWrite(false);
		}
		
		return 0;
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source instanceof Checkbox) {
			cmd_Selection(source);
		} else if (source == invField) {
			T_Inv_ID = 0;
			ListItem listPeriod = invField.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				T_Inv_ID = 0;
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				T_Inv_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
		} else if (source == bFile) {

			if (m_attachment == null) {

				int user_ID = Env.getAD_User_ID(Env.getCtx());
				int min = 100;
				int max = 1000;
				//System.out.println("Random value in int from " + min + " to " + max + ":");
				int random_int = (int) Math.floor(Math.random() * (max - min + 1) + min);
				//System.out.println(random_int);
				String uu = "" + user_ID;
				String uid = uu.substring(3, 6);
				tempRecord_ID = Integer.parseInt(random_int + "" + uid);

				m_attachment = new MAttachmentExt(Env.getCtx(), MInOutExt.Table_ID, tempRecord_ID, null);
				m_attachment.setTextMsg("Must Delete If not save");
				if (!m_attachment.save())
					m_attachment = null;
				//System.out.println("" + tempRecord_ID);
			}

			else {
				int db_Attachment_ID = getAD_Attachment_ID(m_attachment.getAD_Attachment_ID());
				if (db_Attachment_ID <= 0) {
					m_attachment = new MAttachmentExt(Env.getCtx(), MInOutExt.Table_ID, tempRecord_ID, null);
					m_attachment.setTextMsg("Must Delete If not save");
					if (!m_attachment.save())
						m_attachment = null;
					//System.out.println("" + tempRecord_ID);
				}

			}

			if (m_attachment.getAD_Attachment_ID() > 0) {
				WAttachmentExt atch = new WAttachmentExt(m_WindowNo, m_attachment.getAD_Attachment_ID(), MInOutExt.Table_ID,
						tempRecord_ID, null);
				atch.setWidth("60%");
				atch.setHeight("60%");
			}

		} else if (source == searchDocTypeField) {
			C_DocType_ID = 0;
			ListItem listitemproduct = searchDocTypeField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				C_DocType_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
		} else if (source == wareHouseField) {
			M_WareHouse_ID = 0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				M_WareHouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			M_Locator_ID = 0;
			KeyNamePair[] locatorKeyNamePair = getLocators("" + M_WareHouse_ID);
			locatorField.removeAllItems();
			for (int i = 0; i < locatorKeyNamePair.length; i++) {
				locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);

			}

			order_ID = 0;
			orderNoField.removeAllItems();
			KeyNamePair[] orderNoFieldKeyNamePair = getOrder();
			for (int i = 0; i < orderNoFieldKeyNamePair.length; i++) {
				orderNoField.appendItem(orderNoFieldKeyNamePair[i].getName(), orderNoFieldKeyNamePair[i]);
			}
		} else if (source == locatorField) {
			M_Locator_ID = 0;
			ListItem listitemWareHouse = locatorField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
		} else if (source == proField) {
			
		}
		// =============================
		else if (source == relode) {

			orderNoField.setValue("");
			clearALL();
			order_ID = 0;
			 
			num = 1;

		} else if (rateBoxList.contains(source)) {

			int loc = rateBoxList.indexOf(source);

			Textbox ratebox = (Textbox) rateBoxList.get(loc);
			Textbox valuebox = (Textbox) VatValueBoxList.get(loc);
			BigDecimal eneteredRate = new BigDecimal(ratebox.getValue());

			Integer OrderLine_ID = (Integer) orderLine_List.get(loc);
			MOrderLine orderLine = new MOrderLine(Env.getCtx(), OrderLine_ID, null);

			WNumberEditor movQty = (WNumberEditor) numberBox.get(loc);
			BigDecimal movementQty = (BigDecimal) movQty.getValue();

			BigDecimal totalprice = movementQty.multiply(orderLine.getPriceEntered());// .setScale(2,BigDecimal.ROUND_HALF_UP);
			BigDecimal mp = totalprice.multiply(eneteredRate);
			BigDecimal vatValue = mp.divide(Env.ONEHUNDRED).setScale(2, BigDecimal.ROUND_HALF_UP);
			valuebox.setValue(vatValue + "");

		} else if (source == qty_3) {
			
		}
		else if (source == orderNoField) {

			order_ID = 0;
			String docNo = "";
			ListItem listitemorder = orderNoField.getSelectedItem();
			Object orderFieldvalue = null;
			KeyNamePair orderFieldKeyNamePair = null;
			if (listitemorder != null) {
				orderFieldKeyNamePair = (KeyNamePair) listitemorder.getValue();
				orderFieldvalue = orderFieldKeyNamePair.getKey();
				docNo = orderFieldKeyNamePair.getName();
				order_ID = orderFieldKeyNamePair.getKey();
			}
			// =========================

			if (docNo.length() < 1) {
				 display();
				return;
			}

			supplierField.setValue("--");
			orderByField.setValue("--");
			orderDateField.setValue("--");
			deliveryDateField.setValue("--");
			mrDocNoField.setValue("");
			SupplierNoField.setValue(""); //
			completeBtn.setEnabled(false);
			completeBtn.setVisible(false);
			completeBtn.setTooltiptext("Press for completing the MR.");
			confirmPanel.setEnabled("Ok", true);

			if (order_ID <= 0) {
				
				return;
			}
			try { // int po_ID=Integer.parseInt(docNo); //
					// if(po_ID > 0) {
				MOrder ordr = new MOrder(Env.getCtx(), order_ID, null);
				int porder_id = getOrderNumber(ordr.getDocumentNo(), order_ID); // ==docNo
				if (porder_id > 1) {

					display_POLine(porder_id, t_inout_ID);

					// display();
					// avlproductsPanel(t_inout_ID);
					// packQtyBox.clear();
					// display_product(porder_id, t_inout_ID);

				} else {
					FDialog.error(m_WindowNo, form, "Error", "No Purchase Order found for this Organization.");
					orderNoField.setValue("");
					clearALL();
					return;
				}

				MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")) { /// invLabel.setVisible(true);
					invField.setVisible(true);
					invField.removeAllItems();
					KeyNamePair[] invKeyNamePair = getInvID(order_ID);
					for (int i = 0; i < invKeyNamePair.length; i++) {
						invField.appendItem(invKeyNamePair[i].getName(), invKeyNamePair[i]);
					}
				} else {
					invField.removeAllItems();
					T_Inv_ID = 0; // invLabel.setVisible(false);
					invField.setVisible(false);
				} // }
			} catch (Exception e1) {
				FDialog.error(m_WindowNo, form, "Error", "No Purchase Order found for this Organization.");
				orderNoField.setValue("");
				clearALL();
				return;
			}
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (orderLine_List != null) {
				if (orderLine_List.size() > 0)
					mInOut__isCheck();
				else {
					FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
				}
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			/*
			 * boolean ask = FDialog.ask(m_WindowNo, form, "Confirm to Cancel"); if (ask) {
			 * SessionManager.getAppDesktop().closeActiveWindow(); }
			 */
			try {
				FDialog.ask(m_WindowNo, form, "Confirm to Cancel", new Callback<Boolean>() {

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
			//System.out.println(
					//"AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");

			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	}

	private void clearALL() {
		// orderNoField.setValue("");
		orderByField.setValue("");
		orderDateField.setValue("");
		deliveryDateField.setValue("");
		supplierField.setValue("");
		cardNoField.setValue("");
		mrDocNoField.setValue("");
		confirmDateField.setValue("");
		SupplierNoField.setValue("");
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

		allProductPanel.getChildren().clear();
		numberBox.clear();
		m_selectionList.clear();

		rateBoxList.clear();
		VatValueBoxList.clear();
		invField.removeAllItems();
		T_Inv_ID = 0;
		orderNoField.setValue(null);
		order_ID = 0;
		wareHouseField.setValue(null);
		locatorField.setValue(null);
		M_Locator_ID = 0;
		M_WareHouse_ID = 0;
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.removeAllItems();
		int login_whID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() == login_whID) {
				wareHouseField.setSelectedIndex(i);
				M_WareHouse_ID = login_whID;
			}
		}
		KeyNamePair[] locatorKeyNamePair = getLocators("" + M_WareHouse_ID);
		locatorField.removeAllItems();
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		istemp = false;

		orderLine_List.clear();

		VatChallandateField.setValue(null);
		DeliveryChallandateField.setValue(null);
		VatChallanNoBox.setValue("");
		DeliveryChallanNoBox.setValue("");
		descriptiont.setValue("");

		m_attachment = null;
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));

		/// searchDocTypeField.setValue(null);
		// C_DocType_ID = 0;

		additionalDataList.clear();
	}

	// ===========================

	private Label selectLabel = new Label();
	private Label SN = new Label();
	private Label event = new Label();
	private Label cardno = new Label();
	private Label rawMaterialLabel = new Label();
	private Label categoryLabel = new Label();
	private Label subCategoryLabel1 = new Label();
	private Label subCategoryLabel2 = new Label();
	private Label materialCodeLabel = new Label();
	private Label colorLabel = new Label();
	private Label widthLabel = new Label();
	private Label uomLabel = new Label();
	private Label storLabel = new Label();
	private Label packLabel = new Label();
	private Label packqtyLabel = new Label();
	// private Label storLabel = new Label();
	private Label ODRQTY = new Label();
	private Label costLabel = new Label();
	private Label totalCostLabel = new Label();
	private Label rcvWidthLabel = new Label();
	private Label rcvQtyLabel = new Label();
	private Label qcPassedQtyLabel = new Label();
	private Label attributeLabel = new Label();

	private Label attributeLabel_1 = new Label();
	private Label storLabel_1 = new Label();
	private Label packqtyLabel_1 = new Label();
	private Label totalCostLabel_1 = new Label();

	private void avlproductsPanel(int t_inout_ID) {

		selectLabel.setValue("Select");
		widthLabel.setValue("Line No");
		materialCodeLabel.setValue("Code");
		SN.setValue("Name");
		uomLabel.setValue("UOM");
		storLabel.setValue("PO Qty");
		packLabel.setValue("Pack Size");
		packqtyLabel.setValue("Qty");
		ODRQTY.setValue("Order Qty");
		rcvQtyLabel.setValue("Received Qty");
		costLabel.setValue("Rate Per Unit");
		totalCostLabel.setValue("Receive Qty");
		attributeLabel.setValue("Attribute");

		topRow = prows.newRow();
		topRow.setStyle("border-width:0.1px;");// background-color :#ADD8E6");

		topRow.appendCellChild(selectLabel, 1);
		selectLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(widthLabel, 1);
		widthLabel.setStyle("font-weight:bold");// ;color:blue");

		topRow.appendCellChild(materialCodeLabel, 1);
		materialCodeLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(SN, 3);
		SN.setStyle("font-weight:bold;");// color:blue");

		// topRow.appendCellChild(uomLabel,1);
		uomLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(uomLabel, 1);
		uomLabel.setStyle("font-weight:bold;");// color:blue");

		//topRow.appendCellChild(attributeLabel, 2);
		attributeLabel.setStyle("font-weight:bold;");// color:blue");

		// =================
		Label pricelable = new Label("Unit Price");
		// topRow.appendCellChild(pricelable, 1);
		pricelable.setStyle("font-weight:bold;");// color:blue");

		Label vatratelable = new Label("VAT Rate(%)");
		topRow.appendCellChild(vatratelable, 1);
		vatratelable.setStyle("font-weight:bold;");// color:blue");

		Label totlable = new Label("Total");
		// topRow.appendCellChild(totlable, 1);
		totlable.setStyle("font-weight:bold;");// color:blue");

		Label vatamtlable = new Label("VDS Amount");
		topRow.appendCellChild(vatamtlable, 1);
		vatamtlable.setStyle("font-weight:bold;");// color:blue");

		Label gtlable = new Label("Grand Total");
		// topRow.appendCellChild(gtlable, 1);
		gtlable.setStyle("font-weight:bold;");// color:blue");
		// ========================

		topRow.appendCellChild(storLabel, 1);
		storLabel.setStyle("font-weight:bold;");// color:blue");

		/*
		 * topRow.appendChild(packLabel);
		 * packLabel.setStyle("font-weight:bold;color:blue");
		 * 
		 * topRow.appendChild(packqtyLabel);
		 * packqtyLabel.setStyle("font-weight:bold;color:blue");
		 */

		// topRow.appendChild(costLabel);
		costLabel.setStyle("font-weight:bold;");// color:blue");

		// topRow.appendChild(ODRQTY);
		// ODRQTY.setStyle("font-weight: bold;color:#666699");

		topRow.appendCellChild(rcvQtyLabel, 1);
		rcvQtyLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(totalCostLabel, 1);
		totalCostLabel.setStyle("font-weight:bold;");// color:blue");

		Label t = new Label("Pack Size");
		t.setStyle("font-weight:bold;");// color:blue");
		//topRow.appendCellChild(t, 1);

		t = new Label("No of Pack");
		t.setStyle("font-weight:bold;");// color:blue");
		//topRow.appendCellChild(t, 1);

		t = new Label("Challan Qty");
		t.setStyle("font-weight:bold;");// color:blue");
		//topRow.appendCellChild(t, 1);

	}

	private void display() {
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

		// Caption title1 = new Caption("Raw Material Selection");
		Caption title1 = new Caption("Material Details");
		title1.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title1);

		allProductPanel.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		grpSelectProd.appendChild(allProductPanel);
		numberBox.clear();
		qcPassedQtyList.clear();
		widthList.clear();
		m_selectionList.clear();
		m_attributesetInsList.clear();
		m_attributesetList.clear();
		packSizeBox.clear();

		rateBoxList.clear();
		VatValueBoxList.clear();
		orderLine_List.clear();
		additionalDataList.clear();

		qty_1.setValue(Env.ZERO);
		qty_2.setValue(Env.ZERO);
		POpriceBox.setValue(null);
		// VatRateBox.setValue(null);

	}

	MOrder porder = null;

	private void display_POLine(int porder_id, int t_inout_ID) {

		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

 		Caption title1 = new Caption("Material Details");
		title1.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title1);

		allProductPanel.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		grpSelectProd.appendChild(allProductPanel);
		numberBox.clear();
		qcPassedQtyList.clear();
		widthList.clear();
		m_selectionList.clear();
		m_attributesetInsList.clear();
		m_attributesetList.clear();
		packSizeBox.clear();
		packQtyBox.clear();

		rateBoxList.clear();
		VatValueBoxList.clear();
		orderLine_List.clear();
		additionalDataList.clear();

		avlproductsPanel(t_inout_ID);

		porder = new MOrder(Env.getCtx(), porder_id, null);
		poLine_List = porder.getLines();

		for (int i = 0; i < poLine_List.length; i++) {
			MOrderLine orderLine = poLine_List[i];
			//		
			getMRInfo(orderLine, (i + 1), Env.ZERO);
			//
 		}
	}

	private void clearAndNew() {
		
	}

	MOrder porder_1 = null;

	private void display_product(int porder_id, int t_inout_ID) {

		KeyNamePair[] toTrxOrgFieldKeyNamePair = getProduct(porder_id);
		proField.removeAllItems();
		for (int i = 0; i < toTrxOrgFieldKeyNamePair.length; i++) {
			proField.appendItem(toTrxOrgFieldKeyNamePair[i].getName(), toTrxOrgFieldKeyNamePair[i]);
		}
	}

	private void display_Line(MOrderLine orderLine, int ln, BigDecimal qtyEntered, BigDecimal vatValue) {
		// for (int i = 0; i < poLine_List.length; i++)
		// {
		// MOrderLine orderLine=poLine_List[i];
		getMRInfo(orderLine, (ln), vatValue); /* blocked by priyanka */

		// }
	}

	// ========================

	int p_t_inout_ID = 0;

	Grid parameterLayout2;
	Grid parameterLayout3;

	String T_InOutDocumentNo = "";
	// int t_inout_ID=0;
	Boolean iscommit = true;

	// ========================= Complete Part ==============================
	private void mInOut__isCheck() {

		try {

			if (order_ID <= 0) {
 				FDialog.error(m_WindowNo, form, "Error", " Please Enter Purchase Order Number.");
				isEntered = false;
				return;
			}

			if (C_DocType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "GRN Document not found ");
				isEntered = false;
				return;
			}

			// ===============added by Ayesha, lc changes of priyanka apu @21/09/2020
			MOrder ordr = new MOrder(Env.getCtx(), order_ID, null);
			MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
			if (dt.getName().equals("L/C Purchase Order")) {
				 
			}
			// ==== end Ayesha

			if (M_WareHouse_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Warehouse");
				isEntered = false;
				return;
			}
			MWarehouse wh = new MWarehouse(Env.getCtx(), M_WareHouse_ID, null);

			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Locator not found for warehouse : " + wh.getName());
				isEntered = false;
				return;
			}

			Timestamp DateTrx = (Timestamp) confirmDateField.getValue();

			if (DateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", " GRN Date not found"); // GRN
				isEntered = false;
				return;
			}
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}
			boolean section = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					section = true;
				}
			}
			if (!section) {
				FDialog.error(m_WindowNo, form, "Error", "Select One Raw Material Row.");
				return;
			}
			String productName = "";
			MProductExt product1 = null;
			String givenMovementList_msg = givenMovementList_msg = "<br><br><br><b><font size=3>Confirm Material Receive to Complete</font></b>";

			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='2'>" + "<tr>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Material Code</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Order Quantity</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Received Quantity</font></td>" + "</tr>";

			if (orderLine_List.size() <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Receipt Line Found..");
				isEntered = false;
				return;
			}
			isQC = false;

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (!isSelectionSelected(m_selectionList.get(i))) {
					continue;
				}
				Integer OrderLine_ID = (Integer) orderLine_List.get(i);
				MOrderLine orderLine = new MOrderLine(Env.getCtx(), OrderLine_ID, null);

				int M_Product_ID1 = orderLine.getM_Product_ID();
				product1 = new MProductExt(Env.getCtx(), M_Product_ID1, null);
				productName = product1.getName();

				if (product1.getM_AttributeSet_ID() > 0) {
					
					Object  m_attributesetInsValue1 = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
					int M_AttributeSetInstance_ID =0;
					if(m_attributesetInsValue1 !=null) {	
						M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue1+"").intValue();
					}
					
					if (M_AttributeSetInstance_ID <= 0) {
						FDialog.error(m_WindowNo, form, "No AttributeSetInstance parameter Assigned for "
								+ product1.getValue() + "-" + product1.getName());
						isEntered = false;
						return;
					}
				}

				// ======================for item & qc parameter				 
				if (isQC == false) {
					if (product1.getLT_Labtest_ID() > 0) {
						isQC = true;
					}
				}

				if (isQC) {
					if (product1.getLT_Labtest_ID() <= 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"Lab test not found for product " + product1.getValue() + "_" + product1.getName());
						isEntered = false;
						return;
					}
				}

				MOrder odr = new MOrder(Env.getCtx(), orderLine.getC_Order_ID(), null);
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				BigDecimal movementQty = (BigDecimal) movQty.getValue();

				if (movementQty == null) {
					FDialog.error(m_WindowNo, form, "Error", "Please give the received quantity. ["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
					isEntered = false;
					return;
				} else {
					if (movementQty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Received qty can not be less than/equal Zero .["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
						isEntered = false;
						return;
					}
				}
				// =======================
				BigDecimal rcvQty = Env.ZERO;

				String sql = "";

				if (istemp) {
					sql = " Select (Coalesce (sum(ml.qtyentered-ml.returnqty),0)) as reqty from C_Orderline cl"
							+ " join t_inoutline ml on (ml.C_Orderline_ID=cl.C_Orderline_ID)"
							+ " join t_inout m on (m.t_inout_ID=ml.t_inout_ID )"
							+ " join M_Product p on (p.M_Product_ID=cl.M_Product_ID)" + " where cl.AD_Client_ID="
							+ AD_Client_ID + " and cl.C_Orderline_ID=" + orderLine.get_ID()
							+ " and  m.docstatus IN ('DR','CO')" + " ";

					try {
						PreparedStatement pstmt = DB.prepareStatement(sql, null);
						ResultSet rs = pstmt.executeQuery();
						if (rs.next()) {
							rcvQty = rs.getBigDecimal(1);

						}
						rs.close();
						pstmt.close();
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql.toString(), e1);
					}

					sql = " Select (Coalesce (sum(ml.qtyentered),0)) as reqty from C_Orderline cl"
							+ " join m_inoutline ml on (ml.C_Orderline_ID=cl.C_Orderline_ID)"
							+ " join m_inout m on (m.m_inout_ID=ml.m_inout_ID )"
							+ " join M_Product p on (p.M_Product_ID=cl.M_Product_ID)" + " where cl.AD_Client_ID="
							+ AD_Client_ID + " and cl.C_Orderline_ID=" + orderLine.get_ID()
							+ " and  m.docstatus IN ('DR','CO')"
							+ " and (ml.t_inoutline_ID <= 0 or ml.t_inoutline_ID is null) " + " ";

					try {
						PreparedStatement pstmt = DB.prepareStatement(sql, null);
						ResultSet rs = pstmt.executeQuery();
						if (rs.next()) {
							rcvQty = rcvQty.add(rs.getBigDecimal(1));

						}
						rs.close();
						pstmt.close();
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql.toString(), e1);
					}

				} else {

					sql = " Select (Coalesce (sum(ml.qtyentered),0)) as reqty from C_Orderline cl"
							+ " join m_inoutline ml on (ml.C_Orderline_ID=cl.C_Orderline_ID)"
							+ " join m_inout m on (m.m_inout_ID=ml.m_inout_ID )"
							+ " join M_Product p on (p.M_Product_ID=cl.M_Product_ID)" + " where cl.AD_Client_ID="
							+ AD_Client_ID + " and cl.C_Orderline_ID=" + orderLine.get_ID()
							+ " and  m.docstatus IN ('DR','CO')" + " ";

					try {
						PreparedStatement pstmt = DB.prepareStatement(sql, null);
						;
						ResultSet rs = pstmt.executeQuery();
						if (rs.next()) {
							if (rs.getBigDecimal(1) != null)
								// rcvQty = rcvQty.add(rs.getBigDecimal(1));
								rcvQty = rs.getBigDecimal(1);
						}
						rs.close();
						pstmt.close();
					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					}
				}

				// ====================
				// by ayesha @20jul2025@ allow user specific%
				BigDecimal qtyOrdered = orderLine.getQtyOrdered();
				sql = "select rate/100 from T_ToleranceRateMR where ad_org_ID = " + AD_Org_ID + " and validfrom <= '"
						+ DateTrx + "' " + " order by validfrom desc fetch first row only ";
				BigDecimal rate = DB.getSQLValueBD(get_TrxName(), sql, new Object[] {});
				if (rate == null)
					rate = Env.ZERO;
				BigDecimal allowExcessqty = rate.setScale(1, BigDecimal.ROUND_HALF_EVEN);
				qtyOrdered = qtyOrdered.add(qtyOrdered.multiply(allowExcessqty));
				//
				BigDecimal remainQty = qtyOrdered.subtract(rcvQty);

				if (movementQty.compareTo(remainQty) > 0) {
					FDialog.error(m_WindowNo, form, "Error", "Received qty can not be greater than remain qty Zero .["
							+ product1.getName() + "-" + product1.getValue() + "" + "] " + " Remain Qty :  "
							+ remainQty.setScale(2, BigDecimal.ROUND_HALF_UP) + "" + ",\n But Entered Receive qty :  "
							+ movementQty.setScale(2, BigDecimal.ROUND_HALF_UP));
					isEntered = false;
					return;
				}

				// ===================
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=3>"
						+ product1.getValue() + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=3>"
						+ orderLine.getQtyOrdered() + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=3>"
						+ movementQty + "</font></td>" + "</tr>";

			}
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";
 
			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							complete_mInOut_save();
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

	// int m_Warehouse_ID = 0;// --Ayesha for login warehouse

	private void complete_mInOut_save() {
		boolean issentmail = false;
		 
		if (order_ID <= 0) {
 			FDialog.error(m_WindowNo, form, "Error", " Please Enter Purchase Order Number.");
			isEntered = false;
			return;
		}
		MOrder ordr = new MOrder(Env.getCtx(), order_ID, null);
		MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
		if (dt.getName().equals("L/C Purchase Order")) {
			if (T_Inv_ID <= 0) {				 
			}
		}

		Timestamp DateTrx = (Timestamp) confirmDateField.getValue();

		if (DateTrx == null) {
			FDialog.error(m_WindowNo, form, "Error", " GRN Date not found");// GRN
			isEntered = false;
			return;
		}
		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered = false;
			return;
		}
		boolean section = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				section = true;
			}
		}
		if (!section) {
			FDialog.error(m_WindowNo, form, "Error", "Select One Raw Material Row.");
			return;
		}
		MInOutExt mInOut = null;
 		boolean isMRCreated = false;
		iscommit = true;
		info = "";
		t_inout_ID = 0;
		int M_inout_ID = 0;

		M_WareHouse_ID = 0;
		ListItem listitemWareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		Object wareHouseFieldvalue = null;

		if (listitemWareHouse != null) {
			wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
			wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
			M_WareHouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
		}

		try {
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

				// -----by ayesha
				Timestamp vatdate = (Timestamp) VatChallandateField.getValue();
				Timestamp deliverydate = (Timestamp) DeliveryChallandateField.getValue();

				String vatchallanno = (String) VatChallanNoBox.getValue();
				String deliverychallanno = (String) DeliveryChallanNoBox.getValue();

				int Lineno = 10;
				emailMsg = "";

				boolean isInv = false;
				isMRCreated = false;
				int p_M_PriceList_ID = 0;
				int p_Inv_Bpartner_ID = 0;
				mInOut = new MInOutExt(Env.getCtx(), 0, get_TrxName());
				for (int i = 0; i < m_selectionList.size() && iscommit; i++) {
					if (!isSelectionSelected(m_selectionList.get(i))) {
						continue;
					}

					Integer OrderLine_ID = (Integer) orderLine_List.get(i);
					MOrderLine orderLine = new MOrderLine(Env.getCtx(), OrderLine_ID, get_TrxName());
					int M_Product_ID1 = orderLine.getM_Product_ID();
					MProduct mp = new MProduct(Env.getCtx(), orderLine.getM_Product_ID(), get_TrxName());

					Object  m_attributesetInsValue1 = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
					int M_AttributeSetInstance_ID =0;
					if(m_attributesetInsValue1 !=null) {	
						M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue1+"").intValue();
					}
					 
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal movementQty = (BigDecimal) movQty.getValue();
					int porder_id = orderLine.getC_Order_ID();
					porder = new MOrder(Env.getCtx(), porder_id, null);
					MBPartner mBPartner = new MBPartner(ctx, (Integer) porder.getC_BPartner_ID(), get_TrxName());
					p_M_PriceList_ID = porder.getM_PriceList_ID();
					try {
						p_Inv_Bpartner_ID = porder.getBill_BPartner_ID(); // added on 05 Dec 13 to get invoice
																			// partner
						if (p_Inv_Bpartner_ID == 0) {
							p_Inv_Bpartner_ID = porder.getC_BPartner_ID();
						}
					} catch (Exception e) {
						// TODO: handle exception
						p_Inv_Bpartner_ID = porder.getC_BPartner_ID();
					}

					BigDecimal pack_size = Env.ZERO;
					BigDecimal pack_qty = Env.ZERO;

					String packDesc = pack_size + "-" + pack_qty;

					String description = (String) descriptiont.getValue();
					if (!isMRCreated) {
						mInOut.setIsSOTrx(IsSOTrx);
						mInOut.setShipDate(DateTrx);
						mInOut.setDescription(description);
						mInOut.setBPartner(mBPartner);
						mInOut.setDocAction(mInOut.DOCACTION_Complete);
						mInOut.setIsApproved(true);
						mInOut.setDeliveryRule(porder.DELIVERYRULE_Availability);
						mInOut.setC_Order_ID(porder.get_ID());
						mInOut.setSendEMail(false);
						mInOut.setAD_Org_ID(AD_Org_ID);
						mInOut.setM_Warehouse_ID(M_WareHouse_ID);
						mInOut.setDateAcct(DateTrx);
						mInOut.setMovementDate(DateTrx);
						mInOut.setMovementType("V+");
						mInOut.setC_DocType_ID(C_DocType_ID);
						mInOut.setDeliveryRule("A");
						mInOut.setDeliveryViaRule("P");
						mInOut.setSalesRep_ID(porder.getSalesRep_ID());
						mInOut.setC_Activity_ID(porder.getC_Activity_ID());
						mInOut.setFreightCostRule("I");
						mInOut.setIsInDispute(false);
						mInOut.setIsInTransit(false);
						mInOut.setIsPrinted(false);
						mInOut.setPriorityRule("5");
						mInOut.setProcessed(false);
						mInOut.setPOReference(SupplierNoField.getValue());

						mInOut.setUser1_ID(porder.getUser1_ID());
						mInOut.setUser2_ID(porder.getUser2_ID());

						mInOut.setVatChallanDate(vatdate);
						mInOut.setVatChallanNo(vatchallanno);
						mInOut.setDeliveryChallanDate(deliverydate);
						mInOut.setDeliveryChallanNo(deliverychallanno);

						if (dt.getName().equals("L/C Purchase Order")) {
							if (T_Inv_ID > 0) {
								// mInOut.setT_Inv_ID(T_Inv_ID);
							}
						}

						boolean isSaveSO = mInOut.save();
						M_inout_ID = mInOut.get_ID();
						if (!isSaveSO) {
							iscommit = false;
							info = info + "<br>" + "\n<font color=red size=3>Error : GRN :" + mInOut.getDocumentNo() // GRN
									+ "(Not Saved).\n" + "";

						} else {
							isMRCreated = true;
						}
					}
					if (iscommit == true && isMRCreated) {
						MInOutLineExt mInOutLine = null;
						boolean isSave_InOutLineLine = false;
						mInOutLine = new MInOutLineExt(Env.getCtx(), 0, get_TrxName());
						mInOutLine.setM_InOut_ID(M_inout_ID);
						// mInOutLine.setT_InOutLine_ID(t_inout_ID);
						mInOutLine.setDescription(orderLine.getDescription() + "|" + packDesc);
						mInOutLine.setC_OrderLine_ID(orderLine.get_ID());
						mInOutLine.setAD_Org_ID(AD_Org_ID);
						mInOutLine.setM_Product_ID(orderLine.getM_Product_ID());
						mInOutLine.setC_UOM_ID(orderLine.getC_UOM_ID());
						mInOutLine.setLine(Lineno);// 10);
						if (M_AttributeSetInstance_ID > 0) {
							mInOutLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						} else {
							mInOutLine.setM_AttributeSetInstance_ID(orderLine.getM_AttributeSetInstance_ID());
						}
						mInOutLine.setQtyEntered(movementQty);
						mInOutLine.setC_UOM_ID(orderLine.getC_UOM_ID());

						mInOutLine.setMovementQty(movementQty);

						mInOutLine.setIsInvoiced(false);
						mInOutLine.setIsDescription(false);
						mInOutLine.setM_Locator_ID(M_Locator_ID);
						mInOutLine.setProcessed(false);

						mInOutLine.setC_Activity_ID(orderLine.getC_Activity_ID());
						mInOutLine.setUser1_ID(orderLine.getUser1_ID());
						mInOutLine.setUser2_ID(orderLine.getUser2_ID());

						Vector adata = (Vector) additionalDataList.get(i);
						Textbox packsizef = (Textbox) adata.get(0);
 
						String packsize = "" ;
						if(packsizef.getValue() != null)
							packsize = "" + adata.get(0);
						
						WNumberEditor packNof = (WNumberEditor) adata.get(1);
						BigDecimal packNo = Env.ZERO;
						if(packNof.getValue() != null)
							packNo =   (BigDecimal) packNof.getValue();
						//
						WNumberEditor challanQtyf = (WNumberEditor) adata.get(2);
						BigDecimal challanQty = Env.ZERO;
						if(challanQtyf.getValue() != null)
							challanQty =   (BigDecimal) challanQtyf.getValue();
						
						mInOutLine.setSKU(packsize);
						mInOutLine.setno_of_pack(packNo);
						mInOutLine.setChallanQty(challanQty);

						// end

						isSave_InOutLineLine = mInOutLine.save();
						if (!isSave_InOutLineLine) {
							iscommit = false;
							//// //System.out.println("SO Line not saved yyy");
							info = info + "<br>" + "\n<font color=red size=3>Error : GRN :" + mInOut.getDocumentNo() // GRN
									+ "(Line Not Saved) Not Completed.\n" + "";
						} //
						else {
							Lineno = Lineno + 10;

						}

						// ---for invoice
						MOrderLine ol = (MOrderLine) mInOutLine.getC_OrderLine();
						isInv = true;
						
//						MClient client = MClient.get(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
//						MAcctSchema as = client.getAcctSchema();
//						MProduct prod = new MProduct(Env.getCtx(), orderLine.getM_Product_ID(), null);
//						MCost  cost = MCost.get(prod, 0, as, orderLine.getAD_Org_ID(), 1000001, get_TrxName());
						////////////////////////////////////////

					}
				}
				if (isMRCreated && iscommit) {
					
					////////////////////////////////////////
					mInOut.setDocAction(mInOut.DOCACTION_Complete);
					boolean isProcessed = false;
					isProcessed = mInOut.processIt(mInOut.DOCACTION_Complete);
					if (isProcessed == false) {
						iscommit = false;
						info = info + "<br>" + "\n<font color=red size=3>Error : GRN No :" + mInOut.getDocumentNo() // GRN
								+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
								+ Msg.translate(ctx, mInOut.getProcessMsg()) + "\n Please Contact System Admin\n";

					} else {
						if (!mInOut.save()) {
							iscommit = false;
							info = info + "<br>" + "\n<font color=red size=3>Error : GRN No :" // GRN
									+ mInOut.getDocumentNo() + " Not Saved & Not Completed.\n" + ""
									+ "The reason May be:" + Msg.translate(ctx, mInOut.getProcessMsg())
									+ "\n Please Contact System Admin\n";
						} else {
							info = info + "GRN Doc: " + mInOut.getDocumentNo() + "\n";
						}
					}

					// ===============Create invoice
					boolean isComplete = true;
					if (isInv && !dt.getName().equals("L/C Purchase Order") && iscommit) {
						MInOut ship = new MInOut(Env.getCtx(), mInOut.getM_InOut_ID(), get_TrxName());

						MInvoiceExt invoice = new MInvoiceExt(ship, null);
						invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
						invoice.setDocAction(invoice.DOCACTION_Complete);
						if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
							invoice.setM_PriceList_ID(p_M_PriceList_ID);
						if (p_Inv_Bpartner_ID != 0)
							invoice.setC_BPartner_ID(p_Inv_Bpartner_ID); // added on 05 Dec 13 by Shusmita
						invoice.setDateInvoiced(ship.getDateAcct());
						invoice.setDateAcct(ship.getDateAcct());
						invoice.setC_ConversionType_ID(MConversionType.getDefault(mInOut.getAD_Client_ID()));
						
						//
						if (!invoice.save()) {
							iscommit = false;
							info = info + "Error: " + invoice.getProcessMsg() + "\n";
						}
						else {
							MInvoiceExt invoiceex = new MInvoiceExt(Env.getCtx(),invoice.get_ID(), get_TrxName());
							MOrderExt orde = new MOrderExt(Env.getCtx(), order_ID, get_TrxName());
							invoiceex.setSupplier_Status(orde.getSupplier_Status());
							if (!invoiceex.save()) {
								iscommit = false;
								info = info + "Error: " + invoice.getProcessMsg() + "\n";
							}
						}
						MInOutLine[] shipLines = ship.getLines(false);
						
						BigDecimal totalPOamt = Env.ZERO;
						BigDecimal invPrice = Env.ZERO;
						
						for (int i = 0; i < shipLines.length && iscommit; i++) {
							MInOutLine sLine1 = shipLines[i];

							MInOutLineExt sLine = new MInOutLineExt(Env.getCtx(), sLine1.get_ID(), get_TrxName());

							MOrderLineExt ol = new MOrderLineExt (Env.getCtx(), sLine.getC_OrderLine_ID(), get_TrxName());
							int M_Product_ID = sLine.getM_Product_ID();
							// ======
							MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);

							//
							totalPOamt = Env.ZERO;
							invPrice = Env.ZERO;
							 //
							MInvoiceLineExt line = new MInvoiceLineExt(invoice);
							line.setShipLine(sLine);
							if (sLine.sameOrderLineUOM())
								line.setQtyEntered(sLine.getQtyEntered());
							else
								line.setQtyEntered(sLine.getMovementQty());
							line.setQtyInvoiced(sLine.getMovementQty());

							//line.setVATRate(sLine.getVATRate());
							line.setVATAmount(sLine.getVATAmount());

							line.setC_Activity_ID(ol.getC_Activity_ID());
							line.setUser1_ID(ol.getUser1_ID());
							line.setUser2_ID(ol.getUser2_ID());
							
							// added by ayesha --22dec2025- rifat bhaiya said
 							totalPOamt=  ol.getPriceEntered().multiply(ol.getQtyOrdered());
							if(ol.getVDSexcluding())
								totalPOamt=totalPOamt.add(ol.getcalculatedVAT_Amt());
							if(ol.getTDSexcluding())
								totalPOamt=totalPOamt.add(ol.getTaxAmt());
							
							invPrice = totalPOamt.divide(ol.getQtyOrdered(),10,BigDecimal.ROUND_HALF_EVEN);
							line.setPriceEntered(invPrice);
							line.setPriceActual(invPrice);
							//end
							
							//
							if (!line.save()) {
								iscommit = false;
								info = info + "Error: " + invoice.getProcessMsg() + "\n";
							}
							// }
						}

						isComplete = true; // for Alfa
						if (isComplete && iscommit) {

							invoice.setDocAction(invoice.DOCACTION_Complete);
							isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
							if (isProcessed) {

								invoice.setDocStatus("CO");
								if (!invoice.save()) {
									iscommit = false;
									//System.out.println("invoice not completed");
									info = info + "Error: " + invoice.getProcessMsg() + "\n";
								}
							} else {
								iscommit = false;
								//System.out.println("invoice not completed");
								info = info + "Error: " + invoice.getProcessMsg() + "\n";
							}
						}
					}

					if (m_attachment != null) {

						//System.out.println("" + m_attachment.getEntryCount());

						int noLine = DB.executeUpdateEx(
								"UPDATE AD_Attachment SET Record_ID=" + mInOut.getM_InOut_ID() + " ,Record_UU = '"
										+ mInOut.getM_InOut_UU() + "' " + " WHERE AD_Attachment_ID=?",
								new Object[] { m_attachment.getAD_Attachment_ID() }, get_TrxName());
						if (noLine > 0) {
						} else {
							info = info + " Attachment Could Not Be Updated.";
							iscommit = false;
						}
					}
					/// end
				}
				issentmail = false;

				if (iscommit == true) {
					trx.commit();

					String in = "";
					in = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana></n>";
					record_ID = 0;

					if (mInOut != null) {
						in = in + "<font color=blue face=verdana> GRN Number: " + mInOut.getDocumentNo() + "</n>"; // GRN
						record_ID = mInOut.get_ID();
						docNo = mInOut.getDocumentNo();
					}
					isSave = true;

					boolean issent = issentmail;
					try {
						FDialog.ask(m_WindowNo, form, in, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									printReport(record_ID, "Goods Receive Note");
								}

								if (issent) {
								}
								clearALL();

							}

						});
					} catch (Exception e2) {
						// TODO: handle exception
					}

				} else {
					//System.out.println("M_InOut is not Created ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						//System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "Message", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					//System.out.println("Excep111" + e1.getMessage());
				}
				//System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			//System.out.println("Excep" + e.getMessage());

			{
				//System.out.println("Role backing ");
				try {
					trx.rollback();
				} catch (Exception e1) {
					//System.out.println("Excep111" + e1.getMessage());
				}
				info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>"
						+ e.getMessage();

				FDialog.info(m_WindowNo, form, info);
				//System.out.println("Role backed ");
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();

		}

	}

	// ====================================

	private void sendemail() {

		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ArrayList userList = new ArrayList();

		int user_id = 0;
		// int mailText_ID=0;
		// PO m_po= null;
		String sql = " select distinct usr.emailto_ID " + " from t_userassignmentproduction usr "
				+ " join AD_User u on(u.AD_User_ID = usr.AD_User_ID)"
				+ " join t_requesttype req on(usr.t_requesttype_ID = req.t_requesttype_ID) "
				+ " where req.requestlist ='MRNQA' and usr.emailto_ID>0 "
				+ "  and usr.isActive ='Y' and u.isActive='Y'  ";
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

		EMail email = null;
		// m_client.createEMail(getFrom(), to, getSubject(),
		// replaceBASE64Img(getMessage()), true);
		// ===============send mail
		MClient client = MClient.get(Env.getCtx(), AD_Client_ID);
		for (int i = 0; i < userList.size(); i++) {
			int mail_user_To_ID = (Integer) userList.get(i);
			MUser to = new MUser(Env.getCtx(), mail_user_To_ID, get_TrxName());
			if (to.isNotificationEMail()) {

				// if(mailText_ID==0)
				// mailText_ID=getMailTemplate("QC Confirmation",client.getAD_Client_ID());
				// if(mailText_ID > 0) {

				// MMailText mailtext = new MMailText(Env.getCtx(),mailText_ID,null);
				// mailtext.setPO(m_po);
				String subject = "Material Receive Waiting for QA";
				String message = emailMsg;

				message = message + "<br>\n-----\n";
				String tomail = to.getEMail();
				// boolean isSendEmail=client.sendEMailWithHtml(tomail, subject, message, null,
				// true);
				if (email == null) {
					email = client.createEMail(tomail, subject, message, true);
				} else {
					email.addTo(tomail);
				}
				// }
			}
		}
		String status = email.send();
		boolean isSendEmail = email.isSentOK();
		//System.out.println("isSendEmail" + isSendEmail);
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(String documentno) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Material Receive Item' ";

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
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			para.setP_String(documentno);
			// para.setInfo(_ProductionOrder_Trx_ID);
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

	private int getLocatorTo(int warehouse_id) {
		int locatorTo_ID = 0;
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "select m_locator_id from m_locator where isactive='Y'and m_warehouse_id=" + warehouse_id
				+ " AND AD_Client_ID=" + AD_Client_ID;
		//System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				locatorTo_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return locatorTo_ID;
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
	HashMap servicemap = new HashMap();

	private void cmd_Selection(Object source) {

		/*
		 * for (int i = 0; i < m_selectionList.size(); i++) { if (source ==
		 * m_selectionList.get(i)) { } else{ m_selectionList.get(i); Checkbox cbox =
		 * (Checkbox) m_selectionList.get(i); cbox.setSelected(false); WNumberEditor
		 * movQty = (WNumberEditor) numberBox.get(i); movQty.setReadWrite(false);
		 * WPAttributeEditor2 productAttribute
		 * =(WPAttributeEditor2)m_attributesetInsList.get(i);
		 * productAttribute.setReadWrite(false); WNumberEditor packSize =
		 * (WNumberEditor) packSizeBox.get(i); packSize.setReadWrite(false);
		 * WNumberEditor packQty = (WNumberEditor) packQtyBox.get(i);
		 * packQty.setReadWrite(false);
		 * 
		 * 
		 * } }
		 */
		// log.log(Level.SEVERE, "not found - " + source);

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				movQty.setReadWrite(selected);
				/*
				 * WNumberEditor widthQty = (WNumberEditor) qcPassedQtyList.get(i);
				 * widthQty.setReadWrite(selected);
				 */
				WPAttributeEditor2 productAttribute = (WPAttributeEditor2) m_attributesetInsList.get(i);
				productAttribute.setReadWrite(selected);
				/*
				 * WNumberEditor packSize = (WNumberEditor) packSizeBox.get(i);
				 * packSize.setReadWrite(selected); WNumberEditor packQty = (WNumberEditor)
				 * packQtyBox.get(i); packQty.setReadWrite(selected);
				 */

				return;
			}
		}

		log.log(Level.SEVERE, "not found - " + source);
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
	int m_C_BPartner_ID = 0;
	BigDecimal invoiceAmt = Env.ZERO;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		HashMap hm = new HashMap();

		if (source == qty_3) {
			
		}

		else if (((String) name).equals("C_Order_ID")) {
			istemp = false;

			order_ID = 0;
			if (value != null) {
				orderNoField.setValue(value);
				order_ID = ((Integer) value).intValue();

				supplierField.setValue("--");
				orderByField.setValue("--");
				orderDateField.setValue("--");
				deliveryDateField.setValue("--");
				mrDocNoField.setValue("");
				SupplierNoField.setValue("");
				// mrDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
				// mrDateField.setReadWrite(true);
				completeBtn.setEnabled(false);
				completeBtn.setVisible(false);
				completeBtn.setTooltiptext("Press for completing the MR.");
				confirmPanel.setEnabled("Ok", true);

				if (order_ID <= 0) {
					orderNoField.setValue(null);
					return;
				}
				try {
					// int po_ID=Integer.parseInt(docNo);
					// if(po_ID > 0)
					{
						MOrder ordr = new MOrder(Env.getCtx(), order_ID, null);
						int porder_id = getOrderNumber(ordr.getDocumentNo(), order_ID); // ==docNo
						if (porder_id > 1) {

							// display_POLine(porder_id,t_inout_ID);

							String sql = " select c_order_id from t_inout where c_order_id=" + order_ID;
							int record_ID = DB.getSQLValue(null, sql);

							if (record_ID > 0) {
								istemp = true;
								/*
								 * order_ID=0; FDialog.error(m_WindowNo, form, "Error",
								 * "Purchase Order exist in Temporary GRN"); orderNoField.setValue(null);
								 * clearALL(); return;
								 */
							}

							display();
							avlproductsPanel(t_inout_ID);
							packQtyBox.clear();
							display_product(porder_id, t_inout_ID);
							invField.removeAllItems();
							MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
							if (dt != null && dt.getName().equals("L/C Purchase Order")) {
								// invLabel.setVisible(true);
								// invField.setVisible(true);
								invField.removeAllItems();
								KeyNamePair[] invKeyNamePair = getInvID(order_ID);
								for (int i = 0; i < invKeyNamePair.length; i++) {
									invField.appendItem(invKeyNamePair[i].getName(), invKeyNamePair[i]);
								}
							}
							invField.setVisible(true);

						} else {
							FDialog.error(m_WindowNo, form, "Error", "No Purchase Order found for this Organization.");
							orderNoField.setValue("");
							clearALL();
							return;
						}
					}
				} catch (Exception e1) {
					FDialog.error(m_WindowNo, form, "Error", "No Purchase Order found for this Organization.");
					orderNoField.setValue("");
					clearALL();
					return;
				}
			}
		}

	} //
	/*
	 * Display Grand total
	 * 
	 */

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

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public int getOrgID() {
		return orgID;
	}

	private String isPeriodOpen() // throws Exception
	{
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) confirmDateField.getValue();

		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	private KeyNamePair[] getProduct(int porder_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select line.c_orderline_id,pro.name as product " + " from c_orderline line"
				+ " join m_product pro on (pro.m_product_id = line.m_product_id)" + " where line.c_order_id = "
				+ porder_id + " and Coalesce(line.qtyentered,0)-Coalesce (line.qtydelivered,0) > 0"
				// + " and line.c_orderline_id not in ( select c_orderline_id from t_inoutline )
				// "
				+ "";

		return DB.getKeyNamePairs(sql, true);
	}

//===============================================
	private KeyNamePair[] getOrder() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int whID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = "select distinct(c_order_id),documentno \n" + "from (\n"
				+ "	Select cl.c_order_id,o.documentno,(Coalesce(sum(cl.qtyentered),0)-Coalesce (sum(cl.qtydelivered),0)) as remainqty  \n"
				+ "	from C_Orderline cl \n" + "	join c_order o on(cl.c_order_id=o.c_order_id)\n"
				+ "	where cl.AD_Client_ID=  " + AD_Client_ID + " and o.M_Warehouse_ID = " + whID + "\n"
				+ "	and  o.issotrx='N' and o.docstatus IN ('CO') \n" + "	group by cl.c_order_id,o.documentno\n"
				+ ") as p \n" + "where remainqty>0 " + "order by documentno";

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

	public boolean printReport(int MRN_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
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
		// //System.out.println("test: ID: printed "+m_Name);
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
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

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
		m_pi.setRecord_ID(MRN_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();
		// //System.out.println("test: ID: printed ");
		return true;
	} // init

	public boolean printFormatWithDocumentNo(String DocumentNo, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;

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
			FDialog.info(m_WindowNo, form, "No Report Found with Name " + reportname + ". Print Manually.");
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
			para.setP_String(DocumentNo); // DocumentNo
			para.setInfo(DocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = null;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setPrintPreview(true); // =============newly added for 3.9 by shusmita
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		try {
			trx1 = Trx.get(Trx.createTrxName("ReportPrint"), true);
			pp.startProcess(Env.getCtx(), m_pi, trx1);
		} catch (Exception e) {
			FDialog.info(m_WindowNo, form, "No Report Found with Name " + reportname + ". Print Manually.--2");
		} finally {
			trx1.commit();
			trx1.close();
		}
		return true;
	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		MWarehouse wh = new MWarehouse(Env.getCtx(), Integer.valueOf(wareHouseId + "").intValue(), null);
		MOrg org = new MOrg(Env.getCtx(), wh.getAD_Org_ID(), null);
				
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE Value='L-"+org.getValue()//L-AZ01
				+ "' AND  M_Warehouse_ID=" + wareHouseId
				+ " ORDER BY Value"; // 17 June 09

		// //System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		MOrg org = new MOrg(Env.getCtx(), Integer.valueOf(orgId + "").intValue(), null);
		String sql = "" + "SELECT M_Warehouse_ID,Name  FROM  M_Warehouse  " + "WHERE  isActive='Y' and AD_Org_ID="
				+ orgId + " and Name='"+org.getName()
						+ "' and isintransit ='N' " + " ORDER BY Name";// 17 June 09
		//// //System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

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

	private int getWH(int aD_Org_ID, String namelike) {
		int wh_ID = 0;
		String sql = " Select M_Warehouse_ID " + "		from M_Warehouse " + "		where  isActive ='Y' "
				+ "		and name like '" + namelike + "%' "
				// + " and name like 'Quarantine%' "
				+ "		and  AD_Org_ID = " + aD_Org_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				wh_ID = rs.getInt(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return wh_ID;
	}

	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if (m_attachment == null) {
			int ad_table_ID = MInOut.Table_ID;
			m_attachment = new MAttachmentExt(Env.getCtx(), ad_table_ID, 0, null); // 702==M_requisition
		}
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());

		/// attachmentlist.add(m_attachment);
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('MMR') and ad_client_id="
				+ AD_Client_ID + " and (AD_org_ID =0 or AD_org_ID = " + AD_Org_ID + " )"
				+ " and name not like '%Return%' " + "order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	private int getAD_Attachment_ID(int attachment_ID) {
		int AD_Attachment_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT ad_attachment_ID " + " FROM  ad_attachment" + " WHERE ad_attachment_ID="
				+ attachment_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Attachment_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Attachment_ID;
	}
}