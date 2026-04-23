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
/**
 * Updated by shyamal@sysnova.com
 * on 03-06-2022
 */
package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.I_M_RequisitionLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
///import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
///import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MRole;
///import org.compiere.model.MTax;
import org.compiere.model.MUOM;
///import org.compiere.model.MUOMConversion;
import org.compiere.model.MUser;
///import org.compiere.model.MWarehouse;
///import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_C_UOM;
import org.sysnova.model.MClientExt;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.model.MOrderLineExt;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRequisitionLineExt;
import org.sysnova.model.X_T_BPPOHeader;
import org.sysnova.model.X_T_BPPOLine;
import org.sysnova.model.X_T_POPaymentTerm;
import org.compiere.process.ProcessInfo;
import org.compiere.tools.FileUtil;
//simport org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
///import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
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

public class WCreatePOFromPRv2 extends CustomViewFormFactory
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

	private static CLogger log = CLogger.getCLogger(WCreatePOFromPRv2.class);
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList_RLD = new ArrayList();
	private ArrayList m_selectionList_forPO = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	// shyamal
	private Button addButtonRLD = new Button("Add Line");
	//

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private WSearchEditor orderNoField = null;
	int order_ID = 0;
	private Label orderByField = new Label("");
	private Label mrDocNoField = new Label();
	private WDateEditor confirmDateField = new WDateEditor();
	private Listbox proField = new Listbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	// shyamal
	private Groupbox group_RequisitionlineDetail = new Groupbox();
	Panel panel_RequisitionlineDetail = new Panel();
	//
	Panel allProductPanel = new Panel();
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Button completeBtn = null;

	private int AD_Org_ID = 0;
	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("MatRecDR");

	private int M_Locator_ID = 0;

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

	ArrayList orderLine_List = new ArrayList();

	/*
	 * Hard code portion
	 */
	int Active_Material_M_AttributeSet_ID = 0;
	int C_DocType_ID_Temp = 0;
	// End Hard code portion

	WNumberEditor qty_1 = new WNumberEditor("qty_1", false, false, true, DisplayType.Quantity, "");
	WNumberEditor qty_2 = new WNumberEditor("qty_2", false, false, true, DisplayType.Quantity, "");

	Decimalbox qty_3 = new Decimalbox();

	int num = 1;
	int C_OrderLine_ID = 0;
	boolean havetocreateMR = false;
	Label VatChallanLabel = new Label("VAT Challan No");
	Label DeliveryChallanLabel = new Label("Delivery Challan No");

	Label VatChallanDateLabel = new Label("VAT Challan Date");
	Label DeliveryChallanDateLabel = new Label("Delivery Challan Date");
	private Textbox VatRateBox = new Textbox();

	private ArrayList rateBoxList = new ArrayList();
	private ArrayList VatValueBoxList = new ArrayList();

	private Button relode = new Button();

	String emailMsg = "";

	// ===============================
	private Label PRLabel = new Label("Requisition");
	private WTableDirEditor PRSearch = null;

	private Label wareHouseLabel = new Label("Warehouse*");
	private Listbox wareHouseField = new Listbox();

	private Label DocLabel = new Label("PO Type*");
	private Listbox DocField = new Listbox();

	private Label orderDateLabel = new Label("Date Ordered*");
	private WDateEditor orderDateField = new WDateEditor();

	private Label supplierField = new Label();
	private Label deliveryDateLabel = new Label("Delivery Date*"); // Date Promised
	private WDateEditor deliveryDateField = new WDateEditor();

	private Label prvLabel = new Label("Price List*");
	private Listbox prvField = new Listbox();

	private Label bpartnerLabel = new Label("Supplier*");// new Label("Business Partner");
	private WTableDirEditor bpartnerSearch = null;

	int M_Requisition_ID = 0;
	int C_DocType_ID = 0;//
	private ArrayList RequisitionLineList = new ArrayList();
	private ArrayList RequisitionLineIDList = new ArrayList();
	// shyamal
	private ArrayList RequisitionLineDetailsList = new ArrayList();
	private ArrayList RequisitionLineDetailsListNewList = new ArrayList();
	//
	private ArrayList RequisitionIDList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	private ArrayList bplLableList = new ArrayList();
	int M_PriceList_ID = 0;
	WNumberEditor POQty = null;
	int m_warehouse_ID = 0;
	private Checkbox allSelectField = new Checkbox();
	// shyamal
	private Checkbox allSelectFieldRLD = new Checkbox();
	//

	private Label payTermLabel = new Label("Terms and Conditions Type");
	private Listbox payTermField = new Listbox();
	int T_POPaymentTerm_ID = 0;
	String rlistvalue = "";
	private MAttachment m_attachment = null;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();

	int login_user_ID = 0;
	private ArrayList taxlist = new ArrayList();

	private Textbox POdescriptiont = new Textbox();
	private Label ERPpayTermLabel = new Label("Payment Term");
	private Listbox ERPpayTermField = new Listbox();
	int C_PaymentTerm_ID = 0;

	private ArrayList m_descriptionList = new ArrayList();
	private ArrayList m_daterequiredList = new ArrayList();

	private Button hideUpperPanelbtn = new Button("Hide Requisition Line Details");
	private boolean ishidden = false;

	private Button summarybtn = new Button("View Summary");
	
	private ArrayList RequisitionLineIDAddedList = new ArrayList();
	
	private Label rfqLabel = new Label("RfQ");
	private WTableDirEditor rfqSearch = null;
	int C_RfQ_ID = 0;
	
	
	private Label supplier_statusLabel = new Label("Supplier Status");
	private Listbox supplier_statusField =  new Listbox();
	String supplier_status=null;
	
	private ArrayList  saveList = new ArrayList();
	//

	public WCreatePOFromPRv2() {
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

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	KeyNamePair[] taxKeyNamePair = null;

	private void dynParameter() throws Exception {
		login_user_ID = Env.getAD_User_ID(Env.getCtx());

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		orgField.setValue(AD_Org_ID);
		int AD_Column_ID = 2161; // COrder.C_Order_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Search,
				Env.getLanguage(Env.getCtx()), "C_Order_ID", 0, false,
				"C_Order.docStatus IN ('CO') and C_Order.isSotrx='N'");
		orderNoField = new WSearchEditor("C_Order_ID", true, false, true, lookupBP);
		orderNoField.addValueChangeListener(this);

		confirmDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		orderDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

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

		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, "");
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);

		String validationcode = " M_Requisition.M_Requisition_ID in " + " ( "
				+ " select Requision_ID \n"
				+ "   from \n"
				+ "   (\n"
				+ "   SELECT   ln.m_requisition_ID as Requision_ID , ln.m_requisitionline_id\n"
				+ "   , sum(case when oln.c_orderline_id > 0 and \n"
				+ "   			(select docstatus from c_order co1 where co1.c_order_ID = oln.c_order_ID) not in ('NA','VO') \n"
				+ "   			then coalesce(oln.qtyordered,0) else 0 end) olqty1\n"
				+ "		, sum(case when orln.c_orderline_id > 0 and \n"
				+ "		(select docstatus from c_order co1 where co1.c_order_ID = orln.c_order_ID) not in ('NA','VO') \n"
				+ "		then  coalesce(orln.qtyordered,0) else 0 end ) olqty2, max(ln.qty) mainQty\n"
				+ "   from     M_Requisition rq     \n"
				+ "   Join M_RequisitionLine  ln on (rq.M_Requisition_ID=ln.M_Requisition_ID)  \n"
				+ "   left join c_orderline oln  on(ln.c_orderline_id = oln.c_orderline_id)    \n"
				+ "   left join c_orderline orln  on(ln.M_RequisitionLine_id = orln.M_RequisitionLine_id) \n"
				+ "   where     rq.AD_Client_ID= "+AD_Client_ID+" and rq.AD_Org_ID = "+AD_Org_ID+"\n"
				+ "   and rq.docstatus in ('CO','CL')  and ln.isactive ='Y'  \n"
				//+ "   and rq.ad_userto_id = "+login_user_ID+" \n"
				//+ "   and not exists ( select 1 from C_Doctype ci where ci.C_Doctype_ID = rq.C_Doctype_ID and lower(name) like '%foreign%') \n"
 				+ "   group by ln.m_requisitionline_id\n"
 				+ "   )reqData1\n"
				+ "   group by Requision_ID\n"
				+ "   having sum(coalesce(mainQty,0)) > sum(coalesce(olqty1,0)+coalesce(olqty2,0)) "
				+ ") " 
						+  "";
		Env.setContext(Env.getCtx(), form.getWindowNo(), "rlistvalue", "0");
		Env.setContext(Env.getCtx(), form.getWindowNo(), "org_ID", AD_Org_ID);
		MLookup RequisitionL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 11477 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Requisition_ID", 0 /* C_BPartner Customers */,
				false, validationcode);
		PRSearch = new WTableDirEditor("M_Requisition_ID", true, false, true, RequisitionL);
		PRSearch.addValueChangeListener(this);
		PRSearch.actionRefresh();
		PRSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		
		//
		validationcode = "";
		MLookup rfqL = MLookupFactory.get(Env.getCtx(), m_WindowNo, MColumn.getColumn_ID(MRfQ.Table_Name, "C_RfQ_ID"),
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_RfQ_ID", 0 ,false, validationcode);
		rfqSearch = new WTableDirEditor("C_RfQ_ID", true, false, true, rfqL);
		rfqSearch.addValueChangeListener(this);
		rfqSearch.actionRefresh();
		rfqSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		//		
		df.setMinimumFractionDigits(2);
		taxKeyNamePair = getTax();
	} // dynParameter

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {
		form.getChildren().clear();
		m_selectionList.clear();
		numberBox.clear();
		taxlist.clear();
		rateBoxList.clear();
		VatValueBoxList.clear();
		bplLableList.clear();
		RequisitionLineList.clear();
		RequisitionLineIDList.clear();
		RequisitionIDList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto;height:26% ");// background:#ccffff;
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		// shyamal
		group_RequisitionlineDetail
				.setStyle("height:28%; width:100%; left:0%; overflow:auto; position:absolute; top:27%"); // background:#FAF0E6;
		form.appendChild(group_RequisitionlineDetail);

		hideUpperPanelbtn.setStyle(
				"height:4%;width:20%;position:absolute; " + "left:58%; top:62%; color: green;font-weight:bold");
		form.appendChild(hideUpperPanelbtn);
		hideUpperPanelbtn.addActionListener(this);

		summarybtn.setStyle(
				"height:4%;width:10%;position:absolute; " + "left:79%; top:62%; color: green;font-weight:bold");
		form.appendChild(summarybtn);
		summarybtn.addActionListener(this);

		addButtonRLD.setStyle("height:4%;width:10%;position:absolute; "
				+ "left:90%; top:62%; overflow:auto;color: green;font-weight:bold");
		form.appendChild(addButtonRLD);
		addButtonRLD.addActionListener(this);

		//
		grpSelectProd.setStyle("height:21%; width:100%;  position:absolute;  overflow:auto;top:66%");// background:#F5FFFA;
		form.appendChild(grpSelectProd);

		grpTotal.setStyle("height:6%;overflow:auto;position:absolute;width:99%;top:87%;");
		form.appendChild(grpTotal);

		confirmPanel.setStyle("height:15%;width:20%;position:absolute; left:78%; top:93%; overflow:auto");
		form.appendChild(confirmPanel);

		grpSelectProd.getChildren().clear();
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}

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
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 14);
		TotalRow.appendCellChild(TotalAmtField.rightAlign(), 1);
		TotalQtyField.setStyle("font-weight: bold");
		TotalrateField.setStyle("font-weight:bold;");
		TotalAmtField.setStyle("font-weight:bold;");
	} // createMainPanel

	private Grid productgrid = new Grid();
	Rows prows = productgrid.newRows();
	Row topRow = null;
	// shyamal RLD=RquisitionLineDetails
	private Grid productgrid_RLD = new Grid();
	Rows rowsRLD = productgrid_RLD.newRows();
	Row topRowRLD = null;
	//
	DecimalFormat df = new DecimalFormat("#,###.##");

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		parameterLayout.setHeight("100%");
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgField.setReadWrite(false);
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		PRLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(PRLabel, 1);
		row1.appendCellChild(PRSearch.getComponent(), 3);
		ZKUpdateUtil.setHflex(PRSearch.getComponent(), "true");

		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		DocLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(DocLabel, 1);
		DocField.setRows(1);
		DocField.setMold("select");
		KeyNamePair[] DocFieldKeyNamePair = getDocType();

		for (int i = 0; i < DocFieldKeyNamePair.length; i++) {
			DocField.appendItem(DocFieldKeyNamePair[i].getName(), DocFieldKeyNamePair[i]);
			
			if(DocFieldKeyNamePair.length == 2 && C_DocType_ID <=0 &&  DocFieldKeyNamePair[i].getKey() > 0) {
				C_DocType_ID = DocFieldKeyNamePair[i].getKey();
				DocField.setSelectedIndex(i);
			}
		}
		row1.appendCellChild(DocField, 3);
		DocField.addActionListener(this);
		ZKUpdateUtil.setWidth(DocField, "100%");
		DocField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		orderDateLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(orderDateLabel, 1);
		row1.appendCellChild(orderDateField.getComponent(), 3);
		orderDateField.setReadWrite(false);

		deliveryDateLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(deliveryDateLabel, 1);
		row1.appendCellChild(deliveryDateField.getComponent(), 3);
		deliveryDateField.addValueChangeListener(this);

		prvLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(prvLabel, 1);
		prvField.removeAllItems();
		prvField.setMold("select");
		prvField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(prvField, 3);
		ZKUpdateUtil.setWidth(prvField, "100%");

		bpartnerLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 3);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF; height: 70px");

		payTermLabel.setStyle("font-weight: bold");
		row1.appendCellChild(payTermLabel, 1);
		payTermField.setRows(1);
		payTermField.setMold("select");
		KeyNamePair[] payTermFieldKeyNamePair = getpayTermType();

		for (int i = 0; i < payTermFieldKeyNamePair.length; i++) {
			payTermField.appendItem(payTermFieldKeyNamePair[i].getName(), payTermFieldKeyNamePair[i]);
		}
		row1.appendCellChild(payTermField, 3);
		payTermField.addActionListener(this);
		ZKUpdateUtil.setWidth(payTermField, "100%");
		payTermField.addEventListener(Events.ON_SELECT, this);

		Label Desc = new Label();
		Desc.setValue("Terms and Conditions "); // Payment Term");
		Desc.setStyle("font-weight: bold");
		row1.appendCellChild(Desc, 1);
		row1.appendCellChild(descriptiont, 7);
		descriptiont.setStyle("width:100%;height:100%;left:3%");
		descriptiont.setMultiline(true);

		relode.setLabel("Reload");
		relode.addActionListener(this);
		relode.setStyle("color: green;font-weight:bold");
		row1.appendCellChild(relode, 1);

		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: green");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		ZKUpdateUtil.setWidth(bFile, "100%");
		row1.appendCellChild(bFile, 3);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		ERPpayTermLabel.setStyle("font-weight: bold");
		row1.appendCellChild(ERPpayTermLabel, 1);
		ERPpayTermField.setRows(1);
		ERPpayTermField.setMold("select");
		KeyNamePair[] ERPpayTermFieldKeyNamePair = getERPpayTermType();

		for (int i = 0; i < ERPpayTermFieldKeyNamePair.length; i++) {
			ERPpayTermField.appendItem(ERPpayTermFieldKeyNamePair[i].getName(), ERPpayTermFieldKeyNamePair[i]);
		}
		row1.appendCellChild(ERPpayTermField, 3);
		ERPpayTermField.addActionListener(this);
		ZKUpdateUtil.setWidth(ERPpayTermField, "100%");
		ERPpayTermField.addEventListener(Events.ON_SELECT, this);

		Desc = new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight: bold");
		row1.appendCellChild(Desc, 1);
		POdescriptiont.setMultiline(true);
		row1.appendCellChild(POdescriptiont, 11);
		POdescriptiont.setStyle("width:100%;height:100%;left:3%");

		//
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(supplier_statusLabel,1);
		//locationLabel.setStyle("font-weight:bold");
		supplier_statusLabel.setStyle("font-weight:bold;color: #FB2C36");
		supplier_statusField.setRows(1);
		supplier_statusField.setMold("select");
		supplier_statusField.setName("type");
		KeyNamePair[] locationKeyNamePair = getSupplier_Status();
		supplier_statusField.setRows(1);
		supplier_statusField.setMold("select");
		//locationField.setWidth("98%");
		ZKUpdateUtil.setWidth(supplier_statusField, "100%");
		//2025-10-15 changed by shanzida
		for (int i = 0; i < locationKeyNamePair.length; i++) {
		    KeyNamePair pair = locationKeyNamePair[i];
		    supplier_statusField.appendItem(pair.getName(), pair);		   		    
		}
		supplier_statusField.setEnabled(true);
		supplier_statusField.addActionListener(this);
		row1.appendCellChild(supplier_statusField,3);
		
		rfqLabel.setStyle("font-weight:bold;color: blue;");
		row1.appendCellChild(rfqLabel, 1);
		row1.appendCellChild(rfqSearch.getComponent(), 3);
		ZKUpdateUtil.setHflex(rfqSearch.getComponent(), "true");
		//
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getpayTermType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select T_POPaymentTerm_ID,name from T_POPaymentTerm " + " where ad_client_id=" + AD_Client_ID
				+ " and isactive = 'Y' " + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getERPpayTermType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_PaymentTerm_ID,name from C_PaymentTerm " + " where ad_client_id=" + AD_Client_ID
				+ " and isactive = 'Y' and paymenttermusage in ('B','P') " + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private Textbox descriptiont = new Textbox();

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */

	int tempRecord_ID = 0;

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		if (source instanceof Checkbox) {
			if (allSelectFieldRLD == source) {
				cmd_SelectionRLD(source);
			} else {
				cmd_Selection(source);
			}
		} else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
		} else if (source == PRSearch.getComponent()) {
			M_Requisition_ID = 0;
			rlistvalue ="";
			PRSearch.setValue(null);
			//PRSearch.actionRefresh();
		}else if (source == supplier_statusField)
		{
			supplier_status="";
			ListItem listitemWareHouse = supplier_statusField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
  				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getName();
				supplier_status=String.valueOf( wareHouseFieldvalue+"");
			}
		} else if (source == DocField) {
			ListItem listitem = DocField.getSelectedItem();
			Object morderFieldvalue = null;
			KeyNamePair morderFieldKeyNamePair = null;
			C_DocType_ID = 0;
			if (listitem != null) {
				morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				morderFieldvalue = morderFieldKeyNamePair.getKey();
				C_DocType_ID = Integer.valueOf(morderFieldvalue + "").intValue();
			}
		} else if (source == payTermField) {
			ListItem listitem = payTermField.getSelectedItem();
			Object morderFieldvalue = null;
			KeyNamePair morderFieldKeyNamePair = null;
			T_POPaymentTerm_ID = 0;
			if (listitem != null) {
				morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				morderFieldvalue = morderFieldKeyNamePair.getKey();
				T_POPaymentTerm_ID = Integer.valueOf(morderFieldvalue + "").intValue();
			}
			descriptiont.setValue("");
			if (T_POPaymentTerm_ID > 0) {
				X_T_POPaymentTerm paytem = new X_T_POPaymentTerm(Env.getCtx(), T_POPaymentTerm_ID, get_TrxName());
				descriptiont.setValue(paytem.getDescription());
			}
		} else if (source == ERPpayTermField) {
			ListItem listitem = ERPpayTermField.getSelectedItem();
			Object morderFieldvalue = null;
			KeyNamePair morderFieldKeyNamePair = null;
			C_PaymentTerm_ID = 0;
			if (listitem != null) {
				morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				morderFieldvalue = morderFieldKeyNamePair.getKey();
				C_PaymentTerm_ID = Integer.valueOf(morderFieldvalue + "").intValue();
			}

		} else if (source == prvField) {
			M_PriceList_ID = 0;
			ListItem listitemCust = prvField.getSelectedItem();
			KeyNamePair cusFieldKeyNamePair = null;
			Object cusFieldvalue = null;
			if (listitemCust != null) {
				cusFieldKeyNamePair = (KeyNamePair) listitemCust.getValue();
				cusFieldvalue = cusFieldKeyNamePair.getKey();
				M_PriceList_ID = Integer.valueOf(cusFieldvalue + "").intValue();
			}
		} else if (source == wareHouseField) {
			ListItem listitem = wareHouseField.getSelectedItem();
			Object morderFieldvalue = null;
			KeyNamePair morderFieldKeyNamePair = null;
			m_warehouse_ID = 0;
			if (listitem != null) {
				morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				morderFieldvalue = morderFieldKeyNamePair.getKey();
				m_warehouse_ID = Integer.valueOf(morderFieldvalue + "").intValue();
			}
		} else if (source == proField) {
		} else if (taxlist.contains(source)) {

			int loc = taxlist.indexOf(source);
			Vector line = (Vector) RequisitionLineList.get(loc);
			Listbox taxField = (Listbox) line.get(8);
			ListItem listitem = taxField.getSelectedItem();
			int tax_ID = 0;
			Object morderFieldvalue = null;
			KeyNamePair morderFieldKeyNamePair = null;
			if (listitem != null) {
				morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				morderFieldvalue = morderFieldKeyNamePair.getKey();
				tax_ID = Integer.valueOf(morderFieldvalue + "").intValue();
			}
			BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
			BigDecimal persent = new BigDecimal(100);
			persent = dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
			BigDecimal tvat = Env.ZERO;

			WNumberEditor pfield = (WNumberEditor) line.get(4);
			BigDecimal price = (BigDecimal) pfield.getValue();
			int M_Requisition_Line_ID = (Integer) line.get(0);
			WNumberEditor movQty = (WNumberEditor) numberBox.get(loc);
			BigDecimal movementQty = (BigDecimal) movQty.getValue();
			BigDecimal newup = movementQty.multiply(price);
			if (dbvatfromproduct != null) {
				tvat = newup.multiply(persent);
				tvat = tvat.setScale(2, RoundingMode.HALF_UP);
			}
			WNumberEditor tfield = (WNumberEditor) line.get(7);
			tfield.setValue(newup.add(tvat));
			WNumberEditor tamtfield = (WNumberEditor) line.get(9);
			tamtfield.setValue(tvat);
			addtotal();
		} else if (source == relode) {
			//orderDateField.setValue("");
			deliveryDateField.setValue("");
			M_Requisition_ID = 0;
			M_PriceList_ID = 0;
			C_DocType_ID = 0;
			m_C_BPartner_ID = 0;
			m_warehouse_ID = 0;
			PRSearch.setValue(null); // PRField.setValue(null);
			wareHouseField.setValue(null);
			prvField.setValue(null);
			bpartnerSearch.setValue(null);
			DocField.setValue(null);
			RequisitionIDList.clear();
			RequisitionLineIDList.clear();
			RequisitionLineList.clear();

			display();
			avlproductsPanel();
			for (int i = 0; i < RequisitionLineList.size(); i++) {
				Vector ln = (Vector) RequisitionLineList.get(i);
				display_Line(ln, i + 1);
			}

			RequisitionLineDetailsList.clear();
			displayRequisitionLineDetails();
			requisitionLineDetailsProductsPanel();
			for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
				Vector ln = (Vector) RequisitionLineDetailsList.get(i);
				displayRLD_Line(ln, i + 1);
			}

			rlistvalue = "";
			M_Requisition_ID = 0;
			PRSearch.actionRefresh();
		} else if (source == addButtonRLD) {
			boolean isSelected  = false;
			if (RequisitionLineDetailsList.size() > 0) {
				for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
					if (isSelectionSelected(m_selectionList_RLD.get(i))) {
						
						isSelected = true;
						System.out.println(m_selectionList_RLD.get(i));
						m_selectionList.add(m_selectionList_RLD.get(i));
						Vector ln = (Vector) RequisitionLineDetailsList.get(i);
						
						//additional VAT/TAX
						Listbox VDSTypeField = new Listbox();
						VDSTypeField.setRows(1);
						VDSTypeField.setMold("select");
						VDSTypeField.setName("time");
						KeyNamePair[] timePair = null ;
						ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
						list1.add (new KeyNamePair(1, "VDS Including"));
						list1.add(new KeyNamePair(2, "VDS Excluding"));
						list1.add(new KeyNamePair(3, "VDS Exempted"));
				        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
				        list1.toArray(retValue1);
				        timePair=retValue1;
						for (int ii = 0; ii < timePair.length; ii++)
						{
							VDSTypeField.appendItem(timePair[ii].getName(), timePair[ii]);
						}				
						ln.add(VDSTypeField ); //11
						//
						Listbox TariffRateTypeField = new Listbox();
						TariffRateTypeField.setRows(1);
						TariffRateTypeField.setMold("select");
						TariffRateTypeField.setName("time");
						KeyNamePair[] timePair2 = null ;
						ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
						list2.add (new KeyNamePair(1, "No"));
						list2.add(new KeyNamePair(2, "Yes"));
				        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
				        list2.toArray(retValue2);
				        timePair2=retValue2;
						for (int ii = 0; ii < timePair2.length; ii++)
						{
							TariffRateTypeField.appendItem(timePair2[ii].getName(), timePair2[ii]);			
						}
						ln.add(TariffRateTypeField ); //12
						
						Listbox VATRateTypeField = new Listbox();
						VATRateTypeField.setRows(1);
						VATRateTypeField.setMold("select");
						VATRateTypeField.setName("type");
						KeyNamePair[] locationKeyNamePair = getVAT_Rate();
						VATRateTypeField.setRows(1);
						VATRateTypeField.setMold("select");
						//VATRateTypeField.setWidth("98%");
						ZKUpdateUtil.setWidth(VATRateTypeField, "100%");
						for (int ii = 0; ii < locationKeyNamePair.length; ii++)
						{
							VATRateTypeField.appendItem(locationKeyNamePair[ii].getName(), locationKeyNamePair[ii]);
							 
						}
						VATRateTypeField.setEnabled(true);
						VATRateTypeField.addActionListener(this);
						ln.add(VATRateTypeField ); //13
						
						WNumberEditor SDRate = new WNumberEditor("SDRate", false, false,true, DisplayType.Amount, "");
						ln.add(SDRate ); //14
						SDRate.setReadWrite(true);
						
						Listbox TDSTypeField = new Listbox();
						TDSTypeField.setRows(1);
						TDSTypeField.setMold("select");
						TDSTypeField.setName("time");
						KeyNamePair[] timePair3 = null ;
						ArrayList<KeyNamePair> list3 = new ArrayList<KeyNamePair>();
						list3.add (new KeyNamePair(1, "TDS Including"));
						list3.add(new KeyNamePair(2, "TDS Excluding"));
						list3.add(new KeyNamePair(3, "TDS Exempted"));
				        KeyNamePair[] retValue3 = new KeyNamePair[list3.size()];
				        list3.toArray(retValue3);
				        timePair3=retValue3;
						for (int ii = 0; ii < timePair3.length; ii++)
						{
							TDSTypeField.appendItem(timePair3[ii].getName(), timePair3[ii]);							
						}						 
						ln.add(TDSTypeField ); //15																
						//
						
						RequisitionLineList.add(ln);

						System.out.println(RequisitionLineList);
					}
				}
				
				if(!isSelected) {
					FDialog.error(m_WindowNo, form, "Error", "Please select the line checkbox first. No Requisition line has been found/selected to add.");
					return;
				}
				
				
				// ======================
				display();
				avlproductsPanel();
				for (int i = 0; i < RequisitionLineList.size(); i++) {
					Vector ln = (Vector) RequisitionLineList.get(i);
					display_Line(ln, i + 1);
				}
				// addtotal();
				addtotal1();
				 
				
				
				Env.setContext(Env.getCtx(), form.getWindowNo(), "rlistvalue", rlistvalue);
				//PRSearch.actionRefresh();
				PRSearch.getComponent().setValue(null);
				M_Requisition_ID = 0;
				// shyamal
				RequisitionLineDetailsList.clear();
				displayRequisitionLineDetails();
				requisitionLineDetailsProductsPanel();
				for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
					Vector ln = (Vector) RequisitionLineDetailsList.get(i);
					displayRLD_Line(ln, i + 1);
				}
				
				
			}
		} else if (source == hideUpperPanelbtn) {
			if (ishidden == false) {
				ishidden = true;

				group_RequisitionlineDetail.setVisible(false);
				grpSelectProd.setStyle("height:48%; width:100%;  position:absolute;  overflow:auto;top:38%");// background:#F5FFFA;

				hideUpperPanelbtn.setLabel("View Requisition Line Details");

				hideUpperPanelbtn.setTop("34%");
				addButtonRLD.setTop("34%");
				summarybtn.setTop("34%");

			} else {
				ishidden = false;

				group_RequisitionlineDetail.setVisible(true);
				grpSelectProd.setStyle("height:21%; width:100%;  position:absolute;  overflow:auto;top:66%");// background:#F5FFFA;

				hideUpperPanelbtn.setLabel("Hide Requisition Line Details");

				hideUpperPanelbtn.setTop("62%");
				addButtonRLD.setTop("62%");
				summarybtn.setTop("62%");

			}
		} else if (source == summarybtn) {

			if (RequisitionLineList.size() > 0) {

				WPOSummaryFromPR poView = new WPOSummaryFromPR(m_WindowNo, RequisitionLineList, null);
				poView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
					public void onEvent(Event event) throws Exception {
					}
				});
			}
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (RequisitionLineList != null) {
				if (RequisitionLineList.size() > 0)
					PO__isCheck();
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
		} else {}
		
		enableOK();
	}

	private KeyNamePair[] getPriceList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "select M_PriceList_ID, name  from  M_PriceList where isSoPricelist='N' and isActive='Y' "
				+ "  and (AD_Org_ID=" + AD_Org_ID + " or AD_Org_ID=0)" + " and ad_client_id=" + AD_Client_ID;
		return DB.getKeyNamePairs(sql, true);
	}

	/*
	 * private void getRequisitionLine(int m_Requisition_ID) {
	 * 
	 * String sql =null;
	 * 
	 * sql=" select  ln.m_requisitionline_ID as Requisitionline_ID, " +
	 * " coalesce(ln.qty,0)  as ReqQty, " +
	 * " (SELECT coalesce(sum(oln.qtyordered),0) " +
	 * " from M_RequisitionLine  reql " +
	 * " join c_orderline oln  on(reql.m_requisitionline_id = oln.m_requisitionline_id or reql.c_orderline_id = oln.c_orderline_id)  "
	 * + " where reql.m_requisitionline_id =  ln.m_requisitionline_ID " +
	 * " and reql.AD_Client_ID="+AD_Client_ID+") as usedQty" +
	 * ",ln.M_Product_ID ,ln.priceactual " + " from m_requisitionline ln  " +
	 * " where ln.isActive ='Y'" + " and ln.m_requisition_ID = "+m_Requisition_ID;
	 * try { PreparedStatement pstmt = DB.prepareStatement(sql, null); ResultSet rs
	 * = pstmt.executeQuery(); while (rs.next()) { BigDecimal remainQty =
	 * rs.getBigDecimal(2).subtract(rs.getBigDecimal(3));
	 * if(remainQty.compareTo(Env.ZERO)>0) {
	 * 
	 * Vector line = new Vector(); line.add(rs.getInt(1));
	 * line.add(rs.getBigDecimal(2)); //reqQty line.add(rs.getBigDecimal(3));
	 * //UsedQty line.add(rs.getInt(4)); WNumberEditor POPrice = new
	 * WNumberEditor("POPrice", false, false,true, DisplayType.Amount, "");
	 * POPrice.setValue(rs.getBigDecimal(5)); POPrice.addValueChangeListener(this);
	 * line.add(POPrice); line.add(remainQty); POQty = new WNumberEditor("POQty",
	 * false, false,true, DisplayType.Quantity, ""); POQty.setValue(remainQty);
	 * POQty.addValueChangeListener(this); line.add(POQty); WNumberEditor POtPrice =
	 * new WNumberEditor("POtPrice", false, false,true, DisplayType.Amount, "");
	 * POtPrice.setValue(rs.getBigDecimal(5).multiply(remainQty));
	 * POtPrice.addValueChangeListener(this); line.add(POtPrice);
	 * 
	 * Listbox taxField = new Listbox(); taxField.setRows(1);
	 * taxField.setMold("select");
	 * 
	 * for (int i = 0; i < taxKeyNamePair.length; i++) {
	 * taxField.appendItem(taxKeyNamePair[i].getName(), taxKeyNamePair[i]); }
	 * line.add(taxField) ; WNumberEditor taxamtPrice = new
	 * WNumberEditor("taxamtPrice", false, false,true, DisplayType.Amount, "");
	 * taxamtPrice.setValue(Env.ZERO); taxamtPrice.addValueChangeListener(this);
	 * line.add(taxamtPrice); RequisitionLineList.add(line);
	 * RequisitionLineIDList.add(rs.getInt(1)); } } rs.close(); pstmt.close(); }
	 * catch (SQLException e) { log.log(Level.SEVERE, sql.toString(), e); }
	 * 
	 * }
	 */
	private void clearALL() {
		//orderDateField.setValue("");
		deliveryDateField.setValue("");
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();

		allProductPanel.getChildren().clear();
		numberBox.clear();
		taxlist.clear();
		m_selectionList.clear();
		bplLableList.clear();
		M_Requisition_ID = 0;
		M_PriceList_ID = 0;
		C_DocType_ID = 0;
		m_C_BPartner_ID = 0;
		m_warehouse_ID = 0;
		PRSearch.setValue(null);
		rlistvalue = "";
		M_Requisition_ID = 0;
		PRSearch.actionRefresh();
		wareHouseField.setValue(null);
		prvField.removeAllItems(); // prvField.setValue(null);
		bpartnerSearch.setValue(null);
		DocField.setValue(null);
		RequisitionIDList.clear();
		RequisitionLineIDList.clear();
		RequisitionLineList.clear();

		payTermField.setValue(null);
		T_POPaymentTerm_ID = 0;

		m_attachment = null;
		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		descriptiont.setValue("");

		C_PaymentTerm_ID = 0;
		ERPpayTermField.setValue(null);

		POdescriptiont.setValue("");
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

	private void avlproductsPanel() {
		selectLabel.setValue("Select");
		widthLabel.setValue("SL No");// Line No");
		materialCodeLabel.setValue("Code");
		SN.setValue("Name");
		uomLabel.setValue("UOM");
		storLabel.setValue("PR Qty");
		rcvQtyLabel.setValue("Purchased Qty");
		costLabel.setValue("Rate Per Unit");
		totalCostLabel.setValue("PO Qty");

		topRow = prows.newRow();
		topRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		topRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);
		selectLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(widthLabel, 1);
		widthLabel.setStyle("font-weight:bold");// ;color:blue");

		topRow.appendCellChild(materialCodeLabel, 2);
		materialCodeLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(SN, 3);
		SN.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(uomLabel, 1);
		uomLabel.setStyle("font-weight:bold;");// color:blue");

		Label bplable = new Label("Supplier");
		bplable.setStyle("font-weight:bold;");// color:blue");

		Label reqlable = new Label("Requisition");
		topRow.appendCellChild(reqlable, 2);
		reqlable.setStyle("font-weight:bold;");// color:blue");

		reqlable = new Label("Specification");
		topRow.appendCellChild(reqlable, 2);
		reqlable.setStyle("font-weight:bold;");// color:blue");

		reqlable = new Label("Date Required");
		topRow.appendCellChild(reqlable, 2);
		reqlable.setStyle("font-weight:bold;");// color:blue");

		// reqlable = new Label("Product Type");
		reqlable = new Label("Location");
		topRow.appendCellChild(reqlable, 2);
		reqlable.setStyle("font-weight:bold;");// color:blue");
		
		Label t = new Label("RfQ Line");
		t.setStyle("font-weight:bold;");// color:blue");
		topRow.appendCellChild(t, 2);
		
		Label vatratelable = new Label("VAT Rate(%)");
		vatratelable.setStyle("font-weight:bold;");// color:blue");

		Label totlable = new Label("Total");
		totlable.setStyle("font-weight:bold;");// color:blue");

		Label vatamtlable = new Label("VAT");
		vatamtlable.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(storLabel, 1);
		storLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(rcvQtyLabel, 1);
		rcvQtyLabel.setStyle("font-weight:bold;");// color:blue");

		topRow.appendCellChild(totalCostLabel, 1);
		totalCostLabel.setStyle("font-weight:bold;");// color:blue");

		Label pricelable = new Label("PO Rate"); // Unit Price
		topRow.appendCellChild(pricelable, 1);
		pricelable.setStyle("font-weight:bold;");// color:blue");

		reqlable = new Label("VAT"); // Tax
		//topRow.appendCellChild(reqlable, 1);
		reqlable.setStyle("font-weight:bold;");// color:blue");

		reqlable = new Label("Tax Amount");
		//topRow.appendCellChild(reqlable, 1);
		reqlable.setStyle("font-weight:bold;");// color:blue");
		
		t=new Label("VDS Type");
		t.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(t,1);
		
		t=new Label("Is TariffRate");
		t.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(t,1);
		
		t=new Label("VAT Rate");
		t.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(t,1);
		
		t=new Label("SD Rate");
		t.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(t,1);
		
		t=new Label("TDS Type");
		t.setStyle("font-weight:bold;color:blue");
		topRow.appendCellChild(t,1);

		Label gtlable = new Label("Line Total");
		topRow.appendCellChild(gtlable, 1);
		gtlable.setStyle("font-weight:bold;");// color:blue");
	}

	private void display() {
		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		Caption title1 = new Caption("PO Line Details");
		title1.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title1);

		allProductPanel.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:70%; width:99%;  position:absolute;  overflow:auto");
		grpSelectProd.appendChild(allProductPanel);

		m_selectionList.clear();
		numberBox.clear();
		taxlist.clear();

		rateBoxList.clear();
		VatValueBoxList.clear();

		bplLableList.clear();

		m_descriptionList.clear();
		m_daterequiredList.clear();
	}

	private void display_Line(Vector line, int ln) {
		topRow = prows.newRow();
		if (ln % 2 == 0)
			topRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			topRow.setStyle("border-width:0.1px;background: #F5F5F5");

		int M_Requisition_Line_ID = (Integer) line.get(0);
		MRequisitionLineExt reqln = new MRequisitionLineExt(Env.getCtx(), M_Requisition_Line_ID, null);
		MRequisitionExt req = new MRequisitionExt(Env.getCtx(), reqln.getM_Requisition_ID(), null);

		BigDecimal ReqQty = (BigDecimal) line.get(1);
		BigDecimal usedQty = (BigDecimal) line.get(2);
		int M_Product_ID = (Integer) line.get(3);
		WNumberEditor pfield = (WNumberEditor) line.get(4);
		BigDecimal price = (BigDecimal) pfield.getValue();
		BigDecimal remainQty = (BigDecimal) line.get(5);
		WNumberEditor qtyfield = (WNumberEditor) line.get(6);
		WNumberEditor tfield = (WNumberEditor) line.get(7);
		WNumberEditor tamtfield = (WNumberEditor) line.get(9);
		
		Listbox rfqLineField = (Listbox) line.get(10);
		//
		Listbox VDSTypeField = (Listbox) line.get(11);
		Listbox TariffRateTypeField = (Listbox) line.get(12);
		Listbox VATRateTypeField = (Listbox) line.get(13);
		WNumberEditor SDRate = (WNumberEditor) line.get(14);  
		Listbox TDSTypeField = (Listbox) line.get(15);
		
		//

		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);

		Checkbox cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.setSelected(false);
		m_selectionList.add(cb);
		topRow.appendCellChild(cb, 1);

		topRow.appendCellChild(new Label("" + ln), 1); // ln*10

		topRow.appendCellChild(new Label(mp.getValue()), 2);

		topRow.appendCellChild(new Label(mp.getName()), 3);

		topRow.appendCellChild(new Label("" + mp.getC_UOM().getName()), 1);

		Label bpLable = new Label();
		if (reqln.getC_BPartner_ID() > 0) {
			bpLable.setValue(reqln.getC_BPartner().getName());
		} else if (m_C_BPartner_ID > 0) {
			MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);
			bpLable.setValue(bp.getName());
		} else {
			bpLable.setValue("");
		}
		bplLableList.add(bpLable);

		topRow.appendCellChild(new Label("" + reqln.getM_Requisition().getDocumentNo()), 2);

		// ==========================
		Textbox LinedesccBox = new Textbox();
		LinedesccBox.setMultiline(true);
		m_descriptionList.add(LinedesccBox);
		topRow.appendCellChild(LinedesccBox, 2);
		ZKUpdateUtil.setWidth(LinedesccBox, "100%");
		if (reqln.getDescription() != null) {
			LinedesccBox.setValue(reqln.getDescription());
		}

		WDateEditor dateDlvr = new WDateEditor();
		topRow.appendCellChild(dateDlvr.getComponent(), 2);
		ZKUpdateUtil.setWidth(dateDlvr.getComponent(), "100%");
		m_daterequiredList.add(dateDlvr);

		String type = "";
		String mty = mp.getProductType();

		if (mty.equals("A")) {
			type = "Asset";
		} else if (mty.equals("E")) {
			type = "ExpenseType";
		} else if (mty.equals("I")) {
			type = "Item";
		} else if (mty.equals("O")) {
			type = "Online";
		} else if (mty.equals("R")) {
			type = "Resource";
		} else if (mty.equals("S")) {
			type = "Service";
		} else {

		}
		Label t = new Label(type);

		t = new Label(req.getUser2().getName());
		topRow.appendCellChild(t, 2);
		// ===================
		
		topRow.appendCellChild(rfqLineField, 2);
		ZKUpdateUtil.setWidth(rfqLineField, "100%");
		
		String aa = "";
		aa = df.format(ReqQty);
		t = new Label("" + aa);
		topRow.appendCellChild(t.rightAlign(), 1);

		aa = df.format(usedQty);
		t = new Label("" + aa);
		topRow.appendCellChild(t.rightAlign(), 1);

		topRow.appendCellChild(qtyfield.getComponent(), 1);
		qtyfield.addValueChangeListener(this);

		aa = df.format(price);
		t = new Label("" + aa);
		topRow.appendCellChild(pfield.getComponent(), 1);
		pfield.addValueChangeListener(this);

		Listbox taxField = (Listbox) line.get(8);
		//topRow.appendCellChild(taxField, 1);
		taxField.addEventListener(Events.ON_SELECT, this);
		taxlist.add(taxField);
		ZKUpdateUtil.setWidth(taxField, "100%");

		//topRow.appendCellChild(tamtfield.getComponent(), 1);
		tamtfield.setReadWrite(false);

		//					
		topRow.appendCellChild(VDSTypeField,1);
		
		topRow.appendCellChild(TariffRateTypeField,1);
				 
		topRow.appendCellChild(VATRateTypeField,1);
		
 		//SDRate.addValueChangeListener(this);
		topRow.appendCellChild(SDRate.getComponent(),1);
		SDRate.setReadWrite(true);
						 
		topRow.appendCellChild(TDSTypeField,1);
								
	    //
		topRow.appendCellChild(tfield.getComponent(), 1);
		tfield.setReadWrite(false);

		numberBox.add(qtyfield);
		
		RequisitionLineIDList.add(M_Requisition_Line_ID);
	}

	int p_t_inout_ID = 0;
	Grid parameterLayout2;
	Grid parameterLayout3;
	String T_InOutDocumentNo = "";
	Boolean iscommit = true;

	HashMap saveData = new HashMap();

	// ========================= Complete Part ==============================
	private void PO__isCheck() {
		try {
			
			if (m_warehouse_ID <= 0) {

				FDialog.error(m_WindowNo, form, "Error", " Select Warehouse");
				isEntered = false;
				return;
			}
			if (C_DocType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Select PO Type");
				isEntered = false;
				return;
			}
			Timestamp DateTrx = (Timestamp) orderDateField.getValue();
			if (DateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", " Date Ordered not found");
				isEntered = false;
				return;
			}
			Timestamp DatePromise = (Timestamp) deliveryDateField.getValue();
			if (DatePromise == null) {
				FDialog.error(m_WindowNo, form, "Error", " Delivery Date not found");
				isEntered = false;
				return;
			}
			if(M_PriceList_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " 	Price List not found");
				isEntered = false;
				return;
			}
			
			if (m_C_BPartner_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Select Supplier");
				isEntered = false;
				return;
			}
			String isPeriodOpen = isPeriodOpen(DateTrx);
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
				FDialog.error(m_WindowNo, form, "Error", "No Line selected.");
				return;
			}

			String productName = "";
			MProduct product1 = null;
			String givenMovementList_msg = givenMovementList_msg = "<b><font size=3>Confirm Purchase order</font></b>";

			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='2'>" + "<tr>"
					+ "<td BGCOLOR='#33ccff'><font size=3>SL</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Code</font></td>"
					+ "<td BGCOLOR='#33ccff'  colspan='3' ><font size=3>Product</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>UOM</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>PR Qty</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Unit Price</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>PO Qty</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Total Value</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>VAT</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Total</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Delivery Date</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=3>Location</font></td>" + "</tr>";

			int cnt = 1;

			saveData.clear();

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (!isSelectionSelected(m_selectionList.get(i))) {
					continue;
				}
				Vector line = (Vector) RequisitionLineList.get(i);
				int M_Requisition_Line_ID = (Integer) line.get(0);
				MRequisitionLineExt rl = new MRequisitionLineExt(Env.getCtx(), M_Requisition_Line_ID, get_TrxName());
				MRequisitionExt req = new MRequisitionExt(Env.getCtx(), rl.getM_Requisition_ID(), get_TrxName());

				BigDecimal ReqQty = (BigDecimal) line.get(1);
				BigDecimal usedQty = (BigDecimal) line.get(2);
				int M_Product_ID = (Integer) line.get(3);
				WNumberEditor pfield = (WNumberEditor) line.get(4);
				BigDecimal price = (BigDecimal) pfield.getValue();
				WNumberEditor qtyfield = (WNumberEditor) line.get(6);
				MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
				productName = mp.getName();
				usedQty = getremainQty(M_Requisition_Line_ID);
				BigDecimal remainQty = Env.ZERO;
				if (usedQty != null) {
					remainQty = ReqQty.subtract(usedQty);
				}
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				BigDecimal movementQty = (BigDecimal) movQty.getValue();

				if (movementQty == null) {
					FDialog.error(m_WindowNo, form, "Error", "Please give the received quantity");
					isEntered = false;
					return;
				} else {
					if (movementQty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Received qty can not be less than/equal Zero .["
								+ mp.getName() + "-" + mp.getValue() + "" + "]");
						isEntered = false;
						return;
					}
					if (movementQty.compareTo(remainQty) == 1) {
						/*
						 * FDialog.error(m_WindowNo,form,"Error",
						 * "Received qty can not be greater than RemainQty .["+ mp.getName() + "-"+
						 * mp.getValue() + "" + "]"); isEntered = false; return;
						 */
					}
				}

