package org.sysnova.hr.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.sysnova.general.model.GeneralQueryCode;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Vbox;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;

import java.util.HashMap;

public class WOrganogram2 extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WOrganogram2.class);
	//
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	//
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Rows rows = null;
	Row row1 = null;
	//
	private Label deptLabel = new Label("Department");
	private WTableDirEditor deptField;

	private Label rootEmpLabel = new Label("Root Employee");
	private WSearchEditor rootEmpField = null;

	private Label levelLabel = new Label("Display Levels");
	private Listbox levelField = new Listbox();
	// Control Buttons
	private Button refreshBtn = new Button("Refresh");
	private Button expandAllBtn = new Button("Expand All");
	private Button collapseAllBtn = new Button("Collapse All");
	private Button printBtn = new Button("Print");
	// Data Storage
	private Map<Integer, EmployeeNode> employeeNodeMap = new HashMap<>();
	private List<EmployeeNode> rootEmployees = new ArrayList<>();
	private int selectedDeptId = 0;
	private int selectedRootEmpId = 0;
	private int displayLevels = 5; // Default display levels
	private int AD_Client_ID = 0;
	private int login_user_ID = 0;
	//
	private Listbox OrganogramNameField = new Listbox();
	//

	public WOrganogram2() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		confirmPanel = new ConfirmPanel(true);
		try {
			dynParameter();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
		createSelectionPanel();
		createOrganogramPanel();
		createMainPanel();

		loadOrganogram();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	private void loadOrganogram() {
		employeeNodeMap.clear();
		rootEmployees.clear();

		// Get filter values
		selectedDeptId = 0;
		if (deptField.getValue() != null) {
			selectedDeptId = ((Integer) deptField.getValue()).intValue();
		}

		selectedRootEmpId = 0;
		if (rootEmpField.getValue() != null) {
			selectedRootEmpId = ((Integer) rootEmpField.getValue()).intValue();
		}

		displayLevels = 5;
		if (levelField.getSelectedItem() != null) {
			displayLevels = Integer.parseInt(levelField.getSelectedItem().getValue().toString());
		}

		// Load employee data
		loadEmployeeData();

		// Build hierarchy
		buildHierarchy();

		// Display organogram
		displayOrganogram();
	}

	private void loadEmployeeData() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		StringBuilder sql = new StringBuilder();
		sql.append("SELECT e.HR_Employee_ID, e.C_BPartner_ID, bp.Name, e.Value as EmpCode, ");
		sql.append("       j.Name as JobTitle, d.Name as DeptName, e.HR_Department_ID, ");
		sql.append("       u.AD_User_ID, su.AD_User_ID as SupervisorID, ");
		sql.append("       sbp.Name as SupervisorName, e.StartDate, ");
		sql.append("       sup_emp.HR_Employee_ID as SupervisorEmpID ");
		sql.append("FROM HR_Employee e ");
		sql.append("JOIN C_BPartner bp ON e.C_BPartner_ID = bp.C_BPartner_ID ");
		sql.append("LEFT JOIN HR_Job j ON e.HR_Job_ID = j.HR_Job_ID ");
		sql.append("LEFT JOIN HR_Department d ON e.HR_Department_ID = d.HR_Department_ID ");
		sql.append("LEFT JOIN AD_User u ON e.C_BPartner_ID = u.C_BPartner_ID ");
		sql.append("LEFT JOIN AD_User su ON u.Supervisor_ID = su.AD_User_ID ");
		sql.append("LEFT JOIN C_BPartner sbp ON su.C_BPartner_ID = sbp.C_BPartner_ID ");
		sql.append("LEFT JOIN HR_Employee sup_emp ON su.C_BPartner_ID = sup_emp.C_BPartner_ID ");
		sql.append("WHERE e.IsActive='Y' AND e.AD_Client_ID=? ");

		if (selectedDeptId > 0) {
			sql.append("AND e.HR_Department_ID=? ");
		}

		sql.append("ORDER BY d.Name, j.Name, bp.Name");

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			int paramIndex = 1;
			pstmt.setInt(paramIndex++, AD_Client_ID);

			if (selectedDeptId > 0) {
				pstmt.setInt(paramIndex++, selectedDeptId);
			}
		
			rs = pstmt.executeQuery();

			while (rs.next()) {
				EmployeeNode node = new EmployeeNode();
				node.employeeId = rs.getInt("HR_Employee_ID");
				node.bpartnerId = rs.getInt("C_BPartner_ID");
				node.name = rs.getString("Name");
				node.empCode = rs.getString("EmpCode");
				node.jobTitle = rs.getString("JobTitle");
				node.deptName = rs.getString("DeptName");
				node.deptId = rs.getInt("HR_Department_ID");
				node.userId = rs.getInt("AD_User_ID");
				node.supervisorUserId = rs.getInt("SupervisorID");
				node.supervisorName = rs.getString("SupervisorName");
				node.supervisorEmpId = rs.getInt("SupervisorEmpID");
				node.startDate = rs.getDate("StartDate");

				employeeNodeMap.put(node.employeeId, node);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
		}
	}

	private void buildHierarchy() {
		rootEmployees.clear();

		// Build parent-child relationships
		for (EmployeeNode node : employeeNodeMap.values()) {
			if (node.supervisorEmpId > 0) {
				EmployeeNode supervisor = employeeNodeMap.get(node.supervisorEmpId);
				if (supervisor != null) {
					supervisor.subordinates.add(node);
					node.supervisor = supervisor;
					node.level = supervisor.level + 1;
				} else {
					// Supervisor not in current dataset, treat as root
					rootEmployees.add(node);
					node.level = 0;
				}
			} else {
				// No supervisor, this is a root employee
				rootEmployees.add(node);
				node.level = 0;
			}
		}

		// If specific root employee selected, filter accordingly
		if (selectedRootEmpId > 0) {
			EmployeeNode rootNode = null;
			for (EmployeeNode node : employeeNodeMap.values()) {
				if (node.bpartnerId == selectedRootEmpId) {
					rootNode = node;
					break;
				}
			}

			if (rootNode != null) {
				rootEmployees.clear();
				rootEmployees.add(rootNode);
				resetLevels(rootNode, 0);
			}
		}
	}

	private void resetLevels(EmployeeNode node, int level) {
		node.level = level;
		for (EmployeeNode subordinate : node.subordinates) {
			resetLevels(subordinate, level + 1);
		}
	}

	private void displayOrganogram() {
		organogramPanel.getChildren().clear();

		if (rootEmployees.isEmpty()) {
			Label noDataLabel = new Label("No employees found with the selected criteria.");
			noDataLabel.setStyle("font-size:16px;color:#666;text-align:center;padding:50px;");
			organogramPanel.appendChild(noDataLabel);
			return;
		}

		Vbox mainContainer = new Vbox();
		mainContainer.setStyle("width:100%;align:center;");
		organogramPanel.appendChild(mainContainer);

		for (EmployeeNode rootNode : rootEmployees) {
			Div rootContainer = createEmployeeTree(rootNode, 0);
			mainContainer.appendChild(rootContainer);
		}
	}

	private Div createEmployeeTree(EmployeeNode node, int currentLevel) {
		if (displayLevels != 99 && currentLevel >= displayLevels) {
			return null;
		}

		Div nodeContainer = new Div();
		nodeContainer.setStyle("margin:10px;display:flex;flex-direction:column;align-items:center;");

		// Create employee box
		Div empBox = createEmployeeBox(node);
		nodeContainer.appendChild(empBox);

		// Create subordinates if any
		if (!node.subordinates.isEmpty() && (displayLevels == 99 || currentLevel < displayLevels - 1)) {
			// Connection line
			Div connectionLine = new Div();
			connectionLine.setStyle("width:2px;height:20px;background-color:#333;margin:5px 0;");
			nodeContainer.appendChild(connectionLine);

			// Subordinates container
			Hbox subordinatesContainer = new Hbox();
			subordinatesContainer.setStyle("spacing:20px;align:center;");

			// Horizontal line for multiple subordinates
			if (node.subordinates.size() > 1) {
				Div horizontalLine = new Div();
				int lineWidth = (node.subordinates.size() - 1) * 200;
				horizontalLine.setStyle("height:2px;background-color:#333;width:" + lineWidth + "px;margin:5px 0;");
				nodeContainer.appendChild(horizontalLine);
			}

			for (EmployeeNode subordinate : node.subordinates) {
				Div subTree = createEmployeeTree(subordinate, currentLevel + 1);
				if (subTree != null) {
					subordinatesContainer.appendChild(subTree);
				}
			}

			if (subordinatesContainer.getChildren().size() > 0) {
				nodeContainer.appendChild(subordinatesContainer);
			}
		}

		return nodeContainer;
	}

	private Div createEmployeeBox(EmployeeNode node) {
		Div box = new Div();
		String backgroundColor = getBackgroundColorByLevel(node.level);
		box.setStyle("border:2px solid #333;border-radius:8px;padding:10px;" + "background-color:" + backgroundColor
				+ ";min-width:180px;text-align:center;"
				+ "box-shadow:2px 2px 5px rgba(0,0,0,0.3);cursor:pointer;margin:5px;");

		// Employee name
		Label nameLabel = new Label(node.name);
		nameLabel.setStyle("font-weight:bold;font-size:14px;display:block;");
		box.appendChild(nameLabel);

		// Employee code
		if (node.empCode != null && !node.empCode.isEmpty()) {
			Label codeLabel = new Label("(" + node.empCode + ")");
			codeLabel.setStyle("font-size:11px;color:#666;display:block;margin-top:2px;");
			box.appendChild(codeLabel);
		}

		// Job title
		if (node.jobTitle != null && !node.jobTitle.isEmpty()) {
			Label titleLabel = new Label(node.jobTitle);
			titleLabel.setStyle("font-size:12px;color:#444;display:block;margin-top:3px;");
			box.appendChild(titleLabel);
		}

		// Department
		if (node.deptName != null && !node.deptName.isEmpty()) {
			Label deptLabel = new Label(node.deptName);
			deptLabel.setStyle("font-size:10px;color:#888;display:block;margin-top:2px;");
			box.appendChild(deptLabel);
		}

		// Subordinate count
		if (!node.subordinates.isEmpty()) {
			Label countLabel = new Label("Reports: " + node.subordinates.size());
			countLabel.setStyle("font-size:9px;color:#0066CC;display:block;margin-top:2px;font-weight:bold;");
			box.appendChild(countLabel);
		}

		// Click event for employee details
		box.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
			@Override
			public void onEvent(Event event) throws Exception {
				showEmployeeDetails(node);
			}
		});

		return box;
	}

	private String getBackgroundColorByLevel(int level) {
		switch (level) {
		case 0:
			return "#FFE4B5"; // CEO level - moccasin
		case 1:
			return "#E0F6FF"; // VP level - alice blue
		case 2:
			return "#F0FFF0"; // Manager level - honeydew
		case 3:
			return "#FFF8DC"; // Supervisor level - cornsilk
		case 4:
			return "#F5F5DC"; // Senior level - beige
		default:
			return "#F8F8FF"; // Employee level - ghost white
		}
	}

	private void showEmployeeDetails(EmployeeNode node) {
		StringBuilder details = new StringBuilder();
		details.append("Employee Details:\n\n");
		details.append("Name: ").append(node.name).append("\n");
		details.append("Employee Code: ").append(node.empCode != null ? node.empCode : "N/A").append("\n");
		details.append("Job Title: ").append(node.jobTitle != null ? node.jobTitle : "N/A").append("\n");
		details.append("Department: ").append(node.deptName != null ? node.deptName : "N/A").append("\n");
		details.append("Level: ").append(node.level).append("\n");
		details.append("Direct Reports: ").append(node.subordinates.size()).append("\n");

		if (node.supervisor != null) {
			details.append("Supervisor: ").append(node.supervisor.name).append("\n");
		}

		if (node.startDate != null) {
			details.append("Start Date: ").append(node.startDate).append("\n");
		}

		FDialog.info(m_WindowNo, form, "Employee Information", details.toString());
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == refreshBtn) {
			loadOrganogram();
		} else if (source == expandAllBtn) {
			// Expand all functionality - set display levels to max
			levelField.setSelectedIndex(5); // All levels
			displayLevels = 99;
			loadOrganogram();
		} else if (source == collapseAllBtn) {
			// Collapse all functionality - set display levels to 1
			levelField.setSelectedIndex(0); // 1 level
			displayLevels = 1;
			loadOrganogram();
		} else if (source == printBtn) {
			// Print functionality
			printOrganogram();
		} else if (source == deptField) {
			loadOrganogram();
		} else if (source == levelField) {
			loadOrganogram();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}else if(source == OrganogramNameField) {
			loadOrganogram();
		}
	}

	private void printOrganogram() {
		// Implement print functionality
		FDialog.info(m_WindowNo, form, "Print", "Print functionality will be implemented here.");
	}

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("C_BPartner_ID")) {
			if (value != null) {
				selectedRootEmpId = ((Integer) value).intValue();
				loadOrganogram();
			}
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

		//
		gq = new GeneralQueryCode();
		//
		int AD_Column_ID = gq.getColumnID("HR_Department", "HR_Department_ID");
		MLookup pDeptLookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "HR_Department_ID", 0, false, "");
		deptField = new WTableDirEditor("HR_Department_ID", false, false, true, pDeptLookup);
		deptField.addValueChangeListener(this);
		deptField.actionRefresh();
		//
		AD_Column_ID = gq.getColumnID("C_BPartner", "C_BPartner_ID");
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		rootEmpField = new WSearchEditor("C_BPartner_ID", false, false, true, lookupBP);
		rootEmpField.addValueChangeListener(this);
		//
		levelField.appendItem("1 Level", "1");
		levelField.appendItem("2 Levels", "2");
		levelField.appendItem("3 Levels", "3");
		levelField.appendItem("4 Levels", "4");
		levelField.appendItem("5 Levels", "5");
		levelField.appendItem("All Levels", "99");
		levelField.setSelectedIndex(4); // Default to 5 levels
		//
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {

		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		// First Row
		row1 = rows.newRow();
		
		Label t = new Label("Organogram Name");
		t.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(t, 2);
		OrganogramNameField.setRows(1);
		OrganogramNameField.setMold("select");
		KeyNamePair[] recruitmentFieldKeyNamePair = getOrganogramName();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			OrganogramNameField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(OrganogramNameField, 3);
		OrganogramNameField.addActionListener(this);
		OrganogramNameField.setStyle("width: 100%");
		//

		deptLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(deptLabel.rightAlign(), 2);
		row1.appendCellChild(deptField.getComponent(), 3);

		rootEmpLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(rootEmpLabel.rightAlign(), 2);
		row1.appendCellChild(rootEmpField.getComponent(), 3);

		levelField.setRows(1);
		levelField.setMold("select");
		levelLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(levelLabel.rightAlign(), 2);
		row1.appendCellChild(levelField, 3);
		levelField.addEventListener(Events.ON_SELECT, this);

		// Second Row - Buttons
		row1 = rows.newRow();

		Hbox buttonBox = new Hbox();
		buttonBox.setSpacing("10px");

		refreshBtn.setStyle("font-weight: bold;color:#0000FF;");
		refreshBtn.addEventListener(Events.ON_CLICK, this);
		buttonBox.appendChild(refreshBtn);

		expandAllBtn.setStyle("font-weight: bold;color:#008000;");
		expandAllBtn.addEventListener(Events.ON_CLICK, this);
		buttonBox.appendChild(expandAllBtn);

		collapseAllBtn.setStyle("font-weight: bold;color:#FF8000;");
		collapseAllBtn.addEventListener(Events.ON_CLICK, this);
		buttonBox.appendChild(collapseAllBtn);

		printBtn.setStyle("font-weight: bold;color:#800080;");
		printBtn.addEventListener(Events.ON_CLICK, this);
		buttonBox.appendChild(printBtn);

		row1.appendCellChild(buttonBox, 20);
		//
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getOrganogramName() {
		 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select\n"
				+ "	distinct 1 sl, tho.name\n"
				+ "from\n"
				+ "	t_hr_organogram tho \n"
				+ "where tho.isactive = 'Y' ";

		return DB.getKeyNamePairs(sql, true);
		
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		//
		Caption caption = new Caption("Filter Options");
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setVisible(true);
		form.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("height:20%;position:absolute;width:100%;overflow:auto;top:0%;");
		// Organogram Panel
		Caption caption2 = new Caption("Organization Chart");
		grpOrganogramPanel.appendChild(caption2);
		grpOrganogramPanel.setVisible(true);
		grpOrganogramPanel.setStyle("height:75%;position:absolute;width:100%;overflow:auto;top:20%;");
		form.appendChild(grpOrganogramPanel);
		// Confirm Panel
		confirmPanel.setStyle("height:5%;width:90%;top:95%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		//

	} // createMainPanel

	private Groupbox grpOrganogramPanel = new Groupbox();
	Panel organogramPanel = new Panel();

	private void createOrganogramPanel() {
		organogramPanel.setStyle("width:100%;height:100%;overflow:auto;");
		grpOrganogramPanel.appendChild(organogramPanel);
	}

	// Inner class for employee node
	private class EmployeeNode {
		int employeeId;
		int bpartnerId;
		String name;
		String empCode;
		String jobTitle;
		String deptName;
		int deptId;
		int userId;
		int supervisorUserId;
		String supervisorName;
		int supervisorEmpId;
		java.sql.Date startDate;
		int level = 0;

		EmployeeNode supervisor;
		List<EmployeeNode> subordinates = new ArrayList<>();

		public EmployeeNode() {
			subordinates = new ArrayList<>();
		}
	}//

}