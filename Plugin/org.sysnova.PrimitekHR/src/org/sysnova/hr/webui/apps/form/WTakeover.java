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
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;

import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;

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
import org.sysnova.hr.model.MHRHandover;
import org.sysnova.hr.model.MLeaveApplication;
import org.sysnova.hr.model.X_T_HR_LeaveType;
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
import org.adempiere.util.Callback;

public class WTakeover extends CustomViewFormFactory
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
	private static CLogger log = CLogger.getCLogger(WTakeover.class);

	private ArrayList m_selectionList = new ArrayList();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	// private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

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
	// private WSearchEditor searchBPField = null;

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

	private Label forwardLabel = new Label("Supervisor/Approver ");// Forward To");
	private WSearchEditor supervisorField = null;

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

	// =======
	Label desigLabel2 = new Label("Supervisor Designation");
	private Label desigField2 = new Label();
	int m_C_BPartner_ID = 0;
	int jobcant_super = 0;
	int jobcant_employee = 0;
	private WSearchEditor bpartnerSearch = null;
	String desg = "";
	String dept = "";
	// ===
	private Checkbox allSelectField = new Checkbox();
	private int selectNo = 0;
	int leaveSupervisorBP_ID = 0;
	// ===

	SimpleDateFormat formatterwithtime = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
	SimpleDateFormat formatterwithouttime = new SimpleDateFormat("yyyy/MM/dd");
	private ArrayList saveList = new ArrayList();

	public WTakeover() {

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
		MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);
		MBPartner bpartner = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
		m_C_BPartner_ID = bpartner.getC_BPartner_ID();
		getEmpInfo(m_C_BPartner_ID);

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

		int AD_Column_ID = MColumn.getColumn_ID("C_BPartner", "C_BPartner_ID");
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

	} // dynParameter

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("height:15%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");

		grpReceivePanel.setStyle("height:55%; width:100%;   top:16%;  background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);

		grpbillInfo.setStyle("height:34%; width:100%; top:59%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);

		confirmPanel.setStyle("height:13px; width:15%;position:absolute; left:84%;top:94%; overflow:auto");
		form.appendChild(confirmPanel);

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

		Caption title = new Caption("Approval Document");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");
		// productColRow.setSpans("1,1,1,2,1");

		productColRow.appendCellChild(docNoLabel, 2);
		productColRow.appendCellChild(docNoField, 3);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");

		productColRow.appendCellChild(docTypeLabel, 2);
		productColRow.appendCellChild(docTypeField, 5);
		docTypeLabel.setStyle("font-weight:bold");

		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn, 2);

		productColRow = productRows.newRow();
		// productColRow.setSpans("1,5");

		productColRow.appendCellChild(lHistory, 2);
		productColRow.appendCellChild(fHistory, 10);
		lHistory.setStyle("font-weight:bold");

		productColRow = productRows.newRow();
		productColRow.appendCellChild(answerLabel, 1);
		answerLabel.setStyle("font-weight:bold");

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
		answerField.setWidth("75px");

		// productColRow = productRows.newRow();
		productColRow.appendCellChild(msgLabel, 1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField, 7);
		msgField.setStyle("width:100%;height:30px;overflow:auto");
		msgField.setMultiline(true);
		// fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto;
		// border: 1px solid #7F9DB9;'></div>");

		// msgField.setWidth("500px");
		// msgField.setMultiline(true);

		// productColRow = productRows.newRow();
		productColRow.appendCellChild(forwardLabel, 2);
		forwardLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");

		productColRow = productRows.newRow();
		Label empty = new Label();
		productColRow.appendCellChild(empty, 1);
		productColRow.appendCellChild(empty, 1);
		productColRow.appendCellChild(empty, 1);
		productColRow.appendCellChild(empty, 7);

		desigLabel2.setStyle("font-weight: bold;");// color:#666699; font-size:12px;");
		productColRow.appendCellChild(desigLabel2, 2);
		productColRow.appendCellChild(desigField2, 2);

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

		String sql = " SELECT 	count(AD_WF_Activity_ID) as total_activity" + " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_LeaveApplication lv on (tb.tablename = 'T_LeaveApplication' and lv.T_LeaveApplication_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_LeaveApplication' then lv.T_LeaveApplication_ID " + " end) is not null";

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

		if (source == detailBtn) { // reqButton
			if (m_AD_WF_Activity_ID > 0) {
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;
				AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
			} else {
				return;
			}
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
		}
		// Toggle Qty Enabled
		else if (source instanceof Checkbox || source instanceof Radio) {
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
		String sqlOrderBy = " activityCreatedDate ";
		//
		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300,
				Env.getAD_Client_ID(Env.getCtx()));
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = "   SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate " + " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join T_HR_Handover ordr on (tb.tablename = 'T_HR_Handover' and ordr.T_HR_Handover_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=" + AD_User_ID + ") "
				+ " AND (case when tb.tablename = 'T_HR_Handover' then ordr.T_HR_Handover_ID  end) is not null"
				+ sqlCondition + " ORDER BY a.Created ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();

				line.add(rs.getInt(1));
				line.add(rs.getTimestamp(2));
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
	Label lAmt = new Label("Total Leave Day ");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Leave Receive Date");
	Label lvdateFrom = new Label("Date From");
	Label lvdateto = new Label("Date To");
	Label lv = new Label("Leave Type");
	Label purpose = new Label("Leave Purpose");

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
		saveList.clear();

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);

		t = new Label("Sl");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		Label l = new Label("Employee");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 3);

		l = new Label("Department");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Designation");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Business Unit");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Job Location");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Separation Date");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Handover To");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 3);

		l = new Label("Department (of Receiver)");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Handover Items / Tasks");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 4);

		l = new Label("Acknowledge");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 2);

		l = new Label("Acknowledgement Remark");
		l.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(l, 4);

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
		bpartnerSearch.setValue(null);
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
		Timestamp rcvDate = (Timestamp) aline.get(1);

		MWFActivity activity = new MWFActivity(Env.getCtx(), activity_ID, null);
		MTable table = new MTable(Env.getCtx(), activity.getAD_Table_ID(), null);
		MHRHandover handoverRecord = new MHRHandover(Env.getCtx(), activity.getRecord_ID(), null);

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
		t.setValue("" + handoverRecord.getC_BPartner().getValue() + "_" + handoverRecord.getC_BPartner().getName());
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label();
		t.setValue("" + handoverRecord.getHR_Department().getName());
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		t.setValue("" + handoverRecord.getHR_Job().getName());
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		MOrg org = new MOrg(Env.getCtx(), handoverRecord.getAD_Org_ID(), get_TrxName());
		t.setValue("" + org.getName());
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		t.setValue("" + handoverRecord.getUser2().getName());
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		t.setValue("" + formatterwithouttime.format(handoverRecord.getServiceDate()));
		rcvProductColRow.appendCellChild(t, 2);

		t = new Label();
		t.setValue("" + handoverRecord.getHandover_To().getValue() + "_" + handoverRecord.getHandover_To().getName());
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label();
		t.setValue("" + handoverRecord.getHR_DepartmentSub().getName());
		rcvProductColRow.appendCellChild(t, 2);

		Textbox remarks = new Textbox();
		remarks.setValue(handoverRecord.getHelp());
		remarks.setMultiline(true);
		remarks.setReadonly(true);
		remarks.setWidth("100%");
		rcvProductColRow.appendCellChild(remarks, 4);
		remarks.setStyle("height:30px;overflow:auto");

		Checkbox ab = new Checkbox();
		ab.setSelected(false);
		ab.setEnabled(true);
		ab.addActionListener(this);
		rcvProductColRow.appendCellChild(ab, 2);
		if(handoverRecord.isConfirmed())
			ab.setSelected(true);
		

		Textbox ackRemark = new Textbox();
		if (handoverRecord.getDescription() != null)
			ackRemark.setValue(handoverRecord.getDescription());
		ackRemark.setMultiline(true);
		ackRemark.setReadonly(false);
		ackRemark.setWidth("100%");
		rcvProductColRow.appendCellChild(ackRemark, 4);
		ackRemark.setStyle("height:30px;overflow:auto");

		//
		Vector ackList = new Vector();
		ackList.add(ab);
		if (ab.isSelected())
			ackList.add("Y");
		else
			ackList.add("N");
		ackList.add(ackRemark);
		saveList.add(ackList);

	} // addDisplay

	private void getEmployeeInfo(int HR_Employee_ID) {

		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		sql = new StringBuffer("");

		sql.append("Select" + " dept.name as dept," + " job.name as desig " + " from" + " hr_employee as emp"
				+ "  join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ "  join hr_job as job on (job.hr_job_id = emp.hr_job_id)" + " where" + " emp.hr_employee_id = "
				+ HR_Employee_ID + " and emp.isactive = 'Y'");

		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				dept = rs.getString(1);
				desg = rs.getString(2);

			}

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {

			boolean isAtleastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtleastOneSelected = true;
					Vector line = (Vector) m_activity_List.get(i); // mrList
					m_AD_WF_Activity_ID = (Integer) line.get(0);
					if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
						FDialog.error(m_WindowNo, form, "FillMandatory",
								"Selected document is already processed from another window.");
						isEntered = false;
						return;
					}
					//
					//check if  acknowledged or not										
					if (answer_ID == 1 && forwardTo_ID <= 0) {
						Vector ackList = (Vector) saveList.get(i);
						Checkbox ab = (Checkbox) ackList.get(0);
						Textbox ack_remarks_box = (Textbox)ackList.get(2);
						String ack_remarks = ack_remarks_box.getValue();
						if(!ab.isSelected() ) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is not acknowledged yet .");
							isEntered = false;
							return;
						}
						if(ab.isSelected() && (ack_remarks == null || ack_remarks.length() <= 0)) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Acknowledgement remark is mandatory for acknowledged document.");
							isEntered = false;
							return;
						}
					}
 				}
			}

			if (!isAtleastOneSelected) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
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
							Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve "));// +sms));
					isEntered = false;
					return;
				}
			}

			String fw_msg = "";
			String fw_name = "";

			if (forwardTo_ID > 0) {

				if (forwardTo_ID == AD_User_ID) {
					FDialog.error(m_WindowNo, form, "Error", " Please select corect supervisor to forward.");
					isEntered = false;
					return;
				}

				boolean isApproved = false;
				MUser user = new MUser(Env.getCtx(), forwardTo_ID, null);
				MRole[] roles = getRoles(forwardTo_ID);
				for (int i = 0; i < roles.length; i++) {
					MRole role = roles[i];

					BigDecimal roleAmt = role.getAmtApproval();
					if (roleAmt.compareTo(Env.ZERO) == 1) {
						isApproved = true;
						break;
					}
				}

				if (isApproved == false) {
					FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found");
					isEntered = false;
					return;
				}
			}

			if (forwardTo_ID <= 0) {
				fw_msg = "<font color=red size=3><b> N.B. This Document will be Completed. There will be no further way to forward. </b> </font>";
			}

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to save ?</br>  " + fw_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								cmd_save();
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							isEntered = false;

						} else {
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

		selectNo = 0;
		if (source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(allSelectField));

				if (isSelectionSelected(source)) {
					selectNo++;
				}
			}
		}

		selectNo = 0;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector line = (Vector) m_activity_List.get(i); // mrList

				m_AD_WF_Activity_ID = (Integer) line.get(0);
				m_activity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
				MTable table = new MTable(Env.getCtx(), m_activity.getAD_Table_ID(), null);
				MHRHandover handoverRecord = new MHRHandover(Env.getCtx(), m_activity.getRecord_ID(), null);
				// =====End
				docNoField.setValue(handoverRecord.getDocumentNo());
				String history = getApprovalHistory(m_AD_WF_Activity_ID);
				fHistory.setContent("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"
						+ history + "</div>");
				msgField.setValue(null);

				selectNo++;
			}
		}

		if (selectNo > 1) {
			m_AD_WF_Activity_ID = 0;
			m_activity = null;
			docTypeField.setValue("");
			docNoField.setValue("");
			bpartnerSearch.setValue(null);
			forwardTo_ID = 0;
			msgField.setValue(null);
			fHistory.setContent(
					"<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
			answer_ID = 0;
			answerField.setValue(null);

		}

	} // cmd_selection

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
			boolean isAtleastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtleastOneSelected = true;
					Vector line = (Vector) m_activity_List.get(i); // mrList
					m_AD_WF_Activity_ID = (Integer) line.get(0);
					if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
						FDialog.error(m_WindowNo, form, "FillMandatory",
								"Selected document is already processed from another window.");
						isEntered = false;
						return;
					}
					
					//check if  acknowledged or not										
					if (answer_ID == 1 && forwardTo_ID <= 0) {
						Vector ackList = (Vector) saveList.get(i);
						Checkbox ab = (Checkbox) ackList.get(0);
						Textbox ack_remarks_box = (Textbox)ackList.get(2);
						String ack_remarks = ack_remarks_box.getValue();
						if(!ab.isSelected() ) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is not acknowledged yet .");
							isEntered = false;
							return;
						}
						if(ab.isSelected() && (ack_remarks == null || ack_remarks.length() <= 0)) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Acknowledgement remark is mandatory for acknowledged document.");
							isEntered = false;
							return;
						}
						//end
					}
					//
				}
			}

			if (!isAtleastOneSelected) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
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
		String docNo = ""; // docNoField.getValue();;

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {

				Vector line = (Vector) m_activity_List.get(i); // mrList
				m_AD_WF_Activity_ID = (Integer) line.get(0);

				try {
					trx = null;
					trx = Trx.get(Trx.createTrxName("WApprovalWorkflow"), true);
					trx.start();

					if (trx.isActive()) {
						set_TrxName(trx.getTrxName());
						MWFActivity mactivity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, get_TrxName());
						MWFNode node = mactivity.getNode();

						MHRHandover Doc = new MHRHandover(Env.getCtx(), mactivity.getRecord_ID(), get_TrxName());
						docNo = "" + Doc.getDocumentNo();

						// update acknowledge data
						if (saveList.size() > 0) {
							Vector ackList = (Vector) saveList.get(i);
							Checkbox ab = (Checkbox) ackList.get(0);
							String ack_value = (String) ackList.get(1);
							Textbox ack_remarks_box = (Textbox)ackList.get(2);
							String ack_remarks = ack_remarks_box.getValue();
							//
							if ("N".equals(ack_value) && ab.isSelected()) {
								Doc.setIsConfirmed(true);
								//
								Doc.setDateProcessed(new Timestamp(System.currentTimeMillis()));
								Doc.setConfirmBy_ID(m_C_BPartner_ID);
								if(ack_remarks != null && ack_remarks.length() > 0)
									Doc.setDescription(ack_remarks);
 								//
								if (!Doc.save()) {
									iscommit = false;
									info = "Error. Can not update acknowledge info.Document No : " + docNo;
									break;
								}
							}
						}
						//

						if (answer_ID == 1 && forwardTo_ID > 0) {
							boolean isSave = mactivity.forwardTo(forwardTo_ID, textMsg);
							if (isSave == true) {
								if (forwardTo_ID != mactivity.getAD_User_ID()) {
									iscommit = false;
									info = info + " Can not forward for next approval.Document No : " + docNo;

								} else {
									if (mactivity.getAD_Table_ID() > 0) {
										MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(),
												get_TrxName());
										MUser fwusr = new MUser(Env.getCtx(), forwardTo_ID, get_TrxName());
										String fw_name = fwusr.getName();
										if (fwusr.getC_BPartner_ID() > 0) {
											MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(),
													get_TrxName());
											fw_name = fw_bp.getName();
										}
										info = " Forwarded to " + fw_name + " for next approval. ERP Document No : "
												+ docNo;
									}
								}
							} else {
								iscommit = false;
								info = "Error. Can not forward for next approval.Document No : " + docNo;

							}
						}
						// User Choice - Answer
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
									MHRHandover blchk = new MHRHandover(Env.getCtx(), mactivity.getRecord_ID(),
											get_TrxName());
									if ("Y".equals(value)) {
										if (!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)) {
											iscommit = false;
											info = " <br> Document could not be completed. Please try again.   ERP Document No : "
													+ blchk.getDocumentNo() + " , Document Status : "
													+ blchk.getDocStatus();
											// =========For Log
											MWFProcess process = new MWFProcess(Env.getCtx(),
													mactivity.getAD_WF_Process_ID(), get_TrxName());
											info = "\n" + process.getTextMsg() + "\n";
										} else {
											info = " Document Approved.";
										}
									} else {
										MUser fwusr = new MUser(Env.getCtx(), blchk.getCreatedBy(), get_TrxName());
										String fw_name = fwusr.getName();
										if (fwusr.getC_BPartner_ID() > 0) {
											MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(),
													get_TrxName());
											fw_name = fw_bp.getName();
										}
										info = " <br> Document is rejected and send to " + fw_name
												+ " for checking again.";
									}
								}
							} else {
								iscommit = false;
								info = "Error. Can not approve.Document No : " + docNo;
								// =========For Log
							}
						} else {
							info = "Error. Can not approve .Check the workflow node. Document No : " + docNo;
							iscommit = false;
						}

						if (iscommit == true) {

							trx.commit();
						} else {
							isSave = false;
							iscommit = false;
							info = info + "Error. Rolled Back ";
							try {
								trx.rollback();
							} catch (Exception e1) {
							}
						}
					} else { // Transaction is not active

						// =========For Log
						iscommit = false;
						info = info + "Error. Rolled Back ";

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
					iscommit = false;
					info = info + "Error. Rolled Back ";

					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					System.out.println("Role backed ");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>"
							+ e.getMessage();

				} finally {
					if (trx != null)
						trx.close();
					trx = null;
				}
			}
		}
		//
		FDialog.info(m_WindowNo, form, "info", info);
		clear();
	}

	private void clear() {// =================2019-01-23
		isEntered = false;

		m_AD_WF_Activity_ID = 0;
		m_activity = null;
		docTypeField.setValue("");
		docNoField.setValue("");
		bpartnerSearch.setValue(null);
		forwardTo_ID = 0;
		msgField.setValue(null);
		fHistory.setContent("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID = 0;
		answerField.setValue(null);

		doctype_asc = 0;
		rcvDate_asc = 0;
		docNo_asc = 0;
		bp_asc = 0;
		amt_asc = 0;
		prepared_asc = 0;
		desigField2.setValue(null);
		totalDocField.setValue("" + getUserActivitiesCount());

		addReceiveLines();
		allSelectField.setSelected(false);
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
			forwardTo_ID = 0;
			search_BPartner_ID = 0;
			if (value != null) {
				search_BPartner_ID = Integer.parseInt(("" + value));
				String sql = "select ad_user_ID from ad_user where c_bpartner_id=" + search_BPartner_ID
						+ " and ad_client_id=" + Env.getAD_Client_ID(Env.getCtx()) + " and isactive='Y' ";
				forwardTo_ID = DB.getSQLValue(null, sql);

				desigField2.setValue(null);
				String desg = getdesignation(search_BPartner_ID);
				desigField2.setValue(desg);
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

	private String getdesignation(int C_BPartner_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String desg = "";
		String sql = "Select Distinct job.name as desig,  dept.name as dept, job.jobcant  \r\n"
				+ "				from 	hr_employee emp  \r\n"
				+ "				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) \r\n"
				+ "				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) 				 \r\n"
				+ "				 where emp.ad_client_id =  " + AD_Client_ID + "				 and emp.C_BPartner_ID= "
				+ C_BPartner_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				desg = rs.getString(1) + "-" + rs.getString(2);
				jobcant_super = rs.getInt(3);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);

		}
		return desg;
	}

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
				list.add(new MRole(Env.getCtx(), rs, get_TrxName()));
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		m_roles = new MRole[list.size()];
		list.toArray(m_roles);
		return m_roles;

	}

	private void getEmpInfo(int bpartner_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "Select Distinct job.jobcant "
				+ " , ( select sup.c_bpartnersr_id from T_HR_LeaveSupervisor sup join c_bpartner bp on (bp.c_bpartner_ID = sup.c_bpartnersr_id) "
				+ "  where sup.C_Bpartner_ID =  " + bpartner_id + " and sup.datefinish is null "
				+ " order by datestart desc fetch first row only ) supervisor_ID, emp.hr_employee_ID "
				+ " from 	hr_employee emp  " + " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+ " where emp.ad_client_id = " + AD_Client_ID + " and emp.C_BPartner_ID=" + bpartner_id;
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				jobcant_employee = rs.getInt(1);
				leaveSupervisorBP_ID = rs.getInt(2);
				hr_employee_id = rs.getInt(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//
		forwardTo_ID = 0;
		desigField2.setValue("");
		if (leaveSupervisorBP_ID > 0) {
			forwardTo_ID = getPersonalUserID(leaveSupervisorBP_ID);
			String desg = getdesignation(leaveSupervisorBP_ID);
			desigField2.setValue(desg);
		}
	}

	private int getPersonalUserID(int C_Bpartner_ID) {

		int User_ID = 0;
		String sql = "select usr.AD_User_ID from AD_User usr "
				+ "		join AD_User_Roles rusr on(usr.AD_User_ID = rusr.AD_User_ID) "
				+ "		join AD_Role role on(role.AD_Role_ID = rusr.AD_Role_ID) " + "		where usr.C_Bpartner_ID = "
				+ C_Bpartner_ID + "		and role.name like 'Payroll Personal Information%' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				User_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);

		}
		return User_ID;
	}

	int hr_employee_id = 0;

	private KeyNamePair[] getForward() {

		String sql = "";

		sql = " select \n" + "	he.hr_employee_id , he.value ||'_'||he.name\n" + "from \n" + "	hr_employee he "
				+ "where \n" + "	he.isactive ='Y' and he.IsHRLeaveApprover ='Y' \n" + " and he.hr_employee_id != "
				+ hr_employee_id + " order by \n" + "	he.value  ";

		return DB.getKeyNamePairs(sql, true);
	}

}
