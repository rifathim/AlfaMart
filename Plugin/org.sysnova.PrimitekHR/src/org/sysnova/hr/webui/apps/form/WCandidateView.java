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

 import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.event.ValueChangeEvent;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.hr.model.X_T_CandidateStage;
import org.sysnova.hr.model.X_T_RecruitmentCandidate;
import org.sysnova.hr.model.X_T_RecruitmentStage;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;

/*
 * Author: Ayesha
 */
public class WCandidateView extends Window implements EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCandidateView.class);

	/** List of all selectors */
	private ArrayList<Checkbox> m_selectionList = new ArrayList<>();
	private ArrayList<Vector<Object>> invList = new ArrayList<>();
	private ArrayList<Integer> invIDList = new ArrayList<>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	private Grid grptotalPanelLayout = new Grid();
	private Rows productRows = grptotalPanelLayout.newRows();
	private Row productRow = null;
	private Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	private Panel parameterPanel = new Panel();
	private Panel summaryListPanel = new Panel();

	private Label soLabel = new Label("Invoice  No");
	private Label soField = new Label();

	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();

	private Label soDateLabel = new Label("Invoice Date");
	private WDateEditor soDateField = new WDateEditor();

	private int m_rec_ID = 0;

	private Checkbox cb = new Checkbox();
	private DecimalFormat df = new DecimalFormat("#,###.00");

	private int m_WindowNo;

	/////////////////////////////////////////////////////////////
	private Label RecruitmentStageLabel = new Label("Interview Stage");
	private Listbox RecruitmentStageField = new Listbox();
	int T_HR_RecruitmentStage_ID = 0;

	private Label RecruitmentStageTypeLabel = new Label("Stage Type");
	private Listbox RecruitmentStageTypeField = new Listbox();
	int T_HR_RecruitmentStageType_ID = 0;

	private Label InterviewModeLabel = new Label("Mode");
	private Listbox InterviewModeField = new Listbox();
	int T_HR_InterviewMode_ID = 0;

	private Label trxDateLabel = new Label("Interview Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label resultLabel = new Label("Result");
	private Listbox resultField = new Listbox();
	int T_HR_result_ID = 0;

	private Label DurationTypeLabel = new Label("DurationType");
	private Listbox DurationTypeField = new Listbox();
	int T_HR_DurationType_ID = 0;

	private Label DurationLabel = new Label("Duration");
	WNumberEditor durationField = new WNumberEditor("duration", false, false, true, DisplayType.Amount, "");

	private Label tMarksLabel = new Label("Total Marks");
	WNumberEditor tMarksField = new WNumberEditor("tMarks", false, false, true, DisplayType.Amount, "");

	private Label oMarksLabel = new Label("Obtained Marks");
	WNumberEditor oMarksField = new WNumberEditor("oMarks", false, false, true, DisplayType.Amount, "");

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totaloAmt = Env.ZERO;
	BigDecimal totalavgAmt = Env.ZERO;

	BigDecimal totCnt = Env.ZERO;

	Label totalAmtl = new Label("");
	Label totaloAmtl = new Label("");
	
	private Button addBtn = new Button("Save Interview Stage Entry" );
 	/////////////////////////////////////////////////////////////

	public WCandidateView(int window_no, int rec_ID) {
		m_WindowNo = window_no;
		m_rec_ID = rec_ID;
		initForm();
		this.setHeight("90%");
		this.setWidth("80%");

		AEnv.showWindow(this);
	}

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			// confirmPanel.addButton("Update", "Delete16.png");
			createMainPanel();
			createSelectionPanel();

			viewData();

			confirmPanel.setVisible(confirmPanel.A_OK, false);
 			
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	ArrayList saveList = getOrderLine();

	private void viewData() {

		totalAmt = Env.ZERO;
		totaloAmt = Env.ZERO;
		totalavgAmt = Env.ZERO;
		totCnt = Env.ZERO;

		addOrderLine();
		ArrayList<Integer> billInv_List = getOrderLine();
		for (int i = 0; i < billInv_List.size(); i++) {
			int bill_MR_ID = (Integer) billInv_List.get(i);
			addOrderLineDetail(i + 1, bill_MR_ID);
		}

		updateTotal();
	}

	private void updateTotal() {
		totalAmtl.setValue("" + totalAmt);
		totaloAmtl.setValue("" + totaloAmt);

	}

	private ArrayList<Integer> getOrderLine() {

		ArrayList<Integer> data1 = new ArrayList<>();

		String sql = "Select T_CandidateStage_ID"
				// +" , (Select ls.AD_Ref_List_ID, ls.name " + " from AD_Reference ref "
				// + "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				// + " where ref.name = 'StageType' and ls.isactive ='Y) '
				+ " from T_CandidateStage where T_RecruitmentCandidate_ID= " + m_rec_ID + " and isActive='Y' " // and
				+ " order by T_CandidateStage_ID";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// Vector line = new Vector();
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data1;
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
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

		X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), m_rec_ID, null);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		Label empInfo = new Label("Candidate : "+recCand.getName());
		empInfo.setStyle("font-weight: bold;color: Blue ;text-align:center;font-size:15px");
		
		if(recCand.getHR_Employee_ID()>0) {	
  			empInfo.setValue("Candidate : "+recCand.getName()+" is already converted to Employee. You can not add/edit interview stage.");
			empInfo.setStyle("font-weight: bold;color:red;text-align:center;font-size:15px");			
			//Clients.showNotification("This Candidate is already converted to Employee. You can not add/edit interview stage."
			//		, Clients.NOTIFICATION_TYPE_ERROR, null, "middle_center", 0);
			addBtn.setEnabled(false);			
 		}		
		row1.appendCellChild(empInfo, 25);
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
				

		RecruitmentStageLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(RecruitmentStageLabel, 2);
		RecruitmentStageField.setRows(1);
		RecruitmentStageField.setMold("select");
		KeyNamePair[] recruitmentFieldKeyNamePair = getrecruitmentStage();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			RecruitmentStageField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(RecruitmentStageField, 3);
		RecruitmentStageField.addActionListener(this);
		RecruitmentStageField.setStyle("width: 100%");
		//
		RecruitmentStageTypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(RecruitmentStageTypeLabel, 2);
		RecruitmentStageTypeField.setRows(1);
		RecruitmentStageTypeField.setMold("select");
		recruitmentFieldKeyNamePair = getRecruitmentStageType();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			RecruitmentStageTypeField.appendItem(recruitmentFieldKeyNamePair[i].getName(),
					recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(RecruitmentStageTypeField, 3);
		RecruitmentStageTypeField.addActionListener(this);
		RecruitmentStageTypeField.setStyle("width: 100%");
		//
		InterviewModeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(InterviewModeLabel, 2);
		InterviewModeField.setRows(1);
		InterviewModeField.setMold("select");
		recruitmentFieldKeyNamePair = getInterviewMode();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			InterviewModeField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(InterviewModeField, 3);
		InterviewModeField.addActionListener(this);
		InterviewModeField.setStyle("width: 100%");
		//
		//
		DurationTypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(DurationTypeLabel, 2);
		DurationTypeField.setRows(1);
		DurationTypeField.setMold("select");
		recruitmentFieldKeyNamePair = getDurationType();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			DurationTypeField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(DurationTypeField, 3);
		DurationTypeField.addActionListener(this);
		DurationTypeField.setStyle("width: 100%");
		//
		DurationLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(DurationLabel, 2);
		row1.appendCellChild(durationField.getComponent(), 3);

		//
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		trxDateLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(trxDateLabel, 2);
		row1.appendCellChild(trxDateField.getComponent(), 3);

		//
		tMarksLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(tMarksLabel, 2);
		row1.appendCellChild(tMarksField.getComponent(), 3);

		oMarksLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(oMarksLabel, 2);
		row1.appendCellChild(oMarksField.getComponent(), 3);

		resultLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(resultLabel, 2);
		resultField.setRows(1);
		resultField.setMold("select");
		recruitmentFieldKeyNamePair = getresult();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			resultField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(resultField, 3);
		resultField.addActionListener(this);
		resultField.setStyle("width: 100%");
		
		//			
		Div rightAlignDiv = new Div();
		rightAlignDiv.setStyle("display: flex; justify-content: flex-end; width: 100%;");
		rightAlignDiv.appendChild(addBtn);
		row1.appendCellChild(rightAlignDiv, 5);		
		addBtn.setStyle("color: green; font-weight: bold; ");
		addBtn.addActionListener(this);
 		//

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private KeyNamePair[] getDurationType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Reference ref  "
				+ "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ref.name = 'DurationType' and ls.isactive ='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getresult() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Reference ref  "
				+ "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ref.name = 'ResultOptions' and ls.isactive ='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getInterviewMode() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Reference ref  "
				+ "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ref.name = 'InterviewMode' and ls.isactive ='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getRecruitmentStageType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name " + " from AD_Reference ref  "
				+ "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ref.name = 'StageType' and ls.isactive ='Y' ";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getrecruitmentStage() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select thr.T_RecruitmentStage_ID, thr.name " + " from T_RecruitmentStage thr "
				+ " where thr.ad_client_id=" + AD_Client_ID + " and thr.isactive ='Y'" + " ";

		return DB.getKeyNamePairs(sql, true);

	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();
		this.appendChild(grpSelectionPanel);

		Caption c1 = new Caption("Invoice");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA;height:25%; width:100%;top:0%");

		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle(
				"top:25%;height:50%; width:100%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:99%;top:75%;left:0%;");
		this.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:86%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addOrderLine() {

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
		invList.clear();
		invIDList.clear();

		saveList.clear();

		Caption title2 = new Caption("Stage");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);

		t = new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Stage");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Stage Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Interview Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Duration");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Marks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Obtained Marks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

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

		t = new Label("Total");
		t.setStyle("font-weight: bold");
		TotalRow.appendCellChild(t.rightAlign(), 9);

		TotalRow.appendCellChild(totalAmtl.rightAlign(), 2);
		TotalRow.appendCellChild(totaloAmtl.rightAlign(), 2);
	}

	private void addOrderLineDetail(int sl, int rec_ID) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);

		X_T_CandidateStage cs = new X_T_CandidateStage(Env.getCtx(), rec_ID, null);

		String aa = "";

		X_T_RecruitmentStage rs = new X_T_RecruitmentStage(Env.getCtx(), cs.getT_RecruitmentStage_ID(), get_TrxName());

		aa = "" + sl;
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 1);

		aa = "" + rs.getName();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = cs.getStageType();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = "" + cs.getDateTrx();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		String sql = " Select ls.name   from AD_Reference ref  "
				+ "join AD_Ref_List ls on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+ "  where  ref.name = 'DurationType' and ls.isactive ='Y' " + " and ls.value ='" + cs.getDurationType()
				+ "' ";
		String DurationType = DB.getSQLValueString(get_TrxName(), sql, new Object[] {});

		aa = cs.getTimeOutInSeconds() + " " + DurationType;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		WNumberEditor pmarkField = new WNumberEditor("pmarkField", false, false, true, DisplayType.Amount, "");
		pmarkField.setValue(cs.getPlannedAmt());
		productColRow.appendCellChild(pmarkField.getComponent(), 2);
		pmarkField.addValueChangeListener(this);
		pmarkField.setReadWrite(false);
		ZKUpdateUtil.setWidth(pmarkField.getComponent(), "100%");

		WNumberEditor omarkField = new WNumberEditor("omarkField", false, false, true, DisplayType.Amount, "");
		omarkField.setValue(cs.getAmount());
		productColRow.appendCellChild(omarkField.getComponent(), 2);
		omarkField.addValueChangeListener(this);
		omarkField.setReadWrite(false);
		ZKUpdateUtil.setWidth(omarkField.getComponent(), "100%");

		totalAmt = totalAmt.add(cs.getPlannedAmt());
		totaloAmt = totaloAmt.add(cs.getAmount());

		totCnt = totCnt.add(Env.ONE);

		Vector ln = new Vector();
		ln.add(rec_ID);
		ln.add(pmarkField);
		ln.add(omarkField);
		saveList.add(ln);

	} // addDisplay

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == addBtn) { //if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		} else if (source == RecruitmentStageField) {
			T_HR_RecruitmentStage_ID = 0;
			ListItem listItembankAcc = RecruitmentStageField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_RecruitmentStage_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_RecruitmentStage_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == RecruitmentStageTypeField) {
			T_HR_RecruitmentStageType_ID = 0;
			ListItem listItembankAcc = RecruitmentStageTypeField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_RecruitmentStageType_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_RecruitmentStageType_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == InterviewModeField) {
			T_HR_InterviewMode_ID = 0;
			ListItem listItembankAcc = InterviewModeField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_InterviewMode_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_InterviewMode_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == DurationTypeField) {
			T_HR_DurationType_ID = 0;
			ListItem listItembankAcc = DurationTypeField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_DurationType_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_DurationType_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		} else if (source == resultField) {
			T_HR_result_ID = 0;
			ListItem listItembankAcc = resultField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_HR_result_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				T_HR_result_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		}

	}

	String stageType = "";
	String Mode = "";
	String ResultOptions = "";
	String DurationType = "";
	BigDecimal duration = Env.ZERO;
	BigDecimal tmarks = Env.ZERO;
	BigDecimal omarks = Env.ZERO;
	BigDecimal amarks = Env.ZERO;

	private void isCheck() {
		try {

			if (T_HR_RecruitmentStage_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Stage.");
				return;
			}

			if (T_HR_RecruitmentStageType_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Stage Type.");
				return;
			}
			MRefList refl = new MRefList(Env.getCtx(), T_HR_RecruitmentStageType_ID, null);
			stageType = refl.getValue();

			if (T_HR_InterviewMode_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Mode.");
				return;
			}
			refl = new MRefList(Env.getCtx(), T_HR_InterviewMode_ID, null);
			Mode = refl.getValue();
			//
			if (T_HR_result_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Result.");
				return;
			}
			refl = new MRefList(Env.getCtx(), T_HR_result_ID, null);
			ResultOptions = refl.getValue();
			//
			if (T_HR_DurationType_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Select Duration Type.");
				return;
			}
			refl = new MRefList(Env.getCtx(), T_HR_DurationType_ID, null);
			DurationType = refl.getValue();
			//
			if (durationField.getValue() != null) {
				duration = (BigDecimal) durationField.getValue();
			}
			//
			if (tMarksField.getValue() != null) {
				tmarks = (BigDecimal) tMarksField.getValue();
			}
			//
			if (oMarksField.getValue() != null) {
				omarks = (BigDecimal) oMarksField.getValue();
			}

			if (omarks != null && omarks.compareTo(tmarks) == 1) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "	Obtained Marks can;t be greater than actual marks");
				return;
			}

			try {
				FDialog.ask(m_WindowNo, this, "Save Confirmation", "Do you want to Save ?", new Callback<Boolean>() {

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
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	private boolean updateData(String trxName) {
		boolean isCommit = true;

		try {
			for (int i = 0; i < saveList.size(); i++) {
				Vector ln = (Vector) saveList.get(i);

				int rec_ID = (Integer) ln.get(0);
				X_T_CandidateStage cs = new X_T_CandidateStage(Env.getCtx(), rec_ID, get_TrxName());
				WNumberEditor pmarkField = (WNumberEditor) ln.get(1);
				WNumberEditor omarkField = (WNumberEditor) ln.get(2);

				BigDecimal pmarks = Env.ZERO;
				BigDecimal omarks = Env.ZERO;
				if (pmarkField.getValue() != null) {
					pmarks = (BigDecimal) pmarkField.getValue();
				}
				if (omarkField.getValue() != null) {
					omarks = (BigDecimal) omarkField.getValue();
				}

				cs.setPlannedAmt(pmarks);
				cs.setAmount(omarks);
				//
				if (!cs.save()) {
					isCommit = false;
					info = info + "Error. Candidate stage Rolled Back ";
				} else {
					String sql = "select sum(Amount) from T_CandidateStage where T_RecruitmentCandidate_ID = "
							+ m_rec_ID + " and isactive ='Y' ";
					amarks = DB.getSQLValueBD(get_TrxName(), sql, new Object[] {});
					if (amarks == null)
						amarks = Env.ZERO;

					X_T_RecruitmentCandidate reccand = new X_T_RecruitmentCandidate(Env.getCtx(), m_rec_ID,
							get_TrxName());
					reccand.setCostAverage(amarks);
					if (!reccand.save()) {
						isCommit = false;
						info = info + "Error. Update avg score for Candidate stage Rolled Back ";
					} else {
						info = "Updated.";
					}
				}
			}
		} catch (Exception e) {
			isCommit = false;
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
		} finally {
		}

		return isCommit;
	}

	Trx trx = null;
	private String info = "";

	private void payment_Save() {
		boolean isCommit = true;
		Timestamp DateAcct = (Timestamp) trxDateField.getValue();

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflow"), true);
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
				FDialog.info(m_WindowNo, this, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//
				X_T_CandidateStage cs = new X_T_CandidateStage(Env.getCtx(), 0, get_TrxName());
				cs.setT_RecruitmentCandidate_ID(m_rec_ID);
				cs.setT_RecruitmentStage_ID(T_HR_RecruitmentStage_ID);
				cs.setStageType(stageType);
				cs.setInterviewMode(Mode);
				cs.setDateTrx(DateAcct);
				cs.setResultOptions(ResultOptions);
				cs.setDurationType(DurationType);
				cs.setTimeOutInSeconds(duration);
				cs.setPlannedAmt(tmarks);
				cs.setAmount(omarks);
				//
				if (!cs.save()) {
					isCommit = false;
					info = info + "Error. Candidate stage Rolled Back ";
				} else {
					String sql = "select sum(Amount) from T_CandidateStage where T_RecruitmentCandidate_ID = "
							+ m_rec_ID + " and isactive ='Y' ";
					amarks = DB.getSQLValueBD(get_TrxName(), sql, new Object[] {});
					if (amarks == null)
						amarks = Env.ZERO;

					X_T_RecruitmentCandidate reccand = new X_T_RecruitmentCandidate(Env.getCtx(), m_rec_ID,
							get_TrxName());
					reccand.setCostAverage(amarks);
					if (!reccand.save()) {
						isCommit = false;
						info = info + "Error. Update avg score for Candidate stage Rolled Back ";
					} else {
						info = "Candidate record saved successfully";
					}
				}

				//
				if (isValuechange) {
					updateData(get_TrxName());
				}

				//
				if (isCommit == true) {

					trx.commit();
					clearAll();

				} else {
					isCommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, this, "info", info + e1.getMessage());
					}
				}

			} else { // Transaction is not active

				// =========For Log
				isCommit = false;
				info = info + "Error. Rolled Back ";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isCommit = false;
			info = info + "Error. Rolled Back ";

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
				FDialog.info(m_WindowNo, this, "info", info);
			} else {
				FDialog.error(m_WindowNo, this, "Error", info);
			}
		}
	}

	private void clearAll() {
		RecruitmentStageField.setValue(null);
		T_HR_RecruitmentStage_ID = 0;

		RecruitmentStageTypeField.setValue(null);
		T_HR_RecruitmentStageType_ID = 0;

		InterviewModeField.setValue(null);
		T_HR_InterviewMode_ID = 0;

		// trxDateField.setValue(null);

		resultField.setValue(null);
		T_HR_result_ID = 0;

		DurationTypeField.setValue(null);
		T_HR_DurationType_ID = 0;

		durationField.setValue(null);
		tMarksField.setValue(null);
		oMarksField.setValue(null);

		viewData();
	}

	boolean isValuechange = false;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object source = e.getSource();

		isValuechange = true;
		totalAmt = Env.ZERO;
		totaloAmt = Env.ZERO;

		for (int i = 0; i < saveList.size(); i++) {
			Vector ln = (Vector) saveList.get(i);

			WNumberEditor pmarkField = (WNumberEditor) ln.get(1);
			WNumberEditor omarkField = (WNumberEditor) ln.get(2);

			BigDecimal pmarks = Env.ZERO;
			BigDecimal omarks = Env.ZERO;
			if (pmarkField.getValue() != null) {
				pmarks = (BigDecimal) pmarkField.getValue();
			}
			if (omarkField.getValue() != null) {
				omarks = (BigDecimal) omarkField.getValue();
			}

			totalAmt = totalAmt.add(pmarks);
			totaloAmt = totaloAmt.add(omarks);

		}

		updateTotal();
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

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

}