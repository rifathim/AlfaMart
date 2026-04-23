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

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MRequisition;
import org.compiere.model.MRfQ;
import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
import org.compiere.wf.MWFProcess;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.model.MProformaInvoice;
import org.sysnova.model.MProformaInvoiceLine;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.X_T_LcPILine;
import org.sysnova.model.X_T_LetterOfCredit;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Html;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;

public class WApprovalWorkflow extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WApprovalWorkflow.class);

	private ArrayList m_selectionList = new ArrayList();
	// private ArrayList mrList = new ArrayList();
	// private ArrayList all_activityList = new ArrayList();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	// private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;

	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = "WApprovalWorkflow";
	private int AD_Org_ID = 0;

	private String info = "";

	// ====================== Groupbox And Panel ======================

	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();

	private Groupbox grpReceivePanel = new Groupbox();

	Grid advLayout = new Grid();
	Rows advRows = advLayout.newRows();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Grid productLayout1 = new Grid();
	Rows productRows1 = productLayout1.newRows();

	Grid forwardLayout = new Grid();
	Rows forwardRows = forwardLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row productColRow1 = null;

	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();

	Row issueProductRow = null;
	Row issueProductColRow = null;

	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();

	Row rcvProductRow = null;
	Row rcvProductColRow = null;

	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel billCheckPanel = new Panel();
	Panel forwardPanel = new Panel();
	Panel advPanel = new Panel();

	Panel issueDataListPanel = new Panel();
	Panel rcvDataListPanel = new Panel();

	// ============================ Header Part PO Info============================

	private Label pOrgLabel = new Label("Org");
	private Label pOrgField = new Label();

	private Label searchBPLabel = new Label("BP");
	private WSearchEditor searchBPField = null;

	private Label searchDocTypeLabel = new Label("Document Type");
	private Listbox searchDocTypeField = new Listbox();

	private Label rcvDateFromLabel = new Label("Date From");
	private WDateEditor rcvDateFromField = new WDateEditor();

	private Label rcvDateToLabel = new Label("Date To");
	private WDateEditor rcvDateToField = new WDateEditor();

	private Label searchDocNoLabel = new Label("Document No");
	private Textbox searchDocNoField = new Textbox();

	private Label searchAmtLabel = new Label("Amount");
	private WNumberEditor searchAmtField = new WNumberEditor();

	// ============================ Header Part Bill Submission
	// Info============================
	private Label docTypeLabel = new Label("Document Info");
	private Label docTypeField = new Label();

	private Label docNoLabel = new Label("Document No");
	private Label docNoField = new Label();

	private Label lHistory = new Label("Approval History");
	private Html fHistory = new Html();

	private Label answerLabel = new Label("Approve");
	private Listbox answerField = new Listbox();

	private Label msgLabel = new Label("Message");
	private Textbox msgField = new Textbox();

	private Label amountLabel = new Label("Amount");
	private Label amountField = new Label();

	private Label forwardLabel = new Label("Forward To");
	private Listbox forwardField = new Listbox();

	private Label totalDocLabel = new Label("Total Document ");
	private Label totalDocField = new Label();

	Button detailBtn = null;

	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 2.1 2010/12/23";

	int search_DocType_ID = 0;
	int search_BPartner_ID = 0;
	BigDecimal searchAmt = null;
	int searchBy_ID = 0;
	String searchDocumentno = null;
	String orderBy = null;
	int answer_ID = 0;
	private MColumn m_column = null;
	private int m_AD_Org_ID = 0;
	int doctype_asc = 0;
	int rcvDate_asc = 0;
	int docNo_asc = 0;
	int bp_asc = 0;
	int amt_asc = 0;
	int prepared_asc = 0;

	int AD_User_ID = 0;
	int forwardTo_ID = 0;

	int orgID = 0;
	int C_Invoice_ID = 0;
	Boolean isComplete = false;

	private ArrayList m_activity_List = new ArrayList();
	int m_AD_WF_Activity_ID = 0;
	MWFActivity m_activity = null;

	Label otherInfoLabel = new Label("Other Info");
	Label otherInfoField = new Label("");
	// ==============by ayesha
	Button printBtn = null;
	Button attachmentBtn = null;
	Button recommendWinner = null;
	int approverCnt = 0;
	Button approvalHistoryBtn = null;
	Button LastPOHistoryBtn = null;
	// end
	//
	int vettingUser_ID = 0;
	Label vettingLbl = new Label("Vetting");
	Label vettingField = new Label();

	public WApprovalWorkflow() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();

			createSelectionPanel();
			createMainPanel();
			addReceiveLines();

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

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		// billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		searchBPField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		searchBPField.addValueChangeListener(this);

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
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("height:16%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);

		grpReceivePanel.setStyle("height:58%; width:100%;   top:16%;  background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);

		grpbillInfo.setStyle("height:20%; width:99%; top:74%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);

		confirmPanel.setStyle("height:15px; width:14%;position:absolute; left:65%;top:94.5%; overflow:auto");
		form.appendChild(confirmPanel);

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

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);

		Caption caption = new Caption("Search Option");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpHeaderPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background:#F5F5F5");

		row1.appendCellChild(totalDocLabel, 1);
		row1.appendCellChild(totalDocField, 2);
		totalDocField.setValue("" + getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold");
		totalDocField.setStyle("font-weight:bold;color:blue;font-size:12px");
		ZKUpdateUtil.setWidth(totalDocField, "100%");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(), 2);
		orgField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		row1.appendCellChild(rcvDateFromLabel, 1);
		row1.appendCellChild(rcvDateFromField.getComponent(), 2);
		rcvDateFromLabel.setStyle("font-weight:bold");
		rcvDateFromField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(rcvDateFromField.getComponent(), "100%");

		row1.appendCellChild(rcvDateToLabel, 1);
		row1.appendCellChild(rcvDateToField.getComponent(), 2);
		rcvDateToLabel.setStyle("font-weight:bold");
		rcvDateToField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(rcvDateToField.getComponent(), "100%");

		row1 = rows.newRow();
		row1.setStyle("background:#F5F5F5");

		row1.appendCellChild(searchDocTypeLabel, 1);
		searchDocTypeLabel.setStyle("font-weight:bold");

		row1.appendCellChild(searchDocTypeField, 2);
		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");

		KeyNamePair[] searchByFieldKeyNamePair = getDocType();

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++) {
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);
		}
		searchDocTypeField.addActionListener(this);
		ZKUpdateUtil.setWidth(searchDocTypeField, "100%");

		row1.appendCellChild(searchBPLabel, 1);
		searchBPLabel.setStyle("font-weight:bold");
		row1.appendCellChild(searchBPField.getComponent(), 2);
		ZKUpdateUtil.setWidth(searchBPField.getComponent(), "100%");

		row1.appendCellChild(searchDocNoLabel, 1);
		row1.appendCellChild(searchDocNoField, 2);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		searchDocNoField.setWidth("98%");
		ZKUpdateUtil.setWidth(searchDocNoField, "100%");

		row1.appendCellChild(searchAmtLabel, 1);
		row1.appendCellChild(searchAmtField.getComponent(), 2);
		searchAmtField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(searchAmtField.getComponent(), "100%");
		searchAmtLabel.setStyle("font-weight:bold");
		searchAmtLabel.setWidth("98%");

		grpHeaderPanel.appendChild(caption);
		Caption title = new Caption("Approval Document");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");
		/// productColRow.setSpans("1,1,1,2,1");

		productColRow.appendCellChild(docNoLabel, 2);
		productColRow.appendCellChild(docNoField, 1);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");

		productColRow.appendCellChild(docTypeLabel, 2);
		productColRow.appendCellChild(docTypeField, 2);
		docTypeLabel.setStyle("font-weight:bold");

		// productColRow.appendChild(otherInfoLabel);
		// productColRow.appendChild(otherInfoField);
		// otherInfoLabel.setStyle("font-weight:bold");

		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100%;font-size:12px;font-weight:bold;color: #003153;");
		productColRow.appendCellChild(detailBtn, 2);

		// =========by ayesha
		printBtn = new Button("Print");
		printBtn.setTooltiptext("Print Document");
		printBtn.addEventListener(Events.ON_CLICK, this);
		printBtn.setImage(ThemeManager.getThemeResource("images/Print16.png"));
		printBtn.setStyle("height: 10px; width:100%;font-size:12px;font-weight:bold;color:#003153");
		productColRow.appendCellChild(printBtn, 2);
		// printBtn.setEnabled(false);
		
 		productColRow.appendCellChild(vettingLbl, 1);
		productColRow.appendCellChild(vettingField, 2);
		vettingLbl.setStyle("font-weight:bold;color:blue");

		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");

		productColRow.appendCellChild(new Label(), 2);

		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press For Attachment.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		attachmentBtn.setEnabled(false);
		attachmentBtn.setStyle("height: 7.5px; width:100%;font-size:12px;font-weight:bold;color:#003153");
		productColRow.appendCellChild(attachmentBtn, 2);

		recommendWinner = new Button("Recommend Winner");
		// recommendWinner.setTooltiptext("Press For Attachment.");
		recommendWinner.addEventListener(Events.ON_CLICK, this);
		// recommendWinner.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		recommendWinner.setEnabled(false);
		recommendWinner.setStyle("height: 7.5px; width:100%;font-size:12px;font-weight:bold;color:#003153");
		productColRow.appendCellChild(recommendWinner, 2);
		// =========by ayesha

		approvalHistoryBtn = new Button("Approval History");
		approvalHistoryBtn.setTooltiptext("Press For Approval History.");
		approvalHistoryBtn.addEventListener(Events.ON_CLICK, this);
		approvalHistoryBtn.setImage(ThemeManager.getThemeResource("images/History16.png"));
		approvalHistoryBtn.setEnabled(false);
		approvalHistoryBtn.setStyle("height: 7.5px; width:100%;font-size:12px;font-weight:bold;color:#003153");
		productColRow.appendCellChild(approvalHistoryBtn, 2);
		//
		LastPOHistoryBtn = new Button("Last PO History");
		LastPOHistoryBtn.setTooltiptext("Press For Approval History.");
		LastPOHistoryBtn.addEventListener(Events.ON_CLICK, this);
		LastPOHistoryBtn.setImage(ThemeManager.getThemeResource("images/History16.png"));
		LastPOHistoryBtn.setEnabled(false);
		LastPOHistoryBtn.setStyle("height: 7.5px; width:100%;font-size:12px;font-weight:bold;color:#003153");
		productColRow.appendCellChild(LastPOHistoryBtn, 2);
		//

		/*
		 * productColRow = productRows.newRow();
		 * 
		 * productColRow.appendCellChild(lHistory, 2);
		 * productColRow.appendCellChild(fHistory, 10);
		 * lHistory.setStyle("font-weight:bold"); lHistory.setWidth("100%");
		 */

		productColRow = productRows.newRow();
		productColRow.appendCellChild(answerLabel, 1);
		answerLabel.setStyle("font-weight:bold;color: #FB2C36   ");

		productColRow.appendCellChild(answerField, 1);
		answerField.setRows(1);
		answerField.setMold("select");
		ArrayList<KeyNamePair> alist = new ArrayList<KeyNamePair>();
		alist.add(new KeyNamePair(-1, "-Select-"));
		alist.add(new KeyNamePair(1, "Yes"));
		alist.add(new KeyNamePair(2, "No"));
		KeyNamePair[] retValue = new KeyNamePair[alist.size()];
		alist.toArray(retValue);
		KeyNamePair[] answerKeyNamePair = retValue;

		for (int i = 0; i < answerKeyNamePair.length; i++) {
			answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
		}
		answerField.addActionListener(this);
		answerField.setWidth("98%");

		// productColRow = productRows.newRow();
		productColRow.appendCellChild(msgLabel, 1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField, 8);
		msgField.setWidth("98%");
		msgField.setMultiline(true);

		// productColRow = productRows.newRow();
		productColRow.appendCellChild(forwardLabel, 1);
		forwardLabel.setStyle("font-weight:bold;");

		productColRow.appendCellChild(forwardField, 2);
		forwardField.setRows(1);
		forwardField.setMold("select");
		forwardField.setWidth("98%");
		forwardField.addActionListener(this);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  "
				+ " WHERE  isActive='Y' and docbasetype in ('SOO', 'POR','POO') and AD_Client_ID=" + AD_Client_ID
				+ " ORDER BY name"; // 17 June 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	private int getUserActivitiesCount() {
		int totalActivity = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = " SELECT 	count(AD_WF_Activity_ID) as total_activity" + " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join C_Payment pay on (tb.tablename = 'C_Payment' and pay.C_Payment_ID = a.record_ID)" // ===Ayesha
																												// for
																												// C_Payment
																												// table
				+ " Left Join C_RFQ rf on (tb.tablename = 'C_RfQ' and rf.C_RFQ_ID = a.record_ID)"
				+ " Left Join C_Invoice  inv on (tb.tablename = 'C_Invoice' and inv.C_Invoice_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ "  when tb.tablename = 'C_Payment' then pay.C_Payment_ID " // ===Ayesha for C_Payment table
				+ "  when tb.tablename = 'C_RfQ' then rf.C_RFQ_ID "
				+ "  when tb.tablename = 'C_Invoice' then inv.C_Invoice_ID " // ===Ayesha for C_Payment table
				+ " end) is not null";

		// MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		// sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_User_ID);

			rs = pstmt.executeQuery();
			while (rs.next()) {
				totalActivity = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return totalActivity;
	} // loadActivities

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source == searchDocTypeField) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			search_DocType_ID = 0;
			ListItem listitemproduct = searchDocTypeField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				search_DocType_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
			addReceiveLines();
		}
		// =========by ayesha
		else if (source == printBtn) { // reqButton
			if (m_AD_WF_Activity_ID > 0) {
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;

				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
					if (table.getTableName().equals("T_Bill_Checking")) {
					}
					if (table.getTableName().equals("C_Order")) {
						MOrder order = new MOrder(Env.getCtx(), m_activity.getRecord_ID(), null);
						if (!order.isSOTrx())
							printReport(m_activity.getRecord_ID(), "Purchase Order Print Format", table.getTableName());
						else {

							String sql = " Select C_Order_ID from t_odapproval where C_Order_ID = "
									+ m_activity.getRecord_ID() + " fetch first row only"; // t_odapproval
							int rec_ID = DB.getSQLValue(null, sql);
							if (rec_ID > 0)
								/// printReport(m_activity.getRecord_ID(),"Over Due (OD)
								/// Approval",table.getTableName() );
								printReport(m_activity.getRecord_ID(), "Over Due (OD) Approval Print Format",
										table.getTableName());
							// printReport(m_activity.getRecord_ID(),"OD Approval",table.getTableName() );
						}

					}
					if (table.getTableName().equals("C_RfQ")) {
						printReport(m_activity.getRecord_ID(), "Comparative Statement", table.getTableName());
					}
					if (table.getTableName().equals("M_Requisition")) {
						// MOrder order=new MOrder(Env.getCtx(),m_activity.getRecord_ID(),null);
						printReport(m_activity.getRecord_ID(), "Purchase Requisition", table.getTableName());
					}
				}
			} else {
				return;
			}
		} else if (source == LastPOHistoryBtn) {

			if (m_AD_WF_Activity_ID > 0) {
				WReqLineViewEdit reqLineView = new WReqLineViewEdit(m_WindowNo, m_activity.getRecord_ID(), null);
				reqLineView.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
					public void onEvent(Event event) throws Exception {
					}
				});
			}
		}
		//
		else if (source == approvalHistoryBtn) { // reqButton
			if (m_AD_WF_Activity_ID > 0) {
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;

				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);

					if (table.getTableName().equals("C_RfQ")) {
						printReport(m_activity.getRecord_ID(), "RFQ Approval History", table.getTableName());
					}
					if (table.getTableName().equals("M_Requisition")) {
						printReport(m_activity.getRecord_ID(), "Requisition Approval History", table.getTableName());
					}
				}
			} else {
				return;
			}
		} else if (source == recommendWinner) {

			if (m_AD_WF_Activity_ID > 0) {
				if (m_activity == null)
					return;

				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
					if (table.getTableName().equals("C_RfQ")) {
						MRfQ rfq = new MRfQ(Env.getCtx(), m_activity.getRecord_ID(), null);

						WMBViewResponseLineForSelectWinner reponseInfo = new WMBViewResponseLineForSelectWinner(
								rfq.get_ID(), "RFQ Response", m_WindowNo);
						reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							public void onEvent(Event event) throws Exception {
							}
						});

					}
				}
			} else {
				return;
			}
		} else if (source == attachmentBtn) {
			if (m_AD_WF_Activity_ID > 0) {
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;

				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
					if (table.getTableName().equals("T_Bill_Checking")) {
					}
					if (table.getTableName().equals("C_Order")) {
						int AD_Table_ID = MOrder.Table_ID;
						int AD_Attachment_ID = 0;
						// new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID ,
						// m_activity.getRecord_ID(),null);
						WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID,
								m_activity.getRecord_ID(), null);
						form.appendChild(viewAttach);
						LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");
					}
					if (table.getTableName().equals("M_Requisition")) {
						int AD_Table_ID = MRequisition.Table_ID;
						int AD_Attachment_ID = 0;
						// new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID ,
						// m_activity.getRecord_ID(),null);
						WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID,
								m_activity.getRecord_ID(), null);
						form.appendChild(viewAttach);
						LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");

					}
				}
			} else {
				return;
			}
		} else if (source == searchDocNoField) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;
			searchDocumentno = searchDocNoField.getValue();
			addReceiveLines();
		} else if (source == detailBtn) { // reqButton
			if (m_AD_WF_Activity_ID > 0) {
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;

				if (m_activity.getAD_Table_ID() == MRequisition.Table_ID) {
					WViewEditRequisition ss = new WViewEditRequisition(m_WindowNo, m_activity.getRecord_ID(), null);

					ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
						@Override
						public void onEvent(Event event) throws Exception {
						}
					});
				} else {
					AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
				}
			} else {
				return;
			}
		} else if (source == ldocType) {
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			orderBy = "ldocType";
			addReceiveLines();
			if (doctype_asc == 0)
				doctype_asc = 1;
			else
				doctype_asc = 0;
		} else if (source == ldocNo) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			orderBy = "ldocNo";
			addReceiveLines();
			if (docNo_asc == 0)
				docNo_asc = 1;
			else
				docNo_asc = 0;
		} else if (source == lBP) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;
			orderBy = "lBP";
			addReceiveLines();
			if (bp_asc == 0)
				bp_asc = 1;
			else
				bp_asc = 0;
		} else if (source == lAmt) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			prepared_asc = 0;

			orderBy = "lAmt";
			addReceiveLines();

			if (amt_asc == 0)
				amt_asc = 1;
			else
				amt_asc = 0;
		} else if (source == lPreparedBy) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;

			orderBy = "lPreparedBy";
			addReceiveLines();
			if (prepared_asc == 0)
				prepared_asc = 1;
			else
				prepared_asc = 0;
		} else if (source == lrcvDate) {
			doctype_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			orderBy = "lrcvDate";
			addReceiveLines();

			if (rcvDate_asc == 0)
				rcvDate_asc = 1;
			else
				rcvDate_asc = 0;
		} else if (source == lrcvOrg) {
			doctype_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			orderBy = "lrcvOrg";
			addReceiveLines();

			if (lrcvOrg_asc == 0)
				lrcvOrg_asc = 1;
			else
				lrcvOrg_asc = 0;
		} else if (source == answerField) {
			answer_ID = 0;
			ListItem listitemproduct = answerField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				answer_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
		} else if (source == forwardField) {
			forwardTo_ID = 0;
			ListItem listitemproduct = forwardField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				forwardTo_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
		}

		// ============End on 2019-10-06 by Shusmita for Security Deposit
		// Toggle Qty Enabled
		else if (source instanceof Checkbox || source instanceof Radio) {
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

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isComplete = false;
			if (isEntered == false) {
				isEntered = true;
				move_isCheck();
			}
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private ArrayList getUserActivities() {

		String sqlCondition = "";
		String sqlOrderBy = " activityCreatedDate ";

		if (search_DocType_ID > 0) {
			sqlCondition = sqlCondition + " and docType_ID = " + search_DocType_ID;
		}

		if (search_BPartner_ID > 0) {
			sqlCondition = sqlCondition + " and  C_BPartner_ID = " + search_BPartner_ID;
		}
		if (searchAmt != null) {
			sqlCondition = sqlCondition + " and  amount = " + searchAmt;
		}
		if (searchDocumentno != null && !searchDocumentno.equals("")) {
			sqlCondition = sqlCondition + " and  documentno = '" + searchDocumentno + "'";
		}

		Timestamp rcvDateFrom = (Timestamp) rcvDateFromField.getValue();
		Timestamp rcvDateTo = (Timestamp) rcvDateToField.getValue();

		if (rcvDateFrom != null) {
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
			sqlCondition = sqlCondition + " and  activityCreatedDate > '" + prevDay + "'";
		}
		if (rcvDateTo != null) {
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
			sqlCondition = sqlCondition + " and  activityCreatedDate < '" + nextDay + "'";
		}

		if (m_AD_Org_ID > 0) {
			sqlCondition = sqlCondition + " and  AD_Org_ID = " + m_AD_Org_ID;
		}
		// =============Order by =====

		if (orderBy != null && orderBy.equals("ldocType")) {
			sqlOrderBy = " docTypeName asc ";
			if (doctype_asc == 1)
				sqlOrderBy = " docTypeName desc";
		} else if (orderBy != null && orderBy.equals("ldocNo")) {
			sqlOrderBy = " documentno asc ";
			if (docNo_asc == 1)
				sqlOrderBy = " documentno desc";
		} else if (orderBy != null && orderBy.equals("lBP")) {
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1)
				sqlOrderBy = " bpname desc";
		} else if (orderBy != null && orderBy.equals("lAmt")) {
			sqlOrderBy = " amount asc ";
			if (amt_asc == 1)
				sqlOrderBy = " amount desc";
		} else if (orderBy != null && orderBy.equals("lPreparedBy")) {
			sqlOrderBy = " preparedBy_name asc ";
			if (prepared_asc == 1)
				sqlOrderBy = " preparedBy_name desc";

		} else if (orderBy != null && orderBy.equals("lrcvDate")) {
			sqlOrderBy = " activityCreatedDate asc ";
			if (rcvDate_asc == 1)
				sqlOrderBy = " activityCreatedDate desc";
		} else if (orderBy != null && orderBy.equals("lrcvOrg")) {
			sqlOrderBy = " ad_org_ID asc ";
			if (lrcvOrg_asc == 1)
				sqlOrderBy = " ad_org_ID desc";
		}
		// =======

		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300,
				Env.getAD_Client_ID(Env.getCtx()));
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
				+ " ,ad_org_ID " + " From (" + " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_DocType_ID when tb.tablename = 'M_Requisition' then rq.C_DocType_ID "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_DocType_ID "
				+ "   when tb.tablename = 'C_Payment' then pay.C_DocType_ID    " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.C_DocType_ID "

				+ "   when tb.tablename = 'C_Invoice' then inv.C_DocType_ID    " // ===Ayesha for C_Payment table

				+ " end) as docType_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.documentno when tb.tablename = 'M_Requisition' then rq.documentno "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.documentno "
				+ " when tb.tablename = 'C_Payment' then pay.documentno " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.documentno "

				+ " when tb.tablename = 'C_Invoice' then inv.documentno " // ===Ayesha for C_Payment table

				+ " end) as documentno" + " ,(case 	when tb.tablename = 'C_Order' then ordr.C_BPartner_ID  "
				+ " when tb.tablename = 'M_Requisition' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=rq.AD_User_ID)"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_BPartner_ID"
				+ " when tb.tablename = 'C_Payment' then pay.C_BPartner_ID " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.C_BPartner_ID "

				+ " when tb.tablename = 'C_Invoice' then inv.C_BPartner_ID " // ===Ayesha for C_Payment table

				+ " end) as C_BPartner_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.grandtotal when tb.tablename = 'M_Requisition' then rq.totallines"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.net_payable "
				+ " when tb.tablename = 'C_Payment' then pay.payamt " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_Invoice' then inv.grandtotal " // ===Ayesha for C_Payment table

				+ " end) as amount"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.createdby  when tb.tablename = 'M_Requisition' then rq.createdby"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.checked_by_ID "
				+ " when tb.tablename = 'C_Payment' then pay.createdby " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.createdby "

				+ " when tb.tablename = 'C_Invoice' then inv.createdby " // ===Ayesha for C_Payment table

				+ " end) as preparedby_ID "
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.ad_org_ID  when tb.tablename = 'M_Requisition' then rq.ad_org_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.ad_org_ID"
				+ " when tb.tablename = 'C_Invoice' then inv.ad_org_ID " // ===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.ad_org_ID " // ===Ayesha for C_Payment table

				+ "  end) as ad_org_ID"

				+ " FROM 	AD_WF_Activity a " + " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join C_Payment pay on (tb.tablename = 'C_Payment' and pay.C_Payment_ID = a.record_ID)" // ===Ayesha
																												// for
																												// C_Payment
																												// table
				+ " Left Join C_RFQ rf on (tb.tablename = 'C_RfQ' and rf.C_RFQ_ID = a.record_ID)"

				+ " Left Join C_Invoice inv on (tb.tablename = 'C_Invoice' and inv.C_Invoice_ID = a.record_ID)" // ===Ayesha
																												// for
																												// C_Payment
																												// table

				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ " when tb.tablename = 'C_Payment' then pay.C_Payment_ID  " // ===Ayesha for C_Payment table
				+ "	when tb.tablename = 'C_RfQ' then rf.C_RfQ_ID"

				+ " when tb.tablename = 'C_Invoice' then inv.C_Invoice_ID  " // ===Ayesha for C_Payment table
				+ " end) is not null"

				+ " ORDER BY a.Created ) main" + " where 1=1 " + sqlCondition + " order by " + sqlOrderBy;

		// int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_User_ID);
			/*
			 * pstmt.setInt (2, AD_User_ID); pstmt.setInt (3, AD_User_ID); pstmt.setInt (4,
			 * AD_User_ID);
			 */
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // ==AD_WF_Activity_ID
				line.add(rs.getInt(2)); // == docType_ID
				line.add(rs.getString(3)); // === documentno
				line.add(rs.getInt(4)); // ==== C_BPartner_ID
				line.add(rs.getInt(5)); // ==== preparedby_ID
				line.add(rs.getBigDecimal(6)); // ===amount
				line.add(rs.getTimestamp(7)); // ===activityCreatedDate

				line.add(rs.getInt(11)); // ==== org_ID
				// list.add (rs.getInt(1));
				list.add(line);

				if (list.size() > MAX_ACTIVITIES_IN_LIST && MAX_ACTIVITIES_IN_LIST > 0) {
					log.warning("More then 300 Activities - ignored");
					break;
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return list;
	} // loadActivities

	Label ldocType = new Label("Document Type");
	Label ldocNo = new Label("Document No");
	Label lBP = new Label("Business Partner");
	Label lAmt = new Label("Amount (BDT) ");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Receive Date");

	Label lrcvOrg = new Label("Organization");
	int lrcvOrg_asc = 0;

	public void addReceiveLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}

		m_selectionList.clear();
		// mrList.clear();
		// all_activityList.clear();

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		lrcvOrg.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvOrg, 2);
		lrcvOrg.addEventListener(Events.ON_CLICK, this);

		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvDate, 2);
		lrcvDate.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document Type");
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocType, 2);
		ldocType.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocNo, 2);
		ldocNo.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Business Partner");
		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP, 2);
		lBP.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lAmt, 2);
		lAmt.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lPreparedBy, 2);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		Label expectedDate = new Label("Sales Type"); // Expected Date
		expectedDate.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(expectedDate, 2);
		// lPreparedBy.addEventListener(Events.ON_CLICK, this);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Documents waiting for approval";

		m_activity_List.clear();
		m_activity_List = getUserActivities();
		for (int i = 0; i < m_activity_List.size(); i++) {
			// int m_activity_ID=(Integer)m_activity_List.get(i);
			Vector line = (Vector) m_activity_List.get(i);
			addDisplay(i + 1, line);
		}

		// ==============Clear Selected Part ==============
		m_AD_WF_Activity_ID = 0;
		m_activity = null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardTo_ID = 0;
		msgField.setValue(null);
		fHistory.setContent("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID = 0;
		answerField.setValue(null);
		otherInfoField.setValue("");

		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines

	public void addDisplay(int sl, Vector aline) // int activity_ID
	{
		rcvProductColRow = rcvProductRows.newRow();

		int activity_ID = (Integer) aline.get(0);
		int doctype_ID = (Integer) aline.get(1);
		String documentno = (String) aline.get(2);
		int bp_ID = (Integer) aline.get(3);
		int preparedBy_ID = (Integer) aline.get(4);
		BigDecimal payAmt = (BigDecimal) aline.get(5);
		Timestamp rcvDate = (Timestamp) aline.get(6);
		int org_ID = (Integer) aline.get(7);

		// Vector line =new Vector();

		MWFActivity activity = new MWFActivity(Env.getCtx(), activity_ID, null);
		MTable table = new MTable(Env.getCtx(), activity.getAD_Table_ID(), null);
		MDocType dt = null;
		MBPartner partner = null;
		MBPartner preparedBy = null;
		MUser puser = null;

		if (doctype_ID > 0)
			dt = new MDocType(Env.getCtx(), doctype_ID, null);
		if (bp_ID > 0)
			partner = new MBPartner(Env.getCtx(), bp_ID, null);
		if (preparedBy_ID > 0) {
			puser = new MUser(Env.getCtx(), preparedBy_ID, null);
			if (puser.getC_BPartner_ID() > 0)
				preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
		}

		Checkbox cb = new Checkbox();
		// cb.setImage("/images/Cancel16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		rcvProductColRow.appendCellChild(cb, 1);
		m_selectionList.add(cb);

		Label serialNolabel = new Label();
		serialNolabel.setValue("" + sl);
		rcvProductColRow.appendCellChild(serialNolabel, 1);

		Label orgLabel = new Label();
		orgLabel.setValue("");
		rcvProductColRow.appendCellChild(orgLabel, 2);

		Label rcvDatelabel = new Label();
		// rcvDatelabel.setValue(""+rcvDate);
		DateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
		String dateString2 = dateFormat2.format(rcvDate).toString();
		rcvDatelabel.setValue("" + dateString2);
		rcvProductColRow.appendCellChild(rcvDatelabel, 2);

		Label docTypelabel = new Label();
		docTypelabel.setValue("");
		rcvProductColRow.appendCellChild(docTypelabel, 2);

		Label docNolabel = new Label();
		docNolabel.setValue("");
		docNolabel.setValue("" + documentno);
		rcvProductColRow.appendCellChild(docNolabel, 2);

		Label bplabel = new Label();
		bplabel.setValue("");
		rcvProductColRow.appendCellChild(bplabel, 2);

		Label amountlabel = new Label();
		if (payAmt != null) {
			DecimalFormat df = new DecimalFormat("#,###");
			df.setMaximumFractionDigits(2);
			df.setMinimumFractionDigits(2);
			String net_payable = df.format(payAmt.setScale(0, BigDecimal.ROUND_HALF_UP));
			amountlabel.setValue("" + net_payable);
		} else {
			amountlabel.setValue("");
		}

		rcvProductColRow.appendCellChild(amountlabel.rightAlign(), 2);

		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		rcvProductColRow.appendCellChild(preparedlabel, 2);

		Label expectedDatelabel = new Label();
		expectedDatelabel.setValue("");
		rcvProductColRow.appendCellChild(expectedDatelabel, 2);

		if (doctype_ID > 0) {
			docTypelabel.setValue("" + dt.getName());
		}

		if (bp_ID > 0)
			bplabel.setValue("" + partner.getName());
		if (preparedBy_ID > 0) {
			String preparedByName = puser.getName();
			if (puser.getC_BPartner_ID() > 0)
				preparedByName = preparedBy.getName();
			preparedlabel.setValue(preparedByName);
		}

		if (table.getTableName().equals("C_Order")) {
			MOrder blchk = new MOrder(Env.getCtx(), activity.getRecord_ID(), null);
			// expectedDatelabel.setValue(""+blchk.getE_Payment_date());
			// if(blchk.isCash())
			// expectedDatelabel.setValue("Cash");
			// else if(blchk.isCredit())
			// expectedDatelabel.setValue("Credit");
			// else
			// expectedDatelabel.setValue("");
		}

		if (org_ID > 0) {
			MOrg org = new MOrg(Env.getCtx(), org_ID, null);
			orgLabel.setValue("" + org.getName());
		}

		/*
		 * PO po=activity.getPO(); int doctype_ID=0; int bp_ID=0; String docNo="";
		 * BigDecimal amt=Env.ZERO;
		 * 
		 * if(po != null) { int index = po.get_ColumnIndex("C_Doctype_ID"); if (index !=
		 * -1) { Integer bp = (Integer)po.get_Value(index); if (bp != null) { MDocType
		 * dt = MDocType.get(Env.getCtx(), bp.intValue());
		 * doctype_ID=dt.getC_DocType_ID(); if (dt != null)
		 * docTypelabel.setValue(""+dt.getName()); } }
		 * 
		 * index = po.get_ColumnIndex("DocumentNo"); if (index != -1){
		 * docNo=(String)po.get_Value(index);
		 * docNolabel.setValue(""+po.get_Value(index)); }
		 * 
		 * index = po.get_ColumnIndex("C_BPartner_ID"); if (index != -1) { Integer bp =
		 * (Integer)po.get_Value(index); if (bp != null) { MBPartner partner =
		 * MBPartner.get(Env.getCtx(), bp.intValue()); bp_ID=partner.getC_BPartner_ID();
		 * if (partner != null) bplabel.setValue(""+partner.getName()); } }
		 * 
		 * MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
		 * if(table.getTableName().equals("T_Bill_Checking")){ MBillChecking blchk = new
		 * MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
		 * amountlabel.setValue(""+blchk.getnet_payable()); amt=blchk.getnet_payable();
		 * } else{ index = po.get_ColumnIndex("grandTotal"); if (index != -1) {
		 * BigDecimal gt = (BigDecimal)po.get_Value(index); amountlabel.setValue(""+gt);
		 * amt=gt; } }
		 * 
		 * if(table.getTableName().equals("T_Bill_Checking")){ MBillChecking blchk = new
		 * MBillChecking (Env.getCtx(),activity.getRecord_ID(),null); MUser user =
		 * MUser.get(Env.getCtx(), blchk.getChecked_By_ID()); String
		 * fw_name=user.getName(); if(user.getC_BPartner_ID() > 0){ MBPartner fw_bp=new
		 * MBPartner(Env.getCtx(),user.getC_BPartner_ID(),null);
		 * fw_name=fw_bp.getName(); }
		 * 
		 * preparedlabel.setValue(fw_name+", "+blchk.getChecked_date()); } else{ index =
		 * po.get_ColumnIndex("createdBy");; //SalesRep_ID Integer sr = null; if (index
		 * != -1){ sr = (Integer)po.get_Value(index); if (sr != null) { MUser user =
		 * MUser.get(Env.getCtx(), sr.intValue()); if (user != null)
		 * preparedlabel.setValue(user.getName()); } } } }
		 * 
		 * line.add(activity_ID); line.add(doctype_ID); line.add(bp_ID);
		 * line.add(docNo); line.add(amt); mrList.add(line);
		 * 
		 * if(all_activityList == null || all_activityList.size() <= 0)
		 * all_activityList=mrList;
		 */

	} // addDisplay

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {
			SimpleDateFormat formatter11 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date11 = new Date();
			String beforeSaveLogMsg1 = " Document No : " + docNoField.getValue() + " ; Checking Start ; Approved : "
					+ answer_ID + " ; Time : " + formatter11.format(date11) + " User : " + AD_User_ID;
			;
			writeLogBeforeSave(beforeSaveLogMsg1);

			if (m_AD_WF_Activity_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}

			if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"Selected document is already processed from another window.");
				isEntered = false;
				return;
			}

			if (answer_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if (answer_ID == 2) {
				String textMsg = msgField.getValue();

				if (textMsg == null || textMsg.equals("")) {
					FDialog.error(m_WindowNo, form, "FillMandatory",
							Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
					isEntered = false;
					return;
				}
			} else if (answer_ID == 1) {
				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);

					// =========================period test
					if (table.getTableName().equals("M_Requisition")) {
						MRequisition blchk = new MRequisition(Env.getCtx(), m_activity.getRecord_ID(), get_TrxName());
						String isPeriodOpen1 = isPeriodOpen(blchk.getDateDoc(),
								MDocType.DOCBASETYPE_PurchaseRequisition);
						if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
							isPeriodOpen1 = "Period for Transaction Date is not opened yet,Can not continue. <br>"
									+ isPeriodOpen1;
							FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1 + " EPR DocNo: "
									+ blchk.getDocumentNo() + " \nDate: " + blchk.getDateDoc());
							isEntered = false;
							return;
						}
					} else if (table.getTableName().equals("C_Order")) {
						MOrder blchk = new MOrder(Env.getCtx(), m_activity.getRecord_ID(), get_TrxName());
						MDocType dt = MDocType.get(Env.getCtx(), blchk.getC_DocTypeTarget_ID());
						String isPeriodOpen1 = isPeriodOpen(blchk.getDateAcct(), dt.getDocBaseType());
						if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
							isPeriodOpen1 = "Period for Transaction Date is not opened yet,Can not continue. <br>"
									+ isPeriodOpen1;
							FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1 + " EPR DocNo: "
									+ blchk.getDocumentNo() + " \nDate: " + blchk.getDateAcct());
							isEntered = false;
							return;
						}
					}

				}
			}
 		
			if (m_activity.getAD_Table_ID() > 0) {
				MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
				if (table.getTableName().equals("M_Requisition")) {
					MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(), m_activity.getRecord_ID(), get_TrxName());
					if(blchk.isWaitingForVetting() && AD_User_ID == blchk.getVettedby_ID()) {
						//
						if(forwardTo_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									Msg.getMsg(Env.getCtx(), " Please Select Forward To."));
							isEntered = false;
							return;
						}
						//
					}
				}else {
					if (forwardField.getItemCount() > 1 && forwardTo_ID <= 0) {
						FDialog.error(m_WindowNo, form, "FillMandatory",
								Msg.getMsg(Env.getCtx(), " Please Select Forward To."));
						isEntered = false;
						return;
					}
				}
			}			

			String fw_msg = "";
 			String fw_name = "";			 
			// ==================Added by ayesha
			if(vettingUser_ID > 0 ) {
				fw_msg = "<font color=blue size=3><b> N.B. This Document will be send for Vetting.["+vettingField.getValue()+"] </b> </font>";
			}else {			
				if (forwardTo_ID <= 0) {
					fw_msg = "<font color=red size=3><b> N.B. This Document will be Completed. There will be no further way to forward. </b> </font>";
				}
			}
			// end

			if (answer_ID == 1) {

				MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);

				if (table.getTableName().equals("C_RfQ")) {
					String sql = "select 1 \n" + "from c_rfqresponse res\n"
							+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
							+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
							+ "where res.C_RfQ_ID =" + m_activity.getRecord_ID() + ""
							+ " and resl.IsSelectedWinnerRecommend ='Y'" + " fetch first row only  ";

					int rec_ID = DB.getSQLValue(null, sql);

					if (rec_ID <= 0) {

						FDialog.error(m_WindowNo, form, "FillMandatory",
								Msg.getMsg(Env.getCtx(), " Please Select Recommend Winner."));
						isEntered = false;
						return;

					}
				}
				//
				if (table.getTableName().equals("C_Order")) {

					MOrderExt blchk = new MOrderExt(Env.getCtx(), m_activity.getRecord_ID(), get_TrxName());
					if (blchk.getC_DocTypeTarget().getName().contains("Foreign")) {

						String sql = "select 1  from C_OrderLandedCost colc  where colc.C_Order_ID ="
								+ m_activity.getRecord_ID() + "" + " and colc.IsActive ='Y'  fetch first row only  ";
						int rec_ID = DB.getSQLValue(null, sql);
						if (rec_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(),
									"Estimated Landed Cost not found for Order: " + blchk.getDocumentNo()));
							isEntered = false;
							return;

						}
					}
				}
			}

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to save ?</br>  " + fw_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
							Date date1 = new Date();
							String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
									+ " ; Save : Yes ; Approved : " + answer_ID + " ; Time : "
									+ formatter1.format(date1) + " User : " + AD_User_ID;
							;
							// writeLogBeforeSave(beforeSaveLogMsg);

							try {
								cmd_save();
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							isEntered = false;

						} else {
							SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
							Date date1 = new Date();
							String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
									+ " ; Save : Cancel ; Approved : " + answer_ID + " ; Time : "
									+ formatter1.format(date1) + " User : " + AD_User_ID;
							;
							// writeLogBeforeSave(beforeSaveLogMsg);
							isEntered = false;
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
	}

	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private int getApprovalCount(int record_ID) {

		int sl_no = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "";

		sql = " Select count(record_id) sl" + " from ad_wf_eventAudit eva"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_id in (select ad_table_id from ad_table t where tablename='T_Bill_Checking') "
				+ " and record_id= " + record_ID + " and wn.action='C' ";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				sl_no = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				pstmt = null;
				rs = null;
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sl_no;
	}

	private int getProcessedDoc(int record_ID) {

		int existrecordID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "";

		sql = " Select a.AD_WF_Activity_ID " + " From AD_WF_Activity a"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND a.AD_User_ID=" + AD_User_ID + " and a.AD_WF_Activity_ID = " + record_ID;

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				existrecordID = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				pstmt = null;
				rs = null;
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return existrecordID;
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
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector line = (Vector) m_activity_List.get(i); // mrList

					m_AD_WF_Activity_ID = (Integer) line.get(0);
					int doctype_ID = (Integer) line.get(1);
					int bp_ID = (Integer) line.get(3);
					String docNo = (String) line.get(2);
					BigDecimal amt = (BigDecimal) line.get(5);
					m_activity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);

					if (doctype_ID > 0) {
						MDocType dt = new MDocType(Env.getCtx(), doctype_ID, null);
						docTypeField.setValue(dt.getName());
					}

					// ==============================Added on 2020-05-11 by shusmita

					// =====End
					docNoField.setValue(docNo);

					String history = getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent(
							"<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"
									+ history + "</div>");

					msgField.setValue(null);
					KeyNamePair[] forwardToPair = getForward(m_activity.getAD_User_ID(), m_activity.getRecord_ID(), table);
					
					// ======================get attachment count======================
					MAttachment attch = MAttachment.get(Env.getCtx(), m_activity.getAD_Table_ID(),
							m_activity.getRecord_ID());
					if (attch != null) {
						int no = attch.getEntryCount();

						if (no > 0) {
							attachmentBtn.setEnabled(true);
						} else {
							attachmentBtn.setEnabled(false);
						}
					} else {
						attachmentBtn.setEnabled(false);
					}

					if (m_activity.getAD_Table().getTableName().equals("C_RfQ")) { // && approverCnt <= 1
						recommendWinner.setEnabled(true);
						approvalHistoryBtn.setEnabled(true);
					} else {
						recommendWinner.setEnabled(false);
						approvalHistoryBtn.setEnabled(false);
					}

					//
					if (m_activity.getAD_Table().getTableName().equals("M_Requisition")) { // && approverCnt <= 1
						approvalHistoryBtn.setEnabled(true);
						LastPOHistoryBtn.setEnabled(true);
						
						//check if first level approver then send for vetting						
						String tablename = "";
 						String sqlCondition = "0";

						if (m_activity.getAD_Table().getTableName() != null) {
							tablename = m_activity.getAD_Table().getTableName();
							sqlCondition = "(Select C_Doctype_ID from " + tablename + " where " + tablename + "_ID=" + m_activity.getRecord_ID() + ")";
						}
						MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(), m_activity.getRecord_ID(), get_TrxName());
						String 	sql = " Select ds.supervisor_ID as supervisor"
 								+ " from T_DocWiseSupervisor ds  where 	C_DocType_ID="
								+ sqlCondition
								+ " and ds.AD_User_ID = " + blchk.getAD_User_ID() + " and ds.isActive='Y' ";
						
						int firstlvlSup_ID = DB.getSQLValue(null, sql);
						
						if(firstlvlSup_ID == AD_User_ID) {
							//doc will send to vetting if vetting entry found							
							sql = " Select Supervisor_ID from T_ReqVetting trv where trv.M_Product_Category_ID "
									+ " = (select (select mp.M_Product_Category_ID from m_product mp where mp.M_product_ID = mrl.M_product_ID limit 1)  "
									+ "     from M_RequisitionLine mrl where mrl.M_Requisition_ID = "+m_activity.getRecord_ID()+" "
									+ " 	   limit 1 ) ";
							
							vettingUser_ID = DB.getSQLValue(null, sql);
							if(vettingUser_ID > 0) {
								MUser usr = new MUser(Env.getCtx(), vettingUser_ID, null);
								if(usr.getC_BPartner_ID() > 0) {
									vettingField.setValue(usr.getC_BPartner().getName());
								}else {
									vettingField.setValue(usr.getName());
								}	
								
								//
								forwardToPair = new KeyNamePair[0];
							}
						}
						//
						if(blchk.isWaitingForVetting() && AD_User_ID == blchk.getVettedby_ID()) {
							vettingField.setValue("Waiting For Vetting");
							vettingField.setStyle("color:Red; font-weight:bold;");
							//
							forwardToPair = getForward(firstlvlSup_ID, m_activity.getRecord_ID(), table); //update correct forwar to list 
							//
						}					
						//
					} else {
						approvalHistoryBtn.setEnabled(false);
						LastPOHistoryBtn.setEnabled(false);
					}
					//
					
					forwardField.removeAllItems();				
					for (int k = 0; k < forwardToPair.length; k++) {
						forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);

						if (forwardToPair.length == 2 && forwardToPair[k].getKey() > 0) {
							forwardTo_ID = forwardToPair[k].getKey();
							forwardField.setSelectedIndex(k);
						}
					}

					if (table.getTableName().equals("C_RfQ")) {
						approverCnt = forwardToPair.length;
					}

					// ================================
				} else {
					m_AD_WF_Activity_ID = 0;
					m_activity = null;
					docTypeField.setValue("");
					docNoField.setValue("");
					forwardField.setValue(null);
					forwardTo_ID = 0;
					msgField.setValue(null);
					fHistory.setContent(
							"<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
					answer_ID = 0;
					answerField.setValue(null);
					attachmentBtn.setEnabled(false);

					recommendWinner.setEnabled(false);
					approvalHistoryBtn.setEnabled(false);
					//
					vettingUser_ID = 0;
					vettingField.setValue("");
				}
			} else {
				Checkbox cd = (Checkbox) m_selectionList.get(i);
				cd.setSelected(false);
				attachmentBtn.setEnabled(false);
			}
		}

	} // cmd_selection

	private KeyNamePair[] getForward(int user_id, int recorID, MTable tbl) {
		String tablename = "";
		;
		String sqlCondition = "0";

		if (tbl != null) {
			tablename = tbl.getTableName();
			sqlCondition = "(Select C_Doctype_ID from " + tablename + " where " + tablename + "_ID=" + recorID + ")";
		}

		String sql = "";

		sql = " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = " + user_id + " then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds" + " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)" + " where 	C_DocType_ID="
				+ sqlCondition
				// + " and (ds.AD_User_ID in (Select distinct supervisor_id from
				// T_DocWiseSupervisor where AD_User_ID = "+user_id+") "
				// + " or ds.AD_User_ID = "+user_id+")"
				+ " and ds.AD_User_ID = " + user_id + "" + " and ds.isActive='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}

	private int getForwardTo(int user_id, int recorID, MTable tbl) {
		String tablename = "";
		;
		String sqlCondition = "0";
		int supervisor_id = 0;

		if (tbl != null) {
			tablename = tbl.getTableName();
			sqlCondition = "(Select C_Doctype_ID from " + tablename + " where " + tablename + "_ID=" + recorID + ")";
		}

		String sql = "";

		sql = " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = " + user_id + " then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds" + " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)" + " where 	C_DocType_ID="
				+ sqlCondition + " and ds.AD_User_ID = " + user_id + "" + " and ds.isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				supervisor_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return supervisor_id;
	}

	private String getApprovalHistory(int activity_ID) {

		MWFActivity activity = new MWFActivity(Env.getCtx(), activity_ID, null);
		// SimpleDateFormat format = DisplayType.getDateFormat(DisplayType.DateTime);
		StringBuffer sb = new StringBuffer();

		String sql = " Select  sl || '. '||(case when sendTime is not null then sendTime else null end)"
				+ " ||', '||(case when bp.C_BPartner_ID is null then usr.name else bp.name end)"
				+ " ||' , '||main.status ||' ,' || ( case when  remarks is not null then remarks else ' ---' end)"
				+ " From (" + " Select  record_id,sl,sendTime"
				+ " ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID"
				+ " ,case when wfstate='CA' then 'Rejected'"
				+ " when wfstate='OS' and newvalue is null then 'Waiting For Approval' "
				+ "  when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ "  when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved' " + " end as status"
				+ " ,case when wfstate='CA' then approveTime" + "  when wfstate='OS' and newvalue is null then null"
				+ " when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " end as approveTime,remarks" + " From ("
				+ " Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sl,eva.created as sendTime,eva.updated as approveTime"
				+ " ,eva.AD_User_ID as Approver ,eva.wfstate,eva.newvalue" + " ,(Select  a.AD_User_ID as Approver"
				+ " from     ad_wf_activity a" + " Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)"
				+ " where a.updated = eva.updated and a.ad_table_ID=" + activity.getAD_Table_ID()
				+ " and wnn.action='C' and a.record_id=" + activity.getRecord_ID()
				+ " ) as approver1 ,eva.textmsg as remarks" + " from    ad_wf_eventAudit eva"
				+ " join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)"
				+ " join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)" + " where  eva.ad_table_ID="
				+ activity.getAD_Table_ID() + " and wn.action='C'  and record_id=" + activity.getRecord_ID()
				+ " order by record_id,eva.ad_wf_eventAudit_id )pp" + " )main"
				+ " join ad_user usr on (usr.AD_User_ID = main.Approver_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)" + " Where  record_id="
				+ activity.getRecord_ID();

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				sb.append("<p>");
				sb.append(getHTMLpart("b", rs.getString(1)));
				sb.append("</p>");
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return sb.toString();

	}

	/**
	 * Get HTML part
	 * 
	 * @param tag     HTML tag
	 * @param content content
	 * @return <tag>content</tag>
	 */
	private StringBuffer getHTMLpart(String tag, String content) {
		StringBuffer sb = new StringBuffer();
		if (content == null || content.length() == 0)
			return sb;
		if (tag != null && tag.length() > 0)
			sb.append("<").append(tag).append(">");
		sb.append(content);
		if (tag != null && tag.length() > 0)
			sb.append("</").append(tag).append(">");
		return sb;
	} // getHTMLpart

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

	private void cmd_save() throws Exception {

		// ============= Re-Checkecing =======

		try {
			if (m_AD_WF_Activity_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}

			if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"Selected document is already processed from another window.");
				isEntered = false;
				return;
			}

			if (answer_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if (answer_ID == 2) {
				String textMsg = msgField.getValue();

				if (textMsg == null || textMsg.equals("")) {
					FDialog.error(m_WindowNo, form, "FillMandatory",
							Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
					isEntered = false;
					return;
				}
			} else if (answer_ID == 1) {
				if (m_activity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
					if (table.getTableName().equals("T_Bill_Checking")) {
						if (getApprovalCount(m_activity.getRecord_ID()) == 1) {
							if (forwardTo_ID <= 0) {
								FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(),
										"Please Select Forward To as you are the first approver."));
								isEntered = false;
								return;
							}
						}
					}
				}
			}

			String fw_msg = "";
			;
			String fw_name = "";
			if (m_activity.getAD_Table_ID() > 0) {
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}

		// ==========End recheking=============

		Boolean iscommit = true;
		info = "";

		String textMsg = msgField.getValue();
		String docNo = docNoField.getValue();
		String logMsg = "";
		
		Timestamp now = new Timestamp(System.currentTimeMillis());

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflow"), true);
			// System.out.println("WApprovalWorkflow.java=====trx.getTrxName()::"+trx.getTrxName());
			// System.out.println("IsTransaction Active: "+trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				
				//
				if(vettingUser_ID > 0 ) {
					forwardTo_ID = vettingUser_ID ;
				}
				
				//
				MWFActivity mactivity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, get_TrxName());
				MWFNode node = mactivity.getNode();

				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();
				logMsg = " Document No : " + docNo + " ; Approved : " + answer_ID + " ; Time : "
						+ formatter.format(date) + " User : " + AD_User_ID;

				if (answer_ID == 1 && forwardTo_ID > 0) {
					boolean isSave = mactivity.forwardTo(forwardTo_ID, textMsg);
					if (isSave == true) {
						if (forwardTo_ID != mactivity.getAD_User_ID()) {
							iscommit = false;
							info = info + " Can not forward for next approval.Document No : " + docNo;

							logMsg = logMsg + " ;Can not forward.";
						} else {
							if (mactivity.getAD_Table_ID() > 0) {
								MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(), get_TrxName());
 								MUser fwusr = new MUser(Env.getCtx(), forwardTo_ID, get_TrxName());
								String fw_name = fwusr.getName();
								if (fwusr.getC_BPartner_ID() > 0) {
									MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(),
											get_TrxName());
									fw_name = fw_bp.getName();
								}

								info = info + " Forwarded to " + fw_name + " for next approval. ERP Document No : "
										+ docNo;
 							}
						}
					} else {
						iscommit = false;
						info = "Error. Can not forward for next approval.Document No : " + docNo;

						logMsg = logMsg + " ; Can not forward; forwardTo() return false.";
					}									
					//
				}
				//User Choice - Answer
				else if (MWFNode.ACTION_UserChoice.equals(node.getAction())) {
					if (m_column == null)
						m_column = node.getColumn();
					// Do we have an answer?
					int dt = m_column.getAD_Reference_ID();

					String value = "N";
					if (answer_ID == 1)
						value = "Y";
					if (answer_ID == 2)
						value = "N";

					boolean isSave = mactivity.setUserChoice(AD_User_ID, value, dt, textMsg);

					if (isSave == true) {
						if (mactivity.getAD_Table_ID() > 0) {
							MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(), get_TrxName());
							if (table.getTableName().equals("C_Order")) {
								MOrderExt blchk = new MOrderExt(Env.getCtx(), mactivity.getRecord_ID(), get_TrxName());
								if ("Y".equals(value)) {
									if (!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)) {
										iscommit = false;
										info = info
												+ " <br> Document could not be completed. Please try again. Bill ERP Document No : "
												+ blchk.getDocumentNo() + " , Document Status : " + blchk.getDocStatus()
												+ "\n";

										MWFProcess process = new MWFProcess(Env.getCtx(),
												mactivity.getAD_WF_Process_ID(), get_TrxName());

										info = info + "\n" + process.getTextMsg() + "\n";

										logMsg = logMsg + " ; Document could not be completed.";
									} else {
										// create LC record
										if (blchk.getT_ProformaInvoice_ID() > 0) {
											boolean iscreatedLC = createLCRecord(blchk.getT_ProformaInvoice_ID(),
													blchk.get_ID(), get_TrxName());
											if (!iscreatedLC) {
												iscommit = false;
												info = info
														+ " <br> Document could not be completed. Please try again. Bill ERP Document No : "
														+ blchk.getDocumentNo() + " , Document Status : "
														+ blchk.getDocStatus() + "\n";
											} else {
												info = info + " Document completed. " + blchk.getDocumentNo();
											}
										} else {
											info = info + " Document completed. " + blchk.getDocumentNo();
										}
									}
								} else {

									/*----Ayesha so that user cannot send it again by prepare
									blchk.setDocStatus(blchk.DOCSTATUS_Voided);
									if(!blchk.voidIt()) {
										
										iscommit=false;
										info=info+"\n<font color=red size=3>Error : request :"+blchk.getDocumentNo()+ "(Line Not Saved) Not Voided.\n"+"" +
										"\n Please Contact System Admin\n";
									}else {
										if(!blchk.save()) {
											iscommit=false;
											info=info+"\n<font color=red size=3>Error : request :"+blchk.getDocumentNo()+ "(Line Not Saved) Not Voided.\n"+"" +
											"\n Please Contact System Admin\n";
										}
										
									}
									//end */

									info = info + " <br>  Document is rejected.";
								}
							} else if (table.getTableName().equals("M_Requisition")) {
								MRequisition blchk = new MRequisition(Env.getCtx(), mactivity.getRecord_ID(),
										get_TrxName());
								if ("Y".equals(value)) {
									if (!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)) {
										iscommit = false;
										info = info
												+ " <br> Document could not be completed. Please try again. Bill ERP Document No : "
												+ blchk.getDocumentNo() + " , Document Status : "
												+ blchk.getDocStatus();
										// =========For Log
										MWFProcess process = new MWFProcess(Env.getCtx(),
												mactivity.getAD_WF_Process_ID(), get_TrxName());
										// System.out.println("testmessage: "+);
										// System.out.println("testmessage: "+get_TrxName());

										info = info + "\n" + process.getTextMsg() + "\n";

										logMsg = logMsg + " ; Document could not be completed.";
									} else {
										info = info + " Document completed. " + blchk.getDocumentNo();

									}
								} else {

									info = info + " <br>  Document is rejected.";
								}
							}
							 
							else {
								info = info + " Approved . Document No : " + docNo;
							}
						}
					} else {
						iscommit = false;
						info = "Error. Can not approve.Document No : " + docNo;

						// =========For Log

						logMsg = logMsg + " ;  Can not approve.";
					}
				} else {
					info = "Error. Can not approve .Check the workflow node. Document No : " + docNo;
					iscommit = false;
					// =========For Log

					logMsg = logMsg + " ;  Can not approve.Check the workflow node";
				}
				
				//
				if (mactivity.getAD_Table_ID() > 0) {
					MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(), get_TrxName());
					if (table.getTableName().equals("M_Requisition")) {
						MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(), mactivity.getRecord_ID(), get_TrxName());
						//
						if (iscommit && vettingUser_ID > 0) {
							blchk.setIsWaitingForVetting(true);
							blchk.setVettedby_ID(vettingUser_ID);
							blchk.setVettedDate(now);
						}

						if (iscommit && blchk.isWaitingForVetting() && AD_User_ID == blchk.getVettedby_ID()) {							
							blchk.setIsWaitingForVetting(false);
							blchk.setDateWorkComplete(now);
							if (answer_ID == 1) {
								blchk.setIsVetted(true);
							}
						}
						//						
						if (!blchk.save()) {
							iscommit = false;
							info = "Error. Document Not updated for Vetting.Document No : " + docNo;
						}
					}
				}				
				//

				if (iscommit == true) {

					logMsg = logMsg + " ;  Done";
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
					Date date1 = new Date();
					String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
							+ " ; Save : Completed ; Approved : " + answer_ID + " ; Time : " + formatter1.format(date1);
					writeLogBeforeSave(beforeSaveLogMsg);
					clear();
					// FDialog.info(m_WindowNo, form, info);

				} else {
					isSave = false;
					iscommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();

						// =========For Log

						logMsg = logMsg + " ;  Rolled Back. isCommit false.";

					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					// System.out.println("Transaction has rollbacked");
					// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
				}
			} else { // Transaction is not active

				// =========For Log
				iscommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();
				logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Transaction is not active.";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				// System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to
				// Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				// FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			iscommit = false;
			info = info + "Error. Rolled Back ";

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();
			logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Exception Found.";

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			// FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);

		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			// =====For Log
			writeLog(logMsg);
			if (iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
		}
	}

	private void writeLog(String msg) {
		try {
			FileWriter writer = new FileWriter("/u01/Billing_Log/BillingApprovalError.txt", true);
			BufferedWriter bufferedWriter = new BufferedWriter(writer);

			bufferedWriter.newLine();
			bufferedWriter.write("" + msg);

			bufferedWriter.flush();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void writeLogBeforeSave(String msg) {
		try {
			FileWriter writer = new FileWriter("/u01/Billing_Log/LogBeforeSave.txt", true);
			BufferedWriter bufferedWriter = new BufferedWriter(writer);

			bufferedWriter.newLine();
			bufferedWriter.write("" + msg);

			bufferedWriter.flush();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void clear() {// =================2019-01-23
		isEntered = false;

		m_AD_WF_Activity_ID = 0;
		m_activity = null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardTo_ID = 0;
		msgField.setValue(null);
		fHistory.setContent("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID = 0;
		answerField.setValue(null);
		forwardField.removeAllItems();

		doctype_asc = 0;
		rcvDate_asc = 0;
		docNo_asc = 0;
		bp_asc = 0;
		amt_asc = 0;
		prepared_asc = 0;
		totalDocField.setValue("" + getUserActivitiesCount());

		addReceiveLines();
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (((String) name).equals("C_BPartner_ID")) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;

			if (value != null) {
				search_BPartner_ID = Integer.parseInt(("" + value));
				searchBPField.setValue(search_BPartner_ID);
			} else {
				search_BPartner_ID = 0;
				searchBPField.setValue(null);
			}
			addReceiveLines();
		}
		if (((String) name).equals("AD_Org_ID")) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;
			m_AD_Org_ID = 0;
			if (value != null) {
				m_AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				m_AD_Org_ID = 0;
				orgField.setValue(null);
			}
			addReceiveLines();
		}

		if (((String) name).equals("Number"))
			doctype_asc = 0;
		rcvDate_asc = 0;
		docNo_asc = 0;
		bp_asc = 0;
		amt_asc = 0;
		prepared_asc = 0;
		{
			searchAmt = (BigDecimal) searchAmtField.getValue();
			addReceiveLines();
		}
		if (((String) name).equals("Date")) {
			doctype_asc = 0;
			rcvDate_asc = 0;
			docNo_asc = 0;
			bp_asc = 0;
			amt_asc = 0;
			prepared_asc = 0;
			addReceiveLines();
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
		/*
		 * Timestamp DateTrx = (Timestamp) dateField.getValue(); if
		 * (!MPeriod.isOpen(Env.getCtx(),
		 * DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) { isPeriodOpen =
		 * "Error : PeriodClosed ";
		 * 
		 * }
		 */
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

	private String isPeriodOpen(Timestamp DateTrx, String DocBaseType) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, DocBaseType)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	// ===by ayesha
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName1 = "PrintReport";

	public boolean printReport(int Record_ID, String pname, String tname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + pname + "' ";
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
			rs = null;
			pstmt = null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				rs = null;
				pstmt = null;
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
			return false;
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				rs = null;
				pstmt = null;
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
		}

		if (m_Name == null) {
			FDialog.error(m_WindowNo, form, "Error", "Process '" + pname + "' not found");
			return false;

		}

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		if (!ok)
			return false;

		// =====================by table
		if (tname.equals("C_Order")) {
			Boolean okpara = false;
			MPInstancePara para = null;
			if (ok) {
				para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
				para.setParameterName("C_Order_ID");
				para.setP_Number(Record_ID);
				para.setInfo("C_Order_ID");
				okpara = para.save();
				log.fine(para.toString());
			} else {
				return false;
			}
			if (!okpara)
				return false;
		}
		if (tname.equals("C_RfQ")) {
			Boolean okpara = false;
			MPInstancePara para = null;
			if (ok) {
				para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
				para.setParameterName("C_RfQ_ID");
				para.setP_Number(Record_ID);
				para.setInfo("C_RfQ_ID");

				okpara = para.save();
				log.fine(para.toString());
			} else {
				return false;
			}
			if (!okpara)
				return false;
		}
		if (tname.equals("M_Requisition")) {

		}

		// ========================

		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());

		if (tname.equals("M_Requisition") || tname.equals("C_Order") || tname.equals("C_RfQResponse")
				|| tname.equals("C_RfQ")) {

			if (tname.equals("C_Order")) {
				MOrder order = new MOrder(Env.getCtx(), m_activity.getRecord_ID(), null);
				if (order.isSOTrx()) {

				} else {
					m_pi.setRecord_ID(Record_ID);
				}
			} else {
				m_pi.setRecord_ID(Record_ID);
			}
		}

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName1), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
		//

	protected String m_processMsg = null;

	public boolean createLCRecord(int T_ProformaInvoice_ID, int C_Order_ID, String trxName) {
		boolean isCommit = true;
		MProformaInvoice pi = new MProformaInvoice(Env.getCtx(), T_ProformaInvoice_ID, trxName);

		X_T_LetterOfCredit lcsave = new X_T_LetterOfCredit(Env.getCtx(), 0, trxName);
		lcsave.setT_ProformaInvoice_ID(T_ProformaInvoice_ID);
		lcsave.setC_Order_ID(C_Order_ID);
		lcsave.setC_BPartner_ID(pi.getC_BPartner_ID());
		lcsave.setlcno("--");
		lcsave.setLctype("M");
		lcsave.setAD_Org_ID(pi.getAD_Org_ID());
		lcsave.setIsSOTrx(false);
		lcsave.setNote(pi.getDescription());
		if (!lcsave.save()) {
			isCommit = false;
			m_processMsg = "LC Document Not Created. ";
		} else {
			MProformaInvoiceLine[] lines = pi.getLines("", "");
			for (int i = 0; i < lines.length; i++) {
				MProformaInvoiceLine piline2 = lines[i];

				X_T_LcPILine piline = new X_T_LcPILine(Env.getCtx(), 0, trxName);

				piline.setT_ProformaInvoiceLine_ID(piline2.getT_ProformaInvoiceLine_ID());
				piline.setT_ProformaInvoice_ID(piline2.getT_ProformaInvoice_ID());
				piline.setT_LetterOfCredit_ID(lcsave.get_ID());
				piline.setM_Product_ID(piline2.getM_Product_ID());
				piline.setC_UOM_ID(piline2.getM_Product().getC_UOM_ID());
				piline.setSKU(piline2.getM_Product().getSKU());
				piline.setPrice(piline2.getPrice());
				piline.setQtyOrdered(piline2.getQtyOrdered());
				piline.setAmount(piline2.getQtyOrdered().multiply(piline2.getPrice()));
				piline.settolerance(piline2.gettolerance());
				piline.sethscode(piline2.gethscode());
				piline.setC_OrderLine_ID(piline2.getC_OrderLine_ID());
				piline.setC_Order_ID(lcsave.getC_Order_ID());
				piline.setCountry_Of_Origin_ID(piline2.getCountry_Of_Origin_ID());
				piline.setFOBValue(piline2.getFOBValue());
				piline.setFreightAmt(piline2.getFreightAmt());

				if (!piline.save()) {
					isCommit = false;
					m_processMsg = "LC Document Not Created. ";
				}
			}
		}
		return isCommit;
	}
}
