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
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.general.model.MAttachmentExt;
import org.sysnova.general.webui.apps.form.WAttachmentExt;
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.MHRHandover;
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

public class WHandover extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WHandover.class);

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
	private WSearchEditor supBpartnerSearch = null;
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

	public WHandover() {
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
		updateLoginEmpInfo();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	private void updateLoginEmpInfo() {
		if (login_user_ID > 0) {
			MUser user = new MUser(Env.getCtx(), login_user_ID, null);
			C_BPartner_ID = user.getC_BPartner_ID();
			bpartnerSearch.setValue(C_BPartner_ID);
			String sql = " Select T_HR_Handover_ID from T_HR_Handover where C_BPartner_ID = " + C_BPartner_ID + "  ";
			T_HR_Handover_ID = DB.getSQLValue(null, sql);
		}
		getEmployeeInfo(C_BPartner_ID);
		updateHandoverInfo();
	}

	private void updateHandoverInfo() {
		if (T_HR_Handover_ID > 0) {
			MHRHandover handover = new MHRHandover(Env.getCtx(), T_HR_Handover_ID, get_TrxName());

			if (handover.getServiceDate() != null) {
				EDate.setValue(handover.getServiceDate());
			}

			if (handover.getHandover_To_ID() > 0) {
				supBpartnerSearch.setValue(handover.getHandover_To_ID());
				updateSupEmpInfo(handover.getHandover_To_ID());
			}
			if (handover.getHR_DepartmentSub_ID() > 0) {
				try {
					supDeptField.setValue(handover.getHR_DepartmentSub().getName());
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
			if (handover.getHelp() != null) {
				HandoverItemField.setValue(handover.getHelp());
			}
			
			if(handover.getDocStatus()!=null) {
				if(handover.getDocStatus().equals("DR")) {
					handoverStatusField.setValue("Drafted");
				}else if(handover.getDocStatus().equals("CO")) {
					handoverStatusField.setValue("Completed");
				}else if(handover.getDocStatus().equals("IP")) {
					handoverStatusField.setValue("Pending");
				}else if(handover.getDocStatus().equals("NA")) {
					handoverStatusField.setValue("Not Approved");
				}else if(handover.getDocStatus().equals("RE")) {
					handoverStatusField.setValue("Reversed");
				}else if(handover.getDocStatus().equals("VO")) {
					handoverStatusField.setValue("Voided");
				}
			}
		}
	}

	private void updateSupEmpInfo(int handover_To_ID) {

		supC_BPartner_ID = handover_To_ID;
		if (supC_BPartner_ID > 0) {
			String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + supC_BPartner_ID + "  ";
			supHR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (supHR_Employee_ID != 0) {
			MHREmployee emp = new MHREmployee(Env.getCtx(), supHR_Employee_ID, get_TrxName());
			if (emp.getHR_Department_ID() > 0) {
				try {
					supDeptField.setValue("" + emp.getHR_Department().getName());
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox) {

		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (source == bFile) {

			m_attachment = new MAttachmentExt(Env.getCtx(), MHRHandover.Table_ID, T_HR_Handover_ID, null);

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

				m_attachment = new MAttachmentExt(Env.getCtx(), MHRHandover.Table_ID, tempRecord_ID, null);
				m_attachment.setTextMsg("Must Delete If not save");
				if (!m_attachment.save())
					m_attachment = null;
				System.out.println("" + tempRecord_ID);
			}

			else {
				int db_Attachment_ID = getAD_Attachment_ID(m_attachment.getAD_Attachment_ID());
				if (db_Attachment_ID <= 0) {
					m_attachment = new MAttachmentExt(Env.getCtx(), MHRHandover.Table_ID, tempRecord_ID, null);
					m_attachment.setTextMsg("Must Delete If not save");
					if (!m_attachment.save())
						m_attachment = null;
					System.out.println("" + tempRecord_ID);
				}

			}

			if (m_attachment.getAD_Attachment_ID() > 0) {
				WAttachmentExt atch = new WAttachmentExt(m_WindowNo, m_attachment.getAD_Attachment_ID(),
						MHRHandover.Table_ID, tempRecord_ID, null);
				atch.setWidth("60%");
				atch.setHeight("60%");
			}

		}
		enableOk();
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
				T_HR_Handover_ID = 0;
				if (value != null) {
					C_BPartner_ID = (Integer) value;
					if (C_BPartner_ID > 0) {
						String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + C_BPartner_ID
								+ "  ";
						HR_Employee_ID = DB.getSQLValue(null, sql);

						sql = " Select T_HR_Handover_ID from T_HR_Handover where C_BPartner_ID = " + C_BPartner_ID
								+ "  ";
						T_HR_Handover_ID = DB.getSQLValue(null, sql);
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
			//
			if (source == supBpartnerSearch) {

				supHR_Employee_ID = 0;
				supC_BPartner_ID = 0;
				if (value != null) {
					supC_BPartner_ID = (Integer) value;
					if (supC_BPartner_ID > 0) {
						String sql = " Select HR_Employee_ID from HR_Employee where C_BPartner_ID = " + supC_BPartner_ID
								+ "  ";
						supHR_Employee_ID = DB.getSQLValue(null, sql);
					}

					if (supHR_Employee_ID != 0) {
						MHREmployee emp = new MHREmployee(Env.getCtx(), supHR_Employee_ID, get_TrxName());
						if (emp.getHR_Department_ID() > 0) {
							try {
								supDeptField.setValue("" + emp.getHR_Department().getName());
							} catch (Exception e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
						}
					}
				}
			}
		} else if (((String) name).equals("Date")) {
		}

		enableOk();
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
				+ " Exists (select 1 from HR_Employee he where he.C_BPartner_ID =  C_BPartner.C_BPartner_ID and he.isActive ='N' )"
				// + " and not Exists (select 1 from T_HR_Handover hn where hn.C_BPartner_ID =
				// C_BPartner.C_BPartner_ID and hn.isActive ='Y' ) "
				+ " ";

		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, false, ValidationCode);
		//
		bpartnerSearch = new WTableDirEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		bpartnerSearch.actionRefresh();
		//
		ValidationCode = " C_BPartner.isactive ='Y' "
				+ " and Exists (select 1 from HR_Employee he where he.C_BPartner_ID =  C_BPartner.C_BPartner_ID and he.isActive ='Y' )"
				+ " ";
		lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Search,
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, false, ValidationCode);
		supBpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		supBpartnerSearch.addValueChangeListener(this);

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
				dept.setValue(emp.getHR_Department().getName());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			DateOfJ = emp.getStartDate();

			DOJ.setValue(emp.getStartDate());
			try {
				desig.setValue(emp.getHR_Job().getName());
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

		row1.appendCellChild(new Label(), 2);

		row1.appendCellChild(EmpLabel, 1);
		EmpLabel.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		bpartnerSearch.setReadWrite(false);

		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel, 1);
		row1.appendCellChild(ID, 2);
		IDLabel.setStyle("font-weight:bold;color: #1C69A8;");
		ZKUpdateUtil.setWidth(ID, "100%");

		row1.appendCellChild(new Label(), 2);
		//
		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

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

		row1.appendCellChild(new Label(), 2);
		//
		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		DOJLabel.setValue("DOJ");
		row1.appendCellChild(DOJLabel, 1);
		DOJ.setReadWrite(false);
		row1.appendCellChild(DOJ.getComponent(), 2);
		DOJLabel.setStyle("font-weight:bold;color: #1C69A8;");

		row1.appendCellChild(orgLabel, 1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org, 2);
		ZKUpdateUtil.setWidth(org, "100%");
		orgLabel.setStyle("font-weight:bold;color: #1C69A8;");

		row1.appendCellChild(new Label(), 2);
		//
		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		locLabel.setValue("Job Location");
		row1.appendCellChild(locLabel, 1);
		locLabel.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(locField, 2);

		DateLabel.setValue("Separation Date");
		row1.appendCellChild(DateLabel, 1);
		row1.appendCellChild(EDate.getComponent(), 2);
		EDate.addValueChangeListener(this);
		DateLabel.setStyle("font-weight:bold;color: #1C69A8;");
		
		row1.appendCellChild(new Label(), 2);

		//
		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);

		Label t = new Label("Handover To");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(supBpartnerSearch.getComponent(), 2);

		t = new Label("Department (of Receiver)");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(supDeptField, 2);

		row1.appendCellChild(new Label(), 2);

		row1 = rows.newRow();
		row1.setStyle("height: 70px;");
		row1.appendCellChild(new Label(), 2);

		t = new Label("Handover Items / Tasks");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(HandoverItemField, 5);
		ZKUpdateUtil.setWidth(HandoverItemField, "100%");
		ZKUpdateUtil.setHeight(HandoverItemField, "100%");
		HandoverItemField.setMultiline(true);

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 2);
		
		t = new Label("Handover Status");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color: #1C69A8;");
		row1.appendCellChild(handoverStatusField, 2);

		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: green");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.addEventListener(Events.ON_CLICK, this);
		ZKUpdateUtil.setWidth(bFile, "100%");
		row1.appendCellChild(bFile, 1);

		confirmPanel.setEnabled("Ok", true);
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

 		if(T_HR_Handover_ID > 0) {
			MHRHandover handover = new MHRHandover(Env.getCtx(), T_HR_Handover_ID, null);
			if(!handover.getDocStatus().equals("DR")) {
				FDialog.error(m_WindowNo, form, "Error", "This record is already sent for approval.");
				return;
			}
		}
		
		// ==================
		if (supC_BPartner_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Select handover To");
			return;
		}
		String HandoverItems = HandoverItemField.getValue();
		if (HandoverItems == null || HandoverItems.isEmpty() || HandoverItems.equals("null")) {
			FDialog.error(m_WindowNo, form, "Error", "Enter handover items");
			return;
		}
		//
		String sql = "select ad_user_ID from ad_user au where au.C_Bpartner_ID = " + supC_BPartner_ID
				+ " and au.isactive ='Y' ";
		AD_User_ID = DB.getSQLValue(null, sql);
		if (AD_User_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No user found for supervisor");
			return;
		}

		int AD_Process_ID = getAD_Process_ID();
		int AD_Workflow_ID = getAD_WorkFlow_ID();
		if (AD_Process_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name 'Process_Handover'");
			return;
		}
		if (AD_Workflow_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Workflow Found With Name 'Process_Handover' ");
			return;
		}

		boolean isApproved = false;
		MUser user = new MUser(Env.getCtx(), AD_User_ID, null);
		MRole[] roles = getRoles(AD_User_ID);
		for (int i = 0; i < roles.length; i++) {
			MRole role = roles[i];

			BigDecimal roleAmt = role.getAmtApproval();
			if (roleAmt.compareTo(Env.ZERO) == 1) {
				isApproved = true;
				break;
			}
		}

		if (isApproved == false) {
			FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found for supervisor.");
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

		String HandoverItems = HandoverItemField.getValue();
		if (HandoverItems == null || HandoverItems.isEmpty() || HandoverItems.equals("null")) {
			FDialog.error(m_WindowNo, form, "Error", "Enter handover items");
			return;
		}
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp seperationDate = (Timestamp) EDate.getValue();
		int record_ID = 0;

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
				MHREmployee supEmp = new MHREmployee(Env.getCtx(), supHR_Employee_ID, get_TrxName());
				//
				MHRHandover handover = new MHRHandover(Env.getCtx(), T_HR_Handover_ID, get_TrxName());
				handover.setC_BPartner_ID(C_BPartner_ID);
				handover.setHR_Department_ID(emp.getHR_Department_ID());
				handover.setAD_Org_ID(emp.getAD_Org_ID());
				handover.setHR_Job_ID(emp.getHR_Job_ID());
				handover.setEmployeeID(emp.getValue());
				handover.setUser2_ID(emp.getUser2_ID());
				//
				handover.setServiceDate(seperationDate);
				//
				handover.setHandover_To_ID(supC_BPartner_ID);
				handover.setSupervisor_ID(AD_User_ID);
				handover.setHelp(HandoverItems);
				handover.setHR_DepartmentSub_ID(supEmp.getHR_Department_ID());
				handover.setDateTrx(now);// for approval sent doc time
				//
				if (!handover.save()) {
					isCommit = false;
					info = info + "Error. Handover Record Not saved";
				} else {
					//

					record_ID = handover.get_ID();
					int AD_Process_ID = getAD_Process_ID();
					int AD_Workflow_ID = getAD_WorkFlow_ID();

					MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());
					ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(), record_ID);
					MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());

					boolean processed = mprocess.startWork();

					if (processed == false) {
						info = info + "<br><font color=red> @ERROR@ Handover can not be completed.</font>";
						IsCommit = false;
					} else {
						info = info + "<br> Handover [" + handover.getDocumentNo() + "] is completed and forwarded to "
								+ supEmp.getValue() + "_" + supEmp.getName() + " for approval.</font>";

						if (m_attachment != null) {

							System.out.println("" + m_attachment.getEntryCount());

							int noLine = DB.executeUpdateEx(
									"UPDATE AD_Attachment SET Record_ID=" + record_ID + " ,Record_UU = '"
											+ handover.get_UUID() + "' " + " WHERE AD_Attachment_ID=?",
									new Object[] { m_attachment.getAD_Attachment_ID() }, get_TrxName());
							if (noLine > 0) {
							} else {
								info = info + " Attachment Could Not Be Updated.";
								IsCommit = false;
							}
						}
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
				FDialog.info(m_WindowNo, form, "info", info);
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