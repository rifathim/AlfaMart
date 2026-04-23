package org.sysnova.hr.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_HR_Attendance;
import org.sysnova.hr.model.X_HR_HOSwSummery;
import org.sysnova.hr.model.X_T_HR_Shift;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Timebox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.util.Callback;

public class WHRAttendanceSelf extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WHRAttendanceSelf.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Label orgLabel = new Label();
	private Label EmpLabel = new Label();
	private Label DateLabel = new Label();
	private Label DateLabel1 = new Label();
	private Label LeaveLabel = new Label();
	Panel parameterPanel = new Panel();
	private WSearchEditor empSearch = null;

	Row productColRow = null;
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Rows rows = null;
	Row row1 = null;
	Caption title1 = new Caption("Employee Attendance");

	private Textbox desig;
	private Textbox dept;
	private Textbox org;
	private Textbox ID;
	private Textbox remarks;
	private int HR_Employee_ID = 0;
	private int AD_Org_ID = 0;
	private int AD_Client_ID = 0;
	private String graceTime = "0015";
	private String graceoutTime = "0015";
	int totalWorkingHrs = 8;

	private Label desigLabel = new Label();
	private Label deptLabel = new Label();
	private Label DOJLabel = new Label();
	private Label IDLabel = new Label();
	WDateEditor DOJ = new WDateEditor();

	WDateEditor EDate = new WDateEditor();
	WDateEditor EDate1 = new WDateEditor();
	Timestamp DateOfJ = null;
	Date CDate;
	Date ToDate1;

	String EmpValue = null;
	Timebox dateTimeField = new Timebox();
	Timebox dateTimeField1 = new Timebox();
	Panel EmpListPanel = new Panel();
	boolean isAtLeastOneSelected = false;
	Integer mintime = 0;
	Integer maxtime = 0;
	String time11 = null;
	String time12 = null;
	Trx trx = null;
	private String info = "";
	Timestamp dminentry = null;

	boolean IsCommit = false;

	private VerticalBox selectionPanel = new VerticalBox();
	int login_user_ID = 0;

	// =========ayesha@05mar2025@ for roster in manual attendence
	WDateEditor REDate = new WDateEditor();
	Row rrow1 = null;
	// ========= end ayesha@05mar2025@ for roster in manual attendence
	//
	Checkbox inCb = new Checkbox();
	Checkbox outCb = new Checkbox();
	Checkbox bothCb = new Checkbox();

	Timestamp oldMinEntry = null;
	Timestamp oldMaxEntry = null;

	String oldtime11 = null;
	String oldtime12 = null;

	private WSearchEditor sup_bpartnerSearch = null;
	int supervisor_ID = 0;
	int supervisorBP_ID = 0;

	//
	public WHRAttendanceSelf() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		confirmPanel = new ConfirmPanel(true);
		try {
			dynParameter();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
		// Top Selection Panel
		createSelectionPanel();
		// Center
		createMainPanel();

		if (HR_Employee_ID > 0) {
			updateEmployeeData();
		}
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	private void updateEmployeeData() {
		empSearch.setValue(HR_Employee_ID);
		getinfo(HR_Employee_ID);
		// =========ayesha@05mar2025@ for roster in manual attendence
		REDate.setValue(null);
		REDate.setVisible(true);
		rrow1.setVisible(false);
		// end //=========ayesha@05mar2025@ for roster in manual attendence

		if (CDate != null) {
			GetPresentInfo(HR_Employee_ID, CDate);
		}

	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == dateTimeField) {
			System.out.println("dateTimeField");
			System.out.println(dateTimeField.getValue());
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time11 = sdf.format(dateTimeField.getValue());
		} else if (source instanceof Checkbox) {
			cmd_selection(source);
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (source == dateTimeField1) {
			System.out.println("dateTimeField1");
			System.out.println(dateTimeField1.getValue());
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time12 = sdf.format(dateTimeField1.getValue());
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	private void cmd_selection(Object source) {
		if (source == inCb) {
			//
			if (isSelectionSelected(inCb)) {
				dateTimeField.setDisabled(false);
			} else {
				dateTimeField.setDisabled(true);
			}

			outCb.setSelected(false);
			bothCb.setSelected(false);
			dateTimeField1.setDisabled(true);
			//
		} else if (source == outCb) {
			//
			if (isSelectionSelected(outCb)) {
				dateTimeField1.setDisabled(false);
			} else {
				dateTimeField1.setDisabled(true);
			}

			inCb.setSelected(false);
			bothCb.setSelected(false);
			dateTimeField.setDisabled(true);
			//
		} else if (source == bothCb) {
			//
			if (isSelectionSelected(bothCb)) {
				dateTimeField1.setDisabled(false);
				dateTimeField.setDisabled(false);
			} else {
				dateTimeField1.setDisabled(true);
				dateTimeField.setDisabled(true);
			}

			inCb.setSelected(false);
			outCb.setSelected(false);
			//
		}

	}

	public void valueChange(ValueChangeEvent e) {
		Date Days;
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::" + name);

		if (((String) name).equals("HR_Employee_ID")) {

		} else if (((String) name).equals("Date")) {
			CDate = (Date) value;
			if (value != null) {
				GetPresentInfo(HR_Employee_ID, CDate);
			}
			if (ToDate1 != null && CDate != null) {
				GetPresentInfo1(HR_Employee_ID, CDate, ToDate1);
			}
		} else if (((String) name).equals("Date1")) {
			ToDate1 = (Date) value;
			if (ToDate1 != null && CDate != null) {
				GetPresentInfo1(HR_Employee_ID, CDate, ToDate1);
			}
		}

		// ============================
		if (dateTimeField.getValue() != null && dateTimeField1.getValue() != null && CDate != null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			oldtime11 = dateFormat.format(dateTimeField.getValue());
			oldtime12 = dateFormat.format(dateTimeField1.getValue());
			//
			java.sql.Date cdate1 = new java.sql.Date(CDate.getTime());
			java.sql.Date DateTo1 = null;
			Date DateTo = (Date) EDate1.getValue();
			if (DateTo != null) {
				DateTo1 = new java.sql.Date(DateTo.getTime());
			}
			String sminentry = cdate1.toString() + " " + oldtime11;
			;
			String smaxentry = cdate1.toString() + " " + oldtime12;
			//
			oldMinEntry = Timestamp.valueOf(sminentry);
			oldMaxEntry = Timestamp.valueOf(smaxentry);
		}
		// ==============================
	}

	private void dynParameter() throws Exception {
		login_user_ID = Env.getAD_User_ID(Env.getCtx());
		Properties ctx = Env.getCtx();
		GeneralQueryCode gq = new GeneralQueryCode();

		// /added by shyamal: payroll Employee column of Employee table
		String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID = DB.getSQLValue(get_TrxName(), sqlcol);
		// end shyamal

		int AD_Column_ID = columnID; // /1000255; // C_BPartner.C_BPartner_ID
		MLookup lookupEmp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		empSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupEmp);
		empSearch.addValueChangeListener(this);

		AD_Column_ID = gq.getColumnID("C_BPartner", "C_BPartner_ID");
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		sup_bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		sup_bpartnerSearch.addValueChangeListener(this);

		// EDate1 = new WDateEditor("Date1", "Date1", true, false, true);
		EDate1 = new WDateEditor("Date1", false, false, true, "Date From");

		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		if (login_user_ID > 0) {
			MUser user = new MUser(Env.getCtx(), login_user_ID, null);
			String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + user.getC_BPartner_ID()
					+ " and isactive ='Y' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
			//

		}
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setText("Organization");
		EmpLabel.setValue("Employee");

		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		row1.appendCellChild(EmpLabel, 1);
		EmpLabel.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(empSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(empSearch.getComponent(), "100%");
		empSearch.setReadWrite(false);

		row1.appendCellChild(orgLabel, 1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org, 2);
		ZKUpdateUtil.setWidth(org, "100%");
		orgLabel.setStyle("font-weight:bold;color: #1C69A8;");

		row1.appendCellChild(new Label(), 2);

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);
		desigLabel.setValue("Designation");
		desig = new Textbox();
		desig.setValue("");
		desig.setReadonly(true);
		row1.appendCellChild(desigLabel, 1);
		row1.appendCellChild(desig, 2);
		ZKUpdateUtil.setWidth(desig, "100%");
		desigLabel.setStyle("font-weight:bold;color: #1C69A8;");

		deptLabel.setValue("Dept");
		dept = new Textbox();
		dept.setValue("");
		dept.setReadonly(true);
		row1.appendCellChild(deptLabel, 1);
		row1.appendCellChild(dept, 2);
		ZKUpdateUtil.setWidth(dept, "100%");
		deptLabel.setStyle("font-weight:bold;color: #1C69A8;");

		row1.appendCellChild(new Label(), 2);

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		DOJLabel.setValue("DOJ");
		row1.appendCellChild(DOJLabel, 1);
		DOJ.setReadWrite(false);
		row1.appendCellChild(DOJ.getComponent(), 2);
		DOJLabel.setStyle("font-weight:bold;color: #1C69A8;");

		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel, 1);
		row1.appendCellChild(ID, 2);
		IDLabel.setStyle("font-weight:bold;color: #1C69A8;");
		ZKUpdateUtil.setWidth(ID, "100%");

		row1.appendCellChild(new Label(), 2);

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		DateLabel.setValue("From Date");
		row1.appendCellChild(DateLabel, 1);
		EDate.setReadWrite(false);
		row1.appendCellChild(EDate.getComponent(), 2);
		EDate.addValueChangeListener(this);
		DateLabel.setStyle("font-weight:bold;color: #1C69A8;");

		DateLabel1.setValue("To Date");
		row1.appendCellChild(DateLabel1, 1);
		// EDate1.setReadWrite(false);
		EDate1.setVisible(false);
		row1.appendCellChild(EDate1.getComponent(), 2);
		EDate1.addValueChangeListener(this);
		DateLabel1.setStyle("font-weight:bold;color: #1C69A8;");

		// =========ayesha@05mar2025@ for roster in manual attendence
		rrow1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		Label t = new Label("Roster End Date");
		t.setStyle("font-weight:bold;color: #1C69A8;");
		rrow1.appendCellChild(t, 1);
		REDate.setVisible(false);
		rrow1.appendCellChild(REDate.getComponent(), 2);
		REDate.addValueChangeListener(this);
		rrow1.setVisible(false);
		// end

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		t = new Label("In Time");
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(t, 1);

		String t11 = "2013-05-28 10:00:0.0";
		Timestamp ts = Timestamp.valueOf(t11);
		dateTimeField = new Timebox();
		dateTimeField.setValue(ts);
		// dateTimeField.setStyle("font-weight:bold");
		row1.appendCellChild(dateTimeField, 2);
		dateTimeField.setVisible(false);
		dateTimeField.addEventListener(Events.ON_CHANGE, this);
		ZKUpdateUtil.setWidth(dateTimeField, "50%");

		dateTimeField.setDisabled(true);

		t = new Label("Exit Time");
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(t, 1);

		String t1 = "2013-05-28 18:00:0.0";
		Timestamp ts1 = Timestamp.valueOf(t1);
		dateTimeField1 = new Timebox();
		// dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setValue(ts1);
		// dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setVisible(false);
		dateTimeField1.addEventListener(Events.ON_CHANGE, this);
		row1.appendCellChild(dateTimeField1, 2);
		ZKUpdateUtil.setWidth(dateTimeField1, "50%");

		dateTimeField1.setDisabled(true);

		row1.appendCellChild(new Label(), 2);

		row1 = rows.newRow();
		row1.appendCellChild(new Label(), 3);

		row1.appendCellChild(inCb, 2);
		inCb.setLabel("Change In-Time");
		row1.appendCellChild(outCb, 2);
		outCb.setLabel("Change Out-Time");
		row1.appendCellChild(bothCb, 2);
		bothCb.setLabel("Change In & Out Time");

		inCb.setStyle("font-weight:bold;color: green;");
		outCb.setStyle("font-weight:bold;color: green;");
		bothCb.setStyle("font-weight:bold;color: green;");

		inCb.addActionListener(this);
		outCb.addActionListener(this);
		bothCb.addActionListener(this);

		inCb.setEnabled(false);
		outCb.setEnabled(false);
		bothCb.setEnabled(false);

		//
		row1 = rows.newRow();
		row1.appendCellChild(new Label(), 2);
		//
		t = new Label("Supervisor");
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(sup_bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(sup_bpartnerSearch.getComponent(), "100%");
		sup_bpartnerSearch.setReadWrite(false);

		row1.appendCellChild(new Label(), 3);
		//

		row1 = rows.newRow();
		row1.appendCellChild(new Label(), 2);

		t = new Label("Reason*");
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(t, 1);
		remarks = new Textbox();
		remarks.setValue("");
		row1.appendCellChild(remarks, 5);
		ZKUpdateUtil.setWidth(remarks, "100%");

		row1.appendCellChild(new Label(), 2);

		row1.appendCellChild(new Label(), 2);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		grpSelectProd.getChildren().clear();

	} // createMainPanel

	private void getinfo(Integer empid) {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		sql = new StringBuffer("");

		sql.append("Select  dept.name as dept,org.name as org,emp.startdate as doj,"
				+ " job.name as desig,emp.value as id,emp.ad_org_id" + " , (select \n"
				+ "  		coalesce((select ad_user_ID from ad_user au where au.c_bpartner_id =   sup.c_bpartnersr_id and au.isactive ='Y' \n"
				+ "  		fetch first row only),0)||'_'|| sup.c_bpartnersr_id   \n" + "  	from \n"
				+ "  		T_HR_LeaveSupervisor sup \n"
				+ "  		join c_bpartner bp on (bp.c_bpartner_ID = sup.c_bpartnersr_id) \n"
				+ "	where sup.C_Bpartner_ID = emp.c_bpartner_ID and sup.datefinish is null \n"
				+ "	order by datestart desc\n" + "	fetch first row only) supervisorID " + " from  hr_employee as emp "
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)" + " where  emp.hr_employee_id = "
				+ empid + " and emp.isactive = 'Y'" + " ");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				org.setValue(rs.getString(2));
				dept.setValue(rs.getString(1));
				DOJ.setValue(rs.getTimestamp(3));
				desig.setValue(rs.getString(4));
				ID.setValue(rs.getString(5));
				DateOfJ = rs.getTimestamp(3);
				AD_Org_ID = rs.getInt(6);
				EDate.setReadWrite(true);
				//
				if (rs.getString(7) != null) {
					supervisor_ID = Integer.valueOf((rs.getString(7).split("_"))[0]);
					supervisorBP_ID = Integer.valueOf((rs.getString(7).split("_"))[1]);
				}
				sup_bpartnerSearch.setValue(supervisorBP_ID);
				//
			} else {
				FDialog.error(m_WindowNo, form, "Warning", "No Employee Found");
				return;
			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

	}

//=========ayesha@05mar2025@ for roster in manual attendence 
	boolean rosterexist = false;
	int sftTime = 0;

//end //=========ayesha@05mar2025@ for roster in manual attendence 
	private void GetPresentInfo(int HR_Employee_ID, Date CheckDate) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs = null;
		ResultSet rs1 = null;
		ResultSet rs2 = null;
		String name = getDayName(CDate, Locale.US);
		Boolean present = false;
		Boolean tour = false;
		Time intime = null;
		Time outtime = null;
		Boolean value_exist = false;

		sql.append("Select value from HR_Employee where HR_Employee_ID = " + HR_Employee_ID);
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				EmpValue = rs.getString(1);
			}

			if (rs != null)
				rs.close();
			pstmt.close();

		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

		if (EmpValue != null) {

			// =========ayesha@05mar2025@ for roster in manual attendence
			rosterexist = false;
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			String date = sdf1.format(CheckDate);
			rosterexist = rosterExist(EmpValue, date);
			// end

			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '" + EmpValue + "' " + " and '" + CheckDate);
			if (rosterexist) { // =========ayesha@05mar2025@ for roster in manual attendence
				sql.append("' between trunc(minentry) and trunc(minentry) and (late not like '%L%') ");
			} else {
				sql.append("' between trunc(minentry) and trunc(maxentry) and (late not like '%L%') ");
			}
			sql.append("");
			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs1 = pstmt.executeQuery();
				if (rs1 != null) {
					while (rs1.next()) {
						value_exist = true;

						String status = rs1.getString(1);

						if (status.equalsIgnoreCase("Yes") || status.equalsIgnoreCase("No")) {

							present = true;
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							EDate1.setVisible(false);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append(
									"select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks"
											+ " , maxentry " // =========ayesha@05mar2025@ for roster in manual
																// attendence
											+ " from HR_HOSwSummery where work_no = '" + EmpValue + "' " + " and '"
											+ CheckDate);
							if (rosterexist) { // =========ayesha@05mar2025@ for roster in manual attendence
								sql.append("' between trunc(minentry) and trunc(minentry) ");
							} else {
								sql.append("' between trunc(minentry) and trunc(maxentry) ");
							}
							sql.append(" and (late like '%Yes%' or late like '%No%')");

							System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									// EDate.setValue(rs2.getDate(1));
									intime = rs2.getTime(3);
									outtime = rs2.getTime(4);
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									 
									// =========ayesha@05mar2025@ for roster in manual attendence
									if (rosterexist) {
										REDate.setValue(rs2.getTimestamp(6));
										REDate.setVisible(true);
										rrow1.setVisible(true);
									}
									// ========= end ayesha@05mar2025@ for roster in manual attendence

									enableCheckBox(true);
								}
								pstmt1.close();
								rs2.close();
							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
							return;
						}

						else if (status.contains("Tour")) {
							EDate1.setReadWrite(false);
							EDate.setReadWrite(false);
							confirmPanel.setEnabled("Ok", true);
							EDate1.setVisible(true);
							PreparedStatement pstmt2 = null;
							sql = new StringBuffer("");
							sql.append(
									"select trunc(maxentry) as maxentry,trunc(minentry) as minentry,remarks,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime "
											+ " from hr_hoswsummery where" + " '" + CheckDate
											+ "' between trunc(minentry) and trunc(maxentry)" + " and work_no = '"
											+ EmpValue + "' and late like '%Tour%'"); // and late // like // '%Tour%' //
																						// added by // shyamal
							System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
							try {
								pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
								ResultSet rs3 = pstmt2.executeQuery();
								if (rs3.next()) {
									EDate1.setValue(rs3.getTimestamp(1));
									 
									// /added by shyamal: if start and end date is same then enable time field
									// otherwise
									// not
									if (CheckDate.compareTo((rs3.getDate(2))) == 0) {
										dateTimeField.setVisible(true);
										dateTimeField1.setVisible(true);
										dateTimeField.setValue(rs3.getTime(4));
										dateTimeField1.setValue(rs3.getTime(5));
									} else {
										dateTimeField.setVisible(false);
										dateTimeField1.setVisible(false);
									}
									// end

									enableCheckBox(true);
								}
								rs3.close();
								pstmt2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
							return;

						} else {
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append(
									"select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks, "
											+ " substring((cast(maxentry as time)-cast(minentry as time))::varchar,1,2)::int "
											+ " from HR_HOSwSummery where work_no = '" + EmpValue + "' " + " and '"
											+ CheckDate + "' between trunc(minentry) and trunc(maxentry)");
							System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									// EDate.setValue(rs2.getDate(1));
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									 
									enableCheckBox(true);

								}
								pstmt1.close();
								rs2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
						}
					}
				}
				if (value_exist == false) {
					enableCheckBox(false);
					dateTimeField.setValue(null);
					dateTimeField1.setValue(null);
					FDialog.error(m_WindowNo, form, "Warning", "No Attendence Record Found");
					return;
				}

			} catch (SQLException e) {

				log.log(Level.SEVERE, "", e);
			}
		}
	}

	private void enableCheckBox(boolean b) {
		inCb.setEnabled(b);
		outCb.setEnabled(b);
		bothCb.setEnabled(b);

	}

	private void GetPresentInfo1(int HR_Employee_ID, Date FromDate, Date ToDate) {
		// added by shyamal 25-06-14: If tour start and end date is same then
		// there is a option to set time either 0.5 or full day tour
		if (FromDate.compareTo(ToDate) == 0) {
			dateTimeField.setVisible(true);
			dateTimeField1.setVisible(true);
		} else {
			dateTimeField.setVisible(false);
			dateTimeField1.setVisible(false);
		}
		// end

		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ResultSet rs1 = null;

		sql.append("Select value from HR_Employee where HR_Employee_ID = " + HR_Employee_ID);
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				EmpValue = rs.getString(1);
			}
			if (rs != null)
				rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, "", e);
		}

		if (EmpValue != null) {
			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '" + EmpValue + "' "
					+ " and trunc(minentry)  between '" + FromDate + "' and '" + ToDate + "'");
			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs1 = pstmt.executeQuery();
				if (rs1.next()) {
					String status = rs1.getString(1);
					if (status.equalsIgnoreCase("Yes") || status.equalsIgnoreCase("No")) {
					} else if (status.contains("LV") || status.contains("MAL")) {
						FDialog.error(m_WindowNo, form, "Warning", "Employee Is In Leave");
						return;
					} else if (status.contains("Tour")) {
					} else {
						FDialog.error(m_WindowNo, form, "Warning", "Employee Is Already Present");
						return;
					}
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, "", e);
			}
		}
	}

	private void addDisplay() {

		productRow = productRows.newRow();

		String t = "2013-05-28 09:00:0.0";
		Timestamp ts = Timestamp.valueOf(t);
		dateTimeField = new Timebox();
		dateTimeField.setValue(ts);
		dateTimeField.setStyle("font-weight:bold");
		productRow.appendCellChild(dateTimeField, 1);
		dateTimeField.setReadonly(false);
		dateTimeField.addEventListener(Events.ON_CHANGE, this);

		String t1 = "2013-05-28 05:00:0.0";
		Timestamp ts1 = Timestamp.valueOf(t1);
		dateTimeField1 = new Timebox();
		dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setValue(ts1);
		dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setReadonly(false);
		dateTimeField1.addEventListener(Events.ON_CHANGE, this);
		productRow.appendCellChild(dateTimeField1, 1);

		confirmPanel.setEnabled("Ok", true);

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
	}

	private void isCheck() {
		/*
		 * by ayesha salary processed checking @by ayesha @18jun2023
		 */
		// ================= processed date checking
		PreparedStatement pstmt = null;
		Timestamp datefrom = (Timestamp) EDate.getValue();
		String sql1 = "select * from hr_attendance where hr_period_id in " + "(select hr_period_id from hr_period "
				+ "where ad_client_id = '" + Env.getAD_Client_ID(Env.getCtx()) + "' and '" + datefrom
				+ "' between startdate and enddate " + " and (periodno between 1 and 12) " + ")"
				+ " and processed='Y' and hr_employee_id='" + HR_Employee_ID + "' ";
		System.out.println("sql ::: " + sql1);
		try {
			pstmt = DB.prepareStatement(sql1, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				FDialog.error(m_WindowNo, form, "Error", "Salary Processed!!! Can not apply for previous month.");
				return;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
			FDialog.error(m_WindowNo, form, "Error", "" + e.getMessage());
			return;
		}
		// end

		java.sql.Date cdate1 = new java.sql.Date(CDate.getTime());

		PreparedStatement stmt = null;
		ResultSet rset = null;
		String sqld = null;
		sqld = "Select HR_HOSwSummery_id FROM HR_HOSwSummery where work_no= '" + EmpValue + "'"
				+ "  and trunc(minentry) = '" + cdate1 + "'"
				+ "  and late  not like '%LV%' and  late not like '%MAL%' and late not like '%OL%' and late not like '%Tour%'";

		stmt = null;
		int HR_HOSwSummery_id = 0;
		boolean rsDelete = true;
		try {
			rset = null;
			stmt = null;
			stmt = DB.prepareStatement(sqld, get_TrxName());
			rset = stmt.executeQuery();
			if (rset.next()) {
				HR_HOSwSummery_id = rset.getInt(1);
			}
			rset.close();
			stmt.close();
		} catch (SQLException e1) {
			FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
			return;
		}

		if (HR_HOSwSummery_id <= 0) {
			FDialog.error(m_WindowNo, form, "Message", "No attendence found.");
			return;
		} else {
			//
			X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_id, get_TrxName());
			if (hosw.getSupervisor_ID() > 0) {
				FDialog.error(m_WindowNo, form, "Message", "Record already processed for approval once.");
				return;
			}
			//
		}

		if (!inCb.isSelected() && !outCb.isSelected() && !bothCb.isSelected()) {
			FDialog.error(m_WindowNo, form, "Error", "Select at least one Change option ");
			return;
		}
		//
		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		if (dateTimeField.getValue() != null)
			time11 = dateFormat.format(dateTimeField.getValue());
		if (dateTimeField1.getValue() != null)
			time12 = dateFormat.format(dateTimeField1.getValue());

		if (inCb.isSelected()) {
			if (oldtime11.equals(time11)) {
				FDialog.error(m_WindowNo, form, "Error", "In Time not changed, same as old value.");
				return;
			}
		}
		if (outCb.isSelected()) {
			if (oldtime12.equals(time12)) {
				FDialog.error(m_WindowNo, form, "Error", "Out Time not changed, same as old value.");
				return;
			}
		}
		if (bothCb.isSelected()) {
			if (oldtime11.equals(time11)) {
				FDialog.error(m_WindowNo, form, "Error", "In Time not changed, same as old value.");
				return;
			}
			if (oldtime12.equals(time12)) {
				FDialog.error(m_WindowNo, form, "Error", "Out Time not changed, same as old value.");
				return;
			}
		}
		//
		if (time11 != null && time12 != null) {
			cdate1 = new java.sql.Date(CDate.getTime());
			System.out.println(cdate1);

			String sminentry = cdate1.toString() + " " + time11;
			String smaxentry = cdate1.toString() + " " + time12;

			Timestamp minentry = Timestamp.valueOf(sminentry);
			Timestamp maxentry = Timestamp.valueOf(smaxentry);

			if (minentry.after(maxentry)) {
				FDialog.error(m_WindowNo, form, "Error", "In time & Out Time not correct.");
				return;
			}
		}
		//
		if (dateTimeField.getValue() != null && dateTimeField1.getValue() != null) {

		} else {
			FDialog.error(m_WindowNo, form, "Error", "In & Out time missing.");
			return;
		}
		//
		if (supervisor_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Supervisor not found.");
			return;
		}

		String remark = remarks.getValue();
		if (remark == null || remark.isEmpty()) {
			FDialog.error(m_WindowNo, form, "Error", "Reason not found.");
			return;
		}

		//
		try {
			FDialog.ask(m_WindowNo, form, "", "Do you want to save ?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							// TODO: handle exception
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
		IsCommit = true;
		String Des = null;
		StringBuffer sql = new StringBuffer("");
		String name = getDayName(CDate, Locale.US);
		System.out.println(name);
		String sminentry = null;
		String smaxentry = null;
		String smaxentryWithTime = null;
		java.sql.Date DateTo1 = null;
		PreparedStatement stmt = null;
		ResultSet rset = null;
		BigDecimal point = Env.ZERO;
		System.out.println(dateTimeField.getValue());
		String remark = null;
		Timestamp minentry = null;
		Timestamp maxentry = null;
		java.sql.Date cdate1 = null;

		remark = remarks.getValue();

		if (time11 == null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			time11 = dateFormat.format(dateTimeField.getValue());
		}

		if (time12 == null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			time12 = dateFormat.format(dateTimeField1.getValue());
		}

		cdate1 = new java.sql.Date(CDate.getTime());
		System.out.println(cdate1);

		Date DateTo = (Date) EDate1.getValue();
		if (DateTo != null) {
			DateTo1 = new java.sql.Date(DateTo.getTime());
		}

		sminentry = cdate1.toString() + " " + time11;
		smaxentry = cdate1.toString() + " " + time12;

		minentry = Timestamp.valueOf(sminentry);
		maxentry = Timestamp.valueOf(smaxentry);

		try {
			StringBuffer sql11 = new StringBuffer("");
			String info = "";
			//
			trx = null;
			trx = Trx.get(Trx.createTrxName("WHAttend"), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Order Not Save");
				return;
			}
			//
			if (trx.isActive()) {

				// =========ayesha@05mar2025@ for roster in manual attendence
				if (rosterexist && REDate.getValue() != null) {
					DateTo = (Date) REDate.getValue();
					java.sql.Date cdate = new java.sql.Date(DateTo.getTime());
					smaxentry = cdate.toString() + " " + time12;
					maxentry = Timestamp.valueOf(smaxentry);
				}
				// ========= end ayesha@05mar2025@ for roster in manual attendence

				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
				StringTokenizer strt = new StringTokenizer(formatter.format(minentry), " ");
				while (strt.hasMoreTokens()) {
					String date11 = strt.nextToken();
					time11 = strt.nextToken();
					mintime = Integer.parseInt(time11);
					System.out.println("mintime" + mintime);

				}
				StringTokenizer end = new StringTokenizer(formatter.format(maxentry), " ");
				while (end.hasMoreTokens()) {
					String date12 = end.nextToken();
					time12 = end.nextToken();
					maxtime = Integer.parseInt(time12);
					System.out.println("maxtime" + maxtime);

				}

				Calendar calendar = Calendar.getInstance();
				calendar.setTime(minentry);
				System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
				Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
				System.out.println("day ok wk" + day_of_wk);
				// /////////////////////For 1st & 2nd half
				// Leave////////////////////////
				String sqld1 = "select description from hr_history where cast(servicedate as date) = '" + cdate1
						+ "' and leavetaken = .5 and processed = 'Y' and description is not null"
						+ " AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' )  and hr_employee_id=(select hr_employee_id from hr_employee where value='"
						+ EmpValue + "')"; // hr_employee_id added by
											// shyamal
				try {
					stmt = null;
					rset = null;
					stmt = DB.prepareStatement(sqld1, get_TrxName());
					rset = stmt.executeQuery();
					while (rset.next()) {
						String description = rset.getString(1);
						if (description != null) {
							if (description.startsWith("1")) {
								day_of_wk = 7;
							}
							if (description.startsWith("2")) {
								day_of_wk = 1;
							}
						}
					}
					rset.next();
					stmt.close();
					rset.close();
				} catch (SQLException e1) {
					log.log(Level.SEVERE, "", e1);
					if (rset != null)
						rset.close();
					if (stmt != null)
						stmt.close();
				}

				String entryTime = mintime.toString();
				String entryTime1 = entryTime.substring(0, entryTime.length() - 2);

				String entryMin1 = entryTime.substring(0, 4);
				String testentrymin1 = entryTime1.substring(entryTime1.length() - 2);
				Integer inmin1 = Integer.parseInt(testentrymin1);

				String outTime = maxtime.toString();
				String outTime1 = outTime.substring(0, outTime.length() - 2);

				String testoutmin1 = outTime1.substring(outTime1.length() - 2);
				Integer outmin1 = Integer.parseInt(testoutmin1);

				Integer actualEntryTime = Integer.parseInt(entryTime1);
				Integer actualOutTime = Integer.parseInt(outTime1);

				Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);

				if ((day_of_wk != 6) && (((day_of_wk == 7 && week_of_mnt == 1) || (day_of_wk == 7 && week_of_mnt == 3))
						|| (day_of_wk == 1 || day_of_wk == 2 || day_of_wk == 3 || day_of_wk == 4 || day_of_wk == 5))) {

					Des = "No";

					// ///roster duty///
					int sftTime = 0;

					SimpleDateFormat sdfRost = new SimpleDateFormat("yyyy-MM-dd");
					String dateRost = sdfRost.format(minentry);

					rosterDetails(EmpValue, dateRost);

					if (shiftStartTime != null) {

						String date1 = dateRost.concat(" 01:01:01");
						String date2 = dateRost.concat(" 23:59:59");

						String startDate = dateRost.concat(" " + shiftStartTime);
						String endDate = dateRost.concat(" " + shiftEndTime);
						SimpleDateFormat shiftdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

						java.util.Date startDate1 = shiftdf.parse(startDate);
						java.util.Date endDate1 = shiftdf.parse(endDate);

						Timestamp shiftStartDate = Timestamp.valueOf(shiftdf.format(startDate1));
						Timestamp shiftEndDate = Timestamp.valueOf(shiftdf.format(endDate1));

						long l1 = shiftStartDate.getTime() - (3600000); // 1 hour 3600000 ms (in time)
						long l2 = shiftStartDate.getTime() + (46800000); // 13 hours 46800000 ms // 11 hour 39600000
																			// ms (out time) @24oct2024@ayesha@

						Timestamp shiftStartDate1 = new Timestamp(l1);
						Timestamp shiftEndDate1 = new Timestamp(l2);

						date1 = shiftdf.format(shiftStartDate1);
						date2 = shiftdf.format(shiftEndDate1);

						SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
						String sftStartTime = sftTF.format(shiftStartDate);

						sftTime = Integer.parseInt(sftStartTime);
					}
					// }

					SimpleDateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd HHmmss");
					String dt2 = formatter.format(minentry);
					StringTokenizer strt1 = new StringTokenizer(dt2, " ");
					while (strt1.hasMoreTokens()) {
						String date11 = strt1.nextToken();
						time11 = strt1.nextToken();

					}
					Integer j = Integer.parseInt(time11);
					if (shiftStartTime != null) {
						if ((j > sftTime)) {
							Des = "Yes";

						} else {
							Des = "No";
						}
					} // / end
						// end roster
				} else {
					Des = "No";
				}

				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); // ayesha@for roster from getAttendence

				PreparedStatement pstmt2 = null;

				rset = null;
				// /////////////////////////For
				// holiday/////////////////////////////
				// PreparedStatement pstmt2=null;
				sql = new StringBuffer("");
				sql.append(" select name as hday,date1,to_char(date1, 'day') as day" + " from c_nonbusinessday"
						+ " where (trunc(date1) between '" + cdate1 + "' and '" + cdate1 + "')");

				System.out.println("Holiday Count:" + sql);
				try {
					pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
					rset = pstmt2.executeQuery();
					if (rset.next()) {
						// =========by ayesha @22Nov2023@ for roster
						if (rosterexist) {
							if (minentry.getDay() != maxentry.getDay()) {

								System.out.println(minentry);
								String mindateOnly = sdf.format(minentry);
								mindateOnly = mindateOnly.concat(" 23:59:59");
								java.sql.Timestamp minentry_ts = Timestamp.valueOf(mindateOnly);

								System.out.println("\n minentry_ts.getHours(): " + minentry_ts.getHours());
								System.out.println("\n minentry.getHours(): " + minentry.getHours());

								long timeDifference = minentry_ts.getHours() - minentry.getHours();
								timeDifference = timeDifference + maxentry.getHours();
								Des = String.valueOf(timeDifference);

							} else {
								long timeDifference = maxentry.getHours() - minentry.getHours();
								Des = String.valueOf(timeDifference);
							}
						} else {
							// end
							long timeDifference = maxentry.getHours() - minentry.getHours();
							Des = String.valueOf(timeDifference);
						}
					}
					rset.close();
					pstmt2.close();
				} catch (SQLException e1) {
					log.log(Level.SEVERE, "", e1);
					if (rset != null)
						rset.close();
					if (pstmt2 != null)
						pstmt2.close();
				}

				if (name.compareTo("Friday") == 0
						|| ((day_of_wk == 7 && week_of_mnt != 1) && (day_of_wk == 7 && week_of_mnt != 3))) {
					long timeDifference = maxentry.getHours() - minentry.getHours();
					Des = String.valueOf(timeDifference);
					// Des = "No";
				}

				// /// shyamal on 14-07-14
				String RecordType = "M";
				String DeptType = "";
				String sqlRecordType = "select count(card_no) from hr_hoswsummery where work_no='" + EmpValue
						+ "' and trunc(minentry) = '" + cdate1 + "' and (card_no='S' or card_no='U')";
				int RecordTypeCnt = DB.getSQLValue(get_TrxName(), sqlRecordType);
				if (RecordTypeCnt > 0)
					RecordType = "U";

				String sqlDept = "select dept from hr_hoswsummery where work_no='" + EmpValue
						+ "' and trunc(minentry) = '" + cdate1 + "' and (card_no='S' or card_no='U')";
				String Dept = DB.getSQLValueString(get_TrxName(), sqlDept);
				if (Dept != null || !DeptType.equals(""))
					DeptType = Dept;

				String sqld = null;
				sqld = "Select HR_HOSwSummery_id FROM HR_HOSwSummery where work_no= '" + EmpValue + "'"
						+ "  and trunc(minentry) = '" + cdate1 + "'"
						+ "  and late  not like '%LV%' and  late not like '%MAL%' and late not like '%OL%' and late not like '%Tour%'";

				stmt = null;
				int HR_HOSwSummery_id = 0;
				boolean rsDelete = true;
				try {
					rset = null;
					stmt = null;
					stmt = DB.prepareStatement(sqld, get_TrxName());
					rset = stmt.executeQuery();
					if (rset.next()) {
						HR_HOSwSummery_id = rset.getInt(1);
					}
					rset.close();
					stmt.close();

					if (HR_HOSwSummery_id > 0) {

						X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(), HR_HOSwSummery_id, get_TrxName());
						if (inCb.isSelected()) {
							//hosw.setMinEntry(minentry);
							hosw.setOldMinEntry(minentry);
						} else if (outCb.isSelected()) {
							//hosw.setMaxEntry(maxentry);
							hosw.setOldMaxEntry(maxentry);
						} else if (bothCb.isSelected()) {
							//hosw.setMinEntry(minentry);
							hosw.setOldMinEntry(minentry);
							//
							//hosw.setMaxEntry(maxentry);
							hosw.setOldMaxEntry(maxentry);
						}
						hosw.setReason(remark); // change time reason
						hosw.setSupervisor_ID(supervisor_ID);
						hosw.setIsSentForApproval(true);
						hosw.setDateFrom(new Timestamp(System.currentTimeMillis())); // approval sent time
						hosw.setPoint(point);
						hosw.setLate(Des);
						//
						if (!hosw.save()) {
							IsCommit = false;
							info = "Attendence record not updated.";
						}
						// =====================
					} else {
						IsCommit = false;
						info = "Attendence record not found.";
					}
					//
					if (IsCommit) {
						trx.commit();
						info = "Attendance Created AND Save Successfully";
						FDialog.info(m_WindowNo, form, "Message", info);
						SessionManager.getAppDesktop().closeActiveWindow();
					} else {
						System.out.println(":========Transaction rollbacking start=============");
						try {
							trx.rollback();
							info = info + "Transaction Rolled Back.Could not save.";
							FDialog.error(m_WindowNo, form, "Message", info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						} finally {
							if (trx != null) {
								trx.close();
								trx = null;
							}
						}
					}
				} catch (SQLException e1) {
					FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
					log.log(Level.SEVERE, "", e1);
				} finally {
					if (trx != null) {
						trx.close();
						trx = null;
					}
				}
			}
		} catch (Exception e) {
			try {
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info + e.getMessage());
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
				FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}

			time11 = null;
			time12 = null;
		}

	}

	public static final String getDayName(final Date minentry, final java.util.Locale locale) {
		SimpleDateFormat df = new SimpleDateFormat("EEEE", locale);
		return df.format(minentry);
	}

	// method added by shyamal
	private void tourOrPresent(int HR_Employee_ID, Date CheckDate, boolean isTour) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		ResultSet rs2 = null;
		Boolean present = false;
		Time intime = null;
		Time outtime = null;
		Boolean value_exist = false;

		String sqlTorP = "Select value from HR_Employee where HR_Employee_ID = " + HR_Employee_ID;
		String EmpValue = DB.getSQLValueString(get_TrxName(), sqlTorP, new Object[] {});

		String ext = "";
		if (isTour) {
			ext = " AND late like '%Tour%'";
		} else {
			ext = " AND (late like '%Yes%' or late like '%No%'  OR late between '1' AND '8' )";
		}

		if (EmpValue != null) {

			// =========ayesha@05mar2025@ for roster in manual attendence
			rosterexist = false;
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			String date = sdf1.format(CheckDate);
			rosterexist = rosterExist(EmpValue, date);
			// end

			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '" + EmpValue + "' " + " and '" + CheckDate);
			if (rosterexist) { // =========ayesha@05mar2025@ for roster in manual attendence
				sql.append("' between trunc(minentry) and trunc(minentry) and (late not like '%L%') ");
			} else {
				sql.append("' between trunc(minentry) and trunc(maxentry) and (late not like '%L%') ");
			}
			sql.append(ext + "");

			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			try {
				rs1 = pstmt.executeQuery();
				if (rs1 != null) {
					while (rs1.next()) {
						value_exist = true;

						String status = rs1.getString(1);

						if (status.equalsIgnoreCase("Yes") || status.equalsIgnoreCase("No")) {

							present = true;
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							EDate1.setVisible(false);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append(
									"select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks"
											+ " from HR_HOSwSummery where work_no = '" + EmpValue + "' " + " and '"
											+ CheckDate);
							if (rosterexist) { // =========ayesha@05mar2025@ for roster in manual attendence
								sql.append("' between trunc(minentry) and trunc(minentry) ");
							} else {
								sql.append("' between trunc(minentry) and trunc(maxentry) ");
							}
							sql.append(" and late not like '%LV%' and late not like '%MAL%' and late not like '%OL%' "
									+ ext + "");
							System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(), get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									intime = rs2.getTime(3);
									outtime = rs2.getTime(4);
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									if (rs2.getString(5) != null)
										remarks.setValue(rs2.getString(5));

									// =========ayesha@05mar2025@ for roster in manual attendence
									if (rosterexist) {
										REDate.setValue(rs2.getTimestamp(6));
										REDate.setVisible(true);
										rrow1.setVisible(true);
									}
									// end //=========ayesha@05mar2025@ for roster in manual attendence
								}
								pstmt1.close();
								rs2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
						} else if (status.contains("Tour") || status.contains("8") || status.contains("7")
								|| status.contains("6")) {
							EDate1.setReadWrite(false);
							EDate.setReadWrite(false);
							confirmPanel.setEnabled("Ok", true);
							EDate1.setVisible(true);
							PreparedStatement pstmt2 = null;
							sql = new StringBuffer("");
							sql.append(
									"select trunc(maxentry) as maxentry,trunc(minentry) as minentry,remarks,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime "
											+ " from hr_hoswsummery where" + " '" + CheckDate
											+ "' between trunc(minentry) and trunc(maxentry)" + " and work_no = '"
											+ EmpValue + "' " + ext + " ");
							pstmt2 = DB.prepareStatement(sql.toString(), get_TrxName());
							try {
								ResultSet rs3 = pstmt2.executeQuery();
								if (rs3.next()) {
									EDate1.setValue(rs3.getTimestamp(1));
									if (rs3.getString(3) != null)
										remarks.setValue(rs3.getString(3));

									// /added by shyamal
									if (CheckDate.compareTo((rs3.getDate(2))) == 0) {
										dateTimeField.setVisible(true);
										dateTimeField1.setVisible(true);
										dateTimeField.setValue(rs3.getTime(4));
										dateTimeField1.setValue(rs3.getTime(5));
									} else {
										dateTimeField.setVisible(false);
										dateTimeField1.setVisible(false);
									}
									// end
								}
								rs3.close();
								pstmt2.close();
							} catch (SQLException e) {
								log.log(Level.SEVERE, "", e);
							}
						}
					}
				}

				if (value_exist == false) {
					// Emp shift entry
					MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());
					Timestamp empShiftDateFrom = null;
					Timestamp empShiftDateTo = null;

					if (emp.getT_HR_Shift_ID() > 0) {
						X_T_HR_Shift empShift = new X_T_HR_Shift(Env.getCtx(), emp.getT_HR_Shift_ID(), get_TrxName());
						empShiftDateFrom = empShift.getStartTime();
						empShiftDateTo = empShift.getEndTime();
					}

					dateTimeField.setValue(empShiftDateFrom);
					dateTimeField1.setValue(empShiftDateTo);
					//
					//
					dateTimeField.setVisible(true);
					dateTimeField1.setVisible(true);
					EDate1.setVisible(true);
					confirmPanel.setEnabled("Ok", true);

					// /added by shyamal
					if ((Date) (EDate1.getValue()) != null) {
						if (CheckDate.compareTo((Date) (EDate1.getValue())) == 0) {
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
						} else {
							dateTimeField.setVisible(false);
							dateTimeField1.setVisible(false);
						}
						// end
					}

					// =========ayesha@05mar2025@ for roster in manual attendence
					REDate.setValue(null);
					REDate.setVisible(true);
					rrow1.setVisible(false);
					sftTime = 0;

					if (rosterexist) {
						rosterDetails(EmpValue, date);

						if (shiftStartTime != null) {

							String startDate = date.concat(" " + shiftStartTime);
							String endDate = date.concat(" " + shiftEndTime);
							SimpleDateFormat shiftdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

							try {
								java.util.Date startDate1 = shiftdf.parse(startDate);
								java.util.Date endDate1 = shiftdf.parse(endDate);

								Timestamp shiftStartDate = Timestamp.valueOf(shiftdf.format(startDate1));
								Timestamp shiftEndDate = Timestamp.valueOf(shiftdf.format(endDate1));

								long l1 = shiftStartDate.getTime() - (3600000); // 1 hour 3600000 ms (in time)
								long l2 = shiftStartDate.getTime() + (46800000); // 13 hours 46800000 ms // 11 hour //
																					// 39600000 ms (out time) //
																					// @24oct2024@ayesha@

								Timestamp shiftStartDate1 = new Timestamp(l1);
								Timestamp shiftEndDate1 = new Timestamp(l2);

								SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
								String sftStartTime = sftTF.format(shiftStartDate);

								sftTime = Integer.parseInt(sftStartTime);

								if (shiftStartTime_t.after(shiftEndTime_t)) {
									dateTimeField.setValue(shiftStartTime_t);
									dateTimeField1.setValue(shiftEndTime_t);

									// EDate1 set next time
									Calendar calendar = Calendar.getInstance();
									calendar.setTime(CheckDate);
									calendar.add(Calendar.DATE, 1);
									Date tomorrow = calendar.getTime();
									Timestamp ts_next = new Timestamp(tomorrow.getTime());
									REDate.setValue(ts_next);
									REDate.setVisible(true);
									rrow1.setVisible(true);
								}
							} catch (ParseException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
						dateTimeField.setVisible(true);
						dateTimeField1.setVisible(true);
					}
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, "", e);
			}
		}
	}

	private boolean rosterExist(String empID, String date) {
		boolean roster = false;
		String sql = "select r.hr_employee_id from t_hr_roster r "
				+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)" + " where e.value='" + empID
				+ "' and trunc(date1)='" + date + "'";
		int Employee_ID = DB.getSQLValue(get_TrxName(), sql);
		if (Employee_ID > 0)
			roster = true;
		return roster;
	}

	static String shiftStartTime = null;
	static String shiftEndTime = null;
	static Time shiftStartTime_t = null;
	static Time shiftEndTime_t = null;

	private void rosterDetails(String empID, String date) {
		shiftStartTime = null;
		shiftEndTime = null;

		String sql = "select r.hr_employee_id,e.value as empid,r.t_hr_shift_id,s.name as shift,trim(s.value) as shiftvalue,"
				+ " date1::date as date1,starttime::time as sftstarttime,endtime::time as sftendtime"
				+ " from t_hr_roster r" + " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
				+ " join t_hr_shift s on(r.t_hr_shift_id=s.t_hr_shift_id)" + " where e.value='" + empID
				+ "' and trunc(date1)='" + date + "'"
				+ " and r.t_hr_shift_id not in(select t_hr_shift_id from t_hr_shift where trim(value)='W')";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();

			if (rs.next()) {
				shiftStartTime = rs.getString("sftstarttime");
				shiftEndTime = rs.getString("sftendtime");
				String shiftvalue = rs.getString("shiftvalue");
				String empid = rs.getString("empid");
				if (shiftvalue.equals("W")) {
					shiftStartTime = null;
					shiftEndTime = null;
				} else {
					shiftStartTime_t = rs.getTime("sftstarttime");
					shiftEndTime_t = rs.getTime("sftendtime");
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {

				log.log(Level.SEVERE, "", e);
			}
		}
	}

	/**
	 * Set Trx
	 *
	 * @param trxName transaction
	 */
	private String m_trxName = null;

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