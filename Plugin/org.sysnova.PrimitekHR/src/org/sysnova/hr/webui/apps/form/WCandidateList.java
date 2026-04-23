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

package org.sysnova.hr.webui.apps.form;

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
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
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
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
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
//import org.compiere.model.X_T_ChequeBookPages;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Attribute;
import org.eevolution.model.X_HR_Job;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.general.model.MBPartnerExt;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_HR_Education;
import org.sysnova.hr.model.X_HR_Experience;
import org.sysnova.hr.model.X_T_HR_Recruitment;
import org.sysnova.hr.model.X_T_RecruitmentCandidate;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.HtmlNativeComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

/*
 * Author: Ayesha
 */
public class WCandidateList extends CustomViewFormFactory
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
	private static CLogger log = CLogger.getCLogger(WCandidateList.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WPaymentForEachInvoice";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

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
	// private WEditor orgField;
	private WTableDirEditor orgField;

	private Label bankAccLabel = new Label("Bank Account");
	// private Listbox bankAccField = new Listbox();

	private Label DocLabel = new Label("Document Type");
	private Listbox DocField = new Listbox();

	private Label trxDateLabel = new Label("Payment Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label payAmtLabel = new Label("Payment Amount");
	private WNumberEditor payAmtField = new WNumberEditor();

	private Label actualPayAmtLabel = new Label("Actual Payment Amount");
	private WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true,
			DisplayType.Quantity, "");;

	private Label invLabel = new Label("Invoice");
	// private WSearchEditor invField = null;
	private Textbox invField = new Textbox();

	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();

	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();

	private Label billNoLabel = new Label("Ref. No");
	private Textbox billNoField = new Textbox();

	private Label invPayAmtLabel = new Label("Amount");
	private WNumberEditor invPayAmtField = new WNumberEditor("invPayAmtField", false, false, true, DisplayType.Quantity,
			"");

	private Label invTotalLabel = new Label("Invoice Amount");
	private Label invTotalField = new Label();

	private Label unpaid_invTotalLabel = new Label("Unallocated Amount");
	private Label unpaid_invTotalField = new Label();

	private Label salesRepLabel = new Label("User");// new Label("Sales Rep");
	private Label salesRepField = new Label();

	private Checkbox allSelectField = new Checkbox();

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_DocType_ID = 0;
	BigDecimal invPayamt = Env.ZERO;

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "";

	String sa;
	Textbox amnt = new Textbox();
	BigDecimal total = Env.ZERO;
	BigDecimal t = Env.ZERO;
	BigDecimal gt = Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");

	HashMap hm = new HashMap();
	////////////////////////////////////
	private Label salesRepField2 = new Label("");
	int loginUser_ID = 0;
	int AD_Client_ID = 0;
	int Sales_Rep_ID = 0;
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();
	private Label instrDateLabel = new Label("Instrument Date");
	private WDateEditor instrDateField = new WDateEditor();
	private Label branchLabel = new Label("Branch");
	// private Listbox branchField = new Listbox();
	private Textbox branchField = new Textbox();
	int T_Bank_ID = 0;
	int T_BankBranch_ID = 0;
	String refno = "";
	private Button bFile = new Button();
	private Label bankLabel = new Label("Bank");
	private Listbox bankField = new Listbox();
	int tenderno = 0;
	int C_bank_ID = 0;
	int ad_ref_List_ID = 0;
	private MAttachment m_attachment = null;
	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();
	private Listbox regionListField = new Listbox();
	private Label regionLabel = new Label("Area");
	int region_ID = 0;
	private ArrayList paymentLabelList = new ArrayList();
	private ArrayList allpayList = new ArrayList();
	HashMap hm_bankAcct = new HashMap();
	int Selected_C_Bank_Account_ID = 0;
	private ArrayList m_bankAcctList = new ArrayList();

	int C_BP_Group_ID = 0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_voidbtnList = new ArrayList();
	ArrayList reversebtnList = new ArrayList();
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
	private Label recruitmentLabel = new Label("Recruitment No*");
	private Listbox recruitmentField = new Listbox();
	int T_HR_Recruitment_ID = 0;

	private ArrayList savelist = new ArrayList();

	Panel summaryheaderPanel = new Panel();
	Grid totalheaderLayout = new Grid();
	Rows productColheaderRows = totalheaderLayout.newRows();
	Row productColheaderRow = null;

	private Textbox interviewerField = new Textbox();

	private Label proposeDesgField = new Label();
	private Label proposeDeptField = new Label();

	int gross_HR_Concept_ID = 0;
	int T_HR_RecruitmentDept_ID = 0;
	int T_HR_RecruitmentDesg_ID = 0;
	/////////////////////////////////////////////////////////////

	public WCandidateList() {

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

			// confirmPanel.setVisible(confirmPanel.A_OK, false);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private void viewData() {

		addPayment();
		allpayList = getAllpayList();
		for (int i = 0; i < allpayList.size(); i++) {
			int record_ID = (Integer) allpayList.get(i);
			addPaymentINFO(record_ID, i);
		}
		TotalField.setValue(df.format(totalAmt));

	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup desgL = null;
	MLookup orgL = null;
	MLookup deptL = null;
	MLookup locL = null;
	GeneralQueryCode gq = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		gq = new GeneralQueryCode();
		// Org
		orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int AD_Column_ID = gq.getColumnID("HR_Job", "HR_Job_ID");
		desgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.TableDir);

		AD_Column_ID = gq.getColumnID("HR_Department", "HR_Department_ID");
		deptL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.TableDir);

		AD_Column_ID = gq.getColumnID("C_ElementValue", "C_ElementValue_ID");
		String ValidationCode = " C_ElementValue.isactive ='Y' " + " and C_ElementValue.C_ElementValue_ID in ("
				+ getLocationSql() + ")" + "";
		locL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "User2_ID", 137, false, ValidationCode);

		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);

	} // dynParameter

	private String getLocationSql() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where " + "isactive ='Y' and ad_user_id=" + loginUser_ID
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
			extq = " and C_ElementValue_ID in( select User2_ID  " + "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    " + loginUser_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + ") " + extq;

		return sql;

	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		// row1.appendCellChild(new Label(), 2);

		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		orgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		recruitmentLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(recruitmentLabel, 1);
		recruitmentField.setRows(1);
		recruitmentField.setMold("select");
		KeyNamePair[] recruitmentFieldKeyNamePair = getrecruitment();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			recruitmentField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(recruitmentField, 2);
		recruitmentField.addActionListener(this);
		recruitmentField.setStyle("width: 100%");

		Label t = new Label("Proposed Designation");
		t.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(t, 2);
		row1.appendCellChild(proposeDesgField, 2);
		ZKUpdateUtil.setWidth(proposeDesgField, "100%");

		t = new Label("Department");
		t.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(proposeDeptField, 2);
		ZKUpdateUtil.setWidth(proposeDeptField, "100%");

		// row1.appendCellChild(new Label(), 4);

		//
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		t = new Label("Interviwer");
		t.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(interviewerField, 6);
		ZKUpdateUtil.setWidth(interviewerField, "100%");
		interviewerField.setMultiline(true);
		interviewerField.setReadonly(true);
		//
		// row1.appendCellChild(new Label(), 4);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private KeyNamePair[] getrecruitment() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select thr.T_HR_Recruitment_ID, thr.DocumentNo  from T_HR_Recruitment thr "
				+ " where thr.ad_client_id=" + AD_Client_ID + " and thr.AD_Org_ID=" + AD_Org_ID
				+ " and thr.isactive ='Y' and thr.docstatus in ('CO','CL') "
				+ " and exists (select 1 from T_RecruitmentCandidate hrc where hrc.T_HR_Recruitment_ID = thr.T_HR_Recruitment_ID and hrc.isactive ='Y' ) "
				+ " order by DocumentNo ";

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
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Candidate List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:77%; width:100%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);

		HtmlNativeComponent style = new HtmlNativeComponent("style");
		style.setPrologContent(
				".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 180% !important;}");
		grptotalPanel.setSclass("no-border-groupbox");
		form.appendChild(style);

		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:85%;top:88%;");
		// form.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	Label lblPayno = new Label("Payment No");
	Label lblDate = new Label("Payment Date");
	Label ccode = new Label("Customer Code");
	Label cname = new Label("Customer Name");
	Label lblInstrDate = new Label("Instrument Date");
	Label lblammount = new Label("Amount");

	String orderBy = null;
	int lblPayno_asc = 0;
	int lblDate_asc = 0;
	int ccode_asc = 0;
	int cname_asc = 0;
	int lblammount_asc = 0;
	int lblInstrDate_asc = 0;

	public void addPayment() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		//
		if (productColheaderRows != null) {
			productColheaderRows.getChildren().clear();
		}

		if (productColheaderRow != null) {
			productColheaderRow.getChildren().clear();
		}
		//

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		allpayList.clear();
		allSelectField.setSelected(false);

		savelist.clear();

		Caption title2 = new Caption("Candidate List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);

		// grptotalPanel.appendChild(summaryListPanel);
		// summaryListPanel.setStyle("height:96%; width:100%;overflow:auto");
		// summaryListPanel.appendChild(grptotalPanelLayout);

		grptotalPanel.appendChild(summaryListPanel);
		grptotalPanel.appendChild(summaryheaderPanel);
		summaryListPanel.appendChild(grptotalPanelLayout);
		summaryheaderPanel.appendChild(totalheaderLayout);

		grptotalPanel.setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:99%;");
		summaryheaderPanel.setStyle("height:15%; width:180%;position:absolute;");
		summaryListPanel.setStyle("top:21%;height:81%; width:180%;overflow-y:scroll;position:absolute;");

		productColheaderRow = productColheaderRows.newRow(); // productColRow = productRows.newRow();
		productColheaderRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(allSelectField, 1);
		allSelectField.addActionListener(this);

		t = new Label("Name");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Mobile");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Email");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Degree");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Institute");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Work Experience (Years)");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Last Organization");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Last Designation");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Remarks");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Interview");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 2);

		t = new Label("Obtained Marks");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 2);

		t = new Label("Shortlist");
		t.setStyle("font-weight:bold;color:blue;");
		productColheaderRow.appendCellChild(t, 2);

		t = new Label("Proposed Salary");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Joining Date");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);
		//
		t = new Label("SBU");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Department");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);
		//
		t = new Label("Designation");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);
		//
		t = new Label("Location");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);
		//
		t = new Label("Genrate Offer Letter");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);

		t = new Label("Create Employee");
		t.setStyle("font-weight:bold;color:blue");
		productColheaderRow.appendCellChild(t, 3);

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
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 10);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		totalAmt = Env.ZERO;
		TotalField.setValue(df.format(totalAmt));
		TotalField.setStyle("font-weight: bold");
	}

	private void addPaymentINFO(int record_ID, int sl) {
		productColRow = productRows.newRow();

		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, null);

		cb = new Checkbox();
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb, 1);

		String aa = "";

		aa = recCand.getName();
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getPhone();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getEMail();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getDegreeName();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getEducational_Institute_Name();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getExperience();
		t = new Label(aa);
		productColRow.appendCellChild(t.rightAlign(), 3);

		aa = recCand.getOrganization();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getDesignation();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		aa = recCand.getDescription();
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		Button addBtn1 = new Button("Interview");
		String tooltiptext = "Interview";
		addBtn1.setTooltiptext(recCand.getName());
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:100%; left:01px; color: blue ;font-weight:bold");
		addBtn1.setEnabled(false);
		productColRow.appendCellChild(addBtn1, 2);

		aa = "" + df.format(recCand.getCostAverage());
		Label avgMarkst = new Label(aa);
		productColRow.appendCellChild(avgMarkst.rightAlign(), 2);

		Checkbox sb = new Checkbox();
		sb.addActionListener(this);
		sb.setSelected(recCand.isShortList());

		Div centerAlignDiv = new Div();
		centerAlignDiv.setStyle("display: flex; justify-content: center; width: 100%;");
		centerAlignDiv.appendChild(sb);
		productColRow.appendCellChild(centerAlignDiv, 2);

		WNumberEditor pSalaryField = new WNumberEditor("pSalary", false, false, true, DisplayType.Amount, "");
		ZKUpdateUtil.setWidth(pSalaryField.getComponent(), "100%");
		productColRow.appendCellChild(pSalaryField.getComponent(), 3);
		if (recCand.getAmount() != null)
			pSalaryField.setValue("" + recCand.getAmount());

		WDateEditor jfield = new WDateEditor();
		productColRow.appendCellChild(jfield.getComponent(), 3);
		System.out.println(" xcvxcv " + recCand.get_ID() + ", " + recCand.getDateTrx());
		if (recCand.getDateTrx() != null) {
			Timestamp ts = recCand.getDateTrx();
			jfield.setValue(ts);
		}
		//
		WTableDirEditor orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		productColRow.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		if (recCand.getAD_Org_ID() > 0) {
			orgField.setValue(recCand.getAD_Org_ID());
		} else if (AD_Org_ID > 0) {
			orgField.setValue(AD_Org_ID);
		}

		WTableDirEditor deptField = new WTableDirEditor("HR_Department_ID", false, false, true, deptL);
		productColRow.appendCellChild(deptField.getComponent(), 3);
		ZKUpdateUtil.setWidth(deptField.getComponent(), "100%");
		if (recCand.getHR_Department_ID() > 0) {
			deptField.setValue(recCand.getHR_Department_ID());
		} else if (T_HR_RecruitmentDept_ID > 0) {
			deptField.setValue(T_HR_RecruitmentDept_ID);
		}
		//
		WTableDirEditor desgField = new WTableDirEditor("HR_Job_ID", false, false, true, desgL);
		productColRow.appendCellChild(desgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(desgField.getComponent(), "100%");
		if (recCand.getHR_Job_ID() > 0) {
			desgField.setValue(recCand.getHR_Job_ID());
		} else if (T_HR_RecruitmentDesg_ID > 0) {
			desgField.setValue(T_HR_RecruitmentDesg_ID);
		}
		//
		WTableDirEditor locField = new WTableDirEditor("User2_ID", false, false, true, locL);
		productColRow.appendCellChild(locField.getComponent(), 3);
		ZKUpdateUtil.setWidth(locField.getComponent(), "100%");
		if (recCand.getUser2_ID() > 0)
			locField.setValue(recCand.getUser2_ID());
		//
		Button addBtn2 = new Button("Generate");
		tooltiptext = "Generate";
		addBtn2.setTooltiptext(recCand.getName());
		addBtn2.addEventListener(Events.ON_CLICK, this);
		addBtn2.setStyle("height: 20px; width:100%; left:01px; color: blue ;font-weight:bold");
		addBtn2.setEnabled(false);
		productColRow.appendCellChild(addBtn2, 3);

		Button addBtn3 = new Button("Create");
		tooltiptext = "Create";
		addBtn3.setTooltiptext(recCand.getName());
		addBtn3.addEventListener(Events.ON_CLICK, this);
		addBtn3.setStyle("height: 20px; width:100%; left:01px; color: blue ;font-weight:bold");
		addBtn3.setEnabled(false);
		productColRow.appendCellChild(addBtn3, 3);

		Vector line = new Vector();
		line.add(addBtn1); // 0 Interview
		line.add(sb); // 1 ShortList
		line.add(addBtn2); // 2 Generate
		line.add(jfield); // 3 joiningDate
		line.add(addBtn3); // 4 Create
		line.add(desgField); // 5 desgField
		line.add(pSalaryField); // 6 pSalaryField
		line.add(avgMarkst); // 7 pSalaryField
		//
		line.add(orgField); // 8 orgField
		line.add(deptField); // 9 deptField
		line.add(locField); // 10 locField
		//
		savelist.add(line);

		updateShortCB(sl, sb);
		updateGenerateCB(sl, addBtn2);
		updateCreateCB(sl, addBtn1);

		// String tooltip = recCand.getName();
		productColRow.setTooltiptext(recCand.getName());

		if (recCand.isPrinted()) {
			addBtn2.setLabel("Generated");
			addBtn2.setStyle("height: 20px; width:100%; left:01px; color: green ;font-weight:bold");
		}
		if (recCand.getHR_Employee_ID() > 0) {
			addBtn3.setLabel("Created");
			addBtn3.setStyle("height: 20px; width:100%; left:01px; color: green ;font-weight:bold");
			
			readonlyAllField(sl);
		}

	} // addDisplay

	private void readonlyAllField(int loc) {
		
		Vector line = (Vector) savelist.get(loc);
		Checkbox shortBtn = (Checkbox) line.get(1);
		WNumberEditor pSalaryField = (WNumberEditor) line.get(6);
		WTableDirEditor desgField = (WTableDirEditor) line.get(5);
		WTableDirEditor orgField = (WTableDirEditor) line.get(8);
		WTableDirEditor deptField = (WTableDirEditor) line.get(9);
		WTableDirEditor locField = (WTableDirEditor) line.get(10);
		WDateEditor jfield = (WDateEditor) line.get(3);
		
		shortBtn.setEnabled(false);
		pSalaryField.setReadWrite(false);
		desgField.setReadWrite(false);
		jfield.setReadWrite(false);
		//
		orgField.setReadWrite(false);
		deptField.setReadWrite(false);
		locField.setReadWrite(false);
		
	}

	private ArrayList getAllpayList() {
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
			extrawheresql = extrawheresql + " and pay.DateTrx <=  '" + createdTo + "' ";
		}

		String sqlOrderBy = " recCand.T_RecruitmentCandidate_ID ";

		String sql = " Select recCand.T_RecruitmentCandidate_ID  " + " from 	T_RecruitmentCandidate recCand "
				+ " where recCand.AD_Org_ID = " + AD_Org_ID + " and recCand.T_HR_Recruitment_ID = "
				+ T_HR_Recruitment_ID;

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
				data1.add(rs.getInt(1));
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

		if (source == recruitmentField) {
			T_HR_Recruitment_ID = 0;
			ListItem listItembankAcc = recruitmentField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_Recruitment_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_Recruitment_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			updateHeader();
			viewData();
		} else if (source == createdQTo) {
			viewData();
		} else if (source == createdQFrom) {
			viewData();
		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (source instanceof Button) {
			if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
				payment_isCheck();
			} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else {
				for (int loc = 0; loc < savelist.size(); loc++) {
					Vector line = (Vector) savelist.get(loc);
					Button interviewBtn = (Button) line.get(0);
					Button GenerateBtn = (Button) line.get(2);
					Button CreateBtn = (Button) line.get(4);

					if (source == interviewBtn) {
						int rec_ID = (Integer) allpayList.get(loc);

						Checkbox cb = (Checkbox) m_selectionList.get(loc);
						if (cb.isSelected() == false) {
							FDialog.error(m_WindowNo, form, "Error", "Select Record");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						int uloc = loc;
						WCandidateView ss = new WCandidateView(m_WindowNo, rec_ID);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							@Override
							public void onEvent(Event event) throws Exception {

								// update record
								updateRecordLine(uloc, cb);
								X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), rec_ID,
										null);
								Vector line = (Vector) savelist.get(uloc);
								Label avgMarkst = (Label) line.get(7);
								avgMarkst.setValue(
										"" + recCand.getCostAverage().setScale(2, BigDecimal.ROUND_HALF_EVEN));
								
								if (recCand.getHR_Employee_ID() > 0) {					
									readonlyAllField(uloc);
								}
							}
						});
					}
					//
					if (source == GenerateBtn) {
						int rec_ID = (Integer) allpayList.get(loc);

						Checkbox cb = (Checkbox) m_selectionList.get(loc);
						if (cb.isSelected() == false) {
							FDialog.error(m_WindowNo, form, "Error", "Select Record");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						WNumberEditor pSalaryField = (WNumberEditor) line.get(6);
						if (pSalaryField.getValue() != null) {
							BigDecimal pSalary = (BigDecimal) pSalaryField.getValue();
							if (pSalary.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error", "Enter Proposed Salary");
								confirmPanel.setEnabled("Ok", true);
								return;
							}
						} else {
							FDialog.error(m_WindowNo, form, "Error", "Enter Proposed Salary");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						WDateEditor jfield = (WDateEditor) line.get(3);
						Timestamp joiningdate = (Timestamp) jfield.getValue();
						if (joiningdate == null) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Joining Date");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						//
						WTableDirEditor orgField = (WTableDirEditor) line.get(8);
						int org_ID = 0;
						if (orgField.getValue() != null) {
							org_ID = Integer.parseInt(("" + orgField.getValue()));
						}
						if (org_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Organization.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						WTableDirEditor deptField = (WTableDirEditor) line.get(9);
						int dept_ID = 0;
						if (deptField.getValue() != null) {
							dept_ID = Integer.parseInt(("" + deptField.getValue()));
						}
						if (dept_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Department.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						//
						WTableDirEditor desgField = (WTableDirEditor) line.get(5);
						int desg_ID = 0;
						if (desgField.getValue() != null) {
							desg_ID = Integer.parseInt(("" + desgField.getValue()));
						}
						if (desg_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Designation");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						//
						WTableDirEditor locField = (WTableDirEditor) line.get(10);
						int loc_ID = 0;
						if (locField.getValue() != null) {
							loc_ID = Integer.parseInt(("" + locField.getValue()));
						}
						if (loc_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Location.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						//
						int pos = loc;
						try {
							FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to Offer ?",
									new Callback<Boolean>() {

										@Override
										public void onCallback(Boolean result) {
											if (result) {
												try {
													// print
													updateSalary(rec_ID, pos);
													updateRecordLine(pos, cb);
													//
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
					//
					if (source == CreateBtn) {
						int rec_ID = (Integer) allpayList.get(loc);

						Checkbox cb = (Checkbox) m_selectionList.get(loc);
						if (cb.isSelected() == false) {
							FDialog.error(m_WindowNo, form, "Error", "Select Record");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), rec_ID,
								get_TrxName());
						if (recCand.getHR_Employee_ID() > 0) {
							FDialog.error(m_WindowNo, form, "Error", "Already Employee created.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						WDateEditor jfield = (WDateEditor) line.get(3);
						if (jfield.getValue() == null) {
							FDialog.error(m_WindowNo, form, "Error", "Select Joining Date");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						WTableDirEditor orgField = (WTableDirEditor) line.get(8);
						int org_ID = 0;
						if (orgField.getValue() != null) {
							org_ID = Integer.parseInt(("" + orgField.getValue()));
						}
						if (org_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Organization.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}
						WTableDirEditor deptField = (WTableDirEditor) line.get(9);
						int dept_ID = 0;
						if (deptField.getValue() != null) {
							dept_ID = Integer.parseInt(("" + deptField.getValue()));
						}
						if (dept_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Department.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						WTableDirEditor desgField = (WTableDirEditor) line.get(5);
						int desg_ID = 0;
						if (desgField.getValue() != null) {
							desg_ID = Integer.parseInt(("" + desgField.getValue()));
						}
						if (desg_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Please select Designation");
							return;
						}

						WTableDirEditor locField = (WTableDirEditor) line.get(10);
						int loc_ID = 0;
						if (locField.getValue() != null) {
							loc_ID = Integer.parseInt(("" + locField.getValue()));
						}
						if (loc_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Enter Location.");
							confirmPanel.setEnabled("Ok", true);
							return;
						}

						C_BP_Group_ID = 0;
						C_BP_Group_ID = get_record_ID_from_table_by_name("C_BP_Group", "Employee");
						if (C_BP_Group_ID <= 0) {
							FDialog.error(m_WindowNo, form, "BP Group ID not found for Employee ");
							return;
						}

						gross_HR_Concept_ID = getHR_Concept_ID("Gross");
						if (gross_HR_Concept_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Gross type attribute not found. ");
							return;
						}

						int pos = loc;
						try {
							FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to create ?",
									new Callback<Boolean>() {

										@Override
										public void onCallback(Boolean result) {
											if (result) {
												try {
													// print
													createEmployee(rec_ID, pos);
													
													if (recCand.getHR_Employee_ID() > 0) {					
														readonlyAllField(pos);
													}
													//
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
				}
			}
		}
	}

	private void updateRecordLine(int sl, Object source) {
		updateShortCB(sl, source);
		updateGenerateCB(sl, source);
		updateCreateCB(sl, source);
	}

	private int getHR_Concept_ID(String attrType) {
		String sql = "";
		int record_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			sql = " select  HR_Concept_ID  from HR_Concept  where type ='B' " + " and (AD_Org_ID =  " + AD_Org_ID
					+ " or AD_Org_ID = 0 ) ";

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				record_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return record_ID;
	}

	private void updateSalary(int rec_ID, int loc) {
		Vector line = (Vector) savelist.get(loc);
		WDateEditor jfield = (WDateEditor) line.get(3);
		Timestamp joiningdate = (Timestamp) jfield.getValue();

		WTableDirEditor desgField = (WTableDirEditor) line.get(5);
		int desg_ID = 0;
		if (desgField.getValue() != null) {
			desg_ID = Integer.parseInt(("" + desgField.getValue()));
		}

		WTableDirEditor orgField = (WTableDirEditor) line.get(8);
		int org_ID = 0;
		if (orgField.getValue() != null) {
			org_ID = Integer.parseInt(("" + orgField.getValue()));
		}

		WTableDirEditor deptField = (WTableDirEditor) line.get(9);
		int dept_ID = 0;
		if (deptField.getValue() != null) {
			dept_ID = Integer.parseInt(("" + deptField.getValue()));
		}

		WTableDirEditor locField = (WTableDirEditor) line.get(10);
		int loc_ID = 0;
		if (locField.getValue() != null) {
			loc_ID = Integer.parseInt(("" + locField.getValue()));
		}

		boolean isCommit = true;
		info = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("createEmployee"), true);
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
				// bp creation
				X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), rec_ID, get_TrxName());
				WNumberEditor pSalaryField = (WNumberEditor) line.get(6);
				if (pSalaryField.getValue() != null) {
					BigDecimal pSalary = (BigDecimal) pSalaryField.getValue();
					recCand.setAmount(pSalary);
				}
				//
				recCand.setDateTrx(joiningdate);
				recCand.setHR_Job_ID(desg_ID);
				recCand.setHR_Department_ID(dept_ID);
				recCand.setAD_Org_ID(org_ID);
				recCand.setUser2_ID(loc_ID);
				//
				if (!recCand.save()) {
					isCommit = false;
					info = info + "Salary not saved for " + recCand.getName();
				} else {
					// info = info + "Employee Created. [ " + bp.getValue() + " ]";
				}

				//
				if (isCommit == true) {
					trx.commit();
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

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			if (isCommit) {
				// print
				printReport(rec_ID, "Offer Letter");
				FDialog.info(m_WindowNo, form, "info", "Offer Letter Printed");
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}
		//
	}

	private void updateHeader() {
		//
		interviewerField.setValue("");
		proposeDesgField.setValue("");
		proposeDeptField.setValue("");

		T_HR_RecruitmentDept_ID = 0;
		T_HR_RecruitmentDesg_ID = 0;
		//
		if (T_HR_Recruitment_ID > 0) {
			X_T_HR_Recruitment rec = new X_T_HR_Recruitment(Env.getCtx(), T_HR_Recruitment_ID, get_TrxName());

			String sql = " Select string_agg((select name from HR_Employee he where he.HR_Employee_ID = inpoolLn.HR_Employee_ID ),',') allName "
					+ " from 	T_HR_InterviewerPool inpool"
					+ " join T_HR_InterviewerPoolLine  inpoolLn on ( inpool.T_HR_InterviewerPool_ID = inpoolLn.T_HR_InterviewerPool_ID ) "
					+ " where inpool.T_HR_InterviewerPool_ID = " + rec.getT_HR_InterviewerPool_ID()
					+ " and inpoolLn.isActive  =  'Y' ";
			String interviewPool = DB.getSQLValueString(null, sql, new Object[] {});
			if(interviewPool != null)
				interviewerField.setValue("" + interviewPool);

			proposeDesgField.setValue("" + rec.getProposedPosition());
			proposeDeptField.setValue("" + rec.getHR_Department().getName());
			//
			if (rec.getProposedPosition() != null) {
				sql = "select coalesce(HR_Job_ID,0) from HR_Job where lower(name) ='"
						+ rec.getProposedPosition().toLowerCase() + "' and isactive ='Y' ";
				T_HR_RecruitmentDesg_ID = DB.getSQLValue(null, sql);
			}
			if (rec.getHR_Department_ID() > 0) {
				sql = "select coalesce(HR_Department_ID,0) from HR_Department   where lower(name) ='"
						+ rec.getHR_Department().getName().toLowerCase() + "' and isactive ='Y' ";
				T_HR_RecruitmentDept_ID = DB.getSQLValue(null, sql);
			}

			AD_Org_ID = rec.getAD_Org_ID();
			orgField.setValue(AD_Org_ID);
		}
	}

	private void createEmployee(int rec_ID, int loc) {
		Vector line = (Vector) savelist.get(loc);
		WDateEditor jfield = (WDateEditor) line.get(3);
		Timestamp joiningdate = (Timestamp) jfield.getValue();

		WTableDirEditor desgField = (WTableDirEditor) line.get(5);
		int desg_ID = 0;
		if (desgField.getValue() != null) {
			desg_ID = Integer.parseInt(("" + desgField.getValue()));
		}

		WTableDirEditor orgField = (WTableDirEditor) line.get(8);
		int org_ID = 0;
		if (orgField.getValue() != null) {
			org_ID = Integer.parseInt(("" + orgField.getValue()));
		}

		WTableDirEditor deptField = (WTableDirEditor) line.get(9);
		int dept_ID = 0;
		if (deptField.getValue() != null) {
			dept_ID = Integer.parseInt(("" + deptField.getValue()));
		}

		WTableDirEditor locField = (WTableDirEditor) line.get(10);
		int loc_ID = 0;
		if (locField.getValue() != null) {
			loc_ID = Integer.parseInt(("" + locField.getValue()));
		}

		boolean isCommit = true;
		info = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("createEmployee"), true);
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
				// bp creation
				X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), rec_ID, get_TrxName());
				X_T_HR_Recruitment rec = new X_T_HR_Recruitment(Env.getCtx(), recCand.getT_HR_Recruitment_ID(),
						get_TrxName());

				int C_BPartner_ID = 0;

				MBPartnerExt bp = new MBPartnerExt(Env.getCtx(), 0, get_TrxName());
				bp.setName(recCand.getName());
				bp.setC_BP_Group_ID(C_BP_Group_ID);
				bp.setIsEmployee(true);
				bp.setJoiningDate(joiningdate);
				//
				if (!bp.save()) {
					isCommit = false;
					info = info + "Business Partner not saved for name - " + recCand.getName();
				} else {
					C_BPartner_ID = bp.get_ID();
					//
				}

				// Employee creation
				if (isCommit && C_BPartner_ID > 0) {
					MHREmployee emp = new MHREmployee(Env.getCtx(), 0, get_TrxName());
					emp.setC_BPartner_ID(C_BPartner_ID);
					if (org_ID > 0)
						emp.setAD_Org_ID(org_ID);
					else
						emp.setAD_Org_ID(AD_Org_ID);
					emp.setValue(bp.getValue());
					emp.setStartDate(joiningdate);
					if (dept_ID > 0)
						emp.setHR_Department_ID(dept_ID);
					else
						emp.setHR_Department_ID(rec.getHR_Department_ID());
					emp.setHR_Job_ID(desg_ID);
					emp.setEMailUser(recCand.getEMail());
					emp.setPhone2(recCand.getPhone());
					emp.setName(recCand.getName());
					emp.setHelp(recCand.getDescription());
					if (loc_ID > 0)
						emp.setUser2_ID(loc_ID);
					//
					if (!emp.save()) {
						isCommit = false;
						info = info + "Employee not saved for " + recCand.getName();
					} else {
						recCand.setHR_Employee_ID(emp.get_ID());
						if (!recCand.save()) {
							isCommit = false;
							info = info + "Employee not saved for " + recCand.getName();
						} else {
							info = info + "Employee Created. [ " + bp.getValue() + " ]";
						}

						//
						if (isCommit) {
							if (recCand.getDegreeName() != null || recCand.getEducational_Institute_Name() != null) {
								X_HR_Education edu = new X_HR_Education(Env.getCtx(), 0, get_TrxName());
								edu.setC_BPartner_ID(C_BPartner_ID);
								edu.setHR_Employee_ID(emp.get_ID());
								//
								if (recCand.getDegreeName() != null)
									edu.setMajorSubject(recCand.getDegreeName());
								if (recCand.getEducational_Institute_Name() != null)
									edu.setEducational_Institute_Name(recCand.getEducational_Institute_Name());
								//
								if (!edu.save()) {
									isCommit = false;
									info = info + "Employee Education not saved for " + recCand.getName();
								}
							}
						}
						//
						if (isCommit) {
							if (recCand.getExperience() != null || recCand.getOrganization() != null
									|| recCand.getDesignation() != null) {
								X_HR_Experience exp = new X_HR_Experience(Env.getCtx(), 0, get_TrxName());
								exp.setC_BPartner_ID(C_BPartner_ID);
								//
								if (recCand.getOrganization() != null)
									exp.setName(recCand.getOrganization());
								if (recCand.getDesignation() != null)
									exp.setDescription(recCand.getDesignation());
								if (recCand.getExperience() != null)
									exp.setServiceLength(recCand.getExperience() + " Years");
								//
								if (!exp.save()) {
									isCommit = false;
									info = info + "Employee Experience not saved for " + recCand.getName();
								}
							}
						}

						//

						if (recCand.getAmount() != null) {
							X_HR_Attribute attr = new X_HR_Attribute(Env.getCtx(), 0, get_TrxName());
							attr.setHR_Employee_ID(emp.get_ID());
							attr.setC_BPartner_ID(C_BPartner_ID);
							attr.setHR_Concept_ID(gross_HR_Concept_ID);
							attr.setValidFrom(joiningdate);
							attr.setAmount(recCand.getAmount());

							if (!attr.save()) {
								isCommit = false;
								info = info + "Gross Attribute not saved for " + recCand.getName();
							} else {
							}
						}
					}
				}
				//
				if (isCommit == true) {
					trx.commit();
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

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			if (isCommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void payment_isCheck() {
		try {
			boolean isselection = false;

			for (int loc = 0; loc < savelist.size(); loc++) {
				Vector line = (Vector) savelist.get(loc);
				Checkbox shortBtn = (Checkbox) line.get(1);
				if (isSelectionSelected(shortBtn)) {
					int record_ID = (Integer) allpayList.get(loc);
					X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID,
							get_TrxName());
					// if (recCand.isShortList())
					// continue;
					isselection = true;
				}
			}

			if (!isselection) {
				FDialog.error(m_WindowNo, form, "Error", "No new record found for shorlist entry.");
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, "Save Confirmation", "Do you want to update ?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								payment_Save();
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

	private void payment_Save() {
		try {

			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			MDocType doc = new MDocType(Env.getCtx(), C_DocType_ID, null);
			Boolean isCommit = true;
			info = "";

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
				for (int loc = 0; loc < savelist.size(); loc++) {
					Vector line = (Vector) savelist.get(loc);
					Checkbox shortBtn = (Checkbox) line.get(1);
					if (isSelectionSelected(shortBtn)) {
						int record_ID = (Integer) allpayList.get(loc);

						WTableDirEditor desgField = (WTableDirEditor) line.get(5);
						WDateEditor jfield = (WDateEditor) line.get(3);
						Timestamp joiningdate = (Timestamp) jfield.getValue();
						int desg_ID = 0;
						if (desgField.getValue() != null) {
							desg_ID = Integer.parseInt(("" + desgField.getValue()));
						}
						//
						WTableDirEditor orgField = (WTableDirEditor) line.get(8);
						int org_ID = 0;
						if (orgField.getValue() != null) {
							org_ID = Integer.parseInt(("" + orgField.getValue()));
						}

						WTableDirEditor deptField = (WTableDirEditor) line.get(9);
						int dept_ID = 0;
						if (deptField.getValue() != null) {
							dept_ID = Integer.parseInt(("" + deptField.getValue()));
						}

						WTableDirEditor locField = (WTableDirEditor) line.get(10);
						int loc_ID = 0;
						if (locField.getValue() != null) {
							loc_ID = Integer.parseInt(("" + locField.getValue()));
						}

						//
						X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID,
								get_TrxName());
						recCand.setIsShortList(isSelectionSelected(shortBtn));

						recCand.setDateTrx(joiningdate);
						recCand.setHR_Job_ID(desg_ID);
						recCand.setHR_Department_ID(dept_ID);
						recCand.setAD_Org_ID(org_ID);
						recCand.setUser2_ID(loc_ID);
						//
						if (!recCand.save()) {
							isCommit = false;
							info = "Recruitment Candidate shortlist not updated for " + recCand.getName() + " ";
						}
					}
				}

				//
				if (isCommit == true) {
					trx.commit();
					FDialog.info(m_WindowNo, form, "info", "Record Upadetd");
					viewData();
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
				FDialog.info(m_WindowNo, form, "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>");
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Recruitment Candidate not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clearAll() {
		m_selectionList.clear();
		viewData();
	}

	private void cmd_selection(Object source) {
		if (source == allSelectField) {
			for (int loc = 0; loc < m_selectionList.size(); loc++) {
				Checkbox cb = (Checkbox) m_selectionList.get(loc);
				cb.setSelected(isSelectionSelected(allSelectField));

				Vector line = (Vector) savelist.get(loc);
				Button b1 = (Button) line.get(0);
				b1.setEnabled(isSelectionSelected(source));

				updateShortCB(loc, source);
				updateGenerateCB(loc, source);
				updateCreateCB(loc, source);
				
				int record_ID = (Integer) allpayList.get(loc);
				X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, null);
				if (recCand.getHR_Employee_ID() > 0) {					
					readonlyAllField(loc);
				}
			}
		}

		if (m_selectionList.contains(source)) {
			int loc = m_selectionList.indexOf(source);

			Vector line = (Vector) savelist.get(loc);
			Button b1 = (Button) line.get(0);
			b1.setEnabled(isSelectionSelected(source));

			updateShortCB(loc, source);
			updateGenerateCB(loc, source);
			updateCreateCB(loc, source);
			
			int record_ID = (Integer) allpayList.get(loc);
			X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, null);
			if (recCand.getHR_Employee_ID() > 0) {					
				readonlyAllField(loc);
			}
		}

		//
		for (int loc = 0; loc < savelist.size(); loc++) {
			Vector line = (Vector) savelist.get(loc);
			Checkbox shortBtn = (Checkbox) line.get(1);
			Checkbox cb = (Checkbox) m_selectionList.get(loc);
			//
			if (source == shortBtn) {
				saveShortUpdate(loc);
				updateGenerateCB(loc, cb);
				break;
			}
			//
		}

		//
	} // cmd_selection

	private void saveShortUpdate(int loc) {
		boolean isCommit = true;
		info = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("saveShortUpdate"), true);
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
				//
				int record_ID = (Integer) allpayList.get(loc);
				Vector line = (Vector) savelist.get(loc);
				Checkbox shortBtn = (Checkbox) line.get(1);

				X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, get_TrxName());
				recCand.setIsShortList(isSelectionSelected(shortBtn));
				//
				WTableDirEditor desgField = (WTableDirEditor) line.get(5);
				WDateEditor jfield = (WDateEditor) line.get(3);
				Timestamp joiningdate = (Timestamp) jfield.getValue();
				int desg_ID = 0;
				if (desgField.getValue() != null) {
					desg_ID = Integer.parseInt(("" + desgField.getValue()));
				}
				//
				WTableDirEditor orgField = (WTableDirEditor) line.get(8);
				int org_ID = 0;
				if (orgField.getValue() != null) {
					org_ID = Integer.parseInt(("" + orgField.getValue()));
				}
				WTableDirEditor deptField = (WTableDirEditor) line.get(9);
				int dept_ID = 0;
				if (deptField.getValue() != null) {
					dept_ID = Integer.parseInt(("" + deptField.getValue()));
				}
				WTableDirEditor locField = (WTableDirEditor) line.get(10);
				int loc_ID = 0;
				if (locField.getValue() != null) {
					loc_ID = Integer.parseInt(("" + locField.getValue()));
				}
				//
				recCand.setDateTrx(joiningdate);
				recCand.setHR_Job_ID(desg_ID);
				recCand.setHR_Department_ID(dept_ID);
				recCand.setAD_Org_ID(org_ID);
				recCand.setUser2_ID(loc_ID);
				//
				if (!recCand.save()) {
					info = info + " T_RecruitmentCandidate not saved.";
				}
				//
				if (isCommit == true) {
					trx.commit();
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

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			if (isCommit) {
				FDialog.info(m_WindowNo, form, "info", "Shorlist Updated");
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}

	}

	private void updateShortCB(int loc, Object source) {

		int record_ID = (Integer) allpayList.get(loc);
		Vector line = (Vector) savelist.get(loc);
		Checkbox shortBtn = (Checkbox) line.get(1);

		String sql = "select 1 from T_CandidateStage cs where cs.T_RecruitmentCandidate_ID = " + record_ID
				+ " and cs.isactive ='Y' "
				+ " and exists (select 1 from T_RecruitmentStage rs  where rs.T_RecruitmentStage_ID = cs.T_RecruitmentStage_ID  and rs.isfinalclose ='Y' ) "
				+ " fetch first row only ";
		int recExists_ID = DB.getSQLValue(get_TrxName(), sql);
		if (recExists_ID > 0) {
			if (isSelectionSelected(source)) {
				shortBtn.setEnabled(true);
			} else {
				shortBtn.setEnabled(false);
			}
		} else {
			shortBtn.setEnabled(false);
		}
		
		X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, null);
		if (recCand.isPrinted()) {					
			shortBtn.setEnabled(false);
		}		
	}

	private void updateGenerateCB(int loc, Object source) {
		int record_ID = (Integer) allpayList.get(loc);
		Vector line = (Vector) savelist.get(loc);
		Button b2 = (Button) line.get(2);
		Checkbox shortBtn = (Checkbox) line.get(1);
		WNumberEditor pSalaryField = (WNumberEditor) line.get(6);

		WTableDirEditor desgField = (WTableDirEditor) line.get(5);

		WTableDirEditor orgField = (WTableDirEditor) line.get(8);
		WTableDirEditor deptField = (WTableDirEditor) line.get(9);
		WTableDirEditor locField = (WTableDirEditor) line.get(10);

		WDateEditor jfield = (WDateEditor) line.get(3);

		String sql = "select 1 from T_CandidateStage cs where cs.T_RecruitmentCandidate_ID = " + record_ID
				+ " and cs.isactive ='Y' "
				+ " and exists (select 1 from T_RecruitmentStage rs  where rs.T_RecruitmentStage_ID = cs.T_RecruitmentStage_ID  and rs.isfinalclose ='Y' ) "
				+ " fetch first row only ";
		int recExists_ID = DB.getSQLValue(get_TrxName(), sql);
		if (recExists_ID > 0) {
			if (isSelectionSelected(source) && isSelectionSelected(shortBtn)) {
				b2.setEnabled(true);
				pSalaryField.setReadWrite(true);
				desgField.setReadWrite(true);
				jfield.setReadWrite(true);
				//
				orgField.setReadWrite(true);
				deptField.setReadWrite(true);
				locField.setReadWrite(true);
				//
			} else {
				b2.setEnabled(false);
				pSalaryField.setReadWrite(false);
				desgField.setReadWrite(false);
				jfield.setReadWrite(false);
				//
				orgField.setReadWrite(false);
				deptField.setReadWrite(false);
				locField.setReadWrite(false);
				//
			}
		} else {
			b2.setEnabled(false);
			pSalaryField.setReadWrite(false);
			desgField.setReadWrite(false);
			jfield.setReadWrite(false);
			//
			orgField.setReadWrite(false);
			deptField.setReadWrite(false);
			locField.setReadWrite(false);
			//
		}

		desgField.actionRefresh();
		orgField.actionRefresh();
		deptField.actionRefresh();
		locField.actionRefresh();
	}

	private void updateCreateCB(int loc, Object source) {
		int record_ID = (Integer) allpayList.get(loc);
		Vector line = (Vector) savelist.get(loc);
		Button b3 = (Button) line.get(4);

		WDateEditor jfield = (WDateEditor) line.get(3);
		WTableDirEditor desgField = (WTableDirEditor) line.get(5);

		X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), record_ID, null);

		if (recCand.isPrinted()) {
			b3.setEnabled(true);
			// jfield.setReadWrite(true);
			// desgField.setReadWrite(true);
		} else {
			b3.setEnabled(false);
			// jfield.setReadWrite(false);
			// desgField.setReadWrite(false);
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

			recruitmentField.removeAllItems();
			T_HR_Recruitment_ID = 0;
			KeyNamePair[] recruitmentFieldKeyNamePair = getrecruitment();
			for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
				recruitmentField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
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
		// System.out.println("test: ID: printed "+m_Name);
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
			para.setParameterName("T_Recruitmentcandidate_ID");
			para.setP_Number(rec_ID);
			para.setInfo("T_Recruitmentcandidate_ID");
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
		// m_pi.setRecord_ID(rec_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName("T_Recruitmentcandidate"), true);
		pp.startProcess(ctx, m_pi, trx1);
		updateEmployeeRecord(trx1, rec_ID);
		trx1.commit();
		trx1.close();
		// System.out.println("test: ID: printed ");
		return true;
	} // init

	private void updateEmployeeRecord(Trx trx12, int rec_ID) {
		X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), rec_ID, trx12.getTrxName());
		if (!recCand.isPrinted()) {
			recCand.setIsPrinted(true);
			recCand.saveEx();
		}
	}

	private int get_record_ID_from_table_by_name(String tablename, String recordName) {
		String sql = "";
		int record_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			sql = " select " + tablename + "_ID from " + tablename + " where name = '" + recordName + "' " + " " + " ";

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				record_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return record_ID;
	}

}
