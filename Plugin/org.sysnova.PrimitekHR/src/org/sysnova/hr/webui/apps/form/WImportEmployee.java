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

/**
 * 	WImportFreezerInfo
 *   
 *
 * 
 * 
 * @author	shusmita @Sysnova.com
 * @date	July 01 , 2015
*/

package org.sysnova.hr.webui.apps.form;

import java.io.BufferedReader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.sysnova.hr.model.MHRAttribute;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_T_HR_LeaveSupervisor;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Payroll;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.util.ZKUpdateUtil;

import java.util.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;

/*
 * 
 * This Form is 
 * @author ayesha siddika suchi
 */
public class WImportEmployee extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */

	private static CLogger log = CLogger.getCLogger(WImportEmployee.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	ArrayList line_list = new ArrayList();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectionPanel1 = new Groupbox();
	private Groupbox grpSelectionPanel2 = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Trx trx = null;

	GridField m_gridField = null;

	private String info = "";

	Panel parameterPanel = new Panel();
	Panel parameterPanel1 = new Panel();
	Panel parameterPanel2 = new Panel();

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "v 1.1 2011/06/26";
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;

	Object orgFieldvalue = null;
	private InputStream m_file_istream;
	Label FileName = new Label("File Name");
	Label FileNameField = new Label("");

	Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;

	Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();

	int C_Period_ID = 0;
	int C_Year_ID = 0;
	int AD_Org_ID = 0;

	private Button bFile = new Button();

	int C_BP_Group_ID = 0;
	int gross_HR_Concept_ID = 0;

	public WImportEmployee() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			createSelectionPanel();
			//
			form.appendChild(grpSelectionPanel);
			form.appendChild(confirmPanel);
			confirmPanel.setStyle("left:70%; position:absolute;");

			form.setBorder("normal");
			confirmPanel.setEnabled("Ok", true);
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

	} // dynParameter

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
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 5);

		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 5);
		bFile.setStyle("font-weight:bold;color:blue; width:100%;"); // font-size:14px;

		FileNameField.setStyle("font-weight:bold;font-size:12px");
		FileName.setStyle("font-weight:bold;color:#380000"); // font-size:14px;

		row1.appendCellChild(new Label(), 5);

		grpSelectionPanel.appendChild(parameterPanel);
		confirmPanel.setEnabled("Ok", false);

		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+ "SELECT distinct p.C_Period_ID,name,pc.periodstatus,c_year_id   FROM  C_Period p,  C_PeriodControl   pc  \n"
				+ "WHERE p.AD_Client_ID= " + AD_Client_ID
				+ " and p.C_Period_ID = pc.C_Period_ID and pc.periodstatus='O'\n" + "order by c_year_id asc";

		return DB.getKeyNamePairs(sql, true);
	}

	public void valueChange(ValueChangeEvent e) {
		String orderno = "";
		Integer order = null;
		String name = e.getPropertyName();// "Date
		Object value = e.getNewValue();

	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			enableOK();
			// invalidate();
		} else {
			enableOK();
		}
	} // actionPerformed

	/*
	 * 
	 * Print the shipments
	 */
	private void processUploadMedia(Media media) {
		if (media == null)
			return;

		if (media.isBinary()) {
			m_file_istream = media.getStreamData();
		} else {

			m_file_istream = new ReaderInputStream(media.getReaderData());
		}

		if (log.isLoggable(Level.CONFIG))
			log.config(media.getName());
		bFile.setLabel(media.getName());
		FileNameField.setValue(media.getName());
		cmd_reloadFile();
	}

	private void cmd_reloadFile() {

		if (m_file_istream == null)
			return;

		line_list.clear();
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(m_file_istream));

			String s = null;
			String concat = "";

			while ((s = in.readLine()) != null) {
				line_list.add(s);
			}
			in.close();
		} catch (Exception e1) {
			log.log(Level.SEVERE, "", e1);
		}
	}

	private void isCheck() {
		if (!checkEntry()) {
			return;
		}

		try {

			FDialog.ask(m_WindowNo, form, "", " Do you want to save ? ", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_save_record();
					} else {
						return;
					}
				}
			});
		} catch (Exception e) {
		}
	}

	private String getRef_value(String AD_Reference_name, String AD_Ref_List_name) {
		String sql = "";
		String value = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			sql = " select arl.value from AD_Reference ar join AD_Ref_List arl on (ar.AD_Reference_ID = arl.AD_Reference_ID) "
					+ " where ar.name = '" + AD_Reference_name + "'  and lower(arl.name) = '"
					+ AD_Ref_List_name.toLowerCase() + "' " + "";

			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				value = rs.getString(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return value;
	}

	private int get_record_ID_from_table_by_name(String tablename, String recordName) {
		String sql = "";
		int record_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			sql = " select " + tablename + "_ID from " + tablename + " where lower(name) = '" + recordName.toLowerCase()
					+ "' " + " " + " ";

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

	private int get_record_ID_from_table_by_val(String tablename, String recordval) {
		String sql = "";
		int record_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			sql = " select " + tablename + "_ID from " + tablename + " where lower(value) = '" + recordval.toLowerCase()
					+ "' " + " " + " ";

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

	private int get_Attribute_ID_from_table_by_name(int bpartner_ID) {
		String sql = "";
		sql = "select hr_attribute_id from hr_attribute where c_bpartner_id=" + bpartner_ID
				+ " and hr_concept_id=(select hr_concept_id from hr_concept where type='B')";
		int att_id = DB.getSQLValue(null, sql);
		if (att_id < 0)
			att_id = 0;
		return att_id;
	}

	private int get_leaveSupervisorRecord_ID_from_table_by_name(int bpartner_ID) {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		String sql = "";
		sql = "select  (t_hr_leavesupervisor_id) from t_hr_leavesupervisor where c_bpartner_id=" + bpartner_ID + ""
				+ " and  DateStart <= '" + now + "' order by DateStart desc fetch first row only ";
		int supervisorRecord_id = DB.getSQLValue(null, sql);
		if (supervisorRecord_id < 0)
			supervisorRecord_id = 0;
		return supervisorRecord_id;
	}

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

	private void cmd_save_record() {

		String info = "";
		Boolean isCommit = true;
		String errorInfo = "";
		java.sql.Date cdate1 = new java.sql.Date(new Timestamp(System.currentTimeMillis()).getTime());
		int count_no = 0;

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WImportEmployee"), true);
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
				int existing_C_BPartner_ID = 0;
				int existing_EMP_ID = 0;
				MBPartner bp = null;
				MHREmployee emp = null;
				int HR_Employee_ID = 0;
				MHRAttribute attr = null;

				Timestamp joiningDate = null;
				Timestamp confirmationDate = null;
				BigDecimal grossAmt = Env.ZERO;
				Timestamp DOB = null;
				BigDecimal probationPeriod = Env.ZERO;
				Timestamp endDate = null;
				//
				String empID = "";
				String empName = "";
				String department_s = "";
				String subDepartment_s = "";
				String designation_s = "";
				String joiningDate_s = "";
				String gross_s = "";
				String endDate_s = "";
				String fatherName = "";
				String motherName = "";
				String maritalStatus_s = "";
				String nationality = "";
				String nidNo = "";
				String DOB_s = "";
				String gender_s = "";
				String religion_s = "";
				String bloodgroup_s = "";
				String tin_s = "";
				String businessUnit_s = "";
				String empGroup_s = "";
				String jobGrade_s = "";
				String location_s = "";
				String probationPeriod_s = "";
				String confirmationDate_s = "";
				String jobStatus_s = "";
				String roster_s = "";
				String emailOffice = "";
				String mobileOffice = "";
				String emailPersonal = "";
				String mobilePersonal = "";
				String emergencyName = "";
				String emergencyNo = "";
				String emergencyRelation = "";
				String payrollItem_s = "";
				String supervisor_s = "";
				// from DB
				int HR_Department_ID = 0;
				int HR_DepartmentSub_ID = 0;
				int HR_Job_ID = 0;
				int T_Nationality_ID = 0;
				int T_JobGrade_ID = 0;
				int HR_Payroll_ID = 0;
				int location_ID = 0;
				int function_ID = 0;
				int T_HR_Shift_ID = 0;
				int supervisor_ID = 0;
				//
				Date parsedDate = null;
				//

				for (int i = 1; i < line_list.size() && isCommit; i++) { // without header

					String line = (String) line_list.get(i);
					String[] linesplit = line.split(",");
					// clear
					existing_C_BPartner_ID = 0;
					existing_EMP_ID = 0;
					AD_Org_ID = 0;
					bp = null;
					emp = null;
					HR_Employee_ID = 0;
					attr = null;
					joiningDate = null;
					confirmationDate = null;
					parsedDate = null;
					grossAmt = Env.ZERO;
					endDate = null;
					DOB = null;
					probationPeriod = Env.ZERO;
					//
					empID = "";
					empName = "";
					department_s = "";
					subDepartment_s = "";
					designation_s = "";
					joiningDate_s = "";
					gross_s = "";
					endDate_s = "";
					fatherName = "";
					motherName = "";
					maritalStatus_s = "";
					nationality = "";
					nidNo = "";
					DOB_s = "";
					gender_s = "";
					religion_s = "";
					bloodgroup_s = "";
					tin_s = "";
					businessUnit_s = "";
					empGroup_s = "";
					jobGrade_s = "";
					location_s = "";
					probationPeriod_s = "";
					confirmationDate_s = "";
					jobStatus_s = "";
					roster_s = "";
					emailOffice = "";
					mobileOffice = "";
					emailPersonal = "";
					mobilePersonal = "";
					emergencyName = "";
					emergencyNo = "";
					emergencyRelation = "";
					payrollItem_s = "";
					supervisor_s = "";

					// extract data
					empID = linesplit.length > 0 ? linesplit[0].trim() : "";
					empName = linesplit.length > 1 ? linesplit[1].trim() : "";
					department_s = linesplit.length > 2 ? linesplit[2].trim() : "";
					subDepartment_s = linesplit.length > 3 ? linesplit[3].trim() : "";
					designation_s = linesplit.length > 4 ? linesplit[4].trim() : "";
					joiningDate_s = linesplit.length > 5 ? linesplit[5].trim() : "";
					gross_s = linesplit.length > 6 ? linesplit[6].trim() : "";
					endDate_s = linesplit.length > 7 ? linesplit[7].trim() : "";
					fatherName = linesplit.length > 8 ? linesplit[8].trim() : "";
					motherName = linesplit.length > 9 ? linesplit[9].trim() : "";
					maritalStatus_s = linesplit.length > 10 ? linesplit[10].trim() : "";
					nationality = linesplit.length > 11 ? linesplit[11].trim() : "";
					nidNo = linesplit.length > 12 ? linesplit[12].trim() : "";
					DOB_s = linesplit.length > 13 ? linesplit[13].trim() : "";
					gender_s = linesplit.length > 14 ? linesplit[14].trim() : "";
					religion_s = linesplit.length > 15 ? linesplit[15].trim() : "";
					bloodgroup_s = linesplit.length > 16 ? linesplit[16].trim() : "";
					tin_s = linesplit.length > 17 ? linesplit[17].trim() : "";
					businessUnit_s = linesplit.length > 18 ? linesplit[18].trim() : "";
					empGroup_s = linesplit.length > 19 ? linesplit[19].trim() : "";
					jobGrade_s = linesplit.length > 20 ? linesplit[20].trim() : "";
					location_s = linesplit.length > 21 ? linesplit[21].trim() : "";
					probationPeriod_s = linesplit.length > 22 ? linesplit[22].trim() : "";
					confirmationDate_s = linesplit.length > 23 ? linesplit[23].trim() : "";
					jobStatus_s = linesplit.length > 24 ? linesplit[24].trim() : "";
					roster_s = linesplit.length > 25 ? linesplit[25].trim() : "";
					emailOffice = linesplit.length > 26 ? linesplit[26].trim() : "";
					mobileOffice = linesplit.length > 27 ? linesplit[27].trim() : "";
					emailPersonal = linesplit.length > 28 ? linesplit[28].trim() : "";
					mobilePersonal = linesplit.length > 29 ? linesplit[29].trim() : "";
					emergencyName = linesplit.length > 30 ? linesplit[30].trim() : "";
					emergencyNo = linesplit.length > 31 ? linesplit[31].trim() : "";
					emergencyRelation = linesplit.length > 32 ? linesplit[32].trim() : "";
					payrollItem_s = linesplit.length > 33 ? linesplit[33].trim() : "";
					supervisor_s = linesplit.length > 34 ? linesplit[34].trim() : "";
					//

					if (joiningDate_s != null) {
						try {

							parsedDate = dateFormat.parse(joiningDate_s);
							joiningDate = new java.sql.Timestamp(parsedDate.getTime());
						} catch (Exception e2) {
						}
					}
					//
					if (confirmationDate_s != null) {
						try {
							parsedDate = dateFormat.parse(confirmationDate_s);
							confirmationDate = new java.sql.Timestamp(parsedDate.getTime());
						} catch (Exception e2) {
						}
					}

					if (DOB_s != null) {
						try {
							parsedDate = dateFormat.parse(DOB_s);
							DOB = new java.sql.Timestamp(parsedDate.getTime());
						} catch (Exception e2) {
						}
					}

					if (endDate_s != null && !endDate_s.isEmpty()) {
						try {
							parsedDate = dateFormat.parse(endDate_s);
							endDate = new java.sql.Timestamp(parsedDate.getTime());
						} catch (Exception e2) { // this generic but you can control another types of exception
						}
					}

					//
					if (gross_s != null && !gross_s.equals("")) {
						String es = gross_s.replaceAll(",", "");
						try {
							grossAmt = new BigDecimal(es);
						} catch (Exception e1) {

						}
					}

					if (probationPeriod_s != null && !probationPeriod_s.equals("")) {
						String es = probationPeriod_s.replaceAll(",", "");
						try {
							probationPeriod = new BigDecimal(es);
						} catch (Exception e1) {

						}
					}

					// check in DB
					// ID
					if (department_s != null) {
						HR_Department_ID = get_record_ID_from_table_by_name("HR_Department", department_s);
					}

					if (subDepartment_s != null) {
						HR_Department_ID = get_record_ID_from_table_by_name("HR_Department", subDepartment_s);
					}

					if (designation_s != null) {
						HR_Job_ID = get_record_ID_from_table_by_name("HR_Job", designation_s);
					}

					if (nationality != null) {
						T_Nationality_ID = get_record_ID_from_table_by_name("T_Nationality", nationality);
					}

					if (jobGrade_s != null) {
						T_JobGrade_ID = get_record_ID_from_table_by_name("T_JobGrade", jobGrade_s);
					}

					if (location_s != null) {
						location_ID = get_record_ID_from_table_by_name("C_ElementValue", location_s);
					}

					if (roster_s != null) {
						T_HR_Shift_ID = get_record_ID_from_table_by_name("T_HR_Shift", roster_s);
					}

					if (payrollItem_s != null) {
						HR_Payroll_ID = get_record_ID_from_table_by_name("HR_Payroll", payrollItem_s);
					}

					if (supervisor_s != null && !supervisor_s.isEmpty()) {
						supervisor_ID = get_record_ID_from_table_by_val("C_BPartner", supervisor_s);
					}

					if (businessUnit_s != null && !businessUnit_s.isEmpty()) {
						AD_Org_ID = get_record_ID_from_table_by_val("AD_Org", businessUnit_s);
					}

					// reference

					if (maritalStatus_s != null) {
						maritalStatus_s = getRef_value("MaritalStatus", maritalStatus_s);
					}
					if (gender_s != null) {
						gender_s = getRef_value("Gender", gender_s);
					}
					if (religion_s != null) {
						religion_s = getRef_value("Religion", religion_s);
					}

					if (bloodgroup_s != null) {
						bloodgroup_s = getRef_value("BloodGroup", bloodgroup_s);
					}

					if (empGroup_s != null) {
						empGroup_s = getRef_value("HR_Employee_Group (Asad)", empGroup_s);
					}

					if (jobStatus_s != null) {
						jobStatus_s = getRef_value("HR_Employee_Status", jobStatus_s);
					}

					// save
					existing_C_BPartner_ID = get_record_ID_from_table_by_val("C_BPartner", empID);
					if (existing_C_BPartner_ID <= 0) {
						bp = new MBPartner(Env.getCtx(), existing_C_BPartner_ID, get_TrxName());
						bp.setValue(empID);
						bp.setName(empName);
						bp.setC_BP_Group_ID(C_BP_Group_ID);
						bp.setAD_Org_ID(AD_Org_ID);
						bp.setIsEmployee(true);
						if (!bp.save()) {
							isCommit = false;
							info = info + "Business Partner not saved for Employee ID - " + empID;
						} else {
							existing_C_BPartner_ID = bp.get_ID();
						}
					} else {
						existing_EMP_ID = get_record_ID_from_table_by_val("HR_Employee", empID);
						if (existing_EMP_ID < 0)
							existing_EMP_ID = 0;
						if (existing_EMP_ID > 0) {
							// isCommit = false;
							// info = info + "Employee Already exists - " + empID;
							/// continue;
						}
					}

					X_HR_Payroll payroll = new X_HR_Payroll(Env.getCtx(), HR_Payroll_ID, get_TrxName());
					if (isCommit && existing_C_BPartner_ID > 0) {
						emp = new MHREmployee(Env.getCtx(), existing_EMP_ID, get_TrxName());
						//
						emp.setC_BPartner_ID(existing_C_BPartner_ID);
						emp.setAD_Org_ID(payroll.getAD_Org_ID());
						emp.setValue(empID);
						emp.setName(empName);
						emp.setStartDate(joiningDate);
						emp.setHR_Department_ID(HR_Department_ID);
						emp.setHR_Job_ID(HR_Job_ID);
						emp.setHR_Payroll_ID(HR_Payroll_ID);
						//
						if (HR_DepartmentSub_ID > 0)
							emp.setHR_DepartmentSub_ID(HR_DepartmentSub_ID);
						if (endDate != null && !endDate_s.isEmpty())
							emp.setEndDate(endDate);
						if (fatherName != null)
							emp.setFatherName(fatherName);
						if (motherName != null)
							emp.setMotherName(motherName);
						if (maritalStatus_s != null)
							emp.setMaritalStatus(maritalStatus_s);
						if (jobStatus_s != null)
							emp.setStatus(jobStatus_s);
						if (empGroup_s != null)
							emp.setHR_Employee_Group(empGroup_s);
						if (T_Nationality_ID > 0)
							emp.setT_Nationality_ID(T_Nationality_ID);
						if (nidNo != null)
							emp.setNID(nidNo);
						if (DOB != null)
							emp.setBirthday(DOB);
						if (gender_s != null)
							emp.setGender(gender_s);
						if (religion_s != null)
							emp.setReligion(religion_s);
						if (bloodgroup_s != null)
							emp.setBloodGroup(bloodgroup_s);
						if (tin_s != null)
							emp.settin(tin_s);
						if (T_JobGrade_ID > 0)
							emp.setT_JobGrade_ID(T_JobGrade_ID);
						if (location_ID > 0)
							emp.setUser2_ID(location_ID);
						if (probationPeriod != null)
							emp.setMonthDay(probationPeriod);
						if (confirmationDate != null)
							emp.setConfirmDate(confirmationDate);
						if (jobStatus_s != null)
							emp.setStatus(jobStatus_s);
						if (T_HR_Shift_ID > 0)
							emp.setT_HR_Shift_ID(T_HR_Shift_ID);
						if (emailOffice != null)
							emp.setEMail(emailOffice);
						if (mobileOffice != null)
							emp.setPhone(mobileOffice);
						if (emailPersonal != null)
							emp.setEMailUser(mobilePersonal);
						if (mobilePersonal != null)
							emp.setPhone2(mobilePersonal);
						if (emergencyName != null)
							emp.setContactName(emergencyName);
						if (emergencyNo != null)
							emp.setContactNo(emergencyNo);
						if (emergencyRelation != null)
							emp.setContactRelation(emergencyRelation);
						////////////////////////////////////////
						if (!emp.save()) {
							isCommit = false;
							info = info + "Employee not saved for Employee ID - " + empID;
						} else {
							HR_Employee_ID = emp.get_ID();
							count_no++;
						}
					}

					// gross save
					int attribute_id = get_Attribute_ID_from_table_by_name(existing_C_BPartner_ID);
					if (isCommit && HR_Employee_ID > 0 && grossAmt != null && grossAmt.compareTo(Env.ZERO) == 1) {
						attr = new MHRAttribute(Env.getCtx(), attribute_id, get_TrxName());
						attr.setHR_Employee_ID(HR_Employee_ID);
						attr.setC_BPartner_ID(existing_C_BPartner_ID);
						attr.setHR_Concept_ID(gross_HR_Concept_ID);
						attr.setValidFrom(joiningDate);
						attr.setAmount(grossAmt);
						//
						if (!attr.save()) {
							isCommit = false;
							info = info + "Gross Attribute not saved for Employee ID - " + empID;
						} else {
						}
					}

					int lvsupervisor_id = get_leaveSupervisorRecord_ID_from_table_by_name(existing_C_BPartner_ID);
					if (isCommit && HR_Employee_ID > 0 && supervisor_ID > 0) {
						X_T_HR_LeaveSupervisor sup = new X_T_HR_LeaveSupervisor(Env.getCtx(), lvsupervisor_id,
								get_TrxName());
						sup.setC_BPartner_ID(existing_C_BPartner_ID);
						sup.setC_BPartnerSR_ID(supervisor_ID);
						sup.setDateStart(joiningDate);
						if (!sup.save()) {
							isCommit = false;
							info = info + "Supervisor not saved for Employee ID - " + empID;
						}
					}
					//
				}

				if (isCommit) {
					info = count_no + " Employee Saved. ";
				}

				// isCommit
				if (isCommit == true) {
					trx.commit();
					FDialog.info(m_WindowNo, form, "info", info);
					clearData();

				} else {
					isSave = false;
					isCommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					} finally {
						FDialog.info(m_WindowNo, form, "info", info);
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
				FDialog.info(m_WindowNo, form, "info", info);
			}
		} catch (Exception e) {
			info = "Failure  ::: " + e;
			FDialog.info(m_WindowNo, form, e.getMessage());
			trx.rollback();
			isSave = false;

		} finally {
			if (trx != null) {
				trx.close();
			}
			trx = null;
		}

	}

	private void clearData() {
		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		line_list.clear();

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

	DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

	private boolean checkEntry() {

		String fileName = FileNameField.getValue();
		if (!fileName.endsWith(".csv")) {
			FDialog.error(m_WindowNo, form, "Error",
					"File Should be in CSV Format.Please try to import a csv file with separator coma (,) separator.");
			return false;
		}

		int existing_EMP_ID = 0;

		Timestamp joiningDate = null;
		Timestamp confirmationDate = null;
		BigDecimal grossAmt = Env.ZERO;
		Timestamp DOB = null;
		BigDecimal probationPeriod = Env.ZERO;
		Timestamp endDate = null;
		//
		String empID = "";
		String empName = "";
		String department_s = "";
		String subDepartment_s = "";
		String designation_s = "";
		String joiningDate_s = "";
		String gross_s = "";
		String endDate_s = "";
		String fatherName = "";
		String motherName = "";
		String maritalStatus_s = "";
		String nationality = "";
		String nidNo = "";
		String DOB_s = "";
		String gender_s = "";
		String religion_s = "";
		String bloodgroup_s = "";
		String tin_s = "";
		String businessUnit_s = "";
		String empGroup_s = "";
		String jobGrade_s = "";
		String location_s = "";
		String probationPeriod_s = "";
		String confirmationDate_s = "";
		String jobStatus_s = "";
		String roster_s = "";
		String emailOffice = "";
		String mobileOffice = "";
		String emailPersonal = "";
		String mobilePersonal = "";
		String emergencyName = "";
		String emergencyNo = "";
		String emergencyRelation = "";
		String payrollItem_s = "";
		String supervisor_s = "";
		// from DB
		int HR_Department_ID = 0;
		int HR_DepartmentSub_ID = 0;
		int HR_Job_ID = 0;
		int T_Nationality_ID = 0;
		int T_JobGrade_ID = 0;
		int HR_Payroll_ID = 0;
		int location_ID = 0;
		int function_ID = 0;
		int T_HR_Shift_ID = 0;
		int supervisor_ID = 0;
		//
		Date parsedDate = null;
		String refVal = null;
		//
		for (int i = 1; i < line_list.size(); i++) { // without header

			String line = (String) line_list.get(i);
			String[] linesplit = line.split(",");
			// clear
			joiningDate = null;
			confirmationDate = null;
			parsedDate = null;
			grossAmt = Env.ZERO;
			endDate = null;
			DOB = null;
			probationPeriod = Env.ZERO;
			AD_Org_ID = 0;
			//
			empID = "";
			empName = "";
			department_s = "";
			subDepartment_s = "";
			designation_s = "";
			joiningDate_s = "";
			gross_s = "";
			endDate_s = "";
			fatherName = "";
			motherName = "";
			maritalStatus_s = "";
			nationality = "";
			nidNo = "";
			DOB_s = "";
			gender_s = "";
			religion_s = "";
			bloodgroup_s = "";
			tin_s = "";
			businessUnit_s = "";
			empGroup_s = "";
			jobGrade_s = "";
			location_s = "";
			probationPeriod_s = "";
			confirmationDate_s = "";
			jobStatus_s = "";
			roster_s = "";
			emailOffice = "";
			mobileOffice = "";
			emailPersonal = "";
			mobilePersonal = "";
			emergencyName = "";
			emergencyNo = "";
			emergencyRelation = "";
			payrollItem_s = "";
			supervisor_s = "";

			// extract data
			empID = linesplit.length > 0 ? linesplit[0].trim() : "";
			empName = linesplit.length > 1 ? linesplit[1].trim() : "";
			department_s = linesplit.length > 2 ? linesplit[2].trim() : "";
			subDepartment_s = linesplit.length > 3 ? linesplit[3].trim() : "";
			designation_s = linesplit.length > 4 ? linesplit[4].trim() : "";
			joiningDate_s = linesplit.length > 5 ? linesplit[5].trim() : "";
			gross_s = linesplit.length > 6 ? linesplit[6].trim() : "";
			endDate_s = linesplit.length > 7 ? linesplit[7].trim() : "";
			fatherName = linesplit.length > 8 ? linesplit[8].trim() : "";
			motherName = linesplit.length > 9 ? linesplit[9].trim() : "";
			maritalStatus_s = linesplit.length > 10 ? linesplit[10].trim() : "";
			nationality = linesplit.length > 11 ? linesplit[11].trim() : "";
			nidNo = linesplit.length > 12 ? linesplit[12].trim() : "";
			DOB_s = linesplit.length > 13 ? linesplit[13].trim() : "";
			gender_s = linesplit.length > 14 ? linesplit[14].trim() : "";
			religion_s = linesplit.length > 15 ? linesplit[15].trim() : "";
			bloodgroup_s = linesplit.length > 16 ? linesplit[16].trim() : "";
			tin_s = linesplit.length > 17 ? linesplit[17].trim() : "";
			businessUnit_s = linesplit.length > 18 ? linesplit[18].trim() : "";
			empGroup_s = linesplit.length > 19 ? linesplit[19].trim() : "";
			jobGrade_s = linesplit.length > 20 ? linesplit[20].trim() : "";
			location_s = linesplit.length > 21 ? linesplit[21].trim() : "";
			probationPeriod_s = linesplit.length > 22 ? linesplit[22].trim() : "";
			confirmationDate_s = linesplit.length > 23 ? linesplit[23].trim() : "";
			jobStatus_s = linesplit.length > 24 ? linesplit[24].trim() : "";
			roster_s = linesplit.length > 25 ? linesplit[25].trim() : "";
			emailOffice = linesplit.length > 26 ? linesplit[26].trim() : "";
			mobileOffice = linesplit.length > 27 ? linesplit[27].trim() : "";
			emailPersonal = linesplit.length > 28 ? linesplit[28].trim() : "";
			mobilePersonal = linesplit.length > 29 ? linesplit[29].trim() : "";
			emergencyName = linesplit.length > 30 ? linesplit[30].trim() : "";
			emergencyNo = linesplit.length > 31 ? linesplit[31].trim() : "";
			emergencyRelation = linesplit.length > 32 ? linesplit[32].trim() : "";
			payrollItem_s = linesplit.length > 33 ? linesplit[33].trim() : "";
			supervisor_s = linesplit.length > 34 ? linesplit[34].trim() : "";
			//

			if (joiningDate_s != null) {
				try {

					parsedDate = dateFormat.parse(joiningDate_s);
					joiningDate = new java.sql.Timestamp(parsedDate.getTime());
				} catch (Exception e2) { // this generic but you can control another types of exception
					e2.printStackTrace();
					String err = e2.getMessage();
					FDialog.error(m_WindowNo, form, "joining date(\"yyyy-MM-dd\") not correct : " + joiningDate_s
							+ " for Emp Name- " + empName);
					return false;
				}
			}
			//
			if (confirmationDate_s != null) {
				try {
					parsedDate = dateFormat.parse(confirmationDate_s);
					confirmationDate = new java.sql.Timestamp(parsedDate.getTime());
				} catch (Exception e2) { // this generic but you can control another types of exception
					e2.printStackTrace();
					String err = e2.getMessage();
					FDialog.error(m_WindowNo, form,
							"date(\"yyyy-MM-dd\") not correct : " + confirmationDate_s + " for Emp Name- " + empName);
					return false;
				}
			}

			if (DOB_s != null) {
				try {
					parsedDate = dateFormat.parse(DOB_s);
					DOB = new java.sql.Timestamp(parsedDate.getTime());
				} catch (Exception e2) { // this generic but you can control another types of exception
					e2.printStackTrace();
					String err = e2.getMessage();
					FDialog.error(m_WindowNo, form,
							"Date of Birth (\"yyyy-MM-dd\") not correct : " + DOB_s + " for Emp Name- " + empName);
					return false;
				}
			}

			if (endDate_s != null && !endDate_s.isEmpty()) {
				try {
					parsedDate = dateFormat.parse(endDate_s);
					endDate = new java.sql.Timestamp(parsedDate.getTime());
				} catch (Exception e2) { // this generic but you can control another types of exception
					e2.printStackTrace();
					String err = e2.getMessage();
					FDialog.error(m_WindowNo, form,
							"End date (\"yyyy-MM-dd\") not correct : " + endDate_s + " for Emp Name- " + empName);
					return false;
				}
			}

			//
			if (gross_s != null && !gross_s.equals("")) {
				String es = gross_s.replaceAll(",", "");
				try {
					grossAmt = new BigDecimal(es);
				} catch (Exception e1) {
					FDialog.error(m_WindowNo, form,
							"Number Format Exception in Gross Amount " + gross_s + " for Emp Name- " + empName);
					System.out.println("Excep111" + e1.getMessage());
					return false;
				}
			}

			if (probationPeriod_s != null && !probationPeriod_s.equals("")) {
				String es = probationPeriod_s.replaceAll(",", "");
				try {
					probationPeriod = new BigDecimal(es);
				} catch (Exception e1) {
					FDialog.error(m_WindowNo, form, "Number Format Exception in Probation Period " + probationPeriod_s
							+ " for Emp Name- " + empName);
					System.out.println("Excep111" + e1.getMessage());
					return false;
				}
			}

			// check in DB
			// ID
			if (department_s != null) {
				HR_Department_ID = get_record_ID_from_table_by_name("HR_Department", department_s);
				if (HR_Department_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Department ID not found for  '" + department_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (subDepartment_s != null) {
				HR_Department_ID = get_record_ID_from_table_by_name("HR_Department", subDepartment_s);
				if (HR_Department_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Sub Department ID not found for  '" + subDepartment_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (designation_s != null) {
				HR_Job_ID = get_record_ID_from_table_by_name("HR_Job", designation_s);
				if (HR_Job_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Designation ID not found for  '" + designation_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (nationality != null) {
				T_Nationality_ID = get_record_ID_from_table_by_name("T_Nationality", nationality);
				if (T_Nationality_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Nationality ID not found for  '" + nationality + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (jobGrade_s != null) {
				T_JobGrade_ID = get_record_ID_from_table_by_name("T_JobGrade", jobGrade_s);
				if (T_JobGrade_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Job Grade ID not found for  '" + jobGrade_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (location_s != null) {
				location_ID = get_record_ID_from_table_by_name("C_ElementValue", location_s);
				if (location_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Location ID not found for  '" + location_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (roster_s != null) {
				T_HR_Shift_ID = get_record_ID_from_table_by_name("T_HR_Shift", roster_s);
				if (T_HR_Shift_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Employee Roster ID not found for  '" + roster_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (payrollItem_s != null) {
				HR_Payroll_ID = get_record_ID_from_table_by_name("HR_Payroll", payrollItem_s);
				if (HR_Payroll_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Payroll Item ID not found for  '" + payrollItem_s + "' for Emp Name- " + empName);
					return false;
				}
			}

			if (supervisor_s != null && !supervisor_s.isEmpty()) {
				supervisor_ID = get_record_ID_from_table_by_val("C_BPartner", supervisor_s);
				if (supervisor_ID <= 0) {
					// FDialog.error(m_WindowNo, form, " Employee ID not found for " +
					// supervisor_s);
					// return false;
				}
			}

			if (businessUnit_s != null) {
				AD_Org_ID = get_record_ID_from_table_by_name("AD_Org", businessUnit_s);
				if (AD_Org_ID <= 0) {
					FDialog.error(m_WindowNo, form,
							" Business Unit ID not found for  " + businessUnit_s + " for Emp Name- " + empName);
					return false;
				}
			}

			// reference

			if (maritalStatus_s != null) {
				refVal = getRef_value("MaritalStatus", maritalStatus_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form, " Marital Status Ref. value not found for  " + maritalStatus_s
							+ " for Emp Name- " + empName);
					return false;
				}
			}
			if (gender_s != null) {
				refVal = getRef_value("Gender", gender_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form,
							" gender Ref. value not found for  " + gender_s + " for Emp Name- " + empName);
					return false;
				}
			}
			if (religion_s != null) {
				refVal = getRef_value("Religion", religion_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form,
							" religion Ref. value not found for  " + religion_s + " for Emp Name- " + empName);
					return false;
				}
			}

			if (bloodgroup_s != null) {
				refVal = getRef_value("BloodGroup", bloodgroup_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form,
							" Blood Group Ref. value not found for  " + bloodgroup_s + " for Emp Name- " + empName);
					return false;
				}
			}

			if (empGroup_s != null) {
				refVal = getRef_value("HR_Employee_Group (Asad)", empGroup_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form,
							" Employee Group Ref. value not found for  " + empGroup_s + " for Emp Name- " + empName);
					return false;
				}
			}

			if (jobStatus_s != null) {
				refVal = getRef_value("HR_Employee_Status", jobStatus_s);
				if (refVal == null || refVal.isEmpty()) {
					FDialog.error(m_WindowNo, form, " Employment Status Ref. value not found for  " + jobStatus_s
							+ " for Emp Name- " + empName);
					return false;
				}
			}
		}

		C_BP_Group_ID = get_record_ID_from_table_by_name("C_BP_Group", "Employee");
		if (C_BP_Group_ID <= 0) {
			FDialog.error(m_WindowNo, form, "BP Group ID not found for Employee ");
			return false;
		}
		gross_HR_Concept_ID = getHR_Concept_ID("Gross");
		if (gross_HR_Concept_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Gross type attribute not found. ");
			return false;
		}
		return true;
	}

	private String m_trxName = null;

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	private int getTerrSalesTarget_ID(int terr_id, String trxName) {

		int salesTarget_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = " Select T_SalesTarget_ID from T_SalesTarget sp " + " where sp.ad_client_id = " + AD_Client_ID
				+ " and sp.c_year_id=" + C_Year_ID + " and sp.AD_Org_ID = " + AD_Org_ID + " and sp.C_SalesRegion_ID="
				+ terr_id;

		pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				salesTarget_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salesTarget_ID;
	}

	private int getTerrSalesTargetLine_ID(int terrTarget_id, int prod_ID, String trxName) {

		int salesTarget_ID = 0;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = " Select sl.T_SalesTargetLine_ID from T_SalesTargetLine sl " + " where T_SalesTarget_ID="
				+ terrTarget_id + " and M_Product_ID=" + prod_ID + " and sl.AD_Org_ID =" + AD_Org_ID;

		pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				salesTarget_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return salesTarget_ID;

	}

	private int get_prodID(String prodCode) {
		int M_Product_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " SELECT M_Product_ID FROM M_Product " + " WHERE value = '" + prodCode + "' and AD_Client_ID="
				+ AD_Client_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				M_Product_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException exception) {
			log.log(Level.SEVERE, sql, exception);
		}
		return M_Product_ID;
	}

	private int get_terrID(String value) {
		int C_SalesRegion_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " SELECT C_SalesRegion_ID FROM C_SalesRegion " + " WHERE value = '" + value + "'"
				+ " and levelno=(select max(levelno) from C_SalesRegion where ad_org_id=" + AD_Org_ID + ")"
				+ " and AD_Org_ID = " + AD_Org_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				C_SalesRegion_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException exception) {
			log.log(Level.SEVERE, sql, exception);
		}
		return C_SalesRegion_ID;
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = true;
		/*
		 * Object orgFieldValue = orgField.getValue();
		 * 
		 * if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
		 * OK=true; } else { OK=false; }
		 */
		confirmPanel.setEnabled("Ok", OK);
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */

	public void lockUI() {
		Clients.showBusy("Processing..."); // , true); //18-11-2020
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null); // , false); //18-11-2020
	} // unlockUI

	/*
	 * @date
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 * @date
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * 
	 * Print the shipments
	 */

}