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
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MElementValue;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.eevolution.model.X_HR_Department;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.general.model.MAttachmentExt;
import org.sysnova.general.webui.apps.form.WAttachmentExt;
import org.sysnova.hr.model.MClearance;
import org.sysnova.hr.model.MClearanceLine;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;
import org.sysnova.hr.model.X_HR_Attendance;
import org.sysnova.hr.model.X_HR_HOSwSummery;
import org.sysnova.hr.model.X_HR_Job;
import org.sysnova.hr.model.X_T_HR_Shift;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Timebox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.util.Callback;

public class WClearance extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WClearance.class);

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
	private WTableDirEditor bpartnerSearch = null;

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
	Checkbox cb;
	Checkbox cb1;
	Timestamp dminentry = null;

	boolean IsCommit = false;

	private VerticalBox selectionPanel = new VerticalBox();
	int login_user_ID = 0;

	// =========ayesha@05mar2025@ for roster in manual attendence
	WDateEditor REDate = new WDateEditor();
	Row rrow1 = null;
	// ========= end ayesha@05mar2025@ for roster in manual attendence
	private int C_BPartner_ID = 0;
	private Label locLabel = new Label();
	private Label locField = new Label();
	private Label supDeptField = new Label();
	private Textbox HandoverItemField = new Textbox();
	private int supHR_Employee_ID = 0;
	private int supC_BPartner_ID = 0;
	private int AD_User_ID = 0;
	private int T_HR_Handover_ID = 0;
	private MAttachmentExt m_attachment = null;
	int tempRecord_ID = 0;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();
	private Label handoverStatusField = new Label();
	//
	private Groupbox grpDepartmentPanel = new Groupbox();
	private Panel departmentListPanel = new Panel();
	private Grid grpdepartmentPanelLayout = new Grid();
	private Rows deptRows = grpdepartmentPanelLayout.newRows();
	private Row deptRow = null;
	//
	private Groupbox grpDepartmentEmpPanel = new Groupbox();
	private Panel departmentEmpListPanel = new Panel();
	private Grid grpdepartmentEmpPanelLayout = new Grid();
	private Rows deptEmpRows = grpdepartmentEmpPanelLayout.newRows();
	private Row depEmptRow = null;
	//

	private WTableDirEditor deptField;
	int HR_Department_ID = 0;
	private WTableDirEditor empSearchField;
	int empBP_ID = 0;
	Button addBtn = new Button("Add");
	private ArrayList deptEmpList = new ArrayList();
	private ArrayList ExistingdeptEmpList = new ArrayList();
	int T_Clearance_ID = 0;
	Button processBtn = new Button("Click here to Complete Clearance");

 	//

	public WClearance() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		confirmPanel = new ConfirmPanel(true);
		try {
			dynParameter();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
		createSelectionPanel();
		createMainPanel();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

 
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox) {
			cmd_selection(source);
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (source == addBtn) {
			//
			addDataForSave();
			//
			addResponsibleData();

			deptField.setValue(null);
			empSearchField.setValue(null);
			HR_Department_ID = 0;
			empBP_ID = 0;

			//
		} else if (source == processBtn) {
 
			if(deptEmpList.size() > 0 ) {
				FDialog.error(m_WindowNo, form, "Error", "Delete unprocessed responsible persons from list");
				return;
			}
			
			//check at least one record to be in complete status
			boolean isAtLeastOneProcessed = false;
			for (int i = 0; i < ExistingdeptEmpList.size(); i++) {
				Vector line = (Vector) ExistingdeptEmpList.get(i);
				int T_ClearanceLine_ID = (Integer) line.get(0);
				MClearanceLine cl = new MClearanceLine(Env.getCtx(), T_ClearanceLine_ID, get_TrxName());	
				Checkbox hrCB = (Checkbox) line.get(5);
				
				if(!cl.isProcessed() && !hrCB.isChecked()) {					
					FDialog.error(m_WindowNo, form, "Error", "Responsible person must be in cleared status"
							+ ". [Department: "+cl.getHR_Department().getName()+"; Person: "+cl.getC_BPartner().getName()+"]");
					return;
				}
				
				isAtLeastOneProcessed = true;
			}
			if(!isAtLeastOneProcessed) {
				FDialog.error(m_WindowNo, form, "Error", "At least one responsible person must be in cleared status");
				return;
			}
			// confirmation
			try {
				FDialog.ask(m_WindowNo, form, "", "<font size=3> Do you want to process clearance ?</font>"
						+"<br><font color=red size=2><b> N.B. This Document will be Completed. There will be no further way to process. </b> </font>", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								processClearance();
								
							} catch (Exception e) {
							}
						} else {
							return;
						}
					}

					
				});
			} catch (Exception e1) {

			}
		}
	}
	
	private void processClearance() {
							
		boolean isCommit = true;
		info = "";

		Timestamp now = new Timestamp(System.currentTimeMillis());
 		String clearanceDocNo = "";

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
				//
				
				MUser loginEmp = new MUser(Env.getCtx(), login_user_ID, get_TrxName());								
				MClearance clearance = new MClearance(Env.getCtx(), T_Clearance_ID, get_TrxName());
				clearance.setConfirmBy_ID(loginEmp.getC_BPartner_ID());
				clearance.setDateConfirm(now);
				clearance.setProcessed(true);
				clearance.setDocStatus("CO");
				clearance.setIsApproved(true);
				
				//
				if (!clearance.save()) {
					isCommit = false;
					info = info + "Error in Clearance Table ";
				} else {
					T_Clearance_ID = clearance.getT_Clearance_ID();
					clearanceDocNo = clearance.getValue();
				}
				// line save
				for (int i = 0; i < ExistingdeptEmpList.size() && isCommit; i++) {
					
					Vector line = (Vector) ExistingdeptEmpList.get(i);
					int T_ClearanceLine_ID = (Integer) line.get(0);
					MClearanceLine cl = new MClearanceLine(Env.getCtx(), T_ClearanceLine_ID, get_TrxName());
				
					Textbox hr_remarksfield = (Textbox) line.get(4);					
					cl.setComments(hr_remarksfield.getValue());
					
					Checkbox hrCB = (Checkbox) line.get(5);
					
  					if ( hrCB.isChecked() ) {
						cl.setProcessed(true);
						cl.setDateConfirm(now);
						cl.setConfirmBy_ID(loginEmp.getC_BPartner_ID());
					}
  										
 					//
  					if (!cl.save()) {
						isCommit = false;
						info = info + "Error in Clearance Line Table ";
					}
				}

				//
				if (isCommit == true) {
					trx.commit();
				} else {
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
				FDialog.info(m_WindowNo, form, "info", info + " Record Saved. [" + clearanceDocNo + "]");
				SessionManager.getAppDesktop().closeActiveWindow();
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}
	}

	private void cmd_selection(Object source) {
		//delete existing record
		for (int i = 0; i < ExistingdeptEmpList.size(); i++) {
			Vector line = (Vector) ExistingdeptEmpList.get(i);
			int T_ClearanceLine_ID = (Integer) line.get(0);
			Checkbox db = (Checkbox) line.get(1);
			
			if(source  == db) {
				int loc = i;
				try {
					FDialog.ask(m_WindowNo, form, "", "Do you want to delete ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									MClearanceLine cl = new MClearanceLine(Env.getCtx(), T_ClearanceLine_ID, null);
									cl.setIsActive(false);
									cl.saveEx();
									
									ExistingdeptEmpList.remove(loc);
									addResponsibleData();
									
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
		}
		
		//
		for (int i = 0; i < deptEmpList.size(); i++) {
			Vector line = (Vector) deptEmpList.get(i);
			Checkbox db = (Checkbox) line.get(2);
			if (source == db) {
				int loc = i;
				try {
					FDialog.ask(m_WindowNo, form, "", "Do you want to delete ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									deptEmpList.remove(loc);	
									addResponsibleData();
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
		}					
	}

	private void addDataForSave() {

		if (deptField.getValue() != null) {
			HR_Department_ID = (Integer) deptField.getValue();
		}
		// add department and emp in row
		if (empSearchField.getValue() != null) {
			empBP_ID = (Integer) empSearchField.getValue();
		}

		// check employee already added or not
		for (int i = 0; i < deptEmpList.size(); i++) {
			Vector line = (Vector) deptEmpList.get(i);
			int deptID = (Integer) line.get(0);
			int empID = (Integer) line.get(1);

			if (deptID == HR_Department_ID && empID == empBP_ID) {
				FDialog.error(m_WindowNo, form, "Error", "This employee already added for this department");
				return;
			}
		}
		// check employee already in existing clearance
		for (int i = 0; i < ExistingdeptEmpList.size(); i++) {
			Vector line = (Vector) ExistingdeptEmpList.get(i);
			int T_ClearanceLine_ID = (Integer) line.get(0);
			MClearanceLine cl = new MClearanceLine(Env.getCtx(), T_ClearanceLine_ID, get_TrxName());
			int deptID = cl.getHR_Department_ID();
			int empID = cl.getC_BPartner_ID();
			
			if (deptID == HR_Department_ID && empID == empBP_ID) {
				FDialog.error(m_WindowNo, form, "Error", "This employee already in clearance for this department");
				return;
			}
		}

		Vector line = new Vector();
		line.add(HR_Department_ID); // 0
		line.add(empBP_ID); // 1
		Checkbox db = new Checkbox();
		line.add(db); // 2
		
		Textbox hr_remarksfield = new Textbox();
		line.add(hr_remarksfield); // 3
		
		Checkbox db1 = new Checkbox();
		line.add(db1); // 4 hr checkbox for future use
		
		deptEmpList.add(line);

	}

	private void addResponsibleData() {

		if (deptEmpRows != null)
			deptEmpRows.getChildren().clear();
		if (depEmptRow != null)
			depEmptRow.getChildren().clear();

		grpDepartmentEmpPanel.appendChild(departmentEmpListPanel);
		departmentEmpListPanel.appendChild(grpdepartmentEmpPanelLayout);
		departmentEmpListPanel.setStyle("height:80%; width:99%;overflow: auto ;position:absolute;");
		//
		// add level section
		depEmptRow = deptEmpRows.newRow();
		depEmptRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		Label t = new Label("");

		t = new Label("Department");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 2);

		t = new Label("Responsible Person");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 3);

		t = new Label("Item(s) to Clear");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 4);

		t = new Label("Clearance Remarks");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 4);
		
		t = new Label("HR Remarks");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 2);

		t = new Label("Clearance Status");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 2);
		
		t = new Label("Force Clear");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 1);

		t = new Label("Delete");
		t.setStyle("font-weight:bold;color: blue;");
		depEmptRow.appendCellChild(t, 1);

		//
		for (int i = 0; i < ExistingdeptEmpList.size(); i++) {
			Vector line = (Vector) ExistingdeptEmpList.get(i);
			int T_ClearanceLine_ID = (Integer) line.get(0);
			MClearanceLine cl = new MClearanceLine(Env.getCtx(), T_ClearanceLine_ID, get_TrxName());

			depEmptRow = deptEmpRows.newRow();

			t = new Label(cl.getHR_Department().getName());
			depEmptRow.appendCellChild(t, 2);

			t = new Label(cl.getC_BPartner().getName());
			depEmptRow.appendCellChild(t, 3);

			Textbox itemfield = (Textbox) line.get(2);
			itemfield.setValue(cl.getHelp());
			itemfield.setReadonly(true);
			itemfield.setMultiline(true);
			depEmptRow.appendCellChild(itemfield, 4);
			ZKUpdateUtil.setWidth(itemfield, "100%");

			Textbox remarksfield = (Textbox) line.get(3);
			remarksfield.setValue(cl.getDescription());
			remarksfield.setReadonly(true);
			remarksfield.setMultiline(true);
			depEmptRow.appendCellChild(remarksfield, 4);
			ZKUpdateUtil.setWidth(remarksfield, "100%");
			
			Textbox hr_remarksfield = (Textbox) line.get(4);
			hr_remarksfield.setValue(cl.getComments());
			//hr_remarksfield.setReadonly(true);
			hr_remarksfield.setMultiline(true);
			depEmptRow.appendCellChild(hr_remarksfield, 2);
			ZKUpdateUtil.setWidth(hr_remarksfield, "100%");

			t = new Label(cl.isProcessed() ? "Cleared" : "Pending");
			depEmptRow.appendCellChild(t, 2);
			
			Checkbox hrCB = (Checkbox) line.get(5);
 			if(cl.isProcessed())
				depEmptRow.appendCellChild(new Label(), 1);
			else
				depEmptRow.appendCellChild(hrCB, 1);
				
			Checkbox db = (Checkbox) line.get(1);
			db.addActionListener(this);
			depEmptRow.appendCellChild(db, 1);

		}
		//
		//
		for (int i = 0; i < deptEmpList.size(); i++) {
			Vector line = (Vector) deptEmpList.get(i);
			int deptID = (Integer) line.get(0);
			int empBP_ID = (Integer) line.get(1);
			Textbox hr_remarksfield = (Textbox) line.get(3);
			
			depEmptRow = deptEmpRows.newRow();
			MBPartner bp = new MBPartner(Env.getCtx(), empBP_ID, get_TrxName());
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), deptID, get_TrxName());

			t = new Label("");

			t = new Label(dept.getName());
			depEmptRow.appendCellChild(t, 2);

			t = new Label(bp.getName());
			depEmptRow.appendCellChild(t, 3);

			Textbox itemfield = new Textbox();
			itemfield.setReadonly(true);
			itemfield.setMultiline(true);
			depEmptRow.appendCellChild(itemfield, 4);
			ZKUpdateUtil.setWidth(itemfield, "100%");

			Textbox remarksfield = new Textbox();
			remarksfield.setReadonly(true);
			remarksfield.setMultiline(true);
			depEmptRow.appendCellChild(remarksfield, 4);
			ZKUpdateUtil.setWidth(remarksfield, "100%");

 			hr_remarksfield.setValue("");
			//hr_remarksfield.setReadonly(true);
			hr_remarksfield.setMultiline(true);
			depEmptRow.appendCellChild(hr_remarksfield, 2);
			ZKUpdateUtil.setWidth(hr_remarksfield, "100%");
			
			t = new Label("");
			depEmptRow.appendCellChild(t, 2);
			
			Checkbox hrCB = (Checkbox) line.get(4);
  			depEmptRow.appendCellChild(new Label(), 1);
			
			Checkbox db = (Checkbox) line.get(2);
			db.addActionListener(this);
			depEmptRow.appendCellChild(db, 1);

		}
	}

	public void valueChange(ValueChangeEvent e) {
		Date Days;
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("C_BPartner_ID")) {
			//
			if (source == bpartnerSearch) {
				HR_Employee_ID = 0;
				C_BPartner_ID = 0;
				if (value != null) {
					C_BPartner_ID = (Integer) value;
					if (C_BPartner_ID > 0) {
						String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + C_BPartner_ID;
						HR_Employee_ID = DB.getSQLValue(null, sql);

						getEmployeeInfo(C_BPartner_ID);

						getExistingClearanceData();

						addResponsibleData();
					}

				} else {
					org.setValue("");
					ID.setValue("");
					dept.setValue("");
					DOJ.setValue("");
					desig.setValue("");
					grpSelectProd.setVisible(false);
				}
			}
		}
		//
		if (source == deptField) {
			HR_Department_ID = 0;
			if (value != null) {
				HR_Department_ID = Integer.parseInt(("" + value));
			}

			empSearchField.setValue(null);
			Env.setContext(Env.getCtx(), m_WindowNo, "u_HR_Department_ID", HR_Department_ID);
			empBP_ID = 0;
			empSearchField.actionRefresh();
		}

		enableOk();
	}

	private void getExistingClearanceData() {

		ExistingdeptEmpList.clear();

		// get existing clearance data
		String sql = "  select T_Clearance_ID from T_Clearance where C_BPartner_ID = " + C_BPartner_ID
				+ " and docstatus in ('DR','IP') and isActive='Y'   ";
		T_Clearance_ID = DB.getSQLValue(null, sql);

		sql = " Select T_ClearanceLine_ID from T_ClearanceLine where T_Clearance_ID = " + T_Clearance_ID
				+ " and isActive='Y' ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0
				Checkbox db = new Checkbox();
				line.add(db); // 1
								
				Textbox itemfield = new Textbox();
				line.add(itemfield); // 2

				Textbox remarksfield = new Textbox();
				line.add(remarksfield); // 3
				
				Textbox hr_remarksfield = new Textbox();
				line.add(hr_remarksfield); // 4
				
				Checkbox db1 = new Checkbox();
				line.add(db1); // 5 hr checkbox for future use
				
				ExistingdeptEmpList.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		//
		if(T_Clearance_ID > 0) {
			MClearance cl = new MClearance(Env.getCtx(), T_Clearance_ID, get_TrxName());
			if(cl.getServiceDate() != null) {
				 EDate.setValue(cl.getServiceDate());
			}			
		}
	}

	private void enableOk() {
		confirmPanel.setEnabled("Ok", true);
	}

	GeneralQueryCode gq = null;

	private void dynParameter() throws Exception {
		login_user_ID = Env.getAD_User_ID(Env.getCtx());
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Properties ctx = Env.getCtx();
		//
		gq = new GeneralQueryCode();
		int AD_Column_ID = gq.getColumnID("C_BPartner", "C_BPartner_ID");
		String ValidationCode = " C_BPartner.isactive ='Y' and C_BPartner.IsEmployee ='Y' " + " and  "
				+ " Exists (select 1 from HR_Employee he where he.C_BPartner_ID =  C_BPartner.C_BPartner_ID and he.isActive ='N' ) "
				+ " and not exists (select 1 from T_Clearance cl where cl.C_BPartner_ID =  C_BPartner.C_BPartner_ID  "
				+ "   and cl.docstatus in ('CO','CL')   ) "
 				+ " ";

		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, false, ValidationCode);
		//
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		bpartnerSearch.actionRefresh();
		//
		ValidationCode = " C_BPartner.isActive='Y' and C_BPartner.IsEmployee='Y' "
				+ " and exists (select 1 from HR_Employee he where he.C_BPartner_ID =  C_BPartner.C_BPartner_ID and he.isActive ='Y'"
				+ " and he.HR_Department_ID = @u_HR_Department_ID@ ) ";
		MLookup bpLookUp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, false, ValidationCode);
		empSearchField = new WTableDirEditor("C_BPartner_ID", true, false, true, bpLookUp);
		empSearchField.addValueChangeListener(this);
		//

		AD_Column_ID = gq.getColumnID("HR_Department", "HR_Department_ID");
		MLookup pDeptLookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "HR_Department_ID", 0, false, "");
		deptField = new WTableDirEditor("HR_Department_ID", false, false, true, pDeptLookup);
		deptField.addValueChangeListener(this);
		deptField.actionRefresh();
		//
	}

	private void getEmployeeInfo(int C_BPartner_ID) {
		String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + C_BPartner_ID + " ";
		HR_Employee_ID = DB.getSQLValue(null, sql);

		if (HR_Employee_ID > 0) {
			MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());
			if (emp.getUser2_ID() > 0) {
				MElementValue eval = new MElementValue(Env.getCtx(), emp.getUser2_ID(), null);
				locField.setValue("" + eval.getName());
			}
			// set org
			if (emp.getAD_Org_ID() > 0) {
				AD_Org_ID = emp.getAD_Org_ID();
				MOrg org1 = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), get_TrxName());
				org.setValue(org1.getName());
			}

			try {
				X_HR_Department department = new X_HR_Department(Env.getCtx(), emp.getHR_Department_ID(), get_TrxName());
				dept.setValue(department.getName());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			DateOfJ = emp.getStartDate();

			DOJ.setValue(emp.getStartDate());
			try {
				X_HR_Job job = new X_HR_Job(Env.getCtx(), emp.getHR_Job_ID(), get_TrxName());
				desig.setValue(job.getName());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			ID.setValue(emp.getValue());
		}
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setText("Business Unit");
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

		row1.appendCellChild(EmpLabel, 1);
		EmpLabel.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");

		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel, 1);
		row1.appendCellChild(ID, 2);
		IDLabel.setStyle("font-weight:bold;color: #1C69A8;");
		ZKUpdateUtil.setWidth(ID, "100%");

		deptLabel.setValue("Department");
		dept = new Textbox();
		dept.setValue("");
		dept.setReadonly(true);
		row1.appendCellChild(deptLabel, 1);
		row1.appendCellChild(dept, 2);
		ZKUpdateUtil.setWidth(dept, "100%");
		deptLabel.setStyle("font-weight:bold;color: #1C69A8;");

		desigLabel.setValue("Designation");
		desig = new Textbox();
		desig.setValue("");
		desig.setReadonly(true);
		row1.appendCellChild(desigLabel, 1);
		row1.appendCellChild(desig, 2);
		ZKUpdateUtil.setWidth(desig, "100%");
		desigLabel.setStyle("font-weight:bold;color: #1C69A8;");

		//
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel, 1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org, 2);
		ZKUpdateUtil.setWidth(org, "100%");
		orgLabel.setStyle("font-weight:bold;color: #1C69A8;");

		locLabel.setValue("Job Location");
		row1.appendCellChild(locLabel, 1);
		locLabel.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(locField, 2);

		DOJLabel.setValue("DOJ");
		row1.appendCellChild(DOJLabel, 1);
		DOJ.setReadWrite(false);
		row1.appendCellChild(DOJ.getComponent(), 2);
		DOJLabel.setStyle("font-weight:bold;color: #1C69A8;");

		DateLabel.setValue("Last Working Date");
		row1.appendCellChild(DateLabel, 1);
		row1.appendCellChild(EDate.getComponent(), 2);
		EDate.addValueChangeListener(this);
		DateLabel.setStyle("font-weight:bold;color: #1C69A8;");
		
		//
		row1 = rows.newRow();
		
		Label t = new Label("");
		row1.appendCellChild(t,10);
		
		
		grpDepartmentPanel.appendChild(departmentListPanel);
		// departmentListPanel.setStyle("height:80%; width:99%;position:absolute;
		// overflow:auto;");
		departmentListPanel.appendChild(grpdepartmentPanelLayout);
		grpdepartmentPanelLayout.setHeight("100%");

		deptRow = deptRows.newRow();
		// deptRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		 t = new Label("");
		deptRow.appendCellChild(t, 1);

		t = new Label("Department");
		t.setStyle("font-weight:bold;color: green;");
		deptRow.appendCellChild(t, 1);
		deptRow.appendCellChild(deptField.getComponent(), 2);
		ZKUpdateUtil.setWidth(deptField.getComponent(), "100%");

		t = new Label("Responsible Person");
		t.setStyle("font-weight:bold;color: green;");
		deptRow.appendCellChild(t, 1);
		deptRow.appendCellChild(empSearchField.getComponent(), 2);
		ZKUpdateUtil.setWidth(empSearchField.getComponent(), "100%");

		addBtn.setIconSclass("z-icon-plus");
		deptRow.appendCellChild(addBtn, 1);
		addBtn.addActionListener(this);
		addBtn.setStyle("background: #fbeee0;\n" + "    border: 2px solid #422800;\n"
				+ "    box-shadow: #422800 4px 4px 0 0;\n" + "    color: #422800;\n" + "    cursor: pointer;\n"
				+ "    display: inline-block;\n" + "    font-weight: 600;\n" + "    font-size: 18px;\n"
				+ "    padding: 0 18px;\n" + "    text-align: center;\n" + "    text-decoration: none;\n"
				+ "    user-select: none;\n" + "    -webkit-user-select: none;\n" + "    touch-action: manipulation;");

		//
		t = new Label("");
		deptRow.appendCellChild(t, 1);
		//
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		ExistingdeptEmpList.clear();
		deptEmpList.clear();
 
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		form.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle(" height:13%; width:100%;top:0%");

		Caption title2 = new Caption("Department Selection");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grpDepartmentPanel.appendChild(title2);
		grpDepartmentPanel.setStyle("top:13%;height:13%; width:100%;left:0%;position:absolute;  ");
		form.appendChild(grpDepartmentPanel);

		title2 = new Caption("Responsible Person List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grpDepartmentEmpPanel.appendChild(title2);
		grpDepartmentEmpPanel.setStyle("top:26%;height:50%; width:100%;left:0%;position:absolute;  ");
		form.appendChild(grpDepartmentEmpPanel);

		 
		processBtn.setStyle("align-items: center;\n"
				+ "    background-image: linear-gradient(135deg, #f34079 40%, #fc894d);\n"
				+ "    border: 0;\n"
				+ "    border-radius: 10px;\n"
				+ "    box-sizing: border-box;\n"
				+ "    color: #fff;\n"
				+ "    cursor: pointer;\n"
				+ "    display: flex\n"
				+ ";\n"
				+ "    flex-direction: column;\n"
				+ "    font-family: \"Codec cold\", sans-serif;\n"
				+ "    font-size: 16px;\n"
				+ "    font-weight: 700;\n"
 				+ "    justify-content: center;\n"
				+ "    letter-spacing: .4px;\n"
				+ "    line-height: 1;\n"
				+ "    max-width: 100%;\n"
				+ "    padding-left: 20px;\n"
				+ "    padding-right: 20px;\n"
				+ "    padding-top: 3px;\n"
				+ "    text-decoration: none;\n"
				+ "    text-transform: uppercase;\n"
				+ "    user-select: none;\n"
				+ "    -webkit-user-select: none;\n"
				+ "    touch-action: manipulation;"
				+ " position:absolute ;right: 20%; ");
		processBtn.addActionListener(this);
 		
		confirmPanel.setStyle("width:98%;position:absolute; left:0%;top:76%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		confirmPanel.appendChild(processBtn);			
		//

		grpSelectProd.getChildren().clear();

	} // createMainPanel

	private void getinfo(Integer empid) {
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

		if (C_BPartner_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please select employee");
			return;
		}

		if (EDate.getValue() == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please select last working date");
			return;
		}

		if (deptEmpList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please select at least one responsible person");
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
		boolean isCommit = true;
		info = "";

		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp lastworkingDate = (Timestamp) EDate.getValue();
		String clearanceDocNo = "";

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
				//
				MHREmployee emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, get_TrxName());

				// save into clearance table
				MClearance clearance = new MClearance(Env.getCtx(), T_Clearance_ID, get_TrxName());
				clearance.setAD_Org_ID(AD_Org_ID);
				clearance.setC_BPartner_ID(C_BPartner_ID);
				clearance.setEmployeeID(emp.getValue());
				clearance.setHR_Department_ID(emp.getHR_Department_ID());
				clearance.setHR_Job_ID(emp.getHR_Job_ID());
				clearance.setUser2_ID(emp.getUser2_ID());
				clearance.setServiceDate(lastworkingDate);
				clearance.setDocStatus("IP");
				//
				if (!clearance.save()) {
					isCommit = false;
					info = info + "Error in Clearance Table ";
				} else {
					T_Clearance_ID = clearance.getT_Clearance_ID();
					clearanceDocNo = clearance.getValue();
				}
				// line save
				for (int i = 0; i < deptEmpList.size() && isCommit; i++) {
					Vector line = (Vector) deptEmpList.get(i);
					int deptID = (Integer) line.get(0);
					int empBP_ID = (Integer) line.get(1);

					MClearanceLine cline = new MClearanceLine(Env.getCtx(), 0, get_TrxName());
					cline.setT_Clearance_ID(T_Clearance_ID);
					cline.setHR_Department_ID(deptID);
					cline.setC_BPartner_ID(empBP_ID);
					cline.setDateTrx(now);
					Textbox hr_remarksfield = (Textbox) line.get(3);
					if(hr_remarksfield.getValue() != null && !hr_remarksfield.getValue().equals("")) {
						cline.setComments(hr_remarksfield.getValue());
					}
					//
					if (!cline.save()) {
						isCommit = false;
						info = info + "Error in Clearance Line Table ";
					}
				}

				//
				if (isCommit == true) {
					trx.commit();
				} else {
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
				FDialog.info(m_WindowNo, form, "info", info + " Record Saved. [" + clearanceDocNo + "]");
				SessionManager.getAppDesktop().closeActiveWindow();
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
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
		//

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Handover' ";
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
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Handover' ";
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

	//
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

}