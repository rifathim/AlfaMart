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
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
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
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.model.MOrderLandedCostExt;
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
public class WCompleteInvoice extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCompleteInvoice.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WCompleteInvoice";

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
	DecimalFormat df = new DecimalFormat("#,###.##");
	////////////////////////////////////
	int loginUser_ID = 0;
	int AD_Client_ID = 0;
	private WTableDirEditor bpartnerSearch = null;

	private Label createdQLabel = new Label("Invoice Date");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();

	private ArrayList allInvList = new ArrayList();

	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_AttchbtnList = new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label TotalLabel = new Label("Total Amount");
	private Label TotalField = new Label();

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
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
	
	//Added by Prova on 27.08.25
	private Button relode = new Button();

	// ==========================================================

	public WCompleteInvoice() {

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
			TotalField.setValue(df.format(totalAmt));

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private void viewData() {
		addPanel();
		allInvList = getallInvList();
		for (int i = 0; i < allInvList.size(); i++) {
			Vector line = (Vector) allInvList.get(i);
			addPanelINFO(line, i);
		}
		TotalField.setValue(df.format(totalAmt));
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

		df.setMaximumFractionDigits(2);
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
		Calendar c = Calendar.getInstance();   // this takes current date
		c.set(Calendar.DAY_OF_MONTH, 1);
		createdQFrom.setValue(new Timestamp(c.getTimeInMillis()));
		c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
		createdQTo.setValue(new Timestamp(c.getTimeInMillis()));
		//
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(activityLabel1, 1);
		activityLabel1.setStyle("font-weight:bold");
		activityField1.setRows(1);
		activityField1.setMold("select");
		activityField1.setName("type");
		KeyNamePair[] aListKeyNamePair = getActivity();
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {

			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]);
		}
		activityField1.setEnabled(true);
		activityField1.addActionListener(this);
		row1.appendCellChild(activityField1, 3);

		row1.appendCellChild(functionLabel, 1);
		functionLabel.setStyle("font-weight:bold");
		functionField.setRows(1);
		functionField.setMold("select");
		functionField.setName("type");
		KeyNamePair[] functionKeyNamePair = getfunction();
		functionField.setRows(1);
		functionField.setMold("select");
		ZKUpdateUtil.setWidth(functionField, "100%");
		for (int i = 0; i < functionKeyNamePair.length; i++) {
			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
		}
		functionField.setEnabled(true);
		functionField.addActionListener(this);
		row1.appendCellChild(functionField, 3);

		row1.appendCellChild(DocLabel, 1);
		DocField.setRows(1);
		DocField.setMold("select");
		KeyNamePair[] DocFieldKeyNamePair = getDocType();

		for (int i = 0; i < DocFieldKeyNamePair.length; i++) {
			DocField.appendItem(DocFieldKeyNamePair[i].getName(), DocFieldKeyNamePair[i]);
		}
		row1.appendCellChild(DocField, 3);
		DocField.addActionListener(this);
		DocField.setStyle("width:100%");
		DocLabel.setStyle("font-weight:bold");
		
		//Prova
		relode.setLabel("Reload");
		relode.addActionListener(this);
		relode.setStyle("color: green;font-weight:bold; width:100%");
		row1.appendCellChild(relode, 1);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				+ " where docbasetype in ('ARI','API') and ad_client_id=" + AD_Client_ID + " order by name ";
		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionList.clear();

		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Invoice");
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:77%; width:100%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);

		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:85%;top:88%;");
		form.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	Label lblInvno = new Label("Invoice Number");
	Label lblDate = new Label("Invoice Date");
	Label ccode = new Label("Customer Code");
	Label cname = new Label("Customer Name");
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

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();

		allInvList.clear();
		invLabelList.clear();
		allSelectField.setSelected(false);
		m_printbtnList.clear();
		m_AttchbtnList.clear();

		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:100%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);

		lblInvno.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblInvno, 2);
		lblInvno.addEventListener(Events.ON_CLICK, this);

		lblDate.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblDate, 2);
		lblDate.addEventListener(Events.ON_CLICK, this);

		t = new Label("Document Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);
		
		ccode.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(ccode, 2);
		ccode.addEventListener(Events.ON_CLICK, this);

		cname.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(cname, 3);
		cname.addEventListener(Events.ON_CLICK, this);
		
		lblammount.setValue("Invoice Amount ["+as.getC_Currency().getISO_Code()+"] ");
 		lblammount.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblammount, 2);
		lblammount.addEventListener(Events.ON_CLICK, this);

		t = new Label("Document Status");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Invoice Print");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Attachment");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Remarks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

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
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 9);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		TotalRow.appendCellChild(new Label(), 4);
		totalAmt = Env.ZERO;
		TotalField.setValue(df.format(totalAmt));
		TotalField.setStyle("font-weight: bold");

	}

	DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // dd-MM-yyyy

	private void addPanelINFO(Vector line, int sl) {

		int rec_ID = (Integer) line.get(0);
		String docStatus = "" + line.get(1);

		productColRow = productRows.newRow();

		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb, 1);

		MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), rec_ID, null);
		String datePay = dateFormat.format(inv.getDateAcct());
		MBPartner bp = new MBPartner(Env.getCtx(), inv.getC_BPartner_ID(), null);

		String aa = "";

		aa = inv.getDocumentNo();
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		invLabelList.add(t);

		aa = datePay;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = inv.getC_DocTypeTarget().getName();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);
		
		aa = String.valueOf(bp.getValue());
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = String.valueOf(bp.getName());
		productColRow.appendCellChild(new Label(aa), 3);

		DecimalFormat df = new DecimalFormat("##,##,###.##");
		df.setMinimumFractionDigits(2);
		
		BigDecimal amt  = inv.getGrandTotal();	
		int company_currency_ID = as.getC_Currency_ID();
		if ( inv.getC_Currency_ID() != company_currency_ID) { // BDT -> PO currency
			amt = MConversionRate.convert(Env.getCtx(), amt, inv.getC_Currency_ID(),
					company_currency_ID, inv.getDateAcct(), inv.getC_ConversionType_ID(),
					inv.getAD_Client_ID(), inv.getAD_Org_ID());
		}
		
		aa = df.format(amt);
		t = new Label(aa);
		productColRow.appendCellChild(t.rightAlign(), 2);
		totalAmt = totalAmt.add(amt);

		aa = docStatus;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		Button addBtn1 = new Button("Print");
		String tooltiptext = "Print Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:100%; left:01px; color: red;font-weight:bold");
		addBtn1.setEnabled(false);
		productColRow.appendCellChild(addBtn1, 2);
		m_printbtnList.add(addBtn1);

		Button attchbtn = new Button("Attachment");
		String tooltiptext1 = "Attachment";
		attchbtn.setTooltiptext(tooltiptext1);
		attchbtn.addEventListener(Events.ON_CLICK, this);
		attchbtn.setStyle("height: 20px; width:100%; left:01px; color: red;font-weight:bold");
		attchbtn.setEnabled(false);
		productColRow.appendCellChild(attchbtn, 2);
		m_AttchbtnList.add(attchbtn);

		aa = inv.getDescription();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

	} // addDisplay

	private ArrayList getallInvList() {
		ArrayList data1 = new ArrayList();
		String extrawheresql = "";
		Date date = null;
		Timestamp createdFrom = null;
		Timestamp createdTo = null;

		if (createdQFrom.getValue() != null && createdQTo.getValue() != null) {
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());

			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());

			extrawheresql = extrawheresql + " and ci.DateAcct::date between  '" + createdFrom + "'::date and '"+ createdTo + "'::date ";
		}
		if (m_C_BPartner_ID > 0) {
			extrawheresql = extrawheresql + " and ci.C_Bpartner_ID = " + m_C_BPartner_ID + " ";
		}
		if (C_BP_Group_ID > 0) {
			extrawheresql = extrawheresql + " and bp.C_BP_Group_ID =" + C_BP_Group_ID + " ";
		}
		if (C_DocType_ID > 0) {
			extrawheresql = extrawheresql + " and ci.C_DocTypeTarget_ID =" + C_DocType_ID + " ";
		}

		if (Segment_ID > 0) {
			extrawheresql = extrawheresql + " and exists (" + " select 1 from c_invoiceline cil "
					+ " where cil.C_Invoice_ID = ci.C_Invoice_ID " + " and cil.C_Activity_ID = " + Segment_ID + " ) ";
		}
		if (function_ID > 0) {
			extrawheresql = extrawheresql + " and exists (" + " select 1 from c_invoiceline cil "
					+ " where cil.C_Invoice_ID = ci.C_Invoice_ID " + " and cil.User1_ID = " + function_ID + " ) ";
		}

		String sqlOrderBy = "";
		if (orderBy != null && orderBy.equals("lblDate")) {
			sqlOrderBy = " ci.DateAcct asc ";
			if (lblDate_asc == 1)
				sqlOrderBy = " ci.DateAcct desc";
		} else if (orderBy != null && orderBy.equals("ccode")) {
			sqlOrderBy = " bp.value asc ";
			if (ccode_asc == 1)
				sqlOrderBy = " bp.value desc";
		} else if (orderBy != null && orderBy.equals("cname")) {
			sqlOrderBy = " bp.name asc ";
			if (cname_asc == 1)
				sqlOrderBy = " bp.name desc";
		} else if (orderBy != null && orderBy.equals("lblammount")) {
			sqlOrderBy = " ci.grandTotal asc ";
			if (lblammount_asc == 1)
				sqlOrderBy = " ci.grandTotal desc";
		} else if (orderBy != null && orderBy.equals("lblInvno")) {
			sqlOrderBy = " ci.DocumentNo asc ";
			if (lblInvno_asc == 1)
				sqlOrderBy = " ci.DocumentNo desc";
		} else {
			sqlOrderBy = " ci.DocumentNo desc ";
		}

		String sql = " Select ci.C_Invoice_ID "
				+ " , (select name from AD_Ref_List where  AD_Reference_ID=131 and value = ci.docstatus) "
				+ " from 	C_Invoice ci " + " join C_Bpartner bp on(bp.C_Bpartner_ID = ci.C_Bpartner_ID) "
				+ " where ci.AD_Org_ID = " + AD_Org_ID + " and ci.Docstatus='DR' ";

		if (extrawheresql != null && !extrawheresql.isBlank()) {
			sql = sql + extrawheresql;
		}
		sql = sql + " order by " + sqlOrderBy;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);

		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == lblDate) {

			orderBy = "lblDate";

			if (lblDate_asc == 0)
				lblDate_asc = 1;
			else
				lblDate_asc = 0;

			viewData();

		} else if (source == ccode) {

			orderBy = "ccode";

			if (ccode_asc == 0)
				ccode_asc = 1;
			else
				ccode_asc = 0;

			viewData();

		} else if (source == cname) {

			orderBy = "cname";

			if (cname_asc == 0)
				cname_asc = 1;
			else
				cname_asc = 0;

			viewData();

		} else if (source == lblInvno) {

			orderBy = "lblInvno";

			if (lblInvno_asc == 0)
				lblInvno_asc = 1;
			else
				lblInvno_asc = 0;

			viewData();

		} else if (source == lblammount) {

			orderBy = "lblammount";

			if (lblammount_asc == 0)
				lblammount_asc = 1;
			else
				lblammount_asc = 0;

			viewData();
		} else if (source == activityField1) {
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
		} else if (m_printbtnList.contains(source)) {

			int loc = m_printbtnList.indexOf(source);
			Vector line = (Vector) allInvList.get(loc);
			int C_Invoice_ID = (Integer) line.get(0);

			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			if (cb.isSelected() == false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to Print .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, get_TrxName());

			try {
				FDialog.ask(m_WindowNo, form, "Print", "Do you want to Print Invoice- " + inv.getDocumentNo() + "?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										printReport(inv.getC_DocType_ID(), C_Invoice_ID, inv.getDocumentNo());
									} catch (Exception e) {
										// TODO: handle exception
									}
								}
							}
						});
			} catch (Exception e1) {
				// TODO: handle exception
			}
		} else if (m_AttchbtnList.contains(source)) {

			int loc = m_AttchbtnList.indexOf(source);
			Vector line = (Vector) allInvList.get(loc);
			int C_Invoice_ID = (Integer) line.get(0);

			int AD_Table_ID = MInvoiceExt.Table_ID;
			int AD_Attachment_ID = 0;
			WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID, C_Invoice_ID, null);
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
			for (int i = 0; i < allInvList.size(); i++) {
				Vector line = (Vector) allInvList.get(i);
				int C_Invoice_ID = (Integer) line.get(0);

				Label ordrLabel = (Label) invLabelList.get(i);

				if (source == ordrLabel) {
					if (!isSelectionSelected(m_selectionList.get(i))) {
						FDialog.error(m_WindowNo, form, "FillMandatory", " Invoice Not Selected ");
						return;
					}
					if (C_Invoice_ID > 0) {
						WInvLineListViewOnly ss = new WInvLineListViewOnly(m_WindowNo, C_Invoice_ID, null);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							@Override
							public void onEvent(Event event) throws Exception {
							}
						});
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

		} 
		// by prova
		else if (source == relode) {
			viewData();
		}
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			inv_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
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
	 * @param source JCheckBox or JRadioButton
	 */

	private void inv_isCheck() {
		try {

			boolean isselection = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isselection = true;
					Vector line = (Vector) allInvList.get(i);
					int rec_ID = (Integer) line.get(0);
					MInvoice inv = new MInvoice(Env.getCtx(), rec_ID, get_TrxName());
					String isPeriodOpen = isPeriodOpen(inv.getDateAcct());
					if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
						isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen + " for Inv- "
								+ inv.getDocumentNo();
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						return;
					}
				}
			}

			if (!isselection) {
				FDialog.error(m_WindowNo, form, "Error", "No record Selected.");
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to Complete Invoice?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										cmd_Save();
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

	private void cmd_Save() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Boolean IsCommit = true;
		String errMsg = "";
		String successMsg = "";
		String invNo = "";

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				try {
					IsCommit = true;
					trx = null;
					trx = Trx.get(Trx.createTrxName("WApprovalWorkflow"), true);
					trx.start();

					if (trx.isActive()) {
						set_TrxName(trx.getTrxName());
					} else { // Transaction is not active
						errMsg = errMsg + "<font color=red>Error :Transaction: " + get_TrxName()
								+ " is unable to Active.Please try again after 5 Minutes.</font>";
						if (trx != null) {
							trx.close();
							set_TrxName(null);
						}
						FDialog.info(m_WindowNo, form, errMsg + "<br>" + "Data Not Save");
						return;
					}

					if (trx.isActive()) {
						set_TrxName(trx.getTrxName());
						//

						Vector line = (Vector) allInvList.get(i);
						int rec_ID = (Integer) line.get(0);
						MInvoice inv = new MInvoice(Env.getCtx(), rec_ID, get_TrxName());
						invNo = inv.getDocumentNo();

						if (IsCommit) {
							boolean isProcessed = inv.processIt(inv.DOCACTION_Complete);
							if (isProcessed == false) {
								IsCommit = false;
								if (errMsg.length() > 0) {
									errMsg = " Not Completed Invoice : " + invNo + " ";
								} else {
									errMsg = errMsg + "," + invNo + " ";
								}
							} else {
								if (!inv.save()) {
									IsCommit = false;
									if (errMsg.length() > 0) {
										errMsg = errMsg + "," + invNo + " ";
									} else {
										errMsg = " Not Completed Invoice : " + invNo + " ";
									}
								} else {
									if (successMsg.length() > 0) {
										successMsg = successMsg + "," + invNo + " ";
									} else {
										successMsg = " Completed Invoice : " + invNo + " ";
									}
								}
							}
						}

						//
						if (IsCommit == true) {
							trx.commit();
						} else {
							isSave = false;
							IsCommit = false;
							try {
								trx.rollback();
							} catch (Exception e1) {
								System.out.println("trx Rollback Excep" + e1.getMessage());
								FDialog.info(m_WindowNo, form, "info", e1.getMessage());
							}
						}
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
					FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
				} finally {
					if (trx != null) {
						trx.close();
						trx = null;
					}
				}
			}
		}
		// final message and clear panel
		FDialog.info(m_WindowNo, form, "info", successMsg + "<br>" + errMsg);
		clearAll();
	}

	private void clearAll() {
		viewData();
	}

	private void cmd_selection(Object source) {
		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				Button attchbtn = (Button) m_AttchbtnList.get(i);
				Button printbtn = (Button) m_printbtnList.get(i);
				cb.setSelected(isSelectionSelected(source));
				attchbtn.setEnabled(isSelectionSelected(source));
				printbtn.setEnabled(isSelectionSelected(source));
			}
		}

		if (m_selectionList.contains(source)) {
			int loc = m_selectionList.indexOf(source);

			Button attchbtn = (Button) m_AttchbtnList.get(loc);
			Button printbtn = (Button) m_printbtnList.get(loc);

			attchbtn.setEnabled(isSelectionSelected(source));
			printbtn.setEnabled(isSelectionSelected(source));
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

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			viewData();
		}

		else if (name.equals("C_BPartner_ID")) {
			m_C_BPartner_ID = 0;
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
			}
			viewData();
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
			printReport(doc_ID, "Receive/Payment Voucher");

		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int M_Movement_ID, String reportname) {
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
		m_pi.setRecord_ID(M_Movement_ID);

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
}
