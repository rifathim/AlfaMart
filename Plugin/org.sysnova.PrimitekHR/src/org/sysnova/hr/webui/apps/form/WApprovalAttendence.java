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

package org.sysnova.hr.webui.apps.form;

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
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_HR_HOSwSummery;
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

public class WApprovalAttendence extends CustomViewFormFactory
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
	private static CLogger log = CLogger.getCLogger(WApprovalAttendence.class);

	private ArrayList m_selectionList = new ArrayList();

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
	Checkbox allSelectField = new Checkbox();

	// end

	public WApprovalAttendence() {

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

		grpHeaderPanel.setStyle("height:12%;width:100%; left:0%; top:0%;overflow:auto");
		form.appendChild(grpHeaderPanel);

		grpReceivePanel.setStyle("height:67%; width:100%;   top:12%;overflow:auto");
		form.appendChild(grpReceivePanel);

		grpbillInfo.setStyle("height:12%; width:99%; top:80%; position:absolute; overflow:auto");
		form.appendChild(grpbillInfo);

		confirmPanel.setStyle("height:15px; width:14%;position:absolute; left:75%;top:94.5%; overflow:auto");
		form.appendChild(confirmPanel);

		form.setBorder("normal");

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

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		row1.appendCellChild(totalDocLabel, 2);
		row1.appendCellChild(totalDocField, 1);
		totalDocField.setValue("" + getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold");
		totalDocField.setStyle("font-weight:bold;color:blue;");
		ZKUpdateUtil.setWidth(totalDocField, "100%");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(), 3);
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

		row1.appendCellChild(searchBPLabel, 1);
		searchBPLabel.setStyle("font-weight:bold");
		row1.appendCellChild(searchBPField.getComponent(), 2);
		ZKUpdateUtil.setWidth(searchBPField.getComponent(), "100%");
		//
		grpHeaderPanel.appendChild(caption);
		Caption title = new Caption("Approval Document");

		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);
		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);

		productColRow = productRows.newRow();

		productColRow.appendCellChild(answerLabel, 1);
		answerLabel.setStyle("font-weight:bold;color:blue;");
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

		productColRow.appendCellChild(msgLabel, 1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField, 8);
		msgField.setWidth("98%");
		msgField.setMultiline(true);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  "
				+ " WHERE  isActive='Y' and docbasetype in ('SOO', 'POR') and AD_Client_ID=" + AD_Client_ID
				+ " ORDER BY name"; // 17 June 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	private int getUserActivitiesCount() {
		int totalActivity = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = " SELECT 	count(HR_HOSwSummery_ID) as total_activity" + " FROM 	HR_HOSwSummery a "
				+ " WHERE 	a.issentforapproval='Y' AND a.Supervisor_ID= " + AD_User_ID + " AND a.AD_Client_ID="
				+ AD_Client_ID + " ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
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

		if (source == lBP) {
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
		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isComplete = false;
			if (isEntered == false) {
				isEntered = true;
				move_isCheck();
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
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
		String sqlOrderBy = " a.DateFrom ";

		if (search_BPartner_ID > 0) {
			sqlCondition = sqlCondition + " and  emp.C_BPartner_ID = " + search_BPartner_ID;
		}

		Timestamp rcvDateFrom = (Timestamp) rcvDateFromField.getValue();
		Timestamp rcvDateTo = (Timestamp) rcvDateToField.getValue();

		if (rcvDateFrom != null && rcvDateTo != null) {
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime());
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime());
			sqlCondition = sqlCondition + " and  a.DateFrom::date between '" + prevDay + "'::date and '" + nextDay
					+ "'::date ";
		}

		if (m_AD_Org_ID > 0) {
			sqlCondition = sqlCondition + " and  emp.AD_Org_ID = " + m_AD_Org_ID;
		}

		// =============Order by =====
		if (orderBy != null && orderBy.equals("lBP")) {
			sqlOrderBy = " emp.name  asc ";
			if (bp_asc == 1)
				sqlOrderBy = " emp.name desc";
		} else if (orderBy != null && orderBy.equals("lrcvDate")) {
			sqlOrderBy = " a.DateFrom asc ";
			if (rcvDate_asc == 1)
				sqlOrderBy = " a.DateFrom desc";
		} else if (orderBy != null && orderBy.equals("lrcvOrg")) {
			sqlOrderBy = " emp.ad_org_ID asc ";
			if (lrcvOrg_asc == 1)
				sqlOrderBy = " emp.ad_org_ID desc";
		}
		// =======

		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300,
				Env.getAD_Client_ID(Env.getCtx()));
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = " SELECT 	a.HR_HOSwSummery_ID,emp.ad_org_ID,emp.HR_Employee_ID   FROM 	HR_HOSwSummery a "
				+ " 		join HR_Employee emp on (emp.value = a.Work_No) "
				+ " WHERE 	a.issentforapproval='Y' AND a.Supervisor_ID= " + AD_User_ID + " AND a.AD_Client_ID="
				+ AD_Client_ID + sqlCondition + " order by " + sqlOrderBy;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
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
	Label lBP = new Label("Employee");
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

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("background:#EDE9FE");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// rcvProductColRow.appendCellChild(t, 1);
		rcvProductColRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);

		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		lrcvOrg.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvOrg, 3);
		lrcvOrg.addEventListener(Events.ON_CLICK, this);

		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvDate, 3);
		lrcvDate.addEventListener(Events.ON_CLICK, this);

		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP, 3);
		lBP.addEventListener(Events.ON_CLICK, this);

		t = new Label("Designation");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Department");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Requested Date");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("In Time");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Requested In Time");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Out Time");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label("Requested Out Time");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Documents waiting for approval";

		m_activity_List.clear();
		m_activity_List = getUserActivities();
		for (int i = 0; i < m_activity_List.size(); i++) {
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

	DateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
	DateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd");
	DateFormat dateFormat3 = new SimpleDateFormat("hh.mm aa");

	public void addDisplay(int sl, Vector aline) // int activity_ID
	{
		rcvProductColRow = rcvProductRows.newRow();

		int HR_HOSwSummery_ID = (Integer) aline.get(0);
		int org_ID = (Integer) aline.get(1);
		int HR_Employee_ID = (Integer) aline.get(2);
		X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_ID, get_TrxName());
		MOrg org = new MOrg(Env.getCtx(), org_ID, null);
		MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());
		//
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		rcvProductColRow.appendCellChild(cb, 1);
		m_selectionList.add(cb);

		Label t = new Label();
		t.setValue("" + sl);
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label();
		t.setValue("" + org.getName());
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label();

		String dateString2 = dateFormat2.format(hosw.getDateFrom()).toString();
		t.setValue("" + dateString2);
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label();
		t.setValue("" + emp.getValue() + "_" + emp.getName());
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label();
		try {
			t.setValue("" + emp.getHR_Job().getName());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		try {
			t.setValue("" + emp.getHR_Department().getName());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		dateString2 = dateFormat1.format(hosw.getMinEntry()).toString();
		t.setValue("" + dateString2);
		rcvProductColRow.appendCellChild(t, 2);
		//
		t = new Label();
		if (hosw.getMinEntry() != null) {
			dateString2 = dateFormat3.format(hosw.getMinEntry()).toString();
			t.setValue("" + dateString2);
		}
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		if (hosw.getOldMinEntry() != null) {
			dateString2 = dateFormat3.format(hosw.getOldMinEntry()).toString();
			t.setValue("" + dateString2);
		}
		rcvProductColRow.appendCellChild(t, 2);
		//
		t = new Label();
		if (hosw.getMaxEntry() != null) {
			dateString2 = dateFormat3.format(hosw.getMaxEntry()).toString();
			t.setValue("" + dateString2);
		}
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		if (hosw.getOldMaxEntry() != null) {
			dateString2 = dateFormat3.format(hosw.getOldMaxEntry()).toString();
			t.setValue("" + dateString2);
		}
		rcvProductColRow.appendCellChild(t, 2);
		//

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

			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				if (isSelectionSelected(cb)) {
					isAtLeastOneSelected = true;
					Vector aline = (Vector) m_activity_List.get(i);
					int HR_HOSwSummery_ID = (Integer) aline.get(0);
					int org_ID = (Integer) aline.get(1);
					int HR_Employee_ID = (Integer) aline.get(2);

					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_ID, get_TrxName());
					MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());

					if (hosw.getSupervisor_ID() > 0 && !hosw.isSentForApproval()) {
						FDialog.error(m_WindowNo, form, "FillMandatory",
								"Selected document is already processed from another window.");
						isEntered = false;
						return;
					}
				}
			}

			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}
			//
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
			}

			if (forwardField.getItemCount() > 1 && forwardTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						Msg.getMsg(Env.getCtx(), " Please Select Forward To."));
				isEntered = false;
				return;
			}

			String fw_msg = "";
			// ==================Added by ayesha
			if (forwardTo_ID <= 0) {
				fw_msg = "<font color=red size=3><b> N.B. This Document will be Completed. There will be no further way to forward. </b> </font>";
			}
			// end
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
							writeLogBeforeSave(beforeSaveLogMsg);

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
							writeLogBeforeSave(beforeSaveLogMsg);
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

		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(source));
			}
		}
		//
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

		for (int i = 0; i < m_selectionList.size(); i++) {
			Checkbox cb = (Checkbox) m_selectionList.get(i);
			if (isSelectionSelected(cb)) {
				Vector aline = (Vector) m_activity_List.get(i);
				int HR_HOSwSummery_ID = (Integer) aline.get(0);
				int org_ID = (Integer) aline.get(1);
				int HR_Employee_ID = (Integer) aline.get(2);

				X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_ID, get_TrxName());
				MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());

				if (hosw.getSupervisor_ID() > 0 && !hosw.isSentForApproval()) {
					FDialog.error(m_WindowNo, form, "FillMandatory",
							"Selected document is already processed from another window.");
					isEntered = false;
					return;
				}
			}
		}

		Boolean isCommit = true;
		info = "";

		String textMsg = msgField.getValue();
 
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalAttendence"), true);
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				//

				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					Checkbox cb = (Checkbox) m_selectionList.get(i);
					if (isSelectionSelected(cb)) {

						Vector aline = (Vector) m_activity_List.get(i);
						int HR_HOSwSummery_ID = (Integer) aline.get(0);
						int org_ID = (Integer) aline.get(1);
						int HR_Employee_ID = (Integer) aline.get(2);

						X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_ID, get_TrxName());
						MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());

						Timestamp oldMinEntry = hosw.getMinEntry();
						Timestamp oldMaxEntry = hosw.getMaxEntry();

						hosw.setIsSentForApproval(false);
						hosw.setDateTrx(new Timestamp(System.currentTimeMillis()));
						hosw.setDescription(textMsg);

						if (answer_ID == 1) {
							hosw.setIsApproved(true);
							if (hosw.getOldMinEntry() != null) {
								hosw.setMinEntry(hosw.getOldMinEntry());
								hosw.setOldMinEntry(oldMinEntry);
							}
							if (hosw.getOldMaxEntry() != null) {
								hosw.setMaxEntry(hosw.getOldMaxEntry());
								hosw.setOldMaxEntry(oldMaxEntry);
							}
						}
						//
						if (!hosw.save()) {
							isCommit = false;
							info =  info+"Error. Can not approve for EMployee : " + emp.getValue() + "_" + emp.getName();

						}
					}
				}
				//
				
				if (isCommit == true) {
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
					Date date1 = new Date();
					String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
							+ " ; Save : Completed ; Approved : " + answer_ID + " ; Time : " + formatter1.format(date1);
					writeLogBeforeSave(beforeSaveLogMsg);
					clear();

				} else {
					isSave = false;
					isCommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
				}
			} else { // Transaction is not active
				// =========For Log
				isCommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			isCommit = false;
			info = info + "Error. Rolled Back ";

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
			if (isCommit) {
				FDialog.info(m_WindowNo, form, "info", "Approved");
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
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
			FDialog.error(m_WindowNo, form, "Error", pname + " not found");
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

		if (tname.equals("M_Requisition") || tname.equals("C_Order") || tname.equals("C_RfQResponse")) {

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
}
