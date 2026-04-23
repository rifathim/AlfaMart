package org.sysnova.hr.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTimeEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAssetAddition;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.sysnova.general.model.MAttachmentExt;
import org.sysnova.general.webui.apps.form.WAttachmentExt;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MLeaveApplication;
import org.sysnova.hr.model.X_T_HR_LeaveType;
   
public class WKFGLeaveApplicationForm extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Label employeeId = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpLeaveListDetSelectionPanel = new Groupbox();

	private VerticalBox selectionPanel = new VerticalBox();
	private VerticalBox selectionLeavePanel = new VerticalBox();
	private VerticalBox selectionLeaveListPanel = new VerticalBox();
	private VerticalBox selectionLeaveListDetPanel = new VerticalBox();

	Panel parameterPanel = new Panel();
	Panel parameterLeavePanel = new Panel();
	Panel parameterLeaveListPanel = new Panel();
	Panel parameterLeaveListDetPanel = new Panel();

	Label empLabel = new Label("Employee");
	private Textbox empField = new Textbox();

	Label supervisorLabel = new Label("Supervisor/Approver ");// Forward To");

	Label empIdLabel = new Label("Emp ID");
	private Label empIdField = new Label();

	Label desigLabel = new Label("Emp Designation");
	private Label desigField = new Label();

	Label deptLabel = new Label("Department ");
	private Label deptField = new Label();

	Label orgLabel = new Label("Org ");
	private Label orgField = new Label();

	Label leaveNatureLabel = new Label("Nature of Leave *");
	private Listbox leaveNatureField;
	private Listbox leaveNatureFromHourField;
	private Listbox leaveNatureToHourField;

	Label LeavePeriodFromLabel = new Label("Leave Period From *");
	private WDateEditor LPFField;

	Label LeavePeriodToLabel = new Label("Leave Period To *");;
	private WDateEditor LPTField;

	Label repLeaveDateLabel = new Label("Replacement leave Date *");
	private WDateEditor repLeaveDateField;

	Label totalLabel = new Label("Total");
	private Label totalField;
	Label daysLabel = new Label("Days");

	Label purposeLabel = new Label("purpose/Remarks *");
	private Textbox purposeField;

	Rows rowsDynSelection = null;
	Row row1DynSelection = null;
	Grid parameterLeaveLayoutDynSelection = new Grid();

	private ArrayList<Object> selectLeaveList = new ArrayList<Object>();
	Label LeaveDybSelection;
	Label LeaveTotalDays;
	private Textbox remarks;

	ArrayList<Object> objSaveLeaveList = new ArrayList<Object>();
	ArrayList<Object> objLeaveList = new ArrayList<Object>(); // not used
	ArrayList<Object> objCountList = new ArrayList<Object>(); // not used

	ArrayList yearlyHolidayList = new ArrayList();

	private ArrayList<Button> del_selectionList = new ArrayList<Button>();
	private ArrayList<Button> edit_selectionList = new ArrayList<Button>();
	int count = 0;

	Label ListLeaveStatusLabel = new Label("Leave Type");
	Label ListAnnualLabel = new Label("Annual");
	Label ListMedicalLabel = new Label("Medical");
	Label ListCasualLabel = new Label("Casual");
	Label ListOtherLabel = new Label("Others");
	Label ListTotalLabel = new Label("Total");
	Label ListEntitleMentLabel = new Label("Entitlement");
	Label ListAvailedLabel = new Label("Availed");
	Label ListBalanceLabel = new Label("Balance");
	Label ListRequestLabel = new Label("This Request");
	Label ListBalanceAvailLabel = new Label("Balance Available");

	// empty space
	Label emptytLabel = new Label("  ");
	Label emptytLabel1 = new Label("  ");
	Label emptytLabel2 = new Label("  ");
	Label emptytLabel3 = new Label("  ");
	Label emptytLabel4 = new Label("  ");

	// leave details list column

	Label detLeaveTypeLabel = new Label("Leave Type");
	Label detDateFromLabel = new Label("From");
	Label detDateFromHourLabel = new Label("Hour");
	Label detDateToLabel = new Label("To");
	Label detDateToHourLabel = new Label("Hour");
	Label detTotalLabel = new Label("Total");
	Label detRemarksLabel = new Label("Remarks");
	Label detActionLabel = new Label("Action");

	Label dynRowLeaveType;
	Label dynRowFromDate;
	Label dynRowFromDateHour;
	Label dynRowToDate;
	Label dynRowToDateHour;
	Label dynRowLeaveDay;
	// Label dynRowremakrs;

	Button submit = null;
	Button delete = null;
	Button update = null;
	Button addNew = null;
	Button reset = null;

	Timestamp tempFromDate = null;
	Timestamp tempToDate = null;
	Timestamp tempRPLDate = null;
	Timestamp tempDoj = null;
	ListItem listLeaveNature = null; /* 1.Annual 2.Medical 3.Casual 4.Others */
	ListItem leaveFromHour = null;
	ListItem leaveToHour = null;
	int leaveApplicationID = 0;
	int forwardTo_ID = 0;

	int m_C_BPartner_ID = 0;
	int hr_employee_id = 0;
	int hr_job_id = 0;
	int hr_department_id = 0;
	int updateIndex = -1;
	int supervisor_id = 0;
	BigDecimal leaveDay;
	int a = 0;
	boolean leaveReq;
	boolean isProbation = false;
	boolean allowAnnulLV = false;
	String gender = "";
	String isActive = "";
	String empStatus = "";
	String empGrp = "";
	BigDecimal aldyCasualLeaved;
	Date startDate = null;
	int AD_Client_ID = 0;
	Trx trx = null;

	// ======================Ayesha

	int C_DocType_ID = 0;
	boolean isEntered = false;
	Label desigLabel2 = new Label("Supervisor Designation");
	private Label desigField2 = new Label();
	int jobcant_super = 0;
	int jobcant_employee = 0;
	Textbox dynRowremakrs = new Textbox();
	Textbox rejectDescription = new Textbox();
	private WSearchEditor bpartnerSearch = null;
	Label rejActionLabel = new Label("");
	private Groupbox grpLeaveSelectionPanel = new Groupbox();

	Label SupervisorLabel = new Label("Supervisor");
	Label SupervisorDesgLabel = new Label("Supervisor Desg");
	Label editLabel = new Label("Edit Supervisor");

	// Label SLabel;// = new Label("");
	// Label SDLabel ;//= new Label("");
	// Button edt ;//= null;
	private ArrayList<Button> edt_selectionList = new ArrayList<Button>();
	private ArrayList superList = new ArrayList<Button>();
	private ArrayList superdesgList = new ArrayList<Button>();
	int m_Super_C_BPartner_ID = 0;
	int m_Super_HR_Employee_ID = 0;
	String approver = "";
	int approver_Bpartner_ID = 0;
	int updateSupervisorIndex = 0;

	ArrayList updateIndexList = new ArrayList();

	// end

	//
	private ArrayList empWiseLeaveData = new ArrayList();
	private ArrayList empWiseLeavetypeData = new ArrayList();
	private ArrayList empWiseEntitlementData = new ArrayList();
	private ArrayList empWiseAvailedData = new ArrayList();
	private ArrayList empWiseBalanceData = new ArrayList();
	private ArrayList empWiseThisRequestData = new ArrayList();

	private Label totempWiseEntitlementData = new Label();
	private Label totempWiseAvailedData = new Label();
	private Label totempWiseBalanceData = new Label();
	private Label totempWiseThisRequestData = new Label();

	BigDecimal totalQty = Env.ZERO;

	int advanceleaveIndex = 0;
	int casualleaveIndex = 0;
	int otherLeaveUnpaidIndex = 0;
	int compensatoryLeaveIndex = 0;
	int paternityleaveIndex = 0;
	int maternityleaveIndex = 0;
	BigDecimal number12 = new BigDecimal(12);
	//
	int leaveSupervisorBP_ID = 0;
	boolean IsAllowMaternity = false;
	boolean IsAllowPaternity = false;
	private Listbox forwardField = new Listbox();
	boolean isPermanentMale = false;
	boolean isPermanentFeMale = false;

	private Label TimeFromField = new Label("Short Leave Time From");
	private Label TimeToField = new Label("Short Leave Time To");
	private WTimeEditor LPFHField;
	private WTimeEditor LPTHField; //
	Timestamp shorttempFromDate = null;
	Timestamp shorttempToDate = null;

	private Label totalTimelblField = new Label("Total Hours");
	private Label totalTimeField = new Label();
	private BigDecimal totalTime = Env.ZERO;

	boolean isShortLeave = false;

	BigDecimal number_60 = new BigDecimal(60);
	BigDecimal number_1000 = new BigDecimal(1000);

	private BigDecimal number_4_5 = new BigDecimal(4.5);
	//
	int annualLeaveIndex = 0;
	private BigDecimal number18 = new BigDecimal(18);
	private BigDecimal number15 = new BigDecimal(15);
	private BigDecimal number365 = new BigDecimal(365);
	private BigDecimal number2 = new BigDecimal(2);
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WKFGLeaveApplicationForm.class);
	//
	BigDecimal annualBlnc = Env.ZERO;
	int emplocation_ID = 0;
	String empVal ="";
	//
	private MAttachmentExt m_attachment = null;
	int tempRecord_ID = 0;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();
	//
	public WKFGLeaveApplicationForm() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			// panel
			createEmpSelectionPanel(); // 1
			getData();
			if (isCloseWindow) {
				return;
			}

			createLeaveListSelectionPanel(); // 2
			createLeaveSelectionPanel(); // 3
			AddLeaveListDetails(); // 4
			getLeaveInfo(hr_employee_id);
			//

			Caption caption = new Caption("Employee Info");
			grpSelectionPanel.setVisible(true);
			form.appendChild(grpSelectionPanel);

			Caption cap = new Caption("Leave Apply Window");
			grpLeaveSelectionPanel.appendChild(cap);
			grpLeaveSelectionPanel.setStyle(" overflow:auto;top:15%;");

			form.appendChild(grpLeaveSelectionPanel);

			emptytLabel.setStyle("height:10px;width:100%");
			form.appendChild(emptytLabel);

			// Leave Details Entry placement
			Caption captionLeave = new Caption("Leave Details");

			Caption captionLeaveDet = new Caption("Apply Lists");
			grpLeaveListDetSelectionPanel.appendChild(captionLeaveDet);
			grpLeaveListDetSelectionPanel.setVisible(true);
			form.appendChild(grpLeaveListDetSelectionPanel);
			grpLeaveListDetSelectionPanel.setStyle("height: 35%;width:100%");

			confirmPanel.setStyle("height:5%;width:75%;top:94%;left:0%;position:absolute;");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			confirmPanel.addActionListener(this);

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		// Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		/// added by shyamal: payroll Employee column of Employee table
		String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID = DB.getSQLValue(null, sqlcol);
		// end shyamal

		int AD_Column_ID = columnID; /// 1000255; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		LPFField = new WDateEditor("dateFrom", true, false, true, null);
		LPTField = new WDateEditor("dateTo", true, false, true, null);

		repLeaveDateField = new WDateEditor("RPLeave", true, false, true, null);

		LPFHField = new WTimeEditor("dateFromH", true, false, true, null);
		LPTHField = new WTimeEditor("dateToH", true, false, true, null);
		LPFHField.addValueChangeListener(this);
		LPTHField.addValueChangeListener(this);
	}

	private void createEmpSelectionPanel() {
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

		empLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1.appendCellChild(empLabel, 1);
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);
		MBPartner bpartner = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
		m_C_BPartner_ID = bpartner.getC_BPartner_ID();
		empField.setValue(bpartner.getName());
		row1.appendCellChild(empField, 2);
		empField.setWidth("250px");
		empField.setReadonly(true);

		empIdLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1.appendCellChild(empIdLabel, 1);
		row1.appendCellChild(empIdField, 2);

		desigLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px");
		row1.appendCellChild(desigLabel, 1);
		row1.appendCellChild(desigField, 2);

		supervisorLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1.appendCellChild(supervisorLabel, 2);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		row1.appendCellChild(forwardField, 2);
		forwardField.setRows(1);
		forwardField.setMold("select");
		KeyNamePair[] forwardToPair = getForward();

		for (int k = 0; k < forwardToPair.length; k++) {
			forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
		}
		ZKUpdateUtil.setWidth(forwardField, "100%");
		forwardField.addActionListener(this);

		row1 = rows.newRow();

		deptLabel.setStyle("font-weight: bold;color:#666699; ");// font-size:11px;");
		row1.appendCellChild(deptLabel, 1);
		row1.appendCellChild(deptField, 2);

		orgLabel.setStyle("font-weight: bold;color:#666699; ");// font-size:11px");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField, 5);

		desigLabel2.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1.appendCellChild(desigLabel2, 2);
		row1.appendCellChild(desigField2, 2);

		grpSelectionPanel.appendChild(selectionPanel);

	}

	boolean isCloseWindow = false;
	boolean isSupervisorExists = false;

	private void getData() {

		getEmpInfo(m_C_BPartner_ID);
		if (hr_employee_id <= 0) {
			isCloseWindow = true;
			FDialog.error(m_WindowNo, form, "Error", "You are not Employee");
			return;
		}
		if (empStatus == null || empStatus.isEmpty() || empStatus.equals("null")) {
			isCloseWindow = true;
			FDialog.error(m_WindowNo, form, "Error", "Employee Status missing");
			return;
		}
		if (gender == null || gender.isEmpty() || gender.equals("null")) {
			isCloseWindow = true;
			FDialog.error(m_WindowNo, form, "Error", "Employee Gender missing");
			return;
		}

		m_Super_C_BPartner_ID = 0;
		supervisor_id = 0;
		if (leaveSupervisorBP_ID > 0) {
			int sv_HR_Admin_ID = getEmpIDfromBP(leaveSupervisorBP_ID);
			if (sv_HR_Admin_ID <= 0) {
				isCloseWindow = true;
				FDialog.error(m_WindowNo, form, "Error", "Supervisor Employee ID not found.");
				return;
			}
			bpartnerSearch.setValue(sv_HR_Admin_ID);
			m_Super_C_BPartner_ID = leaveSupervisorBP_ID;
			supervisor_id = getPersonalUserID(leaveSupervisorBP_ID);
			if (supervisor_id <= 0) {
				isCloseWindow = true;
				FDialog.error(m_WindowNo, form, "Error",
						"Supervisor User ID not found with role 'Payroll Personal Information' .");
				return;
			}
			String desg = getdesignation(leaveSupervisorBP_ID);
			desigField2.setValue(desg);
			bpartnerSearch.setReadWrite(false);

			forwardField.removeAllItems();

			isSupervisorExists = true;

		} else {
			bpartnerSearch.setReadWrite(false);
			bpartnerSearch.setValue(null);
			desigField2.setValue("");

			//
			if (forwardField.getItemCount() > 1) {
				isSupervisorExists = true;
			}
		}

		if (!isProbation && gender.contains("M")) {
			isPermanentMale = true;
		}
		if (!isProbation && gender.contains("F")) {
			isPermanentFeMale = true;
		}

		if (!isSupervisorExists) {
			isCloseWindow = true;
			FDialog.error(m_WindowNo, form, "Error", "Supervisor not exists.");
			return;
		}
	}

	private int getEmpIDfromBP(int leaveSupervisorBP_ID) {
		int record_ID = 0;
		String sql = " select emp.hr_employee_id\r\n" + " from  hr_employee emp " + " where emp.c_bpartner_id= "
				+ leaveSupervisorBP_ID + " and emp.isactive='Y' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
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

	private void createLeaveListSelectionPanel() {

		advanceleaveIndex = 0;
		casualleaveIndex = 0;
		otherLeaveUnpaidIndex = 0;
		compensatoryLeaveIndex = 0;
		paternityleaveIndex = 0;
		maternityleaveIndex = 0;

		getAllleaveDataofEmployee(hr_employee_id);

		Rows rows = null;
		Row row1 = null;
		Grid parameterLeaveListLayout = new Grid();

		grpSelectionPanel.appendChild(parameterLeaveListPanel);
		parameterLeaveListPanel.setVisible(true);
		parameterLeaveListLayout.setHeight("100%");
		parameterLeaveListPanel.appendChild(parameterLeaveListLayout);
		parameterLeaveListLayout.setVisible(true);
		rows = parameterLeaveListLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color: #E6D0D0 ");

		// leave name
		Label t = new Label("Leave Type");
		t.setStyle("font-weight: bold;color: blue ;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		for (int i = 0; i < empWiseLeaveData.size(); i++) {
			Vector line = (Vector) empWiseLeaveData.get(i);
			String leaveName = "" + line.get(1);
			String leaveType = "" + line.get(0);

			if (leaveType.equals("ADLV")) {
				advanceleaveIndex = i;
			} else if (leaveType.equals("OLU")) {
				otherLeaveUnpaidIndex = i;
			} else if (leaveType.equals("PAL")) {
				paternityleaveIndex = i;
			} else if (leaveType.equals("MAL")) {
				maternityleaveIndex = i;
			} else if (leaveType.equals("RLV")) {
				compensatoryLeaveIndex = i;
			} else if (leaveType.equals("ALV")) {
				annualLeaveIndex = i;
			}
			//
			if (annualLeaveIndex == i) {
				t = new Label("Opening AL");
				row1.appendCellChild(t, 1);
				t.setStyle("font-weight: bold;color: blue ;"); // font-size:10px;");
			}

			t = new Label(leaveName);
			row1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color: blue ;"); // font-size:10px;");

		}
		// Total
		t = new Label("Total");
		t.setStyle("font-weight: bold;color: blue ;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		// Entitlement data
		totalQty = Env.ZERO;
		row1 = rows.newRow();
		t = new Label("Entitlement");
		t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		for (int i = 0; i < empWiseEntitlementData.size(); i++) {

			BigDecimal qty = (BigDecimal) empWiseEntitlementData.get(i);
			// earned leave , 1 day per 18 working day for annual leave
			if (annualLeaveIndex == i) {
				Calendar firstDayOfYear = Calendar.getInstance();
				firstDayOfYear.set(Calendar.DAY_OF_MONTH, 1);
				firstDayOfYear.set(Calendar.MONTH, 0);

				if (qty == null)
					qty = Env.ZERO;
			}
			//
			empWiseEntitlementData.set(i, qty);

			if (annualLeaveIndex == i) {
				t = new Label("" + annualBlnc);
				row1.appendCellChild(t.rightAlign(), 1);
				t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
			}

			t = new Label("" + qty);
			row1.appendCellChild(t.rightAlign(), 1);

			totalQty = totalQty.add(qty);
		}
		totempWiseEntitlementData = new Label("" + totalQty);
		totempWiseEntitlementData.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(totempWiseEntitlementData.rightAlign(), 1);

		// Availed
		totalQty = Env.ZERO;
		row1 = rows.newRow();
		t = new Label("Availed");
		t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		for (int i = 0; i < empWiseAvailedData.size(); i++) {

			if (annualLeaveIndex == i) {
				t = new Label("" + Env.ZERO);
				row1.appendCellChild(t.rightAlign(), 1);
				t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
			}

			BigDecimal qty = (BigDecimal) empWiseAvailedData.get(i);
			t = new Label("" + qty);
			row1.appendCellChild(t.rightAlign(), 1);
			totalQty = totalQty.add(qty);
		}
		totempWiseAvailedData = new Label("" + totalQty);
		totempWiseAvailedData.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(totempWiseAvailedData.rightAlign(), 1);

		// Balance
		totalQty = Env.ZERO;
		row1 = rows.newRow();
		t = new Label("Balance");
		t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		for (int i = 0; i < empWiseBalanceData.size(); i++) {

			if (annualLeaveIndex == i) {
				t = new Label("" + Env.ZERO);
				row1.appendCellChild(t.rightAlign(), 1);
				t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
			}

			BigDecimal qty = Env.ZERO;
			t = (Label) empWiseBalanceData.get(i);
			row1.appendCellChild(t.rightAlign(), 1);
			if (t.getValue() != null)
				qty = new BigDecimal(t.getValue());
			totalQty = totalQty.add(qty);
		}
		totempWiseBalanceData = new Label("" + totalQty);
		totempWiseBalanceData.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(totempWiseBalanceData.rightAlign(), 1);

		// This Request
		totalQty = Env.ZERO;
		row1 = rows.newRow();
		t = new Label("This Request");
		t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(t, 1);

		for (int i = 0; i < empWiseThisRequestData.size(); i++) {

			if (annualLeaveIndex == i) {
				t = new Label("" + Env.ZERO);
				row1.appendCellChild(t.rightAlign(), 1);
				t.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
			}

			BigDecimal qty = Env.ZERO;
			t = (Label) empWiseThisRequestData.get(i);
			row1.appendCellChild(t.rightAlign(), 1);
			if (t.getValue() != null)
				qty = new BigDecimal(t.getValue());
			totalQty = totalQty.add(qty);
		}
		totempWiseThisRequestData = new Label("" + totalQty);
		totempWiseThisRequestData.setStyle("font-weight: bold;color:#666699;"); // font-size:10px;");
		row1.appendCellChild(totempWiseThisRequestData.rightAlign(), 1);

		grpSelectionPanel.appendChild(selectionLeaveListPanel);
	}

	private void getAllleaveDataofEmployee(int hr_employee_id) {
		empWiseLeaveData.clear();
		empWiseLeavetypeData.clear();
		empWiseEntitlementData.clear();
		empWiseAvailedData.clear();
		empWiseBalanceData.clear();
		empWiseThisRequestData.clear();
		Label t = new Label("");
		int year = 0;
		int month = 0;
		Calendar calendar = Calendar.getInstance();
		year = calendar.get(Calendar.YEAR);
		month = (calendar.get(Calendar.MONTH)) + 1;

		String sql1 = "select coalesce(C_Year_ID,0) from C_Year cy where fiscalyear ='" + year
				+ "' fetch first row only ";
		int C_Year_ID = DB.getSQLValue(null, sql1);

		BigDecimal presentmonth = new BigDecimal(month);
		BigDecimal countLV = Env.ZERO;
		BigDecimal balance = Env.ZERO;
		String leaveType = "";
		//
		boolean isProrated = false;
		String  DivisorType = "";
		BigDecimal Divisor =  Env.ZERO;
		//

		String sql = "select\n"
				+ "	value,name,Entitlement,maxbalance,Availed,ThisRequest,annualBlnc,T_HR_LeaveTypeLine_ID"
				+ " ,isProrated,DivisorType,Divisor \n"
				+ "from\n" + "(\n" + "	select\n" + "		hl.value , hl.name"
				+ ",coalesce(  hl.QtyEntered  ,0) as Entitlement " + ", hrl.frequency maxBalance \n"
				+ "		, coalesce((select sum(coalesce(hr.leavetaken::Numeric,0)) from HR_HISTORY hr WHERE hr.TYPE = 'V' and hr.hr_employee_id = "
				+ hr_employee_id + " and hr.ad_client_id = " + AD_Client_ID + " \n"
				+ "		 and  extract(year from hr.servicedate)  = '" + year
				+ "' and hr.LeaveType = hl.value ),0) Availed\n"
				+ "		 , coalesce((select sum(coalesce(tlv.t_leave_Day::Numeric,0)) from t_leaveapplication tlv WHERE tlv.hr_employee_id = "
				+ hr_employee_id + " and tlv.ad_client_id = " + AD_Client_ID + " \n"
				+ "		 and  (extract(year from tlv.leaving_from) = '" + year
				+ "' and extract(year from tlv.leaving_to)  = '" + year + "' ) \n"
				+ "		 and tlv.leave_type = hl.value and tlv.docstatus ='IP'  ),0) ThisRequest\n"
				+ ",coalesce( (case when hl.value ='ALV' then ("
				+ " select coalesce(tha.remainingamt,0)   from t_hr_alhistory tha " + " where tha.C_Year_ID = '"
				+ C_Year_ID + "' and tha.hr_employee_id  = " + hr_employee_id + " ) "
				+ " else 0 end),0) as annualBlnc, hrl.T_HR_LeaveTypeLine_ID"
				+ " , hrl.isProrated , hrl.DivisorType , hrl.Divisor " //9 ,10 , 11
				+ " from\n" + "		t_hr_leavetype hl\n"
				+ " join T_HR_LeaveTypeLine hrl on ( hl.t_hr_leavetype_ID = hrl.t_hr_leavetype_ID ) \n" + "	where \n"
				+ "		hl.isactive ='Y' and hrl.isactive ='Y' \n" + " and hrl.employmentstatus = '" + empStatus
				+ "'  \n" + ")leavedata\n" + "order by\n" + "	name";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {

				leaveType = rs.getString(1);

				if (gender.contains("M")) {
					if (leaveType.contains("MAL")) {
						continue;
					}
				}
				if (gender.contains("F")) {
					if (leaveType.contains("PAL")) {
						continue;
					}
				}

				Vector line = new Vector();
				line.add(rs.getString(1)); // 0 value
				line.add(rs.getString(2)); // 1 name

				countLV = rs.getBigDecimal(3);
				
				//
				isProrated = rs.getBoolean(9);
				DivisorType = rs.getString(10);
				Divisor =  rs.getBigDecimal(11);
				//
				if (rs.getString(1).equals("ALV")) {
					BigDecimal totalNumPresent = TotalPresentDays();
 					countLV = totalNumPresent.divide(number18, 2, RoundingMode.HALF_UP);
 					countLV = roundToHalf(countLV);
				}else {									
					if(isProrated && DivisorType != null && !DivisorType.isEmpty() 
							&&  Divisor != null && Divisor.signum() != 0
							) {
						countLV = getProratedLeaveDays(countLV,isProrated,DivisorType,Divisor);
						countLV = roundToHalf(countLV);
					}
				}
				/*
				if (rs.getString(1).equals("ADLV") || rs.getString(1).equals("RLV")) {
					countLV = Env.ZERO;
				} else if (rs.getString(1).equals("CLV") || rs.getString(1).equals("MLV")) {
					countLV = (countLV.divide(number12, 10, BigDecimal.ROUND_FLOOR));
					countLV = countLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);// , //
																								// BigDecimal.ROUND_HALF_UP);
				} else if (rs.getString(1).equals("ALV")) {
					BigDecimal totalNumPresent = TotalPresentDays();
					countLV = totalNumPresent.divide(number18, 2, RoundingMode.HALF_UP);
				}
				*/

				balance = countLV.subtract((rs.getBigDecimal(5).add(rs.getBigDecimal(6))));

				line.add(countLV); // 2 Entitlement
				line.add(rs.getBigDecimal(4)); // 3 maxbalance
				line.add(rs.getBigDecimal(5)); // 4 Availed
				line.add(rs.getBigDecimal(6)); // 5 ThisRequest
				line.add(balance); // 6 Balance
				line.add(rs.getBigDecimal(3)); // 7 RealEntitlement
				empWiseLeaveData.add(line);
				empWiseLeavetypeData.add(leaveType);

				empWiseEntitlementData.add(countLV);
				empWiseAvailedData.add(rs.getBigDecimal(5));

				t = new Label("" + balance);
				empWiseBalanceData.add(t);
				t = new Label("" + rs.getBigDecimal(6));
				empWiseThisRequestData.add(t);

				if (annualBlnc == null || annualBlnc.compareTo(Env.ZERO) <= 0) {
					annualBlnc = rs.getBigDecimal(7);
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private BigDecimal getProratedLeaveDays(BigDecimal countLV, boolean isProrated, String divisorType,
			BigDecimal divisor) {
		BigDecimal countDays = Env.ZERO;

		if (isProrated) {
			Calendar joiningCalc = Calendar.getInstance();
			joiningCalc.setTime(startDate);
			int joiningYear = joiningCalc.get(Calendar.YEAR);
			int joiningMonth = joiningCalc.get(Calendar.MONTH) + 1;
			BigDecimal joiningMonth_b = new BigDecimal(joiningMonth);

			//
			Calendar currentCalc = Calendar.getInstance();
			int currentYear = currentCalc.get(Calendar.YEAR);
			int month = currentCalc.get(Calendar.MONTH) + 1;
			BigDecimal presentmonth = new BigDecimal(month);
			int currentdaysInYear = currentCalc.getActualMaximum(Calendar.DAY_OF_YEAR);
			BigDecimal currentdaysInYear_b = new BigDecimal(currentdaysInYear);
			//
			if (divisorType.equals("M")) { // month wise
				if (joiningYear < currentYear) {
					// Joined in previous year → Full leave
					countDays = (countLV.divide(divisor, 10, BigDecimal.ROUND_FLOOR)).multiply(presentmonth).setScale(1,
							RoundingMode.HALF_EVEN);
				} else if (joiningYear > currentYear) {
					// Future joining date (not yet joined) → 0 leave
					countDays = Env.ZERO;
				} else {
					// Same year → prorated
					BigDecimal remainingMonths = presentmonth.subtract(joiningMonth_b);
					countDays = (countLV.divide(divisor, 10, BigDecimal.ROUND_FLOOR)).multiply(remainingMonths)
							.setScale(1, RoundingMode.HALF_EVEN);
				}
			}
			//
			if (divisorType.equals("D")) { // day wise

				if (joiningYear < currentYear) {
					// Already an old employee → full leave
					countDays = (countLV.divide(divisor, 10, BigDecimal.ROUND_FLOOR)).multiply(currentdaysInYear_b)
							.setScale(1, RoundingMode.HALF_EVEN);
				} else if (joiningYear > currentYear) {
					// Future joining → 0 leave
					countDays = Env.ZERO;
				} else {
					// Same year → prorated by days
					long diffMillis = currentCalc.getTimeInMillis() - joiningCalc.getTimeInMillis();
					long diffDays = (diffMillis / (1000 * 60 * 60 * 24)) + 1; // +1 include joining day
					BigDecimal diffDays_b = new BigDecimal(diffDays);

					countDays = (countLV.divide(divisor, 10, BigDecimal.ROUND_FLOOR)).multiply(diffDays_b)
							.setScale(1, RoundingMode.HALF_EVEN);
				}
			}
		}

		return countDays;
	}

	Row row1WS = null;

	private void createLeaveSelectionPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLeaveLayout = new Grid();

		grpLeaveSelectionPanel.appendChild(parameterLeavePanel);
		parameterLeavePanel.setVisible(true);

		parameterLeavePanel.appendChild(parameterLeaveLayout);
		parameterLeaveLayout.setVisible(true);
		rows = parameterLeaveLayout.newRows();
		row1 = rows.newRow();

		leaveNatureField = new Listbox();
		leaveNatureFromHourField = new Listbox();
		leaveNatureToHourField = new Listbox();

		leaveNatureLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(leaveNatureLabel, 1);
		row1.appendCellChild(leaveNatureField, 1);
		leaveNatureField.addActionListener(this);
		AddSelectLeaveList();

		repLeaveDateLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(repLeaveDateLabel, 1);
		row1.appendCellChild(repLeaveDateField.getComponent(), 1);
		repLeaveDateField.addValueChangeListener(this);

		openExtraDateField(false);

		//row1.appendCellChild(emptytLabel, 1);
		//row1.appendCellChild(emptytLabel1, 1);
		
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: green");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.addEventListener(Events.ON_CLICK, this);
		ZKUpdateUtil.setWidth(bFile, "100%");
		row1.appendCellChild(bFile, 1);
		
		row1.appendCellChild(emptytLabel1, 1);

		row1 = rows.newRow();
		LeavePeriodFromLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(LeavePeriodFromLabel, 1);
		row1.appendCellChild(LPFField.getComponent(), 1);
		LPFField.addValueChangeListener(this);

		row1.appendCellChild(leaveNatureFromHourField, 1);

		leaveNatureFromHourField.addActionListener(this);

		leaveNatureFromHourField.setRows(1);
		leaveNatureFromHourField.setMold("select");
		leaveNatureFromHourField.appendItem("Select Half Day", 0);
		leaveNatureFromHourField.appendItem("1st Half", 1);
		leaveNatureFromHourField.appendItem("2nd Half", 2);

		LeavePeriodToLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(LeavePeriodToLabel, 1);
		row1.appendCellChild(LPTField.getComponent(), 1);
		LPTField.addValueChangeListener(this);

		row1.appendCellChild(leaveNatureToHourField, 1);

		leaveNatureToHourField.addActionListener(this);

		leaveNatureToHourField.setRows(1);
		leaveNatureToHourField.setMold("select");
		leaveNatureToHourField.appendItem("Select Half Day", 0);
		leaveNatureToHourField.appendItem("1st Half", 1);
		leaveNatureToHourField.appendItem("2nd Half", 2);

		//
		row1WS = rows.newRow();
		row1WS.appendCellChild(TimeFromField, 1);
		row1WS.appendCellChild(LPFHField.getComponent(), 1);
		row1WS.appendCellChild(new Label(), 1);
		row1WS.appendCellChild(TimeToField, 1);
		row1WS.appendCellChild(LPTHField.getComponent(), 1);
		row1WS.appendCellChild(totalTimelblField, 1);
		row1WS.appendCellChild(totalTimeField, 1);

		row1WS.setVisible(false);
		//

		row1 = rows.newRow();

		purposeField = new Textbox();
		purposeLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(purposeLabel);
		purposeField.setMultiline(true);
		row1.appendCellChild(purposeField, 1);
		ZKUpdateUtil.setWidth(purposeField, "100%");

		totalField = new Label();
		totalLabel.setStyle("font-weight: bold;color:#666699;"); // font-size:11px;");
		row1.appendCellChild(totalLabel);
		row1.appendCellChild(totalField, 1);

		reset = new Button("Reset");
		reset.setTooltiptext("Reset the fields.");
		reset.addEventListener(Events.ON_CLICK, this);
		reset.setStyle("font-weight:bold;color:#380000;");// font-size:11px;
		row1.appendCellChild(reset, 1);

		// ADD NEW button placement
		addNew = new Button("Add To List");
		addNew.setTooltiptext("Add New Item To List.");
		addNew.addEventListener(Events.ON_CLICK, this);
		addNew.setStyle("font-weight:bold;color:#380000;");// font-size:11px;
		row1.appendCellChild(addNew, 1);

		grpSelectionPanel.appendChild(selectionLeavePanel);
	}

	KeyNamePair[] leaveKeyNamePairList = null;

	private void AddSelectLeaveList() {

		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();

		if (leaveNatureField != null)
			leaveNatureField.getChildren().clear();
		leaveNatureField.setRows(1);
		leaveNatureField.setMold("select");
		if (hr_employee_id > 0 && selectLeaveList.size() == 0) {
			KeyNamePair[] leaveKeyNamePair = getLeaveListKey();
			int lv_type_ID = 0;
			String type = "";
			for (int i = 0; i < leaveKeyNamePair.length; i++) {
				lv_type_ID = leaveKeyNamePair[i].getKey();
				if (lv_type_ID > 0) {
					X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
					type = lvt.getValue();
				}
				//
				if (lv_type_ID > 0 && gender.contains("M")) {
					if (type.contains("MAL")) {
						continue;
					}
				}
				if (lv_type_ID > 0 && gender.contains("F")) {
					if (type.contains("PAL")) {
						continue;
					}
				}

				//
				leaveNatureField.appendItem(leaveKeyNamePair[i].getName(), leaveKeyNamePair[i]);
				list.add(leaveKeyNamePair[i]);
			}
			//
			leaveKeyNamePairList = new KeyNamePair[list.size()];
			list.toArray(leaveKeyNamePairList);
			//
		}
	}

	private void AddLeaveListDetails() {
		grpLeaveListDetSelectionPanel.appendChild(parameterLeaveListDetPanel);
		parameterLeaveListDetPanel.setVisible(true);
		parameterLeaveListDetPanel.setStyle("height:90%; width:100%;overflow:auto");
		parameterLeaveListDetPanel.appendChild(parameterLeaveLayoutDynSelection);
		parameterLeaveLayoutDynSelection.setVisible(true);
		rowsDynSelection = parameterLeaveLayoutDynSelection.newRows();
		row1DynSelection = rowsDynSelection.newRow();

		detLeaveTypeLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(detLeaveTypeLabel, 1);

		detDateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1DynSelection.appendCellChild(detDateFromLabel, 1);

		detDateFromHourLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");

		detDateToLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(detDateToLabel, 1);

		detDateToHourLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");

		detTotalLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(detTotalLabel, 1);

		detRemarksLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(detRemarksLabel, 1);

		detActionLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(detActionLabel, 1);

		// ===============================
		rejActionLabel.setValue("Msg / Edit action");
		rejActionLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(rejActionLabel, 1);

		// ================Supervisor edit
		SupervisorLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		SupervisorDesgLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		editLabel.setStyle("font-weight: bold;color:#666699;");// font-size:11px;");
		row1DynSelection.appendCellChild(SupervisorLabel, 1);
		row1DynSelection.appendCellChild(SupervisorDesgLabel, 1);
		// row1DynSelection.appendCellChild(editLabel, 1);

		// ===============================
	}

	String addedlvtype = "";

	private void AddLeaveItemList() {

		String lvtype = "";
		String lvname = "";

		ListItem listItembankAcc = leaveNatureField.getSelectedItem();
		Object bankAccFieldvalue = null;
		KeyNamePair bankAccFieldvalueKeyNamePair = null;
		int lv_type_ID = 0;

		if (listItembankAcc != null) {
			bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
			bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
			lv_type_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
		}
		if (lv_type_ID > 0) {
			X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
			lvtype = lvt.getValue();
			lvname = lvt.getName();
		}

		String remarks = purposeField.getValue();

		if (remarks != null && remarks.isEmpty()) {
			FDialog.error(m_WindowNo, form, "Error", "Please fill remarks/purpose.");
			return;
		}

		Timestamp fromDate = (Timestamp) LPFField.getValue();
		Timestamp toDate = (Timestamp) LPTField.getValue();

		ListItem fromHour = leaveNatureFromHourField.getSelectedItem();
		ListItem toHour = leaveNatureToHourField.getSelectedItem();

		if (fromDate == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please fill leave period from date.");
			return;
		} else if (toDate == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please fill leave period to date.");
			return;
		}
		
		if(fromDate.after(toDate)) {
			FDialog.error(m_WindowNo, form, "Error", "From Date/To date not correct ");
			return  ;
		}

		// =============by ayesha
		BigDecimal fromhalfday = Env.ZERO;
		BigDecimal tohalfday = Env.ZERO;
		if (fromHour.getValue().toString() != null && !fromHour.getValue().toString().isEmpty())
			fromhalfday = new BigDecimal(fromHour.getValue().toString());
		if (toHour.getValue().toString() != null && !toHour.getValue().toString().isEmpty())
			tohalfday = new BigDecimal(toHour.getValue().toString());
		if (fromhalfday.compareTo(Env.ZERO) == 1 && tohalfday.compareTo(Env.ZERO) == 1) {
			if (fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 0) {
				FDialog.error(m_WindowNo, form, "Error", "Invalid Combination of half day.");
				return;
			}
			if (fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 1) {
				FDialog.error(m_WindowNo, form, "Error", "Invalid Combination of half day.");
				return;
			}
			if (fromhalfday.compareTo(Env.ONE) == 1 && tohalfday.compareTo(Env.ONE) == 1) {
				FDialog.error(m_WindowNo, form, "Error", "Invalid Combination of half day.");
				return;
			}
		}
		if (fromhalfday.compareTo(Env.ONE) == 0) {

			// other leave not possible
			if (!fromDate.equals(toDate)) {
				FDialog.error(m_WindowNo, form, "Error", "Invalid Combination of half day.");
				return;
			}
		}
		if (tohalfday.compareTo(Env.ONE) == 1) {

			// other leave not possible
			if (!fromDate.equals(toDate)) {
				FDialog.error(m_WindowNo, form, "Error", "Invalid Combination of half day.");
				return;
			}
		}
		// end

		if (lvtype.equals("RLV")) {
			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			if (!fromDate.equals(toDate)) {
				FDialog.error(m_WindowNo, form, "Error", "Replacement leave can not take more than 1 at a time.");
				return;
			}

			// present day checking
			MHREmployee emp = new MHREmployee(Env.getCtx(), hr_employee_id, get_TrxName());
			String sqlPresentDay = " select 1 from HR_HOSwSummery" + " where '" + tempRPLDate
					+ "'::date between minentry::date and  maxentry::date  " + " and work_no = '" + emp.getValue() + "'"
					+ " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'";
			int recNo = DB.getSQLValue(null, sqlPresentDay);
			if (recNo <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Replacement date is not correct. Pesent enrty not found on '"
						+ tempRPLDate.toString().substring(0, 10) + "' ");
				return;
			}
			//
		}
		//
		if (lvtype.equals("ALV")) {
			// employee 6 month
			Calendar empAfter6Months = Calendar.getInstance();
			empAfter6Months.setTime(startDate);
			empAfter6Months.add(Calendar.MONTH, 6);

			if (fromDate.before(empAfter6Months.getTime())) {
				FDialog.error(m_WindowNo, form, "Error", "You cann't take " + lvname + " in Probation Period.");
				return;
			}
		}
		if (lvtype.equals("MRL")) {
			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			if (tempRPLDate == null ) {
				FDialog.error(m_WindowNo, form, "Error", "Marriage date not found. ");
				return;
			}
		}
		if (lvtype.equals("PAL")) {
			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			if (tempRPLDate == null ) {
				FDialog.error(m_WindowNo, form, "Error", "Child Birth date not found. ");
				return;
			}
		}
		//

		// leave wise checking
		String LeaveFrequencyType = "";
		BigDecimal MaxDaysPerMonth = Env.ZERO;
		BigDecimal AttachmentReqDays = Env.ZERO; 
		int Frequency = 0;
		String sql = "	SELECT hrl.LeaveFrequencyType, hrl.Frequency,hrl.MaxDaysPerMonth,coalesce( hrl.AttachmentReqDays ,0)  " + " from\n"
				+ "		t_hr_leavetype hl\n"
				+ " join T_HR_LeaveTypeLine hrl on ( hl.t_hr_leavetype_ID = hrl.t_hr_leavetype_ID ) \n" + "	where \n"
				+ "		hl.isactive ='Y' and hrl.isactive ='Y' \n" + " and hrl.employmentstatus = '" + empStatus
				+ "'  \n" + "  and hl.Value = '" + lvtype + "' " + " ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				LeaveFrequencyType = rs.getString(1);
				Frequency = rs.getInt(2);
				MaxDaysPerMonth = rs.getBigDecimal(3);
				AttachmentReqDays = rs.getBigDecimal(4);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//

		// times checking; LeaveFrequencyType & Frequency
		if (LeaveFrequencyType != null && Frequency > 0) {
			//
			BigDecimal alreadyleaveTakenTime = Env.ZERO;
			BigDecimal alreadyleaveRequestedTime = Env.ZERO;
			BigDecimal totalLeaveCountTime = Env.ZERO;
			BigDecimal new_totalLeaveCountTime = Env.ZERO;
			BigDecimal Frequency_b = Env.ZERO;

			// already taken CO
			Calendar calendar = Calendar.getInstance();
			int year = calendar.get(Calendar.YEAR);
			int month = calendar.get(Calendar.MONTH) + 1;
			//
			sql = "" + " SELECT  count(t_leaveapplication_ID) count " + " FROM t_leaveapplication"
					+ " where ad_client_id = " + AD_Client_ID + " and hr_employee_id=" + hr_employee_id
					+ " and leave_type = '" + lvtype + "' " + " and docstatus in ('CO','CL') ";
			//
			String extra_sql = "";
			if (LeaveFrequencyType.equals("Y")) { // Yearly
				extra_sql = extra_sql + " AND extract(year from leaving_from) = " + year
						+ " AND extract(year from leaving_to) = " + year + "";
			}
			if (LeaveFrequencyType.equals("M")) { // Montly
				extra_sql = extra_sql + " AND extract(year from leaving_from) = " + year
						+ " AND extract(year from leaving_to) = " + year + " AND extract(month from leaving_from) = "
						+ month + " AND extract(month from leaving_to) >= " + month + "";
			}
			sql = sql + extra_sql;
			//
			System.out.println("sql ::: " + sql);
			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					alreadyleaveTakenTime = rs.getBigDecimal(1);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			// already requested Pending and
			for (int i = 0; i < objSaveLeaveList.size(); i++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
				int entered_lv_type_ID = Integer.parseInt(line.get(14).toString());
				X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
				String enteredlvtype = lvt.getValue();
				//
				if (!enteredlvtype.equals(lvtype))
					continue;
				//
				BigDecimal lvDay = new BigDecimal(line.get(5).toString());
				if (line.get(9).toString().contains(" ") || line.get(9).toString().isEmpty()) {// Pending
					alreadyleaveRequestedTime = alreadyleaveRequestedTime.add(Env.ONE);
				} else if (line.get(9).toString().equals("Pending") && currentUpdateIndex != i) {// update
					alreadyleaveRequestedTime = alreadyleaveRequestedTime.add(Env.ONE);
				}
			}
			//
			totalLeaveCountTime = alreadyleaveTakenTime.add(alreadyleaveRequestedTime);
			//
			Frequency_b = BigDecimal.valueOf(Frequency);
			//
			if (totalLeaveCountTime.compareTo(Frequency_b) == 1) {
				FDialog.error(m_WindowNo, form, "Error",
						"Can not take leave because of available leave limited. All leave times may be taken.");
				return;
			}
			//
			new_totalLeaveCountTime = totalLeaveCountTime.add(Env.ONE);
			if (new_totalLeaveCountTime.compareTo(Frequency_b) == 1) {
				FDialog.error(m_WindowNo, form, "Error",
						"After adding current leave day, Can not take leave because of available leave limited. All leave times may be taken.");
				return;
			}
			//
		}

		// days checking [MaxDaysPerMonth]
		if (MaxDaysPerMonth != null && MaxDaysPerMonth.compareTo(Env.ZERO) == 1) {
			//
			BigDecimal alreadyleaveTaken = Env.ZERO;
			BigDecimal alreadyleaveRequested = Env.ZERO;
			BigDecimal totalLeaveCount = Env.ZERO;
			BigDecimal Frequency_b = Env.ZERO;
			BigDecimal new_totalLeaveCount = Env.ZERO;

			// already taken CO
			Calendar calendar = Calendar.getInstance();
			int year = calendar.get(Calendar.YEAR);
			int month = calendar.get(Calendar.MONTH) + 1;
			//
			sql = "" + " SELECT coalesce(sum(t_leave_Day::Numeric),0) totalLeaveDay " + " FROM t_leaveapplication"
					+ " where ad_client_id = " + AD_Client_ID + " and hr_employee_id=" + hr_employee_id
					+ " and leave_type = '" + lvtype + "' " + " and docstatus in ('CO','CL')"
					+ " AND extract(year from leaving_from) = " + year + " AND extract(year from leaving_to) = " + year
					+ " AND extract(month from leaving_from) = " + month + " AND extract(month from leaving_to) >= "
					+ month + "";

			//
			System.out.println("sql ::: " + sql);
			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					alreadyleaveTaken = rs.getBigDecimal(1);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			// already requested Pending and
			for (int i = 0; i < objSaveLeaveList.size(); i++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
				int entered_lv_type_ID = Integer.parseInt(line.get(14).toString());
				X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
				String enteredlvtype = lvt.getValue();
				//
				if (!enteredlvtype.equals(lvtype))
					continue;
				//
				BigDecimal lvDay = new BigDecimal(line.get(5).toString());
				if (line.get(9).toString().contains(" ") || line.get(9).toString().isEmpty()) {// Pending
					alreadyleaveRequested = alreadyleaveRequested.add(lvDay);
				} else if (line.get(9).toString().equals("Pending") && currentUpdateIndex != i) {// update
					alreadyleaveRequested = alreadyleaveRequested.add(lvDay);
				}
			}
			//
			totalLeaveCount = alreadyleaveTaken.add(alreadyleaveRequested);
			// days
			if (totalLeaveCount.compareTo(MaxDaysPerMonth) == 1) {
				FDialog.error(m_WindowNo, form, "Error",
						"Can not take leave because of available leave limited. All leave may be taken. [MaxDaysPerMonth] ");
				return;
			}

			new_totalLeaveCount = totalLeaveCount.add(leaveDay);
			if (new_totalLeaveCount.compareTo(MaxDaysPerMonth) == 1) {
				FDialog.error(m_WindowNo, form, "Error",
						"After adding current leave day, Can not take leave because of available leave limited. [MaxDaysPerMonth] ");
				return;
			}
			//
		}

		//

		BigDecimal maxLeaveCountAtTime = Env.ZERO;
		int location_ID = 0;
		sql = "" + " SELECT coalesce((MaxLength),0) totalLeaveDay, coalesce(User2_ID ,0) " + " FROM  T_HR_LeaveType hr "
				+ "	join T_HR_LeaveTypeLine hrl on (hr.T_HR_LeaveType_ID = hrl.T_HR_LeaveType_ID ) "
				+ " where hrl.ad_client_id = " + AD_Client_ID + " and hrl.EmploymentStatus = '" + empStatus + "' "
				+ " and hr.value = '" + lvtype + "' " + " ";
		System.out.println("sql ::: " + sql);
		pstmt = null;
		rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				maxLeaveCountAtTime = rs.getBigDecimal(1);
				location_ID = rs.getInt(2);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// at a time leave
		if (maxLeaveCountAtTime != null && maxLeaveCountAtTime.compareTo(Env.ZERO) == 1
				&& leaveDay.compareTo(maxLeaveCountAtTime) == 1) {
			FDialog.error(m_WindowNo, form, "Error",
					"Can not take leave more than " + maxLeaveCountAtTime + " days as " + lvname + " at a time. ");
			return;
		}
		//
		if(AttachmentReqDays != null && AttachmentReqDays.compareTo(Env.ZERO) == 1
				&& leaveDay.compareTo(AttachmentReqDays) >= 0 ) {
			
			if(tempRecord_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Provide Supporting Document for "+ lvname );
				return;
			}
			m_attachment = new MAttachmentExt(Env.getCtx(), MLeaveApplication.Table_ID, tempRecord_ID, null);			
			if(m_attachment == null || m_attachment.getEntryCount() <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Provide Supporting Document for "+ lvname );
				return;
			}		
		}
		
		if (isShortLeave) {
			//
			if (totalTime.compareTo(number2) == 1) {
				FDialog.error(m_WindowNo, form, "Error", "Short leave cannot be more than 2 hours.");
				return;
			}
		}

		//
		if (updateIndex > -1 && lvtype != null && !fromDate.equals(null) && !toDate.equals(null)) {
			UpdateList();
		} else if (lvtype != null && !fromDate.equals(null) && !toDate.equals(null)) {
			boolean dValid = CheckLeaveDate(fromDate);
			boolean check = CheckRequestedUI();

			boolean leaveValidity = getDBLeaveDates(hr_employee_id, fromDate, toDate);
			if (leaveValidity) {

				if (dValid && check) {
					count = objSaveLeaveList.size();

					Date datefrom = new Date(fromDate.getTime());
					Date dateTo = new Date(toDate.getTime());
					DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
					String dFrom = format.format(datefrom);
					String dTo = format.format(dateTo);
					String rleave = "";
					if (tempRPLDate != null) {
						rleave = format.format(tempRPLDate.getTime());
					}

					Vector<Object> objItem = new Vector<Object>();
					objItem.add(lvtype);// objItem.add(leaveType);
					objItem.add(dFrom);
					objItem.add(fromHour.getValue());
					objItem.add(dTo);
					objItem.add(toHour.getValue());
					objItem.add(leaveDay);
					objItem.add(remarks);
					objItem.add(rleave);
					objItem.add(0); // leaveapplication id
					objItem.add(" "); // status like approve or reject
					objItem.add(" "); // Description like reject reason

					// ==============approver
					Label SLabel;// = new Label("");
					Label SDLabel;// = new Label("");
					Button edt;
					if (m_Super_C_BPartner_ID > 0) {
						MBPartner partner = new MBPartner(Env.getCtx(), m_Super_C_BPartner_ID, null);
						String desg = getdesignation(m_Super_C_BPartner_ID);
						objItem.add(partner.getName());// 11
						objItem.add(desg);
						objItem.add(m_Super_HR_Employee_ID);

						SLabel = new Label();
						SLabel.setValue(partner.getName());
						SDLabel = new Label();
						SDLabel.setValue(desg);
						edt = new Button("Edit Supervisor");

					} else {
						objItem.add(" ");// 11
						objItem.add(" ");
						objItem.add(" ");

						SLabel = new Label();
						SDLabel = new Label();
						edt = new Button();
					}

					// =======================
					objItem.add(lv_type_ID);// 14

					objItem.add(tempFromDate);// 15
					objItem.add(tempToDate);// 16

					objSaveLeaveList.add(objItem);

					String leaveCat = "";
					ListItem listItembankAcc1 = leaveNatureField.getSelectedItem();
					Object bankAccFieldvalue1 = null;
					KeyNamePair bankAccFieldvalueKeyNamePair1 = null;
					lv_type_ID = 0;

					if (listItembankAcc1 != null) {
						bankAccFieldvalueKeyNamePair1 = (KeyNamePair) listItembankAcc1.getValue();
						bankAccFieldvalue1 = bankAccFieldvalueKeyNamePair1.getKey();
						lv_type_ID = Integer.valueOf(bankAccFieldvalue1 + "").intValue();
					}
					if (lv_type_ID > 0) {
						X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
						leaveCat = lvt.getName();
					}

					if (tempRPLDate != null) {
						dynRowLeaveType = new Label(leaveCat.concat(" (").concat(rleave).concat(")"));
					} else {
						dynRowLeaveType = new Label(leaveCat);
					}
					dynRowFromDate = new Label(dFrom);
					String hourFrom = getHourTypeAsString(Integer.parseInt(fromHour.getValue().toString()));
					dynRowFromDateHour = new Label(hourFrom);
					dynRowToDate = new Label(dTo);
					String hourTo = getHourTypeAsString(Integer.parseInt(toHour.getValue().toString()));
					dynRowToDateHour = new Label(hourTo);

					// dynRowremakrs = new Label(remarks);
					dynRowremakrs = new Textbox();
					dynRowremakrs.setValue(remarks);
					dynRowremakrs.setMultiline(true);
					dynRowremakrs.setReadonly(true);
					dynRowremakrs.setWidth("100%");

					dynRowLeaveDay = new Label(String.valueOf(leaveDay));

					row1DynSelection = rowsDynSelection.newRow();
					row1DynSelection.appendCellChild(dynRowLeaveType, 1);
					row1DynSelection.appendCellChild(dynRowFromDate, 1);
					row1DynSelection.appendCellChild(dynRowToDate, 1);
					row1DynSelection.appendCellChild(dynRowLeaveDay, 1);
					row1DynSelection.appendCellChild(dynRowremakrs, 1);

					delete = new Button("Del");
					delete.setTooltiptext("Delete request.");
					delete.addEventListener(Events.ON_CLICK, this);
					delete.setStyle("font-weight:bold;color:#380000"); // font-size:11px;
					row1DynSelection.appendCellChild(delete, 1);
					del_selectionList.add(delete);

					update = new Button("Edit");
					update.setTooltiptext("Update request.");
					update.addEventListener(Events.ON_CLICK, this);
					update.setStyle("font-weight:bold;color:#380000");// font-size:11px;
					row1DynSelection.appendCellChild(update, 1);
					edit_selectionList.add(update);

					// ==========for supervisor==========
					edt.addEventListener(Events.ON_CLICK, this);
					edt.setStyle("font-weight:bold;color:#380000");// font-size:11px;
					row1DynSelection.appendCellChild(SLabel, 1);
					row1DynSelection.appendCellChild(SDLabel, 1);
					// row1DynSelection.appendCellChild(edt, 1);
					edt_selectionList.add(edt);
					// =======================

					addedlvtype = lvtype;
					updateRequestedData(addedlvtype); // CheckRequested();
					Reset();
				}
			} else {
				FDialog.error(m_WindowNo, form, "Error", "Already Leave Taken");
				return;
			}
		}

		else {
			FDialog.error(m_WindowNo, form, "Error", " Please fill all the mendatory fields ");
			return;
		}

		row1WS.setVisible(false);
	}

	private boolean updateRequestedData(String addedlvtype) {
		try {
			int selectedIndex = -1;
			BigDecimal existreqqty = Env.ZERO;

			for (int j = 0; j < objSaveLeaveList.size(); j++) {
				Vector<?> list = (Vector<?>) objSaveLeaveList.get(j);

				int entered_lv_type_ID = Integer.parseInt(list.get(14).toString());
				X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
				String leaveType = lvt.getValue();

				BigDecimal reqLeave = new BigDecimal(list.get(5).toString());

				if (list.get(9).toString().equals("Pending") || list.get(9).toString().equals(" ")) {// ===Ayesha
					if (addedlvtype.equals(leaveType)) {
						existreqqty = existreqqty.add(reqLeave);
					}
				}
			}

			if (empWiseLeavetypeData.contains(addedlvtype)) {
				selectedIndex = empWiseLeavetypeData.indexOf(addedlvtype);
			}

			if (selectedIndex >= 0) {
				Label t = (Label) empWiseThisRequestData.get(selectedIndex);
				t.setValue("" + existreqqty);

				// update balance
				BigDecimal entitledQty = (BigDecimal) empWiseEntitlementData.get(selectedIndex);
				BigDecimal AvailedQty = (BigDecimal) empWiseAvailedData.get(selectedIndex);

				BigDecimal remainingQty = entitledQty.subtract(AvailedQty.add(existreqqty));
				t = (Label) empWiseBalanceData.get(selectedIndex);
				t.setValue("" + remainingQty);
			}

			// total update
			updateTotal();
			// end

		} catch (Exception e) {
			return false;
		}
		return true;
	}

	private void updateTotal() {

		// Entitlement data
		totalQty = Env.ZERO;
		Label t = new Label("");
		for (int i = 0; i < empWiseEntitlementData.size(); i++) {

			BigDecimal qty = (BigDecimal) empWiseEntitlementData.get(i);
			t = new Label("" + qty);
			totalQty = totalQty.add(qty);
		}
		totempWiseEntitlementData.setValue("" + totalQty);

		// Availed
		totalQty = Env.ZERO;
		for (int i = 0; i < empWiseAvailedData.size(); i++) {

			BigDecimal qty = (BigDecimal) empWiseAvailedData.get(i);
			t = new Label("" + qty);
			totalQty = totalQty.add(qty);
		}
		totempWiseAvailedData.setValue("" + totalQty);

		// Balance
		totalQty = Env.ZERO;

		for (int i = 0; i < empWiseBalanceData.size(); i++) {

			BigDecimal qty = Env.ZERO;
			t = (Label) empWiseBalanceData.get(i);
			if (t.getValue() != null)
				qty = new BigDecimal(t.getValue());
			totalQty = totalQty.add(qty);
		}
		totempWiseBalanceData.setValue("" + totalQty);

		// This Request
		totalQty = Env.ZERO;

		for (int i = 0; i < empWiseThisRequestData.size(); i++) {

			BigDecimal qty = Env.ZERO;
			t = (Label) empWiseThisRequestData.get(i);
			if (t.getValue() != null)
				qty = new BigDecimal(t.getValue());
			totalQty = totalQty.add(qty);
		}
		totempWiseThisRequestData.setValue("" + totalQty);
	}

	private void UpdateList() {

		String leaveType = "";
		ListItem listItembankAcc = leaveNatureField.getSelectedItem();
		Object bankAccFieldvalue = null;
		KeyNamePair bankAccFieldvalueKeyNamePair = null;
		int lv_type_ID = 0;

		if (listItembankAcc != null) {
			bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
			bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
			lv_type_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
		}
		if (lv_type_ID > 0) {
			X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
			leaveType = lvt.getValue();
		}

		String remarks = purposeField.getValue();
		Timestamp fromDate = (Timestamp) LPFField.getValue();
		Timestamp toDate = (Timestamp) LPTField.getValue();
		ListItem fromHour = leaveNatureFromHourField.getSelectedItem();
		ListItem toHour = leaveNatureToHourField.getSelectedItem();

		boolean result = CheckLeaveDateUpdate(toDate, fromDate, updateIndex);
		boolean check = false;
		boolean leaveValidity = false;
		if (result) {
			check = CheckRequestedUI();
			leaveValidity = getDBLeaveDates(hr_employee_id, fromDate, toDate);
		}

		// leave validity for db checking leave dates
		if (leaveValidity) {
			if (result && check) {
				Date datefrom = new Date(fromDate.getTime());
				Date dateTo = new Date(toDate.getTime());
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				String dFrom = format.format(datefrom);
				String dTo = format.format(dateTo);
				String rleave = "";
				if (tempRPLDate != null) {
					rleave = format.format(tempRPLDate.getTime());
				}

				Vector<Object> objItem = new Vector<Object>();
				objItem.add(leaveType);
				objItem.add(dFrom);
				objItem.add(fromHour.getValue());
				objItem.add(dTo);
				objItem.add(toHour.getValue());
				objItem.add(leaveDay);
				objItem.add(remarks);
				objItem.add(rleave);
				objItem.add(leaveApplicationID);
				objItem.add(" ");// objItem.add("Pending");
				objItem.add(" ");

				// ==============approver (need to set supervisor--------
				if (m_Super_C_BPartner_ID > 0) {
					MBPartner partner = new MBPartner(Env.getCtx(), m_Super_C_BPartner_ID, null);
					String desg = getdesignation(m_Super_C_BPartner_ID);
					objItem.add(partner.getName());// 11
					objItem.add(desg);
					objItem.add(m_Super_HR_Employee_ID);

				} else {
					objItem.add(" ");// 11
					objItem.add(" ");
					objItem.add(" ");
				}
				// =======================
				objItem.add(lv_type_ID);// 14

				objItem.add(tempFromDate);// 15
				objItem.add(tempToDate);// 16

				objSaveLeaveList.set(updateIndex, objItem);

				ClearLeaveListPanel();
				del_selectionList.clear();
				edit_selectionList.clear();
				// ==========for supervisor==========
				edt_selectionList.clear();
				// =======================

				if (objSaveLeaveList.size() > 0) {
					AddLeaveListDetails();
					RearrangeList();
					addedlvtype = leaveType;
					updateRequestedData(addedlvtype); // CheckRequested();
					Reset();
					addNew.setLabel("Add To List");
				}
			}

			currentUpdateIndex = -1;

		} else {
			currentUpdateIndex = -1;
			FDialog.error(m_WindowNo, form, "Error", "Already Leave Taken");
			return;
		}
		currentUpdateIndex = -1;

	}

	private void getEmpInfo(int bpartner_id) {

		String sql = ""
				+ "Select Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept"
				+ ",emp.startDate as doj"
				+ " , (Select name from ad_org where ad_org_id=emp.ad_org_id) org, emp.Gender, emp.startdate, emp.isactive"
				+ ", emp.Status, '' hr_employee_group , 0 jobcant "
				+ " , ( select sup.c_bpartnersr_id from T_HR_LeaveSupervisor sup join c_bpartner bp on (bp.c_bpartner_ID = sup.c_bpartnersr_id) "
				+ "  where sup.C_Bpartner_ID =  " + bpartner_id + " and sup.datefinish is null "
				+ " order by datestart desc fetch first row only ) supervisor_ID "
				+ " ,emp.IsAllowMaternity, emp.IsAllowPaternity, emp.User2_ID  " + " from 	hr_employee emp  "
				+ " join C_Bpartner bph on ( bph.C_Bpartner_ID = emp.C_Bpartner_ID )"
				+ " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+ " join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
				+ " where emp.ad_client_id = " + AD_Client_ID + " and emp.C_BPartner_ID=" + bpartner_id;

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				empIdField.setValue(rs.getString(2));
				desigField.setValue(rs.getString(5));
				deptField.setValue(rs.getString(7));
				orgField.setValue(rs.getString(9));

				hr_employee_id = rs.getInt(1);
				hr_job_id = rs.getInt(4);
				hr_department_id = rs.getInt(6);
				gender = rs.getString(10);
				startDate = rs.getTimestamp(11);
				isActive = rs.getString(12);
				empStatus = rs.getString(13);
				empGrp = rs.getString(14);
				jobcant_employee = rs.getInt(15);
				leaveSupervisorBP_ID = rs.getInt(16);

				IsAllowMaternity = rs.getBoolean(17);
				IsAllowPaternity = rs.getBoolean(18);

				emplocation_ID = rs.getInt(19);
				empVal = rs.getString(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getLeaveInfo(int empId) {

		objSaveLeaveList.clear();
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		int month = calendar.get(Calendar.MONTH) + 1;

		String sql = "" + "SELECT t_leaveapplication_id, leave_type,leaving_from,leaving_to,t_leave_Day,purpose,"
				+ "rlvdate, FromHalfDay, ToHalfDay, isapproved, docstatus,Description " + " ,HR_LeaveType_ID "
				+ " FROM t_leaveapplication" + " where ad_client_id = " + AD_Client_ID + " and hr_employee_id=" + empId
				+ " AND extract(year from leaving_from) = " + year + " AND extract(year from leaving_to) = " + year
				+ " AND extract(month from leaving_from) = " + month + " AND extract(month from leaving_to) >= " + month
				+ "";
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				Date datefrom = new Date(rs.getTimestamp(3).getTime());
				Date dateTo = new Date(rs.getTimestamp(4).getTime());
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				String dFrom = format.format(datefrom);
				String dTo = format.format(dateTo);
				String rleave = " ";
				if (rs.getTimestamp(7) != null) {
					rleave = format.format(rs.getTimestamp(7).getTime());
				}

				Vector<Object> objItem = new Vector<Object>();
				objItem.add(rs.getString(2));// objItem.add(rs.getInt(2));
				objItem.add(dFrom);
				objItem.add(rs.getInt(8));
				objItem.add(dTo);
				objItem.add(rs.getInt(9));
				objItem.add(rs.getString(5));
				if (rs.getString(6) != null) {
					objItem.add(rs.getString(6));
				} else {
					objItem.add(" ");
				}
				objItem.add(rleave);
				objItem.add(rs.getInt(1)); // leave application id
				if (rs.getString(10) != null && rs.getString(10).contains("Y") && rs.getString(11).contains("CO")) {
					objItem.add("Approved");
					objItem.add(" ");
					// ==============get Approver

					getApprover(rs.getInt(1));
					objItem.add(approver); // 11
					String desg = getdesignation(approver_Bpartner_ID);
					objItem.add(desg); // 12
					objItem.add(m_Super_HR_Employee_ID);
					// =================

				} else if (rs.getString(10) != null && rs.getString(10).contains("N")
						&& rs.getString(11).contains("IP")) {
					objItem.add("Pending");
					objItem.add(" ");

					// ====================get Approver
					MLeaveApplication application = new MLeaveApplication(Env.getCtx(), rs.getInt(1), null);
					MUser usr = new MUser(Env.getCtx(), application.getSupervisor_ID(), null);
					MBPartner partner = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
					objItem.add(partner.getName()); // 11
					String desg = getdesignation(usr.getC_BPartner_ID());
					int employee_ID = getEmployeeID(partner.getC_BPartner_ID());
					objItem.add(desg); // 12
					objItem.add(employee_ID);// 13
					// ====================
				} else {
					objItem.add("Rejected");
					objItem.add(rs.getString(12));
					// ====================get Approver
					MLeaveApplication application = new MLeaveApplication(Env.getCtx(), rs.getInt(1), null);
					MUser usr = new MUser(Env.getCtx(), application.getSupervisor_ID(), null);
					MBPartner partner = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
					objItem.add(partner.getName()); // 11
					String desg = getdesignation(usr.getC_BPartner_ID());
					int employee_ID = getEmployeeID(partner.getC_BPartner_ID());
					objItem.add(desg); // 12
					objItem.add(employee_ID);// 13
					// ===============================
				}

				objItem.add(rs.getInt(13));// 14

				objItem.add(rs.getTimestamp(3)); // 15
				objItem.add(rs.getTimestamp(4)); // 16

				objSaveLeaveList.add(objItem);
			}
			rs.close();
			pstmt.close();
			RearrangeList();
			// CheckRequested();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private int getEmployeeID(int C_BPartner_ID) {
		int employee_ID = 0;
		String sql = "Select hr_employee_ID " + "				from 	hr_employee emp  "
				+ " where emp.C_BPartner_ID= " + C_BPartner_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				employee_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);

		}
		return employee_ID;
	}

	private void getApprover(int record_ID) {

		approver = "";
		approver_Bpartner_ID = 0;

		String sql = "" + "(Select     record_id" + "    ,max(case when sl=1 then Approver end)  as approver1"
				+ "    ,max(case when sl=2 then Approver end) as approver2,"
				+ "    max(case when sl=3 then Approver end) as approver3"
				+ "    ,max(case when sl=4 then Approver end) as approver4"
				+ "    ,max(case when sl=1 then approverBP_ID end)  as approverBP_ID_1"
				+ "    ,max(case when sl=2 then approverBP_ID end) as approverBP_ID_2"
				+ "    ,max(case when sl=3 then approverBP_ID end) as approverBP_ID_3"
				+ "    ,max(case when sl=4 then approverBP_ID end) as approverBP_ID_4"
				+ "    ,max(case when sl=1 then Approvetime end) as approvetime1"
				+ "    ,max(case when sl=2 then Approvetime end) as approvetime2"
				+ "    ,max(case when sl=3 then Approvetime end) as approvetime3"
				+ "    ,max(case when sl=4 then Approvetime end) as approvetime4" + "    " + "From" + " ("
				+ "    Select  record_id,ROW_NUMBER() over(partition by record_id order by record_id,sll ) sl,sendTime"
				+ "    , approver_ID,main.status,approveTime,bp.C_BPartner_ID as approverBP_ID"
				+ "    ,case when approveTime is null then (case when bp.C_BPartner_ID is null then usr.name else bp.name end)"
				+ "    else (case when bp.C_BPartner_ID is null then usr.name else bp.name end)end  as Approver,remarks,bp.logo_ID  "
				+ " From " + "(" + "Select  record_id,sll,sendTime"
				+ "    ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID"
				+ "    ,case when wfstate='CA' then 'Rejected'"
				+ "          when wfstate='OS' and newvalue is null then 'Waiting For Approval'"
				+ "          when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved'"
				+ "            when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved'"
				+ "     end as status" + "    ,case when wfstate='CA' then approveTime"
				+ "          when wfstate='OS' and newvalue is null then null"
				+ "          when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime"
				+ "          when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime"
				+ "           end as approveTime" + "    ,remarks" + " From " + "("
				+ "Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sll,eva.created as sendTime,eva.updated as approveTime"
				+ "    ,eva.AD_User_ID as Approver  " + "    ,eva.wfstate,eva.newvalue"
				+ "    ,(Select  a.AD_User_ID as Approver" + "    from     ad_wf_activity a"
				+ "        join ad_table tbb on (tbb.ad_table_ID = a.ad_table_ID)"
				+ "        Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)"
				+ "    where  tbb.tablename='T_LeaveApplication' and wnn.action='C' and a.record_id=eva.record_id  "
				+ "and DATE_TRUNC('second', a.updated::timestamp) = DATE_TRUNC('second', eva.updated::timestamp)"
				+ "  ) as approver1" + "    ,eva.textmsg as remarks" + "" + "    from    ad_wf_eventAudit eva"
				+ "        join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)"
				+ "        join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)"
				+ "        Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ "        left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)"
				+ "    left join HR_Employee emp on (emp.C_BPartner_ID = bp.C_BPartner_ID)" + ""
				+ "    where   tablename='T_LeaveApplication' and wn.action='C' and record_ID= " + record_ID + ""
				+ "    order by record_id,eva.ad_wf_eventAudit_id" + "    )pp"
				+ "    where (case when wfstate='CA' then 'Rejected'"
				+ "          when wfstate='OS' and newvalue is null then 'Waiting For Approval'"
				+ "          when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved'"
				+ "            when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved'"
				+ "     end) = 'Approved'" + "    )main"
				+ "     join ad_user usr on (usr.AD_User_ID = main.Approver_ID)"
				+ "     left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)" + "" + ")a "
				+ " group by record_id)";

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql, null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {

				if (rs1.getInt(9) > 0) {
					approver = rs1.getString(5);
					approver_Bpartner_ID = rs1.getInt(9);
				} else if (rs1.getInt(8) > 0) {
					approver = rs1.getString(4);
					approver_Bpartner_ID = rs1.getInt(8);
				} else if (rs1.getInt(7) > 0) {
					approver = rs1.getString(3);
					approver_Bpartner_ID = rs1.getInt(7);
				} else if (rs1.getInt(6) > 0) {
					approver = rs1.getString(2);
					approver_Bpartner_ID = rs1.getInt(6);
				}

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);

		}
	}

	// to get data from database
	private boolean getDBLeaveDates(int empId, Timestamp dateFrom, Timestamp dateTo) {
		// knock at db to check dates are valid for leave
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR); // 2018;
		String sql = "select * from hr_history where type = 'V' AND extract(year from servicedate) = " + year
				+ " AND hr_employee_id = " + empId + " AND ad_client_id = " + AD_Client_ID + "" + " AND ("
				+ " case when /*date1*/'" + dateFrom + "'::date = /*date2*/'" + dateTo
				+ "'::date AND round(leavetaken::numeric) = 1 then" + " (servicedate = '" + dateFrom + "'::date)"
				+ " when /*date1*/'" + dateFrom + "'::date = /*date2*/'" + dateTo
				+ "'::date AND round(leavetaken::numeric) > 1 then" + " (/*date1*/'" + dateFrom
				+ "'::date between servicedate   AND servicedate+(round(leavetaken::numeric))-1)" + " when /*date1*/'"
				+ dateFrom + "'::date != /*date2*/'" + dateTo + "'::date AND round(leavetaken::numeric) = 1 then"
				+ " (servicedate between /*date1*/'" + dateFrom + "'::date AND /*date2*/'" + dateTo + "'::date)"
				+ " else /*date1*/('" + dateFrom
				+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)-1) " + " AND /*date2*/'"
				+ dateTo + "'::date between servicedate and servicedate+(round(leavetaken::numeric)-1))" + " end" + ")";
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return false;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}
		return true;
	}

	private void DaysCalculation() {
		try {
			if (LPFField.getValue() != null && LPTField.getValue() != null) {
				if (tempFromDate == null) {
					tempFromDate = (Timestamp) LPFField.getValue();
				}
				if (tempToDate == null) {
					tempToDate = (Timestamp) LPTField.getValue();
				}

				// time
				if (isShortLeave) {
					String sminentry = null;
					String smaxentry = null;

					String time11 = null;
					String time12 = null;

					DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
					time11 = dateFormat.format(LPFHField.getValue());
					time12 = dateFormat.format(LPTHField.getValue());

					sminentry = tempFromDate.toString().substring(0, 10) + " " + time11;
					smaxentry = tempToDate.toString().substring(0, 10) + " " + time12;

					tempFromDate = Timestamp.valueOf(sminentry);
					tempToDate = Timestamp.valueOf(smaxentry);

					//
					System.out.println("tempFromDate " + tempFromDate);
					System.out.println("tempToDate " + tempToDate);
				}
				//

				Calendar calendarFrom = Calendar.getInstance();
				Calendar calendarTo = Calendar.getInstance();
				calendarFrom.setTimeInMillis(tempFromDate.getTime());
				calendarTo.setTimeInMillis(tempToDate.getTime());

				long dayFrom = calendarFrom.getTimeInMillis();
				long dayTo = calendarTo.getTimeInMillis();

				long timeInMil = dayTo - dayFrom;
				long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil, TimeUnit.MILLISECONDS));

				totalTime = Env.ZERO;
				totalTimeField.setValue("");
				if (isShortLeave) {
					BigDecimal diffMillis_b = BigDecimal.valueOf(timeInMil);
					totalTime = diffMillis_b.divide(((number_1000).multiply(number_60).multiply(number_60)), 1,
							BigDecimal.ROUND_HALF_UP);
					if (totalTime.compareTo(Env.ZERO) == 1) {
						System.out.println("totalHour " + totalTime);
						totalTimeField.setValue("" + totalTime + " hours");
					}

				}

				BigDecimal halfDay = new BigDecimal(0.5);

				if (tempFromDate.equals(tempToDate)) {
					if (Integer.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) > 0) {
						leaveNatureToHourField.setVisible(false);
						leaveDay = halfDay;
					} else if (Integer.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) > 0) {
						leaveNatureFromHourField.setVisible(false);
						leaveDay = halfDay;
					} else {

						leaveNatureFromHourField.setVisible(true);
						leaveNatureToHourField.setVisible(true);
						leaveDay = new BigDecimal(1);
					}
				} else {
					leaveNatureFromHourField.setVisible(true);
					leaveNatureFromHourField.setEnabled(true);
					leaveNatureToHourField.setEnabled(true);
					leaveNatureToHourField.setVisible(true);

					leaveDay = BigDecimal.valueOf(totalDayInMil);

					if (Integer.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.add(halfDay);
					}
					if (Integer.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.add(halfDay);
					}
					if (Integer.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) <= 0
							&& Integer.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) <= 0) {
						leaveDay = leaveDay.add(new BigDecimal(1));
					}
					if (Integer.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) > 0
							&& Integer.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.subtract(new BigDecimal(1));
					}
				}

				if (isShortLeave) {
					if (totalTime.compareTo(number_4_5) < 0) {
						leaveDay = halfDay;
					}
				}

				totalField.setValue(leaveDay + " Days");

				if (tempFromDate.after(tempToDate)) {
					FDialog.error(m_WindowNo, form, "Error", " Please Select leave period in correct format. ");
					LPTField.setValue(null);
					LPTHField.setValue(null);
					return;
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "Please Select leave period in correct format.", e);
		}

		if (isShortLeave) {
			leaveNatureFromHourField.setEnabled(false);
			leaveNatureToHourField.setEnabled(false);
		}
	}

	/******
	 * can not pick date more than 30 dayes private boolean PickDate01(){ if
	 * (LPFField.getValue() != null) { Calendar calendar = Calendar.getInstance();
	 * calendar.add(Calendar.DATE, -30);
	 * 
	 * if (tempFromDate.before(calendar.getTime())) { FDialog.error(m_WindowNo,
	 * this, "Error", "Can't pick date more than 30 dayes "); LPFField.setValue("
	 * "); return false; } } return true; }
	 ******/
	/**** can not pick date if salary processed **/
	private boolean PickDate() {

		if (hr_employee_id > 0 && objSaveLeaveList.size() > 0 && objSaveLeaveList != null) {
			for (int j = 0; j < objSaveLeaveList.size(); j++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(j);

				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");
				Date parsedDateFrom = null;
				try {
					parsedDateFrom = dateFormat.parse(line.get(1) + " 00:00:00.0");
				} catch (ParseException e1) {
					e1.printStackTrace();
				}

				Timestamp leaveDate = new Timestamp(parsedDateFrom.getTime());

				String sql = "select * from hr_attendance where hr_period_id in "
						+ "(select hr_period_id from hr_period " + "where ad_client_id = '" + AD_Client_ID + "' and '"
						+ leaveDate + "' between startdate and enddate)" + " and processed='Y' and hr_employee_id='"
						+ hr_employee_id + "' ";
				System.out.println("sql ::: " + sql);
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						return true;
					}
					rs.close();
					pstmt.close();

				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}

			}
		}
		return false;
	}

	/*
	 * private void LeaveRequest() { if (!leaveDay.equals(0) && listLeaveNature !=
	 * null) {
	 * CheckRequested(Integer.parseInt(listLeaveNature.getValue().toString()));
	 * leaveReq = this.CheckLeaveRequest(Integer.parseInt(listLeaveNature.getValue
	 * ().toString())); } }
	 */
	private boolean ReplacementValidity() {
		try {
			if (LPFField.getValue() != null || repLeaveDateField.getValue() != null) {

				SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
				// current date before 2 months
				Calendar currentDateBefore2Months = Calendar.getInstance();
				currentDateBefore2Months.add(Calendar.MONTH, -2);
				currentDateBefore2Months.add(currentDateBefore2Months.DATE, -1);
				Date d = currentDateBefore2Months.getTime();

				if (tempFromDate == null) {
					tempFromDate = (Timestamp) LPFField.getValue();
				}
				if (tempRPLDate == null) {
					tempRPLDate = (Timestamp) repLeaveDateField.getValue();
				}
				if (tempFromDate != null && tempRPLDate != null) {

					String dateFromString = sdf.format(tempFromDate);
					Date dateFrom = sdf.parse(dateFromString);

					Calendar repDate = Calendar.getInstance();
					repDate.setTime(tempRPLDate);
					repDate.add(Calendar.MONTH, 2);
					Date rpdate = repDate.getTime();
					if (dateFrom.after(rpdate)) {
						FDialog.error(m_WindowNo, form, "Error", "Your from date can not take more than 2 months");
						LPFField.setValue(" ");
						return false;
					}
				}
				if (tempRPLDate != null) {
					String dateString = sdf.format(tempRPLDate);
					Date date = sdf.parse(dateString);
					if (date.before(d)) {
						FDialog.error(m_WindowNo, form, "Error",
								"Your replacement leave can not take more than 2 months");
						repLeaveDateField.setValue(" ");
						return false;
					}
				}
				// ========================
				for (int i = 0; i < objSaveLeaveList.size(); i++) {

					MLeaveApplication ObjLeaveApp = null;
					Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
					if (line.get(9).toString().equals("Approved") || line.get(9).toString().equals("Pending")) {

						ObjLeaveApp = new MLeaveApplication(Env.getCtx(), Integer.parseInt(line.get(8).toString()),
								get_TrxName());

						DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
						Timestamp rplLeave = null;
						if (line.get(7).toString() != null && !line.get(7).toString().isEmpty()
								&& !line.get(7).toString().contains(" ")) {

							Date rplDate = formatter.parse(line.get(7).toString() + " 00:00:00.0");
							rplLeave = new Timestamp(rplDate.getTime());

							// if(rplLeave==tempRPLDate) {
							System.out.println("test: " + rplLeave.equals(tempRPLDate));
							if (rplLeave.equals(tempRPLDate)) {
								FDialog.error(m_WindowNo, form, "Error", "Your replacement leave already taken");
								repLeaveDateField.setValue(" ");
								return false;
							}

						}
					}
				}
				// ==========================

			}
		} catch (Exception e) {
			return false;
		}

		return true;
	}

	private boolean OrgRepalceLVDuration() {

		// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = "select * from hr_employee as emp left join ad_org as org on org.ad_org_id = emp.ad_org_id left join ad_orgtype as otype on org.ad_org_id = otype.ad_org_id where ad_orgtype_id in(1000001,1000002,1000003,1000006,1000008,1000011,1000012,1000013,1000014) AND emp.hr_employee_id='"
				+ hr_employee_id + "'";

		// String
		// sql1="select * from ad_orgtype where ad_orgtype_id
		// in(1000001,1000002,1000003,1000006,1000008,1000011,1000012,1000013,1000014)";

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return false;
			}
			rs.close();
			pstmt.close();
			return true;

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}
	}

	private boolean RPLeave() {
		boolean rplaceDuration = OrgRepalceLVDuration();
		if (rplaceDuration) {
			boolean valid = this.ReplacementValidity();
			return valid;
		} else
			return false;
	}

	@Override
	public void valueChange(ValueChangeEvent evt) {

		String name = evt.getPropertyName();
		// Object value1 = evt.getOldValue();

		Object value = evt.getNewValue();
		Object value2 = empField.getValue();

		if (name.equals("C_BPartner_ID")) {
		}
		if (((String) name).equals("HR_Employee_ID")) {
			if (value != null) {
				int HR_Employee_ID = (Integer) value;

				updateSupervisorRelatedEntry(HR_Employee_ID);

			} else {
				desigField2.setValue(null);
				supervisor_id = 0;

				m_Super_HR_Employee_ID = 0;
				m_Super_C_BPartner_ID = 0;

			}
		}
		if (name.equals("dateFrom")) {
			if (value == null)
				return;

			boolean replacement = false;
			boolean replaceLV = false;
			tempFromDate = (Timestamp) LPFField.getValue();
			tempToDate = (Timestamp) LPTField.getValue();
			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			listLeaveNature = leaveNatureField.getSelectedItem();

			// if(!gender.contains("M")) {
			// if (Integer.parseInt(listLeaveNature.getValue().toString()) == 10) {
			ListItem listItembankAcc = leaveNatureField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			int lv_type_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				lv_type_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			if (lv_type_ID > 0) {
				X_T_HR_LeaveType lvtype = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);

				if (lvtype.getValue().equals("RLV")) {
					replacement = true;
					if (tempRPLDate == null) {
						FDialog.error(m_WindowNo, form, "Error", "Please fill Compensatory leave date first");
						LPFField.setValue("");
						return;
					} else {
						tempFromDate = (Timestamp) LPFField.getValue();
						if (tempFromDate.before(tempRPLDate) || tempFromDate.equals(tempRPLDate)) {
							FDialog.error(m_WindowNo, form, "Error", "Can not pick date before replacement leave date");
							LPFField.setValue("");
							return;
						}
						replaceLV = RPLeave();

					}
				}
			}

			if (replacement) {
				if (replaceLV) {
					if (updateIndex < 0) {
						// boolean datePick = this.PickDate();
						// if (datePick) {
						boolean checked = CheckLeaveDate((Timestamp) LPFField.getValue());
						if (checked) {
							tempFromDate = (Timestamp) LPFField.getValue();
							LPFField.setValue(tempFromDate);
							this.DaysCalculation();
						} else {
							LPFField.setValue(" ");
						}
						// }
					} else if (updateIndex > -1) {
						if (tempToDate != null && tempFromDate != null) {
							boolean checked = CheckLeaveDateUpdate((Timestamp) LPTField.getValue(),
									(Timestamp) LPFField.getValue(), updateIndex);

							if (checked) {
								tempToDate = (Timestamp) LPTField.getValue();
								// LPTField.setValue(tempToDate);

							} else {
								LPTField.setValue(" ");
							}
						}

						DaysCalculation();
					} else {

						tempFromDate = (Timestamp) LPFField.getValue();
						LPFField.setValue(tempFromDate);
						// this.LeaveRequest();
					}
				}
			}

			// this.LeaveRequest();
		} else if (name.equals("dateTo")) {
			if (LPFField.getValue() == null || LPFField.getValue().equals("")) {
				// FDialog.error(m_WindowNo, form, "Error", "Please fill period from date
				// first");
				// LPTField.setValue("");
				// return;
			} else {
				if (updateIndex > -1) {

					if (tempToDate != null && tempFromDate != null) {
						boolean checked = CheckLeaveDateUpdate((Timestamp) LPTField.getValue(),
								(Timestamp) LPFField.getValue(), updateIndex);

						if (checked) {
							tempToDate = (Timestamp) LPTField.getValue();
							LPTField.setValue(tempToDate);

						} else {
							LPTField.setValue(" ");
						}
					}
				} else {

					tempToDate = (Timestamp) LPTField.getValue();
					LPTField.setValue(tempToDate);
					// this.LeaveRequest();
				}

				this.DaysCalculation();
			}
		} else if (name.equals("dateToH")) {
			this.DaysCalculation();
		} else if (name.equals("RPLeave")) {

			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			RPLeave();

		}

	}

	private void updateSupervisorRelatedEntry(int HR_Employee_ID) {

		MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, null);
		// ===========getuserofPersonalrole
		if (emp.getC_BPartner_ID() > 0) {
			int C_Bpartner_ID = emp.getC_BPartner_ID();
			m_Super_HR_Employee_ID = HR_Employee_ID;
			m_Super_C_BPartner_ID = C_Bpartner_ID;
			supervisor_id = getPersonalUserID(C_Bpartner_ID);
			// MBPartner partner = new MBPartner (Env.getCtx(),C_Bpartner_ID,null );
			if (supervisor_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Supervisor User ID not found with role 'Payroll Personal Information' .");
				return;
			}
			String desg = getdesignation(C_Bpartner_ID);
			desigField2.setValue(desg);

			// =============update pending list
			if (objSaveLeaveList.size() > 0) {
				ClearLeaveListPanel();
				del_selectionList.clear();
				edit_selectionList.clear();
				edt_selectionList.clear();
				MBPartner partner = new MBPartner(Env.getCtx(), m_Super_C_BPartner_ID, null);
				for (int i = 0; i < objSaveLeaveList.size(); i++) {
					Vector leaveLists = (Vector) objSaveLeaveList.get(i);

					if (leaveLists.get(9).toString().equals(" ")) {
						leaveLists.set(11, partner.getName());
						leaveLists.set(12, desg);
						leaveLists.set(13, HR_Employee_ID);
						objSaveLeaveList.set(i, leaveLists);
					}

					if (updateIndexList.contains(i) && leaveLists.get(9).toString().equals("Pending")) {

						// ==============================
						leaveLists.set(11, partner.getName());
						leaveLists.set(12, desg);
						leaveLists.set(13, HR_Employee_ID);
						leaveLists.add(supervisor_id);
						objSaveLeaveList.set(i, leaveLists);
					}
				}

				AddLeaveListDetails();
				RearrangeList();
				Reset();
			}
			// ===================================

		}

	}

	private int deletePrev(int leaveApplicationID) {
		String sql = "DELETE FROM " + MLeaveApplication.Table_Name + " WHERE T_LeaveApplication_ID  = "
				+ leaveApplicationID;
		int no = DB.executeUpdateEx(sql, get_TrxName());
		return no;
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

	private String getdesignation(int C_BPartner_ID) {

		String desg = "";
		String sql = "Select Distinct job.name as desig,  dept.name as dept , job.jobcant "
				+ "				from 	hr_employee emp  "
				+ "				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+ "				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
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

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();

		if (source == leaveNatureField) {

			// ===========replacementDatefield enable
			ListItem listItembankAcc = leaveNatureField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			int lv_type_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				lv_type_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}

			if (lv_type_ID > 0) {
				X_T_HR_LeaveType lvtype = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
				String lvtypeVal = lvtype.getValue();

				if (lvtypeVal.equals("RLV") || lvtypeVal.equals("MRL") || lvtypeVal.equals("PAL") ) {
					openExtraDateField(true);

					if (lvtypeVal.equals("MRL")) {
						repLeaveDateLabel.setValue("Marriage Date *");
					}else if (lvtypeVal.equals("PAL")) {
						repLeaveDateLabel.setValue("Child Birth Date *");
					} else {
						repLeaveDateLabel.setValue("Replacement leave Date *");
					}
				} else {
					openExtraDateField(false);
					tempRPLDate = null;
				}

				// short leave
				isShortLeave = false;
				Timestamp now = new Timestamp(System.currentTimeMillis());
				if (lvtypeVal.equals("SLV")) {
					opentimefield(now, true, lvtypeVal);
					isShortLeave = true;
				} else if (lvtypeVal.equals("OSL")) {
					// opentimefield(null,true,lvtypeVal);
					opentimefield(null, false, lvtypeVal);
				} else {
					opentimefield(null, false, lvtypeVal);
				}
				// end
			}

		} else if (source == leaveNatureFromHourField) {
			if (LPFField.getValue() != null) {
				leaveFromHour = leaveNatureFromHourField.getSelectedItem();
				DaysCalculation();
			} else {
				FDialog.error(m_WindowNo, form, "Error", "Please select date from first");
				leaveNatureFromHourField.setSelectedIndex(0);
				return;
			}

		} else if (source == leaveNatureToHourField) {
			if (LPTField.getValue() != null) {
				leaveToHour = leaveNatureToHourField.getSelectedItem();
				DaysCalculation();
			} else {
				FDialog.error(m_WindowNo, form, "Error", "Please select date to first");
				leaveNatureToHourField.setSelectedIndex(0);
				return;
			}

		} else if (source == addNew) {
			AddLeaveItemList();
		} else if (source == reset) {
			Reset();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (objSaveLeaveList.size() > 0) {
				move_isCheck();
			} else {
				FDialog.error(m_WindowNo, form, "Error", "Please add leave list first");
				return;
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

		else if (source instanceof Button) {
			if (del_selectionList.size() > 0) {
				cmd_selection(source, "Del");
			}
			if (edit_selectionList.size() > 0) {
				cmd_selection(source, "Edit");
			}
			if (edt_selectionList.size() > 0) {
				cmd_selection(source, "EditSuper");
			}
			
			if (source == bFile) {

				if (m_attachment == null) {

					int user_ID = Env.getAD_User_ID(Env.getCtx());
					int min = 100;
					int max = 1000;
					System.out.println("Random value in int from " + min + " to " + max + ":");
					int random_int = (int) Math.floor(Math.random() * (max - min + 1) + min);
					System.out.println(random_int);
					String uu = "" + user_ID;
					String uid = uu.substring(3, 6);
					tempRecord_ID = Integer.parseInt(random_int + "" + uid);

					m_attachment = new MAttachmentExt(Env.getCtx(), MLeaveApplication.Table_ID, tempRecord_ID, null);
					m_attachment.setTextMsg("Must Delete If not save");
					if (!m_attachment.save())
						m_attachment = null;
					System.out.println("" + tempRecord_ID);
				}

				else {
					int db_Attachment_ID = getAD_Attachment_ID(m_attachment.getAD_Attachment_ID());
					if (db_Attachment_ID <= 0) {
						m_attachment = new MAttachmentExt(Env.getCtx(), MLeaveApplication.Table_ID, tempRecord_ID, null);
						m_attachment.setTextMsg("Must Delete If not save");
						if (!m_attachment.save())
							m_attachment = null;
						System.out.println("" + tempRecord_ID);
					}

				}

				if (m_attachment.getAD_Attachment_ID() > 0) {
					WAttachmentExt atch = new WAttachmentExt(m_WindowNo, m_attachment.getAD_Attachment_ID(), MLeaveApplication.Table_ID,
							tempRecord_ID, null);
					atch.setWidth("60%");
					atch.setHeight("60%");
				}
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

			desigField2.setValue(null);
			supervisor_id = 0;

			m_Super_HR_Employee_ID = 0;
			m_Super_C_BPartner_ID = 0;

			if (forwardTo_ID > 0) {
				updateSupervisorRelatedEntry(forwardTo_ID);
			}
		} 

	}

	private void opentimefield(Timestamp date, boolean visible, String lvtype) {
		row1WS.setVisible(visible);
		LPFField.setValue(date);
		LPTField.setValue(date);
		LPFHField.setValue(date);
		LPTHField.setValue(date);
		this.DaysCalculation();

		if (lvtype.equals("OSL")) {

		}
	}

	private BigDecimal TotalPresentDays( ) {
		Calendar calendar = Calendar.getInstance();
		 // First date of this year
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        Date firstDate = calendar.getTime();
        Timestamp firstDate_ts=new Timestamp(firstDate.getTime());  
        // Last date of this year
        calendar.set(Calendar.MONTH, Calendar.DECEMBER);
        calendar.set(Calendar.DAY_OF_MONTH, 31);
        Date lastDate = calendar.getTime();
        Timestamp lastDate_ts=new Timestamp(lastDate.getTime());  
        //
 		String sqlPresentDays = (" select count(Distinct trunc(minentry)) from HR_HOSwSummery"+
				   " where   trunc(minentry) "+
				   " between '"+firstDate_ts+"'::date  and '"+lastDate_ts+"'::date "+
				   " and work_no = '"+empVal+"'"+
				   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
			
		BigDecimal presentDays=DB.getSQLValueBD(get_TrxName(),sqlPresentDays);
	
		return presentDays;

	}

	private boolean IsEncashment() {

		String sql = "select 1 from hr_process as pro join hr_movement as mov on mov.hr_process_id = pro.hr_process_id where mov.c_bpartner_id='"
				+ m_C_BPartner_ID + "' AND name like '%Annual Leave%'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return true;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}
		return false;
	}

	private void ClearLeaveListPanel() {
		// grpLeaveListDetSelectionPanel.getChildren().clear();
		parameterLeaveListDetPanel.getChildren().clear();
		parameterLeaveLayoutDynSelection.getChildren().clear();
		row1DynSelection.getChildren().clear();
		rowsDynSelection.getChildren().clear();
	}

	private void ClearItem() {
		objSaveLeaveList.clear();
		del_selectionList.clear();
		edit_selectionList.clear();
		// ==========for supervisor==========
		edt_selectionList.clear();
		superList.clear();
		superdesgList.clear();
		updateIndexList.clear();
		// =======================
	}

	int countDeelete = 0;

	private void cmd_selection(Object source, String type) {
		if (type == "Del") {

			for (int i = 0; i < del_selectionList.size(); i++) {
				if (source == del_selectionList.get(i)) {
					String test = ((Button) source).getLabel();

					if (!test.equals("Rejected") && !test.equals("Pending") && !test.equals("Approved")) {

						countDeelete = i;
						try {
							FDialog.ask(m_WindowNo, form, "", "Do You Want To Delete?", new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
										try {
											DeleteItemFromLeaveListPanel(countDeelete);
										} catch (Exception e) {
											System.out.println(e.getMessage());
										}
									} else {
										return;
									}
								}
							});
						} catch (Exception e) {
							System.out.println(e.getMessage());
						}
						/*
						 * boolean ask = FDialog.ask(m_WindowNo, form,"Do You Want To Delete?"); if
						 * (ask) { this.DeleteItemFromLeaveListPanel(i); }
						 */
					}
				}
			}
		} else if (type == "Edit") {
			for (int i = 0; i < edit_selectionList.size(); i++) {
				if (source == edit_selectionList.get(i)) {
					UpdateItemFromLeaveListPanel(i);
				}
			}
		}

		else if (type == "EditSuper") {

			for (int i = 0; i < edt_selectionList.size(); i++) {
				if (source == edt_selectionList.get(i)) {
					editSuperVisor(i);
				}
			}

		}
	}

	int currentUpdateIndex = -1;

	private void editSuperVisor(int indexSuper) {
		if (objSaveLeaveList.size() > 0) {
			try {
				// objSaveLeaveList.remove(updIndex);
				// this.AddLeaveListDetails ();
				leaveApplicationID = 0;
				Vector leaveLists = (Vector) objSaveLeaveList.get(indexSuper);
				// updateSupervisorIndex= indexSuper;

				updateIndexList.add(indexSuper);
				currentUpdateIndex = indexSuper;

				leaveApplicationID = Integer.parseInt(leaveLists.get(8).toString());
				String status = leaveLists.get(9).toString();

				int supervisor_ID = Integer.parseInt(leaveLists.get(13).toString());

				if (status.equals("Pending")) {
					MHREmployee emp = new MHREmployee(Env.getCtx(), supervisor_ID, null);
					bpartnerSearch.setValue(supervisor_ID);
					if (emp.getC_BPartner_ID() > 0) {
						int C_Bpartner_ID = emp.getC_BPartner_ID();
						String desg = getdesignation(C_Bpartner_ID);
						desigField2.setValue(desg);
					}
				}

			} catch (Exception e) {
				System.out.println(e.getMessage());
			}
		}
	}

	private void UpdateItemFromLeaveListPanel(int updIndex) {
		if (objSaveLeaveList.size() > 0) {
			try {
				leaveApplicationID = 0;
				this.updateIndex = updIndex;
				Vector leaveLists = (Vector) objSaveLeaveList.get(updIndex);

				int entered_lv_type_ID = Integer.parseInt(leaveLists.get(14).toString());
				int selectindex = findindexfromlist(entered_lv_type_ID);
				String lvtype = leaveLists.get(0).toString();

				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");

				if (leaveLists.get(7).toString() != "" && gender.contains("M")
						&& !leaveLists.get(7).toString().contains(" ")) {

					openExtraDateField(true);

					Date parsedDateReplace = dateFormat.parse(leaveLists.get(7) + " 00:00:00.0");
					Timestamp storeDatedReplace = new Timestamp(parsedDateReplace.getTime());
					repLeaveDateField.setValue(storeDatedReplace);

					leaveNatureField.setSelectedIndex(selectindex);

				} else {

					leaveNatureField.setSelectedIndex(selectindex);
					if (lvtype.equals("RLV")) { // if (LeaveCat == 10) {
						openExtraDateField(true);

						Date parsedDateReplace = dateFormat.parse(leaveLists.get(7) + " 00:00:00.0");
						Timestamp storeDatedReplace = new Timestamp(parsedDateReplace.getTime());
						repLeaveDateField.setValue(storeDatedReplace);
					} else {
						openExtraDateField(false);
					}
				}

				Date parsedDateFrom = dateFormat.parse(leaveLists.get(1) + " 00:00:00.0");
				Timestamp storeDatedFrom = new Timestamp(parsedDateFrom.getTime());

				LPFField.setValue(storeDatedFrom);
				int fromHour = Integer.parseInt(leaveLists.get(2).toString());
				leaveNatureFromHourField.setSelectedIndex(fromHour);

				Date parsedDateTp = dateFormat.parse(leaveLists.get(3) + " 00:00:00.0");
				Timestamp storeDatedTo = new Timestamp(parsedDateTp.getTime());

				LPTField.setValue(storeDatedTo);
				int toHour = Integer.parseInt(leaveLists.get(4).toString());
				leaveNatureToHourField.setSelectedIndex(toHour);
				purposeField.setValue(leaveLists.get(6).toString());

				tempFromDate = (Timestamp) LPFField.getValue();
				tempToDate = (Timestamp) LPTField.getValue();
				leaveApplicationID = Integer.parseInt(leaveLists.get(8).toString());

				/*
				 * Short Leave
				 */
				LPFHField.setValue(null);
				LPTHField.setValue(null);
				if (lvtype.equals("SLV") || lvtype.equals("OSL")) {
					Timestamp timeFrom = (Timestamp) leaveLists.get(15);
					Timestamp timeto = (Timestamp) leaveLists.get(16);

					LPFHField.setValue(timeFrom);
					LPTHField.setValue(timeto);

					row1WS.setVisible(true);
				} else {
					row1WS.setVisible(false);
				}
				// end
				DaysCalculation();
				// end
				addNew.setLabel("Update List");
				// this.DeleteItemFromLeaveListPanel(updIndex);
			} catch (ParseException e) {
				System.out.println(e.getMessage());
			}
		}
	}

	private void openExtraDateField(boolean on) {
		repLeaveDateField.setVisible(on);
		repLeaveDateLabel.setVisible(on);
	}

	private int findindexfromlist(int entered_lv_type_ID) {

		int index = 0;

		for (int i = 0; i < leaveKeyNamePairList.length; i++) {
			int lv_type_ID = leaveKeyNamePairList[i].getKey();

			if (lv_type_ID == entered_lv_type_ID) {
				index = i;
				return index;
			}
		}
		return index;
	}

	private void DeleteItemFromLeaveListPanel(int deleteIndex) {
		ClearLeaveListPanel();
		if (objSaveLeaveList.size() > 0) {
			objSaveLeaveList.remove(deleteIndex);
			del_selectionList.clear();
			edit_selectionList.clear();
			// ==========for supervisor==========
			edt_selectionList.clear();
			superList.clear();
			superdesgList.clear();
			// =======================
			AddLeaveListDetails();
			RearrangeList();
			// CheckRequested();
			Reset();
		}
	}

	private void RearrangeList() {
		boolean isRejected = false;
		for (int i = 0; i < objSaveLeaveList.size(); i++) {
			Vector<?> leaveLists = (Vector<?>) objSaveLeaveList.get(i);
			addedlvtype = "";
			int entered_lv_type_ID = Integer.parseInt(leaveLists.get(14).toString());
			X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
			String leaveCat = lvt.getName();

			if (tempRPLDate != null) {
				dynRowLeaveType = new Label(leaveCat.concat(" (").concat(leaveLists.get(7).toString()).concat(")"));
			} else {
				dynRowLeaveType = new Label(leaveCat);
			}

			dynRowFromDate = new Label();
			dynRowFromDate.setValue(leaveLists.get(1).toString());
			String hourFrom = getHourTypeAsString(Integer.parseInt(leaveLists.get(2).toString()));

			dynRowFromDateHour = new Label();
			dynRowFromDateHour.setValue(hourFrom);

			dynRowToDate = new Label();
			dynRowToDate.setValue(leaveLists.get(3).toString());

			dynRowToDateHour = new Label();
			String hourTo = getHourTypeAsString(Integer.parseInt(leaveLists.get(4).toString()));
			dynRowToDateHour.setValue(hourTo);

			dynRowLeaveDay = new Label();
			dynRowLeaveDay.setValue(leaveLists.get(5).toString());

			dynRowremakrs = new Textbox();
			dynRowremakrs.setMultiline(true);
			dynRowremakrs.setReadonly(true);
			dynRowremakrs.setValue(leaveLists.get(6).toString());
			dynRowremakrs.setMultiline(true);
			dynRowremakrs.setWidth("100%");

			row1DynSelection = rowsDynSelection.newRow();
			row1DynSelection.appendChild(dynRowLeaveType);
			row1DynSelection.appendChild(dynRowFromDate);
			// row1DynSelection.appendChild(dynRowFromDateHour);
			row1DynSelection.appendChild(dynRowToDate);
			// row1DynSelection.appendChild(dynRowToDateHour);
			row1DynSelection.appendChild(dynRowLeaveDay);
			row1DynSelection.appendChild(dynRowremakrs);

			if (Integer.parseInt(leaveLists.get(8).toString()) > 0) {

				delete = new Button(leaveLists.get(9).toString());
				if (leaveLists.get(10) == null) {
					update = new Button(" ");
				} else {
					// update = new Button(leaveLists.get(10).toString());
					rejectDescription = new Textbox();
					rejectDescription.setValue(leaveLists.get(10).toString());
					rejectDescription.setMultiline(true);
					rejectDescription.setReadonly(true);
					rejectDescription.setWidth("100%");
					isRejected = true;
				}
				delete.setTooltiptext(leaveLists.get(9).toString());
			} else {
				delete = new Button("Del");
				update = new Button("Edit");

				delete.setTooltiptext("Delete request.");
				update.setTooltiptext("Update request.");
			}
			delete.addEventListener(Events.ON_CLICK, this);
			// cancel.addEventListener(Events.ON_CLICK,this);
			delete.setStyle("font-weight:bold;color:#380000");// font-size:11px;
			row1DynSelection.appendChild(delete);
			del_selectionList.add(delete);

			// row1DynSelection.appendChild(update);
			if (isRejected) {
				row1DynSelection.appendChild(rejectDescription);
				// rejectDescription.setStyle("font-size:11px;");
				edit_selectionList.add(new Button());
				isRejected = false;
			} else {
				update.addEventListener(Events.ON_CLICK, this);
				update.setStyle("font-weight:bold;color:#380000");// font-size:11px;
				row1DynSelection.appendChild(update);
				edit_selectionList.add(update);

				if (Integer.parseInt(leaveLists.get(8).toString()) > 0) {
					update.setEnabled(false);
					delete.setEnabled(false);
				}
			}

			// ============for supervisor
			Label SLabel;// = new Label("");
			Label SDLabel;// = new Label("");
			Button edt;
			if (leaveLists.get(11).toString() != null && !leaveLists.get(11).toString().isEmpty()) {

				SLabel = new Label();
				SLabel.setValue(leaveLists.get(11).toString());
				SDLabel = new Label();
				SDLabel.setValue(leaveLists.get(12).toString());

			} else {

				SLabel = new Label();
				SDLabel = new Label();
			}
			if (leaveLists.get(9).toString().equals("Pending") || leaveLists.get(9).toString().equals(" ")) {
				edt = new Button("Edit Supervisor");
			} else {
				edt = new Button();
				edt.setEnabled(false);
			}
			edt.addEventListener(Events.ON_CLICK, this);
			edt.setStyle("font-weight:bold;color:#380000;width:110px");// font-size:11px;
			row1DynSelection.appendCellChild(SLabel, 1);
			row1DynSelection.appendCellChild(SDLabel, 1);
			// row1DynSelection.appendCellChild(edt, 1);
			edt_selectionList.add(edt);
			// =======================
			addedlvtype = lvt.getValue();
			updateRequestedData(addedlvtype);

		}

	}

	private int getHRAdmin() {

		int hR_Admin_ID = 0;
		String sql = "select emp.hr_employee_id\r\n" + "from ad_user usr\r\n"
				+ "join ad_user_roles urole on (urole.ad_user_id= usr.ad_user_id)\r\n"
				+ "join ad_role role on(urole.ad_role_id = role.ad_role_id)\r\n"
				+ "join c_bpartner bp on(usr.c_bpartner_id= bp.c_bpartner_id)\r\n"
				+ "join hr_employee emp on(emp.c_bpartner_id=bp.c_bpartner_id)\r\n" + "where role.name ='HR Admin'\r\n"
				+ "and role.isactive='Y' and usr.isactive='Y'\r\n" +
				// "and usr.value like '%hr%'\r\n" +
				"and usr.name like '%hrliton%'\r\n" + "order by usr.ad_user_id";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				hR_Admin_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//

		return hR_Admin_ID;

	}

	/*
	 * private String getLeaveTypeAsString(int index) { String result = null; if
	 * (index == 2) { result = "Medical Leave"; } else if (index == 3) { result =
	 * "Casual Leave"; } else if (index == 4) { result = "Other Leave (Paid)"; }
	 * else if (index == 5) { result = "Other Leave (Unpaid)"; } else if (index ==
	 * 6) { result = "Maternity Leave"; } else if (index == 1) { result =
	 * "Annual Leave"; } /*else if (index == 7) { result = "Casual Late Leave"; }
	 * else if (index == 8) { result = "Unpaid Late Leave"; } //block end else if
	 * (index == 10) { result = "Compensatory Leave"; } return result; }
	 */

	private String getHourTypeAsString(int index) {
		String hour = null;
		if (index == 1) {
			hour = "1st Hour";
		} else if (index == 2) {
			hour = "2nd Hour";
		}
		return hour;
	}

	private boolean CheckLeaveDate(Timestamp date) {
		try {
			for (int i = 0; i < objSaveLeaveList.size(); i++) {
				Vector list = (Vector) objSaveLeaveList.get(i);
				BigDecimal lDay = new BigDecimal(list.get(5).toString());
				BigDecimal dayCom = new BigDecimal(0.5);

				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");
				Date parsedDate = dateFormat.parse(list.get(1).toString() + " 00:00:00.0");
				Timestamp storeDatedfrom = new Timestamp(parsedDate.getTime());

				Date parsedDateTo = dateFormat.parse(list.get(3).toString() + " 00:00:00.0");
				Timestamp storeDatedTo = new Timestamp(parsedDateTo.getTime());				

				if (date.after(storeDatedfrom) && date.before(storeDatedTo) && !lDay.equals(dayCom)
				// && (list.get(9) == null || list.get(9).toString().contains(" ") ||
				// list.get(9).toString().isEmpty())
						&& !list.get(9).toString().equals("Rejected")) {
					FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
					return false;
				}
				//
				if (storeDatedTo.after(date) && (list.get(9) == null || list.get(9).toString().contains(" ")
						|| list.get(9).toString().isEmpty()) && !list.get(9).toString().equals("Rejected")) {
					FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
					return false;
				} else if (storeDatedTo.equals(date) && !lDay.equals(dayCom)
						&& !list.get(9).toString().equals("Rejected")) {
					FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
					return false;
				} else if (storeDatedTo.equals(date) && lDay.equals(dayCom)
						&& !list.get(9).toString().equals("Rejected")) {
					if (lDay.compareTo(new BigDecimal(1)) == -1) {

						int leaveHour = 0;
						if (Integer.parseInt(list.get(2).toString()) != 0) {
							leaveHour = Integer.parseInt(list.get(2).toString());
							leaveNatureFromHourField.setDisabled(true);
						} else if (Integer.parseInt(list.get(4).toString()) != 0) {
							leaveHour = Integer.parseInt(list.get(4).toString());
							leaveNatureFromHourField.setDisabled(true);
						}

						if (leaveHour == 1 && Integer
								.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
							return false;
						} else if (Integer
								.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 1
								&& leaveHour == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
							return false;
						} else if (leaveHour == 2 && Integer
								.parseInt(leaveNatureToHourField.getSelectedItem().getValue().toString()) == 2) {
							FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
							return false;
						} else if (Integer
								.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 2
								&& leaveHour == 2) {
							FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
							return false;
						}
					} else {
						FDialog.error(m_WindowNo, form, "Error", "Already take a half day leave");
						return false;
					}
				}
				//
			}
		} catch (ParseException e) {
			System.out.println(e.getMessage());
		}
		return true;
	}

	private boolean CheckLeaveDateUpdate(Timestamp dateTo, Timestamp dateFrom, int uIndex) {
		try {
			for (int i = 0; i < objSaveLeaveList.size(); i++) {
				if (i != uIndex) {
					Vector list = (Vector) objSaveLeaveList.get(i);
					BigDecimal lDay = new BigDecimal(list.get(5).toString());
					BigDecimal dayCom = new BigDecimal(0.5);
					SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss.SSS");
					Date parsedDate = dateFormat.parse(list.get(1).toString() + " 00:00:00.0");
					Timestamp storeDated = new Timestamp(parsedDate.getTime());

					Date parsedDateTo = dateFormat.parse(list.get(3).toString() + " 00:00:00.0");
					Timestamp storeDatedTo = new Timestamp(parsedDateTo.getTime());

					if (uIndex < i) {
						if (storeDated.before(dateTo) && (list.get(9) == null || list.get(9).toString().contains(" ")
								|| list.get(9).toString().isEmpty())) {
							FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateTo) && !lDay.equals(dayCom)
								&& !list.get(9).toString().equals("Rejected")) {
							FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateTo) && lDay.equals(dayCom)
								&& !list.get(9).toString().equals("Rejected")) {
							if (leaveDay.compareTo(new BigDecimal(1)) == -1) {

								int leaveHour = 0;
								if (Integer.parseInt(list.get(2).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(2).toString());
									leaveNatureFromHourField.setDisabled(true);
								} else if (Integer.parseInt(list.get(4).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(4).toString());
									leaveNatureFromHourField.setDisabled(true);
								}

								if (leaveHour == 1 && Integer.parseInt(
										leaveNatureToHourField.getSelectedItem().getValue().toString()) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 1
										&& leaveHour == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (leaveHour == 2 && Integer.parseInt(
										leaveNatureToHourField.getSelectedItem().getValue().toString()) == 2) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 2
										&& leaveHour == 2) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								}
							}

							else {
								FDialog.error(m_WindowNo, form, "Error", "Already take a half day leave");
								return false;
							}
						}
					}
					if (uIndex > i) {
						if (storeDatedTo.after(dateFrom)
								&& (list.get(9) == null || list.get(9).toString().contains(" ")
										|| list.get(9).toString().isEmpty())
								&& !list.get(9).toString().equals("Rejected")) {
							FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
							return false;
						} else if (storeDatedTo.equals(dateFrom) && !lDay.equals(dayCom)
								&& !list.get(9).toString().equals("Rejected")) {
							FDialog.error(m_WindowNo, form, "Error", "Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateFrom) && lDay.equals(dayCom)
								&& !list.get(9).toString().equals("Rejected")) {
							if (leaveDay.compareTo(new BigDecimal(1)) == -1) {

								int leaveHour = 0;
								if (Integer.parseInt(list.get(2).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(2).toString());
									leaveNatureFromHourField.setDisabled(true);
								} else if (Integer.parseInt(list.get(4).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(4).toString());
									leaveNatureFromHourField.setDisabled(true);
								}

								if (leaveHour == 1 && Integer.parseInt(
										leaveNatureToHourField.getSelectedItem().getValue().toString()) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 1
										&& leaveHour == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (leaveHour == 2 && Integer.parseInt(
										leaveNatureToHourField.getSelectedItem().getValue().toString()) == 2) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField.getSelectedItem().getValue().toString()) == 2
										&& leaveHour == 2) {
									FDialog.error(m_WindowNo, form, "Error", "Can not take leave in same hour");
									return false;
								}
							}

							else {
								FDialog.error(m_WindowNo, form, "Error", "Already take a half day leave");
								return false;
							}
						}
					}
				}
			}
		} catch (ParseException e) {
			System.out.println(e.getMessage());
		}
		return true;
	}

	private KeyNamePair[] getLeaveListKey() {
		String sql = "" + "SELECT hrlv.t_HR_LeaveType_ID  , hrlv.name  FROM  t_HR_LeaveType hrlv  "
				+ "WHERE   hrlv.isActive='Y'  AND hrlv.AD_Client_ID= " + AD_Client_ID
				+ " and exists (select 1 from T_HR_LeaveTypeLine hrl where hrl.t_HR_LeaveType_ID = hrlv.t_HR_LeaveType_ID "
				+ " and hrl.employmentstatus = '" + empStatus + "'  ) " + " ORDER BY hrlv.Name"; // 17 June 09
		return DB.getKeyNamePairs(sql, true);
	}

	private ArrayList<Object> getLeaveList() {

		ArrayList<Object> leaveListData = new ArrayList<Object>();
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		System.out.println(dateFormat.format(date));

		sql = new StringBuffer("");

		sql.append(
				"select name from AD_Ref_List where AD_Reference_ID=(select AD_Reference_ID from AD_Reference where name='Payroll Leave Type') order by AD_Ref_List_ID");

		// sql.append("select name from AD_Ref_List where AD_Reference_ID=(select
		// AD_Reference_ID from AD_Reference where name='Payroll Leave Type') order by
		// AD_Ref_List_ID");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objLeave = new Vector<Object>();
				objLeave.add(rs.getString(1));
				leaveListData.add(objLeave);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		System.out.println("data::" + leaveListData);
		return leaveListData;
	}

	private void move_isCheck() {
		try {

			if (empField.getValue() == null || empField.getValue().equals("")) {
				FDialog.error(m_WindowNo, form, "Error", "Enter Valid Employee Information.");
				return;
			}

			if (empIdField.getValue() == null || empIdField.getValue().equals("")) {
				FDialog.error(m_WindowNo, form, "Error", "Enter Valid Employee Id.");
				return;
			}

			// --Ayesha for checking role amount of supervisor @ 01dec2020
			if (supervisor_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Select Supervisor/Approver to whom you want to forward. May be Superviosr user ID missing.");
				// isEntered = false;
				return;
			}
			int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
			if (supervisor_id == AD_User_ID) {
				FDialog.error(m_WindowNo, form, "Error", " Please select corect supervisor to forward.");
				isEntered = false;
				return;
			}

			if (jobcant_employee < 11) {
				if (jobcant_super < jobcant_employee) {
					String sms = "<font color=red size=3>Selected supervisor has low-level Designation. </font> \n";
					FDialog.error(m_WindowNo, form, "Error",
							// "Select correct supervisor ");
							sms + " Please select upper-level supervisor to forward.");
					return;

				}
			}
			//

			for (int i = 0; i < objSaveLeaveList.size(); i++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
				if (line.get(9).toString().contains(" ") || line.get(9).toString().isEmpty()
						|| (line.get(9).toString().equals("Pending") && updateIndexList.size() > 0)) {
					DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
					Date date = formatter.parse(line.get(1).toString() + " 00:00:00.0");
					Timestamp FromDate = new Timestamp(date.getTime());

					String isPeriodOpen1 = isPeriodOpen(FromDate);
					if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
						isPeriodOpen1 = "Period for Leave Date is not opened yet,Can not continue. <br>" + isPeriodOpen1
								+ "; Date: " + FromDate;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
						return;
					}
				}
			}

			boolean isApproved = false;
			MUser user = new MUser(Env.getCtx(), supervisor_id, null);
			MRole[] roles = getRoles(supervisor_id);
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
				// isEntered = false;
				return;
			}

			// Leave Application doctype
			C_DocType_ID = getDoctype("Leave Application");
			if (C_DocType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "'Leave Application' Document Type not found");
				// isEntered = false;
				return;
			}
			// end

			boolean result = CheckCapableLeave("");
			if (!result) {
				FDialog.error(m_WindowNo, form, "Error", "Can not take leave because of available leave limited.");
				return;
			} else {
				boolean presentMonth = PickDate();
				if (!presentMonth) {
					try {
						FDialog.ask(m_WindowNo, form, "", "Do You Want To Save?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										cmd_save();
									} catch (Exception e) {
										System.out.println(e.getMessage());
									}
								} else {
									return;
								}
							}
						});
					} catch (Exception e) {
						System.out.println(e.getMessage());
					}
					/*
					 * boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?"); if (ask)
					 * { cmd_save(); // FDialog.error(m_WindowNo, this, "Success", "Yes"); }
					 */
				} else {
					FDialog.error(m_WindowNo, form, "Error", "Salary Processed!!! Can not apply for previous month.");
					return;
				}
			}
		} catch (Exception e1) {
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}
	}

	private void cmd_save() {

		MLeaveApplication ObjLeaveApp = null;
		Boolean IsCommit = true;
		String info = "";

		if (m_C_BPartner_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("KFGLeaveApplication"), true);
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
				if (IsCommit == true) {
					MHREmployee emp = new MHREmployee(Env.getCtx(), hr_employee_id, get_TrxName());

					for (int i = 0; i < objSaveLeaveList.size(); i++) {

						Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
						if (line.get(9).toString().contains(" ") || line.get(9).toString().isEmpty()) {

							int entered_lv_type_ID = Integer.parseInt(line.get(14).toString());
							X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
							String lvtype = lvt.getValue();
							String lvName = lvt.getName();

							ObjLeaveApp = new MLeaveApplication(Env.getCtx(), Integer.parseInt(line.get(8).toString()),
									get_TrxName());

							ObjLeaveApp.setAD_Org_ID(emp.getAD_Org_ID());
							ObjLeaveApp.setHR_Employee_ID(emp.getHR_Employee_ID()); // hr_employee_id
							ObjLeaveApp.setValue(emp.getValue());
							ObjLeaveApp.setHR_Department_ID(emp.getHR_Department_ID()); // hr_department_id
							ObjLeaveApp.setHR_Job_ID(emp.getHR_Job_ID()); // hr_job_id
							ObjLeaveApp.setLeave_Type(line.get(0).toString());

							DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
							Date date = formatter.parse(line.get(1).toString() + " 00:00:00.0");
							Timestamp FromDate = new Timestamp(date.getTime());
							if (lvtype.equals("SLV")) {
								FromDate = (Timestamp) line.get(15);
							}
							ObjLeaveApp.setLeaving_From(FromDate);

							Date date2 = formatter.parse(line.get(3).toString() + " 00:00:00.0");
							Timestamp ToDate = new Timestamp(date2.getTime());
							if (lvtype.equals("SLV")) {
								ToDate = (Timestamp) line.get(16);
							}
							ObjLeaveApp.setLeaving_To(ToDate);

							// From date half day
							ObjLeaveApp.setFromdate_halfDay(new BigDecimal(line.get(2).toString()));
							// To date half day
							ObjLeaveApp.setTodate_halfDay(new BigDecimal(line.get(4).toString()));
							ObjLeaveApp.setT_Leave_day(line.get(5).toString());
							ObjLeaveApp.setC_DocType_ID(C_DocType_ID);

							ObjLeaveApp.setDescription(lvName);
							ObjLeaveApp.setHR_LeaveType_ID(entered_lv_type_ID);

							String rDate = "";
							if (line.get(7).toString() != null && !line.get(7).toString().isEmpty()
									&& !line.get(7).toString().contains(" ")) {

								Date rplDate = formatter.parse(line.get(7).toString() + " 00:00:00.0");
								Timestamp rplLeave = new Timestamp(rplDate.getTime());

								ObjLeaveApp.setReplacement_Leave(rplLeave);
								rDate = "; ReplacementDate: " + rplLeave;
								
								if (lvtype.equals("MRL")) {
									rDate = "; Marriage Date: " + rplLeave;
								}
								if (lvtype.equals("PAL")) {
									rDate = "; Child Birth Date: " + rplLeave;
								}

							}
							ObjLeaveApp.setPurpose(line.get(6).toString() + rDate);
							ObjLeaveApp.setSupervisor_ID(supervisor_id);
							int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
							ObjLeaveApp.setAD_User_ID(AD_User_ID);// supervisor_id);
							ObjLeaveApp.setC_bpartner_id(m_C_BPartner_ID);

							boolean isLeaveAppSave = ObjLeaveApp.save();

							if (!isLeaveAppSave) {
								IsCommit = false;
								info = info + " Could not save Leave Applicaton information."
										+ ObjLeaveApp.getProcessMsg();
							} else {
								leaveApplicationID = ObjLeaveApp.get_ID();
								int AD_Process_ID = getAD_Process_ID();
								int AD_Workflow_ID = getAD_WorkFlow_ID();

								MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());
								ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(),
										leaveApplicationID);
								MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());

								boolean processed = mprocess.startWork();

								if (processed == false) {
									info = info
											+ "<br><font color=red> @ERROR@ leave application process can not be completed.</font>";
									IsCommit = false;
								} else {
 									info = info
											+ "<br> Leave appliaction process is completed and forwarded to your supervisor for approval.</font>";
 									
 									if (m_attachment != null) {

										System.out.println("" + m_attachment.getEntryCount());

										int noLine = DB.executeUpdateEx(
												"UPDATE AD_Attachment SET Record_ID=" + leaveApplicationID + " ,Record_UU = '"
														+ ObjLeaveApp.get_UUID() + "' " + " WHERE AD_Attachment_ID=?",
												new Object[] { m_attachment.getAD_Attachment_ID() }, get_TrxName());
										if (noLine > 0) {
										} else {
											info = info + " Attachment Could Not Be Updated.";
											IsCommit = false;
										}
									}
								}
							}
						} else if (line.get(9).toString().equals("Pending") && updateIndexList.size() > 0) {

							if (updateIndexList.contains(i)) {

								leaveApplicationID = Integer.parseInt(line.get(8).toString());
								int no = deletePrev(leaveApplicationID);

								if (no > 0) {

									int entered_lv_type_ID = Integer.parseInt(line.get(14).toString());
									X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), entered_lv_type_ID, null);
									String lvtype = lvt.getValue();
									String lvName = lvt.getName();

									ObjLeaveApp = new MLeaveApplication(Env.getCtx(), 0, get_TrxName());

									ObjLeaveApp.setAD_Org_ID(emp.getAD_Org_ID());
									ObjLeaveApp.setHR_Employee_ID(emp.getHR_Employee_ID()); // hr_employee_id
									ObjLeaveApp.setValue(emp.getValue());
									ObjLeaveApp.setHR_Department_ID(emp.getHR_Department_ID()); // hr_department_id
									ObjLeaveApp.setHR_Job_ID(emp.getHR_Job_ID()); // hr_job_id
									ObjLeaveApp.setLeave_Type(line.get(0).toString());

									DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
									Date date = formatter.parse(line.get(1).toString() + " 00:00:00.0");
									Timestamp FromDate = new Timestamp(date.getTime());
									if (lvtype.equals("SLV")) {
										FromDate = (Timestamp) line.get(15);
									}
									ObjLeaveApp.setLeaving_From(FromDate);

									Date date2 = formatter.parse(line.get(3).toString() + " 00:00:00.0");
									Timestamp ToDate = new Timestamp(date2.getTime());
									if (lvtype.equals("SLV")) {
										ToDate = (Timestamp) line.get(16);
									}
									ObjLeaveApp.setLeaving_To(ToDate);

									// From date half day
									ObjLeaveApp.setFromdate_halfDay(new BigDecimal(line.get(2).toString()));
									// To date half day
									ObjLeaveApp.setTodate_halfDay(new BigDecimal(line.get(4).toString()));
									ObjLeaveApp.setT_Leave_day(line.get(5).toString());
									ObjLeaveApp.setC_DocType_ID(C_DocType_ID);
									ObjLeaveApp.setDescription(lvName);
									ObjLeaveApp.setHR_LeaveType_ID(entered_lv_type_ID);
									ObjLeaveApp.setPurpose(line.get(6).toString());

									if (line.get(7).toString() != null && !line.get(7).toString().isEmpty()
											&& !line.get(7).toString().contains(" ")) {

										Date rplDate = formatter.parse(line.get(7).toString() + " 00:00:00.0");
										Timestamp rplLeave = new Timestamp(rplDate.getTime());

										ObjLeaveApp.setReplacement_Leave(rplLeave);

									}
									ObjLeaveApp.setSupervisor_ID(Integer.parseInt(line.get(14).toString()));
									int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
									ObjLeaveApp.setAD_User_ID(AD_User_ID);// supervisor_id);
									ObjLeaveApp.setC_bpartner_id(m_C_BPartner_ID);

									boolean isLeaveAppSave = ObjLeaveApp.save();

									if (!isLeaveAppSave) {
										IsCommit = false;
										info = info + " Could not save Leave Applicaton information."
												+ ObjLeaveApp.getProcessMsg();
									} else {
										leaveApplicationID = ObjLeaveApp.get_ID();
										int AD_Process_ID = getAD_Process_ID();
										int AD_Workflow_ID = getAD_WorkFlow_ID();

										MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());
										ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(),
												leaveApplicationID);
										MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());

										boolean processed = mprocess.startWork();

										if (processed == false) {
											info = info
													+ "<br><font color=red> @ERROR@ leave application process can not be completed.</font>";
											IsCommit = false;
										} else {
											IsCommit = true;
											info = info
													+ "<br> Leave application process is completed and forwarded to your supervisor for approval.</font>";
										}
									}
								} else {
									IsCommit = false;
								}
							}
						} else {
						}
					}
				}

			}

			if (IsCommit == true) {
				trx.commit();
				info = "Save Successfully";
				FDialog.info(m_WindowNo, form, "Message", info);
				// ===========
				ClearItem();
				try {
					SessionManager.getAppDesktop().closeActiveWindow();
				} catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
				}
				// ===============
			} else {
				System.out.println(":========Transaction rollbacking start=============");
				try {
					trx.rollback();
					info = info + "Transaction Rolled Back.Could not save. Fill the data properly";
					FDialog.error(m_WindowNo, form, "Message", info);
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
			}
		} catch (Exception e) {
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

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Leave Checking' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_Process_ID;
	}

	private int getAD_WorkFlow_ID() {
		int AD_WorkFlow_ID = 0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Leave_Check' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_WorkFlow_ID;
	}

	public ArrayList getYearlyHolidays() {
		int year;
		Calendar calendar = Calendar.getInstance();
		year = calendar.get(Calendar.YEAR); // 2018;

		String sql = "select date1 from c_nonbusinessday as days "
				+ "left join c_calendar as cal on cal.c_calendar_id = days.c_calendar_id "
				+ "where cal.c_calendar_id = 1000000 AND " + "extract(year from days.date1) = '" + year
				+ "' order by date1 " + "AND ad_client_id =" + AD_Client_ID + "";

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objyrlyHoliday = new Vector<Object>();
				objyrlyHoliday.add(rs.getTimestamp(1));
				yearlyHolidayList.add(objyrlyHoliday);

			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return yearlyHolidayList;
	}

	public boolean CheckBridgeLeave() {
		try {
			Calendar now = Calendar.getInstance();
			int day6 = Calendar.FRIDAY;
			// if(){
			//
			// }

			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public boolean CheckRequestedUI() {
		try {

			String leaveType = "";
			ListItem listItembankAcc = leaveNatureField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			int lv_type_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				lv_type_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			if (lv_type_ID > 0) {
				X_T_HR_LeaveType lvt = new X_T_HR_LeaveType(Env.getCtx(), lv_type_ID, null);
				leaveType = lvt.getValue();
			}

			boolean result = this.CheckCapableLeave(leaveType);
			if (!result) {
				FDialog.error(m_WindowNo, form, "Error", "Can not take leave because of available leave limited.");
				// this.CheckRequested();
				return false;
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public boolean CheckCapableLeave(String leaveType) {
		boolean allow = true;

		try {
			int selectedIndex = -1;
			BigDecimal balanceqty = Env.ZERO;
			BigDecimal reqqty = Env.ZERO;

			if (empWiseLeavetypeData.contains(leaveType)) {
				selectedIndex = empWiseLeavetypeData.indexOf(leaveType);
			}

			if (selectedIndex >= 0) {
				Label t = (Label) empWiseBalanceData.get(selectedIndex);
				if (t.getValue() != null)
					balanceqty = new BigDecimal(t.getValue());
			}

			if (leaveType.contains("ALV")) {
				balanceqty = balanceqty.add(annualBlnc); // added opening balance
			}

			if (!leaveType.equals("ADLV") && !leaveType.equals("OLU") && !leaveType.equals("SLV")
					&& !leaveType.equals("OSL") && !leaveType.equals("TLV")) {
				if (leaveDay.compareTo(balanceqty) == 1) {
					allow = false;
				}
			}
		} catch (Exception e) {
			return false;
		}
		return allow;
	}

	private void Reset() {
		leaveNatureField.setSelectedIndex(0);
		leaveNatureFromHourField.setSelectedIndex(0);
		leaveNatureToHourField.setSelectedIndex(0);
		leaveNatureFromHourField.setEnabled(true);
		leaveNatureToHourField.setEnabled(true);
		leaveNatureFromHourField.setVisible(true);
		leaveNatureToHourField.setVisible(true);
		openExtraDateField(false);
		listLeaveNature = null;
		LPFField.setValue("");
		LPTField.setValue("");
		totalField.setValue("");
		repLeaveDateField.setValue("");
		purposeField.setValue("");
		leaveDay = new BigDecimal(0);
		updateIndex = -1;
		tempFromDate = null;
		tempToDate = null;
		tempRPLDate = null;

		addNew.setLabel("Add To List");

		LPFHField.setValue(null);
		LPTHField.setValue(null);
		totalTimeField.setValue("");
		totalTime = Env.ZERO;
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

	private int getDoctype(String string) {

		int C_DocType_ID = 0;
		String sql = " SELECT C_DocType_ID FROM C_DocType WHERE name = '" + string + "'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//

		return C_DocType_ID;
	}

	private KeyNamePair[] getForward() {

		String sql = "";

		sql = " select \n" + "	he.hr_employee_id , he.value ||'_'||he.name\n" + "from \n" + "	hr_employee he "
				+ "where \n" + "	he.isactive ='Y' and he.IsHRLeaveApprover ='Y' \n" + " and he.hr_employee_id != "
				+ hr_employee_id + " order by \n" + "	he.value  ";

		return DB.getKeyNamePairs(sql, true);
	}

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, "CCC")) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	// end


	private int getAD_Attachment_ID(int attachment_ID) {
		int AD_Attachment_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT ad_attachment_ID " + " FROM  ad_attachment" + " WHERE ad_attachment_ID="
				+ attachment_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Attachment_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Attachment_ID;
	}
	//
	
	public BigDecimal roundToHalf(BigDecimal number) {
		BigDecimal integerPart = new BigDecimal(number.intValue());
        BigDecimal decimalPart = number.subtract(integerPart);
        
        if (decimalPart.compareTo(new BigDecimal("0.5")) == 0) {
            return number;
        } else if (decimalPart.compareTo(new BigDecimal("0.5")) > 0) {
            return integerPart.add(new BigDecimal("0.5"));
        } else {
            return integerPart;
        }
    }
}