//				if (rl.getC_Activity_ID() <= 0) {
//
//					FDialog.error(m_WindowNo, form, "Error",
//							"Segment not found .[" + mp.getName() + "-" + mp.getValue() + "" + "]");
//					isEntered = false;
//					return;
//				}

//				if (rl.getUser1_ID() <= 0) {
//
//					FDialog.error(m_WindowNo, form, "Error",
//							"Function not found .[" + mp.getName() + "-" + mp.getValue() + "" + "]");
//					isEntered = false;
//					return;
//				}

				BigDecimal tval = Env.ZERO;
				BigDecimal vtamt = Env.ZERO;
				BigDecimal totalamt = Env.ZERO;

				WNumberEditor tfield = (WNumberEditor) line.get(7);
				if (tfield.getValue() != null) {
					tval = (BigDecimal) tfield.getValue();
				}

				WNumberEditor tamtfield = (WNumberEditor) line.get(9);
				if (tamtfield.getValue() != null) {
					vtamt = (BigDecimal) tamtfield.getValue();
				}

				totalamt = movementQty.multiply(price);

				SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
				WDateEditor datef = (WDateEditor) m_daterequiredList.get(i);
				Timestamp datereq = null;
				String reqDate = "";
				if (datef.getValue() != null) {
					datereq = (Timestamp) datef.getValue();
					reqDate = dateFormat.format(datereq);
				}

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=2>"
						+ cnt + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=2>" + mp.getValue() + "</font></td>"
						+ "<td BGCOLOR='#87AFC7' colspan='3' ><font size=2>" + mp.getName() + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + mp.getC_UOM().getName() + "</font></td>"
						+ "<td BGCOLOR='#87AFC7' ><font size=2>" + ReqQty + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + df.format(price) + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + movementQty.setScale(2, BigDecimal.ROUND_HALF_UP)
						+ "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=2>" + df.format(totalamt) + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + df.format(vtamt) + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + df.format(tval) + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + reqDate + "</font></td>"
						+ "<td BGCOLOR='#87AFC7'><font size=2>" + req.getUser2().getName() + "</font></td>" + "</tr>";

				cnt++;

				// =====================location wise data
				// MRequisitionExt req = new MRequisitionExt(Env.getCtx(),
				// rl.getM_Requisition_ID(), null);
				int location_ID = req.getUser2_ID();

				Textbox descr = (Textbox) m_descriptionList.get(i);

				line.add(descr);
				line.add(datef);

				if (saveData.containsKey(location_ID)) {

					ArrayList data = (ArrayList) saveData.get(location_ID);
					data.add(line);
					saveData.put(location_ID, data);

				} else {

					ArrayList data = new ArrayList();
					data.add(line);
					saveData.put(location_ID, data);
				}

				// end
			}

			System.out.println("Savelist : " + saveData);

			givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
					+ "<td BGCOLOR='#33ccff' colspan='11' style='text-align:right' ><font size=2>Grand Total</font></td>"
					+ "<td BGCOLOR='#33ccff'  ><font size=2>" + TotalAmtField.getValue() + "</font></td>"
					+ "<td BGCOLOR='#33ccff' colspan='2' ><font size=2> </font></td>"
					// + "<td BGCOLOR='#33ccff' ><font size=2> </font></td>"
					+ "</tr>";

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

	
			int AD_Process_ID = getAD_Process_ID();
			int AD_Workflow_ID = getAD_WorkFlow_ID();
			if (AD_Process_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_Purchase_Order");
				return;
			}
			if (AD_Workflow_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_Purchase_Order");
				return;
			}
			int supervisor_ID = getSupervisor_ID(Env.ZERO, login_user_ID, C_DocType_ID);
			if (supervisor_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Supervisor Found For Approval.");
				return;
			}
			boolean isApproved = false;
			MUser user = new MUser(Env.getCtx(), supervisor_ID, null);
			MRole[] roles = getRoles(supervisor_ID);
			for (int i = 0; i < roles.length; i++) {
				MRole role = roles[i];

				BigDecimal roleAmt = role.getAmtApproval();
				if (roleAmt.compareTo(Env.ZERO) == 1) {
					isApproved = true;
					break;
				}
			}
			if (isApproved == false) {
				FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found for supervisor");
				return;
			}
			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							complete_PO_save();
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

	private int getSupervisor_ID(BigDecimal totalAt, int AD_User_ID, int c_doctype_id) {
		int supervisor_ID = 0;
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor " + " WHERE AD_User_ID= " + AD_User_ID
				+ " AND C_Doctype_ID=" + c_doctype_id;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return supervisor_ID;
	}

	private BigDecimal getremainQty(int m_Requisition_Line_ID) {
		BigDecimal qty = Env.ZERO;
		String sql = null;
		sql = " SELECT coalesce(sum(oln.qtyordered),0) " + " from M_RequisitionLine  reql "
				+ " join c_orderline oln  on(reql.m_requisitionline_id = oln.m_requisitionline_id or reql.c_orderline_id = oln.c_orderline_id)  "
				+ " where reql.m_requisitionline_id = " + m_Requisition_Line_ID + " and reql.AD_Client_ID="
				+ AD_Client_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	}

	int m_Warehouse_ID = 0;// --Ayesha for login warehouse

	private void complete_PO_save() {
		Timestamp DateTrx = (Timestamp) orderDateField.getValue();
		if (DateTrx == null) {
			FDialog.error(m_WindowNo, form, "Error", "  Date ordered not found");
			isEntered = false;
			return;
		}
		Timestamp DatePromised = (Timestamp) deliveryDateField.getValue();
		if (DatePromised == null) {
			FDialog.error(m_WindowNo, form, "Error", "  Date Promised not found");
			isEntered = false;
			return;
		}
		String isPeriodOpen = isPeriodOpen(DateTrx);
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
			FDialog.error(m_WindowNo, form, "Error", "No line selected");
			return;
		}
		boolean isPOCreated = false;
 		iscommit = true;
		info = "";
		boolean isSOTrx = false;

		String poMsg = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);

				// ============================Location wise PO ====
				String description = descriptiont.getValue();

				Set entrie = saveData.entrySet();
				Iterator it1 = entrie.iterator();

				while (it1.hasNext() && iscommit) {

					Map.Entry entry1 = (Map.Entry) it1.next();
					int Location_ID = (Integer) entry1.getKey();
					ArrayList RequisitionLineList = (ArrayList) entry1.getValue();

					boolean isOrderCreated = false;
					MOrderExt order = null;
					record_ID = 0;

					if (!isOrderCreated) {

						order = new MOrderExt(Env.getCtx(), 0, get_TrxName());
						order.setDateAcct(DateTrx);
						order.setDateOrdered(DateTrx);
						order.setDatePromised(DatePromised);

						order.setBPartner(bp);
						order.setM_PriceList_ID(M_PriceList_ID);
						order.setC_DocTypeTarget_ID(C_DocType_ID);
						order.setC_DocType_ID(C_DocType_ID);
						order.setM_Warehouse_ID(m_warehouse_ID);
						order.setIsSOTrx(isSOTrx);
						order.setUser2_ID(Location_ID);

						order.setAD_User_ID(login_user_ID);
						order.setSalesRep_ID(login_user_ID);

						if (POdescriptiont.getValue() != null) {
							order.setDescription(POdescriptiont.getValue());
						}
						if (C_PaymentTerm_ID > 0) {
							order.setC_PaymentTerm_ID(C_PaymentTerm_ID);
						}

						if (T_POPaymentTerm_ID > 0) {
							X_T_POPaymentTerm paytem = new X_T_POPaymentTerm(Env.getCtx(), T_POPaymentTerm_ID,
									get_TrxName());
							order.setT_POPaymentTerm_ID(T_POPaymentTerm_ID);
							if (description != null && description.length() > 0) {
								order.setpaymentTerm_Description(description);
							} else {
								order.setpaymentTerm_Description(paytem.getDescription());
							}
						}
						
						if(supplier_status != null)
							order.setSupplier_Status(supplier_status);
						
						//
						if (!order.save()) {
							iscommit = false;
							info = info + " Purchase Order not saved ." + order.getProcessMsg();
						} else {
							isOrderCreated = true;

						}

					}

					BigDecimal grandtotal = Env.ZERO;
					BigDecimal totalLines = Env.ZERO;

					int line = 0;

					for (int i = 0; i < RequisitionLineList.size() && iscommit && isOrderCreated; i++) {
						Vector ln = (Vector) RequisitionLineList.get(i);

						int M_RequisitionLine_ID = (Integer) ln.get(0);
						MRequisitionLineExt rl = new MRequisitionLineExt(Env.getCtx(), M_RequisitionLine_ID,
								get_TrxName());

						BigDecimal ReqQty = (BigDecimal) ln.get(1);
						BigDecimal usedQty = (BigDecimal) ln.get(2);
						int M_Product_ID = (Integer) ln.get(3);
						WNumberEditor pfield = (WNumberEditor) ln.get(4);
						BigDecimal price = (BigDecimal) pfield.getValue();
						BigDecimal remainQty = (BigDecimal) ln.get(5);
						WNumberEditor qtyfield = (WNumberEditor) ln.get(6);
						MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
						// WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
						BigDecimal movementQty = (BigDecimal) qtyfield.getValue();
						Listbox taxField = (Listbox) ln.get(8);
						ListItem listitem = taxField.getSelectedItem();
						int tax_ID = 0;
						Object morderFieldvalue = null;
						KeyNamePair morderFieldKeyNamePair = null;
						if (listitem != null) {
							morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
							morderFieldvalue = morderFieldKeyNamePair.getKey();
							tax_ID = Integer.valueOf(morderFieldvalue + "").intValue();
						}
								
						String descLine = "";
						Textbox descr = (Textbox) ln.get(16);
						if (descr.getValue() != null)
							descLine = descr.getValue();

						WDateEditor datef = (WDateEditor) ln.get(17);
						Timestamp datereq = null;
						if (datef.getValue() != null)
							datereq = (Timestamp) datef.getValue();

						line = line + 10;

						MOrderLineExt oln = new MOrderLineExt(order);
						oln.setM_Product_ID(M_Product_ID);
						oln.setQty(movementQty);
						oln.setPrice(price);
						oln.setC_UOM_ID(mp.getC_UOM_ID());
						oln.setM_RequisitionLine_ID(M_RequisitionLine_ID);
						oln.setLine(line);
						//oln.setC_Activity_ID(rl.getC_Activity_ID());
						oln.setUser2_ID(rl.getUser2_ID());
						//oln.setUser1_ID(rl.getUser1_ID());

						oln.setDescription(descLine);
						oln.setDatePromised(datereq);

						if (tax_ID > 0) {
							oln.setC_Tax_ID(tax_ID);
						}
						
						//
						Listbox rfqLineField = (Listbox) ln.get(10);
						ListItem rfqLinelistitem = rfqLineField.getSelectedItem();
						int rfQLine_ID = 0;
						morderFieldvalue = null;
						morderFieldKeyNamePair = null;
						if (listitem != null) {
							morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
							morderFieldvalue = morderFieldKeyNamePair.getKey();
							rfQLine_ID = Integer.valueOf(morderFieldvalue + "").intValue();
						}
						
						if(rfQLine_ID > 0) {
							oln.setC_RfQLine_ID(rfQLine_ID);
						}
						
						//
						Listbox VDSTypeField = (Listbox) ln.get(11);
						ListItem VDSTypelistitem = VDSTypeField.getSelectedItem();
 						Object VDSTypeFieldvalue =null;
						KeyNamePair VDSTypeFieldKeyNamePair = null;
						String VDSType=null; 
						if (listitem != null)
						{
							VDSTypeFieldKeyNamePair = (KeyNamePair)VDSTypelistitem.getValue();
							VDSTypeFieldvalue= VDSTypeFieldKeyNamePair.getName();
							VDSType = String.valueOf( VDSTypeFieldvalue+"");
						}					
						
						Listbox TariffRateTypeField = (Listbox) ln.get(12);
						ListItem TariffRateTypeitem = TariffRateTypeField.getSelectedItem();
						Object TariffRateFieldvalue =null;
						KeyNamePair TariffRateFieldKeyNamePair = null;
						String TariffRateType=null; 
						if (TariffRateTypeitem != null)
						{
							TariffRateFieldKeyNamePair = (KeyNamePair)TariffRateTypeitem.getValue();
							TariffRateFieldvalue= TariffRateFieldKeyNamePair.getName();
							TariffRateType = String.valueOf( TariffRateFieldvalue+"");
						}						
						
						Listbox VATRateTypeField = (Listbox) ln.get(13);
						ListItem VATRateTypeitem = VATRateTypeField.getSelectedItem();
						Object VATRateFieldvalue =null;
						KeyNamePair VATRateFieldKeyNamePair = null;
						String VATRateType=null; 
						if (VATRateTypeitem != null)
						{
							VATRateFieldKeyNamePair = (KeyNamePair)VATRateTypeitem.getValue();
							VATRateFieldvalue= VATRateFieldKeyNamePair.getName();
							VATRateType = String.valueOf( VATRateFieldvalue+"");
						}
						
						WNumberEditor SDRateField = (WNumberEditor) ln.get(14);  
 						BigDecimal SDRate = (BigDecimal) SDRateField.getValue();
						
 						Listbox TDSTypeField = (Listbox) ln.get(15);
						ListItem TDSTypeitem = TDSTypeField.getSelectedItem();
						Object TDSFieldvalue =null;
						KeyNamePair TDSFieldKeyNamePair = null;
						String TDSType=null; 
						if (TDSTypeitem != null)
						{
							TDSFieldKeyNamePair = (KeyNamePair)TDSTypeitem.getValue();
							TDSFieldvalue= TDSFieldKeyNamePair.getName();
							TDSType = String.valueOf( TDSFieldvalue+"");
						}
						
						if(VDSType!=null) {
							if(VDSType.compareTo("VDS Including")==0) {
								oln.setVDSIncluding(true);
							}
							if(VDSType.compareTo("VDS Excluding")==0) {
								oln.setVDSexcluding(true);
							}
							if(VDSType.compareTo("VDS Exempted")==0) {
								oln.setVDSexempted(true);
							}
						}
						if(TDSType!=null) {
							if(TDSType.compareTo("TDS Including")==0) {
								oln.setTDSIncluding(true);
							}
							if(TDSType.compareTo("TDS Excluding")==0) {
								oln.setTDSexcluding(true);
							}
							if(TDSType.compareTo("TDS Exempted")==0) {
								oln.setTDSexempted(true);
							}
						}
						if(TariffRateType!=null) {
							if(TariffRateType.compareTo("Yes")==0) {
								oln.setIsTariffRate(true);
							}
						}
						if(VATRateType!=null && VATRateType.length()>0) {
							oln.setVATRate(VATRateType);
						}
						else {
							oln.setVATRate(null);
						}
						
						oln.setSupplementaryDuty(SDRate);				
						//
						
						try {
							if (!oln.save()) {
								iscommit = false;
								info = info + " Purchase Order line not saved ." + oln.getProcessMsg();
								
								 String msg = "" + CLogger.retrieveError().getName();
								 info = info + "<br><font color=red> @ERROR@ <br>" + msg + "</font>" + "\n";
								    
							} else {

								WNumberEditor tfield = (WNumberEditor) ln.get(7);
								BigDecimal tamt = (BigDecimal) tfield.getValue();
								grandtotal = grandtotal.add(tamt);

								totalLines = movementQty.multiply(price).setScale(2, BigDecimal.ROUND_HALF_EVEN);
							}
						}catch (Exception e) {
							info = info + " Purchase Order line not saved ." + e.getMessage();
						}
						
					}

					// =============complete PO
					if (iscommit) {

						if (m_attachment != null) {

							MAttachmentEntry[] entries = m_attachment.getEntries();
							MAttachment m_attachment1 = new MAttachment(Env.getCtx(), MOrder.Table_ID, order.get_ID(),
									get_TrxName()); // 702==M_requisition
							for (int i = 0; i < entries.length; i++) {
								MAttachmentEntry entry = entries[i];
								m_attachment1.addEntry(entry);
							}
							if (!m_attachment1.save()) {
								iscommit = false;
								info = "Error :Attachment Not Saved";
							} else {
							}

							m_attachment = null;

						}

						if (iscommit == true) {
							order.setDocAction(MOrder.DOCACTION_Complete);
							int AD_Process_ID = getAD_Process_ID();
							int AD_Workflow_ID = getAD_WorkFlow_ID();
							MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());
							ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(),
									order.get_ID());
							MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());
							boolean processed = mprocess.startWork();
							System.out.println("test--" + mprocess.getState());
							if (processed == false) {
								info = info + "<br><font color=red> @ERROR@ Order No : " + order.getDocumentNo()
										+ " can not be completed.</font>";
								iscommit = false;
							} else {
								if (!order.save()) {
									iscommit = false;
									info = info + "<br><font color=red> @ERROR@ Order No : " + order.getDocumentNo()
											+ " can not be updated.</font>" + "\n" + order.getProcessMsg();
								} else {
									record_ID = order.get_ID();

									if (poMsg != null && poMsg.length() > 2) {
										poMsg = poMsg + " , " + order.getDocumentNo();
									} else {
										poMsg = " \nPO No \n" + order.getDocumentNo();
									}

									// ============================ PO Summary Line ====
//									if (iscommit && bpsummary_ID > 0) {
//
//										X_T_BPPOLine summaryLine = new X_T_BPPOLine(Env.getCtx(), 0, get_TrxName());
//										summaryLine.setT_BPPOHeader_ID(bpsummary_ID);
//										summaryLine.setC_Order_ID(order.get_ID());
//										summaryLine.setDateOrdered(order.getDateOrdered());
//										summaryLine.setGrandTotal(grandtotal);
//										summaryLine.setTotalLines(totalLines);
//
//										if (!summaryLine.save()) {
//											iscommit = false;
//											info = info + " PO Summary not saved . \n BP: " + bp.getName();
//										}
//									}
									// end
								}
							}
						}
					}
					// end
				}

				if (iscommit == true) {
					// trx.getConnection().commit();
					trx.commit();

					String in = "";
					in = "<br><font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana></n>";
					try {
						FDialog.ask(m_WindowNo, form, "PO Saved. " + info + in + poMsg, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									printReport(record_ID, "Purchase Order Print Format");
								}
								record_ID = 0;
								isSave = true;
								// FDialog.info(m_WindowNo, form, "Message", "PO Saved. "+info);
								clearALL();
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
				} else {
					System.out.println("T_InOut is not Created ");
					isSave = false;
					try {
						// trx.getConnection().rollback(sp1);
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "Message", info);
				}
			} else { // Transaction is not active
				try {
					// trx.getConnection().rollback(sp1);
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
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>"
						+ e.getMessage();

				FDialog.info(m_WindowNo, form, info);
				System.out.println("Role backed ");
			
		} finally {
			if (trx != null)
				trx.close();
		}
	}

	private void sendemail() {

		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ArrayList userList = new ArrayList();

		int user_id = 0;
		String sql = " select usr.emailto_ID " + " from t_userassignmentproduction usr "
				+ " join t_requesttype req on(usr.t_requesttype_ID = req.t_requesttype_ID) "
				+ " where req.requestlist ='MRNQA' and usr.emailto_ID>0 " + "  and usr.isActive ='Y'   ";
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

		for (int i = 0; i < userList.size(); i++) {
			int mail_user_To_ID = (Integer) userList.get(i);
			MUser to = new MUser(Env.getCtx(), mail_user_To_ID, get_TrxName());
			if (to.isNotificationEMail()) {
				MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, get_TrxName());
				String subject = "Material Receive Waiting for QA";
				String message = emailMsg;
				message = message + "<br>\n-----\n";
				String tomail = to.getEMail();
				boolean isSendEmail = client.sendEMailWithHtml(tomail, subject, message, null, true);
			}
		}
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(String documentno) {
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Material Receive Item' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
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
			para.setP_String(documentno);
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
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		trx1.commit();
		trx1.close();
		return true;
	} // init

	private int getLocatorTo(int warehouse_id) {
		int locatorTo_ID = 0;
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "select m_locator_id from m_locator where isactive='Y'and m_warehouse_id=" + warehouse_id
				+ " AND AD_Client_ID=" + AD_Client_ID;
		System.out.println(sql);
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
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();
		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) ) {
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
		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(allSelectField));

				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				movQty.setReadWrite(isSelectionSelected(allSelectField));

				Vector line = (Vector) RequisitionLineList.get(i);
				WNumberEditor pfield = (WNumberEditor) line.get(4);
				pfield.setReadWrite(isSelectionSelected(allSelectField));
			}
			if (allSelectField.isSelected()) {
				addtotal();
			} else {
				TotalAmtField.setValue(df.format(Env.ZERO));
			}
			addtotal();
		}
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				movQty.setReadWrite(selected);
				Vector line = (Vector) RequisitionLineList.get(i);
				WNumberEditor pfield = (WNumberEditor) line.get(4);
				pfield.setReadWrite(selected);
				addtotal();
				return;
			}
			addtotal();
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
		if (((String) name).equals("qty_3")) {
		} else if (((String) name).equals("AD_Org_ID")) {
			if (value == null) {
				AD_Org_ID = 0;
			} else {
				AD_Org_ID = ((Integer) value).intValue();
			}
			m_warehouse_ID = 0;
			KeyNamePair[] wareHouseKeyNamePair = getWareHouses(AD_Org_ID);
			wareHouseField.removeAllItems();
			for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
				wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			}
			Env.setContext(Env.getCtx(), form.getWindowNo(), "org_ID", AD_Org_ID);
			PRSearch.actionRefresh();
			M_Requisition_ID = 0;
			display();
		} else if (name.equals("POPrice")) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Vector line = (Vector) RequisitionLineList.get(i);
				WNumberEditor pfield = (WNumberEditor) line.get(4);
				if (source == pfield) {
					BigDecimal price = (BigDecimal) pfield.getValue();
					int M_Requisition_Line_ID = (Integer) line.get(0);
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal movementQty = (BigDecimal) movQty.getValue();
					WNumberEditor tfield = (WNumberEditor) line.get(7);
					Listbox taxField = (Listbox) line.get(8);
					ListItem listitem = taxField.getSelectedItem();
					int tax_ID = 0;
					Object morderFieldvalue = null;
					KeyNamePair morderFieldKeyNamePair = null;
					if (listitem != null) {
						morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
						morderFieldvalue = morderFieldKeyNamePair.getKey();
						tax_ID = Integer.valueOf(morderFieldvalue + "").intValue();
					}
					BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
					BigDecimal persent = new BigDecimal(100);
					persent = dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
					BigDecimal tvat = Env.ZERO;
					BigDecimal newup = movementQty.multiply(price);
					if (dbvatfromproduct != null) {
						tvat = newup.multiply(persent);
						tvat = tvat.setScale(2, RoundingMode.HALF_UP);
					}
					tfield.setValue(newup.add(tvat));
					WNumberEditor tamtfield = (WNumberEditor) line.get(9);
					tamtfield.setValue(tvat);
				}
			}
			addtotal();
		} else if (name.equals("POtPrice")) {
		} else if (name.equals("POQty")) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Vector line = (Vector) RequisitionLineList.get(i);
				WNumberEditor qtyfield = (WNumberEditor) line.get(6);
				if (source == qtyfield) {
					WNumberEditor pfield = (WNumberEditor) line.get(4);
					BigDecimal price = (BigDecimal) pfield.getValue();
					int M_Requisition_Line_ID = (Integer) line.get(0);
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal movementQty = (BigDecimal) movQty.getValue();
					WNumberEditor tfield = (WNumberEditor) line.get(7);
					Listbox taxField = (Listbox) line.get(8);
					ListItem listitem = taxField.getSelectedItem();
					int tax_ID = 0;
					Object morderFieldvalue = null;
					KeyNamePair morderFieldKeyNamePair = null;
					if (listitem != null) {
						morderFieldKeyNamePair = (KeyNamePair) listitem.getValue();
						morderFieldvalue = morderFieldKeyNamePair.getKey();
						tax_ID = Integer.valueOf(morderFieldvalue + "").intValue();
					}
					BigDecimal dbvatfromproduct = getTaxRate(tax_ID);
					BigDecimal persent = new BigDecimal(100);
					persent = dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
					BigDecimal tvat = Env.ZERO;
					BigDecimal newup = movementQty.multiply(price);
					if (dbvatfromproduct != null) {
						tvat = newup.multiply(persent);
						tvat = tvat.setScale(2, RoundingMode.HALF_UP);
					}
					tfield.setValue(newup.add(tvat));
					WNumberEditor tamtfield = (WNumberEditor) line.get(9);
					tamtfield.setValue(tvat);
				}
			}
			addtotal();
		} else if (name.equals("C_BPartner_ID")) {
			if (value != null) {
				bpartnerSearch.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();
			} else {
				bpartnerSearch.setValue(value);
				m_C_BPartner_ID = 0;
			}
			if (m_C_BPartner_ID > 0) {
				for (int i = 0; i < bplLableList.size(); i++) {
					MBPartner bp = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);
					Label bplable = (Label) bplLableList.get(i);
					bplable.setValue(bp.getName());
				}
			}
		} else if (((String) name).equals("M_Requisition_ID")) {

			allSelectFieldRLD.setSelected(false);

			if (value != null) {
				M_Requisition_ID = ((Integer) value).intValue();
				
				/*
				if (RequisitionIDList.contains(M_Requisition_ID)) {
					FDialog.error(m_WindowNo, form, "Error", "Requision Already Entered ");
					return;
				} else {
					RequisitionIDList.add(M_Requisition_ID);
				}
				*/
				
				// shyamal
				getRequisitionLineDetails(M_Requisition_ID);
				displayRequisitionLineDetails();
				requisitionLineDetailsProductsPanel();
				for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
					Vector ln = (Vector) RequisitionLineDetailsList.get(i);
					displayRLD_Line(ln, i + 1);
				}
				//
				if (M_Requisition_ID > 0) {
					MRequisition req = new MRequisition(Env.getCtx(), M_Requisition_ID, null);
					if (M_PriceList_ID <= 0) {
						M_PriceList_ID = req.getM_PriceList_ID();
					}
					
					//
					int rec_ID = 0;
					if(req.getC_DocType().getName().toLowerCase().contains("foreign")) {
						String sql = " Select C_DocType_ID  from C_DocType " + " where docbasetype in ('POO') "
								+ " and lower(name) like '%purchase%' " 
								+ " and lower(name) like '%foreign%' " 
								+ " and ad_client_id=" + AD_Client_ID + " fetch first row only ";
						
						rec_ID = DB.getSQLValue(null, sql);					
					}else {
						String sql = " Select C_DocType_ID  from C_DocType " + " where docbasetype in ('POO') "
								+ " and lower(name) like '%purchase%' " 
								+ " and lower(name) like '%local%' " 
								+ " and ad_client_id=" + AD_Client_ID + " fetch first row only ";
						
						rec_ID = DB.getSQLValue(null, sql);					
					}
					if(rec_ID > 0) {
						MDocType dt = new MDocType(Env.getCtx(),rec_ID , null);
						C_DocType_ID = rec_ID ;
						DocField.setValue(dt.getName());
					}
					//
					
					if (prvField.getItemCount() <= 0) {
						KeyNamePair[] PRKeyNamePair = getPriceList();
						prvField.removeAllItems();
						for (int i = 0; i < PRKeyNamePair.length; i++) {
							prvField.appendItem(PRKeyNamePair[i].getName(), PRKeyNamePair[i]);
							if (PRKeyNamePair[i].getKey() == M_PriceList_ID) {
								prvField.setSelectedIndex(i);
							}
						}
					} else {
						for (int i = 0; i < prvField.getItemCount(); i++) {
							ListItem listitem = prvField.getItemAtIndex(i);
							KeyNamePair compare = (KeyNamePair) listitem.getValue();

							if (compare.getKey() == M_PriceList_ID) {
								prvField.setSelectedIndex(i);
								break;
							}
						}
					}
				}
			} else {
				M_Requisition_ID = 0;
			}
		} else if (((String) name).equals("C_Order_ID")) {

		}else if (source == deliveryDateField) {
			
			if (value != null) {
				Timestamp dlvrdate = (Timestamp) deliveryDateField.getValue();
				Timestamp ordrdate = (Timestamp) orderDateField.getValue();
				dlvrdate =  Util.removeTime(dlvrdate);
				ordrdate =  Util.removeTime(ordrdate);
				if (dlvrdate.before(ordrdate)) {
					deliveryDateField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Delivery Date should be greater than or equal to Date Ordered");
					return;
				}
			}			
		}else if (source == rfqSearch) {
			C_RfQ_ID = 0;
			if (value != null) {
				C_RfQ_ID = ((Integer) value).intValue();
			}
			//
			//update RFQ Line 
			for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
				Vector line = (Vector) RequisitionLineDetailsList.get(i);
				Listbox rfqLineField = (Listbox) line.get(10);
				int M_Product_ID = (Integer) line.get(3);
				//
				rfqLineField.removeAllItems();
				KeyNamePair[] rfqLineKeyNamePair = getRfQLine(C_RfQ_ID, M_Product_ID);
				for (int ii = 0; ii < rfqLineKeyNamePair.length; ii++) {
					rfqLineField.appendItem(rfqLineKeyNamePair[ii].getName(), rfqLineKeyNamePair[ii]);
				}
				//
			}						
			//
		}

	} //
	/*
	 * Display Grand total
	 * 
	 */

	private void addtotal() {
		totalAmt = Env.ZERO;
		for (int i = 0; i < RequisitionLineList.size(); i++) {
			if (!isSelectionSelected(m_selectionList.get(i))) {
				continue;
			}
			Vector ln = (Vector) RequisitionLineList.get(i);
			WNumberEditor tfield = (WNumberEditor) ln.get(7);
			BigDecimal tamt = (BigDecimal) tfield.getValue();

			totalAmt = totalAmt.add(tamt);
		}
		TotalAmtField.setValue("" + df.format(totalAmt));
	}

	private void addtotal1() {
		totalAmt = Env.ZERO;
		for (int i = 0; i < RequisitionLineDetailsListNewList.size(); i++) {
			if (!isSelectionSelected(RequisitionLineDetailsListNewList.get(i))) {
				continue;
			}
			Vector ln = (Vector) RequisitionLineDetailsListNewList.get(i);
			WNumberEditor tfield = (WNumberEditor) ln.get(7);
			BigDecimal tamt = (BigDecimal) tfield.getValue();

			totalAmt = totalAmt.add(tamt);
		}
		TotalAmtField.setValue("" + df.format(totalAmt));
	}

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

	private String isPeriodOpen(Timestamp DateTrx) // throws Exception
	{
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_PurchaseOrder)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	private KeyNamePair[] getProduct(int porder_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		;

		String sql = " select line.c_orderline_id,pro.name as product " + " from c_orderline line"
				+ " join m_product pro on (pro.m_product_id = line.m_product_id)" + " where line.c_order_id = "
				+ porder_id;

		return DB.getKeyNamePairs(sql, true);
	}

