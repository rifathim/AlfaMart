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

/************************************************************************
 * 																		*
 * @work- This form is for KRA/KPI Goal Sheet Entry                     *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-12-2015								        *
 ***********************************************************************/

package org.sysnova.hr.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Properties;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MUser;
import org.sysnova.hr.model.X_T_KPIEmployee;
import org.sysnova.hr.model.X_T_KPIGoalAssessment;
import org.sysnova.hr.model.X_T_KPIKeyArea;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_T_KPIBehaviour;
import org.eevolution.model.X_HR_Department;
import org.eevolution.model.X_HR_Job;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.util.Callback;

public class WKRAKPI extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WKRAKPI.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[] BPList;
	Row LeaveColRow = null;
	Row LeaveColRow1 = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	Panel KraPanel = new Panel();
	Panel kpiPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Grid kraLayout = new Grid();
	Rows kraRows = kraLayout.newRows();
	Row kraRow = null;
	Row kraRow1 = null;
	Grid kraLayout1 = new Grid();
	Rows kraRows1 = kraLayout1.newRows();

	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();
	Panel KraPanel1 = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	// Rows assignedEmpRows1 = kraLayout1.newRows();

	Row assignedEmpRow = null;
	Row assignedEmpRow1 = null;

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	private ArrayList m_assignedDeleteList = new ArrayList();
	private ArrayList assignedTOList = new ArrayList();
	ArrayList addKPIHearderList = new ArrayList();
	ArrayList saveList = new ArrayList();

	boolean isEntered = false;
	private String info = "";

	Trx trx = null;

	Label empLabel = new Label("Employee");
	private WSearchEditor empField = null;

	Label empIDLabel = new Label(" Emp ID");
	private Label empIDField = new Label();

	Label desigLabel = new Label("Designation");
	private Label desigField = new Label();

	Label deptLabel = new Label("Dept");
	private Label deptField = new Label();

	Label joinDateLabel = new Label("Joining Date");
	private Label joinDateField = new Label();

	Label appraiserLabel = new Label("Appraiser");
	private Label appraiserField = new Label();

	Label isAgreeLabel = new Label("IsAgree");
	private Listbox isAgreeField = new Listbox();

	private Label dateFromLabel = new Label("Date From");
	private WDateEditor dateFromField = new WDateEditor();

	private Label dateToLabel = new Label("Date To");
	private WDateEditor dateToField = new WDateEditor();

	Label IncrementLabel = new Label("Increment Amount");
	private WNumberEditor IncrementField = new WNumberEditor();

	Label pdesigLabel = new Label("Proposed Designation");
	private Listbox pdesigField = new Listbox();

	Label reviewerLabel = new Label("Reviewer");
	private Label reviewerField = new Label();

	Label totalWtLabel = new Label("Total Weight");
	private Label totalWtField = new Label();

	Label orgLabel = new Label("Org ");
	private Label orgField = new Label();

	Button addBtn = null;
	private Groupbox BtnGroupbox = new Groupbox();

	int m_C_BPartner_ID = 0;
	int hr_employee_id = 0;
	int hr_job_id = 0;
	int hr_department_id = 0;
	int appraiser_id = 0;
	int reviewer_id = 0;

	ArrayList empKpi_List = new ArrayList();
	int kpiEmp_ID = 0;

	// ===========by ayesha@26april2023
	private Button closePreviousRecbtn = new Button("Close Previous Record");
	private Button uploadGoalSheetbtn = new Button("Upload Goal Sheet");
	// end

	/*
	 * by ayesha@04May2024@
	 */
	Button copyfromBtn = new Button("Copy From");
	boolean isProbation = false;
	Timestamp check_probationDate = null;
	private Timestamp joiningDate = null;
	// end
	//
	private Button addKPIbtn = new Button("ADD KPI Line");
	int kpiSlNo = 0;
	int heightOfLeftBox = 0;
	int FixedheightOfLeftBox = 27;

	Panel HeaderPanel = new Panel();
	Grid HeaderPanelLayout = new Grid();
	Rows HeaderPanelRows = HeaderPanelLayout.newRows();
	Row HeaderPanelRow = null;

	Panel HeaderPanel1 = new Panel();
	Grid HeaderPanelLayout1 = new Grid();
	Rows HeaderPanelRows1 = HeaderPanelLayout1.newRows();
	Row HeaderPanelRow1 = null;

	// Mid Term Review
	//private Textbox midTermReviewBox = new Textbox();
	// end

	public WKRAKPI() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();

			Caption caption = new Caption("Employee Info");
			grpSelectionPanel.appendChild(caption);
			grpSelectionPanel.setVisible(true);
			form.appendChild(grpSelectionPanel);
			grpSelectionPanel.setStyle("height:24%;position:absolute;width:100%;overflow:auto;top:0%;");

			Caption caption2 = new Caption("KRA/KPI Info");
			grpSelectProd.appendChild(caption2);
			grpSelectProd.setVisible(false);
			grpSelectProd.setStyle("height:30%;position:absolute;width:100%;overflow:auto;top:24%;");
			form.appendChild(grpSelectProd);

			BtnGroupbox
					.setStyle("height:5%;width:200px;position:absolute; left:80%; top:54%; overflow:auto;border: none");
			form.appendChild(BtnGroupbox);
			BtnGroupbox.setVisible(false);

			addBtn = new Button("Add");
			addBtn.setTooltiptext("Press for adding the KRA.");
			addBtn.addEventListener(Events.ON_CLICK, this);
			addBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:#380000");
			BtnGroupbox.appendChild(addBtn);

			Caption caption1 = new Caption("Added KRA/KPI");
			grpSelectProd1.setStyle("height:36%;width:100%;top:59%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(false);

			confirmPanel.setStyle("height:5%;width:90%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");

			addKPISelection();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		empField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		empField.addValueChangeListener(this);

		dateFromField = new WDateEditor("dateFrom", true, false, true, null);
		dateToField = new WDateEditor("dateTo", true, false, true, null);

		Timestamp currentDate = Env.getContextAsDate(Env.getCtx(), "#Date");
		int currYear = currentDate.getYear();
		int nextYear = currYear + 1;

		// ================Added by Shusmita on 02-01-2016
		int currMonth = currentDate.getMonth();
		int prevYear = currYear - 1;

		Timestamp startDate = null;
		Timestamp toDate = null;

		if (currMonth < 6) {
			startDate = new Timestamp(prevYear, 6, 1, 0, 0, 0, 0);
			toDate = new Timestamp(currYear, 5, 30, 0, 0, 0, 0);
		} else {
			startDate = new Timestamp(currYear, 6, 1, 0, 0, 0, 0);
			toDate = new Timestamp(nextYear, 5, 30, 0, 0, 0, 0);
		}

		dateFromField.setValue(startDate);
		dateToField.setValue(toDate);

		// dateFromField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// dateToField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}

	private void createSelectionPanel() {
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		empLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empLabel.rightAlign(), 2);
		row1.appendCellChild(empField.getComponent(), 3);

		empIDLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empIDLabel.rightAlign(), 2);
		row1.appendCellChild(empIDField, 3);

		deptLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(deptLabel.rightAlign(), 2);
		row1.appendCellChild(deptField, 3);

		desigLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(desigLabel.rightAlign(), 2);
		row1.appendCellChild(desigField, 3);
