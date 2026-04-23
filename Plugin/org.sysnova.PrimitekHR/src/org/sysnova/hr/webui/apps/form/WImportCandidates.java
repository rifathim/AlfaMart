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
import org.adempiere.webui.component.ListItem;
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
import org.sysnova.hr.model.MHREmployee;
import org.sysnova.hr.model.X_T_RecruitmentCandidate;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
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
public class WImportCandidates extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */

	private static CLogger log = CLogger.getCLogger(WImportCandidates.class);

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
	int empID = 0;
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

	private Label recruitmentLabel = new Label("Recruitment No*");
	private Listbox recruitmentField = new Listbox();
	int T_HR_Recruitment_ID = 0;

	public WImportCandidates() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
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

		row1.appendCellChild(new Label(), 3);

		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		recruitmentLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(recruitmentLabel, 2);
		recruitmentField.setRows(1);
		recruitmentField.setMold("select");
		KeyNamePair[] recruitmentFieldKeyNamePair = getrecruitment();
		for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
			recruitmentField.appendItem(recruitmentFieldKeyNamePair[i].getName(), recruitmentFieldKeyNamePair[i]);
		}
		row1.appendCellChild(recruitmentField, 3);
		recruitmentField.addActionListener(this);
		recruitmentField.setStyle("width: 100%");

		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);
		bFile.setStyle("font-weight:bold;color:blue; width:100%;"); // font-size:14px;

		row1.appendCellChild(new Label(), 4);

		FileNameField.setStyle("font-weight:bold;font-size:12px");
		FileName.setStyle("font-weight:bold;color:#380000"); // font-size:14px;

		grpSelectionPanel.appendChild(parameterPanel);
		confirmPanel.setEnabled("Ok", false);

		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getrecruitment() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select thr.T_HR_Recruitment_ID, thr.DocumentNo " + " from T_HR_Recruitment thr "
				+ " where thr.ad_client_id=" + AD_Client_ID + " and thr.AD_Org_ID=" + AD_Org_ID
				+ " and thr.docstatus in ('CO','CL') " 
				+ " and thr.isactive ='Y'" + " order by DocumentNo ";

		return DB.getKeyNamePairs(sql, true);

	}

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
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (name.equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {

				AD_Org_ID = Integer.parseInt(("" + value));
				recruitmentField.removeAllItems();
				T_HR_Recruitment_ID = 0;
				KeyNamePair[] recruitmentFieldKeyNamePair = getrecruitment();
				for (int i = 0; i < recruitmentFieldKeyNamePair.length; i++) {
					recruitmentField.appendItem(recruitmentFieldKeyNamePair[i].getName(),
							recruitmentFieldKeyNamePair[i]);
				}
			}
		}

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
		} else if (source == recruitmentField) {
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
					+ " where ar.name = '" + AD_Reference_name + "'  and arl.name = '" + AD_Ref_List_name + "' " + "";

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

	private int get_record_ID_from_table_by_val(String tablename, String recordval) {
		String sql = "";
		int record_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			sql = " select " + tablename + "_ID from " + tablename + " where value = '" + recordval + "' " + " " + " ";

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

		if (!checkEntry()) {
			return;
		}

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
				for (int i = 1; i < line_list.size(); i++) { // without header
					String line = (String) line_list.get(i);
					String[] linesplit = line.split(",");

					String empName = "";
					String phone = "";
					String email = "";
					String degree = "";
					String Institute = "";
					String workExperience = "";
					String org = "";
					String designation = "";
					String remarks = "";

					int maxlength = linesplit.length;

					if (maxlength > 0) {
						if (maxlength >= 1)
							empName = linesplit[0];
						if (maxlength >= 2)
							phone = linesplit[1];
						if (maxlength >= 3)
							email = linesplit[2];
						if (maxlength >= 4)
							degree = linesplit[3];
						if (maxlength >= 5)
							Institute = linesplit[4];
						if (maxlength >= 6)
							workExperience = linesplit[5];
						if (maxlength >= 7)
							org = linesplit[6];
						if (maxlength >= 8)
							designation = linesplit[7];
						if (maxlength >= 9)
							remarks = linesplit[8];

						X_T_RecruitmentCandidate recCand = new X_T_RecruitmentCandidate(Env.getCtx(), 0, get_TrxName());
						recCand.setAD_Org_ID(AD_Org_ID);
						recCand.setT_HR_Recruitment_ID(T_HR_Recruitment_ID);
						recCand.setName(empName);
						recCand.setPhone(phone);
						recCand.setEMail(email);
						recCand.setDegreeName(degree);
						recCand.setEducational_Institute_Name(Institute);
						recCand.setExperience(workExperience);
						recCand.setOrganization(org);
						recCand.setDesignation(designation);
						recCand.setDescription(remarks);
						if (!recCand.save()) {
							isCommit = false;
							info = info + " Recod not uploaded for Name = " + empName + " ";
						} else {
							count_no++;
						}
					}
				}

				if (count_no > 0 && isCommit) {
					info = count_no + " Candidate Saved. ";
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
		}

		catch (Exception e) {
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
		
		T_HR_Recruitment_ID =0;
		recruitmentField.setValue(null);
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

	private boolean checkEntry() {

		String fileName = FileNameField.getValue();
		if (!fileName.endsWith(".csv")) {
			FDialog.error(m_WindowNo, form, "Error",
					"File Should be in CSV Format. Please try to import a csv file with separator coma (,) separator.");
			return false;
		}

		if (T_HR_Recruitment_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Select Recruitment No");
			return false;
		}

		for (int i = 1; i < line_list.size(); i++) { // without header
			String line = (String) line_list.get(i);
			String[] linesplit = line.split(",");

			String empName = "";
			String phone = "";
			String email = "";
			String degree = "";
			String Institute = "";
			String workExperience = "";
			String org = "";
			String designation = "";
			String remarks = "";

			int maxlength = linesplit.length;

			if (maxlength > 0) {
				if (maxlength >= 1)
					empName = linesplit[0];
				if (maxlength >= 2)
					phone = linesplit[1];
				if (maxlength >= 3)
					email = linesplit[2];
				if (maxlength >= 4)
					degree = linesplit[3];
				if (maxlength >= 5)
					Institute = linesplit[4];
				if (maxlength >= 6)
					workExperience = linesplit[5];
				if (maxlength >= 7)
					org = linesplit[6];
				if (maxlength >= 8)
					designation = linesplit[7];
				if (maxlength >= 9)
					remarks = linesplit[8];

				if (empName == null || empName.equals("null") || empName.isEmpty()) {
					FDialog.error(m_WindowNo, form, "Name not found for SL. " + (i + 1)+", name - "+empName);
					return false;
				}
				if (phone == null || phone.equals("null") || phone.isEmpty()) {
					FDialog.error(m_WindowNo, form, "Mobile not found for SL. " + (i + 1)+", name - "+empName);
					return false;
				}
				if (email == null || email.equals("null") || email.isEmpty()) {
					FDialog.error(m_WindowNo, form, "Email not found for SL. " + (i + 1)+", name - "+empName);
					return false;
				}
				
				//
				String sql = " Select 1   from T_RecruitmentCandidate he "
 						+ "   where he.EMail = '"+email+"'  and he.isActive='Y'"
 								+ " " ;
				int rec_ID = DB.getSQLValue(get_TrxName(), sql);
				if (rec_ID > 0) {  
					FDialog.error(m_WindowNo, form, "Email already exists found for SL. " + (i + 1)+", name - "+empName);
					return false;
				}
			}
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

	/**
	 * 
	 * Session Close Function
	 * 
	 */
	public void sessionClose() {
		try {
			SessionManager.getAppDesktop().closeActiveWindow();
		} catch (Exception e3) {
			System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
		}

		if (isSave) // CO
		{
			if (info != null && !info.equals("")) {
				info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
						+ info + "</n>";
				/*
				 * boolean ask1=FDialog.ask(m_WindowNo, form,"" ,info); if(ask1) {
				 * 
				 * }
				 */
				try {

					FDialog.ask(m_WindowNo, form, "", info, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {

							} else {
								return;
							}

						}
					});
				} catch (Exception e) {

				}

			}
		} else {
			FDialog.info(m_WindowNo, form, info);
		}
	}

	/*
	 * 
	 * Print the shipments
	 */

}