//===============================================
	private KeyNamePair[] getOrder() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select distinct(c_order_id),documentno\n" + " from (\n"
				+ " Select cl.c_order_id,o.documentno,(Coalesce(sum(cl.qtyentered),0)-Coalesce (sum(ml.qtyentered),0)) as remainqty  \n"
				+ " from C_Orderline cl \n" + " left join t_inoutline ml on (ml.C_Orderline_ID=cl.C_Orderline_ID) \n"
				+ " left join t_inout m on (m.t_inout_ID=ml.t_inout_ID ) \n"
				+ " join M_Product p on (p.M_Product_ID=cl.M_Product_ID) \n"
				+ " join c_order o on(cl.c_order_id=o.c_order_id)\n" + " where cl.AD_Client_ID= " + AD_Client_ID
				+ " and  o.docstatus IN ('CO') \n" + " and o.issotrx='N' \n" + " group by cl.c_order_id,o.documentno\n"
				+ " ) as p where remainqty>0\n" + " order by documentno";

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

	public boolean printReport(int rec_ID, String reportname) {
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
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
			para.setParameterName("DocNO");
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
		m_pi.setRecord_ID(rec_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();
		return true;
	} // init

	public boolean printFormatWithDocumentNo(String DocumentNo, String reportname) {
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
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
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(int Org_ID) {
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		String sql = "" + "SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w";

		sql = sql + " WHERE  w.AD_Org_ID=" + Org_ID
				+ " AND isintransit='N' AND w.value not like '%Godown%' AND w.isActive='Y'" + " ORDER BY w.Value";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('POO') "
				+ " and lower(name) like '%purchase%' " 
				//+ " and lower(name) like '%local%' " 
				+ " and ad_client_id="
				+ AD_Client_ID + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getTax() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_tax_ID,name from C_tax " + " where  ad_client_id=" + AD_Client_ID
				+ " and isactive ='Y' " + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	/** Lines */
	private MRequisitionLine[] m_lines = null;

	/**
	 * Get Lines
	 * 
	 * @return array of lines
	 */
	public MRequisitionLine[] getLines(int Requisition_ID) {
		m_lines = null;
		final String whereClause = I_M_RequisitionLine.COLUMNNAME_M_Requisition_ID + "=?";
		List<MRequisitionLine> list = new Query(Env.getCtx(), I_M_RequisitionLine.Table_Name, whereClause,
				get_TrxName()).setParameters(Requisition_ID).setOrderBy(I_M_RequisitionLine.COLUMNNAME_Line).list();
		m_lines = new MRequisitionLine[list.size()];
		list.toArray(m_lines);
		return m_lines;
	} // getLines

	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if (m_attachment == null) {
			int table_ID = MOrder.Table_ID;
			String trxName = "WCreatePOFromPRv2";
			m_attachment = new MAttachment(Env.getCtx(), table_ID, 0, trxName); // 702==M_requisition
		}
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());

		attachmentlist.add(m_attachment);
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

	// ==================total panel
	private Label TotalLabel = new Label("Grand Total");
	private Label TotalrateField = new Label();
	private Label TotalQtyField = new Label();
	private Label TotalAmtField = new Label();
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalrate = Env.ZERO;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalQty = Env.ZERO;

	// --Ayesha for checking role amount of supervisor @ 01dec2020
	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+ " (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID=" + supervisor_id
				+ ")";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MRole(Env.getCtx(), rs, null));
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		m_roles = new MRole[list.size()];
		list.toArray(m_roles);
		return m_roles;
	}

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Purchase_Order' ";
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
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Purchase_Order' ";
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

	private BigDecimal getTaxRate(int id) {
		BigDecimal dbvat = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select coalesce(rate,0) from  C_Tax where C_Tax_ID =" + id);
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				dbvat = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return dbvat;
	}

	// shyamal
	private void getRequisitionLineDetails(int m_Requisition_ID) {

		String sql = null;

		sql = " select  ln.m_requisitionline_ID as Requisitionline_ID, " + " coalesce(ln.qty,0)  as ReqQty, "
				+ " (SELECT coalesce(sum(oln.qtyordered),0)  from M_RequisitionLine  reql "
				+ " join c_orderline oln  on(reql.m_requisitionline_id = oln.m_requisitionline_id or reql.c_orderline_id = oln.c_orderline_id)  "
				+ " where reql.m_requisitionline_id =  ln.m_requisitionline_ID " 
				+ " and exists (select 1 from c_order co1 where co1.c_order_ID = oln.c_order_ID  and co1.docstatus in ('CO','CL') ) "
				+ " and reql.AD_Client_ID="+ AD_Client_ID + ") as usedQty" + ",ln.M_Product_ID ,ln.priceactual " + " from m_requisitionline ln  "
				+ " join M_requisition req on ( req.m_Requisition_ID = ln.m_Requisition_ID ) "
				+ " where ln.isActive ='Y' " + " and ln.m_requisition_ID = " + m_Requisition_ID
				//+ " and req.ad_userto_id =" + login_user_ID
				;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				
				if(RequisitionLineIDList.contains(rs.getInt(1))) {
					continue;
				}
				
				BigDecimal remainQty = rs.getBigDecimal(2).subtract(rs.getBigDecimal(3));
				if (remainQty.compareTo(Env.ZERO) > 0) {

					Vector line = new Vector();
					line.add(rs.getInt(1)); //0
					line.add(rs.getBigDecimal(2)); // reqQty 1
					line.add(rs.getBigDecimal(3)); // UsedQty 2
					line.add(rs.getInt(4)); //3
					// line.add(rs.getBigDecimal(5)); //Price
					WNumberEditor POPrice = new WNumberEditor("POPrice", false, false, true, DisplayType.Amount, "");
					POPrice.setValue(rs.getBigDecimal(5));
					POPrice.addValueChangeListener(this);
					line.add(POPrice); //4
					line.add(remainQty); //5
					POQty = new WNumberEditor("POQty", false, false, true, DisplayType.Quantity, "");
					POQty.setValue(remainQty);
					POQty.addValueChangeListener(this);
					line.add(POQty); //6
					WNumberEditor POtPrice = new WNumberEditor("POtPrice", false, false, true, DisplayType.Amount, "");
					POtPrice.setValue(rs.getBigDecimal(5).multiply(remainQty));
					POtPrice.addValueChangeListener(this);
					line.add(POtPrice); //7

					Listbox taxField = new Listbox();
					taxField.setRows(1);
					taxField.setMold("select");

					for (int i = 0; i < taxKeyNamePair.length; i++) {
						taxField.appendItem(taxKeyNamePair[i].getName(), taxKeyNamePair[i]);
					}
					line.add(taxField); //8
					WNumberEditor taxamtPrice = new WNumberEditor("taxamtPrice", false, false, true, DisplayType.Amount,
							"");
					taxamtPrice.setValue(Env.ZERO);
					taxamtPrice.addValueChangeListener(this);
					line.add(taxamtPrice); //9
					//
					Listbox rfqLineField = new Listbox();
					rfqLineField.setRows(1);
					rfqLineField.setMold("select");
					line.add(rfqLineField); //10
					//
					RequisitionLineDetailsList.add(line);
					
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

	}

	private void displayRequisitionLineDetails() {
		group_RequisitionlineDetail.getChildren().clear();
		if (rowsRLD != null)
			rowsRLD.getChildren().clear();
		if (topRowRLD != null)
			topRowRLD.getChildren().clear();
		Caption title1 = new Caption("Requisition Line Details");
		title1.setStyle("font-weight: bold;color:#FF0000");
		group_RequisitionlineDetail.appendChild(title1);

		panel_RequisitionlineDetail.getChildren().clear();
		panel_RequisitionlineDetail.appendChild(productgrid_RLD);
		panel_RequisitionlineDetail.setStyle("height:70%; width:99%;  position:absolute;  overflow:auto");
		group_RequisitionlineDetail.appendChild(panel_RequisitionlineDetail);

		m_selectionList_RLD.clear();
	}

	private void requisitionLineDetailsProductsPanel() {
		Label selectLabelReqLD = new Label("Select");
		Label SNReqLD = new Label("SL No"); // Line No
		Label pcodeReqLD = new Label("Code");
		Label pnameReqLD = new Label("Product Name");
		Label uomLabelReqLD = new Label("UOM");
		Label reqNoLabelReqLD = new Label("Requisition No");
		Label reqDateLabelReqLD = new Label("Requisition Date");
		Label reqQtyReqLD = new Label("Requisition Qty");
		Label PurchasesedQtyLabelReqLD = new Label("Purchased Qty");
		Label remainQtyLabelReqLD = new Label();

		topRowRLD = rowsRLD.newRow();
		topRowRLD.setStyle("border-width:0.1px;background-color :#ADD8E6");

		topRowRLD.appendCellChild(allSelectFieldRLD, 1);
		allSelectFieldRLD.addActionListener(this);
		selectLabelReqLD.setStyle("font-weight:bold;");// color:blue");
		allSelectFieldRLD.setSelected(false);

		topRowRLD.appendCellChild(SNReqLD, 1);
		SNReqLD.setStyle("font-weight:bold");// ;color:blue");

		topRowRLD.appendCellChild(pcodeReqLD, 1);
		pcodeReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(pnameReqLD, 2);
		pnameReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(uomLabelReqLD, 1);
		uomLabelReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(reqNoLabelReqLD, 1);
		reqNoLabelReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(reqDateLabelReqLD, 1);
		reqDateLabelReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(reqQtyReqLD, 1);
		reqQtyReqLD.setStyle("font-weight:bold;");// color:blue");

		topRowRLD.appendCellChild(PurchasesedQtyLabelReqLD, 1);
		PurchasesedQtyLabelReqLD.setStyle("font-weight:bold;");// color:blue");
		
		Label t = new Label("RfQ Line");
		topRowRLD.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;");// color:blue");
		
	}

	private void displayRLD_Line(Vector line, int ln) {
		topRowRLD = rowsRLD.newRow();
		if (ln % 2 == 0)
			topRowRLD.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			topRowRLD.setStyle("border-width:0.1px;background: #F5F5F5");
		int M_Requisition_Line_ID = (Integer) line.get(0);
		BigDecimal ReqQty = (BigDecimal) line.get(1);
		BigDecimal usedQty = (BigDecimal) line.get(2);
		int M_Product_ID = (Integer) line.get(3);
		WNumberEditor pfield = (WNumberEditor) line.get(4);
		BigDecimal price = (BigDecimal) pfield.getValue();
		BigDecimal remainQty = (BigDecimal) line.get(5);
		WNumberEditor qtyfield = (WNumberEditor) line.get(6);
		WNumberEditor tfield = (WNumberEditor) line.get(7);
		WNumberEditor tamtfield = (WNumberEditor) line.get(9);
		
		Listbox rfqLineField = (Listbox) line.get(10);

		MRequisitionLine reqln = new MRequisitionLine(Env.getCtx(), M_Requisition_Line_ID, null);
		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		X_C_UOM uom = new X_C_UOM(Env.getCtx(), mp.getC_UOM_ID(), null);
		MRequisition req = new MRequisition(Env.getCtx(), reqln.getM_Requisition_ID(), null);

		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		String reqDate = dateFormat.format(req.getDateRequired());
		Checkbox cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.setSelected(false);

		m_selectionList_RLD.add(cb);
		topRowRLD.appendCellChild(cb, 1);
		topRowRLD.appendCellChild(new Label("" + ln), 1); // reqln.getLine()
		topRowRLD.appendCellChild(new Label("" + mp.getValue()), 1);
		topRowRLD.appendCellChild(new Label("" + mp.getName()), 2);
		topRowRLD.appendCellChild(new Label("" + uom.getName()), 1);
		topRowRLD.appendCellChild(new Label("" + req.getDocumentNo()), 1);
		topRowRLD.appendCellChild(new Label("" + reqDate), 1);
		topRowRLD.appendCellChild(new Label("" + ReqQty.setScale(2, BigDecimal.ROUND_FLOOR)).rightAlign(), 1);
		topRowRLD.appendCellChild(new Label("" + usedQty.setScale(2, BigDecimal.ROUND_FLOOR)).rightAlign(), 1);
		
		topRowRLD.appendCellChild(rfqLineField, 1);
		ZKUpdateUtil.setWidth(rfqLineField, "100%");
	}

	private void cmd_SelectionRLD(Object source) {
		if (source == allSelectFieldRLD) {
			for (int i = 0; i < m_selectionList_RLD.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList_RLD.get(i);
				cb.setSelected(isSelectionSelected(allSelectFieldRLD));
			}
		}
		for (int i = 0; i < m_selectionList_RLD.size(); i++) {
			if (source == m_selectionList_RLD.get(i)) {
				boolean selected = isSelectionSelected(source);
				return;
			}
		}
	}

	private void selectedRLDListToAdd() {
		totalAmt = Env.ZERO;
		for (int i = 0; i < RequisitionLineDetailsList.size(); i++) {
			if (isSelectionSelected(m_selectionList_RLD.get(i))) {
				ArrayList ln = (ArrayList) RequisitionLineDetailsList.get(i);
				RequisitionLineDetailsListNewList.add(ln);
				// continue;
			}
		}
	}
		
	private KeyNamePair[] getRfQLine(int C_RfQ_ID, int M_Product_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select line.C_RfQLine_ID ,line.line ||'_'|| (select name from m_product mp where mp.m_product_ID = line.m_product_ID ) as product "
				+ " from C_RfQLine line  "
				+ " where line.C_RfQ_ID = "+C_RfQ_ID+" and line.M_Product_ID = "+M_Product_ID
				 ;
		return DB.getKeyNamePairs(sql, true);
	}
	//
	private KeyNamePair[] getVAT_Rate() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " select AD_Ref_List_ID,Name from AD_Ref_List WHERE isActive='Y' and AD_Reference_ID = (select AD_Reference_ID"
					+ " from AD_Reference WHERE name='VAT Rate')";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getSupplier_Status() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " select AD_Ref_List_ID,Name from AD_Ref_List WHERE isActive='Y' and AD_Reference_ID = (select AD_Reference_ID"
					+ " from AD_Reference WHERE name='Supplier_Status')";
			return DB.getKeyNamePairs(sql,true);
	}
}