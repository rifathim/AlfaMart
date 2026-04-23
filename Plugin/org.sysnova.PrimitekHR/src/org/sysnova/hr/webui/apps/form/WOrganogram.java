package org.sysnova.hr.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.adempiere.webui.component.Borderlayout;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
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
import org.zkoss.zul.Center;
import org.zkoss.zul.Div;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Vbox;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class WOrganogram extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WOrganogram.class);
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

    // Data Storage
	private int AD_Client_ID = 0;
	private int login_user_ID = 0;
	//
	private Listbox OrganogramNameField = new Listbox();
	String OrganogramName = "";
	//

	public WOrganogram() {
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
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (source == OrganogramNameField) {
			OrganogramName = "";
			ListItem listitemproduct = OrganogramNameField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				OrganogramName = productFieldKeyNamePair.getName();
			}

			loadOrganogramData();
			displayOrganogram();
		}
	}

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();		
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
	
		Label t = new Label("");
		row1.appendCellChild(t, 5);
		
		t = new Label("Organogram Name");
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
		
		t = new Label("");
		row1.appendCellChild(t, 5);
		//
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getOrganogramName() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select distinct 1 sl, tho.name from t_hr_organogram tho \n"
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
		showOrganogramPanel();
	}

	private void showOrganogramPanel() {
		organogramDiv = new Div();
		organogramDiv.setStyle("padding:20px;overflow:auto;max-width:100%;max-height:100%;");

		Borderlayout mainLayout = new Borderlayout();
		mainLayout.setStyle("width:100%;height:100%");

		Center center = new Center();
		center.appendChild(organogramDiv);
		mainLayout.appendChild(center);

		grpOrganogramPanel.appendChild(mainLayout);

		// Load data and display
		loadOrganogramData();
		displayOrganogram();
	}

	private class OrganogramNode {
		String organogramName;
		Map<String, DepartmentNode> departments = new LinkedHashMap<>();
	}

	private class DepartmentNode {
		String deptName;
		List<JobNode> jobs = new ArrayList<>();
	}

	private class JobNode {
		String jobGrade;
		int qty;
	}

	private Map<String, OrganogramNode> organogramMap = new LinkedHashMap<>();

	private void loadOrganogramData() {
		organogramMap.clear();
		String extq = " ";
		if (OrganogramName != null && !OrganogramName.isEmpty()) {
			extq = extq + " and o.name ='" + OrganogramName + "' ";
		}

		String sql = "SELECT o.name AS organogram_name, hd.name AS dept, " + "tj.name AS jobgrade, SUM(l.qty) AS qty "
				+ "FROM t_hr_organogram o "
				+ "JOIN t_hr_organogramline l ON l.t_hr_organogram_id = o.t_hr_organogram_id "
				+ "JOIN hr_department hd ON hd.hr_department_id = o.hr_department_id "
				+ "JOIN t_jobgrade tj ON tj.t_jobgrade_id = l.t_jobgrade_id "
				+ "WHERE o.isactive='Y' AND o.AD_Client_ID=? " + extq;
		sql = sql + "GROUP BY o.name, hd.name, tj.name " + "ORDER BY o.name, hd.name";

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_Client_ID);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				String orgName = rs.getString("organogram_name");
				String dept = rs.getString("dept");
				String jobGrade = rs.getString("jobgrade");
				int qty = rs.getInt("qty");

				OrganogramNode orgNode = organogramMap.computeIfAbsent(orgName, k -> {
					OrganogramNode o = new OrganogramNode();
					o.organogramName = orgName;
					return o;
				});

				DepartmentNode deptNode = orgNode.departments.computeIfAbsent(dept, k -> {
					DepartmentNode d = new DepartmentNode();
					d.deptName = dept;
					return d;
				});

				JobNode jobNode = new JobNode();
				jobNode.jobGrade = jobGrade;
				jobNode.qty = qty;
				deptNode.jobs.add(jobNode);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
		}
	}

	private Div organogramDiv;

	private void displayOrganogram() {
		organogramDiv.getChildren().clear();

		for (OrganogramNode orgNode : organogramMap.values()) {
			// Top-level container
			Vbox orgBox = new Vbox();
			orgBox.setAlign("center");
			orgBox.setStyle("margin:20px auto;position:relative;");

			// Organogram Title
			Label orgLabel = new Label(orgNode.organogramName);
			orgLabel.setStyle("font-weight:bold;font-size:18px;text-align:center;" + "padding:10px;color:#2C3E50;");
			orgBox.appendChild(orgLabel);

			// Vertical line from organogram to horizontal connector
			Div verticalLine = new Div();
			verticalLine.setStyle("width:2px;height:30px;background:#2980B9;margin:0 auto;" + "border-radius:1px;");
			orgBox.appendChild(verticalLine);

			// Departments container - needs relative positioning for the horizontal line
			Div deptContainer = new Div();
			deptContainer.setStyle("position:relative;margin-top:15px;");

			// Horizontal connector line - positioned absolutely within the container
			Div horizontalLine = new Div();
			horizontalLine.setStyle("height:2px;background:#2980B9;position:absolute;"
					+ "top:0;left:50%;transform:translateX(-50%);width:calc(100% - 100px);" // Adjust width as needed
			);
			deptContainer.appendChild(horizontalLine);

			// Departments row
			Hbox deptRow = new Hbox();
			deptRow.setPack("center");
			deptRow.setSpacing("50px");
			deptRow.setStyle("position:relative;z-index:1;"); // Ensure boxes appear above the line

			for (DepartmentNode deptNode : orgNode.departments.values()) {
				Vbox deptBox = new Vbox();
				deptBox.setAlign("center");
				deptBox.setStyle("border:2px solid #2980B9;border-radius:8px;"
						+ "padding:12px;background:#D6EAF8;min-width:220px;"
						+ "box-shadow:2px 2px 5px rgba(0,0,0,0.2);position:relative;");

				// Small vertical line connecting department box to horizontal line
				Div deptConnector = new Div();
				deptConnector.setStyle("width:2px;height:15px;background:#2980B9;position:absolute;"
						+ "top: 5 px;left:50%;transform:translateX(-50%);");
				// deptBox.appendChild(deptConnector);

				// Department Name
				Label deptLabel = new Label(deptNode.deptName);
				deptLabel.setStyle("font-weight:bold;font-size:14px;margin-bottom:10px;color:#154360;");
				deptBox.appendChild(deptLabel);

				// Horizontal line inside department
				Div deptLine = new Div();
				deptLine.setStyle("width:100%;height:3px;background:#154360;margin:5px 0;border-radius:1px;");
				deptBox.appendChild(deptLine);

				// Jobs under Department
				for (JobNode job : deptNode.jobs) {
					Div jobBox = new Div();
					jobBox.setStyle("border:1px solid #1ABC9C;border-radius:6px;"
							+ "padding:6px 10px;margin:5px;background:#A9DFBF;"
							+ "box-shadow:1px 1px 3px rgba(0,0,0,0.2);" + "transition: transform 0.2s;");

					// Hover effect
					jobBox.addEventListener(Events.ON_MOUSE_OVER,
							e -> jobBox.setStyle(jobBox.getStyle() + "transform:scale(1.05);"));
					jobBox.addEventListener(Events.ON_MOUSE_OUT,
							e -> jobBox.setStyle(jobBox.getStyle().replace("transform:scale(1.05);", "")));

					Label jobLabel = new Label(job.jobGrade + " (" + job.qty + ")");
					jobLabel.setStyle("font-size:12px;color:#145A32;font-weight:bold;");
					jobBox.appendChild(jobLabel);

					deptBox.appendChild(jobBox);
				}

				deptRow.appendChild(deptBox);
			}

			deptContainer.appendChild(deptRow);
			orgBox.appendChild(deptContainer);
			organogramDiv.appendChild(orgBox);
		}
	}

	private Div createOrganogramBox(String name) {
		Div box = new Div();
		box.setStyle("border:2px solid #333;border-radius:8px;padding:10px;margin:10px;"
				+ "background:#e8f0fe;min-width:250px;display:inline-block;vertical-align:top;");
		Label label = new Label(name);
		label.setStyle("font-weight:bold;font-size:16px;display:block;text-align:center;");
		box.appendChild(label);
		return box;
	}

	private Div createDepartmentBox(String dept) {
		Div box = new Div();
		box.setStyle("border:1px solid #666;border-radius:6px;padding:8px;margin:8px;" + "background:#f9f9f9;");
		Label label = new Label("Dept: " + dept);
		label.setStyle("font-weight:bold;font-size:14px;color:#333;");
		box.appendChild(label);
		return box;
	}

	private Div createJobBox(JobNode job) {
		Div box = new Div();
		box.setStyle("padding:5px;margin:5px;border-bottom:1px dashed #aaa;");
		Label label = new Label(job.jobGrade + " (Qty: " + job.qty + ")");
		label.setStyle("font-size:12px;color:#444;");
		box.appendChild(label);
		return box;
	}
}