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
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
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
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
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
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MConversionRate;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.webui.apps.form.WAttachmentExt;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_MR;
import org.sysnova.webui.factory.ApprovalWorkflow;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

/*
 * Author: Ayesha
 */
public class WAdvPayBillSubmit extends ApprovalWorkflow implements IFormController, EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAdvPayBillSubmit.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WAdvPayBillSubmit";

	int m_C_BPartner_ID = 0;

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label bpartnerLabel = new Label("Business Partner");// new Label("Business Partner");
	private Checkbox allSelectField = new Checkbox();
	int AD_Org_ID = 0;
	int C_DocType_ID = 0;
	boolean isSave = false;
	String versionNo = "";
	BigDecimal total = Env.ZERO;
	Checkbox cb = new Checkbox();
	DecimalFormat df = new DecimalFormat("##,##,###.##");
	////////////////////////////////////
	int loginUser_ID = 0;
	int AD_Client_ID = 0;
	private WTableDirEditor bpartnerSearch = null;

	private Label createdQLabel = new Label("Order Date");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();

	private ArrayList allOrderList = new ArrayList();

	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_AttchbtnList = new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label TotalLabel = new Label("Total Amount");
	private Label TotalOrderField = new Label();
 
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalOrderAmt = Env.ZERO;
	BigDecimal totalGrnAmt = Env.ZERO;
	BigDecimal totalInvAmt = Env.ZERO;
	/////////////////////////////////////////////////////////////
	Label activityLabel1 = new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID = 0;

	private Label functionLabel = new Label("Department");
	private Listbox functionField = new Listbox();
	int function_ID = 0;

	private Label DocLabel = new Label("Document Type");
	private Listbox DocField = new Listbox();

	private ArrayList invLabelList = new ArrayList();
	/////////////////////////////////////////////////////////////

	// Added by Prova on 27.08.25
	private Button relode = new Button();

	//
	private Label DocStatusLabel = new Label("Document Status");
	private Listbox DocStatusField = new Listbox();
	private int DocStatus_ID = 0;
	private ArrayList poLabelList = new ArrayList();
	private ArrayList grnLabelList = new ArrayList();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	// ==========================================================

	public WAdvPayBillSubmit() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			loginUser_ID = Env.getAD_User_ID(Env.getCtx());
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
			dynParameter();
			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Don't Login with * Organization .");
				return;
			}
			createMainPanel();
			createSelectionPanel();
			viewData();

			confirmPanel.addActionListener(Events.ON_CLICK, this);
			confirmPanel.setVisible(confirmPanel.A_OK, false);

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private void viewData() {
		addPanel();
		allOrderList = getallOrderList();
		for (int i = 0; i < allOrderList.size(); i++) {
			Vector line = (Vector) allOrderList.get(i);
			addPanelINFO(line, i);
		}
		TotalOrderField.setValue(df.format(totalOrderAmt));
 	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MAcctSchema as = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID */,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, "");
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, partnerL);
		bpartnerSearch.addValueChangeListener(this);

		df.setMinimumFractionDigits(2);

		MClient c = MClient.get(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
		as = c.getAcctSchema();

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		orgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		bpgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpgLabel, 1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField, 3);
		bpgField.setStyle("width:100%");
		bpgField.addActionListener(this);

		bpartnerLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 3);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");

		createdQLabel.setStyle("font-weight: bold");
		row1.appendCellChild(createdQLabel, 1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row1.appendCellChild(hbox, 3);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);
		//
		Calendar c = Calendar.getInstance(); // this takes current date
		c.set(Calendar.DAY_OF_MONTH, 1);
		createdQFrom.setValue(new Timestamp(c.getTimeInMillis()));
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
		createdQTo.setValue(new Timestamp(c.getTimeInMillis()));
		//
		//row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background:#F0F8FF");
		row1.appendCellChild(DocLabel, 1);
		DocField.setRows(1);
		DocField.setMold("select");
		KeyNamePair[] DocFieldKeyNamePair = getDocType();

		for (int i = 0; i < DocFieldKeyNamePair.length; i++) {
			DocField.appendItem(DocFieldKeyNamePair[i].getName(), DocFieldKeyNamePair[i]);
			//
			if (C_DocType_ID <= 0 && DocFieldKeyNamePair[i].getKey() > 0 && DocFieldKeyNamePair.length == 2) {
				C_DocType_ID = DocFieldKeyNamePair[i].getKey();
				DocField.setSelectedIndex(i);
			}
		}
		row1.appendCellChild(DocField, 3);
		DocField.addActionListener(this);
		DocField.setStyle("width:100%");
		DocLabel.setStyle("font-weight:bold");

		//row1.appendCellChild(DocStatusLabel, 1);
		DocStatusLabel.setStyle("font-weight:bold");

		DocStatusField.setRows(1);
		DocStatusField.setMold("select");
		DocStatusField.setName("Status");
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Draft"));// Own Vehicle"));
		list.add(new KeyNamePair(2, "Complete"));
		list.add(new KeyNamePair(3, "Payment"));// Own Vehicle"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		for (int i = 0; i < retValue.length; i++) {
			DocStatusField.appendItem(retValue[i].getName(), retValue[i]);
		}
		//row1.appendCellChild(DocStatusField, 2);
		DocStatusField.addActionListener(this);
		DocStatusField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(DocStatusField, "100%");

		DocStatus_ID = 1;
		DocStatusField.setValue("Draft");

		// Prova
		relode.setLabel("Reload");
		relode.addActionListener(this);
		// relode.setStyle("color: green;font-weight:bold; width:100%");
		row1.appendCellChild(relode, 1);

		//
		relode.setStyle("align-items: center;\n" + "    background: #fee6e3;\n" + "    border: 2px solid #111;\n"
				+ "    border-radius: 8px;\n" + "    box-sizing: border-box;\n"
				// + " color: #111;\n"
				+ "    color: blue;\n" + "    cursor: pointer;\n" + "    display: flex;\n" + "    font-weight:bold;\n"
				+ "    font-family: Inter, sans-serif;\n" + "    justify-content: center;\n"
				+ "    line-height: 24px;\n" + "    max-width: 100%;\n" + "    padding: 0 25px;\n"
				+ "    position: relative;\n" + "    text-align: center;\n" + "    text-decoration: none;\n"
				+ "    user-select: none;\n" + "    -webkit-user-select\n" + "Controls the appearance of selection.\n"
				+ ": none;\n" + "    touch-action: manipulation;");
		//

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('POO') and ad_client_id="
				+ AD_Client_ID + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionList.clear();

		form.appendChild(grpSelectionPanel);
		// form.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Invoice");
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:75%; width:100%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);

		grpTotal.setStyle("height:6%;overflow:auto;position:absolute;width:100%;top:89%;");
		form.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:95%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	Label lblInvno = new Label("Invoice Number");
	Label lblDate = new Label("Invoice Date");
	Label ccode = new Label("Supplier Code");
	Label cname = new Label("Supplier");
	Label lblammount = new Label("Invoice Amount");

	String orderBy = null;
	int lblInvno_asc = 0;
	int lblDate_asc = 0;
	int ccode_asc = 0;
	int cname_asc = 0;
	int lblammount_asc = 0;
	int lblInstrDate_asc = 0;

	public void addPanel() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();

		allOrderList.clear();
		invLabelList.clear();
		poLabelList.clear();
		grnLabelList.clear();
		allSelectField.setSelected(false);
		m_printbtnList.clear();
		m_AttchbtnList.clear();
		
		totalOrderAmt = Env.ZERO;
		//
		//
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);

		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:8%;width:99.5%;");
		grptotalPanel.appendChild(HeaderPanel);

		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:90%; width:100%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");
		//
		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow1.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);
		//
		t = new Label("PO No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("PO Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		ccode.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		// productColRow.appendCellChild(ccode, 2);
		ccode.addEventListener(Events.ON_CLICK, this);

		cname.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(cname, 3);
		cname.addEventListener(Events.ON_CLICK, this);

		t = new Label("PO Value");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);
		
		t = new Label("Already Billed");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);
		
		t = new Label("Document Status");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Attachment (Add/View)");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Remarks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("PO Issuer");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Status");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Bill Submission Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Bill No.");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Expected Payment Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Bill Value");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Submit");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		//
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
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 29);
		TotalRow.appendCellChild(TotalOrderField.rightAlign(), 3);
		TotalRow.appendCellChild(new Label(), 2);
		totalOrderAmt = Env.ZERO;
		totalGrnAmt = Env.ZERO;
		TotalOrderField.setValue(df.format(totalOrderAmt));
		TotalOrderField.setStyle("font-weight: bold");
 
	}

	DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // dd-MM-yyyy

	private void addPanelINFO(Vector line, int sl) {

		int rec_ID = (Integer) line.get(0);
		//
		WDateEditor billSubmitDateField = (WDateEditor) line.get(1);
		Textbox billNoField = (Textbox) line.get(2);
		WDateEditor expPayDateField = (WDateEditor) line.get(3);
		WNumberEditor billValueField = (WNumberEditor) line.get(4);
		Button submitBtn = (Button) line.get(5);
		//
		String docStatus = "" + line.get(6);
		Label statusField = (Label) line.get(7);
		
		BigDecimal billedAmt = (BigDecimal) line.get(8);
		int billCount = (Integer) line.get(9);
 		//
		MOrderExt ordr = new MOrderExt(Env.getCtx(), rec_ID, null);
		String orderdate = dateFormat.format(ordr.getDateOrdered());
		MBPartner bp = new MBPartner(Env.getCtx(), ordr.getC_BPartner_ID(), null);
		//
 		int lineadvAmountNo = (Integer) line.get(10);
		int lineC_PaySchedule_ID = (Integer) line.get(11);
		BigDecimal lineadvPercentage =  (BigDecimal) line.get(12); 
		//
		productColRow = productRows.newRow();

		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		// productColRow.appendCellChild(cb, 1);

		String aa = "";
		Label t = new Label();

		aa = ordr.getDocumentNo();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		poLabelList.add(t);

		aa = orderdate;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = String.valueOf(bp.getValue());
		t = new Label(aa);
		// productColRow.appendCellChild(t, 2);

		aa = String.valueOf(bp.getName());
		productColRow.appendCellChild(new Label(aa), 3);

		aa = df.format(ordr.getGrandTotal());
		t = new Label(aa);
		productColRow.appendCellChild(t.rightAlign(), 2);
		
		aa = df.format(billedAmt);
		t = new Label(aa);
		productColRow.appendCellChild(t.rightAlign(), 2);
			
		aa = docStatus;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		Button attchbtn = new Button("Attachment");
		String tooltiptext1 = "Attachment";
		attchbtn.setTooltiptext(tooltiptext1);
		attchbtn.addEventListener(Events.ON_CLICK, this);
		attchbtn.setStyle("height: 20px; width:100%; left:01px; color: red;font-weight:bold");
		//attchbtn.setEnabled(false);
		productColRow.appendCellChild(attchbtn, 2);
		m_AttchbtnList.add(attchbtn);

		Textbox descbox = new Textbox();
		if (ordr.getDescription() != null)
			descbox.setValue("" + ordr.getDescription());
		productColRow.appendCellChild(descbox, 2);
		descbox.setMultiline(true);
		descbox.setReadonly(true);
		ZKUpdateUtil.setWidth(descbox, "100%");

		//
		MUser pousr = new MUser(Env.getCtx(), ordr.getCreatedBy(), null);
		aa = "";
		if (pousr.getC_BPartner_ID() > 0) {
			aa = pousr.getC_BPartner().getName();
		} else {
			aa = pousr.getName();
		}
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		productColRow.appendCellChild(statusField, 3);
		ZKUpdateUtil.setWidth(statusField, "100%");

		productColRow.appendCellChild(billSubmitDateField.getComponent(), 3);
		ZKUpdateUtil.setWidth(billSubmitDateField.getComponent(), "100%");
		billSubmitDateField.addValueChangeListener(this);
		
		productColRow.appendCellChild(billNoField, 3);
		ZKUpdateUtil.setWidth(billNoField, "100%");

		productColRow.appendCellChild(expPayDateField.getComponent(), 3);
		ZKUpdateUtil.setWidth(expPayDateField.getComponent(), "100%");
	
		//
		BigDecimal billAmt=((ordr.getGrandTotal().multiply(lineadvPercentage)).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP)); //.subtract(billedAmt)
		productColRow.appendCellChild(billValueField.getComponent(), 3);
		ZKUpdateUtil.setWidth(billValueField.getComponent(), "100%");
		billValueField.setValue(billAmt);
		billValueField.addValueChangeListener(this);
		//
		
		productColRow.appendCellChild(submitBtn, 2);
		ZKUpdateUtil.setWidth(submitBtn, "100%");
		submitBtn.setLabel("Submit");
		submitBtn.addEventListener(Events.ON_CLICK, this);
		submitBtn.setStyle("align-items: center;\n" + "    background: #fee6e3;\n" + "    border: 2px solid #111;\n"
				+ "    border-radius: 8px;\n" + "    box-sizing: border-box;\n"
				// + " color: #111;\n"
				+ "    color: blue;\n" + "    cursor: pointer;\n" + "    display: flex;\n" + "    font-weight:bold;\n"
				+ "    font-family: Inter, sans-serif;\n" + "    justify-content: center;\n"
				+ "    line-height: 24px;\n" + "    max-width: 100%;\n" + "    padding: 0 25px;\n"
				+ "    position: relative;\n" + "    text-align: center;\n" + "    text-decoration: none;\n"
				+ "    user-select: none;\n" + "    -webkit-user-select\n" + "Controls the appearance of selection.\n"
				+ ": none;\n" + "    touch-action: manipulation;");

		if(billValueField.getValue() != null) {
 			totalOrderAmt = totalOrderAmt.add(billAmt);
		}
	} // addDisplay

	private ArrayList getallOrderList() {
		ArrayList data = new ArrayList();
		String extrawheresql = "";
		Date date = null;
		Timestamp createdFrom = null;
		Timestamp createdTo = null;

		if (createdQFrom.getValue() != null && createdQTo.getValue() != null) {
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());

			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());

			extrawheresql = extrawheresql + " and ordr.dateordered::date between  '" + createdFrom + "'::date and '"
					+ createdTo + "'::date ";
		}
		if (m_C_BPartner_ID > 0) {
			extrawheresql = extrawheresql + " and ordr.C_Bpartner_ID = " + m_C_BPartner_ID + " ";
		}
		if (C_BP_Group_ID > 0) {
			extrawheresql = extrawheresql + " and bp.C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}
		if (C_DocType_ID > 0) {
			extrawheresql = extrawheresql + " and ordr.C_DocTypeTarget_ID =" + C_DocType_ID + " ";
		}

		if (Segment_ID > 0) {
			extrawheresql = extrawheresql + " and exists (" + " select 1 from c_invoiceline cil "
					+ " where cil.C_Invoice_ID = ci.C_Invoice_ID " + " and cil.C_Activity_ID = " + Segment_ID + " ) ";
		}
		if (function_ID > 0) {
			extrawheresql = extrawheresql + " and exists (" + " select 1 from c_invoiceline cil "
					+ " where cil.C_Invoice_ID = ci.C_Invoice_ID " + " and cil.User1_ID = " + function_ID + " ) ";
		}

		String afterExtrasql = "";
		if (DocStatus_ID == 3) {
			afterExtrasql = afterExtrasql + " and length(paydoc) > 0 ";
		}
		if (DocStatus_ID == 2) {
			afterExtrasql = afterExtrasql + " and docstatus='CO'  and length(paydoc) <= 0  ";
		}
		if (DocStatus_ID == 1) {
			afterExtrasql = afterExtrasql + " and docstatus='DR' ";
		}
		//

		String sqlOrderBy = "DocumentNo desc ";

		String sql = "select  orderData.c_order_ID, ordrstatus, billedAmt,billCount"
				+ "  from "
				+ "  (select ordr.c_order_ID"
				+ " , (select name from AD_Ref_List where  AD_Reference_ID=131 and value = ordr.docstatus) ordrstatus"
				+ " , coalesce((select sum(Amount) from T_Bill_Checking bc where bc.c_order_ID = ordr.c_order_ID ),0) billedAmt "
				+ " , ordr.grandtotal"
				+ " , coalesce((select count(T_Bill_Checking_ID) from T_Bill_Checking bc where bc.c_order_ID = ordr.c_order_ID ),0) billCount "
				+ "  from c_order ordr "
				+ " join C_Bpartner bp on (bp.C_Bpartner_ID = ordr.C_Bpartner_ID ) "
				+ " where "
				+ " exists (select pt.C_PaymentTerm_ID from C_PaymentTerm pt  where pt.name like 'Advance%'"
				+ " and  pt.C_PaymentTerm_ID =  ordr.C_PaymentTerm_ID"
				+ "  and AD_Client_ID =  " + Env.getAD_Client_ID(Env.getCtx()) + " )" + " and ordr.AD_Org_ID = " + AD_Org_ID
				+ " and ordr.Docstatus in ( 'CO') " + ""
						+ extrawheresql
						+ " )orderData "
				+ " where ( coalesce(grandtotal,0) -  coalesce(billedAmt,0) ) > 0";

		sql = sql + " order by c_order_ID ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);

		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0
				//
				line.add(new WDateEditor());// 1
				line.add(new Textbox());// 2
				line.add(new WDateEditor());// 3
				line.add(new WNumberEditor());// 4
				line.add(new Button());// 5
				//
				line.add(rs.getString(2)); // 6
				//
				line.add(new Label());// 7
				line.add(rs.getBigDecimal(3)); // 8
				line.add(rs.getInt(4)); // 9
				//				
				Vector advline = getAdvPercentage(rs.getInt(1));
				if(advline.size() > 0) {
					line.add( (Integer) advline.get(0)   );// 10
					line.add( (Integer) advline.get(1)   ); // 11
					line.add( (BigDecimal) advline.get(2)   ); // 12
				}else {
					line.add(0);// 10
					line.add(0); // 11
					line.add(Env.ZERO); // 12
				}
				//
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data;
	}

	//
 	private Vector getAdvPercentage(int orderID){
		int C_PaySchedule_ID=0;
		BigDecimal advPercentage=Env.ZERO;
		int advAmountNo=0;
		
		Vector line = new Vector();
		//Ayesha
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " Select sl,C_PaySchedule_ID,coalesce(percentage,0) as percentage from"
				+ " ( "
				+ " Select 	row_number() over(order by C_PaySchedule_ID asc) as sl,C_PaySchedule_ID,ps.percentage "
				+ " from 	C_Order ordr"
				+ " Join C_PaymentTerm pt on (pt.C_PaymentTerm_ID = ordr.C_PaymentTerm_ID)"
				+ " Join C_PaySchedule ps on (ps.C_PaymentTerm_ID = pt.C_PaymentTerm_ID)"
				+ " where 	C_Order_ID="+orderID
				+ " order by C_PaySchedule_ID asc"
				+ " )a"
				+ " left join"
				+ " ("
				+ " Select 	count(T_Bill_Checking_ID) billCount "
				+ " from 	T_Bill_Checking "
				+ " where 	C_Order_ID="+orderID+" and isAdvancePayment='Y' and docstatus not in ('IN') "
				+ " ) b on (1=1)"
				+ " where coalesce(sl)=(coalesce(billCount)+1) ";
		try {
			
			/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				//
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(3));
				//
			}
		/*	rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return line;
	}
	
	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == activityField1) {
			Segment_ID = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				Segment_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
			viewData();
		} else if (source == functionField) {
			function_ID = 0;
			ListItem listPeriod = functionField.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				function_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
			viewData();
		} else if (m_AttchbtnList.contains(source)) {

			int loc = m_AttchbtnList.indexOf(source);
			Vector line = (Vector) allOrderList.get(loc);
			int C_Invoice_ID = (Integer) line.get(0);

			int AD_Table_ID = MOrderExt.Table_ID;
			int AD_Attachment_ID = 0;
			WAttachmentExt viewAttach = new WAttachmentExt(m_WindowNo, AD_Attachment_ID, AD_Table_ID, C_Invoice_ID,
					null, true);
			form.appendChild(viewAttach);
			LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");
		} else if (source == bpgField) {

			ListItem listItembankAcc = bpgField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_BP_Group_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_BP_Group_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			viewData();
		} else if (source == createdQTo) {
			viewData();
		} else if (source == createdQFrom) {
			viewData();
		} else if (source instanceof Label) {
			for (int i = 0; i < allOrderList.size(); i++) {
				Vector line = (Vector) allOrderList.get(i);
				int C_Order_ID = (Integer) line.get(0);
				//
				Label poLabel = (Label) poLabelList.get(i);
				Label grnLabel = (Label) grnLabelList.get(i);

				if (source == poLabel) {
					try {
						// printReport(inv.getC_Order_ID(), "Purchase Order Print Format");
					} catch (Exception e1) {
					}
				} else if (source == grnLabel) {
					try {
						int grn_ID = (Integer) line.get(2);
						printReport(grn_ID, "Goods Receive Note");
					} catch (Exception e1) {
					}
				}
			}
		} else if (source == DocField) {

			ListItem listItemDoc = DocField.getSelectedItem();
			Object DocFieldvalue = null;
			KeyNamePair DocFieldvalueKeyNamePair = null;
			C_DocType_ID = 0;

			if (listItemDoc != null) {
				DocFieldvalueKeyNamePair = (KeyNamePair) listItemDoc.getValue();
				DocFieldvalue = DocFieldvalueKeyNamePair.getKey();
				C_DocType_ID = Integer.valueOf(DocFieldvalue + "").intValue();
			}
			viewData();

		} else if (source == DocStatusField) {

			ListItem listItemDoc = DocStatusField.getSelectedItem();
			Object DocFieldvalue = null;
			KeyNamePair DocFieldvalueKeyNamePair = null;
			DocStatus_ID = 0;

			if (listItemDoc != null) {
				DocFieldvalueKeyNamePair = (KeyNamePair) listItemDoc.getValue();
				DocFieldvalue = DocFieldvalueKeyNamePair.getKey();
				DocStatus_ID = Integer.valueOf(DocFieldvalue + "").intValue();
			}
			viewData();
		}
		// by prova
		else if (source == relode) {
			viewData();
		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			//
			for (int i = 0; i < allOrderList.size(); i++) {
				Vector line = (Vector) allOrderList.get(i);
				Button submitBtn = (Button) line.get(5);
				if (submitBtn == source) {
					isCheck(i);
				}
			}
		}
	}

	Date datestart = null;
	Date datefinish = null;
	int c_Order_ID = 0;
	String approved = "";

	// actionPerformed

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param loc
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void isCheck(int loc) {
		try {
			//
			Vector line = (Vector) allOrderList.get(loc);
			WDateEditor billSubmitDateField = (WDateEditor) line.get(1);
			Textbox billNoField = (Textbox) line.get(2);
			WDateEditor expPayDateField = (WDateEditor) line.get(3);
			WNumberEditor billValueField = (WNumberEditor) line.get(4);

			if (billSubmitDateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Bill Submission Date Not found.");
				return;
			}

			if (billNoField.getValue() == null || billNoField.getValue().isEmpty()) {
				//FDialog.error(m_WindowNo, form, "Error", "Bill No. Not found.");
				//return;
			}

			if (expPayDateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Expected Payment Date Not found.");
				return;
			}

			if (billValueField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Bill Value Not found.");
				return;
			}
			//
			int C_Order_ID = (Integer) line.get(0);
			MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
			BigDecimal billedAmt = (BigDecimal) line.get(8);
			BigDecimal billAmt = (BigDecimal) billValueField.getValue();
			BigDecimal allowedBillAmt = ordr.getGrandTotal().subtract(billedAmt);
			
			if(allowedBillAmt != null && billAmt.compareTo(allowedBillAmt) == 1) {
				FDialog.error(m_WindowNo, form, "Error", "Bill Value Not correct.");
				return;
			}
			
			//
			try {
				FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to forward Bill?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										cmd_Save(loc);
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

		catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	int paymentId = 0;
	int print_ID = 0;

	private void cmd_Save(int loc) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Boolean IsCommit = true;
		String info = "";
		int Submitted_By_ID = Env.getAD_User_ID(Env.getCtx());
		int C_Doctype_ID = getDocumentType();
		//
		String Vat_Deduction = "NA";
		String m_receipt = "NA";
		//
		try {
			IsCommit = true;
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
				//
				Vector line = (Vector) allOrderList.get(loc);
				int C_Order_ID = (Integer) line.get(0);
				MOrder ordr = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
				WDateEditor billSubmitDateField = (WDateEditor) line.get(1);
				Textbox billNoField = (Textbox) line.get(2);
				WDateEditor expPayDateField = (WDateEditor) line.get(3);
				WNumberEditor billValueField = (WNumberEditor) line.get(4);
				//
				int lineadvAmountNo = (Integer) line.get(10);
				int lineC_PaySchedule_ID = (Integer) line.get(11);
				BigDecimal lineadvPercentage =  (BigDecimal) line.get(12); 
				//
				Timestamp bill_submit_Date = (Timestamp) billSubmitDateField.getValue();
				Timestamp expected_pay_Date = (Timestamp) expPayDateField.getValue();
				BigDecimal billAmt = (BigDecimal) billValueField.getValue();
				//
				int billCount = (Integer) line.get(9);
				//
				String Bill_Number = "";
				if (billNoField.getValue() == null || billNoField.getValue().isEmpty()) {
					Bill_Number = "BILL-" + ordr.getDocumentNo() + "-" + (billCount + 1);
				} else {
					Bill_Number = "" + billNoField.getValue();
				}

				MBillChecking billCheck = new MBillChecking(Env.getCtx(), 0, get_TrxName());
				billCheck.setB_Submit_date(bill_submit_Date);
				billCheck.setE_Payment_date(expected_pay_Date);
				billCheck.setBill_Number(Bill_Number);
				billCheck.setVat_Deduction(Vat_Deduction);
				billCheck.setsupplier_challan(m_receipt); //Tax_Deduction
				billCheck.setSubmitted_By_ID(Submitted_By_ID);
				billCheck.setAmount(billAmt);
				billCheck.setConfirm(true);
				billCheck.setAD_User_ID(Submitted_By_ID);
				billCheck.setC_DocType_ID(C_Doctype_ID);
				billCheck.setisAdvancePayment(true);
				billCheck.setReSubmit(false);

				billCheck.setC_Order_ID(C_Order_ID);
				billCheck.setAD_Org_ID(ordr.getAD_Org_ID());
				billCheck.setC_BPartner_ID(ordr.getC_BPartner_ID());				
				//
				billCheck.setC_PaySchedule_ID(lineC_PaySchedule_ID);
				billCheck.setadvAmtNo(lineadvAmountNo);
				billCheck.setadvAmtPercentage(lineadvPercentage);
				billCheck.setbillType("Advance Payment With PO");
				//

				if (!billCheck.save()) {
					info = info + "<br><font color=red> @ERROR@ Bill No : " + billNoField.getValue()
							+ " can not be saved.</font>";
					IsCommit = false;
				}

				if (IsCommit != false) {
					trx.commit();
					info = info + " Bill Saved : " + billCheck.getBill_Number();
					info = "<br><font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					FDialog.info(m_WindowNo, form, info);
					clearAll();

				} else {
					FDialog.info(m_WindowNo, form, "Bill not saved.Please try Again. <br>" + info);
					{
						try {
							trx.rollback();
						} catch (Exception e1) {
						}
					}
				}
				//
			} else { // Transaction is not active
				// =========For Log
				IsCommit = false;
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				isSave = false;
			}
			// final
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Bill not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clearAll() {
		viewData();
	}

	private void cmd_selection(Object source) {
		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				//
				Vector line = (Vector) allOrderList.get(i);
				int rec_ID = (Integer) line.get(0);
				MOrderExt ordr = new MOrderExt(Env.getCtx(), rec_ID, null);
				//
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				Button attchbtn = (Button) m_AttchbtnList.get(i);
				cb.setSelected(isSelectionSelected(source));
				attchbtn.setEnabled(isSelectionSelected(source));
			}
		}

		if (m_selectionList.contains(source)) {

			int loc = m_selectionList.indexOf(source);
			//
			Vector line = (Vector) allOrderList.get(loc);
			int rec_ID = (Integer) line.get(0);
			MOrderExt ordr = new MOrderExt(Env.getCtx(), rec_ID, null);
			//
			Button attchbtn = (Button) m_AttchbtnList.get(loc);
			attchbtn.setEnabled(isSelectionSelected(source));
		}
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
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 * 
	 */

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			//viewData();
		}

		else if (name.equals("C_BPartner_ID")) {
			m_C_BPartner_ID = 0;
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
			}
			//viewData();
		}else {
			totalOrderAmt = Env.ZERO;
			for (int i = 0; i < allOrderList.size(); i++) {
				Vector line = (Vector) allOrderList.get(i);
				WDateEditor billSubmitDateField = (WDateEditor) line.get(1);
				//				
				if(source == billSubmitDateField ) {
					WDateEditor expPayDateField = (WDateEditor) line.get(3);
					//					
					int rec_ID = (Integer) line.get(0);					
					MOrderExt ordr = new MOrderExt(Env.getCtx(), rec_ID, null);
					//
					if(billSubmitDateField.getValue() != null) {
						Timestamp submitDate = (Timestamp) billSubmitDateField.getValue();
						MPaymentTerm pterm = new MPaymentTerm(Env.getCtx(), ordr.getC_PaymentTerm_ID(), null);
						// Convert days → milliseconds
						long millis = pterm.getNetDays() * 24L * 60 * 60 * 1000;
						// Add days
						Timestamp expectDate = new Timestamp(submitDate.getTime() + millis);
						expPayDateField.setValue(expectDate);
					}
				}
				//				
				WNumberEditor billValueField = (WNumberEditor) line.get(4);
				if(billValueField.getValue() != null) {
					BigDecimal billAmt = (BigDecimal) billValueField.getValue();
					totalOrderAmt = totalOrderAmt.add(billAmt);
				}
				//
			}
			//
			TotalOrderField.setValue(df.format(totalOrderAmt));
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
	 */
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_APInvoice)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARInvoice)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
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

	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);
	}

	private void printReport(int C_Doctype_ID, int doc_ID, String documentno) {
		try {
			// printReport(doc_ID,"Money Receipt");
			// printReport(doc_ID, "Receive/Payment Voucher");
			printReport(doc_ID, "Invoice Vendor Print Format Draft");

		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int rec_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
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
			// para.setP_Number(new BigDecimal(M_Movement_ID));
			// para.setP_String(M_Movement_ID);
			// para.setInfo(M_Movement_ID);
			// para.setP_String(M_Movement_ID);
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

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getfunction() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID=" + AD_Client_ID + ")" + " order by name ";
		;

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment " + "where isactive ='Y' and ad_user_id=" + loginUser_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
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
					+ "and AD_User_ID =    " + loginUser_ID + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "" + "SELECT C_Activity_ID,name " + " FROM  C_Activity  "
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID + " and (AD_Org_ID = " + AD_Org_ID
				+ " or AD_Org_ID=0)" + extq + " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}

	private BigDecimal getInvAllocatedAmount(int C_Invoice_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount+writeoffamt))" + " from 	C_invoice inv"
				+ " join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where inv.C_Invoice_ID=" + C_Invoice_ID + " and ah.docstatus in ('CO','CL','DR') ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					alloacted = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}
	//

	private BigDecimal getPayAllocatedAmount(int C_Payment_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount+al.writeoffamt))" + " from 	C_Payment pay"
				+ " join C_AllocationLine al on (pay.C_Payment_ID=al.C_Payment_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where al.C_Payment_ID=" + C_Payment_ID + " and ah.docstatus in ('CO','CL','DR') ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					alloacted = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}

	private int getDocumentType() {
		int C_DocType_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " Select C_DocType_ID from C_DocType where name = 'Bill Checking' and ad_client_id="
				+ AD_Client_ID;
		try {

			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return C_DocType_ID;
	}
}
