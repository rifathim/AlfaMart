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
 * @work- This form is for creating summary requisition .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-06-2018								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;
import java.util.Date;

import org.adempiere.util.Callback;
import org.adempiere.webui.LayoutUtils;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.process.RfQResponseCComplete;
import org.compiere.process.RfQResponseRank;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.model.MRfQExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WRFQResponseEntry extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WRFQResponseEntry.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	int AD_UserTo_ID = 0;
	Row LeaveColRow = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel ReqListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	private ArrayList m_selectionList = new ArrayList();
	ArrayList RFQResponseListData = new ArrayList();
	ArrayList BPLabelList = new ArrayList();
	private ArrayList m_completebtnList = new ArrayList();
	ArrayList winner_selection_List = new ArrayList();

	Date datefrom = null;
	Date dateto = null;
	private String info = "";
	Button completeBtn = null;
	String btnlabel = "Complete";

	Button createPOBtn = null;
	String createPObtnlabel = "Create PO";
	ArrayList createPObtnLabelList = new ArrayList();

	Trx trx = null;
	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label loginUserLabel = new Label("User");
	private WTableDirEditor loginUserField;

	private int AD_Org_ID = 0;
	private Label rfqLabel = new Label("RFQ");
	private Listbox rfqField = new Listbox();
	int c_rfq_id = 0;

	private Label rfqnameLabel = new Label("RFQ Name");
	private Label rfqnameField = new Label();
	DecimalFormat df = new DecimalFormat("#,###.00");

	String processname = "";

	// ====by ayesha
	// private Label rfqdocLabel = new Label("RFQ DocStatus");
	// private Label rfqdocField = new Label();
	private ArrayList AttachmentList = new ArrayList();
	// end

	public WRFQResponseEntry() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
	}

	private void createMainPanel() {
		grpSelectionPanel.setStyle("height:12%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
		form.appendChild(grpSelectionPanel);

		Caption caption = new Caption("Response Line Detail");
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(true);
		grpSelectProd.setStyle("height:75%;overflow:auto;top:13%;position:absolute;width:100%");
		form.appendChild(grpSelectProd);

		confirmPanel.setStyle("height:10%;width:95%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}

	private void createSelectionPanel() {
		Caption caption = new Caption("RFQ Response Entry");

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
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgField.setValue(AD_Org_ID);

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgFieldLabel.setValue(org.getName());
		// RFQ
		row1.appendCellChild(rfqLabel, 1);
		rfqLabel.setStyle("font-weight:bold");
		KeyNamePair[] rfqKeyNamePair = getRFQList();
		rfqField.setRows(1);
		rfqField.setMold("select");
		ZKUpdateUtil.setWidth(rfqField, "100%");
		for (int i = 0; i < rfqKeyNamePair.length; i++) {
			rfqField.appendItem(rfqKeyNamePair[i].getName(), rfqKeyNamePair[i]);
		}
		rfqField.setEnabled(true);
		rfqField.addActionListener(this);
		row1.appendCellChild(rfqField, 2);

		// RFQ Name
		row1.appendCellChild(rfqnameLabel, 1);
		rfqnameLabel.setStyle("font-weight:bold");
		row1.appendCellChild(rfqnameField, 2);

		/*
		 * row1.appendCellChild(rfqdocLabel,1);
		 * rfqdocLabel.setStyle("font-weight:bold");
		 * row1.appendCellChild(rfqdocField,2);
		 */

		//
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		if (((String) name).equals("AD_Org_ID")) {
			if (value == "" || value == null) {
				AD_Org_ID = 0;
			} else {
				AD_Org_ID = Integer.parseInt(("" + value));
			}

			c_rfq_id = 0;
			KeyNamePair[] rfqKeyNamePair = getRFQList();
			rfqField.removeAllItems();
			for (int i = 0; i < rfqKeyNamePair.length; i++) {
				rfqField.appendItem(rfqKeyNamePair[i].getName(), rfqKeyNamePair[i]);
			}

			getFilteredData();
		} else if (((String) name).equals("AD_User_ID")) {
			if (value == "" || value == null) {
				AD_User_ID = 0;
			} else {
				AD_User_ID = Integer.parseInt(("" + value));
			}
			getFilteredData();
		} else if (((String) name).equals("AD_UserTo_ID")) {
			if (value == "" || value == null) {
				AD_UserTo_ID = 0;
			} else {
				AD_UserTo_ID = Integer.parseInt(("" + value));
			}
		}
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == rfqField) {
			c_rfq_id = 0;
			ListItem listitemRFQ = rfqField.getSelectedItem();
			KeyNamePair rfqFieldKeyNamePair = null;
			Object rfqFieldvalue = null;
			Object rfqFieldName = null;
			rfqnameField.setValue("");
			/// rfqdocField.setValue("");

			if (listitemRFQ != null) {
				rfqFieldKeyNamePair = (KeyNamePair) listitemRFQ.getValue();
				rfqFieldvalue = rfqFieldKeyNamePair.getKey();
				rfqFieldName = rfqFieldKeyNamePair.getName();
				c_rfq_id = Integer.valueOf(rfqFieldvalue + "").intValue();
				MRfQ rfq = new MRfQ(Env.getCtx(), c_rfq_id, null);
				rfqnameField.setValue((String) rfq.getName());
				// rfqdocField.setValue(""+rfq.getDocStatus());
			}
			getFilteredData();
		} else if (source instanceof Label) {
			for (int i = 0; i < RFQResponseListData.size(); i++) {
				int Response_ID = (Integer) RFQResponseListData.get(i);
				Label bpLabel = (Label) BPLabelList.get(i);
				/// Label CreatePOLabel = (Label) createPObtnLabelList.get(i);
				if (source == bpLabel) {
					if (!isSelectionSelected(m_selectionList.get(i))) {
						FDialog.error(m_WindowNo, form, "FillMandatory", " Response Line Not Selected ");
						return;
					}
					if (Response_ID > 0) {
						WRFQResponseInfo reponseInfo = new WRFQResponseInfo(m_WindowNo, Response_ID);
						reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							public void onEvent(Event event) throws Exception {
								if (reponseInfo.getstatus())
									bpLabel.setStyle(
											"cursor: pointer; text-decoration: underline;font-weight:bold; color: blue");

							}
						});
					}
				}
			}
		} else if (m_completebtnList.contains(source)) {

			int loc = m_completebtnList.indexOf(source);
			int response_ID = (Integer) RFQResponseListData.get(loc);

			MRfQResponse rfqres = new MRfQResponse(Env.getCtx(), response_ID, null);
			MBPartner bp = new MBPartner(Env.getCtx(), rfqres.getC_BPartner_ID(), null);

			String msg = " Do you want to Complete Response [  " + bp.getValue() + "_" + bp.getName() + "]  ? ";

			try {
				FDialog.ask(m_WindowNo, form, msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							checkRFQReposePrice(response_ID);

							getFilteredData();
						} else {

						}
					}
				});
			} catch (Exception e2) {

			}
		} else if (AttachmentList.contains(source)) {

			int loc = AttachmentList.indexOf(source);
			int response_ID = (Integer) RFQResponseListData.get(loc);

			int AD_Table_ID = MRfQResponse.Table_ID;
			int AD_Attachment_ID = 0;
			WAttachment viewAttach = new WAttachment(m_WindowNo, AD_Attachment_ID, AD_Table_ID, response_ID, null);
			form.appendChild(viewAttach);
			LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");

		}

		/*
		 * else if (createPObtnLabelList.contains(source)) { int loc =
		 * createPObtnLabelList.indexOf(source); int response_ID = (Integer)
		 * RFQResponseListData.get(loc);
		 * 
		 * if (!isSelectionSelected(winner_selection_List.get(loc))) {
		 * FDialog.error(m_WindowNo, form, "FillMandatory",
		 * " Select Winner Before Create PO"); return; } if (response_ID > 0) {
		 * WRfqToPOInfo reponseInfo = new WRfqToPOInfo(m_WindowNo, response_ID);
		 * reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new
		 * EventListener<Event>() { public void onEvent(Event event) throws Exception {
		 * } }); } }
		 */
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {

			try {
				FDialog.ask(m_WindowNo, form, " Confirmation", "Do you want to Rank and Complete RFQ ?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										CheckAndRank(c_rfq_id);
									} catch (Exception e) {
										// TODO: handle exception
									}
								}
							}
						});
			} catch (Exception e1) {
				// TODO: handle exception
			}

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	public void addReqList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}
		if (ReqListPanel != null) {
			ReqListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("SL No.");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Business Partner Code");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Address");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Complete Response Line");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Attachment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		/*
		 * t=new Label("Select Winner"); t.setStyle("font-weight:bold");
		 * LeaveColRow.appendCellChild(t,1);
		 * 
		 * t=new Label("PO Creation"); t.setStyle("font-weight:bold");
		 * LeaveColRow.appendCellChild(t,1);
		 */

		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(ReqListPanel);
		ReqListPanel.setStyle("height:98%; width:100%; overflow:auto");
		ReqListPanel.appendChild(productLayout);
		ReqListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);
	}

	private void display_Line(int line, int ln) {
		DecimalFormat df = new DecimalFormat("#,###.00");
		productRow = productRows.newRow();
		if (ln % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		int c_rfqresponse_id = (Integer) line;

		MRfQResponse rfqres = new MRfQResponse(Env.getCtx(), c_rfqresponse_id, null);
		MBPartner bp = new MBPartner(Env.getCtx(), rfqres.getC_BPartner_ID(), null);
		String bplSql = "select c_bpartner_location_id from c_bpartner_location where c_bpartner_id="
				+ bp.getC_BPartner_ID() + "";
		int bpl_loc_id = DB.getSQLValue(null, bplSql);
		MBPartnerLocation bpl = new MBPartnerLocation(Env.getCtx(), bpl_loc_id, null);
		MLocation loc = new MLocation(Env.getCtx(), bpl.getC_Location_ID(), null);
		System.out.println(bpl.getName());

		Checkbox cb = new Checkbox();
		cb.setEnabled(false);
		cb.addActionListener(this);
		cb.setSelected(true);

		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		productRow.appendCellChild(new Label("" + ln), 1);

		String bpcode = bp.getValue();
		Label bpcodelabel = new Label(bpcode);
		productRow.appendCellChild(bpcodelabel, 1);
		bpcodelabel.addEventListener(Events.ON_CLICK, this);
		bpcodelabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:green");
		BPLabelList.add(bpcodelabel);

		// ================by ayesha
		String sql = "Select ln.c_rfqresponseline_id " + " from c_rfqresponseline ln"
				+ " join c_RfQResponseLineQty lnQty on (lnQty.c_rfqresponseline_ID= ln.c_rfqresponseline_ID) "
				+ " where ln.c_rfqresponse_id= " + c_rfqresponse_id + " and lnQty.isActive='Y' and ln.isActive='Y'"
				+ " and lnQty.Price > 0"
				// + " and ( lnQty.Price <= 0 or lnQty.Price is null ) "
				+ " ";
		int c_rfqresponseline_id = DB.getSQLValue(null, sql);
		if (c_rfqresponseline_id > 0) {
			// if(c_rfqresponseline_id <= 0) {
			bpcodelabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		}
		// end

		productRow.appendCellChild(new Label(bp.getName()), 2);
		productRow.appendCellChild(new Label(bpl.getName()), 2);

		completeBtn = new Button();
		completeBtn.setLabel(btnlabel);
		String tooltiptext = "Check and complete";
		completeBtn.setTooltiptext(tooltiptext);
		completeBtn.addEventListener(Events.ON_CLICK, this);
		completeBtn.setStyle("height: 20px; width:100px; left:01px; color: green;font-weight:bold");
		completeBtn.setEnabled(true);
		// productRow.appendCellChild(completeBtn, 1);
		m_completebtnList.add(completeBtn);

		// ============== by ayesha
		if (rfqres.isComplete()) {
			Label t = new Label("Completed");
			productRow.appendCellChild(t, 1);
		} else {
			productRow.appendCellChild(completeBtn, 1);
		}
		// ==================end

		Button addBtn1 = new Button("Attachment");
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		productRow.appendCellChild(addBtn1, 1);
		ZKUpdateUtil.setWidth(addBtn1, "100%");
		AttachmentList.add(addBtn1);

		/*
		 * Checkbox cb_winner = new Checkbox(); cb_winner.setEnabled(true);
		 * cb_winner.addActionListener(this); cb_winner.setSelected(false);
		 * winner_selection_List.add(cb_winner);
		 * productRow.appendCellChild(cb_winner,1);
		 * 
		 * createPOBtn = new Button(); createPOBtn.setLabel(createPObtnlabel); String
		 * tooltiptext1 = "Create Purchase Order";
		 * createPOBtn.setTooltiptext(tooltiptext1);
		 * createPOBtn.addEventListener(Events.ON_CLICK, this); createPOBtn.
		 * setStyle("height: 20px; width:100px; left:01px; color: green;font-weight:bold"
		 * ); createPOBtn.setEnabled(true); productRow.appendCellChild(createPOBtn, 1);
		 * createPObtnLabelList.add(createPOBtn);
		 */
	}

	/**
	 * Get Array of RFQ
	 * 
	 * @return RFQ
	 */
	private KeyNamePair[] getRFQList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT c_rfq_id,documentno FROM c_rfq " + " WHERE ad_client_id=" + AD_Client_ID
				+ " and isActive='Y'" + " and AD_Org_ID = " + AD_Org_ID + " and docstatus in ('DR','NA') ";

		return DB.getKeyNamePairs(sql, true);

	}

	private void CheckAndRank(int rfq_id) {
		if (AD_Org_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}
		if (RFQResponseListData != null && RFQResponseListData.size() > 0) {

		} else {
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}

		// ==============by ayesha

		Timestamp DateTrx = (Timestamp) Env.getContextAsDate(Env.getCtx(), "#Date");
		String isPeriodOpen = isPeriodOpen(DateTrx);
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return;
		}

		int AD_Process_ID = getAD_Process_ID();
		int AD_Workflow_ID = getAD_WorkFlow_ID();

		if (AD_Process_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_RFQ");
			return;
		}
		if (AD_Workflow_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_RFQ");
			return;
		}

		int c_doctype_id = 0;
		MRfQExt rfq = new MRfQExt(Env.getCtx(), c_rfq_id, null);
		c_doctype_id = rfq.getC_DocType_ID();

		if (c_doctype_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No DocType Found For RFQ.");
			return;
		}

		// int supervisor_ID=getSupervisor_ID(Env.ZERO,c_doctype_id,
		// rfq.getCreatedBy());
		int AD_user_ID = Env.getAD_User_ID(Env.getCtx());
		int supervisor_ID = getSupervisor_ID(Env.ZERO, c_doctype_id, AD_user_ID);
		if (supervisor_ID <= 0) {
			MUser user = new MUser(Env.getCtx(), AD_user_ID, null);
			FDialog.error(m_WindowNo, form, "Error", "No Supervisor Found For Approval."
			// + "for amount: "+df.format(totalAt)
			);
			return;
		}

		boolean isApproved = false;
		MUser user = new MUser(Env.getCtx(), supervisor_ID, null);
		MRole[] roles = getRoles(supervisor_ID);
		for (int i = 0; i < roles.length; i++) {
			MRole role = roles[i];

			BigDecimal roleAmt = role.getAmtApproval();
			if (roleAmt.compareTo(Env.ZERO) == 1) {
				isApproved = true;
				break;
			}
		}

		if (isApproved == false) {
			FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found for supervisor");
			// isEntered = false;
			return;
		}
		// end

		processname = "%Rank Responses%";
		boolean ranked = callProcess(rfq_id, processname);
		if (ranked) {
			// ===================by ayesha====
			completeRFQ();
			// end
			FDialog.warn(m_WindowNo, form, "", "Ranking done");
			ClearAll();

		} else {
			FDialog.error(m_WindowNo, form, "", "Please complete Respose Line Before Rank");
			return;
		}

	}

	private void checkRFQReposePrice(int response_id) {
		ArrayList price_list = new ArrayList();
		String sql = "select c_rfqresponselineqty_id, coalesce(reslq.price,0) as price\n" + "from c_rfqresponse res\n"
				+ "join c_rfqresponseline resl on(res.c_rfqresponse_id=resl.c_rfqresponse_id)\n"
				+ "join c_rfqresponselineqty reslq on(resl.c_rfqresponseline_id=reslq.c_rfqresponseline_id)\n"
				+ "where res.c_rfqresponse_id=" + response_id + "";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				int c_rfqresponse_id = rs.getInt(1);
				BigDecimal price = rs.getBigDecimal(2);
				price_list.add(price);
			}
			DB.close(rs, pstmt);
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		for (int i = 0; i < price_list.size(); i++) {
			BigDecimal price = (BigDecimal) price_list.get(i);
			if (price.compareTo(Env.ZERO) <= 0) {
				price_list.clear();
				FDialog.error(m_WindowNo, form, "Error", "Please Update Price before complete.");
				return;
			}
		}
		processname = "%Check Complete%";
		boolean completed = callProcess(response_id, processname);
		if (completed) {
			FDialog.warn(m_WindowNo, form, "", "Completed.");
			return;
		} else {
			FDialog.error(m_WindowNo, form, "Error", "Not Completed, May be no price");
			return;
		}
	}

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
			}
		}
	}

	private void clearAll() {
		addReqList();
	}

	private void ClearAll() {
		c_rfq_id = 0;
		rfqField.removeAllItems();
		KeyNamePair[] rfqKeyNamePair = getRFQList();
		for (int i = 0; i < rfqKeyNamePair.length; i++) {
			rfqField.appendItem(rfqKeyNamePair[i].getName(), rfqKeyNamePair[i]);
		}
		rfqnameField.setValue("");
		grpSelectProd.getChildren().clear();
		addReqList();
	}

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

	private void getRFQResponseData() {
		String org_ext = "";
		String rfq_ext = "";

		// if(AD_Org_ID>0)
		org_ext = " and ad_org_id=" + AD_Org_ID + "";
		// if(c_rfq_id>0)
		rfq_ext = " and c_rfq_id=" + c_rfq_id + "";

		String sql = " select c_rfqresponse_id from c_rfqresponse where " + " AD_Client_ID="
				+ Env.getAD_Client_ID(Env.getCtx()) + " and isActive ='Y'\n" + "" + org_ext + " " + rfq_ext + "";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				int c_rfqresponse_id = rs.getInt(1);
				RFQResponseListData.add(c_rfqresponse_id);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getFilteredData() {
		RFQResponseListData.clear();
		BPLabelList.clear();
		m_completebtnList.clear();
		winner_selection_List.clear();
		createPObtnLabelList.clear();
		AttachmentList.clear();

		getRFQResponseData();
		clearAll();
		for (int i = 0; i < RFQResponseListData.size(); i++) {
			int ln = (int) RFQResponseListData.get(i);
			display_Line(ln, i + 1);
		}
	}

	private boolean callProcess(int record_id, String processname) {
		boolean ok = false;
		ProcessInfo m_pi = null;
		int m_AD_Process_ID = 0;
		String m_Name = null;

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT name,AD_Process_ID FROM AD_Process WHERE Name ilike '" + processname + "'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(2);
			}
			DB.close(rs, pstmt);
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
		}
		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_id);

		SvrProcess pp = null;
		if (processname.equals("%Check Complete%")) {
			pp = new RfQResponseCComplete();
		} else if (processname.equals("%Rank Responses%")) {
			pp = new RfQResponseRank();
		}
		ok = pp.startProcess(Env.getCtx(), m_pi, trx);
		// completeBtn = new Button("Completed");
		// btnlabel="Completed";
		// completeBtn.setLabel(btnlabel);
		// getFilteredData();
		return ok;
	}

	// ============by ayesha
	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_RFQ' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_RFQ' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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

	private int getSupervisor_ID(BigDecimal totalAt, int c_doctype_id, int AD_User_ID) {
		int supervisor_ID = 0;
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor " + " WHERE AD_User_ID= " + AD_User_ID
				+ " AND C_Doctype_ID=" + c_doctype_id
		// + " and "+totalAt+" between limit_minamt and limit_maxamt "
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return supervisor_ID;
	}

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
				list.add(new MRole(Env.getCtx(), rs, null));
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

	Boolean IsCommit = true;

	private void completeRFQ() {
		IsCommit = true;

		info = "";

		try {
			trx = Trx.get(Trx.createTrxName("WRequisitionForm"), true);
			System.out.println("WRequisitionForm.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			if (trx.isActive()) {

				MRfQExt rfq = new MRfQExt(Env.getCtx(), c_rfq_id, trx.getTrxName());
				int AD_user_ID = Env.getAD_User_ID(Env.getCtx());
				rfq.setAD_User_ID(AD_user_ID);
				if (!rfq.save()) {
					IsCommit = false;
					info = info + "<br><font color=red> @ERROR@ RFQ No : " + rfq.getDocumentNo()
							+ " can not be completed.</font>";

				}

				if (IsCommit == true) {

					rfq.setDocAction(MRfQExt.DOCACTION_Complete);

					int AD_Process_ID = getAD_Process_ID();
					int AD_Workflow_ID = getAD_WorkFlow_ID();

					MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, trx.getTrxName());

					ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(), rfq.getC_RfQ_ID());
					MWFProcess mprocess = new MWFProcess(workFlow, pi, trx.getTrxName());

					boolean processed = mprocess.startWork();
					System.out.println("test--" + mprocess.getState());
					// boolean processed=rq.processIt(rq.DOCACTION_Complete);
					if (processed == false) {
						info = info + "<br><font color=red> @ERROR@ RFQ No : " + rfq.getDocumentNo()
								+ " can not be completed.</font>";
						IsCommit = false;
					} else {
						// rq.setDocStatus(rq.DOCSTATUS_Completed);
						if (!rfq.save()) {
							IsCommit = false;
							info = info + "<br><font color=red> @ERROR@ RFQ No : " + rfq.getDocumentNo()
									+ " can not be updated.</font>" + "\n" + rfq.getProcessMsg();

						} else {
							// record_ID = rq.getM_Requisition_ID();
						}

					}
				}

				if (IsCommit == true) {
					trx.commit();

					/*
					 * info = "Save Successfully. RFQ No : "+rfq.getDocumentNo(); info=info+"<br>" +
					 * "<font color=blue face=verdana>Make sure your printer is ready." +
					 * "</font><br><font size=2 face=verdana></n>";
					 * 
					 * //FDialog.info(m_WindowNo, form, "Message", info);
					 * SessionManager.getAppDesktop().closeActiveWindow();
					 * 
					 * try { FDialog.ask(m_WindowNo, form,"",info, new Callback<Boolean>() {
					 * 
					 * @Override public void onCallback(Boolean result) { if(result) {
					 * //printReport(record_ID, "Purchase Requisition"); } else{
					 * 
					 * } //clearAll(); } }); } catch (Exception e) {
					 * 
					 * }
					 */
				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + " Transaction Rolled Back.Could not save.";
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

	private String isPeriodOpen(Timestamp DateTrx) // throws Exception
	{
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_PurchaseOrder)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}
	// end
}