//		
 		joinDateLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(joinDateLabel.rightAlign(), 2);
		row1.appendCellChild(joinDateField, 3);

		row1 = rows.newRow();

		orgLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(orgLabel.rightAlign(), 2);
		row1.appendCellChild(orgField, 3);

		dateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateFromLabel.rightAlign(), 2);
		row1.appendCellChild(dateFromField.getComponent(), 3);
		dateFromField.addValueChangeListener(this);

		dateToLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateToLabel.rightAlign(), 2);
		row1.appendCellChild(dateToField.getComponent(), 3);
		dateToField.addValueChangeListener(this);

		appraiserLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(appraiserLabel.rightAlign(), 2);
		row1.appendCellChild(appraiserField, 5);

		reviewerLabel.setStyle("font-weight: bold;color:#666699");

		totalWtLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(totalWtLabel.rightAlign(), 2);
		row1.appendCellChild(totalWtField, 2);
		totalWtField.setStyle("font-weight: bold;color:#0000FF;font-size : 16px;");

		// ===========by ayesha
		row1 = rows.newRow();

		Label t = new Label("Mid Term Review");
		t.setStyle("font-weight: bold;color:#666699");
		//row1.appendCellChild(t.rightAlign(), 2);
		//row1.appendCellChild(midTermReviewBox, 10);
		//midTermReviewBox.setMultiline(true);
		//ZKUpdateUtil.setWidth(midTermReviewBox, "100%");
		row1.appendCellChild(new Label(), 12);

		row1.appendCellChild(closePreviousRecbtn, 3);
		closePreviousRecbtn.addActionListener(this);
		closePreviousRecbtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
		ZKUpdateUtil.setWidth(closePreviousRecbtn, "100%");

		row1.appendCellChild(copyfromBtn, 2);
		copyfromBtn.addActionListener(this);
		copyfromBtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
		ZKUpdateUtil.setWidth(copyfromBtn, "100%");

		row1.appendCellChild(uploadGoalSheetbtn, 3);
		uploadGoalSheetbtn.addActionListener(this);
		uploadGoalSheetbtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
		ZKUpdateUtil.setWidth(uploadGoalSheetbtn, "100%");

		// end

		Div rightAlignDiv = new Div();
		rightAlignDiv.setStyle("display: flex; justify-content: flex-end; width: 100%;");
		rightAlignDiv.appendChild(addKPIbtn);
		row1.appendCellChild(rightAlignDiv, 3);
		addKPIbtn.setStyle("color: green ; font-weight: bold; ");
		addKPIbtn.addActionListener(this);

		// grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}

	private KeyNamePair[] getDesignation() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "Select Distinct job.hr_job_id,job.name as name from " + " hr_job as job "
				+ " where job.isActive='Y' " + " and job.ad_client_id = " + AD_Client_ID + " order by name";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);

	}

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		Object value2 = empField.getValue();
		if (name.equals("C_BPartner_ID")) {
			hr_employee_id = 0;

			int appraiserBP = 0;
			int reviewerBP = 0;
			appraiserField.setValue("");
			reviewerField.setValue("");

			if (value != null) {
				empField.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();
				getEmpInfo(m_C_BPartner_ID);
				grpSelectProd.setVisible(true);
				BtnGroupbox.setVisible(true);
				grpSelectProd1.setVisible(true);

				if ((Timestamp) dateFromField.getValue() != null && (Timestamp) dateToField.getValue() != null) {
					kpiEmp_ID = 0;
					saveList.clear();
					countData = 0;
					empKpi_List = getkraKpi_List(hr_employee_id, (Timestamp) dateFromField.getValue(),
							(Timestamp) dateToField.getValue());

					// =============by ayesha @DummyData@ only T_KPIEmployee
					if (kpiEmp_ID <= 0) {
						getkraKpi_ID(hr_employee_id, (Timestamp) dateFromField.getValue(),
								(Timestamp) dateToField.getValue());
					}
					// end

					if (kpiEmp_ID > 0) {
						X_T_KPIEmployee emp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);

						X_HR_Department dept = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(), emp.getproposedDesig_ID(), null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());

						if (emp.getHR_EmployeeApraiser_ID() > 0) {
							MHREmployee appr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeApraiser_ID(), null);
							appraiserBP = appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), appraiserBP, null);
							appraiserField.setValue(appb.getName());
						}

						if (emp.getHR_EmployeeReviewer_ID() > 0) {
							MHREmployee rvr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeReviewer_ID(), null);
							reviewerBP = rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), reviewerBP, null);
							reviewerField.setValue(appb.getName());
						}

					} else {
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");

						saveList.clear();
						countData = 0;
					}
					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();
				}
			} else {
				empField.setValue(value2);
			}
		}
		if (name.equals("dateFrom")) {
			if (value != null) {
				if (hr_employee_id > 0 && (Timestamp) dateToField.getValue() != null) {
					kpiEmp_ID = 0;
					saveList.clear();
					countData = 0;

					int appraiserBP = 0;
					int reviewerBP = 0;
					appraiserField.setValue("");
					reviewerField.setValue("");

					empKpi_List = getkraKpi_List(hr_employee_id, (Timestamp) dateFromField.getValue(),
							(Timestamp) dateToField.getValue());

					if (kpiEmp_ID > 0) {
						X_T_KPIEmployee emp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);

						X_HR_Department dept = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(), emp.getproposedDesig_ID(), null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());

						if (emp.getHR_EmployeeApraiser_ID() > 0) {
							MHREmployee appr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeApraiser_ID(), null);
							appraiserBP = appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), appraiserBP, null);
							appraiserField.setValue(appb.getName());
						}

						if (emp.getHR_EmployeeReviewer_ID() > 0) {
							MHREmployee rvr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeReviewer_ID(), null);
							reviewerBP = rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), reviewerBP, null);
							reviewerField.setValue(appb.getName());
						}

					} else {
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");

						/*
						 * for(int i=0;i<saveList.size();i++) { Vector line=(Vector)saveList.get(i);
						 * String del = (String)line.get(9); //if(del.equals("E"))
						 * 
						 * }
						 */
						saveList.clear();
						countData = 0;

					}

					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();

				}
			}
		}
		if (name.equals("dateTo")) {
			if (value != null) {
				if (hr_employee_id > 0 && (Timestamp) dateFromField.getValue() != null) {
					kpiEmp_ID = 0;
					saveList.clear();
					countData = 0;

					int appraiserBP = 0;
					int reviewerBP = 0;
					appraiserField.setValue("");
					reviewerField.setValue("");

					empKpi_List = getkraKpi_List(hr_employee_id, (Timestamp) dateFromField.getValue(),
							(Timestamp) dateToField.getValue());

					if (kpiEmp_ID > 0) {
						X_T_KPIEmployee emp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);

						X_HR_Department dept = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(), emp.getproposedDesig_ID(), null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());

						if (emp.getHR_EmployeeApraiser_ID() > 0) {
							MHREmployee appr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeApraiser_ID(), null);
							appraiserBP = appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), appraiserBP, null);
							appraiserField.setValue(appb.getName());
						}

						if (emp.getHR_EmployeeReviewer_ID() > 0) {
							MHREmployee rvr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeReviewer_ID(), null);
							reviewerBP = rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(), reviewerBP, null);
							reviewerField.setValue(appb.getName());
						}

					} else {
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");

						/*
						 * for(int i=0;i<saveList.size();i++) { Vector line=(Vector)saveList.get(i);
						 * String del = (String)line.get(9); //if(del.equals("E"))
						 * 
						 * }
						 */
						saveList.clear();
						countData = 0;

					}

					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();

				}
			}
		}
		if (name.equals("weightage")) {
			// if(value != null)
			// {
			calculateTotalWeight();
			// }
		}
	}

	public void reloadForm() {

		if (hr_employee_id > 0 && (Timestamp) dateFromField.getValue() != null
				&& (Timestamp) dateToField.getValue() != null) {
			kpiEmp_ID = 0;
			saveList.clear();
			countData = 0;
			int appraiserBP = 0;
			int reviewerBP = 0;
			appraiserField.setValue("");
			reviewerField.setValue("");

			empKpi_List = getkraKpi_List(hr_employee_id, (Timestamp) dateFromField.getValue(),
					(Timestamp) dateToField.getValue());

			if (kpiEmp_ID > 0) {
				X_T_KPIEmployee emp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);

				X_HR_Department dept = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), null);
				X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), null);
				X_HR_Job pjob = new X_HR_Job(Env.getCtx(), emp.getproposedDesig_ID(), null);

				desigField.setValue(job.getName());
				deptField.setValue(dept.getName());
				pdesigField.setValue(pjob.getName());
				IncrementField.setValue(emp.getIncrementAmount());

				if (emp.getHR_EmployeeApraiser_ID() > 0) {
					MHREmployee appr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeApraiser_ID(), null);
					appraiserBP = appr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(), appraiserBP, null);
					appraiserField.setValue(appb.getName());
				}

				if (emp.getHR_EmployeeReviewer_ID() > 0) {
					MHREmployee rvr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeReviewer_ID(), null);
					reviewerBP = rvr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(), reviewerBP, null);
					reviewerField.setValue(appb.getName());
				}

			} else {
				getEmpInfo(m_C_BPartner_ID);
				pdesigField.setValue("");
				IncrementField.setValue(Env.ZERO);
				totalWtField.setValue("");

				saveList.clear();
				countData = 0;

			}

			addAlreadyAssignedBPList();
			empKpi_List.clear();
			calculateTotalWeight();

		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == addBtn) {
			if (addKPIHearderList != null && addKPIHearderList.size() > 0) {
				addAlreadyAssignedBPList();
				calculateTotalWeight();
			} else {

			}

			// clear
			addKPIHearderList.clear();
			clearKPISelectionDisplay();
			kpiSlNo = 0;
			addKPISelectionDisplay(kpiSlNo);
			//
		} else if (source == addKPIbtn) {
			kpiSlNo++;
			addKPISelectionDisplay(kpiSlNo);
		}

		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

		// ============by ayesha
		else if (source == closePreviousRecbtn) {

			Timestamp date1 = (Timestamp) dateFromField.getValue();
			Timestamp date2 = (Timestamp) dateToField.getValue();

			WClosePreviousKRAKPIData vad = new WClosePreviousKRAKPIData(m_WindowNo, date1, date2);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {

				}
			});
		}

		// ============by ayesha
		else if (source == uploadGoalSheetbtn) {

			Timestamp date1 = (Timestamp) dateFromField.getValue();
			Timestamp date2 = (Timestamp) dateToField.getValue();

			WUploadKraKpi vad = new WUploadKraKpi(m_WindowNo, date1, date2);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {

				}
			});
		}

		/*
		 * by ayesha@07May2024@
		 */
		else if (source == copyfromBtn) {

			if (hr_employee_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Employee Not found.");
				return;
			}

			if (dateFromField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Date From Not found.");
				return;
			}

			if (dateToField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "Error", "Date To Not found.");
				return;
			}

			Timestamp date1 = (Timestamp) dateFromField.getValue();
			Timestamp date2 = (Timestamp) dateToField.getValue();

			WCopyPreviousKRAKPI vad = new WCopyPreviousKRAKPI(m_WindowNo, date1, date2, hr_employee_id);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					refreshData();
				}
			});
		}
		// end
	}

	private void getEmpInfo(int bpartner_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+ "Select 	Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept"
				+ ",emp.startDate as doj,appr.name as appraisal,su.ad_user_id "
				+ " ,case when reviewer.name is null then rsu.name else reviewer.name end as reviewer,rsu.ad_user_id as reviewerID "
				+ " , (Select name from ad_org where ad_org_id=emp.ad_org_id) org "
				+ " ,(date_trunc('day',cast((cast(emp.startDate as date) + '6 month'::interval)as date))-1) as check_probationDate"
				+ " , (select  (select he.hr_employee_ID from hr_employee he where he.c_bpartner_id = thl.c_bpartnersr_id and he.isactive ='Y' fetch first row only)  "
					+ " from T_HR_LeaveSupervisor thl where thl.c_bpartner_id = " + bpartner_id
					+ " and thl.isactive ='Y'  " + " order by datestart desc fetch first row only ) leaveSupID " //15
				+ " from 	hr_employee emp  " + " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+ " join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
				+ " left join AD_User as usr on (usr.C_BPartner_ID =emp.C_BPartner_ID) "
				+ " left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
				+ " left join C_BPartner as appr on (appr.C_BPartner_ID =su.C_BPartner_ID)"
				+ " left join AD_User as rsu on (su.Supervisor_ID =rsu.AD_User_ID)"
				+ " left join C_BPartner as reviewer on (rsu.C_BPartner_ID =reviewer.C_BPartner_ID)"
				+ " where emp.ad_client_id = " + AD_Client_ID + " and emp.C_BPartner_ID=" + bpartner_id;
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				empIDField.setValue(rs.getString(2));
				desigField.setValue(rs.getString(5));
				deptField.setValue(rs.getString(7));
				joinDateField.setValue(rs.getString(8));
				// appraiserField.setValue(rs.getString(9));
				// reviewerField.setValue(rs.getString(11));
				orgField.setValue(rs.getString(13));

				hr_employee_id = rs.getInt(1);
				hr_job_id = rs.getInt(4);
				hr_department_id = rs.getInt(6);
				appraiser_id = rs.getInt(15);
				reviewer_id = rs.getInt(12);

				joiningDate = rs.getTimestamp(8);
				check_probationDate = rs.getTimestamp(14);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		MHREmployee emp = new MHREmployee(Env.getCtx(), hr_employee_id, null);
		if (emp.getStatus().equals("IP")) {
			isProbation = true;
			dateFromField.setValue(joiningDate);
			dateToField.setValue(check_probationDate);
		}
	}

	private ArrayList getkraKpi_List(int bpID, Timestamp date1, Timestamp date2) {

		ArrayList kraKpi_List = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "
				+ " from 	T_KPIEmployee emp "
				+ " join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "
				+ " left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) " + // ayesha from
																										// join to left
																										// join
				" where HR_Employee_ID = " + bpID + " and trunc(dateFrom) = '" + date1 + "' and trunc(dateto)='" + date2
				+ "'" + " order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID ";

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				kpiEmp_ID = rs.getInt(1);
				line.add(kpiEmp_ID);
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				kraKpi_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return kraKpi_List;
	}

	public void addKPISelection() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}
		if (m_deleteList.size() != 0) {
			m_deleteList.clear();
		}
		if (addKPIHearderList.size() != 0) {
			addKPIHearderList.clear();
		}
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (kraRows != null) {
			kraRows.getChildren().clear();
		}
		if (KraPanel != null) {
			KraPanel.getChildren().clear();
		}
		//
		if (HeaderPanelRows != null) {
			HeaderPanelRows.getChildren().clear();
		}
		if (HeaderPanelRow != null) {
			HeaderPanelRow.getChildren().clear();
		}
		if (HeaderPanelRows1 != null) {
			HeaderPanelRows1.getChildren().clear();
		}
		if (HeaderPanelRow1 != null) {
			HeaderPanelRow1.getChildren().clear();
		}
		//

		HeaderPanelRow = HeaderPanelRows.newRow();
		HeaderPanelRow1 = HeaderPanelRows1.newRow();

		HeaderPanelRow.setStyle("height:18px");
		HeaderPanelRow1.setStyle("height:18px");

		HeaderPanelRow.setStyle(
				"background-color: #D0FAE5; border-top: 1px solid #A9A9A9; border-bottom: 1px solid #A9A9A9;");
		HeaderPanelRow1.setStyle(
				"background-color: #D0FAE5; border-top: 1px solid #A9A9A9; border-bottom: 1px solid #A9A9A9;");

		Label t = new Label("Objective");
		t.setStyle("font-weight:bold");
		HeaderPanelRow.appendCellChild(t, 1);

		t = new Label("KPI");
		t.setStyle("font-weight:bold");
		HeaderPanelRow1.appendCellChild(t, 3);

		t = new Label("Weightage");
		t.setStyle("font-weight:bold");
		HeaderPanelRow1.appendCellChild(t, 2);

		t = new Label("Target ");
		t.setStyle("font-weight:bold");
		HeaderPanelRow1.appendCellChild(t, 3);

		t = new Label("Duration");
		t.setStyle("font-weight:bold");
		HeaderPanelRow1.appendCellChild(t, 3);

		t = new Label("Delete");
		t.setStyle("font-weight:bold");
		HeaderPanelRow1.appendCellChild(t, 1);

		// grpSelectProd.setVisible(false);
		KraPanel.setStyle("height: 80%; width:20%;position:absolute; left:0%;top:15%; ");
		EmpListPanel.setStyle("height: 80%; width:78%;position:absolute; left :20%;right:0%;top:15%; ");

		EmpListPanel.appendChild(productLayout);
		KraPanel.appendChild(kraLayout);

		//
		HeaderPanel.appendChild(HeaderPanelLayout);
		HeaderPanel.setStyle("left:0%; width:20%;top:0%; position:absolute; height:15%;"); // left:0%;
																							// height:32px;width:20%;

		HeaderPanel1.appendChild(HeaderPanelLayout1);
		HeaderPanel1.setStyle("left :20%;width:78%;top:0%; position:absolute;height:15%;"); // height:32px;width:78%;left
																							// :20%;right:0%;

		grpSelectProd.appendChild(HeaderPanel);
		grpSelectProd.appendChild(HeaderPanel1);
		//
		grpSelectProd.appendChild(KraPanel);
		grpSelectProd.appendChild(EmpListPanel);
		KraPanel.setVisible(true);

		productLayout.setStyle("height: 98%; overflow-y: auto;");
		kraLayout.setStyle("height: 98%; overflow-y: auto;");

		addKPISelectionDisplay(kpiSlNo);

	}

	Textbox kra = null;

	private void addKPISelectionDisplay(int a) {
		productRow = productRows.newRow();

		if (a == 0) {
			kraRow = kraRows.newRow();
			kra = new Textbox();
			kra.setMultiline(true);
			kraRow.appendChild(kra);
			ZKUpdateUtil.setWidth(kra, "100%");
		}
		System.out.println(kra.getId());

		Textbox kpi = new Textbox();
		productRow.appendCellChild(kpi, 3);
		kra.setMultiline(true);
		ZKUpdateUtil.setWidth(kpi, "100%");

		WNumberEditor weightage = new WNumberEditor();
		productRow.appendCellChild(weightage.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightage.getComponent(), "100%");

		WNumberEditor target = new WNumberEditor();
		productRow.appendCellChild(target.getComponent(), 3);
		ZKUpdateUtil.setWidth(target.getComponent(), "100%");

		Textbox measurableCriteria = new Textbox();
		productRow.appendCellChild(measurableCriteria, 3);
		ZKUpdateUtil.setWidth(measurableCriteria, "100%");

		Checkbox delbox = new Checkbox();
		delbox.setStyle("margin-left:40%;");
		delbox.addActionListener(this);
		productRow.appendCellChild(delbox, 1);

		//
		Vector<Object> line = new Vector<Object>();
		line.add(kra); // 0
		line.add(kpi); // 1
		line.add(measurableCriteria); // 2
		line.add(target); // 3
		line.add(weightage); // 4
		line.add(delbox); // 5
		addKPIHearderList.add(line);
		//
		heightOfLeftBox = FixedheightOfLeftBox * (a + 1);
		kra.setHeight("" + heightOfLeftBox + "px");
		//

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	int countData = 0;
	WNumberEditor weightage = null;

	public void addAlreadyAssignedBPList() {
		if (countData >= 10) {
			FDialog.error(m_WindowNo, form, "Error", "You are not allowed to add more than 10 KRA.");
			return;
		}
		if (saveList.size() <= 0) {
			if (m_assignedDeleteList.size() != 0) {
				m_assignedDeleteList.clear();
			}
			if (assignedEmpListPanel != null) {
				assignedEmpListPanel.getChildren().clear();
			}
			if (assignedEmpRow != null) {
				assignedEmpRow.getChildren().clear();
			}
			if (assignedEmpRow1 != null) {
				assignedEmpRow1.getChildren().clear();
			}
			if (assignedEmpRows != null) {
				assignedEmpRows.getChildren().clear();
			}
			if (kraRows1 != null) {
				kraRows1.getChildren().clear();
			}
			if (saveList != null) {
				saveList.clear();
			}
			if (addKPIHearderList.size() > 0) {

				assignedEmpRow = assignedEmpRows.newRow();
				assignedEmpRow1 = kraRows1.newRow();

				assignedEmpRow.setStyle("height:18px");
				assignedEmpRow1.setStyle("height:18px");

				Label t = new Label("Sl");
				t.setStyle("font-weight:bold");
				assignedEmpRow1.appendCellChild(t, 1);

				t = new Label("Objective");
				t.setStyle("font-weight:bold");
				assignedEmpRow1.appendCellChild(t, 5);

				t = new Label("KPI");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t, 4);

				t = new Label("Weightage");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t, 1);

				t = new Label("Target ");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t, 1);

				t = new Label("Duration");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t, 2);

				KraPanel1.setStyle("height:75%; width:20%;position:absolute; left:0%; ");
				assignedEmpListPanel.setStyle("height:75%; width:79.5%;position:absolute; left :20%;right:0%; ");
				KraPanel1.appendChild(kraLayout1);
				grpSelectProd1.appendChild(KraPanel1);
				grpSelectProd1.setVisible(true);
				grpSelectProd1.appendChild(assignedEmpListPanel);
				assignedEmpListPanel.appendChild(assignedEmpLayout);

			}
		}

		//
		int count = 0;
		Textbox krah1 = null;

		boolean isreturn = false;
		for (int i = 0; i < addKPIHearderList.size(); i++) {

			Vector line = (Vector) addKPIHearderList.get(i);

			if (i == 0 && ((Textbox) line.get(0)).getValue() == "") {
				isreturn = true;
				break;
			}

			count = count + 1;
			assignedEmpRow = assignedEmpRows.newRow();
			if (i == 0) {
				kraRow1 = kraRows1.newRow();
				Label sl = new Label("" + (countData + 1));
				kraRow1.appendCellChild(sl, 1);

				krah1 = new Textbox();
				krah1.setMultiline(true);
				krah1.setValue(((Textbox) line.get(0)).getValue());
				kraRow1.appendCellChild(krah1, 5);
				ZKUpdateUtil.setWidth(krah1, "100%");
			}

			Textbox kpi = new Textbox();
			kpi.setValue(((Textbox) line.get(1)).getValue());
			assignedEmpRow.appendCellChild(kpi, 4);
			ZKUpdateUtil.setWidth(kpi, "100%");

			weightage = new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
			weightage.setValue(((WNumberEditor) line.get(4)).getValue());
			assignedEmpRow.appendCellChild(weightage.getComponent(), 1);
			weightage.addValueChangeListener(this);
			ZKUpdateUtil.setWidth(weightage.getComponent(), "100%");

			WNumberEditor target = new WNumberEditor();
			target.setValue(((WNumberEditor) line.get(3)).getValue());
			assignedEmpRow.appendCellChild(target.getComponent(), 1);
			ZKUpdateUtil.setWidth(target.getComponent(), "100%");

			Textbox measurableCriteria = new Textbox();
			measurableCriteria.setValue(((Textbox) line.get(2)).getValue());
			assignedEmpRow.appendCellChild(measurableCriteria, 2);
			ZKUpdateUtil.setWidth(measurableCriteria, "100%");

			//
			Vector saveLine = new Vector();
			saveLine.add(countData + 1); // 0
			saveLine.add(krah1); // 1
			saveLine.add(kpi); // 2
			saveLine.add(measurableCriteria); // 3
			saveLine.add(target); // 4
			saveLine.add(weightage); // 5
			saveLine.add(0); // 6
			saveLine.add(0); // 7
			saveLine.add(kpiEmp_ID); // 8
			saveLine.add("A"); // 9
			saveList.add(saveLine);
			//
			((Textbox) line.get(0)).setValue("");
			((Textbox) line.get(1)).setValue("");
			((Textbox) line.get(2)).setValue("");
			((WNumberEditor) line.get(3)).setValue(null);
			((WNumberEditor) line.get(4)).setValue(null);

			heightOfLeftBox = FixedheightOfLeftBox * (i + 1);
			krah1.setHeight("" + heightOfLeftBox + "px");
		}
		//

		/// =====================need to be Edited===============
		int oldKra = 0;
		int kraCount = 0;
		Textbox kra1 = null;
		int currentkraCount = 0;
		for (int i = 0; i < empKpi_List.size(); i++) {

			Vector line = (Vector) empKpi_List.get(i);
			Vector saveLine = new Vector();

			int kpaEmp_id = (Integer) line.get(0);
			int kra_id = (Integer) line.get(1);
			int kpi_id = (Integer) line.get(2);

			X_T_KPIKeyArea kraObj = new X_T_KPIKeyArea(Env.getCtx(), kra_id, null);
			X_T_KPIGoalAssessment kpiObj = new X_T_KPIGoalAssessment(Env.getCtx(), kpi_id, null);

			count = count + 1;
			if (oldKra != kra_id) {

				currentkraCount = 0;
				saveLine = new Vector();

				kraRow1 = kraRows1.newRow();
				countData = countData + 1;

				Label sl = new Label("" + (countData));
				kraRow1.appendCellChild(sl, 1);

				kra1 = new Textbox();
				kra1.setMultiline(true);
				kra1.setValue(kraObj.getName());
				kraRow1.appendCellChild(kra1, 5);
				ZKUpdateUtil.setWidth(kra1, "100%");

				kraCount = 1;
				oldKra = kra_id;

			} else {
				kraCount = kraCount + 1;
				currentkraCount++;
			}

			assignedEmpRow = assignedEmpRows.newRow();

			Textbox kpi = new Textbox();
			kpi.setValue(kpiObj.getName());
			assignedEmpRow.appendCellChild(kpi, 4);
			ZKUpdateUtil.setWidth(kpi, "100%");

			weightage = new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
			weightage.setValue(kpiObj.getWeight());
			assignedEmpRow.appendCellChild(weightage.getComponent(), 1);
			weightage.addValueChangeListener(this);
			ZKUpdateUtil.setWidth(weightage.getComponent(), "100%");

			WNumberEditor target = new WNumberEditor();
			target.setValue(kpiObj.getScore());
			assignedEmpRow.appendCellChild(target.getComponent(), 1);
			ZKUpdateUtil.setWidth(target.getComponent(), "100%");

			Textbox measurableCriteria = new Textbox();
			measurableCriteria.setValue(kpiObj.getCriteria());
			assignedEmpRow.appendCellChild(measurableCriteria, 2);
			ZKUpdateUtil.setWidth(measurableCriteria, "100%");

			//
			saveLine.add(countData); // 0
			saveLine.add(kra1); // 1
			saveLine.add(kpi); // 2
			saveLine.add(measurableCriteria); // 3
			saveLine.add(target); // 4
			saveLine.add(weightage); // 5
			saveLine.add(kpi_id); // 6
			saveLine.add(kra_id); // 7
			saveLine.add(kpiEmp_ID); // 8
			saveLine.add("E"); // 9

			saveList.add(saveLine);

			//
			heightOfLeftBox = FixedheightOfLeftBox * (currentkraCount + 1);
			kra1.setHeight("" + heightOfLeftBox + "px");
			//

			// readonly

			kra1.setEnabled(false);
			kpi.setEnabled(false);
			target.setReadWrite(false);
			measurableCriteria.setEnabled(false);
		}
		if (empKpi_List.size() <= 0 && !isreturn)
			countData = countData + 1;

	}

	private void calculateTotalWeight() {

		if (saveList != null && saveList.size() > 0) {

			BigDecimal weight = Env.ZERO;

			for (int i = 0; i < saveList.size(); i++) {

				Vector line = (Vector) saveList.get(i);

				BigDecimal weightage = Env.ZERO;
				if (((WNumberEditor) line.get(5)).getValue() != null) {
					weightage = (BigDecimal) ((WNumberEditor) line.get(5)).getValue();
				}
				weight = weight.add(weightage);
			}

			totalWtField.setValue("" + weight);

		}
	}

	private void isCheck() {
		boolean isAtLeastOneSelected = false;

		if (m_C_BPartner_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}

		Timestamp dateFrom = (Timestamp) dateFromField.getValue();
		if (dateFrom == null) {
			FDialog.error(m_WindowNo, form, "Error", "Enter Date From.");
			return;
		}
		Timestamp dateTo = (Timestamp) dateToField.getValue();
		if (dateTo == null) {
			FDialog.error(m_WindowNo, form, "Error", "Enter Date To.");
			return;
		}

		if (saveList != null && saveList.size() > 0) {

			BigDecimal weight = Env.ZERO;
			Boolean isKRAFound = false;

			for (int i = 0; i < saveList.size(); i++) {

				Vector line = (Vector) saveList.get(i);

				int sl = ((Integer) line.get(0));
				String kri = ((Textbox) line.get(1)).getValue();
				String kpi = ((Textbox) line.get(2)).getValue();
				String mcriteria = ((Textbox) line.get(3)).getValue();
				BigDecimal target = (BigDecimal) ((WNumberEditor) line.get(4)).getValue();

				int sameKra = 0;
				if (sameKra != sl) {
				}

				BigDecimal weightage = Env.ZERO;
				if (kri != null && kri != "") {
					isKRAFound = true;

					if (kpi != null && kpi != "") {
						if (mcriteria == null || mcriteria == "") {
							FDialog.error(m_WindowNo, form, "Mandatory Field",
									"Give value for measurable criteria of KPI : " + kpi + " [ KRA : " + kri + " ]");
							return;
						}
						if (target == null || target.compareTo(Env.ZERO) == 0) {
							FDialog.error(m_WindowNo, form, "Mandatory Field",
									"Give value for Target of KPI : " + kpi + " [ KRA : " + kri + " ]");
							return;
						}
						if (((WNumberEditor) line.get(5)).getValue() != null) {
							weightage = (BigDecimal) ((WNumberEditor) line.get(5)).getValue();
						} else {
							FDialog.error(m_WindowNo, form, "Mandatory Field",
									"Give value for Weightage of KPI : " + kpi + " [ KRA : " + kri + " ]");
							return;
						}
						weight = weight.add(weightage);
						sameKra = sl;
					}
				} else {
					if (kpi != null && kpi != "") {
						if (sameKra != sl) {
							FDialog.error(m_WindowNo, form, "Mandatory Field", "Give value for KRA of SL " + sl + " ");
							return;
						}
						sameKra = sl;
					}
				}
			}

			if (isKRAFound == false) {
				FDialog.error(m_WindowNo, form, "Mandatory Field", "No KRA to save. ");
				return;
			}
			if (weight.compareTo(Env.ONEHUNDRED) != 0) {
				FDialog.error(m_WindowNo, form, "Error", "Total weightage must be 100.");
				return;
			}
		} else {
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}

		try {
			FDialog.ask(m_WindowNo, form, "", "Do you want to save ?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
						}
					} else {
						return;
					}
				}
			});
		} catch (Exception e) {

		}
	}

	private void cmd_save() {
		// TODO Auto-generated method stub

		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		String info = "";

		if (m_C_BPartner_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}

		Timestamp dateFrom = (Timestamp) dateFromField.getValue();
		Timestamp dateTo = (Timestamp) dateToField.getValue();

		BigDecimal totalWt = new BigDecimal((String) totalWtField.getValue());

		if (saveList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try {
			trx = Trx.get(Trx.createTrxName("WKraKPI"), true);
			System.out.println("WKraKPI.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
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
 				
				if (saveList != null && saveList.size() > 0 && (IsCommit == true)) {
					BigDecimal weight = Env.ZERO;
					int sameKra = 0;

					X_T_KPIEmployee kpiEmp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, get_TrxName());
					MHREmployee emp = new MHREmployee(Env.getCtx(), hr_employee_id, get_TrxName());

					kpiEmp.setAD_Org_ID(emp.getAD_Org_ID());
					kpiEmp.setHR_Employee_ID(hr_employee_id);
					kpiEmp.setValue(emp.getValue());
					kpiEmp.setHR_Department_ID(hr_department_id);
					kpiEmp.setHR_Job_ID(hr_job_id);
					kpiEmp.setDateFrom(dateFrom);
					kpiEmp.setDateTo(dateTo);
					kpiEmp.setTotalWeight(totalWt);
					kpiEmp.setHR_EmployeeApraiser_ID(appraiser_id);

					//if (midTermReviewBox.getValue() != null) {
					//	kpiEmp.setComments(midTermReviewBox.getValue());
					//}
					//
					boolean isKpiEmpSave = kpiEmp.save();
					if (!isKpiEmpSave) {
						IsCommit = false;
						info = info + " Could not save KPI Employee information.";
					}

					X_T_KPIKeyArea kraObj = null;

					for (int i = 0; i < saveList.size() && (IsCommit == true); i++) {
						Vector line = (Vector) saveList.get(i);
						int kraNo = (Integer) line.get(0);

						String kra = ((Textbox) line.get(1)).getValue();
						String kpi = ((Textbox) line.get(2)).getValue();
						String mcriteria = ((Textbox) line.get(3)).getValue();
 						BigDecimal target = (BigDecimal) ((WNumberEditor) line.get(4)).getValue();
						BigDecimal weightage = Env.ZERO;
						if (((WNumberEditor) line.get(5)).getValue() != null) {
							weightage = (BigDecimal) ((WNumberEditor) line.get(5)).getValue();
						}
						weight = weight.add(weightage);

						int kpi_id = (Integer) line.get(6);
						int kra_id = (Integer) line.get(7);
						int empkp_id = (Integer) line.get(8);

						if (sameKra != kraNo) {
							if (kra != "" && kra != null) {
								kraObj = new X_T_KPIKeyArea(Env.getCtx(), kra_id, get_TrxName() );
								kraObj.setName(kra);
								kraObj.setT_KPIEmployee_ID(kpiEmp.getT_KPIEmployee_ID());
								sameKra = kraNo;
								boolean isKraObjSave = kraObj.save();
								if (!isKraObjSave) {
									IsCommit = false;
									info = info + " Could not save KPI Key Area.";
								}
							}
						}

						if (!kpi.equals("") && kraObj != null && kraObj.getT_KPIKeyArea_ID() > 0) {
							X_T_KPIGoalAssessment kpiGoal = new X_T_KPIGoalAssessment(Env.getCtx(), kpi_id, get_TrxName());

							kpiGoal.setT_KPIKeyArea_ID(kraObj.getT_KPIKeyArea_ID());
							kpiGoal.setName(kpi);
							kpiGoal.setCriteria(mcriteria);
							kpiGoal.setScore(target);
							kpiGoal.setWeight(weightage);

							boolean isKpiGoalSave = kpiGoal.save();

							if (!isKpiGoalSave) {
								IsCommit = false;
								info = info + " Could not save KPI Goal Assessment.";
							}
						}

						if (kpi_id > 0 && kpi.equals("")) {
							X_T_KPIGoalAssessment kpiGoal = new X_T_KPIGoalAssessment(Env.getCtx(), kpi_id, get_TrxName());

							boolean isKpiGoalDelete = kpiGoal.delete(true, get_TrxName());
							if (!isKpiGoalDelete) {
								IsCommit = false;
								info = info + " Could not dalete KPI Goal Assessment.";
							}
						}
					}
					
					//behavioral entry 
					int existKPIBeh_ID = checkExistKPIBehaviour(hr_employee_id, dateFrom, dateTo);
						
					X_T_KPIBehaviour newEmpbeh = new X_T_KPIBehaviour(Env.getCtx(), existKPIBeh_ID, get_TrxName());
					newEmpbeh.setAD_Org_ID(emp.getAD_Org_ID());
					newEmpbeh.setHR_Employee_ID(emp.getHR_Employee_ID());
					newEmpbeh.setValue(emp.getValue());
					newEmpbeh.setHR_Department_ID(emp.getHR_Department_ID());
					newEmpbeh.setHR_Job_ID(emp.getHR_Job_ID());
					newEmpbeh.setStartDate(dateFrom);
					newEmpbeh.setDateFrom(dateFrom);
					newEmpbeh.setDateTo(dateTo);
					newEmpbeh.setHR_EmployeeApraiser_ID(appraiser_id);

					if (!newEmpbeh.save()) {
						IsCommit = false;
						info = info + "T_KPIBehaviour not saved.";
					}
					//
				}
			}

			if (IsCommit == true) {
				trx.commit();
				info = "Save Successfully";
				FDialog.error(m_WindowNo, form, "Message", info);
				// SessionManager.getAppDesktop().closeActiveWindow();
				reloadForm();
			} else {
				System.out.println(":========Transaction rollbacking start=============");
				try {
					trx.rollback();
					info = info + "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message", info);
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private int checkExistKPIBehaviour(int employee_id, Timestamp dateFrom, Timestamp dateTo) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int empID = 0;

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = " Select emp.T_KPIBehaviour_ID from 	T_KPIBehaviour emp " + " where trunc(dateFrom) = '"
				+ dateFrom + "' and trunc(dateto)='" + dateTo + "' and emp.HR_Employee_ID= " + employee_id
				+ " order by T_KPIBehaviour_ID ";
		;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				empID = rs.getInt(1);
			}
			/// rs.close();
			/// pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return empID;
	}
	// ================= End delete sales target entry =============

	private void cmd_selection(Object source) {
		for (int i = 0; i < addKPIHearderList.size(); i++) {
			Vector line = (Vector) addKPIHearderList.get(i);
			Checkbox del = (Checkbox) line.get(5);
			if (source == del) {
				if (isSelectionSelected(source)) {
					int loc = i;
					try {
						FDialog.ask(m_WindowNo, form, "", "Do you want to delete ?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										addKPIHearderList.remove(loc);
										kpiSlNo--;
										viewAfterDeleteKPISelectionDisplay();

									} catch (Exception e) {
										System.out.println("Exception on delete selection" + e);
									}
								} else {
									return;
								}
							}

						});
					} catch (Exception e) {

					}
				}
			}
		}
	}

	//

	private void viewAfterDeleteKPISelectionDisplay() {

		clearKPISelectionDisplay();
		//

		for (int i = 0; i < addKPIHearderList.size(); i++) {

			Vector line = (Vector) addKPIHearderList.get(i);

			productRow = productRows.newRow(); // right side

			if (i == 0) {
				kraRow = kraRows.newRow(); // left side
				kra = (Textbox) line.get(0);
				kra.setMultiline(true);
				kraRow.appendChild(kra);
				ZKUpdateUtil.setWidth(kra, "100%");
			}

			Textbox kpi = (Textbox) line.get(1);
			productRow.appendCellChild(kpi, 3);
			kra.setMultiline(true);
			ZKUpdateUtil.setWidth(kpi, "100%");

			WNumberEditor weightage = (WNumberEditor) line.get(4);
			productRow.appendCellChild(weightage.getComponent(), 2);
			ZKUpdateUtil.setWidth(weightage.getComponent(), "100%");

			WNumberEditor target = (WNumberEditor) line.get(3);
			productRow.appendCellChild(target.getComponent(), 3);
			ZKUpdateUtil.setWidth(target.getComponent(), "100%");

			Textbox measurableCriteria = (Textbox) line.get(2);
			productRow.appendCellChild(measurableCriteria, 3);
			ZKUpdateUtil.setWidth(measurableCriteria, "100%");

			Checkbox delbox = (Checkbox) line.get(5);
			delbox.setStyle("margin-left:40%;");
			delbox.addActionListener(this);
			productRow.appendCellChild(delbox, 1);

			//
			heightOfLeftBox = FixedheightOfLeftBox * (i + 1);
			kra.setHeight("" + heightOfLeftBox + "px");
			//

			confirmPanel.setEnabled("Ok", true);
			confirmPanel.addActionListener(this);
		}
	}

	private void clearKPISelectionDisplay() {

		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (KraPanel != null) {
			KraPanel.getChildren().clear();
		}
		if (kraRows != null) {
			kraRows.getChildren().clear();
		}
		if (kraRow != null) {
			kraRow.getChildren().clear();
		}
		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}
		//
		KraPanel.setStyle("height: 80%; width:20%;position:absolute; left:0%;top:15%; ");
		EmpListPanel.setStyle("height: 80%; width:78%;position:absolute; left :20%;right:0%;top:15%; ");

		EmpListPanel.appendChild(productLayout);
		KraPanel.appendChild(kraLayout);

		grpSelectProd.appendChild(KraPanel);
		grpSelectProd.appendChild(EmpListPanel);
		KraPanel.setVisible(true);

		productLayout.setStyle("height: 98%; overflow-y: auto;");
		kraLayout.setStyle("height: 98%; overflow-y: auto;");
	}

	//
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

	// ================ by ayesha
	private int getkraKpi_ID(int bpID, Timestamp date1, Timestamp date2) {

		ArrayList kraKpi_List = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int rec_ID = 0;
		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "
				+ " from 	T_KPIEmployee emp "
				+ "  left join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "
				+ " left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) " + // ayesha from
																										// join to left
																										// join
				" where HR_Employee_ID = " + bpID + " and trunc(dateFrom) = '" + date1 + "' and trunc(dateto)='" + date2
				+ "'" + " order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID ";

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				kpiEmp_ID = rs.getInt(1);
				rec_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return rec_ID;
	}
	// end

	private void refreshData() {

		if (hr_employee_id > 0 && (Timestamp) dateToField.getValue() != null) {
			kpiEmp_ID = 0;
			saveList.clear();
			countData = 0;

			int appraiserBP = 0;
			int reviewerBP = 0;
			appraiserField.setValue("");
			reviewerField.setValue("");

			empKpi_List = getkraKpi_List(hr_employee_id, (Timestamp) dateFromField.getValue(),
					(Timestamp) dateToField.getValue());

			if (kpiEmp_ID > 0) {
				X_T_KPIEmployee emp = new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);

				X_HR_Department dept = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), null);
				X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), null);
				X_HR_Job pjob = new X_HR_Job(Env.getCtx(), emp.getproposedDesig_ID(), null);

				desigField.setValue(job.getName());
				deptField.setValue(dept.getName());
				pdesigField.setValue(pjob.getName());
				IncrementField.setValue(emp.getIncrementAmount());

				if (emp.getHR_EmployeeApraiser_ID() > 0) {
					MHREmployee appr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeApraiser_ID(), null);
					appraiserBP = appr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(), appraiserBP, null);
					appraiserField.setValue(appb.getName());
				}

				if (emp.getHR_EmployeeReviewer_ID() > 0) {
					MHREmployee rvr = new MHREmployee(Env.getCtx(), emp.getHR_EmployeeReviewer_ID(), null);
					reviewerBP = rvr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(), reviewerBP, null);
					reviewerField.setValue(appb.getName());
				}

			} else {
				getEmpInfo(m_C_BPartner_ID);
				pdesigField.setValue("");
				IncrementField.setValue(Env.ZERO);
				totalWtField.setValue("");

				/*
				 * for(int i=0;i<saveList.size();i++) { Vector line=(Vector)saveList.get(i);
				 * String del = (String)line.get(9); //if(del.equals("E"))
				 * 
				 * }
				 */
				saveList.clear();
				countData = 0;
			}

			addAlreadyAssignedBPList();
			empKpi_List.clear();
			calculateTotalWeight();

		}
	}
	// end
	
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

}
